package io.github.theodoremeyer.spigotmc.pixeledapi.block;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.jetbrains.annotations.Nullable;

final class InternalCustomBlockService {

    private final CustomBlockInternals internals;

    public InternalCustomBlockService() {
        this.internals = new CustomBlockInternals();
    }

    public void set(Block block, NamespacedKey key) {
        internals.set(block, key);
    }

    public @Nullable NamespacedKey get(Block block) {
        return internals.get(block);
    }

    public boolean isCustom(Block block) {
        return internals.isCustom(block);
    }

    public boolean exists(NamespacedKey key) {
        return internals.exists(key);
    }
}