package io.github.theodoremeyer.spigotmc.pixeledapi.data.module;

import io.github.theodoremeyer.spigotmc.pixeledapi.data.IDataStore;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import java.util.Map;
import java.util.Set;

public interface IModuleDataStore<T extends ConfigurationSerializable> extends IDataStore {

    /**
     * Save an object with the given key
     */
    void save(String key, T object);

    /**
     * Load an object by key
     */
    T load(String key);

    /**
     * Check if a key exists
     */
    boolean exists(String key);

    /**
     * Remove an object by key
     */
    void remove(String key);

    /**
     * Get all keys stored in this module store
     */
    Set<String> keys();
}
