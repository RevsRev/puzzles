package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

import java.util.List;

public final class D08 {

    @AocProblemI(year = 2026, day = 8, part = 1, solved = "tpnvcjwbjtbvcjtp")
    public String partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();

        final String seed = resources.get(0).replace("Seed: ", "").trim();
        final int pwStart = Integer.parseInt(resources.get(1).replace("Password start: ", "").trim());
        final int length = Integer.parseInt(resources.get(2).replace("Password length: ", "").trim());

        return computePassword(pwStart, length, seed);
    }

    @AocProblemI(year = 2026, day = 8, part = 2, solved = "vbtjwbpnjcjwbpnv")
    public String partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();

        final String seed = resources.get(0).replace("Seed: ", "").trim();
        final long pwStart = Long.parseLong(resources.get(1).replace("Password start: ", "").trim())
                + 100000000000000L;
        final long length = Long.parseLong(resources.get(2).replace("Password length: ", "").trim());

        return computePassword(pwStart, length, seed);
    }

    private static String computePassword(final long pwStart, final long length, final String seed) {
        final StringBuilder sb = new StringBuilder();
        for (long i = pwStart; i < pwStart + length; i++) {
            sb.append(computeCharAt(seed, i - 1));
        }
        return sb.toString();
    }

    private static char computeCharAt(final String seed, final long index) {
        if (index < seed.length()) {
            return seed.charAt((int) index);
        }

        long triangleIndex = (long) ((-1.0 / 2 + Math.sqrt(2 * (index + 1 - seed.length()) + 1.0 / 4)));
        long triangleNumber = triangleIndex * (triangleIndex + 1) / 2;
        if (triangleNumber != (index + 1 - seed.length())) {
            triangleIndex = triangleIndex + 1;
            triangleNumber = triangleIndex * (triangleIndex + 1) / 2;
        }

        long countBack = triangleNumber - (index + 1 - seed.length());

        long newIndex = (triangleIndex - 1) + countBack;
        return computeCharAt(seed, newIndex);
    }
}
