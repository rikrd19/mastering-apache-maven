package com.company;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StringUtilsTest {

    @Test
    void shouldCapitalizeFirstLetter() {
        assertEquals("Maven", StringUtils.capitalize("maven"));
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertEquals(null, StringUtils.capitalize(null));
    }

    @Test
    void shouldReturnEmptyStringWhenInputIsEmpty() {
        assertEquals("", StringUtils.capitalize(""));
    }

    @Test
    void shouldIdentifyBlankStrings() {
        assertTrue(StringUtils.isBlank(null));
        assertTrue(StringUtils.isBlank(""));
        assertTrue(StringUtils.isBlank("   "));
    }

    @Test
    void shouldIdentifyNonBlankStrings() {
        assertFalse(StringUtils.isBlank("Maven"));
    }
}
