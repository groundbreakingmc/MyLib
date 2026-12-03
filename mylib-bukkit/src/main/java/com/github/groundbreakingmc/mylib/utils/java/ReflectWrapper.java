package com.github.groundbreakingmc.mylib.utils.java;

import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * A method, constructor or field access found by reflection, called through a method handle.
 *
 * @param <T> the type of the result
 */
@ToString
public final class ReflectWrapper<T> {

    private final MethodHandle handle;

    private ReflectWrapper(MethodHandle handle) {
        this.handle = handle;
    }

    /**
     * Calls the method, constructor or field access.
     *
     * @param args the arguments, with the instance first for an instance method or field
     * @return the result, or {@code null} for a {@code void} method or a field write
     * @throws RuntimeException if the call throws anything
     */
    @SuppressWarnings("unchecked")
    public @Nullable T invoke(@NotNull Object... args) {
        try {
            return (T) this.handle.invokeWithArguments(args);
        } catch (final Throwable th) {
            throw new RuntimeException("Failed to invoke handle", th);
        }
    }

    /**
     * Wraps a method, making it accessible first.
     *
     * @param method the method
     * @param <T>    the return type
     * @return the wrapper
     * @throws RuntimeException if the method cannot be made accessible
     */
    public static <T> @NotNull ReflectWrapper<T> unreflect(@NotNull Method method) {
        try {
            method.setAccessible(true);
            final MethodHandle handle = MethodHandles.lookup().unreflect(method);
            return new ReflectWrapper<>(handle);
        } catch (final IllegalAccessException e) {
            throw new RuntimeException("Cannot access method: " + method, e);
        }
    }

    /**
     * Wraps an access to a field, making it accessible first.
     *
     * @param field      the field
     * @param accessMode how the field is accessed, such as {@link VarHandle.AccessMode#GET}
     * @param <T>        the type of the result
     * @return the wrapper
     * @throws RuntimeException if the field cannot be made accessible
     */
    public static <T> @NotNull ReflectWrapper<T> unreflect(@NotNull Field field, @NotNull VarHandle.AccessMode accessMode) {
        try {
            field.setAccessible(true);
            final MethodHandle handle = MethodHandles.lookup().unreflectVarHandle(field).toMethodHandle(accessMode);
            return new ReflectWrapper<>(handle);
        } catch (final IllegalAccessException e) {
            throw new RuntimeException("Cannot access field getter: " + field, e);
        }
    }

    /**
     * Wraps a constructor, making it accessible first.
     *
     * @param constructor the constructor
     * @param <T>         the type of the new instance
     * @return the wrapper
     * @throws RuntimeException if the constructor cannot be made accessible
     */
    public static <T> @NotNull ReflectWrapper<T> unreflect(@NotNull Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
            final MethodHandle handle = MethodHandles.lookup().unreflectConstructor(constructor);
            return new ReflectWrapper<>(handle);
        } catch (final IllegalAccessException e) {
            throw new RuntimeException("Cannot access constructor: " + constructor, e);
        }
    }

    /**
     * Starts a builder that finds a constructor.
     *
     * @param <T> the type of the new instance
     * @return the builder
     */
    public static <T> @NotNull Builder<T> constructorBuilder() {
        return new Builder<>(Builder.Types.CONSTRUCTOR);
    }

    /**
     * Starts a builder that finds a method.
     *
     * @param <T> the return type
     * @return the builder
     */
    public static <T> @NotNull Builder<T> methodBuilder() {
        return new Builder<>(Builder.Types.METHOD);
    }

    /**
     * Starts a builder that finds a field.
     *
     * @param accessMode how the field is accessed, such as {@link VarHandle.AccessMode#GET}
     * @param <T>        the type of the result
     * @return the builder
     */
    public static <T> @NotNull Builder<T> fieldBuilder(@NotNull VarHandle.AccessMode accessMode) {
        return new Builder<>(accessMode);
    }

    /**
     * Finds a declared member of a class by name and parameter types.
     *
     * @param <T> the type of the result
     */
    public static final class Builder<T> {

        private final Types wrapperType;
        private final VarHandle.AccessMode accessMode;

        private Class<?> targetClass;
        private String name;
        private Class<?>[] parameterTypes = new Class<?>[0];

        private Builder(Types wrapperType) {
            this.wrapperType = wrapperType;
            this.accessMode = null;
        }

        private Builder(VarHandle.AccessMode accessMode) {
            this.wrapperType = Types.FIELD;
            this.accessMode = accessMode;
        }

        /**
         * Sets the class that declares the member.
         *
         * @param targetClass the class
         * @return this builder
         */
        public @NotNull Builder<T> target(@NotNull Class<?> targetClass) {
            this.targetClass = targetClass;
            return this;
        }

        /**
         * Sets the name of the method or field.
         *
         * @param name the name
         * @return this builder
         */
        public @NotNull Builder<T> name(@NotNull String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the parameter types of the method or constructor. None are set by default.
         *
         * @param parameterTypes the parameter types
         * @return this builder
         * @throws IllegalStateException if this builder finds a field
         */
        public @NotNull Builder<T> parameterTypes(@NotNull Class<?>... parameterTypes) {
            if (this.wrapperType == Types.FIELD) {
                throw new IllegalStateException("Can not specify parameter types for field builder!");
            }
            this.parameterTypes = parameterTypes;
            return this;
        }

        /**
         * Finds the member and wraps it.
         *
         * @return the wrapper
         * @throws IllegalStateException if the class, or the name of a method or field, is not set
         * @throws RuntimeException      if the member is not found or cannot be made accessible
         */
        public @NotNull ReflectWrapper<T> build() {
            if (this.targetClass == null) {
                throw new IllegalStateException("Target class must be specified");
            }

            if ((this.wrapperType == Types.METHOD || this.wrapperType == Types.FIELD) && this.name == null) {
                throw new IllegalStateException("Name must be specified for method or field wrapper");
            }

            try {
                final MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(this.targetClass, MethodHandles.lookup());
                return switch (this.wrapperType) {
                    case CONSTRUCTOR -> {
                        final Constructor<?> constructor = this.targetClass.getDeclaredConstructor(this.parameterTypes);
                        constructor.setAccessible(true);
                        yield new ReflectWrapper<>(lookup.unreflectConstructor(constructor));
                    }
                    case METHOD -> {
                        final Method method = this.targetClass.getDeclaredMethod(this.name, this.parameterTypes);
                        method.setAccessible(true);
                        yield new ReflectWrapper<>(lookup.unreflect(method));
                    }
                    case FIELD -> {
                        final Field field = this.targetClass.getDeclaredField(this.name);
                        field.setAccessible(true);
                        yield new ReflectWrapper<>(lookup.unreflectVarHandle(field).toMethodHandle(this.accessMode));
                    }
                };
            } catch (final Throwable e) {
                throw new RuntimeException("Failed to build ReflectWrapper", e);
            }
        }

        /**
         * What a builder finds.
         */
        public enum Types {
            CONSTRUCTOR,
            METHOD,
            FIELD;
        }
    }
}
