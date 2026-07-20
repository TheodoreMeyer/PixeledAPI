package io.github.theodoremeyer.spigotmc.pixeledapi.item;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CustomItemRegistry {

    private final JavaPlugin plugin;
    private final File registryFile;
    private FileConfiguration config;

    // moduleName:itemName -> modelId
    private final Map<String, Integer> modelIds = new HashMap<>();
    private int nextModelId = 1000; // default starting ID

    // moduleName:itemName -> tagKey
    private final Map<String, String> tags = new HashMap<>();

    public CustomItemRegistry(JavaPlugin plugin) {
        this.plugin = plugin;
        this.registryFile = new File(plugin.getDataFolder(), "custom_items.yml");
        load();
    }

    private void load() {
        if (!registryFile.exists()) {
            plugin.saveResource("custom_items.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(registryFile);

        // Load model IDs
        if (config.contains("modelIds")) {
            for (String key : config.getConfigurationSection("modelIds").getKeys(false)) {
                int id = config.getInt("modelIds." + key);
                modelIds.put(key, id);
                nextModelId = Math.max(nextModelId, id + 1);
            }
        }

        // Load tags
        if (config.contains("tags")) {
            for (String key : config.getConfigurationSection("tags").getKeys(false)) {
                String tag = config.getString("tags." + key);
                tags.put(key, tag);
            }
        }
    }

    private void save() {
        for (Map.Entry<String, Integer> entry : modelIds.entrySet()) {
            config.set("modelIds." + entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, String> entry : tags.entrySet()) {
            config.set("tags." + entry.getKey(), entry.getValue());
        }
        try {
            config.save(registryFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save custom item registry!");
            e.printStackTrace();
        }
    }

    /**
     * Get or reserve a unique CustomModelData ID for a module/item
     */
    public int getOrReserveModelId(String moduleName, String itemName) {
        String key = moduleName + ":" + itemName;
        if (modelIds.containsKey(key)) return modelIds.get(key);

        int id = nextModelId++;
        modelIds.put(key, id);
        save();
        return id;
    }

    /**
     * Get or create a unique NamespacedKey tag for a module/item
     */
    public NamespacedKey getOrCreateTag(String moduleName, String itemName) {
        String key = moduleName + ":" + itemName;
        String tag;
        if (tags.containsKey(key)) {
            tag = tags.get(key);
        } else {
            tag = moduleName.toLowerCase() + "." + itemName.toLowerCase();
            tags.put(key, tag);
            save();
        }
        return new NamespacedKey(plugin, tag);
    }
}
