package io.github.theodoremeyer.spigotmc.pixeledapi.geyser;

import io.github.theodoremeyer.spigotmc.pixeledapi.block.CustomBlock;
import io.github.theodoremeyer.spigotmc.pixeledapi.item.CustomItem;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;

public final class GeyserService {

    private final GeyserItemMapper items;
    private final GeyserBlockMapper blocks;

    public GeyserService() {
        this.items = new GeyserItemMapper();
        this.blocks = new GeyserBlockMapper();
    }

    public CustomItemDefinition.Builder itemBuilder(CustomItem item) {
        return items.builder(
                item
        );
    }

    public CustomBlockData.Builder blockBuilder(
            CustomBlock block
    ) {

        return blocks.blockBuilder(
                block
        );
    }

    public CustomBlockComponents.Builder blockComponents(
            CustomBlock block
    ) {

        return blocks.componentsBuilder(
                block
        );
    }
}