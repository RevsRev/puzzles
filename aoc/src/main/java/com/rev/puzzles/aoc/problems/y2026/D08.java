package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.math.sum.Sum;

import java.util.List;

public final class D08 {

    @AocProblemI(year = 2026, day = 8, part = 1, solved = "tpnvcjwbjtbvcjtp")
    public String partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();

        final String seed = resources.get(0).replace("Seed: ", "").trim();
        final int pwStart = Integer.parseInt(resources.get(1).replace("Password start: ", "").trim());
        final int length = Integer.parseInt(resources.get(2).replace("Password length: ", "").trim());

        final int arrayLength = seed.length() + (int) Sum.sumSq1toN(length + 1);

        final char[] characters = new char[arrayLength];
        for (int i = 0; i < seed.length(); i++) {
            characters[i] = seed.charAt(i);
        }

        int start = 0;
        int end = seed.length();
        int copyLength = 1;
        while (end < arrayLength) {
            for (int i = 0; i < copyLength && i + end < arrayLength; i++) {
                if (start + copyLength - 1 - i >= arrayLength) {
                    continue;
                }
                characters[end + i] = characters[start + copyLength - 1 - i];
            }
            end = end + copyLength;
            start += 1;
            copyLength++;
        }

        final StringBuilder sb = new StringBuilder();
        for (int i = pwStart - 1; i < pwStart - 1 + length; i++) {
            sb.append(characters[i]);
        }
        return sb.toString();
    }

    @AocProblemI(year = 2026, day = 8, part = 2)
    public String partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
//        final List<String> resources = resourceLoader.resources();
//
//        final String seed = resources.get(0).replace("Seed: ", "").trim();
//        final long pwStart = Long.parseLong(resources.get(1).replace("Password start: ", "").trim()) +
//        100000000000000L;
//        final long length = Long.parseLong(resources.get(2).replace("Password length: ", "").trim());
//
//        final int arrayLength = seed.length() + (int)Sum.sumSq1toN(length + 1);
//
//        final char[] characters = new char[arrayLength];
//        for (int i = 0; i < seed.length(); i++) {
//            characters[i] = seed.charAt(i);
//        }
//
//        int start = 0;
//        int end = seed.length();
//        int copyLength = 1;
//        while (end < arrayLength) {
//            for (int i = 0; i < copyLength && i + end < arrayLength; i++) {
//                if (start + copyLength - 1 - i >= arrayLength) {
//                    continue;
//                }
//                characters[end + i] = characters[start + copyLength - 1 - i];
//            }
//            end = end + copyLength;
//            start += 1;
//            copyLength++;
//        }
//
//        final StringBuilder sb = new StringBuilder();
//        for (int i = pwStart - 1; i < pwStart - 1 + length; i++) {
//            sb.append(characters[i]);
//        }
//        return sb.toString();
        return "";
    }
}
