package io.github.theodoremeyer.spigotmc.pixeledapi;

import io.github.theodoremeyer.spigotmc.pixeledapi.block.CustomBlockService;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.CommandService;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.DataManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.FileManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.player.PlayerDataStore;
import io.github.theodoremeyer.spigotmc.pixeledapi.datapack.DataPackService;
import io.github.theodoremeyer.spigotmc.pixeledapi.enchant.EnchantmentService;
import io.github.theodoremeyer.spigotmc.pixeledapi.event.module.PreModuleLoad;
import io.github.theodoremeyer.spigotmc.pixeledapi.geyser.GeyserService;
import io.github.theodoremeyer.spigotmc.pixeledapi.hook.HookManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.CustomItemRegistry;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.RecipeRegistry;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.ModuleManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.load.ModuleLoader;
import io.github.theodoremeyer.spigotmc.pixeledapi.rank.RanksModule;
import io.github.theodoremeyer.spigotmc.pixeledapi.rpack.ResourcePackManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class PixeledAPI extends JavaPlugin {

    private final PixelAPI api;
    private final ModuleManager moduleManager;
    private final ModuleLoader moduleLoader;
    private final HookManager hookManager;
    private final DataManager dataManager;

    private final CustomItemRegistry itemRegistry;
    private final RecipeRegistry recipeRegistry;

    private final CommandService commandsService;
    private final EnchantmentService enchantmentService;
    private final DataPackService dataPackService;
    private final CustomBlockService blockRegistry = new CustomBlockService();
    private @Nullable GeyserService geyserService = null;

    private boolean preEnabled = false;

    public final Map<JavaPlugin, FileManager> fileManagerMap = new HashMap<>();

    public PixeledAPI() {
        this.api = new PixelAPI(this);
        this.hookManager = new HookManager(this);
        this.moduleManager = new ModuleManager(this);
        this.moduleLoader = new ModuleLoader(this, moduleManager);
        this.dataManager = new DataManager(getDataFolder());
        dataManager.registerStore("player", new PlayerDataStore());

        this.itemRegistry = new CustomItemRegistry(this);
        this.recipeRegistry = new RecipeRegistry();

        this.commandsService = new CommandService();
        this.enchantmentService = new EnchantmentService();
        this.dataPackService = new DataPackService(this);
    }


    @Override
    public void onEnable() {
        dataManager.getStore("player").load();
        recipeRegistry.enable(this);

        if (!preEnabled) {
            if (Bukkit.getPluginManager()
                    .isPluginEnabled("Geyser-Spigot")) {

                this.geyserService = new GeyserService();

            } else {

                this.geyserService = null;
            }

            //other
            new ResourcePackManager(this).combineResourcePacks();
            hookManager.enable();
            moduleLoader.loadExternalModules();
            PreModuleLoad event = new PreModuleLoad(moduleManager);
            Bukkit.getPluginManager().callEvent(event);
            preEnabled = true;
        }
        moduleManager.registerModule(new RanksModule(this));

        Bukkit.getScheduler().runTaskLater(this, () -> {
            moduleManager.enableAllModules();
            getLogger().info("Loaded all Modules!");
        }, 20);
    }

    @Override
    public void onDisable() {
        moduleManager.disableAllModules();

        fileManagerMap.values().forEach(FileManager::saveAll);
        dataManager.saveAllStores();
        getLogger().info("Disabled all Modules!");
        recipeRegistry.disable();

        commandsService.unregisterAll(this);
    }

    //API
    public ModuleManager getModuleManager() { return moduleManager; }
    public HookManager getHookManager() { return hookManager; }
    public ClassLoader getpluginClassLoader() { return getClassLoader(); }

    DataManager getDataManager() { return dataManager; }
    CustomItemRegistry getItemRegistry() { return itemRegistry; }
    RecipeRegistry getRecipeRegistry() { return recipeRegistry; }
    EnchantmentService getEnchantmentService() { return enchantmentService; }
    DataPackService getDataPackService() { return dataPackService; }
    CustomBlockService getBlockRegistry() { return blockRegistry; }
    @Nullable GeyserService getGeyserService() { return geyserService; }
    CommandService getCommandService() { return commandsService; }

    public FileManager getorLoadFileManager(JavaPlugin javaPlugin) {
        if (fileManagerMap.containsKey(javaPlugin)) {
            return fileManagerMap.get(javaPlugin);
        } else {
            FileManager manager = new FileManager(javaPlugin);
            fileManagerMap.put(javaPlugin, manager);
            return manager;
        }
    }
}
