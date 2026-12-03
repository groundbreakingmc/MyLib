package com.github.groundbreakingmc.mylib.colorizer.string;

import com.github.groundbreakingmc.mylib.colorizer.utils.FastHexStringDecolorizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FastHexStringDecolorizerTest {

    @Test
    void testNullMessage() {
        assertNull(FastHexStringDecolorizer.decolorize(null));
    }

    @Test
    void testEmptyMessage() {
        assertEquals("", FastHexStringDecolorizer.decolorize(""));
    }

    @Test
    void testBasicHexColor() {
        final String input = "§x§f§f§5§5§5§5Hello";
        final String expected = "&#ff5555Hello";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testMultipleHexColors() {
        final String input = "§x§f§f§5§5§5§5Hello §x§0§0§f§f§0§0World";
        final String expected = "&#ff5555Hello &#00ff00World";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testUppercaseHexColor() {
        final String input = "§x§F§F§5§5§5§5Text";
        final String expected = "§x§F§F&5&5&5&5Text";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testMixedCaseHexColor() {
        final String input = "§x§F§f§5§A§3§bTest";
        final String expected = "§x§F&f&5§A&3&bTest";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testBasicColorCodes() {
        final String input = "§aGreen §cRed";
        final String expected = "&aGreen &cRed";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testFormatCodes() {
        final String input = "§lBold §mStrike §nUnderline";
        final String expected = "&lBold &mStrike &nUnderline";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testMixedHexAndBasicColors() {
        final String input = "§aGreen §x§f§f§0§0§0§0Red §bBlue";
        final String expected = "&aGreen &#ff0000Red &bBlue";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testConsecutiveHexColors() {
        final String input = "§x§f§f§0§0§0§0§x§0§0§f§f§0§0§x§0§0§0§0§f§f";
        final String expected = "&#ff0000&#00ff00&#0000ff";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testHexColorAtEnd() {
        final String input = "Text§x§f§f§f§f§f§f";
        final String expected = "Text&#ffffff";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testHexColorAtStart() {
        final String input = "§x§f§f§f§f§f§fText";
        final String expected = "&#ffffffText";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testStandaloneMinecraftColorChar() {
        final String input = "Test § text";
        assertEquals(input, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testComplexMessage() {
        final String input = "§l§a§x§0§0§f§f§0§0Bold Green §x§f§f§0§0§0§0Red §r§oItalic";
        final String expected = "&l&a&#00ff00Bold Green &#ff0000Red &r&oItalic";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testNoColorCodes() {
        final String input = "Plain text without colors";
        assertEquals(input, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testAllBasicColors() {
        final String input = "§0§1§2§3§4§5§6§7§8§9§a§b§c§d§e§fColors";
        final String expected = "&0&1&2&3&4&5&6&7&8&9&a&b&c&d&e&fColors";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testAllFormatCodes() {
        final String input = "§l§m§n§o§r§kFormat";
        final String expected = "&l&m&n&o&r&kFormat";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testMixedValidAndInvalidHex() {
        final String input = "§x§f§f§5§5§5§5Valid §x§gInvalid";
        final String expected = "&#ff5555Valid §x§gInvalid";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testHexWithZeros() {
        final String input = "§x§0§0§0§0§0§0Black";
        final String expected = "&#000000Black";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testMultipleConsecutiveBasicColors() {
        final String input = "§a§l§mText";
        final String expected = "&a&l&mText";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testSingleCharacter() {
        final String input = "§aA";
        final String expected = "&aA";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }

    @Test
    void testOnlyColorCodes() {
        final String input = "§a§b§c";
        final String expected = "&a&b&c";
        assertEquals(expected, FastHexStringDecolorizer.decolorize(input));
    }
}