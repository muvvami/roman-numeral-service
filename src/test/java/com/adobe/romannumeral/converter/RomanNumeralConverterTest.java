package com.adobe.romannumeral.converter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class RomanNumeralConverterTest {

    private final RomanNumeralConverter converter = new RomanNumeralConverter();

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "1,    I",
        "4,    IV",
        "5,    V",
        "9,    IX",
        "14,   XIV",
        "40,   XL",
        "44,   XLIV",
        "50,   L",
        "90,   XC",
        "99,   XCIX",
        "100,  C",
        "255,  CCLV",
        "399,  CCCXCIX",
        "400,  CD",
        "500,  D",
        "900,  CM",
        "1000, M",
        "1994, MCMXCIV",
        "2024, MMXXIV",
        "3999, MMMCMXCIX"
    })
    void knownConversions(int input, String expected) {
        assertEquals(expected.trim(), converter.convert(input));
    }

    @Test
    void boundaryMin() {
        assertEquals("I", converter.convert(1));
    }

    @Test
    void boundaryMax() {
        assertEquals("MMMCMXCIX", converter.convert(3999));
    }

    @Test
    void belowMinThrows() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(0));
    }

    @Test
    void aboveMaxThrows() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(4000));
    }

    @Test
    void negativeThrows() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(-1));
    }
}
