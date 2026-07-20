package io.github.theodoremeyer.spigotmc.pixeledapi.effects;

import io.github.theodoremeyer.spigotmc.pixeledapi.effects.CustomEffect;
import org.bukkit.NamespacedKey;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class CustomEffectRegistry {

    private final Map<NamespacedKey, CustomEffect> effects = new HashMap<>();

    void register(CustomEffect effect) {
        if (effects.containsKey(effect.key())) {
            throw new IllegalStateException("Duplicate effect: " + effect.key());
        }
        effects.put(effect.key(), effect);
    }

    void unregister(NamespacedKey key) {
        effects.remove(key);
    }

    CustomEffect get(NamespacedKey key) {
        return effects.get(key);
    }

    Collection<CustomEffect> all() {
        return List.copyOf(effects.values());
    }
}