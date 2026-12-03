package com.github.groundbreakingmc.mylib.utils.player.settings;

import lombok.Builder;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A potion effect read from a config line {@code type;duration;amplifier}. The duration is in
 * ticks, 3 by default; the amplifier is 0 by default.
 */
@Builder
public class EffectSettings {

    private PotionEffect potionEffect;

    public final PotionEffectType effectType;
    @Builder.Default
    public final int duration = 3;
    @Builder.Default
    public final int amplifier = 0;

    /**
     * Returns the potion effect, created on the first call.
     *
     * @return the effect
     */
    public @NotNull PotionEffect getPotionEffect() {
        if (this.potionEffect != null) {
            return this.potionEffect;
        }

        return (this.potionEffect = new PotionEffect(
                this.effectType,
                this.duration,
                this.amplifier
        ));
    }

    /**
     * Parses {@code type;duration;amplifier}, such as {@code SPEED;200;1}.
     *
     * @param string the line, or {@code null}
     * @return the settings, or {@code null} if the line is {@code null}
     * @throws NumberFormatException if the duration or the amplifier is not a whole number
     */
    public static @Nullable EffectSettings fromString(@Nullable String string) {
        if (string == null) {
            return null;
        }

        final String[] params = string.split(";");
        final EffectSettingsBuilder builder = builder();
        builder.effectType(PotionEffectType.getByName(params[0]));
        if (params.length > 1) {
            builder.duration(Integer.parseInt(params[1]));
        }
        if (params.length > 2) {
            builder.amplifier(Integer.parseInt(params[2]));
        }

        return builder.build();
    }

    @Override
    public @NotNull String toString() {
        return this.effectType.getName() + ";" + this.duration + ";" + this.amplifier;
    }
}
