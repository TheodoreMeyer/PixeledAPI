package io.github.theodoremeyer.spigotmc.pixeledapi.rpack;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.time.Instant;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

public class ResourcePackManager {

    private final JavaPlugin plugin;
    private final File configFile;
    private FileConfiguration config;
    private final String CURRENT_VERSION = "1.0.0";
    private final File outputZip;
    private final Gson gson = new Gson();

    public ResourcePackManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), "rpack_status.yml");
        this.outputZip = new File(plugin.getDataFolder(), "combined_rpack.zip");
        loadConfig();
    }

    private void loadConfig() {
        if (!configFile.exists()) {
            plugin.saveResource("rpack_status.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(configFile);
    }

    private void saveConfig() {
        try {
            config.save(configFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save rpack_status.yml!");
            e.printStackTrace();
        }
    }

    /**
     * Combines all plugins' resource packs based on their manifest files.
     */
    public void combineResourcePacks() {
        boolean shouldCombine = !config.getBoolean("resourcepack.combined", false)
                || !CURRENT_VERSION.equals(config.getString("resourcepack.version", ""));

        if (!shouldCombine) return;

        plugin.getLogger().info("[R PACK] Combining resource packs...");

        Set<String> includedPlugins = new HashSet<>();
        Map<String, Integer> addedFilesCount = new HashMap<>(); // track duplicates

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputZip))) {

            for (Plugin p : Bukkit.getPluginManager().getPlugins()) {
                if (!(p instanceof JavaPlugin j)) continue;

                File jarFile = getPluginJarFile(j);
                if (jarFile == null) continue;

                try (JarFile jar = new JarFile(jarFile)) {

                    JarEntry manifestEntry = jar.getJarEntry("rpack/rpack.json");
                    if (manifestEntry == null) continue;

                    try (InputStream manifestStream = jar.getInputStream(manifestEntry);
                         InputStreamReader reader = new InputStreamReader(manifestStream)) {

                        Type type = new TypeToken<Map<String, List<String>>>() {}.getType();
                        Map<String, List<String>> manifest = gson.fromJson(reader, type);
                        List<String> files = manifest.get("files");
                        if (files == null) continue;

                        for (String filePath : files) {
                            String zipPath = filePath;

                            // Handle duplicates: add a number suffix
                            if (addedFilesCount.containsKey(filePath)) {
                                int count = addedFilesCount.get(filePath) + 1;
                                addedFilesCount.put(filePath, count);

                                int dotIndex = filePath.lastIndexOf('.');
                                if (dotIndex > 0) {
                                    zipPath = filePath.substring(0, dotIndex) + "_" + count + filePath.substring(dotIndex);
                                } else {
                                    zipPath = filePath + "_" + count;
                                }

                                plugin.getLogger().warning("[R PACK] Duplicate file detected: " + filePath +
                                        " from plugin " + j.getName() + " renamed to " + zipPath);
                            } else {
                                addedFilesCount.put(filePath, 0);
                            }

                            JarEntry fileEntry = jar.getJarEntry("rpack/" + filePath);
                            if (fileEntry == null) continue;

                            zos.putNextEntry(new ZipEntry(zipPath));
                            try (InputStream is = jar.getInputStream(fileEntry)) {
                                is.transferTo(zos);
                            }
                            zos.closeEntry();
                        }

                        includedPlugins.add(p.getName());
                    }

                } catch (IOException e) {
                    plugin.getLogger().warning("Failed to read rpack from plugin " + p.getName());
                    e.printStackTrace();
                }
            }

        } catch (IOException e) {
            plugin.getLogger().severe("Failed to create combined resource pack zip! " + Arrays.toString(e.getStackTrace()));
            return;
        }

        // Update config
        config.set("resourcepack.combined", true);
        config.set("resourcepack.version", CURRENT_VERSION);
        config.set("resourcepack.generatedAt", Instant.now().toString());
        config.set("resourcepack.includedPlugins", includedPlugins);
        config.set("resourcepack.bukkitversion", Bukkit.getVersion());
        saveConfig();

        // Fire event
        Bukkit.getPluginManager().callEvent(new ResourcePackCombinedEvent(outputZip, CURRENT_VERSION));

        plugin.getLogger().info("[R PACK] Resource pack combined successfully!");
    }



    /**
     * Returns the JAR file for a plugin. Uses reflection to access protected getFile().
     */
    private File getPluginJarFile(JavaPlugin plugin) {
        try {
            var method = JavaPlugin.class.getDeclaredMethod("getFile");
            method.setAccessible(true);
            return (File) method.invoke(plugin);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to get JAR file for plugin " + plugin.getName());
            return null;
        }
    }

    public File getCombinedResourcePack() {
        return outputZip;
    }

    public boolean isCombined() {
        return config.getBoolean("resourcepack.combined", false)
                && CURRENT_VERSION.equals(config.getString("resourcepack.version", ""));
    }

    public String getVersion() {
        return CURRENT_VERSION;
    }
}
