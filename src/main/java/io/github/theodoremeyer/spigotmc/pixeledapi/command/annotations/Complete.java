package io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Repeatable(Completes.class)
public @interface Complete {

    /**
     * Static suggestions for this argument position.
     */
    String[] value() default {};

    /**
     * Built-in suggestion provider.
     */
    Type type() default Type.NONE;

    /**
     * Name of a method on the command handler that provides suggestions.
     *
     * The provider must accept String[] and return List<String>.
     */
    String provider() default "";

    /**
     * Zero-based argument index relative to the command method.
     *
     * This is ignored when using a dynamic provider.
     */
    int argument() default 0;

    enum Type {
        NONE,
        ONLINE_PLAYERS,
        OFFLINE_PLAYERS,
        BOTH
    }
}