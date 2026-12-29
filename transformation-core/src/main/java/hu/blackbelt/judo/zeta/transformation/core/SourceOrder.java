package hu.blackbelt.judo.zeta.transformation.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gives the methods of a class in the order of the source file.
 *
 * <p>{@link Class#getDeclaredMethods()} has no defined order, it can change with each start of the JVM. The order of the rules
 * decides the order of the created elements, and which rule is used if more than one matches. The compiler writes the methods
 * to the class file in the order of the source, so this class reads the order from there.</p>
 */
final class SourceOrder {

    private static final Logger LOG = LoggerFactory.getLogger(SourceOrder.class);

    private static final int CLASS_FILE_MAGIC = 0xCAFEBABE;

    private SourceOrder() {
    }

    /**
     * Get the declared methods of the class in source order. Methods that are not in the class file, and all methods if the
     * class file cannot be read, are ordered by name.
     */
    static List<Method> methodsOf(Class<?> type) {
        return sort(type.getDeclaredMethods(), positionsInClassFile(type));
    }

    static List<Method> sort(Method[] methods, Map<String, Integer> positions) {
        List<Method> sorted = new ArrayList<>(Arrays.asList(methods));
        sorted.sort(Comparator.comparing((Method method) -> positions.getOrDefault(signature(method), Integer.MAX_VALUE))
                .thenComparing(Method::getName)
                .thenComparing(SourceOrder::signature));
        return sorted;
    }

    static Map<String, Integer> positionsInClassFile(Class<?> type) {
        String file = type.getName().substring(type.getName().lastIndexOf('.') + 1) + ".class";
        return positions(type.getName(), type.getResourceAsStream(file));
    }

    /**
     * @param classFile the content of the class file, null if it was not found. It is closed.
     * @return the position of each method, empty if the class file cannot be read
     */
    static Map<String, Integer> positions(String typeName, InputStream classFile) {
        if (classFile == null) {
            LOG.warn("No class file found for {}, its rules are ordered by method name", typeName);
            return Map.of();
        }
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(classFile))) {
            return readMethods(in);
        } catch (IOException | IndexOutOfBoundsException e) {
            LOG.warn("Cannot read the class file of {}, its rules are ordered by method name", typeName, e);
            return Map.of();
        }
    }

    private static String signature(Method method) {
        return method.getName() + MethodType.methodType(method.getReturnType(), method.getParameterTypes()).toMethodDescriptorString();
    }

    /** Reads the class file up to the methods, see chapter 4 of the Java Virtual Machine Specification. */
    private static Map<String, Integer> readMethods(DataInputStream in) throws IOException {
        if (in.readInt() != CLASS_FILE_MAGIC) {
            throw new IOException("Not a class file");
        }
        in.skipNBytes(4); // version
        String[] texts = readConstantPool(in);
        in.skipNBytes(6); // access flags, this class, super class
        in.skipNBytes(2L * in.readUnsignedShort()); // interfaces
        int fields = in.readUnsignedShort();
        for (int i = 0; i < fields; i++) {
            in.skipNBytes(6); // access flags, name, descriptor
            skipAttributes(in);
        }
        Map<String, Integer> positions = new HashMap<>();
        int methods = in.readUnsignedShort();
        for (int i = 0; i < methods; i++) {
            in.skipNBytes(2); // access flags
            positions.put(texts[in.readUnsignedShort()] + texts[in.readUnsignedShort()], i);
            skipAttributes(in);
        }
        return positions;
    }

    private static String[] readConstantPool(DataInputStream in) throws IOException {
        String[] texts = new String[in.readUnsignedShort()];
        for (int i = 1; i < texts.length; i++) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1 -> texts[i] = in.readUTF();
                case 3, 4, 9, 10, 11, 12, 17, 18 -> in.skipNBytes(4);
                case 5, 6 -> {
                    in.skipNBytes(8);
                    i++; // long and double take two entries
                }
                case 7, 8, 16, 19, 20 -> in.skipNBytes(2);
                case 15 -> in.skipNBytes(3);
                default -> throw new IOException("Unknown constant pool tag " + tag);
            }
        }
        return texts;
    }

    private static void skipAttributes(DataInputStream in) throws IOException {
        int attributes = in.readUnsignedShort();
        for (int i = 0; i < attributes; i++) {
            in.skipNBytes(2); // name
            in.skipNBytes(Integer.toUnsignedLong(in.readInt()));
        }
    }
}
