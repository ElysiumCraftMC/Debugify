package dev.isxander.debugify.test;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Accesses private Minecraft members using their intermediary
 * names, so the tests work in both development and production.
 */
public class Reflect {
    private static final MappingResolver MAPPINGS = FabricLoader.getInstance().getMappingResolver();

    @SuppressWarnings("unchecked")
    public static <T> T call(Class<?> owner, Object instance, String name, String descriptor, Class<?>[] types, Object... args) {
        try {
            Method method = owner.getDeclaredMethod(MAPPINGS.mapMethodName("intermediary", intermediaryName(owner), name, descriptor), types);
            method.setAccessible(true);
            return (T) method.invoke(instance, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Class<?> owner, Object instance, String name, String descriptor) {
        try {
            Field field = owner.getDeclaredField(MAPPINGS.mapFieldName("intermediary", intermediaryName(owner), name, descriptor));
            field.setAccessible(true);
            return (T) field.get(instance);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void set(Class<?> owner, Object instance, String name, String descriptor, Object value) {
        try {
            Field field = owner.getDeclaredField(MAPPINGS.mapFieldName("intermediary", intermediaryName(owner), name, descriptor));
            field.setAccessible(true);
            field.set(instance, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String intermediaryName(Class<?> owner) {
        return MAPPINGS.unmapClassName("intermediary", owner.getName());
    }
}
