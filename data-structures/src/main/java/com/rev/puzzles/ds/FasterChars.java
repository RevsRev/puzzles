package com.rev.puzzles.ds;

import java.util.function.BiFunction;

public final class FasterChars {

    public static final int UP = 0;
    public static final int RIGHT = 1;
    public static final int DOWN = 2;
    public static final int LEFT = 3;
    public static final int[] DIRECTIONS = new int[]{UP, RIGHT, LEFT, DOWN};


    private final char[][] chars;
    private final int height;
    private final int width;
    private final int size;

    private int[][] characterIndex = null;

    private FasterChars(final char[][] chars) {
        this.chars = chars;
        this.height = chars.length;
        this.width = chars[0].length;
        this.size = height * width;
    }

    public static FasterChars create(final char[][] chars) {
        return new FasterChars(chars);
    }

    public int height() {
        return height;
    }

    public int width() {
        return width;
    }

    public int size() {
        return size;
    }

    public char charAt(final int index) {
        return chars[index / width][index % width];
    }

    public int[] findChars(final char find) {
        if (characterIndex == null) {
            buildIndex();
        }
        final int[] found = characterIndex[find];
        return found == null ? new int[0] : found;
    }

    public int getNeighbour(final int index, final int direction) {
        if (index < 0 || index >= size) {
            return -1;
        }

        return switch (direction) {
            case UP -> index >= width ? index - width : -1;
            case DOWN -> index + width < size ? index + width : -1;
            case LEFT -> index % width != 0 ? index - 1 : -1;
            case RIGHT -> (index + 1) % width != 0 ? index + 1 : -1;
            default -> throw new RuntimeException("Invalid direction");
        };
    }

    public long iterate(final BiFunction<FasterChars, Integer, Long> func) {
        long result = 0;
        for (int i = 0; i < size; i++) {
            result += func.apply(this, i);
        }
        return result;
    }

    private void buildIndex() {
        final int[] counts = new int[Character.MAX_VALUE + 1];
        for (final char[] row : chars) {
            for (final char c : row) {
                counts[c]++;
            }
        }
        characterIndex = new int[Character.MAX_VALUE + 1][];
        final int[] fill = new int[Character.MAX_VALUE + 1];
        for (int i = 0; i < height; i++) {
            final char[] row = chars[i];
            for (int j = 0; j < width; j++) {
                final char c = row[j];
                if (characterIndex[c] == null) {
                    characterIndex[c] = new int[counts[c]];
                }
                characterIndex[c][fill[c]++] = i * width + j;
            }
        }
    }

    public void set(final int index, final char first) {
        chars[index / width][index % width] = first;
        characterIndex = null;
    }

    public int row(final int index) {
        return index / width;
    }

    public long column(final int index) {
        return index % width;
    }
}
