package com.benjamin.jiaa.jiaa.utils;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StringUtilsTest {

    @Test
    void canBeInstantiated() {
        assertTrue(new StringUtils() instanceof StringUtils);
    }

    @Test
    void detectsPalindromesAndNull() {
        assertTrue(StringUtils.isPalindrome("racecar"));
        assertTrue(StringUtils.isPalindrome(""));
        assertFalse(StringUtils.isPalindrome("java"));
        assertFalse(StringUtils.isPalindrome(null));
    }

    @Test
    void findsSubstringsAndPalindromes() {
        assertEquals(List.of("a", "ab", "b"), StringUtils.printAllSubstrings("ab"));
        assertEquals(List.of("a", "aba", "b", "a"), StringUtils.printAllPalindromes("aba"));
    }

    @Test
    void convertsListToString() {
        assertEquals("one\ntwo\n", StringUtils.listToString(List.of("one", "two")));
        assertEquals("", StringUtils.listToString(List.of()));
    }

    @Test
    void mainProducesExpectedOutput() {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            StringUtils.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Is 'racecar' a palindrome?"));
        assertTrue(text.contains("All palindromes in 'racecar':"));
    }
}
