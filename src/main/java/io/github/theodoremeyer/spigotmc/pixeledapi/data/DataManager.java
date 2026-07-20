package io.github.theodoremeyer.spigotmc.pixeledapi.data;

import io.github.theodoremeyer.spigotmc.pixeledapi.data.module.IModuleDataStore;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.module.YAMLModuleDataStore;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Central manager for all data stores and per-player data
 */
public class DataManager {

    private final File pluginDataFolder;

    // Registry of stores (module/player/world/etc.)
    private final Map<String, IDataStore> stores = new HashMap<>();

    // Player UUID -> config
    private final Map<UUID, FileConfiguration> playerConfigs = new HashMap<>();

    private final File playerDataFolder;

    public DataManager(File pluginDataFolder) {
        this.pluginDataFolder = pluginDataFolder;
        this.playerDataFolder = new File(pluginDataFolder, "data/player/");
        if (!playerDataFolder.exists()) {
            playerDataFolder.getParentFile().mkdirs();
            playerDataFolder.mkdirs();
        }
    }

    // ============================================
    // Store registry
    // ============================================

    public void registerStore(String key, IDataStore store) {
        if (stores.containsKey(key)) throw new IllegalArgumentException("Data store already exists: " + key);
        stores.put(key, store);
    }

    @SuppressWarnings("unchecked")
    public <T extends IDataStore> T getStore(String key) {
        return (T) stores.get(key);
    }

    public void loadAllStores() {
        for (IDataStore store : stores.values()) {
            store.load();
        }
    }

    public void saveAllStores() {
        for (IDataStore store : stores.values()) {
            store.save();
        }
    }

    /**
     * Register a module-specific store
     */
    @SuppressWarnings("unchecked")
    public <T extends ConfigurationSerializable> IModuleDataStore<T> createModuleStore(String moduleName, Class<T> clazz) {
        String key = "module_" + moduleName;
        if (stores.containsKey(key)) {
            return (IModuleDataStore<T>) stores.get(key);
        }
        YAMLModuleDataStore<T> store = new YAMLModuleDataStore<>(pluginDataFolder, moduleName, clazz);
        stores.put(key, store);
        return store;
    }

    @SuppressWarnings("unchecked")
    public <T extends ConfigurationSerializable> IModuleDataStore<T> getModuleStore(String moduleName, Class<T> clazz) {
        return (IModuleDataStore<T>) stores.get("module_" + moduleName);
    }

    public Map<String, IDataStore> getAllStoresForModule(String moduleName) {
        Map<String, IDataStore> result = new HashMap<>();
        String prefix = "module_" + moduleName;
        for (String key : stores.keySet()) {
            if (key.startsWith(prefix)) {
                result.put(key, stores.get(key));
            }
        }
        return result;
    }

    // ============================================
    // Player config backend
    // ============================================

    public FileConfiguration getPlayerConfig(UUID uuid) {
        if (playerConfigs.containsKey(uuid)) return playerConfigs.get(uuid);

        File file = new File(playerDataFolder, uuid.toString() + ".yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        playerConfigs.put(uuid, config);
        return config;
    }

    public void savePlayerConfig(UUID uuid) {
        FileConfiguration config = playerConfigs.get(uuid);
        if (config == null) return;

        File file = new File(playerDataFolder, uuid.toString() + ".yml");
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveAllPlayerConfigs() {
        for (UUID uuid : playerConfigs.keySet()) {
            savePlayerConfig(uuid);
        }
    }


}
