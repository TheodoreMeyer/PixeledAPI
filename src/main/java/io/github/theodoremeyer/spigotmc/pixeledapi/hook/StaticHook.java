package io.github.theodoremeyer.spigotmc.pixeledapi.hook;

import java.lang.reflect.Method;
import java.util.function.Function;

public class StaticHook<T> implements IHook {

    private final String name;
    private final String className;
    private final boolean required;

    // Called AFTER class is confirmed present
    private final Function<Class<?>, T> resolver;

    private T instance;

    public StaticHook(
            String name,
            String className,
            Function<Class<?>, T> resolver,
            boolean required
    ) {
        this.name = name;
        this.className = className;
        this.resolver = resolver;
        this.required = required;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isAvailable() {
        try {
            Class<?> clazz = Class.forName(className);
            instance = resolver.apply(clazz);
            return instance != null;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    public T get() {
        return instance;
    }
}
