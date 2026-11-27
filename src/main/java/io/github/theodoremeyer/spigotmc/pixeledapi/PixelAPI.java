package io.github.theodoremeyer.spigotmc.pixeledapi;

import io.github.theodoremeyer.spigotmc.pixeledapi.block.CustomBlockService;
import io.github.theodoremeyer.spigotmc.pixeledapi.command.CommandService;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.DataManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.FileManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.module.IModuleDataStore;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.player.PlayerData;
import io.github.theodoremeyer.spigotmc.pixeledapi.data.player.PlayerDataStore;
import io.github.theodoremeyer.spigotmc.pixeledapi.datapack.DataPackService;
import io.github.theodoremeyer.spigotmc.pixeledapi.enchant.EnchantmentService;
import io.github.theodoremeyer.spigotmc.pixeledapi.geyser.GeyserService;
import io.github.theodoremeyer.spigotmc.pixeledapi.hook.HookManager;
import io.github.theodoremeyer.spigotmc.pixeledapi.hook.IHook;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.CustomItemRegistry;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.CustomItem;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.CustomRecipe;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.RecipeRegistry;
import io.github.theodoremeyer.spigotmc.pixeledapi.module.Module;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class PixelAPI {

    public static PixeledAPI plugin;

    protected PixelAPI(PixeledAPI plugin) {
        PixelAPI.plugin = plugin;
    }

    /*
    MODULE API
     */
    public static void registerModule(Module module) {
        plugin.getModuleManager().registerModule(module);
    }

    public static <T extends Module> T getModule(Class<T> clazz) {
        return plugin.getModuleManager().getModule(clazz);
    }

    public static Module getModule(String name) {
       return plugin.getModuleManager().getModule(name);
    }

    public static Collection<Module> getAllModules() {
        return plugin.getModuleManager().getAllModules();
    }

    /*
    DATA
     */

    public static FileManager getFileManager(JavaPlugin javaPlugin) {
        return plugin.getorLoadFileManager(javaPlugin);
    }

    public static DataManager getDataManager() { return plugin.getDataManager(); }

    // Get the PlayerDataStore for per-player data
    public static PlayerDataStore getPlayerDataStore() {
        return plugin.getDataManager().getStore("player");
    }

    // Shortcut: get PlayerData for a Player or OfflinePlayer UUID
    public static PlayerData getPlayerData(Player player) {
        return getPlayerDataStore().getOrCreate(player);
    }

    public static PlayerData getPlayerData(UUID uuid) {
        return getPlayerDataStore().get(uuid);
    }

    public static PlayerData getPlayerData(UUID uuid, String name) {
        return getPlayerDataStore().getOrCreate(uuid, name);
    }

    public static OfflinePlayer getOfflinePlayer(UUID uuid) {
        return getPlayerDataStore().get(uuid).getOfflinePlayer();
    }

    public static OfflinePlayer getOfflinePlayer(String name) {
        if (name == null || name.isEmpty()) return null;
        PlayerDataStore pds = getPlayerDataStore();
        for (PlayerData pd : pds.getAllCachedPlayerData()) {
            if (pd.getName().equalsIgnoreCase(name)) {
                return pd.getOfflinePlayer();
            }
        }
        return null;
    }

    // Logging helpers
    public static void log(String message) {
        plugin.getLogger().info(message);
    }

    public static void warn(String message) {
        plugin.getLogger().warning(message);
    }

    public static void log(Module module, String message) {
        plugin.getLogger().info("[" + module.getInfo().name() + "] " + message);
    }

    // Get all online PlayerData
    public static Collection<PlayerData> getAllOnlinePlayerData() {
        List<PlayerData> onlineData = new ArrayList<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerData pdata = getPlayerData(player);
            if (pdata != null) onlineData.add(pdata);
        }
        return onlineData;
    }

    // Shortcut: check if a module is enabled
    public static boolean isModuleEnabled(String name) {
        Module m = getModule(name);
        return m != null && m.isEnabled();
    }

    /**
     * Module-specific data stores
     */
    public static <T extends ConfigurationSerializable> IModuleDataStore<T> createModuleStore(String moduleName, Class<T> clazz) {
        return getDataManager().createModuleStore(moduleName, clazz);
    }

    public static <T extends ConfigurationSerializable> IModuleDataStore<T> getModuleStore(String moduleName, Class<T> clazz) {
        return getDataManager().getModuleStore(moduleName, clazz);
    }

    /*
    ITEM
     */
    public static CustomItemRegistry getCustomItemRegistry() {
        return plugin.getItemRegistry();
    }

    public static CustomItem createCustomItem(JavaPlugin javaPlugin, Material material) {
        return new CustomItem(javaPlugin, plugin.getItemRegistry(), material);
    }

    public static RecipeRegistry getRecipeRegistry() {
        return plugin.getRecipeRegistry();
    }

    public static void registerRecipe(CustomRecipe recipe) {
        plugin.getRecipeRegistry().registerRecipe(recipe);
    }

    public static void unregisterModuleRecipes(String moduleName) {
        plugin.getRecipeRegistry().unregisterRecipes(moduleName);
    }

    /*
    Block
     */
    public static CustomBlockService getCustomBlockService() {
        return plugin.getBlockRegistry();
    }

    /*
    Enchantment
     */
    public static EnchantmentService getEnchantmentService() {
        return plugin.getEnchantmentService();
    }

    /*
    Command
     */
    public static CommandService getCommandService() {
        return plugin.getCommandService();
    }

    /*
    HOOK
     */
    public static HookManager getHookManager() {
        return plugin.getHookManager();
    }

    @SuppressWarnings("unchecked")
    public static <T extends IHook> T getHook(String name) {
        return getHookManager().getHook(name);
    }

    /*
    Geyser
     */
    @Nullable
    public static GeyserService getGeyserService() {
        return plugin.getGeyserService();
    }

    /*
    DataPack
     */
    public DataPackService getDataPackService() {
        return plugin.getDataPackService();
    }

    /*
    Key system
     */
    /**
     * plugin + module + key
     */
    @Deprecated
    public static NamespacedKey createNameSpaceKey(JavaPlugin plugin, Module module, String key) {
        return new NamespacedKey(
                plugin,
                normalizeNameSpaceKey(module.getInfo().name()) + "." + normalizeNameSpaceKey(key)
        );
    }

    public static NamespacedKey pixelNameSpaceKey(Module module, String key) {
        return new NamespacedKey(
                plugin,
                normalizeNameSpaceKey(module.getInfo().name()) + "." + normalizeNameSpaceKey(key)
        );
    }


    public static NamespacedKey pixelNameSpaceKey(String moduleName, String key) {
        return new NamespacedKey(
                plugin,
                normalizeNameSpaceKey(moduleName) + "." + normalizeNameSpaceKey(key)
        );
    }

    /**
     * plugin + moduleName + key
     */
    @Deprecated
    public static NamespacedKey createNameSpaceKey(JavaPlugin plugin, String moduleName, String key) {
        return new NamespacedKey(
                plugin,
                normalizeNameSpaceKey(moduleName) + "." + normalizeNameSpaceKey(key)
        );
    }

    private static String normalizeNameSpaceKey(String input) {
        return input.toLowerCase().replace(" ", "_");
    }
}
