package io.github.theodoremeyer.spigotmc.pixeledapi.effects;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;

import java.util.Map;

interface EffectDataProvider {
    Map<NamespacedKey, CustomEffectInstance> getEffects(LivingEntity entity);

    boolean addEffect(LivingEntity entity, CustomEffect effect, int amplifier, int duration);

    boolean removeEffect(LivingEntity entity, CustomEffect effect);

}