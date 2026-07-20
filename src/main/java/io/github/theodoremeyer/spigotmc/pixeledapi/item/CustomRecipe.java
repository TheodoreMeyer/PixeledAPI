package io.github.theodoremeyer.spigotmc.pixeledapi.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Recipe;

public class CustomRecipe {

    private final String moduleName;
    private final Recipe recipe;
    private final NamespacedKey key;
    private boolean autoDiscover;

    public CustomRecipe(String moduleName, Recipe recipe, NamespacedKey key) {
        this(moduleName, recipe, key, false);
    }

    public CustomRecipe(String moduleName, Recipe recipe, NamespacedKey key, boolean autoDiscover) {
        this.moduleName = moduleName;
        this.recipe = recipe;
        this.key = key;
        this.autoDiscover = autoDiscover;
    }

    public String getModuleName() {
        return moduleName;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public NamespacedKey getKey() {
        return key;
    }

    public boolean isAutoDiscover() {
        return autoDiscover;
    }
}
