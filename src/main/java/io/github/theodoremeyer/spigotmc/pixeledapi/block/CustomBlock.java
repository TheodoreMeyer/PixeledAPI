package io.github.theodoremeyer.spigotmc.pixeledapi.block;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;

public final class CustomBlock {

    private final NamespacedKey id;
    private final Material material;

    private String blockName;
    private ItemStack drop;
    private String modelKey;
    private boolean directional;

    private final Map<String, Object> dataValues =
            new HashMap<>();

    private final Map<String, PersistentDataType<?, ?>>
            dataTypes =
            new HashMap<>();

    public CustomBlock(
            NamespacedKey id,
            Material material
    ) {

        if (!material.isBlock()) {
            throw new IllegalArgumentException(
                    "Material must be a block."
            );
        }

        this.id = id;
        this.material = material;
    }

    public CustomBlock name(String blockName) {
        this.blockName = blockName;
        return this;
    }

    public CustomBlock drop(
            ItemStack item
    ) {

        this.drop =
                item == null
                        ? null
                        : item.clone();

        return this;
    }

    public CustomBlock model(
            String modelKey
    ) {

        this.modelKey = modelKey;
        return this;
    }

    public CustomBlock directional() {

        this.directional = true;
        return this;
    }

    public <T,Z> CustomBlock data(
            String key,
            PersistentDataType<T,Z> type,
            Z value
    ) {

        dataTypes.put(key, type);
        dataValues.put(key, value);

        return this;
    }

    public NamespacedKey getId() {
        return id;
    }

    public Material getMaterial() {
        return material;
    }

    public ItemStack getDrop() {

        return drop == null
                ? null
                : drop.clone();
    }

    public String getModelKey() {
        return modelKey;
    }

    public String getBlockName() {
        return blockName;
    }

    public boolean isDirectional() {
        return directional;
    }

    Map<String,Object> getDataValues() {
        return dataValues;
    }

    Map<String,PersistentDataType<?,?>>
    getDataTypes() {
        return dataTypes;
    }
}