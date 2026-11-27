package io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations;

import io.github.theodoremeyer.spigotmc.pixeledapi.command.SenderType;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.Rank;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Permission {

    String node() default "";

    Rank rank() default Rank.FOLLOWED;

    SenderType[] allowedSenders() default {
            SenderType.ANY
    };
}