package hu.blackbelt.judo.zeta.transformation.core.deferred;

/*-
 * #%L
 * Judo :: Zeta :: Transformation Core
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;

import java.util.*;

/**
 * Wrapper for EMF EList that defers modifications until commit.
 *
 * <p>Every write is recorded as an operation in the queue and is done on a view of the list at the same time. Reads use the
 * view, so they give the state the real list will have after the commit:</p>
 * <pre>{@code
 * table.getColumns().add(column);
 * boolean contains = table.getColumns().contains(column);  // true
 * }</pre>
 *
 * <p>Elements are read as proxies, so their own pending values are visible too. The queued operations always get the real
 * objects.</p>
 *
 * <h3>Thread Safety:</h3>
 * <p>All operations are synchronized on this list, and the sequence of an operation is taken under the same lock. The view
 * therefore changes in the same order as the commit will change the real list. Iterators work on a snapshot.</p>
 *
 * @param <E> the element type
 * @see EMFOperation
 * @see DeferredEObject
 */
public class DeferredEList<E> implements EList<E> {

    private final EList<E> delegate;
    private final EObject container;
    private final EObject owner;
    /** The list feature if it contains its elements, otherwise null. */
    private final EReference containment;
    private final EStructuralFeature feature;
    private final OperationQueue queue;

    /** The list as it will be after the commit, null while there is no pending write. */
    private List<E> view;

    /**
     * Create a deferred EList wrapper.
     *
     * @param delegate the actual EMF list
     * @param container the containing EObject
     * @param feature the structural feature
     * @param queue the operation queue
     */
    public DeferredEList(EList<E> delegate, EObject container, EStructuralFeature feature, OperationQueue queue) {
        this(delegate, container, container, feature, queue);
    }

    /**
     * @param owner the object that rules see as the owner of the list, the proxy of the container
     */
    DeferredEList(EList<E> delegate, EObject container, EObject owner, EStructuralFeature feature, OperationQueue queue) {
        this.owner = owner;
        this.containment = feature instanceof EReference reference && reference.isContainment() ? reference : null;
        this.delegate = delegate;
        this.container = container;
        this.feature = feature;
        this.queue = queue;
    }

    // ==================== Write Operations (Deferred) ====================

    @Override
    public synchronized boolean add(E element) {
        return insert(-1, element);
    }

    @Override
    public synchronized void add(int index, E element) {
        insert(index, element);
    }

    private boolean insert(int index, E element) {
        E unwrapped = unwrap(element);
        if (isContained(unwrapped)) {
            return false;
        }
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            if (index < 0) {
                append(element);
            } else {
                List<E> pending = pendingView();
                pending.add(Math.min(index, pending.size()), element);
            }
            trackContainer(unwrapped, owner, sequence);
        }
        queue.add(new EMFOperation.AddToListOp(container, feature, unwrapped, index, sequence));
        return true;
    }

    @Override
    public synchronized boolean addAll(Collection<? extends E> collection) {
        return insertAll(-1, collection);
    }

    @Override
    public synchronized boolean addAll(int index, Collection<? extends E> collection) {
        return insertAll(index, collection);
    }

    private boolean insertAll(int index, Collection<? extends E> collection) {
        if (collection == null || collection.isEmpty()) {
            return false;
        }
        List<E> added = new ArrayList<>(collection.size());
        for (E element : collection) {
            if (!isContained(unwrap(element))) {
                added.add(element);
            }
        }
        if (added.isEmpty()) {
            return false;
        }
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            List<E> pending = pendingView();
            pending.addAll(index < 0 || index > pending.size() ? pending.size() : index, added);
            added.forEach(element -> trackContainer(unwrap(element), owner, sequence));
        }
        queue.add(new EMFOperation.AddAllToListOp(container, feature, unwrapAll(added), index, sequence));
        return true;
    }

    @Override
    public synchronized boolean remove(Object element) {
        int index = indexOf(element);
        if (index < 0) {
            return false;
        }
        remove(index);
        return true;
    }

    @Override
    public synchronized E remove(int index) {
        E element = get(index);
        E unwrapped = unwrap(element);
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            pendingView().remove(index);
            trackContainer(unwrapped, null, sequence);
        }
        queue.add(new EMFOperation.RemoveFromListOp(container, feature, unwrapped, sequence));
        return element;
    }

    @Override
    public synchronized boolean removeAll(Collection<?> collection) {
        if (collection == null || collection.isEmpty()) {
            return false;
        }
        return removeMatching(element -> containsEither(collection, element));
    }

    @Override
    public synchronized boolean retainAll(Collection<?> collection) {
        return removeMatching(element -> !containsEither(collection, element));
    }

    private boolean removeMatching(java.util.function.Predicate<E> condition) {
        List<E> removed = new ArrayList<>(snapshot());
        removed.removeIf(condition.negate());
        if (removed.isEmpty()) {
            return false;
        }
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            pendingView().removeIf(condition);
            removed.forEach(element -> trackContainer(unwrap(element), null, sequence));
        }
        queue.add(new EMFOperation.RemoveAllFromListOp(container, feature, unwrapAll(removed), sequence));
        return true;
    }

    /** The collection of the caller can hold proxies or real objects, and it can compare them by identity. */
    private boolean containsEither(Collection<?> collection, E element) {
        return collection.contains(element) || collection.contains(unwrap(element));
    }

    @Override
    public synchronized void clear() {
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            List<E> pending = pendingView();
            pending.forEach(element -> trackContainer(unwrap(element), null, sequence));
            pending.clear();
        }
        queue.add(new EMFOperation.ClearListOp(container, feature, sequence));
    }

    @Override
    public synchronized E set(int index, E element) {
        E old = get(index);
        E unwrapped = unwrap(element);
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            pendingView().set(index, element);
            if (unwrap(old) != unwrapped) {
                trackContainer(unwrap(old), null, sequence);
                trackContainer(unwrapped, owner, sequence);
            }
        }
        queue.add(new EMFOperation.SetListElementOp(container, feature, index, unwrapped, sequence));
        return old;
    }

    @Override
    public synchronized void move(int newPosition, E element) {
        int oldPosition = indexOf(element);
        if (oldPosition >= 0) {
            move(newPosition, oldPosition);
        }
    }

    @Override
    public synchronized E move(int newPosition, int oldPosition) {
        E element = get(oldPosition);
        long sequence = queue.nextSequence();
        if (queue.isDeferredMode()) {
            List<E> pending = pendingView();
            pending.add(newPosition, pending.remove(oldPosition));
        }
        queue.add(new EMFOperation.MoveListElementOp(container, feature, newPosition, oldPosition, sequence));
        return element;
    }

    // ==================== Read Operations ====================

    @Override
    public int size() {
        return snapshot().size();
    }

    @Override
    public boolean isEmpty() {
        return snapshot().isEmpty();
    }

    @Override
    public boolean contains(Object element) {
        return indexOf(element) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        for (Object element : collection) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public E get(int index) {
        return snapshot().get(index);
    }

    @Override
    public int indexOf(Object element) {
        return unwrapAll(snapshot()).indexOf(unwrap(element));
    }

    @Override
    public int lastIndexOf(Object element) {
        return unwrapAll(snapshot()).lastIndexOf(unwrap(element));
    }

    @Override
    public Object[] toArray() {
        return snapshot().toArray();
    }

    @Override
    public <T> T[] toArray(T[] array) {
        return snapshot().toArray(array);
    }

    @Override
    public Iterator<E> iterator() {
        return snapshot().iterator();
    }

    @Override
    public ListIterator<E> listIterator() {
        return snapshot().listIterator();
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return snapshot().listIterator(index);
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        return snapshot().subList(fromIndex, toIndex);
    }

    // ==================== Lifecycle Methods ====================

    /**
     * Forget the pending state.
     *
     * <p>Called after the operations are committed to the real EMF list. From then on, reads use the real list.</p>
     */
    public synchronized void clearPendingState() {
        view = null;
    }

    // ==================== Helper Methods ====================

    /**
     * Get the view for a write. An element that was added to another parent since then is dropped first, because the commit
     * will have moved it by the time it applies this write.
     */
    private List<E> pendingView() {
        view = snapshot();
        return view;
    }

    /** Add to the end without copying the list, large lists are filled with single adds. */
    private void append(E element) {
        if (view == null) {
            view = snapshot();
        }
        view.add(element);
    }

    private synchronized List<E> snapshot() {
        List<E> source = view != null ? view : delegate;
        List<E> result = new ArrayList<>(source.size() + 1);
        for (E element : source) {
            if (containment == null || isContained(unwrap(element))) {
                result.add(queue.toProxy(element));
            }
        }
        return result;
    }

    private boolean isContained(E unwrapped) {
        return containment != null && unwrapped instanceof EObject child && queue.isContained(child, owner, containment);
    }

    private void trackContainer(Object child, EObject parent, long sequence) {
        if (containment != null) {
            queue.setPendingContainer(child, parent, containment, sequence);
        }
    }

    @SuppressWarnings("unchecked")
    private E unwrap(Object element) {
        return (E) DeferredEObject.unwrap(element);
    }

    private List<E> unwrapAll(Collection<? extends E> collection) {
        List<E> result = new ArrayList<>(collection.size());
        for (E element : collection) {
            result.add(unwrap(element));
        }
        return result;
    }
}
