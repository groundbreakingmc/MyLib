package com.github.groundbreakingmc.mylib.colorizer.string;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FastHexStringColorizerTest {

    private FastHexStringColorizer colorizer;

    @BeforeEach
    void setUp() {
        this.colorizer = new FastHexStringColorizer();
    }

    @Test
    void testNullMessage() {
        assertNull(this.colorizer.colorize(null));
    }

    @Test
    void testEmptyMessage() {
        assertEquals("", this.colorizer.colorize(""));
    }

    @Test
    void testBasicHexColor() {
        final String input = "&#ff5555Hello";
        final String expected = "§x§f§f§5§5§5§5Hello";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testMultipleHexColors() {
        final String input = "&#ff5555Hello &#00ff00World";
        final String expected = "§x§f§f§5§5§5§5Hello §x§0§0§f§f§0§0World";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testUppercaseHexColor() {
        final String input = "&#FF5555Text";
        final String expected = "§x§F§F§5§5§5§5Text";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testMixedCaseHexColor() {
        final String input = "&#Ff5A3bTest";
        final String expected = "§x§F§f§5§A§3§bTest";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testInvalidHexColorTooShort() {
        final String input = "&#ff55Short";
        assertEquals(input, this.colorizer.colorize(input));
    }

    @Test
    void testInvalidHexColorNonHexChars() {
        final String input = "&#gghhiiInvalid";
        assertEquals(input, this.colorizer.colorize(input));
    }

    @Test
    void testBasicColorCodes() {
        final String input = "&aGreen &cRed";
        final String expected = "§aGreen §cRed";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testFormatCodes() {
        final String input = "&lBold &mStrike &nUnderline";
        final String expected = "§lBold §mStrike §nUnderline";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testAmpersandXFormat() {
        final String input = "&x&f&f&0&0&0&0Yellow";
        final String expected = "§x§f§f§0§0§0§0Yellow";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testMixedHexAndBasicColors() {
        final String input = "&aGreen &#ff0000Red &bBlue";
        final String expected = "§aGreen §x§f§f§0§0§0§0Red §bBlue";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testMixedHexFormats() {
        final String input = "&#ff5555Hash &x&0&0&f&f&0&0Ampersand";
        final String expected = "§x§f§f§5§5§5§5Hash §x§0§0§f§f§0§0Ampersand";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testConsecutiveHexColors() {
        final String input = "&#ff0000&#00ff00&#0000ff";
        final String expected = "§x§f§f§0§0§0§0§x§0§0§f§f§0§0§x§0§0§0§0§f§f";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testHexColorAtEnd() {
        final String input = "Text&#ffffff";
        final String expected = "Text§x§f§f§f§f§f§f";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testInvalidAmpersandXTooShort() {
        final String input = "&x&f&fShort";
        final String expected = "&x§f§fShort";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testStandaloneAmpersand() {
        final String input = "Test & text";
        assertEquals(input, this.colorizer.colorize(input));
    }

    @Test
    void testComplexMessage() {
        final String input = "&l&a&#00ff00Bold Green &#ff0000Red &r&oItalic";
        final String expected = "§l§a§x§0§0§f§f§0§0Bold Green §x§f§f§0§0§0§0Red §r§oItalic";
        assertEquals(expected, this.colorizer.colorize(input));
    }

    @Test
    void testNoColorCodes() {
        final String input = "Plain text without colors";
        assertEquals(input, this.colorizer.colorize(input));
    }
}