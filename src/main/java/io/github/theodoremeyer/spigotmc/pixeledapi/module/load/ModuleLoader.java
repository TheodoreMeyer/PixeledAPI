package io.github.theodoremeyer.spigotmc.pixeledapi.module.load;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixeledAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.ModuleManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.Module;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.jar.JarFile;
import java.util.jar.JarEntry;
import java.io.InputStream;
import org.bukkit.configuration.file.YamlConfiguration;

public class ModuleLoader {

    private final PixeledAPI plugin;
    private final ModuleManager moduleManager;

    public ModuleLoader(PixeledAPI plugin, ModuleManager moduleManager) {
        this.plugin = plugin;
        this.moduleManager = moduleManager;
    }

    public void loadExternalModules() {
        File modulesDir = new File(plugin.getDataFolder(), "modules");
        if (!modulesDir.exists()) modulesDir.mkdirs();

        File[] jars = modulesDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jars == null) return;

        for (File jar : jars) {
            try {
                loadModuleJar(jar);
            } catch (Exception e) {
                plugin.getLogger().severe("Failed to load module jar: " + jar.getName());
                e.printStackTrace();
            }
        }
    }

    private void loadModuleJar(File jarFile) throws Exception {
        JarFile jar = new JarFile(jarFile);

        JarEntry entry = jar.getJarEntry("module.yml");
        if (entry == null) {
            throw new IllegalStateException("module.yml not found in " + jarFile.getName());
        }

        YamlConfiguration yaml;
        try (InputStream in = jar.getInputStream(entry)) {
            yaml = YamlConfiguration.loadConfiguration(new java.io.InputStreamReader(in));
        }

        String mainClass = yaml.getString("main");
        if (mainClass == null) {
            throw new IllegalStateException("module.yml missing 'main'");
        }

        URLClassLoader loader = new URLClassLoader(
                new URL[]{jarFile.toURI().toURL()},
                plugin.getpluginClassLoader()
        );

        Class<?> clazz = Class.forName(mainClass, true, loader);

        if (!Module.class.isAssignableFrom(clazz)) {
            throw new IllegalStateException(mainClass + " does not extend Module");
        }

        Module module = (Module) clazz
                .getConstructor(JavaPlugin.class)
                .newInstance(plugin);

        moduleManager.registerModule(module);

        plugin.getLogger().info("[ModuleLoader] Loaded module: " + module.getInfo().name());
    }
}
