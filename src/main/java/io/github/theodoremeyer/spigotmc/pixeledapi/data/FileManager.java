package io.github.theodoremeyer.spigotmc.pixeledapi.data;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import javax.annotation.Nullable;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class FileManager {

    private final JavaPlugin plugin;
    private final Map<String, File> yamlFileObjects = new HashMap<>();
    private final Map<String, FileConfiguration> ymlfileConfigs = new HashMap<>();
    private final Map<String, File> txtFiles = new HashMap<>();
    public static FileManager instance;

    // Use it
    //FileConfiguration config = plugin.getFileManager().getYMLFile("hooks/gp/claims.yml");
    //config.set("some.value", true);
    //plugin.getFileManager().saveFile("hooks/gp/claims.yml");

    public FileManager(JavaPlugin plugin) {
        this.plugin = plugin;
        instance = this;
    }

    /**
     * Gets the cached config, loading it if not already loaded.
     * Does NOT reload from disk every time.
     *
     * @param path Relative path like "hooks/gp/claims.yml"
     * @return FileConfiguration or null if error
     */
    public FileConfiguration getFile(String path) {
        if (!isYamlFile(path)) {
            plugin.getLogger().warning("Attempted to get YAML configuration from non-YAML file: " + path);
            return null;
        }

        if (!ymlfileConfigs.containsKey(path)) {
            boolean loaded = loadYamlFile(path);
            if (!loaded) return null;
        }

        return ymlfileConfigs.get(path);
    }

    public File getTxtFile(String path) {
        if (isYamlFile(path)) {
            plugin.getLogger().warning("Attempted to get TXT configuration from YAML file: " + path);
        }

        if (!txtFiles.containsKey(path)) {
            boolean loaded = loadTxtFile(path);
            if (!loaded) { return null; }
        }
        return txtFiles.get(path);
    }

    /**
     * Saves the file
     * @param reloadAfter whether to reload the file or not.
     * @param path Path from plugin olddata folder
     * @return true if saved successfully
     */

    public boolean saveFile(String path, Boolean reloadAfter) {
        File file = yamlFileObjects.get(path);
        FileConfiguration config = ymlfileConfigs.get(path);

        if (file == null || config == null) {
            plugin.getLogger().warning("Attempted to save unloaded file: " + path);
            return false;
        }

        try {
            config.save(file);
            if (reloadAfter) {
                reloadFile(path);
            }
            return true;
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save file: " + path);
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveFile(String path) {
        return saveFile(path, false);
    }

    public void saveFileAsync(String path) {
        File file = yamlFileObjects.get(path);
        FileConfiguration config = ymlfileConfigs.get(path);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                config.save(file);
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to save " + path + ": " + e.getMessage());
            }
        });
    }



    /**
     * Saves all tracked files (after reloading from disk).
     *
     * @return true if all saved successfully
     */
    public boolean saveAll() {
        boolean success = true;
        for (String path : ymlfileConfigs.keySet()) {
            if (!saveFile(path, false)) {
                success = false;
            }
        }
        return success;
    }

    public boolean fileExists(String path) {
        File file = new File(plugin.getDataFolder(), path);
        return file.exists();
    }

    private boolean reloadFile(String path) {
        if (isYamlFile(path)) {
            return loadYamlFile(path);
        } else {
            return loadTxtFile(path);
        }
    }

    public boolean deleteFile(String path) {
        File file = yamlFileObjects.remove(path);
        ymlfileConfigs.remove(path);
        if (file != null && file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * Loads and caches the file and its configuration.
     *
     * @param path Relative to plugin olddata folder
     * @return true if loaded successfully
     */
    private boolean loadYamlFile(String path) {
        File file = getOrCreateFile(path);
        if (file == null) {
            plugin.getLogger().severe("Unable to load file" + path);
            return false;
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ymlfileConfigs.put(path, config);
        return true;
    }

    private boolean loadTxtFile(String path) {
        File file = getOrCreateFile(path);
        if (file == null) {
            plugin.getLogger().severe("Unable to load file" + path);
            return false;
        }
        txtFiles.put(path, file);
        return true;
    }

    /**
     * Gets or creates the file object and ensures its parent directories exist.
     *
     * @param path Relative path
     * @return File or null on failure
     */
    private File getOrCreateFile(String path) {
        if (yamlFileObjects.containsKey(path)) {
            return yamlFileObjects.get(path);
        }

        File file = new File(plugin.getDataFolder(), path);

        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                if (!parent.mkdirs()) {
                    plugin.getLogger().severe("Could not create directories for: " + path);
                    return null;
                }
            }

            if (!file.exists()) {
                if (!file.createNewFile()) {
                    plugin.getLogger().severe("Could not create file: " + path);
                    return null;
                }
            }

            if (isYamlFile(path)) {
                yamlFileObjects.put(path, file);
            } else {
                txtFiles.put(path, file);
            }
            return file;

        } catch (IOException e) {
            plugin.getLogger().severe("Error accessing file: " + path);
            e.printStackTrace();
            return null;
        }
    }

    private boolean isYamlFile(String path) {
        return path.endsWith(".yml") || path.endsWith(".yaml");
    }

    /**
     * Gets a value from a YAML file. If it doesn't exist, create it with the given default value.
     *
     * @param filePath Path to the YAML file, relative to the plugin olddata folder (e.g. "config.yml" or "hooks/gp/claims.yml").
     * @param key The configuration key to retrieve (e.g. "settings.debug").
     * @param defaultValue The default value to set and return if missing.
     * @return The value from the config (existing or newly created).
     */
    @Nullable
    public Object getFileConfigValue(String filePath, String key, Object defaultValue) {
        FileConfiguration config = getFile(filePath);
        if (config == null) {
            plugin.getLogger().warning("Failed to load config file for key: " + key + " in " + filePath);
            //return defaultValue;
            return null;
        }

        // If it doesn't exist, set the default and save it
        if (!config.contains(key)) {
            config.set(key, defaultValue);
            saveFile(filePath, false); // save without reloading
            plugin.getLogger().info("Created missing config entry: " + key + " = " + defaultValue + " in " + filePath);
            return defaultValue;
        }

        // If it exists, return the current value
        return config.get(key);
    }

    public FileConfiguration getConfig() { return plugin.getConfig(); }

    public void log(String message) {
        try {
            FileWriter writer = new FileWriter(getTxtFile("log.txt"), true);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
            writer.write(LocalDateTime.now().format(formatter) + " " + message + System.lineSeparator());
            writer.close();
            saveFile("log.txt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}