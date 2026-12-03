package com.github.groundbreakingmc.mylib.utils.player;

import com.github.groundbreakingmc.mylib.utils.player.settings.EffectSettings;
import com.github.groundbreakingmc.mylib.utils.player.settings.SoundSettings;
import com.github.groundbreakingmc.mylib.utils.player.settings.TitleSettings;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * Messages, titles, effects and sounds for one player or many.
 */
@UtilityClass
public final class PlayerUtils {

    /**
     * Sends a message to each player.
     *
     * @param players the players
     * @param message the message
     */
    public static void broadcast(@NotNull Collection<? extends Player> players, @NotNull String message) {
        for (final Player player : players) {
            player.sendMessage(message);
        }
    }

    /**
     * Sends a message to each player and plays a sound at them.
     *
     * @param players       the players
     * @param message       the message
     * @param soundSettings the sound
     */
    public static void broadcastWithSound(@NotNull Collection<? extends Player> players,
                                          @NotNull String message, @NotNull SoundSettings soundSettings) {
        for (final Player player : players) {
            player.sendMessage(message);
            playSound(player, soundSettings);
        }
    }

    /**
     * Shows a title to each player.
     *
     * @param players       the players
     * @param titleSettings the title
     */
    public static void showTitle(@NotNull Collection<? extends Player> players, @NotNull TitleSettings titleSettings) {
        for (final Player player : players) {
            showTitle(player, titleSettings);
        }
    }

    /**
     * Shows a title to a player.
     *
     * @param player        the player
     * @param titleSettings the title
     */
    public static void showTitle(@NotNull Player player, @NotNull TitleSettings titleSettings) {
        player.sendTitle(titleSettings.title, titleSettings.subtitle,
                titleSettings.fadeIn, titleSettings.stay, titleSettings.fadeOut);
    }

    /**
     * Gives a potion effect to each player.
     *
     * @param players        the players
     * @param effectSettings the effect
     */
    public static void addPotionEffect(@NotNull Collection<? extends Player> players, @NotNull EffectSettings effectSettings) {
        for (final Player player : players) {
            addPotionEffect(player, effectSettings);
        }
    }

    /**
     * Gives a potion effect to a player.
     *
     * @param player         the player
     * @param effectSettings the effect
     */
    public static void addPotionEffect(@NotNull Player player, @NotNull EffectSettings effectSettings) {
        player.addPotionEffect(effectSettings.getPotionEffect());
    }

    /**
     * Gives a potion effect to each player.
     *
     * @param players      the players
     * @param potionEffect the effect
     */
    public static void addPotionEffect(@NotNull Collection<? extends Player> players, @NotNull PotionEffect potionEffect) {
        for (final Player player : players) {
            player.addPotionEffect(potionEffect);
        }
    }

    /**
     * Plays a sound at each player.
     *
     * @param players       the players
     * @param soundSettings the sound
     */
    public static void playSound(@NotNull Collection<? extends Player> players, @NotNull SoundSettings soundSettings) {
        for (final Player player : players) {
            playSound(player, soundSettings);
        }
    }

    /**
     * Plays a sound at the location of a player, heard only by that player.
     *
     * @param player        the player
     * @param soundSettings the sound
     */
    public static void playSound(@NotNull Player player, @NotNull SoundSettings soundSettings) {
        player.playSound(player.getLocation(), soundSettings.sound, soundSettings.volume, soundSettings.pitch);
    }
}
