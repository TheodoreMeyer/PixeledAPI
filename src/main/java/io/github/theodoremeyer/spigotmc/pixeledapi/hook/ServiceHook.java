package io.github.theodoremeyer.spigotmc.pixeledapi.hook;

import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

import javax.annotation.Nullable;

public class ServiceHook<T> implements IHook {

    private final String name;
    private final String className;
    private Class<?> serviceClass;
    private final boolean required;

    private T service;

    public ServiceHook(@Nullable String name, String className, boolean required) {
        this.name = name;
        this.className = className;
        this.required = required;
    }

    @Override
    public String getName() {
        if (name == null) {
            return serviceClass.getSimpleName();
        } else {
            return name;
        }
    }

    @Override
    public boolean isAvailable() {
        try {
           serviceClass = Class.forName(className);

           RegisteredServiceProvider<?> provider =
                   Bukkit.getServicesManager().getRegistration(serviceClass);

           if (provider == null) return false;

           service = (T) provider.getProvider();
           return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    public T getService() {
        return service;
    }

    @SuppressWarnings("unchecked")
    public <U> U getService(Class<U> type) {
        if (service == null) return null;
        return type.cast(service);
    }
}
