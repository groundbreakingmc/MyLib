package com.github.groundbreakingmc.mylib.reflect;

import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.function.*;

/**
 * Builder facade for creating lambda invocations without try-catch.
 *
 * <p>Prefer {@link HandleLookup}'s one-liner shortcuts for simple cases.
 * Use {@code JavaInvoker} when you need version-conditional fallback signatures
 * ({@link MethodBuilder#orParams}) or want to wrap into a custom
 * {@link FunctionalInterface} ({@link MethodBuilder#as}).
 *
 * <pre>{@code
 * // Simple virtual method:
 * ToIntFunction<Object> getId = JavaInvoker
 *     .virtual(NmsClasses.entity(), "getId", int.class)
 *     .asToIntFunction();
 *
 * // Version-differing signatures (new has extra param):
 * StartRidingFn startRiding = JavaInvoker
 *     .virtual(NmsClasses.entity(), "startRiding", boolean.class,
 *              NmsClasses.entity(), boolean.class, boolean.class)   // primary (new)
 *     .orParams(NmsClasses.entity(), boolean.class)                 // fallback (old)
 *     .as(StartRidingFn.class, "invoke");
 *
 * // Static no-arg int method:
 * IntSupplier nextId = JavaInvoker
 *     .staticMethod(NmsClasses.entity(), "nextEntityId", int.class)
 *     .asIntSupplier();
 * }</pre>
 */
public final class JavaInvoker {

    private JavaInvoker() {
    }

    /**
     * Starts a builder for an instance method.
     *
     * @param owner      the class that declares the method
     * @param name       the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @return the builder
     */
    public static @NotNull MethodBuilder virtual(@NotNull Class<?> owner, @NotNull String name, @NotNull Class<?> returnType, @NotNull Class<?>... params) {
        return new MethodBuilder(owner, name, returnType, params, MethodKind.VIRTUAL);
    }

    /**
     * Starts a builder for a static method.
     *
     * @param owner      the class that declares the method
     * @param name       the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @return the builder
     */
    public static @NotNull MethodBuilder staticMethod(@NotNull Class<?> owner, @NotNull String name, @NotNull Class<?> returnType, @NotNull Class<?>... params) {
        return new MethodBuilder(owner, name, returnType, params, MethodKind.STATIC);
    }

    /**
     * Starts a builder for a constructor.
     *
     * @param owner  the class to construct
     * @param params the parameter types
     * @return the builder
     */
    public static @NotNull MethodBuilder constructor(@NotNull Class<?> owner, @NotNull Class<?>... params) {
        return new MethodBuilder(owner, "<init>", owner, params, MethodKind.CONSTRUCTOR);
    }

    /**
     * Starts a builder for an instance field.
     *
     * @param owner the class that declares the field
     * @param name  the field name
     * @param type  the field type
     * @return the builder
     */
    public static @NotNull FieldBuilder field(@NotNull Class<?> owner, @NotNull String name, @NotNull Class<?> type) {
        return new FieldBuilder(owner, name, type, false);
    }

    /**
     * Starts a builder for a static field.
     *
     * @param owner the class that declares the field
     * @param name  the field name
     * @param type  the field type
     * @return the builder
     */
    public static @NotNull FieldBuilder staticField(@NotNull Class<?> owner, @NotNull String name, @NotNull Class<?> type) {
        return new FieldBuilder(owner, name, type, true);
    }

    // ── Method builder ────────────────────────────────────────────────────────

    /**
     * Finds a method or constructor and turns it into a handle or a lambda. Each terminal method looks
     * it up again, so keep its result instead of calling it repeatedly.
     */
    public static final class MethodBuilder {

        private final Class<?> owner;
        private final String name;
        private final Class<?> returnType;
        private final Class<?>[] params;
        private final MethodKind kind;
        private Class<?>[] fallbackParams;

        private MethodBuilder(Class<?> owner, String name, Class<?> returnType,
                              Class<?>[] params, MethodKind kind) {
            this.owner = owner;
            this.name = name;
            this.returnType = returnType;
            this.params = params;
            this.kind = kind;
        }

        /**
         * Sets the parameter types to try if the method with the primary ones is not found. The lambda
         * still takes the primary parameters; the trailing ones the fallback lacks are dropped via
         * {@link MethodHandles#dropArguments}.
         *
         * <pre>{@code
         * // primary:  startRiding(Entity, boolean, boolean)
         * // fallback: startRiding(Entity, boolean)
         * JavaInvoker.virtual(..., NmsClasses.entity(), boolean.class, boolean.class)
         *            .orParams(NmsClasses.entity(), boolean.class)
         * }</pre>
         *
         * @param fallback the parameter types of the fallback signature
         * @return this builder
         */
        public @NotNull MethodBuilder orParams(@NotNull Class<?>... fallback) {
            this.fallbackParams = fallback;
            return this;
        }

        // ── Terminal ──────────────────────────────────────────────────────────

        /**
         * Returns the method handle.
         *
         * @return the handle
         * @throws RuntimeException if neither signature is found
         */
        public @NotNull MethodHandle toHandle() {
            return this.resolve();
        }

        /**
         * Returns the method, with no arguments, as a supplier.
         *
         * @param <R> the return type
         * @return the supplier
         * @throws RuntimeException if neither signature is found
         */
        public <R> @NotNull Supplier<R> asSupplier() {
            return LambdaFactory.supplier(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with no arguments and an {@code int} result, as a supplier without boxing.
         *
         * @return the supplier
         * @throws RuntimeException if neither signature is found
         */
        public @NotNull IntSupplier asIntSupplier() {
            return LambdaFactory.intSupplier(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with no arguments and a {@code long} result, as a supplier without boxing.
         *
         * @return the supplier
         * @throws RuntimeException if neither signature is found
         */
        public @NotNull LongSupplier asLongSupplier() {
            return LambdaFactory.longSupplier(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with no arguments and no result, as a runnable.
         *
         * @return the runnable
         * @throws RuntimeException if neither signature is found
         */
        public @NotNull Runnable asRunnable() {
            return LambdaFactory.runnable(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with one argument, as a function.
         *
         * @param <T> the argument type, or the instance type for an instance method
         * @param <R> the return type
         * @return the function
         * @throws RuntimeException if neither signature is found
         */
        public <T, R> @NotNull Function<T, R> asFunction() {
            return LambdaFactory.function(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with two arguments, as a function.
         *
         * @param <T> the first argument type, or the instance type for an instance method
         * @param <U> the second argument type
         * @param <R> the return type
         * @return the function
         * @throws RuntimeException if neither signature is found
         */
        public <T, U, R> @NotNull BiFunction<T, U, R> asBiFunction() {
            return LambdaFactory.biFunction(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with one argument and no result, as a consumer.
         *
         * @param <T> the argument type, or the instance type for an instance method
         * @return the consumer
         * @throws RuntimeException if neither signature is found
         */
        public <T> @NotNull Consumer<T> asConsumer() {
            return LambdaFactory.consumer(lookupOf(this.owner), resolve());
        }

        /**
         * Returns the method, with two arguments and no result, as a consumer.
         *
         * @param <T> the first argument type, or the instance type for an instance method
         * @param <U> the second argument type
         * @return the consumer
         * @throws RuntimeException if neither signature is found
         */
        public <T, U> @NotNull BiConsumer<T, U> asBiConsumer() {
            return LambdaFactory.biConsumer(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with one argument and an {@code int} result, as a function without boxing.
         *
         * @param <T> the argument type, or the instance type for an instance method
         * @return the function
         * @throws RuntimeException if neither signature is found
         */
        public <T> @NotNull ToIntFunction<T> asToIntFunction() {
            return LambdaFactory.toIntFunction(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with one argument and a {@code long} result, as a function without boxing.
         *
         * @param <T> the argument type, or the instance type for an instance method
         * @return the function
         * @throws RuntimeException if neither signature is found
         */
        public <T> @NotNull ToLongFunction<T> asToLongFunction() {
            return LambdaFactory.toLongFunction(lookupOf(this.owner), this.resolve());
        }

        /**
         * Returns the method, with one argument and a {@code double} result, as a function without boxing.
         *
         * @param <T> the argument type, or the instance type for an instance method
         * @return the function
         * @throws RuntimeException if neither signature is found
         */
        public <T> @NotNull ToDoubleFunction<T> asToDoubleFunction() {
            final MethodHandle handle = this.resolve();
            return LambdaFactory.create(lookupOf(this.owner), handle,
                    ToDoubleFunction.class, "applyAsDouble",
                    MethodType.methodType(double.class, Object.class),
                    MethodType.methodType(double.class, handle.type().parameterType(0)));
        }

        /**
         * Returns the method as an instance of any functional interface. Reference types in the signature
         * of the interface method are erased to {@link Object}.
         *
         * <pre>{@code
         * StartRidingFn fn = JavaInvoker.virtual(...)
         *     .orParams(...)
         *     .as(StartRidingFn.class, "invoke");
         * }</pre>
         *
         * @param iface     the functional interface
         * @param samMethod the name of its abstract method
         * @param <F>       the interface type
         * @return the instance
         * @throws RuntimeException if neither signature is found
         */
        public <F> @NotNull F as(@NotNull Class<F> iface, @NotNull String samMethod) {
            final MethodHandle handle = this.resolve();
            final MethodType erased = eraseRefs(handle.type());
            return LambdaFactory.create(lookupOf(this.owner), handle,
                    iface, samMethod,
                    erased,
                    erased);
        }

        // ── Internal ──────────────────────────────────────────────────────────

        private MethodHandle resolve() {
            final HandleLookup lookup = HandleLookup.of(this.owner);
            try {
                return this.findWith(lookup, this.params);
            } catch (final RuntimeException primary) {
                if (this.fallbackParams == null) throw primary;
                try {
                    return this.adaptFallback(lookup);
                } catch (final RuntimeException fallbackEx) {
                    fallbackEx.addSuppressed(primary);
                    throw fallbackEx;
                }
            }
        }

        private MethodHandle findWith(HandleLookup lookup, Class<?>[] p) {
            return switch (this.kind) {
                case VIRTUAL -> lookup.virtualMethod(this.name, this.returnType, p);
                case STATIC -> lookup.staticMethod(this.name, this.returnType, p);
                case CONSTRUCTOR -> lookup.constructor(p);
            };
        }

        private MethodHandle adaptFallback(HandleLookup lu) {
            MethodHandle adapted = this.findWith(lu, this.fallbackParams);
            for (int i = this.fallbackParams.length; i < this.params.length; i++) {
                adapted = MethodHandles.dropArguments(
                        adapted,
                        adapted.type().parameterCount(),
                        this.params[i]
                );
            }
            return adapted;
        }
    }

    // ── Field builder ─────────────────────────────────────────────────────────

    /**
     * Finds a field and turns its getter into a handle or a lambda. Each terminal method looks it up
     * again, so keep its result instead of calling it repeatedly.
     */
    public static final class FieldBuilder {

        private final Class<?> owner;
        private final String name;
        private final Class<?> type;
        private final boolean isStatic;

        private FieldBuilder(Class<?> owner, String name, Class<?> type, boolean isStatic) {
            this.owner = owner;
            this.name = name;
            this.type = type;
            this.isStatic = isStatic;
        }

        /**
         * Returns the getter handle.
         *
         * @return a handle that returns the value, taking the instance first for an instance field
         * @throws RuntimeException if the field is not found
         */
        public @NotNull MethodHandle toHandle() {
            final HandleLookup lookup = HandleLookup.of(this.owner);
            return this.isStatic ? lookup.staticGetter(this.name, this.type) : lookup.getter(this.name, this.type);
        }

        /**
         * Returns the var handle of the field.
         *
         * @return the var handle
         * @throws RuntimeException if the field is not found
         */
        public @NotNull VarHandle toVarHandle() {
            final HandleLookup lookup = HandleLookup.of(this.owner);
            return this.isStatic ? lookup.staticVarHandle(this.name, this.type) : lookup.varHandle(this.name, this.type);
        }

        /**
         * Returns the getter of a static field as a supplier.
         *
         * @param <R> the field type
         * @return the supplier
         * @throws RuntimeException if the field is not found
         */
        public <R> @NotNull Supplier<R> asSupplier() {
            return LambdaFactory.supplier(lookupOf(this.owner), this.toHandle());
        }

        /**
         * Returns the getter of an instance field as a function of the instance.
         *
         * @param <T> the instance type
         * @param <R> the field type
         * @return the function
         * @throws RuntimeException if the field is not found
         */
        public <T, R> @NotNull Function<T, R> asFunction() {
            return LambdaFactory.function(lookupOf(this.owner), this.toHandle());
        }
    }

    // ── Shared utilities ──────────────────────────────────────────────────────

    private static MethodType eraseRefs(MethodType type) {
        MethodType result = type.returnType().isPrimitive()
                ? type
                : type.changeReturnType(Object.class);
        for (int i = 0; i < result.parameterCount(); i++) {
            if (!result.parameterType(i).isPrimitive()) {
                result = result.changeParameterType(i, Object.class);
            }
        }
        return result;
    }

    private static MethodHandles.Lookup lookupOf(Class<?> clazz) {
        try {
            return MethodHandles.privateLookupIn(clazz, MethodHandles.lookup());
        } catch (final IllegalAccessException e) {
            throw new RuntimeException("Cannot obtain lookup for: " + clazz.getName(), e);
        }
    }

    private enum MethodKind {VIRTUAL, STATIC, CONSTRUCTOR}
}
