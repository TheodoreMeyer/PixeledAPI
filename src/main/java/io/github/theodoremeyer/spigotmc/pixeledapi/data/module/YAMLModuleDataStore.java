package io.github.theodoremeyer.spigotmc.pixeledapi.data.module;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

import java.io.File;
import java.io.IOException;
import java.util.Set;

public class YAMLModuleDataStore<T extends ConfigurationSerializable> implements IModuleDataStore<T> {

    private final File file;
    private final FileConfiguration config;
    private final Class<T> clazz;

    public YAMLModuleDataStore(File folder, String moduleName, Class<T> clazz) {
        if (!folder.exists()) folder.mkdirs();
        this.file = new File(folder, moduleName + "_data.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
        this.clazz = clazz;
    }

    @Override
    public void save(String key, T object) {
        config.set(key, object);
        save();
    }

    @Override
    public T load(String key) {
        return (T) config.getSerializable(key, clazz);
    }

    @Override
    public boolean exists(String key) {
        return config.isSet(key);
    }

    @Override
    public void remove(String key) {
        config.set(key, null);
        save();
    }

    @Override
    public Set<String> keys() {
        return config.getKeys(false);
    }

    @Override
    public void load() {
        // YAML is loaded automatically by YamlConfiguration
    }

    @Override
    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
