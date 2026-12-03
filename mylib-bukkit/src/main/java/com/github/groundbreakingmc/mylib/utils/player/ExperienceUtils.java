package com.github.groundbreakingmc.mylib.utils.player;

import lombok.experimental.UtilityClass;

/**
 * Experience calculations of vanilla Minecraft.
 */
@UtilityClass
@SuppressWarnings("unused")
public class ExperienceUtils {


    /**
     * Returns the experience needed to reach a level from level 0.
     *
     * @param level the level
     * @return the total experience
     */
    public static int getTotalExpFromLevel(int level) {
        if (level <= 15) {
            return level * level + 6 * level;
        } else if (level <= 30) {
            return (int) (2.5 * level * level - 40.5 * level + 360);
        } else {
            return (int) (4.5 * level * level - 162.5 * level + 2220);
        }
    }
}
