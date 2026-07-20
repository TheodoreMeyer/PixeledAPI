package io.github.theodoremeyer.spigotmc.pixeledapi.module;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixeledAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.event.module.ModuleEnableEvent;
import io.github.theodoremeyer.spigotmc.pixeledapi.hook.HookManager;
import org.bukkit.Bukkit;

import java.util.*;

public class ModuleManager {

    private final PixeledAPI plugin;
    private final HookManager hookManager;

    // Module class → instance
    private final Map<Class<? extends Module>, Module> modules = new HashMap<>();

    // Normalized lowercase module name → instance
    private final Map<String, Module> modulesByName = new HashMap<>();

    // Tracks the order modules were enabled (for proper disable order)
    private final List<Module> enableOrder = new ArrayList<>();

    public ModuleManager(PixeledAPI plugin) {
        this.plugin = plugin;
        this.hookManager = plugin.getHookManager();
    }

    /**
     * Register a module before enabling it.
     */
    public void registerModule(Module module) {
        if (module == null) return;

        Class<? extends Module> clazz = module.getClass();
        String nameKey = module.getInfo().name().toLowerCase(); // normalize key

        if (modules.containsKey(clazz)) {
            plugin.getLogger().warning("Module class " + clazz.getSimpleName() + " is already registered!");
            return;
        }

        if (modulesByName.containsKey(nameKey)) {
            plugin.getLogger().warning("Module name " + nameKey + " is already registered!");
            return;
        }

        modules.put(clazz, module);
        modulesByName.put(nameKey, module);

        hookManager.registerModule(module);
    }

    /**
     * Enable all registered modules respecting dependencies and hooks.
     */
    public void enableAllModules() {
        Set<Module> enabled = new HashSet<>();

        // First, resolve hooks so hook-dependent modules can enable
        hookManager.resolveHooks();

        for (Module module : modulesByName.values()) {
            enableModuleWithDependencies(module, enabled);
        }
    }

    /**
     * Disable all modules in reverse order they were enabled.
     */
    public void disableAllModules() {
        ListIterator<Module> it = enableOrder.listIterator(enableOrder.size());
        while (it.hasPrevious()) {
            Module module = it.previous();
            if (module.isEnabled()) {
                module.disable();
                plugin.getLogger().info("Disabled module " + module.getInfo().name());
            }
        }
        enableOrder.clear();
    }

    /**
     * Recursively enable a module's dependencies before enabling the module itself.
     */
    private void enableModuleWithDependencies(Module module, Set<Module> enabled) {
        if (enabled.contains(module)) return; // already enabled

        // Enable dependencies first
        for (Class<? extends Module> depClass : module.getDependencies()) {
            Module dep = getModule(depClass);
            if (dep == null) {
                throw new IllegalStateException(
                        module.getInfo().name() + " depends on " + depClass.getSimpleName() + " which is not registered!"
                );
            }
            enableModuleWithDependencies(dep, enabled);
        }

        // Check hooks
        if (!hookManager.canEnable(module)) {
            plugin.getLogger().warning(
                    "[Module] Skipping " + module.getInfo().name() + " (missing required hooks)"
            );
            return;
        }

        module.enable();
        Bukkit.getPluginManager().callEvent(new ModuleEnableEvent(module));
        enabled.add(module);
        enableOrder.add(module);
    }

    /**
     * Get a module by class.
     */
    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        Module module = modules.get(clazz);
        if (module == null) {
            plugin.getLogger().warning("Module class " + clazz.getSimpleName() + " is not registered!");
        }
        return (T) module;
    }

    /**
     * Get a module by name (case-insensitive).
     */
    public Module getModule(String name) {
        if (name == null) return null;

        Module module = modulesByName.get(name.toLowerCase());
        if (module == null) {
            plugin.getLogger().warning("Module '" + name + "' is not registered!");
        }
        return module;
    }

    /**
     * Get all registered modules.
     */
    public Collection<Module> getAllModules() {
        return Collections.unmodifiableCollection(modulesByName.values());
    }
}
