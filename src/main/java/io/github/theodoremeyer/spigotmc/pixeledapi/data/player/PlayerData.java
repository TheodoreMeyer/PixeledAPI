package io.github.theodoremeyer.spigotmc.pixeledapi.data.player;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixelAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Per-player data object
 */
public class PlayerData {

    private final UUID uuid;
    private final String name;
    private final PlayerDataStore store;

    private final FileConfiguration config;

    public PlayerData(UUID uuid, String name, PlayerDataStore store) {
        this.uuid = uuid;
        this.name = name;
        this.store = store;
        this.config = PixelAPI.getDataManager().getPlayerConfig(uuid);
    }

    public UUID getUUID() { return uuid; }
    public String getName() { return name; }
    public Player getPlayer() { return Bukkit.getPlayer(uuid); }
    public OfflinePlayer getOfflinePlayer() { return Bukkit.getOfflinePlayer(uuid); }

    // ============================================
    // Generic getters/setters
    // ============================================

    public FileConfiguration getConfig() {
        return config;
    }
    public ConfigurationSection getConfig(String path) {
        return config.getConfigurationSection(path);
    }

    public void set(String path, Object value) { config.set(path, value); }
    public Object get(String path) { return config.get(path); }
    public String getString(String path) { return config.getString(path); }
    public int getInt(String path) { return config.getInt(path); }
    public long getLong(String path, long def) { return config.getLong(path, def); }
    public boolean getBoolean(String path) { return config.getBoolean(path); }
    public double getDouble(String path) { return config.getDouble(path); }
    public List<?> getList(String path) { return config.getList(path); }
    public Set<String> getKeys(String path) {
        if (config.isConfigurationSection(path)) return config.getConfigurationSection(path).getKeys(false);
        return Set.of();
    }
    public <T extends ConfigurationSerializable> T getSerializable(String path, Class<T> clazz) {
        return config.getSerializable(path, clazz);
    }
    public boolean isSet(String path) { return config.isSet(path); }

    // ============================================
    // Preferences
    // ============================================

    public void setPreference(String key, Object value) { set("prefs." + key, value); }
    public Object getPreference(String key) { return get("prefs." + key); }

    // ============================================
    // Module-scoped data
    // ============================================

    public void setModuleData(String moduleName, String key, Object value) {
        set("modules." + moduleName + "." + key, value);
    }

    public Object getModuleData(String moduleName, String key) {
        return get("modules." + moduleName + "." + key);
    }

    public boolean hasModuleData(String moduleName, String key) {
        return isSet("modules." + moduleName + "." + key);
    }

    public void removeModuleData(String moduleName, String key) {
        set("modules." + moduleName + "." + key, null);
    }

    // ============================================
    // Save
    // ============================================

    public void save() {
        PixelAPI.getDataManager().savePlayerConfig(uuid);
    }
}
