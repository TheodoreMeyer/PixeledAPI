package io.github.theodoremeyer.spigotmc.pixeledapi.command.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Sub {
    String value();
    String description() default " ";
    String[] aliases() default {};
    String usage() default "";
}
