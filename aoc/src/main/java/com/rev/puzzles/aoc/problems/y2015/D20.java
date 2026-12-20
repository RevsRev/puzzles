package com.rev.puzzles.aoc.problems.y2015;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.framework.framework.problem.ProblemExecutionException;

import java.util.List;

public final class D20 {

    public static final int PART_TWO_PRESENTS_LIMIT = 50;

    @AocProblemI(year = 2015, day = 20, part = 1, solved = "665280")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final long target = Long.parseLong(resourceLoader.resources().get(0)) / 10;
        long[] cache = new long[(int) target + 1];

        for (int i = 1; i <= target; i++) {
            int j = i;
            while (j < target) {
                cache[j] += i;
                j += i;
            }
            if (cache[i] >= target) {
                return i;
            }
        }
        throw new ProblemExecutionException("Solution not found");
    }

    @AocProblemI(year = 2015, day = 20, part = 2, solved = "705600")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final long target = Long.parseLong(resourceLoader.resources().get(0)) / 11L + 1;
        long[] cache = new long[(int) target + 1];

        for (int i = 1; i <= target; i++) {
            int j = i;
            int count = 0;
            while (j < target && count < PART_TWO_PRESENTS_LIMIT) {
                cache[j] += i;
                j += i;
                count++;
            }
            if (cache[i] >= target) {
                return i;
            }
        }
        throw new ProblemExecutionException("Solution not found");
    }

}
