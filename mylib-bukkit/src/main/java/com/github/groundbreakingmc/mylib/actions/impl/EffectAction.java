package com.github.groundbreakingmc.mylib.actions.impl;

import com.github.groundbreakingmc.mylib.actions.Action;
import com.github.groundbreakingmc.mylib.actions.context.ActionContext;
import com.github.groundbreakingmc.mylib.utils.player.PlayerUtils;
import com.github.groundbreakingmc.mylib.utils.player.settings.EffectSettings;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Gives a potion effect to the player of the context.
 *
 * @param <C> the type of context the action runs with
 */
@SuppressWarnings("unused")
public final class EffectAction<C extends ActionContext> implements Action<C> {

    private final EffectSettings effectSettings;

    /**
     * Creates an action from its value as the config has it.
     *
     * @param action the effect written as {@code type;duration;amplifier}, where the duration and the
     *               amplifier may be left out
     * @throws NumberFormatException if the duration or the amplifier is not a whole number
     */
    public EffectAction(@NotNull String action) {
        this.effectSettings = EffectSettings.fromString(action);
    }

    /**
     * Creates an action that gives the given effect.
     *
     * @param effectSettings the effect to give
     */
    public EffectAction(@NotNull EffectSettings effectSettings) {
        this.effectSettings = effectSettings;
    }

    @Override
    public void execute(@NotNull C context) {
        final Player player = context.getPlayer();
        if (player != null) {
            PlayerUtils.addPotionEffect(player, this.effectSettings);
        }
    }

    @Override
    public @NotNull String prefix() {
        return "effect";
    }

    @Override
    public @NotNull String rawValue() {
        return this.effectSettings.toString();
    }
}
