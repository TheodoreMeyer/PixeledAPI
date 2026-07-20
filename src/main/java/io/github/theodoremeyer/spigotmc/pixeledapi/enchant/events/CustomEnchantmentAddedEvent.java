package io.github.theodoremeyer.spigotmc.pixeledapi.enchant.events;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class CustomEnchantmentAddedEvent
        extends CustomEnchantmentEvent {

    private final AddMethod method;

    public CustomEnchantmentAddedEvent(
            ItemStack item,
            NamespacedKey enchantment,
            int level,
            @Nullable Entity actor,
            AddMethod method
    ) {
        super(item, enchantment, level, actor);

        this.method = method;
    }

    public AddMethod getMethod() {
        return method;
    }

    public enum AddMethod {

        COMMAND,
        ANVIL,
        ENCHANTING_TABLE,
        LOOT,
        CRAFT,
        PLUGIN,
        UNKNOWN
    }
}