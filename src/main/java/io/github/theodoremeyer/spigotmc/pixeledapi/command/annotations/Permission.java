package io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations;

import io.github.theodoremeyer.spigotmc.pixeledapi.command.SenderType;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.Rank;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Permission {
    String node() default "";
    Rank rank() default Rank.FOLLOWED;
    SenderType[] allowedSenders() default {SenderType.ANY};
}


