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

import org.eclipse.emf.ecore.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A read through a proxy gives the state the model will have after the commit. Every test compares the state seen before
 * the commit with the real state after it.
 */
@DisplayName("Reads through proxies before the commit")
class ReadThroughProxyTest {

    private OperationQueue queue;
    private EPackage realParent;
    private EPackage parent;
    private EPackage otherParent;
    private EClass realA;
    private EClass a;
    private EClass b;
    private EClass c;

    @BeforeEach
    void setUp() {
        queue = new OperationQueue();
        realParent = EcoreFactory.eINSTANCE.createEPackage();
        realA = named("A");
        EClass realB = named("B");
        realParent.getEClassifiers().addAll(List.of(realA, realB));
        queue.enableDeferredMode();
        parent = proxy(realParent);
        otherParent = proxy(EcoreFactory.eINSTANCE.createEPackage());
        a = proxy(realA);
        b = proxy(realB);
        c = proxy(named("C"));
    }

    @Test
    void setReplacesTheElement() {
        parent.getEClassifiers().set(0, c);
        assertNull(a.eContainer());
        assertSame(parent, c.eContainer());
        assertClassifiers(c, b);
    }

    @Test
    void moveChangesTheOrder() {
        parent.getEClassifiers().move(1, 0);
        assertClassifiers(b, a);
    }

    @Test
    void moveOfAnElementChangesTheOrder() {
        parent.getEClassifiers().add(c);
        parent.getEClassifiers().move(0, c);
        assertClassifiers(c, a, b);
    }

    @Test
    void addAtIndexKeepsTheIndex() {
        parent.getEClassifiers().add(0, c);
        assertClassifiers(c, a, b);
    }

    @Test
    void removeByIndex() {
        assertSame(a, parent.getEClassifiers().remove(0));
        assertNull(a.getEPackage());
        assertClassifiers(b);
    }

    @Test
    void removingFromAnotherParentDoesNothing() {
        assertFalse(otherParent.getEClassifiers().remove(a));
        assertFalse(otherParent.getEClassifiers().removeAll(List.of(a, b)));
        assertSame(parent, a.eContainer());
        assertClassifiers(a, b);
    }

    @Test
    void addingToAnotherParentMovesTheElement() {
        otherParent.getEClassifiers().add(a);
        assertSame(otherParent, a.eContainer());
        assertClassifiers(b);
    }

    @Test
    void addingAContainedElementAgainDoesNothing() {
        parent.getEClassifiers().add(a);
        assertClassifiers(a, b);
    }

    @Test
    void retainAllAcceptsRealObjects() {
        Set<EObject> keep = Collections.newSetFromMap(new IdentityHashMap<>());
        keep.add(realA);
        parent.getEClassifiers().retainAll(keep);
        assertClassifiers(a);
    }

    @Test
    void nullAndUnsetAreVisible() {
        a.setName(null);
        assertNull(a.getName());
        EReference reference = proxy(EcoreFactory.eINSTANCE.createEReference());
        reference.setUpperBound(-1);
        reference.eUnset(EcorePackage.Literals.ETYPED_ELEMENT__UPPER_BOUND);
        assertEquals(1, reference.getUpperBound());
        queue.commit();
        assertNull(realA.getName());
        assertEquals(1, DeferredEObject.unwrap(reference).getUpperBound());
    }

    @Test
    void pendingNullIsAppliedToTheRealObject() {
        a.setName(null);
        assertNull(DeferredEObject.unwrapWithPendingValues(a).getName());
    }

    @Test
    void unsetContainerReferenceDetaches() {
        EAnnotation annotation = proxy(EcoreFactory.eINSTANCE.createEAnnotation());
        annotation.setEModelElement(a);
        assertSame(a, annotation.eContainer());
        annotation.eUnset(EcorePackage.Literals.EANNOTATION__EMODEL_ELEMENT);
        assertNull(annotation.eContainer());
        assertNull(annotation.getEModelElement());
        queue.commit();
        assertNull(DeferredEObject.unwrap(annotation).eContainer());
    }

    @Test
    @DisplayName("The container with the latest operation wins, also when it is published first")
    void containerFollowsTheOperationOrder() {
        long first = queue.nextSequence();
        long second = queue.nextSequence();
        queue.setPendingContainer(DeferredEObject.unwrap(c), otherParent, EcorePackage.Literals.EPACKAGE__ECLASSIFIERS, second);
        queue.setPendingContainer(DeferredEObject.unwrap(c), parent, EcorePackage.Literals.EPACKAGE__ECLASSIFIERS, first);
        assertSame(otherParent, c.eContainer());
    }

    private void assertClassifiers(EClassifier... expected) {
        List<EClassifier> seen = new ArrayList<>(parent.getEClassifiers());
        assertEquals(names(List.of(expected)), names(seen), "before the commit");
        for (int i = 0; i < expected.length; i++) {
            assertSame(expected[i], parent.getEClassifiers().get(i));
            assertEquals(i, parent.getEClassifiers().indexOf(expected[i]));
        }
        List<String> before = names(seen);
        queue.commit();
        DeferredEObject.clearPendingStateIfProxy(parent);
        DeferredEObject.clearPendingStateIfProxy(otherParent);
        assertEquals(before, names(realParent.getEClassifiers()), "after the commit");
        assertEquals(before, names(parent.getEClassifiers()), "through the proxy after the commit");
        queue.disableDeferredMode();
        queue.clear();
        assertEquals(before, names(parent.getEClassifiers()), "through the proxy after the parallel phase");
    }

    private static List<String> names(List<? extends EClassifier> classifiers) {
        return classifiers.stream().map(ENamedElement::getName).toList();
    }

    private static EClass named(String name) {
        EClass eClass = EcoreFactory.eINSTANCE.createEClass();
        eClass.setName(name);
        return eClass;
    }

    private <T extends EObject> T proxy(T real) {
        return DeferredEObject.createProxy(real, queue);
    }
}
