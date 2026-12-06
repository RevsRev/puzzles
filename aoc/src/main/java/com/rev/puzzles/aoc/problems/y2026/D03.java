package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.List;

public final class D03 {

    @AocProblemI(year = 2026, day = 3, part = 1, solved = "281")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {

        final char[][] chars = LoaderUtils.linesToCharMatrix(resourceLoader.resources());

        long count = 0;
        for (int i = 0; i < chars.length - 1; i++) {
            for (int j = 0; j < chars[i].length - 1; j++) {
                if (chars[i][j] != '#') {
                    continue;
                }
                int seek = Math.min(chars.length - i, chars[i].length - j);
                for (int k = 1; k < seek; k++) {
                    if (chars[i][j + k] == '#' && chars[i + k][j] == '#' && chars[i + k][j + k] == '#') {
                        count++;
                    }
                }
            }
        }

        return count;
    }

    @AocProblemI(year = 2026, day = 3, part = 2, solved = "944")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final char[][] chars = LoaderUtils.linesToCharMatrix(resourceLoader.resources());

        long count = 0;
        for (int i = 0; i < chars.length - 1; i++) {
            for (int j = 0; j < chars[i].length - 1; j++) {
                if (chars[i][j] != '#') { //check if this is the first corner
                    continue;
                }

                for (int k = i; k < chars.length; k++) {
                    for (int l = j + 1; l < chars[0].length; l++) { //don't search directly below (l == j)
                                                                    // to prevent overcounting
                        if (chars[k][l] == '#') { //second corner candidate
                            if (k == i && l == j) {
                                continue;
                            }

                            int iOffset = k - i;
                            int jOffset = l - j;

                            if (!(i + iOffset + jOffset < chars.length
                                    && i + jOffset < chars.length
                                    && j + jOffset - iOffset < chars[0].length
                                    && j + jOffset - iOffset >= 0
                                    && j - iOffset >= 0)) {
                                //out of bounds
                                continue;
                            }

                            if (chars[i + iOffset + jOffset][j + jOffset - iOffset] == '#'
                                    && chars[i + jOffset][j - iOffset] == '#') { //third and fourth corners
                                count++;
                            }
                        }
                    }
                }
            }
        }

        return count;
    }
}
