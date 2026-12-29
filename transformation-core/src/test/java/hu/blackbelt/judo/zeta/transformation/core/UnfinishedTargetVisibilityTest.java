package hu.blackbelt.judo.zeta.transformation.core;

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

import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;
import org.junit.jupiter.api.*;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A rule must never see a target that another thread is still filling.
 *
 * <p>{@code createTarget()} registers the new element (XMI ID index, in-progress maps) before the rule has set anything on
 * it. The lookups that run before the per-rule lock returned that element to other threads, which then read {@code null}
 * from it and stored the {@code null} in the model. No error was reported.</p>
 *
 * <p>The tests hold the owner rule between {@code createTarget()} and its first setter, so the result does not depend on
 * timing.</p>
 */
@DisplayName("Unfinished targets are not visible to other threads")
class UnfinishedTargetVisibilityTest {

    static CountDownLatch created;
    static CountDownLatch otherCreated;
    static final List<String> namesSeen = new CopyOnWriteArrayList<>();

    private ResourceSet sourceResourceSet;
    private ResourceSet targetResourceSet;
    private EPackage sourcePackage;

    @BeforeEach
    void setUp() {
        Resource.Factory.Registry.INSTANCE.getExtensionToFactoryMap().put("*", new XMIResourceFactoryImpl());
        sourceResourceSet = new ResourceSetImpl();
        targetResourceSet = new ResourceSetImpl();
        targetResourceSet.createResource(URI.createURI("test://target.xmi"));
        sourcePackage = EcoreFactory.eINSTANCE.createEPackage();
        sourcePackage.setName("source");
        sourceResourceSet.createResource(URI.createURI("test://source.xmi")).getContents().add(sourcePackage);
        created = new CountDownLatch(1);
        otherCreated = new CountDownLatch(1);
        namesSeen.clear();
    }

    @RepeatedTest(5)
    @DisplayName("equivalent(source, ruleName) waits for a rule running in another thread")
    void equivalentByNameWaits() {
        sourceClassWithReader();
        transform(EagerOwner.class, ReadByName.class);
        assertEquals(List.of("Owner"), namesSeen);
    }

    @RepeatedTest(5)
    @DisplayName("equivalent(source, type) waits for a rule running in another thread")
    void equivalentByTypeWaits() {
        sourceClassWithReader();
        transform(EagerOwner.class, ReadByType.class);
        assertEquals(List.of("Owner"), namesSeen);
    }

    @RepeatedTest(5)
    @DisplayName("equivalent() waits for a @Lazy rule running in another thread")
    void equivalentOfLazyRuleWaits() {
        sourceClassWithReader();
        transform(LazyOwner.class, ReadByName.class);
        assertEquals(List.of("Owner"), namesSeen);
    }

    @RepeatedTest(5)
    @DisplayName("A guard evaluated while the rule already runs does not reject the source")
    void lateGuardEvaluationDoesNotReject() {
        sourceClassWithReader();
        transform(GuardedOwner.class, ReadByType.class);
        assertEquals(List.of("Owner"), namesSeen);
    }

    @RepeatedTest(5)
    @DisplayName("Two rules that need each other in two threads finish without a timeout")
    void cycleBetweenThreadsDoesNotDeadlock() {
        for (String name : List.of("A", "B")) {
            EClass c = EcoreFactory.eINSTANCE.createEClass();
            c.setName(name);
            sourcePackage.getEClassifiers().add(c);
        }
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> transform(Cycle.class));

        EPackage target = (EPackage) targetResourceSet.getResources().get(0).getContents().get(0);
        EClass a = (EClass) target.getEClassifier("A");
        EClass b = (EClass) target.getEClassifier("B");
        assertSame(b, a.getEStructuralFeature("other").getEType());
        assertSame(a, b.getEStructuralFeature("other").getEType());
    }

    @Test
    @DisplayName("Targets created before the parallel phase are written through the queue, and are real objects afterwards")
    void targetsCreatedBeforeTheParallelPhaseAreDeferred() {
        TransformationContext ctx = context(PackageRule.class);
        EPackage early = ctx.equivalent(sourcePackage, "Package");
        ctx.setAttribute("early", early);

        ctx.enableStaging();
        ctx.enableDeferredWrites();
        ((EPackage) ctx.equivalent(sourcePackage, "Package")).getEClassifiers().add(EcoreFactory.eINSTANCE.createEClass());
        ((EPackage) ctx.getAttribute("early")).getEClassifiers().add(EcoreFactory.eINSTANCE.createEClass());
        assertEquals(0, early.getEClassifiers().size(), "the real object must not change before the commit");

        ctx.commitDeferredOperations();
        ctx.commitStagedElements();
        ctx.unwrapAllProxiesInModel();
        ctx.disableDeferredWrites();
        ctx.disableStaging();
        assertEquals(2, early.getEClassifiers().size());
        assertSame(early, ctx.equivalent(sourcePackage, "Package"));
        assertSame(early, ctx.getAttribute("early"));
    }

    @Test
    @DisplayName("An element read back from a list has the values that were set on it")
    void elementReadBackFromListHasItsPendingValues() {
        TransformationContext ctx = context(PackageRule.class);
        ctx.enableStaging();
        ctx.enableDeferredWrites();
        EPackage pkg = ctx.createTarget(EPackage.class);
        EClass cls = ctx.createTarget(EClass.class);
        cls.setName("Owner");
        pkg.getEClassifiers().add(cls);

        assertEquals("Owner", pkg.getEClassifiers().get(0).getName());
        assertTrue(pkg.getEClassifiers().contains(cls));
        assertEquals(0, pkg.getEClassifiers().indexOf(cls));
        assertEquals(0, pkg.getEClassifiers().indexOf(
                hu.blackbelt.judo.zeta.transformation.core.deferred.DeferredEObject.unwrap(cls)));
        pkg.getEClassifiers().remove(cls);
        assertTrue(pkg.getEClassifiers().isEmpty());
    }

    @Test
    @DisplayName("The container of an element is visible before the commit, for new and for earlier parents")
    void containerIsVisibleBeforeTheCommit() {
        TransformationContext ctx = context(PackageRule.class);
        EPackage early = ctx.equivalent(sourcePackage, "Package");
        EClass earlyChild = ctx.createTarget(EClass.class);
        early.getEClassifiers().add(earlyChild);

        ctx.enableStaging();
        ctx.enableDeferredWrites();
        EPackage parent = ctx.equivalent(sourcePackage, "Package");
        EClass child = ctx.createTarget(EClass.class);
        parent.getEClassifiers().add(child);
        EAttribute attribute = ctx.createTarget(EAttribute.class);
        child.getEStructuralFeatures().add(attribute);

        assertSame(parent, child.eContainer());
        assertSame(parent, child.getEPackage());
        assertSame(child, attribute.eContainer());
        assertSame(parent, attribute.eContainer().eContainer());
        assertSame(parent, parent.getEClassifiers().get(0).eContainer(), "no way to reach the real parent");

        parent.getEClassifiers().remove(child);
        assertNull(child.eContainer());
        parent.getEClassifiers().add(child);

        ctx.commitDeferredOperations();
        assertSame(parent, child.eContainer());
        assertSame(early, earlyChild.eContainer());
        assertEquals(2, early.getEClassifiers().size());
    }

    private void sourceClassWithReader() {
        EClass owner = EcoreFactory.eINSTANCE.createEClass();
        owner.setName("Owner");
        EAttribute reader = EcoreFactory.eINSTANCE.createEAttribute();
        reader.setName("reader");
        owner.getEStructuralFeatures().add(reader);
        sourcePackage.getEClassifiers().add(owner);
    }

    private void transform(Class<?>... rules) {
        TransformationContext ctx = context(rules);
        TransformationExecutor.builder().registry(ctx.getTransformationRegistry()).context(ctx)
                .parallel(true).parallelThreshold(1).chunkSize(1).build().transform();
    }

    private TransformationContext context(Class<?>... rules) {
        TransformationContext ctx = new TransformationContext(new DualLockingRaceConditionTest.TestModelProvider(),
                sourceResourceSet, targetResourceSet, new ExtensionMethodRegistry());
        ctx.setTargetPackage(EcorePackage.eINSTANCE);
        ctx.registerResource("source", sourceResourceSet);
        ctx.registerResource("target", targetResourceSet);
        TransformationRegistry registry = new TransformationRegistry();
        for (Class<?> rule : rules) {
            registry.register(rule);
        }
        ctx.setTransformationRegistry(registry);
        return ctx;
    }

    static void await(CountDownLatch latch) {
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void pause() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static EClass slowOwner(EClass source, TransformationContext ctx) {
        EClass target = ctx.createTarget(EClass.class);
        created.countDown();
        pause();
        target.setName(source.getName());
        return target;
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class PackageRule {
        @TransformRule(name = "Package")
        @Transform(type = EPackage.class)
        @Lazy
        public TransformFunction<EPackage, EPackage> pkg() {
            return (source, ctx) -> {
                EPackage target = ctx.createTarget(EPackage.class);
                target.setName(source.getName());
                return target;
            };
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class EagerOwner {
        @TransformRule(name = "Owner")
        @Transform(type = EClass.class)
        @Greedy
        public TransformFunction<EClass, EClass> owner() {
            return UnfinishedTargetVisibilityTest::slowOwner;
        }
    }

    /**
     * Guard of the form "not created yet", which ETL transformations use to avoid duplicates. Its result changes when the
     * rule has run: the reader evaluates it before the rule starts and gets the answer after the rule has finished.
     */
    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class GuardedOwner {
        private final CountDownLatch secondGuardCall = new CountDownLatch(1);
        private final CountDownLatch executed = new CountDownLatch(1);
        private final java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();

        @TransformRule(name = "Owner")
        @Transform(type = EClass.class)
        @Greedy
        @Guard(method = "isNotCreatedYet")
        public TransformFunction<EClass, EClass> owner() {
            return (source, ctx) -> {
                EClass target = ctx.createTarget(EClass.class);
                target.setName(source.getName());
                executed.countDown();
                return target;
            };
        }

        public boolean isNotCreatedYet(EObject source, TransformationContext ctx) {
            if (calls.incrementAndGet() == 1) {
                created.countDown();
                await(secondGuardCall);
                return true;
            }
            secondGuardCall.countDown();
            await(executed);
            return false;
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class LazyOwner {
        @TransformRule(name = "Owner")
        @Transform(type = EClass.class)
        @Lazy
        public TransformFunction<EClass, EClass> owner() {
            return UnfinishedTargetVisibilityTest::slowOwner;
        }

        @TransformRule(name = "Starter")
        @Transform(type = EClass.class)
        @Greedy
        public TransformFunction<EClass, EPackage> starter() {
            return (source, ctx) -> {
                ctx.equivalent(source, "Owner");
                return ctx.createTarget(EPackage.class);
            };
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class ReadByName {
        @TransformRule(name = "Reader")
        @Transform(type = EAttribute.class)
        @Greedy
        public TransformFunction<EAttribute, EAttribute> reader() {
            return (source, ctx) -> {
                await(created);
                EClass owner = ctx.equivalent(source.eContainer(), "Owner");
                namesSeen.add(String.valueOf(owner.getName()));
                return ctx.createTarget(EAttribute.class);
            };
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class ReadByType {
        @TransformRule(name = "Reader")
        @Transform(type = EAttribute.class)
        @Greedy
        public TransformFunction<EAttribute, EAttribute> reader() {
            return (source, ctx) -> {
                await(created);
                EClass owner = ctx.equivalent(source.eContainer(), EClass.class);
                namesSeen.add(String.valueOf(owner.getName()));
                return ctx.createTarget(EAttribute.class);
            };
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EPackage.class)
    public static class Cycle {
        @TransformRule(name = "Package")
        @Transform(type = EPackage.class)
        @Greedy
        public TransformFunction<EPackage, EPackage> pkg() {
            return (source, ctx) -> {
                EPackage target = ctx.createTarget(EPackage.class);
                target.setName(source.getName());
                ctx.addToResource(target);
                return target;
            };
        }

        @TransformRule(name = "Class")
        @Transform(type = EClass.class)
        @Greedy
        public TransformFunction<EClass, EClass> cls() {
            return (source, ctx) -> {
                EClass target = ctx.createTarget(EClass.class);
                target.setName(source.getName());
                boolean first = "A".equals(source.getName());
                (first ? created : otherCreated).countDown();
                await(first ? otherCreated : created);

                EClass other = ctx.equivalent(source.getEPackage().getEClassifier(first ? "B" : "A"), "Class");
                EReference reference = EcoreFactory.eINSTANCE.createEReference();
                reference.setName("other");
                reference.setEType(hu.blackbelt.judo.zeta.transformation.core.deferred.DeferredEObject.unwrap(other));
                target.getEStructuralFeatures().add(reference);
                EPackage owner = ctx.equivalent(source.getEPackage(), "Package");
                owner.getEClassifiers().add(target);
                return target;
            };
        }
    }
}
