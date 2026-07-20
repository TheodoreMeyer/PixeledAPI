package io.github.theodoremeyer.spigotmc.pixeledapi.effects;

public record CustomEffectInstance(CustomEffect effect, int amplifier, int duration) {
    public CustomEffectInstance {
        if (effect == null) throw new IllegalArgumentException("effect cannot be null");
        if (amplifier < 0) throw new IllegalArgumentException("amplifier must be >= 0");
        if (duration < 0) throw new IllegalArgumentException("duration must be >= 0");
    }
}