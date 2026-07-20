package io.github.theodoremeyer.spigotmc.pixeledapi.geyser;

import io.github.theodoremeyer.spigotmc.pixeledapi.item.CustomItem;
import org.bukkit.NamespacedKey;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.java.JavaItemDataComponents;
import org.geysermc.geyser.api.util.Identifier;

final class GeyserItemMapper {

    CustomItemDefinition.Builder builder(CustomItem item) {

        if (item.getKey() == null) {
            throw new IllegalStateException(
                    "CustomItem missing key."
            );
        }

        if (item.getModelKey() == null) {
            throw new IllegalStateException(
                    "CustomItem "
                            + item.getKey()
                            + " missing modelKey."
            );
        }

        Identifier bedrockId = toIdentifier(item.getKey());

        Identifier modelId = Identifier.of(item.getModelKey());

        CustomItemDefinition.Builder builder =
                CustomItemDefinition.builder(
                        bedrockId,
                        modelId
                );

        if (item.getDisplayName() != null) {
            builder.displayName(item.getDisplayName());
        }

        /*
         * Match Java stack size.
         */

        builder.component(
                JavaItemDataComponents.MAX_STACK_SIZE,
                item.getMaterial().getMaxStackSize()
        );

        return builder;
    }

    private Identifier toIdentifier(
            NamespacedKey key
    ) {

        return Identifier.of(
                key.getNamespace(),
                key.getKey()
        );
    }
}