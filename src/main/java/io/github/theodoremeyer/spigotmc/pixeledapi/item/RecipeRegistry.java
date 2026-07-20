package io.github.theodoremeyer.spigotmc.pixeledapi.item;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class RecipeRegistry implements Listener {

    private final Map<String, List<CustomRecipe>> moduleRecipes = new HashMap<>();
    private final Set<NamespacedKey> allKeys = new HashSet<>();

    public void enable(JavaPlugin plugin) {
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void disable() {
        HandlerList.unregisterAll(this);
    }

    public void registerRecipe(CustomRecipe customRecipe) {
        NamespacedKey key = customRecipe.getKey();
        if (allKeys.contains(key)) {
            throw new IllegalArgumentException("Recipe key already used: " + key);
        }

        Bukkit.addRecipe(customRecipe.getRecipe());
        allKeys.add(key);

        moduleRecipes.computeIfAbsent(customRecipe.getModuleName(), k -> new ArrayList<>()).add(customRecipe);
    }

    public void unregisterRecipes(String moduleName) {
        List<CustomRecipe> recipes = moduleRecipes.get(moduleName);
        if (recipes == null) return;

        for (CustomRecipe recipe : recipes) {
            Bukkit.removeRecipe(recipe.getKey());
            allKeys.remove(recipe.getKey());
        }

        moduleRecipes.remove(moduleName);
    }

    public List<CustomRecipe> getRecipes(String moduleName) {
        return moduleRecipes.getOrDefault(moduleName, Collections.emptyList());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        for (List<CustomRecipe> recipeList : moduleRecipes.values()) {
            for (CustomRecipe recipe : recipeList) {
                if (recipe.isAutoDiscover()) e.getPlayer().discoverRecipe(recipe.getKey());
            }
        }
    }
}
