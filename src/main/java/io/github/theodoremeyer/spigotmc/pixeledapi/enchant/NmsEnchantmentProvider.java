package io.github.theodoremeyer.spigotmc.pixeledapi.enchant;

import io.github.theodoremeyer.spigotmc.pixeledapi.enchant.events.CustomEnchantmentAddedEvent;
import io.github.theodoremeyer.spigotmc.pixeledapi.enchant.events.CustomEnchantmentRemovedEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;

import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

final class NmsEnchantmentProvider  {

    public Map<NamespacedKey, Integer> getEnchantments(org.bukkit.inventory.ItemStack item) {
        if (item == null) return Map.of();

        net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(item);

        var enchantments = nms.getEnchantments();

        Map<NamespacedKey, Integer> result = new HashMap<>(enchantments.size());

        enchantments.entrySet().forEach(entry -> {
            var holder = entry.getKey();
            int level = entry.getIntValue();

            var keyOpt = holder.unwrapKey();
            if (keyOpt.isEmpty()) return;

            var id = keyOpt.get().identifier();

            NamespacedKey key = new NamespacedKey(
                    id.getNamespace(),
                    id.getPath()
            );

            result.put(key, level);
        });

        return result;
    }

    public boolean addEnchantment(ItemStack item, NamespacedKey enchantment, int level) {
        if (item == null || enchantment == null || level <= 0) return false;

        var holder = resolve(enchantment);
        if (holder == null) return false;

        var nms = CraftItemStack.asNMSCopy(item);

        // 🔥 This is the important line
        nms.enchant(holder, level);

        applyBack(item, nms);

        CustomEnchantmentAddedEvent event = new CustomEnchantmentAddedEvent(
                item,
                enchantment,
                level,
                null,
                CustomEnchantmentAddedEvent.AddMethod.PLUGIN
        );
        Bukkit.getPluginManager().callEvent(event);

        return true;
    }

    public boolean removeEnchantment(ItemStack item, NamespacedKey enchantment) {
        if (item == null || enchantment == null) return false;

        Holder<Enchantment> holder = resolve(enchantment);
        if (holder == null) return false;

        net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(item);

        ItemEnchantments enchantments = nms.getEnchantments();

        // Enchantment not present
        if (!enchantments.keySet().contains(holder)) {
            return false;
        }

        // Build new enchantment map without the removed enchantment
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(
                enchantments
        );

        mutable.set(holder, 0);

        nms.set(
                net.minecraft.core.component.DataComponents.ENCHANTMENTS,
                mutable.toImmutable()
        );

        applyBack(item, nms);

        CustomEnchantmentRemovedEvent event = new CustomEnchantmentRemovedEvent(
                item,
                enchantment,
                0,
                null,
                CustomEnchantmentRemovedEvent.RemoveMethod.PLUGIN
        );
        Bukkit.getPluginManager().callEvent(event);

        return true;
    }

    private Holder<net.minecraft.world.item.enchantment.Enchantment> resolve(NamespacedKey key) {

        DedicatedServer server = ((org.bukkit.craftbukkit.CraftServer) Bukkit.getServer()).getServer();
        RegistryAccess registryAccess = server.registryAccess();

        Registry<Enchantment> registry = registryAccess.lookupOrThrow(
                Registries.ENCHANTMENT);

        Identifier id = Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey());
        Enchantment enchantment = registry.getValue(id);

        if  (enchantment == null) return null;

        return registry.wrapAsHolder(enchantment);
    }

    private void applyBack(ItemStack original, net.minecraft.world.item.ItemStack nms) {

        ItemStack updated = CraftItemStack.asBukkitCopy(nms);

        original.setType(updated.getType());
        original.setAmount(updated.getAmount());
        original.setItemMeta(updated.getItemMeta());
    }
}