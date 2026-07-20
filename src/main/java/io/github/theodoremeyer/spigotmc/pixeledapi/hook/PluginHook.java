package io.github.theodoremeyer.spigotmc.pixeledapi.hook;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class PluginHook<T extends Plugin> implements IHook {

    private final String pluginName;
    private final boolean required;
    private T plugin;

    public PluginHook(String pluginName, boolean required) {
        this.pluginName = pluginName;
        this.required = required;
    }

    @Override
    public String getName() {
        return pluginName;
    }

    @Override
    public boolean isAvailable() {
        Plugin p = Bukkit.getPluginManager().getPlugin(pluginName);
        if (p != null && p.isEnabled()) {
            plugin = (T) p;
            return true;
        }
        return false;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    public T getPlugin() {
        return plugin;
    }
}
