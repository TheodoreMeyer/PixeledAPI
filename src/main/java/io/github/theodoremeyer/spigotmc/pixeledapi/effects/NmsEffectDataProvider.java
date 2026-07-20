package io.github.theodoremeyer.spigotmc.pixeledapi.effects;

import net.minecraft.core.Holder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

final class NmsEffectDataProvider implements EffectDataProvider {

    // Cache resolved MobEffects to avoid repeated registry lookups
    private final Map<NamespacedKey, Holder<MobEffect>> cache = new HashMap<>();

    @Override
    public Map<NamespacedKey, CustomEffectInstance> getEffects(LivingEntity entity) {
        Map<NamespacedKey, CustomEffectInstance> result = new HashMap<>();
        if (entity == null) return result;

        var nms = ((CraftLivingEntity) entity).getHandle();
        var effects = nms.getActiveEffects();

        for (MobEffectInstance instance : effects) {
            var holder = instance.getEffect();

            var keyOpt = holder.unwrapKey();
            if (keyOpt.isEmpty()) continue;

            var id = keyOpt.get().identifier();

            NamespacedKey key = new NamespacedKey(
                    id.getNamespace(),
                    id.getPath()
            );

            result.put(key, new CustomEffectInstance(
                    new CustomEffect(key), // resolved later by service if needed
                    instance.getAmplifier(),
                    instance.getDuration()
            ));
        }

        return result;
    }

    @Override
    public boolean addEffect(LivingEntity entity, CustomEffect effect, int amplifier, int duration) {
        if (entity == null || effect == null) return false;
        if (duration <= 0) return false;

        Holder<MobEffect> mobEffect = resolve(effect.key());
        if (mobEffect == null) return false;

        var nms = ((CraftLivingEntity) entity).getHandle();

        var instance = new MobEffectInstance(
                mobEffect,
                duration,
                amplifier
        );

        return nms.addEffect(instance);
    }

    @Override
    public boolean removeEffect(LivingEntity entity, CustomEffect effect) {
        if (entity == null || effect == null) return false;

        Holder<MobEffect> mobEffect = resolve(effect.key());
        if (mobEffect == null) return false;

        var nms = ((CraftLivingEntity) entity).getHandle();

        return nms.removeEffect(mobEffect);
    }

    // ----------------------------
    // Internal helper
    // ----------------------------
    private Holder<net.minecraft.world.effect.MobEffect> resolve(NamespacedKey key) {
        return cache.computeIfAbsent(key, k -> {

            Identifier id = Identifier.fromNamespaceAndPath(
                    k.getNamespace(),
                    k.getKey()
            );

            MobEffect effect =  net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                    .getOptional(id).orElse(null);

            if (effect == null) return null;


            return net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT
                    .wrapAsHolder(effect);

        });
    }
}