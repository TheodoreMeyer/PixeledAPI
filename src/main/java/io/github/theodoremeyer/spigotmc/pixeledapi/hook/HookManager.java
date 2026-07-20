package io.github.theodoremeyer.spigotmc.pixeledapi.hook;

import io.github.theodoremeyer.spigotmc.pixeledapi.event.HookFailEvent;
import io.github.theodoremeyer.spigotmc.pixeledapi.event.HookLoadEvent;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.Module;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.Plugin;

import java.util.*;

public class HookManager implements Listener {

    private final Plugin plugin;

    // All hooks ever registered (deduplicated)
    private final Map<String, IHook> hooks = new HashMap<>();

    // Module -> hooks it requires
    private final Map<Module, List<? extends IHook>> moduleHooks = new HashMap<>();

    public HookManager(Plugin plugin) {
        this.plugin = plugin;
    }

    public void enable() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Register hooks for a module
     */
    public void registerModule(Module module) {
        List<? extends IHook> hooks = module.getHooks();
        moduleHooks.put(module, hooks);

        for (IHook hook : hooks) {
            this.hooks.putIfAbsent(hook.getName(), hook);
        }
    }


    /**
     * Resolve all hooks (called once after modules are registered)
     */
    public void resolveHooks() {
        for (IHook hook : hooks.values()) {
            if (hook.isAvailable()) {
                hook.onLoad();
                Bukkit.getPluginManager().callEvent(new HookLoadEvent(hook));
            } else if (hook.isRequired()) {
                Bukkit.getPluginManager().callEvent(new HookFailEvent(hook));
                plugin.getLogger().severe(
                        "[Hooks] Required hook missing: " + hook.getName()
                );
            }
        }
    }

    /**
     * Resolve a Specific hook
     */
    public boolean resolveHook(IHook hook) {
        if (hook.isAvailable()) {
            hook.onLoad();
            Bukkit.getPluginManager().callEvent(new HookLoadEvent(hook));
            return true;
        } else if (hook.isRequired()) {
            Bukkit.getPluginManager().callEvent(new HookFailEvent(hook));
            plugin.getLogger().severe(
                    "[Hooks] Required hook missing: " + hook.getName()
            );
            return false;
        }
        return true; // not required and not available, but that's fine
    }

    /**
     * Check if a module can enable (all required hooks available)
     */
    public boolean canEnable(Module module) {
        List<? extends IHook> hooks = moduleHooks.getOrDefault(module, List.of());

        for (IHook hook : hooks) {
            if (hook.isRequired() && !hook.isAvailable()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Get a hook by name
     */
    @SuppressWarnings("unchecked")
    public <T extends IHook> T getHook(String name) {
        return (T) hooks.get(name);
    }

    @SuppressWarnings("unchecked")
    public <T extends IHook> T getHook(Class<T> clazz) {
        for (IHook hook : hooks.values()) {
            if (hook.getClass() == clazz) return (T) hook;
        }
        plugin.getLogger().warning(clazz.getSimpleName() + " is not registered!");
        return null;
    }

    //@EventHandler
    //public void onPluginEnable(PluginEnableEvent event) {
    //    resolveHooks();
    //}

}
