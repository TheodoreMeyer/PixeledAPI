package io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Complete {

    // fixed completions (optional)
    String[] value() default {};

    // dynamic list type
    Type type() default Type.NONE;

    enum Type {
        NONE,               // only use value[]
        ONLINE_PLAYERS,     // only online players
        OFFLINE_PLAYERS,    // only offline players
        BOTH                // online + offline
    }
}
