package com.adobe.romannumeral.converter;

import org.springframework.stereotype.Component;

/**
 * Converts positive integers (1–3999) to Roman numeral strings.
 *
 * Algorithm: greedy subtraction using the standard subtractive notation table.
 * Values are listed highest-to-lowest; we repeatedly subtract the largest
 * value that fits and append its symbol until the remainder is zero.
 *
 * Reference: https://en.wikipedia.org/wiki/Roman_numerals
 */
@Component
public class RomanNumeralConverter {

    private static final int[] VALUES = {
        1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1
    };

    private static final String[] SYMBOLS = {
        "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"
    };

    public static final int MIN = 1;
    public static final int MAX = 3999;

    /**
     * @param number integer in [1, 3999]
     * @return Roman numeral string
     * @throws IllegalArgumentException if number is outside the supported range
     */
    public String convert(int number) {
        if (number < MIN || number > MAX) {
            throw new IllegalArgumentException(
                "Input must be between " + MIN + " and " + MAX + ", got: " + number);
        }

        StringBuilder result = new StringBuilder();
        int remaining = number;

        for (int i = 0; i < VALUES.length; i++) {
            while (remaining >= VALUES[i]) {
                result.append(SYMBOLS[i]);
                remaining -= VALUES[i];
            }
        }

        return result.toString();
    }
}
