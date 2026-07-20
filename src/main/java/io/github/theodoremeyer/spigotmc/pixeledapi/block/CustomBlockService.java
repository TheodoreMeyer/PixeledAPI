package io.github.theodoremeyer.spigotmc.pixeledapi.block;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unchecked")
public final class CustomBlockService {

    private final CustomBlockRegistry registry;

    private final NamespacedKey keyId;
    private final NamespacedKey keyModel;
    private final NamespacedKey keyFacing;

    public CustomBlockService() {
        NamespacedKey base =
                new NamespacedKey(
                        "pixeledapi",
                        "custom_block"
                );

        this.registry = new CustomBlockRegistry();

        this.keyId =
                new NamespacedKey(
                        base.getNamespace(),
                        "custom_block"
                );

        this.keyModel =
                new NamespacedKey(
                        base.getNamespace(),
                        "custom_block_model"
                );

        this.keyFacing =
                new NamespacedKey(
                        base.getNamespace(),
                        "custom_block_facing"
                );
    }

    public void register(CustomBlock block) { registry.register(block); }

    public void place(Block block, NamespacedKey id) {
        CustomBlock custom = registry.get(id);

        if (custom == null) {
            throw new IllegalArgumentException(
                    "Unknown custom block: " + id
            );
        }

        block.setType(
                custom.getMaterial(),
                false
        );

        if (!(block.getState()
                instanceof TileState state)) {

            return;
        }

        var pdc =
                state.getPersistentDataContainer();

        pdc.set(
                keyId,
                PersistentDataType.STRING,
                id.toString()
        );

        if (custom.getModelKey() != null) {

            pdc.set(
                    keyModel,
                    PersistentDataType.STRING,
                    custom.getModelKey()
            );
        }

        for (String key :
                custom.getDataValues().keySet()) {

            Object value =
                    custom.getDataValues()
                            .get(key);

            PersistentDataType<?,?> type =
                    custom.getDataTypes()
                            .get(key);

            if (value == null ||
                    type == null) {
                continue;
            }

            pdc.set(
                    createKey(key),
                    (PersistentDataType<Object,Object>)
                            type,
                    value
            );
        }

        state.update(
                true,
                false
        );
    }

    public boolean isCustom(
            Block block
    ) {

        return getId(block) != null;
    }

    public @Nullable NamespacedKey getId(
            Block block
    ) {

        if (!(block.getState()
                instanceof TileState state)) {

            return null;
        }

        String raw =
                state.getPersistentDataContainer()
                        .get(
                                keyId,
                                PersistentDataType.STRING
                        );

        if (raw == null) {
            return null;
        }

        return NamespacedKey.fromString(raw);
    }

    public @Nullable CustomBlock get(
            Block block
    ) {

        NamespacedKey id =
                getId(block);

        if (id == null) {
            return null;
        }

        return registry.get(id);
    }

    private NamespacedKey createKey(
            String key
    ) {

        return new NamespacedKey(
                keyId.getNamespace(),
                "customblock_" + key
        );
    }
}