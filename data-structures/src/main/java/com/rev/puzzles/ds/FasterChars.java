package com.rev.puzzles.ds;

public final class FasterChars {

    private final char[][] chars;
    private final int height;
    private final int width;

    private int[][] characterIndex = null;

    private FasterChars(final char[][] chars) {
        this.chars = chars;
        this.height = chars.length;
        this.width = chars[0].length;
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

}
