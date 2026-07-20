package io.github.theodoremeyer.spigotmc.pixeledapi.enchant.events;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class CustomEnchantmentRemovedEvent
        extends CustomEnchantmentEvent {

    private final RemoveMethod method;

    public CustomEnchantmentRemovedEvent(
            ItemStack item,
            NamespacedKey enchantment,
            int level,
            @Nullable Entity actor,
            RemoveMethod method
    ) {
        super(item, enchantment, level, actor);

        this.method = method;
    }

    public RemoveMethod getMethod() {
        return method;
    }

    public enum RemoveMethod {

        GRINDSTONE,
        ANVIL,
        PLUGIN,
        COMMAND,
        UNKNOWN
    }
}