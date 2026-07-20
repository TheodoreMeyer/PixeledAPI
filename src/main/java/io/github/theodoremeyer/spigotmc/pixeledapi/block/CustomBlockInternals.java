package io.github.theodoremeyer.spigotmc.pixeledapi.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.jetbrains.annotations.Nullable;

final class CustomBlockInternals {

    void set(Block block, NamespacedKey key) {
       Identifier id = toNms(key);

        net.minecraft.world.level.block.Block nmsBlock =
                BuiltInRegistries.BLOCK
                        .get(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Unknown custom block: " + key
                                ))
                        .value();

        if (nmsBlock == Blocks.AIR && !id.equals(Identifier.withDefaultNamespace("air"))) {
            throw new IllegalArgumentException(
                    "Unknown custom block: " + key
            );
        }

        ServerLevel world =
                ((CraftWorld) block.getWorld())
                        .getHandle();

        BlockPos pos =
                new BlockPos(
                        block.getX(),
                        block.getY(),
                        block.getZ()
                );

        world.setBlock(
                pos,
                nmsBlock.defaultBlockState(),
                3
        );
    }

    @Nullable
    NamespacedKey get(
            Block block
    ) {

        net.minecraft.world.level.block.Block nmsBlock =
                ((CraftBlock) block)
                        .getNMS()
                        .getBlock();

        Identifier id =
                BuiltInRegistries.BLOCK.getKey(nmsBlock);

        if (id == null) return null;

        if ("minecraft".equals(id.getNamespace())) {
            return null;
        }

        return fromNms(id);
    }

    boolean isCustom(Block block) {
        return get(block) != null;
    }

    boolean exists(NamespacedKey key) {
        return BuiltInRegistries.BLOCK
                .containsKey(toNms(key));
    }

    private Identifier toNms(NamespacedKey key) {
        return Identifier
                .fromNamespaceAndPath(
                        key.getNamespace(),
                        key.getKey()
                );
    }

    private NamespacedKey fromNms(Identifier id) {
        return new NamespacedKey(
                id.getNamespace(),
                id.getPath()
        );
    }
}