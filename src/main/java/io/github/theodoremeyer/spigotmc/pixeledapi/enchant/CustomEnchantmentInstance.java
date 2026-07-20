package io.github.theodoremeyer.spigotmc.pixeledapi.enchant;

import org.bukkit.NamespacedKey;

public record CustomEnchantmentInstance(NamespacedKey enchantment, int level) {

}