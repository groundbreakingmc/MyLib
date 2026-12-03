package com.github.groundbreakingmc.mylib.utils.java;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;

/**
 * Reflection helpers.
 */
@UtilityClass
public final class ReflectionUtils {

    /**
     * Returns an annotation that must be present.
     *
     * @param element    the annotated class, method or field
     * @param annotation the annotation type
     * @param message    the message of the exception if the annotation is missing
     * @param <T>        the annotation type
     * @return the annotation
     * @throws UnsupportedOperationException if the annotation is missing
     */
    public static <T extends Annotation> @NotNull T getAnnotation(@NotNull AnnotatedElement element, @NotNull Class<T> annotation, @NotNull String message) {
        if (!element.isAnnotationPresent(annotation)) {
            throw new UnsupportedOperationException(message);
        }

        return element.getAnnotation(annotation);
    }
}
