package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

import java.util.Arrays;
import java.util.List;

public final class D04 {

    @AocProblemI(year = 2026, day = 4, part = 1, solved = "8048")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> lines = resourceLoader.resources();

        long cost = 0;
        for (int i = 0; i < lines.size(); i++) {
            cost += calculateCost(lines.get(i));
        }
        return cost;
    }

    @AocProblemI(year = 2026, day = 4, part = 2, solved = "1846")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();
        final String barCode = String.join("", resources);
        return calculateCost(barCode);
    }

    private long calculateCost(final String s) {
        final int len = s.length();
        for (int i = 1; i <= len; i++) {
            final char[] pattern = new char[i];
            Arrays.fill(pattern, '?');

            boolean matchFound = true;
            for (int j = 0; j < len; j++) {
                final char c = s.charAt(j);
                if (c == '?') {
                    continue;
                }
                final char existing = pattern[j % pattern.length];
                if (existing == '?') {
                    pattern[j % pattern.length] = c;
                } else {
                    if (existing != c) {
                        matchFound = false;
                    }
                }
            }

            if (matchFound) {
                return i;
            }
        }
        throw new RuntimeException("Could not solve the problem!");
    }
}
