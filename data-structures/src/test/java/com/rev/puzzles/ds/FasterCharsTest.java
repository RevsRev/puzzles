package com.rev.puzzles.ds;

import org.junit.jupiter.api.Test;

import static com.rev.puzzles.ds.FasterChars.Direction.DOWN;
import static com.rev.puzzles.ds.FasterChars.Direction.LEFT;
import static com.rev.puzzles.ds.FasterChars.Direction.RIGHT;
import static com.rev.puzzles.ds.FasterChars.Direction.UP;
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

    @Test
    void neighbourInTheInterior() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(1, fc.getNeighbour(5, UP));
        assertEquals(6, fc.getNeighbour(5, RIGHT));
        assertEquals(9, fc.getNeighbour(5, DOWN));
        assertEquals(4, fc.getNeighbour(5, LEFT));
    }

    @Test
    void neighbourAtTopLeftCorner() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(-1, fc.getNeighbour(0, UP));
        assertEquals(-1, fc.getNeighbour(0, LEFT));
        assertEquals(1, fc.getNeighbour(0, RIGHT));
        assertEquals(4, fc.getNeighbour(0, DOWN));
    }

    @Test
    void neighbourAtTopRightCorner() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(-1, fc.getNeighbour(3, UP));
        assertEquals(-1, fc.getNeighbour(3, RIGHT));
        assertEquals(2, fc.getNeighbour(3, LEFT));
        assertEquals(7, fc.getNeighbour(3, DOWN));
    }

    @Test
    void neighbourAtBottomLeftCorner() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(-1, fc.getNeighbour(12, DOWN));
        assertEquals(-1, fc.getNeighbour(12, LEFT));
        assertEquals(8, fc.getNeighbour(12, UP));
        assertEquals(13, fc.getNeighbour(12, RIGHT));
    }

    @Test
    void neighbourAtBottomRightCorner() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(-1, fc.getNeighbour(15, DOWN));
        assertEquals(-1, fc.getNeighbour(15, RIGHT));
        assertEquals(11, fc.getNeighbour(15, UP));
        assertEquals(14, fc.getNeighbour(15, LEFT));
    }

    @Test
    void horizontalMovesDoNotWrapAcrossRows() {
        final FasterChars fc = FasterChars.create(distinct());
        assertEquals(-1, fc.getNeighbour(3, RIGHT));
        assertEquals(-1, fc.getNeighbour(4, LEFT));
        assertEquals(-1, fc.getNeighbour(7, RIGHT));
        assertEquals(-1, fc.getNeighbour(8, LEFT));
    }

    @Test
    void neighbourPointsAtTheExpectedCharacter() {
        final FasterChars fc = FasterChars.create(distinct());
        final int f = fc.findChars('f')[0];
        assertEquals('b', fc.charAt(fc.getNeighbour(f, UP)));
        assertEquals('g', fc.charAt(fc.getNeighbour(f, RIGHT)));
        assertEquals('j', fc.charAt(fc.getNeighbour(f, DOWN)));
        assertEquals('e', fc.charAt(fc.getNeighbour(f, LEFT)));
    }

    @Test
    void movingThereAndBackReturnsToStart() {
        final FasterChars fc = FasterChars.create(distinct());
        for (int i = 0; i < 16; i++) {
            final int up = fc.getNeighbour(i, UP);
            if (up != -1) assertEquals(i, fc.getNeighbour(up, DOWN), "UP/DOWN from " + i);

            final int right = fc.getNeighbour(i, RIGHT);
            if (right != -1) assertEquals(i, fc.getNeighbour(right, LEFT), "RIGHT/LEFT from " + i);
        }
    }

    @Test
    void neighboursMatchRowColumnArithmeticForEveryCell() {
        final FasterChars fc = FasterChars.create(distinct());
        final int w = fc.width();
        final int h = fc.height();
        for (int i = 0; i < w * h; i++) {
            final int row = i / w;
            final int col = i % w;
            assertEquals(row > 0 ? i - w : -1, fc.getNeighbour(i, UP), "UP " + i);
            assertEquals(col < w - 1 ? i + 1 : -1, fc.getNeighbour(i, RIGHT), "RIGHT " + i);
            assertEquals(row < h - 1 ? i + w : -1, fc.getNeighbour(i, DOWN), "DOWN " + i);
            assertEquals(col > 0 ? i - 1 : -1, fc.getNeighbour(i, LEFT), "LEFT " + i);
        }
    }

    @Test
    void singleColumnGridHasNoHorizontalNeighbours() {
        final FasterChars fc = FasterChars.create(new char[][] {{'a'}, {'b'}, {'c'}, {'d'}});
        for (int i = 0; i < 4; i++) {
            assertEquals(-1, fc.getNeighbour(i, LEFT), "LEFT " + i);
            assertEquals(-1, fc.getNeighbour(i, RIGHT), "RIGHT " + i);
        }
        assertEquals(-1, fc.getNeighbour(0, UP));
        assertEquals(1, fc.getNeighbour(0, DOWN));
        assertEquals(2, fc.getNeighbour(3, UP));
        assertEquals(-1, fc.getNeighbour(3, DOWN));
    }
}