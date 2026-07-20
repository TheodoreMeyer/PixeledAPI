package io.github.theodoremeyer.spigotmc.pixeledapi.module;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixelAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.IDataStore;
import io.github.theodoremeyer.spigotmc.pixeledapi.hook.IHook;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public abstract class Module {

    protected final JavaPlugin plugin;
    private boolean enabled = false;

    protected File configFile;
    protected FileConfiguration config;

    protected Module(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public abstract ModuleInfo getInfo();

    /**
     * Called BEFORE enabling.
     * No side effects here.
     */
    public boolean canEnable() {
        return true;
    }

    /**
     * Enable logic ONLY.
     * Assumes canEnable() == true.
     */
    protected abstract void onEnable();

    /**
     * Disable logic ONLY.
     * Called only if enabled.
     */
    protected abstract void onDisable();

    /**
     * INTERNAL – do not override.
     */
    public final boolean enable() {
        if (enabled) return true;

        if (!canEnable()) {
            return false;
        }

        plugin.getLogger().info("Enabled Module: " + getInfo().name());

        enabled = true;

        onEnable();
        return true;
    }

    /**
     * INTERNAL – do not override.
     */
    public final void disable() {
        if (!enabled) return;

        onDisable();
        // Save module stores automatically
        for (IDataStore store : PixelAPI.getDataManager().getAllStoresForModule(getInfo().id()).values()) {
            store.save();
        }
        enabled = false;
    }


    public final boolean isEnabled() {
        return enabled;
    }

    /**
     * Optional dependency list.
     */
    public List<Class<? extends Module>> getDependencies() {
        return Collections.emptyList();
    }

    public List<? extends IHook> getHooks() {
        return Collections.emptyList();
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    protected final void setupConfig() {
        File dataFolder = plugin.getDataFolder();
        if (!dataFolder.exists()) dataFolder.mkdirs();

        configFile = new File(dataFolder, "data/modules/" + getInfo().id() + ".yml");
        if (!configFile.exists()) {
            try {
                configFile.getParentFile().mkdirs();
                configFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create config for " + getInfo().name() + ": " + e);
            }
        }

        config = YamlConfiguration.loadConfiguration(configFile);
    }

    protected final void saveConfig() {
        try {
            if (config != null && configFile != null) {
                config.save(configFile);
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save config for " + getInfo().name());
        }
    }
}
