package com.rev.puzzles.ds;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FasterCharsTest {

    private static char[][] distinct() {
        return new char[][] {
            {'a', 'b', 'c', 'd'},
            {'e', 'f', 'g', 'h'},
            {'i', 'j', 'k', 'l'},
            {'m', 'n', 'o', 'p'},
        };
    }

    private static char[][] diagonalAndCorners() {
        return new char[][] {
            {'x', '.', '.', 'x'},
            {'.', 'x', '.', '.'},
            {'.', '.', 'x', '.'},
            {'x', '.', '.', 'x'},
        };
    }

    private static char[][] uniform() {
        final char[][] g = new char[4][4];
        for (final char[] row : g) {
            java.util.Arrays.fill(row, 'z');
        }
        return g;
    }

    @Test
    void dimensions() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(4, fc.height());
        assertEquals(4, fc.width());
    }

    @Test
    void charAtReturnsRowMajorOrder() {
        final FasterChars fc = FasterChars.create(distinct());
        final String expected = "abcdefghijklmnop";
        for (int i = 0; i < 16; i++) {
            assertEquals(expected.charAt(i), fc.charAt(i), "index " + i);
        }
    }

    @Test
    void charAtOutOfBoundsThrows() {
        final FasterChars fc = FasterChars.create(distinct());
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fc.charAt(16));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fc.charAt(-1));
    }

    @Test
    void findsSingleOccurrence() {
        final FasterChars fc = FasterChars.create(distinct());
        assertArrayEquals(new int[] {0}, fc.findChars('a'));
        assertArrayEquals(new int[] {6}, fc.findChars('g'));
        assertArrayEquals(new int[] {15}, fc.findChars('p'));
    }

    @Test
    void findsEveryCellInDistinctGrid() {
        final FasterChars fc = FasterChars.create(distinct());
        final String letters = "abcdefghijklmnop";
        for (int i = 0; i < 16; i++) {
            assertArrayEquals(new int[] {i}, fc.findChars(letters.charAt(i)));
        }
    }

    @Test
    void findsMultipleOccurrencesInAscendingOrder() {
        final FasterChars fc = FasterChars.create(diagonalAndCorners());
        assertArrayEquals(new int[] {0, 3, 5, 10, 12, 15}, fc.findChars('x'));
    }

    @Test
    void findsComplementOfMultipleOccurrences() {
        final FasterChars fc = FasterChars.create(diagonalAndCorners());
        assertArrayEquals(new int[] {1, 2, 4, 6, 7, 8, 9, 11, 13, 14}, fc.findChars('.'));
    }

    @Test
    void returnsEmptyWhenCharIsAbsent() {
        final FasterChars fc = FasterChars.create(distinct());
        assertArrayEquals(new int[0], fc.findChars('z'));
    }

    @Test
    void findsAllSixteenInUniformGrid() {
        final FasterChars fc = FasterChars.create(uniform());
        final int[] expected = new int[16];
        for (int i = 0; i < 16; i++) expected[i] = i;
        assertArrayEquals(expected, fc.findChars('z'));
    }

    @Test
    void flatIndexRoundTripsToRowAndColumn() {
        final FasterChars fc = FasterChars.create(distinct());
        final int idx = fc.findChars('k')[0];
        assertEquals(2, idx / fc.width());
        assertEquals(2, idx % fc.width());
        assertEquals('k', fc.charAt(idx));
    }

    @Test
    void everyFoundIndexPointsAtTheSearchedChar() {
        final FasterChars fc = FasterChars.create(diagonalAndCorners());
        for (final int idx : fc.findChars('x')) {
            assertEquals('x', fc.charAt(idx));
        }
    }
}