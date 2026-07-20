package io.github.theodoremeyer.spigotmc.pixeledapi.block;

import org.bukkit.NamespacedKey;

import java.util.HashMap;
import java.util.Map;

final class CustomBlockRegistry {

    private final Map<NamespacedKey, CustomBlock>
            blocks =
            new HashMap<>();

    void register(
            CustomBlock block
    ) {

        blocks.put(
                block.getId(),
                block
        );
    }

    CustomBlock get(
            NamespacedKey id
    ) {

        return blocks.get(id);
    }
}