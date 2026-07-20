package io.github.theodoremeyer.spigotmc.pixeledapi.enchant.events;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class CustomEnchantmentEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final ItemStack item;
    private final NamespacedKey enchantment;
    private final int level;

    // Optional source entity/player
    private final @Nullable Entity actor;

    protected CustomEnchantmentEvent(
            ItemStack item,
            NamespacedKey enchantment,
            int level,
            @Nullable Entity actor
    ) {
        this.item = item;
        this.enchantment = enchantment;
        this.level = level;
        this.actor = actor;
    }

    public ItemStack getItem() {
        return item;
    }

    public NamespacedKey getEnchantment() {
        return enchantment;
    }

    public int getLevel() {
        return level;
    }

    public @Nullable Entity getActor() {
        return actor;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}