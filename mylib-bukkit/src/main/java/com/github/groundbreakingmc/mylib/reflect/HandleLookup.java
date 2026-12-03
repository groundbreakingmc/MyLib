package com.github.groundbreakingmc.mylib.reflect;

import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * Fluent wrapper around {@link MethodHandles.Lookup} that eliminates boilerplate
 * try-catch blocks when acquiring {@link MethodHandle}s, {@link VarHandle}s,
 * and common functional interfaces.
 *
 * <p>For version-conditional logic or fallback signatures use {@link JavaInvoker},
 * which composes on top of this class.
 *
 * <pre>{@code
 * // Raw handle:
 * MethodHandle handle = HandleLookup.of(NmsClasses.entity())
 *     .staticGetter("ENTITY_COUNTER", AtomicInteger.class);
 *
 * // Direct lambda — virtual method:
 * ToIntFunction<Object> getId = HandleLookup.of(NmsClasses.entity())
 *     .asToIntFunction("getId");
 *
 * // Direct lambda — static no-arg int method:
 * IntSupplier nextId = HandleLookup.of(NmsClasses.entity())
 *     .staticMethodAsIntSupplier("nextEntityId");
 * }</pre>
 */
public final class HandleLookup {

    private final Class<?> owner;
    private final MethodHandles.Lookup lookup;

    private HandleLookup(Class<?> owner) {
        this.owner = owner;
        try {
            this.lookup = MethodHandles.privateLookupIn(owner, MethodHandles.lookup());
        } catch (final IllegalAccessException e) {
            throw new RuntimeException("Cannot obtain private lookup for: " + owner.getName(), e);
        }
    }

    /**
     * Creates a lookup with private access to the class.
     *
     * @param clazz the class whose members are looked up
     * @return the lookup
     * @throws RuntimeException if the module of the class does not open it to MyLib
     */
    public static @NotNull HandleLookup of(@NotNull Class<?> clazz) {
        return new HandleLookup(Objects.requireNonNull(clazz, "clazz cannot be null"));
    }

    // ── Raw handles ───────────────────────────────────────────────────────────

    /**
     * Finds the getter of an instance field.
     *
     * @param field the field name
     * @param type  the field type
     * @return a handle that takes the instance and returns the value
     * @throws RuntimeException if the field is not found
     */
    public @NotNull MethodHandle getter(@NotNull String field, @NotNull Class<?> type) {
        try {
            return this.lookup.findGetter(this.owner, field, type);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw fieldError("getter", field, type, e);
        }
    }

    /**
     * Finds the setter of an instance field.
     *
     * @param field the field name
     * @param type  the field type
     * @return a handle that takes the instance and the new value
     * @throws RuntimeException if the field is not found
     */
    public @NotNull MethodHandle setter(@NotNull String field, @NotNull Class<?> type) {
        try {
            return this.lookup.findSetter(this.owner, field, type);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw fieldError("setter", field, type, e);
        }
    }

    /**
     * Finds the getter of a static field.
     *
     * @param field the field name
     * @param type  the field type
     * @return a handle that returns the value
     * @throws RuntimeException if the field is not found
     */
    public @NotNull MethodHandle staticGetter(@NotNull String field, @NotNull Class<?> type) {
        try {
            return this.lookup.findStaticGetter(this.owner, field, type);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw fieldError("static getter", field, type, e);
        }
    }

    /**
     * Finds the setter of a static field.
     *
     * @param field the field name
     * @param type  the field type
     * @return a handle that takes the new value
     * @throws RuntimeException if the field is not found
     */
    public @NotNull MethodHandle staticSetter(@NotNull String field, @NotNull Class<?> type) {
        try {
            return this.lookup.findStaticSetter(this.owner, field, type);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw fieldError("static setter", field, type, e);
        }
    }

    /**
     * Finds an instance method.
     *
     * @param name       the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @return a handle that takes the instance first, then the arguments
     * @throws RuntimeException if the method is not found
     */
    public @NotNull MethodHandle virtualMethod(@NotNull String name, @NotNull Class<?> returnType, @NotNull Class<?>... params) {
        try {
            return this.lookup.findVirtual(this.owner, name, MethodType.methodType(returnType, params));
        } catch (final NoSuchMethodException | IllegalAccessException e) {
            throw methodError("virtual", name, returnType, params, e);
        }
    }

    /**
     * Finds a static method.
     *
     * @param name       the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @return the handle
     * @throws RuntimeException if the method is not found
     */
    public @NotNull MethodHandle staticMethod(@NotNull String name, @NotNull Class<?> returnType, @NotNull Class<?>... params) {
        try {
            return this.lookup.findStatic(this.owner, name, MethodType.methodType(returnType, params));
        } catch (final NoSuchMethodException | IllegalAccessException e) {
            throw methodError("static", name, returnType, params, e);
        }
    }

    /**
     * Finds a constructor.
     *
     * @param params the parameter types
     * @return a handle that returns the new instance
     * @throws RuntimeException if the constructor is not found
     */
    public @NotNull MethodHandle constructor(@NotNull Class<?>... params) {
        try {
            return this.lookup.findConstructor(this.owner, MethodType.methodType(void.class, params));
        } catch (final NoSuchMethodException | IllegalAccessException e) {
            throw new RuntimeException(
                    "Cannot find constructor(" + classNames(params) + ") in " + this.owner.getName(), e);
        }
    }

    // ── VarHandles ────────────────────────────────────────────────────────────

    /**
     * Finds a var handle of an instance field.
     *
     * @param field the field name
     * @param type  the field type
     * @return the var handle
     * @throws RuntimeException if the field is not found
     */
    public @NotNull VarHandle varHandle(@NotNull String field, @NotNull Class<?> type) {
        try {
            return this.lookup.findVarHandle(this.owner, field, type);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw fieldError("var handle", field, type, e);
        }
    }

    /**
     * Finds a var handle of a static field.
     *
     * @param field the field name
     * @param type  the field type
     * @return the var handle
     * @throws RuntimeException if the field is not found
     */
    public @NotNull VarHandle staticVarHandle(@NotNull String field, @NotNull Class<?> type) {
        try {
            return this.lookup.findStaticVarHandle(this.owner, field, type);
        } catch (final NoSuchFieldException | IllegalAccessException e) {
            throw fieldError("static var handle", field, type, e);
        }
    }

    // ── Field → lambda shortcuts ──────────────────────────────────────────────

    /**
     * Reads a static field through a supplier.
     *
     * @param field the field name
     * @param type  the field type
     * @param <F>   the field type
     * @return a supplier of the current value
     * @throws RuntimeException if the field is not found
     */
    public <F> @NotNull Supplier<F> staticFieldAsSupplier(@NotNull String field, @NotNull Class<F> type) {
        return LambdaFactory.supplier(this.lookup, this.staticGetter(field, type));
    }

    /**
     * Reads an instance field of one object through a supplier.
     *
     * @param instance the object whose field is read
     * @param field    the field name
     * @param type     the field type
     * @param <F>      the field type
     * @return a supplier of the current value
     * @throws RuntimeException if the field is not found
     */
    public <F> @NotNull Supplier<F> fieldAsSupplier(@NotNull Object instance, @NotNull String field, @NotNull Class<F> type) {
        return LambdaFactory.supplier(this.lookup, this.getter(field, type).bindTo(instance));
    }

    // ── Virtual method → lambda shortcuts ────────────────────────────────────

    /**
     * Calls an instance method with no arguments as a function of the instance.
     *
     * @param method     the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @param <T>        the instance type
     * @param <R>        the return type
     * @return the function
     * @throws RuntimeException if the method is not found
     */
    public <T, R> @NotNull Function<T, R> asFunction(@NotNull String method, @NotNull Class<R> returnType, @NotNull Class<?>... params) {
        return LambdaFactory.function(this.lookup, this.virtualMethod(method, returnType, params));
    }

    /**
     * Calls an instance method that returns an {@code int} as a function of the instance, without boxing.
     *
     * @param method the method name
     * @param params the parameter types
     * @param <T>    the instance type
     * @return the function
     * @throws RuntimeException if the method is not found
     */
    public <T> @NotNull ToIntFunction<T> asToIntFunction(@NotNull String method, @NotNull Class<?>... params) {
        return LambdaFactory.toIntFunction(this.lookup, this.virtualMethod(method, int.class, params));
    }

    /**
     * Calls an instance method that returns a {@code long} as a function of the instance, without boxing.
     *
     * @param method the method name
     * @param params the parameter types
     * @param <T>    the instance type
     * @return the function
     * @throws RuntimeException if the method is not found
     */
    public <T> @NotNull ToLongFunction<T> asToLongFunction(@NotNull String method, @NotNull Class<?>... params) {
        return LambdaFactory.toLongFunction(this.lookup, this.virtualMethod(method, long.class, params));
    }

    /**
     * Calls an instance method with no arguments and no result as a consumer of the instance.
     *
     * @param method the method name
     * @param params the parameter types
     * @param <T>    the instance type
     * @return the consumer
     * @throws RuntimeException if the method is not found
     */
    public <T> @NotNull Consumer<T> asConsumer(@NotNull String method, @NotNull Class<?>... params) {
        return LambdaFactory.consumer(this.lookup, this.virtualMethod(method, void.class, params));
    }

    /**
     * Calls an instance method with one argument and no result as a consumer of the instance and the
     * argument.
     *
     * @param method the method name
     * @param params the parameter types
     * @param <T>    the instance type
     * @param <U>    the argument type
     * @return the consumer
     * @throws RuntimeException if the method is not found
     */
    public <T, U> @NotNull BiConsumer<T, U> asBiConsumer(@NotNull String method, @NotNull Class<?>... params) {
        return LambdaFactory.biConsumer(this.lookup, this.virtualMethod(method, void.class, params));
    }

    /**
     * Calls an instance method with one argument as a function of the instance and the argument.
     *
     * @param method     the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @param <T>        the instance type
     * @param <U>        the argument type
     * @param <R>        the return type
     * @return the function
     * @throws RuntimeException if the method is not found
     */
    public <T, U, R> @NotNull BiFunction<T, U, R> asBiFunction(@NotNull String method, @NotNull Class<R> returnType, @NotNull Class<?>... params) {
        return LambdaFactory.biFunction(this.lookup, this.virtualMethod(method, returnType, params));
    }

    // ── Static method → lambda shortcuts ─────────────────────────────────────

    /**
     * Calls a static method with no arguments that returns an {@code int}, such as
     * {@code Entity.nextEntityId()}, without boxing.
     *
     * @param method the method name
     * @param params the parameter types
     * @return the supplier
     * @throws RuntimeException if the method is not found
     */
    public @NotNull IntSupplier staticMethodAsIntSupplier(@NotNull String method, @NotNull Class<?>... params) {
        return LambdaFactory.intSupplier(this.lookup, this.staticMethod(method, int.class, params));
    }

    /**
     * Calls a static method with no arguments that returns a {@code long}, without boxing.
     *
     * @param method the method name
     * @param params the parameter types
     * @return the supplier
     * @throws RuntimeException if the method is not found
     */
    public @NotNull LongSupplier staticMethodAsLongSupplier(@NotNull String method, @NotNull Class<?>... params) {
        return LambdaFactory.longSupplier(this.lookup, this.staticMethod(method, long.class, params));
    }

    /**
     * Calls a static method with no arguments through a supplier.
     *
     * @param method     the method name
     * @param returnType the return type
     * @param params     the parameter types
     * @param <R>        the return type
     * @return the supplier
     * @throws RuntimeException if the method is not found
     */
    public <R> @NotNull Supplier<R> staticMethodAsSupplier(@NotNull String method, @NotNull Class<R> returnType, @NotNull Class<?>... params) {
        return LambdaFactory.supplier(this.lookup, this.staticMethod(method, returnType, params));
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    /**
     * Returns the class whose members this lookup finds.
     *
     * @return the class
     */
    public @NotNull Class<?> owner() {
        return this.owner;
    }

    /**
     * Returns the lookup with private access to the class.
     *
     * @return the lookup
     */
    public @NotNull MethodHandles.Lookup lookup() {
        return this.lookup;
    }

    // ── Error helpers ─────────────────────────────────────────────────────────

    private RuntimeException fieldError(String kind, String name, Class<?> type, Throwable cause) {
        return new RuntimeException(
                "Cannot find " + kind + " '" + name + "' (" + type.getSimpleName() + ") in "
                        + this.owner.getName(), cause);
    }

    private RuntimeException methodError(String kind, String name, Class<?> ret, Class<?>[] params, Throwable cause) {
        return new RuntimeException(
                "Cannot find " + kind + " method '" + name + "(" + classNames(params) + "):"
                        + ret.getSimpleName() + "' in " + this.owner.getName(), cause);
    }

    private static String classNames(Class<?>[] types) {
        return Arrays.stream(types).map(Class::getSimpleName).collect(Collectors.joining(", "));
    }
}
