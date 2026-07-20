package io.github.theodoremeyer.spigotmc.pixeledapi.effects;

import org.bukkit.NamespacedKey;

public record CustomEffect(NamespacedKey key) {
    public CustomEffect {
        if (key == null) throw new IllegalArgumentException("key cannot be null");
    }
}