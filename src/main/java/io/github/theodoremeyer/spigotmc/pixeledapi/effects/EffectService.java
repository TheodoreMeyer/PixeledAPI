package io.github.theodoremeyer.spigotmc.pixeledapi.effects;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class EffectService {

    private final CustomEffectRegistry registry = new CustomEffectRegistry();
    private final EffectDataProvider provider = new NmsEffectDataProvider();

    // ----------------------------
    // Registration
    // ----------------------------

    public CustomEffect register(NamespacedKey key) {
        CustomEffect effect = new CustomEffect(key);
        registry.register(effect);
        return effect;
    }

    public void unregister(NamespacedKey key) {
        registry.unregister(key);
    }

    public CustomEffect get(NamespacedKey key) {
        return registry.get(key);
    }

    public Collection<CustomEffect> getAll() {
        return registry.all();
    }

    // ----------------------------
    // Queries
    // ----------------------------

    public Collection<CustomEffectInstance> getEffects(LivingEntity entity) {
        var raw = provider.getEffects(entity);

        List<CustomEffectInstance> result = new ArrayList<>();

        for (var entry : raw.entrySet()) {
            CustomEffect effect = registry.get(entry.getKey());
            if (effect == null) continue;

            result.add(new CustomEffectInstance(
                    effect,
                    entry.getValue().amplifier(),
                    entry.getValue().duration()
            ));
        }

        return List.copyOf(result);
    }

    public int getAmplifier(LivingEntity entity, CustomEffect effect) {
        var raw = provider.getEffects(entity);
        var inst = raw.get(effect.key());
        return inst == null ? -1 : inst.amplifier();
    }

    public boolean hasEffect(LivingEntity entity, CustomEffect effect) {
        return getAmplifier(entity, effect) >= 0;
    }

    public boolean addEffect(LivingEntity entity, CustomEffect effect, int amplifier, int duration) {
        return provider.addEffect(entity, effect, amplifier, duration);
    }

    public boolean removeEffect(LivingEntity entity, CustomEffect effect) {
        return provider.removeEffect(entity, effect);
    }
}