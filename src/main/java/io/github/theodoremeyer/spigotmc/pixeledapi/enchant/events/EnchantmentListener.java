package io.github.theodoremeyer.spigotmc.pixeledapi.enchant.events;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;

public final class EnchantmentListener implements Listener {

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {

        event.getEnchantsToAdd().forEach((enchant, level) -> {

            NamespacedKey key = enchant.getKey();

            Bukkit.getPluginManager().callEvent(
                    new CustomEnchantmentAddedEvent(
                            event.getItem(),
                            key,
                            level,
                            event.getEnchanter(),
                            CustomEnchantmentAddedEvent.AddMethod.ENCHANTING_TABLE
                    )
            );
        });
    }
}