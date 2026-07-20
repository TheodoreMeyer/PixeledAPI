package io.github.theodoremeyer.spigotmc.pixeledapi.item;

import io.github.theodoremeyer.spigotmc.pixeledapi.PixelAPI;
import io.github.theodoremeyer.spigotmc.pixeledapi.block.CustomBlock;
import net.minecraft.network.protocol.game.ClientboundTrackedWaypointPacket;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class CustomItem {

    private final JavaPlugin plugin;
    private final CustomItemRegistry registry;
    private final Material material;

    private String displayName;
    private final List<String> lore = new ArrayList<>();

    /*
     * Legacy identity fields
     */
    private String itemName;

    /*
     * New preferred identity
     */
    private NamespacedKey key;
    private String modelKey;

    private Byte tagValue;
    private Integer customModelData;

    private final List<Enchantment> enchantments =
            new ArrayList<>();

    private final List<Consumer<ItemMeta>>
            metaModifiers =
            new ArrayList<>();

    private CustomBlock customBlock;

    public CustomItem(JavaPlugin plugin, CustomItemRegistry registry, Material material) {
        this.plugin = plugin;
        this.registry = registry;
        this.material = material;
    }

    /*
     * ---------- Identity ----------
     */

    /**
     * Legacy API.
     */
    @Deprecated
    public CustomItem setModuleAndName(String moduleName, String itemName) {
        this.itemName = itemName;
        this.key = new NamespacedKey(
                moduleName.toLowerCase(),
                itemName.toLowerCase()
        );
        return this;
    }

    /**
     * Preferred API.
     */
    public CustomItem setKey(NamespacedKey key) {
        this.key = key;
        this.itemName = key.getKey();
        return this;
    }

    /*
     * ---------- Metadata ----------
     */
    public CustomItem setDisplayName(String name) {
        this.displayName =
                ChatColor.translateAlternateColorCodes('&', name);
        return this;
    }

    public CustomItem addLore(String line) {
        lore.add(
                ChatColor.translateAlternateColorCodes('&', line)
        );
        return this;
    }

    public CustomItem addLore(List<String> lines) {
        lines.forEach(this::addLore);
        return this;
    }

    public CustomItem setTagValue(byte value) {
        this.tagValue = value;
        return this;
    }

    public CustomItem setModelKey(String modelKey) {
        this.modelKey = modelKey;

        return this;
    }

    public CustomItem addEnchantment(Enchantment enchantment) {
        enchantments.add(enchantment);
        return this;
    }

    public CustomItem setCustomModelData(int data) {
        this.customModelData = data;

        return this;
    }

    public <T> CustomItem addPersistentData(NamespacedKey key,
            PersistentDataType<?, T> type, T value
    ) {

        metaModifiers.add(meta ->
                meta.getPersistentDataContainer()
                        .set(key, type, value)
        );
        return this;
    }

    public CustomItem customBlock(CustomBlock block) {
        this.customBlock = block;
        return this;
    }

    public CustomBlock getCustomBlock() { return customBlock; }

    /*
     * ---------- Build ----------
     */

    public ItemStack build() {

        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();

        if (meta == null) return item;

        if (displayName != null)
            meta.setDisplayName(displayName);

        if (!lore.isEmpty()) meta.setLore(lore);

        if (key != null) {

            NamespacedKey tag =
                    registry.getOrCreateTag(
                            key.getNamespace(),
                            key.getKey()
                    );

            meta.getPersistentDataContainer()
                    .set(
                            tag,
                            PersistentDataType.BYTE,
                            tagValue == null
                                    ? (byte) 1
                                    : tagValue
                    );

            if (customModelData == null) {
                customModelData =
                        registry.getOrReserveModelId(
                                key.getNamespace(),
                                key.getKey()
                        );
            }

            meta.setCustomModelData(customModelData);
        }

        for (Enchantment e : enchantments) {
            meta.addEnchant(e, 1, true);
        }

        for (Consumer<ItemMeta> modifier : metaModifiers) {
            modifier.accept(meta);
        }

        item.setItemMeta(meta);

        return item;
    }

    /*
     * ---------- Recipes ----------
     */

    public void registerShapedRecipe(String[] shape,
            Map<Character, Material> ingredients
    ) {

        if (key == null)
            throw new IllegalStateException(
                    "Item key not set."
            );

        NamespacedKey recipeKey =
                new NamespacedKey(
                        plugin,
                        key.getNamespace()
                                + "_"
                                + key.getKey()
                );

        ShapedRecipe recipe =
                new ShapedRecipe(recipeKey, build());

        recipe.shape(shape);

        for (Map.Entry<Character, Material> entry : ingredients.entrySet()) {

            recipe.setIngredient(
                    entry.getKey(),
                    entry.getValue()
            );
        }

        PixelAPI.registerRecipe(
                new CustomRecipe(
                        key.getNamespace(), recipe, recipeKey
                )
        );
    }

    public void registerShapelessRecipe(List<Material> ingredients) {
        if (key == null)
            throw new IllegalStateException(
                    "Item key not set."
            );

        NamespacedKey recipeKey =
                new NamespacedKey(
                        plugin,
                        key.getNamespace()
                                + "_"
                                + key.getKey()
                );

        ShapelessRecipe recipe =
                new ShapelessRecipe(
                        recipeKey,
                        build()
                );

        for (Material mat :
                ingredients) {

            recipe.addIngredient(
                    mat
            );
        }

        PixelAPI.registerRecipe(
                new CustomRecipe(
                        key.getNamespace(),
                        recipe,
                        recipeKey
                )
        );
    }

    /*
     * ---------- Getters ----------
     */

    public NamespacedKey getKey() {
        return key;
    }

    public Byte getTagValue() {
        return tagValue;
    }

    public Integer getCustomModelData() {
        return customModelData;
    }

    public Material getMaterial() {
        return material;
    }

    public String getItemName() {
        return itemName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<Consumer<ItemMeta>> getMetaModifiers() {
        return List.copyOf(metaModifiers);
    }

    public String getModelKey() {
        return modelKey;
    }

    public List<Enchantment> getEnchantments() {
        return List.copyOf(enchantments);
    }

    public List<String> getLore() {
        return List.copyOf(lore);
    }

    public boolean isCustom(ItemStack item) {
        if (item == null) return false;
        if (item.getType() != material) return false;
        if (!item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();

        return meta.hasCustomModelData()
                && customModelData != null
                && meta.getCustomModelData()
                == customModelData;
    }
}