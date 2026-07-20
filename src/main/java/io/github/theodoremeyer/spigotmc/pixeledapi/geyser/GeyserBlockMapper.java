package io.github.theodoremeyer.spigotmc.pixeledapi.geyser;

import io.github.theodoremeyer.spigotmc.pixeledapi.block.CustomBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.bukkit.Material;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.component.BoxComponent;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.component.GeometryComponent;

import java.util.ArrayList;
import java.util.List;

final class GeyserBlockMapper {

    CustomBlockData.Builder blockBuilder(CustomBlock block) {
        validate(block);

        return CustomBlockData.builder()
                .name(block.getBlockName())
                .components(
                        componentsBuilder(block).build()
                );
    }

    CustomBlockComponents.Builder componentsBuilder(CustomBlock block) {
        validate(block);

        Material material = block.getMaterial();

        List<BoxComponent> boxes = createShapeBoxes(material);

        return CustomBlockComponents.builder()

                /* geometry */
                .geometry(
                        GeometryComponent.builder()
                                .identifier(block.getModelKey())
                                .build()
                )

                /* collision */
                .collisionBoxes(boxes)

                /* selection */
                .selectionBox(
                        boxes.isEmpty()
                                ? BoxComponent.emptyBox()
                                : boxes.get(0)
                )

                /* physics */
                .lightEmission(deriveLightEmission(material))
                .lightDampening(0)
                .friction(deriveFriction(material));
    }

    /* ================= SHAPE ================= */

    private List<BoxComponent> createShapeBoxes(Material material) {

        BlockState state =
                ((CraftBlockData) material.createBlockData())
                        .getState();

        VoxelShape shape =
                state.getCollisionShape(
                        EmptyBlockGetter.INSTANCE,
                        BlockPos.ZERO,
                        CollisionContext.empty()
                );

        List<BoxComponent> result = new ArrayList<>();

        if (shape.isEmpty()) {
            return result;
        }

        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {

            result.add(
                    new BoxComponent(
                            (float) (minX * 16.0),
                            (float) (minY * 16.0),
                            (float) (minZ * 16.0),

                            (float) ((maxX - minX) * 16.0),
                            (float) ((maxY - minY) * 16.0),
                            (float) ((maxZ - minZ) * 16.0)
                    )
            );
        });

        return result;
    }

    /* ================= LIGHT ================= */

    private int deriveLightEmission(Material material) {

        return switch (material) {
            case GLOWSTONE,
                 SEA_LANTERN,
                 SHROOMLIGHT,
                 BEACON -> 15;

            case LANTERN,
                 SOUL_LANTERN -> 14;

            case TORCH,
                 SOUL_TORCH,
                 REDSTONE_TORCH -> 14;

            default -> 0;
        };
    }

    /* ================= FRICTION ================= */

    private float deriveFriction(Material material) {

        return switch (material) {
            case ICE,
                 PACKED_ICE,
                 BLUE_ICE -> 0.98f;

            case SLIME_BLOCK -> 0.8f;

            case HONEY_BLOCK -> 0.5f;

            default -> 0.6f;
        };
    }

    private void validate(CustomBlock block) {

        if (block.getId() == null) {
            throw new IllegalStateException("CustomBlock missing key.");
        }

        if (block.getModelKey() == null) {
            throw new IllegalStateException(
                    "CustomBlock " + block.getId()
                            + " missing modelKey."
            );
        }
    }
}