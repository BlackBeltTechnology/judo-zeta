package hu.blackbelt.judo.zeta.transformation.core;

import hu.blackbelt.judo.zeta.annotation.Transform;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("The order of the rules does not depend on Class.getDeclaredMethods()")
class TransformationRegistryRuleOrderTest {

    @Test
    void rulesAreInSourceOrder() {
        TransformationRegistry registry = new TransformationRegistry();
        registry.register(SecondRules.class);
        registry.register(FirstRules.class);
        assertEquals(List.of("A rule of gamma", "Z rule of alpha", "M rule of beta", "Rule of the other class"),
                registry.getOrderedEagerRules().stream().map(TransformRuleDescriptor::getName).toList());
    }

    /** The JVM decides the order of the methods, so one run cannot show the problem. The test shuffles them instead. */
    @Test
    void anyMethodOrderGivesTheSameResult() {
        Map<String, Integer> positions = SourceOrder.positionsInClassFile(Overloads.class);
        assertSameForAnyOrder(positions);
        assertEquals(List.of("create()", "same(String)", "same(Integer)", "other()", "same(String,Integer)"),
                sourceOrder(Overloads.class));
    }

    @Test
    void rulesAreGroupedBySourceType() {
        TransformationRegistry registry = new TransformationRegistry();
        registry.register(MixedTypes.class);
        assertEquals(List.of("Class 1", "Class 2", "Package"),
                registry.getOrderedEagerRules().stream().map(TransformRuleDescriptor::getName).toList());
    }

    @Test
    void withoutClassFileTheMethodNameDecides() {
        assertSameForAnyOrder(Map.of());
        assertEquals(List.of("a", "a$"), SourceOrder.sort(SimilarNames.class.getDeclaredMethods(), Map.of()).stream()
                .filter(method -> !method.isSynthetic()).map(Method::getName).toList());
    }

    @Test
    void damagedClassFileIsReported() {
        // magic, version, empty constant pool, access flags, this, super, no interfaces, no fields, one method with name 65535
        byte[] damaged = {(byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                0, 1, 0, 0, (byte) 0xFF, (byte) 0xFF, 0, 1, 0, 0};
        assertEquals(Map.of(), SourceOrder.positions("Damaged", new ByteArrayInputStream(damaged)));
        assertEquals(Map.of(), SourceOrder.positions("Truncated", new ByteArrayInputStream(damaged, 0, 12)));
        assertEquals(Map.of(), SourceOrder.positions("Missing", null));
    }

    @Test
    @DisplayName("Constants that take two entries, fields and lambdas are skipped correctly")
    void classFileWithAllKindsOfEntries() {
        assertEquals(List.of("zebra()", "apple()", "mango()"),
                sourceOrder(ManyConstants.class));
    }

    private static void assertSameForAnyOrder(Map<String, Integer> positions) {
        List<Method> methods = new ArrayList<>(Arrays.asList(Overloads.class.getDeclaredMethods()));
        List<Method> expected = SourceOrder.sort(methods.toArray(new Method[0]), positions);
        assertEquals(methods.size(), expected.size());
        Random random = new Random(1);
        for (int i = 0; i < 50; i++) {
            Collections.shuffle(methods, random);
            assertEquals(expected, SourceOrder.sort(methods.toArray(new Method[0]), positions));
        }
    }

    /** Without the methods that the compiler or the coverage tool adds. */
    private static List<String> sourceOrder(Class<?> type) {
        return SourceOrder.methodsOf(type).stream().filter(method -> !method.isSynthetic())
                .map(TransformationRegistryRuleOrderTest::describe).toList();
    }

    private static String describe(Method method) {
        return method.getName() + Arrays.stream(method.getParameterTypes()).map(Class::getSimpleName)
                .collect(Collectors.joining(",", "(", ")"));
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EClass.class)
    public static class SecondRules {
        @TransformRule(name = "A rule of gamma")
        @Transform(type = EClass.class)
        public TransformFunction<EClass, EClass> gamma() {
            return (source, ctx) -> null;
        }

        @TransformRule(name = "Z rule of alpha")
        @Transform(type = EClass.class)
        public TransformFunction<EClass, EClass> alpha() {
            return (source, ctx) -> null;
        }

        @TransformRule(name = "M rule of beta")
        @Transform(type = EClass.class)
        public TransformFunction<EClass, EClass> beta() {
            return (source, ctx) -> null;
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EClass.class)
    public static class FirstRules {
        @TransformRule(name = "Rule of the other class")
        @Transform(type = EClass.class)
        public TransformFunction<EClass, EClass> aaa() {
            return (source, ctx) -> null;
        }
    }

    @hu.blackbelt.judo.zeta.annotation.TransformationContext(source = EClass.class, target = EClass.class)
    public static class MixedTypes {
        @TransformRule(name = "Class 1")
        @Transform(type = EClass.class)
        public TransformFunction<EClass, EClass> first() {
            return (source, ctx) -> null;
        }

        @TransformRule(name = "Package")
        @Transform(type = EPackage.class)
        public TransformFunction<EPackage, EPackage> second() {
            return (source, ctx) -> null;
        }

        @TransformRule(name = "Class 2")
        @Transform(type = EClass.class)
        public TransformFunction<EClass, EClass> third() {
            return (source, ctx) -> null;
        }
    }

    @SuppressWarnings("unused")
    static class SimilarNames {
        void a$() {
        }

        void a() {
        }
    }

    interface Producer {
        Object create();
    }

    /** Has overloads and a bridge method, which differs only in the return type. */
    static class Overloads implements Producer {
        @Override
        public String create() {
            return "";
        }

        void same(String value) {
        }

        void same(Integer value) {
        }

        void other() {
        }

        void same(String value, Integer other) {
        }
    }

    @SuppressWarnings("unused")
    static class ManyConstants {
        static final long LONG = 1234567890123L;
        static final double DOUBLE = 1.5;
        static final float FLOAT = 2.5f;
        private final String text = "\u0000 \u00e1 text";

        Supplier<String> zebra() {
            return () -> text + LONG;
        }

        double apple() {
            return DOUBLE * FLOAT;
        }

        Supplier<Object> mango() {
            return Object::new;
        }
    }
}
