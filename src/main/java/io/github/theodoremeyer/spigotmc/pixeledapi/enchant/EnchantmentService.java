package io.github.theodoremeyer.spigotmc.pixeledapi.enchant;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public final class EnchantmentService {
    private final NmsEnchantmentProvider provider = new NmsEnchantmentProvider();

    // ----------------------------
    // Item queries
    // ----------------------------

    public Collection<CustomEnchantmentInstance> getEnchantments(ItemStack item) {
        List<CustomEnchantmentInstance> list = new ArrayList<>();

        Map<NamespacedKey, Integer> raw = provider.getEnchantments(item);

        for (var entry : raw.entrySet()) {
            list.add(new CustomEnchantmentInstance(
                    entry.getKey(),
                    entry.getValue()
            ));
        }

        return List.copyOf(list);
    }

    public int hasEnchantment(ItemStack item, NamespacedKey enchantment) {
        return provider.getEnchantments(item)
                .getOrDefault(enchantment, 0);
    }

    public boolean addEnchantment(ItemStack item, NamespacedKey enchantment, int level) {
        return provider.addEnchantment(item, enchantment, level);
    }

    public boolean removeEnchantment(ItemStack item, NamespacedKey enchantment) {
        return provider.removeEnchantment(item, enchantment);
    }
}