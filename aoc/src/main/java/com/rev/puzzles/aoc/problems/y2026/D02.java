package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class D02 {

    @AocProblemI(year = 2026, day = 2, part = 1, solved = "3600")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final String roygbv = "roygbvroygbv";

        final Map<String, Integer> distances = new HashMap<>();
        for (int i = 0; i < 6; i++) {
            for (int j = 1; j <= 6; j++) {
                final String key = "" + roygbv.charAt(i) + roygbv.charAt(i + j);
                distances.put(key, j);
            }
        }

        final String instructions = resourceLoader.resources().get(0);

        long distance = 0;
        char start = 'r';
        for (int i = 0; i < instructions.length(); i++) {
            final String hop = "" + start + instructions.charAt(i);
            distance += distances.get(hop);
            start = instructions.charAt(i);
        }

        return distance;
    }

    @AocProblemI(year = 2026, day = 2, part = 2, solved = "5911")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final String roygbv = "roygbvroygbv";

        final Map<String, Integer> distances = new HashMap<>();
        for (int i = 0; i < 6; i++) {
            for (int j = 1; j <= 6; j++) {
                final String key = "" + roygbv.charAt(i) + roygbv.charAt(i + j);
                distances.put(key, j);
            }
        }

        final String instructions = resourceLoader.resources().get(0);

        final char[] charArray = instructions.toCharArray();
        final Map<Character, Integer> counts = new HashMap<>();
        for (int i = 0; i < charArray.length; i++) {
            final Integer i1 = counts.computeIfAbsent(charArray[i], k -> 0);
            counts.put(charArray[i], i1 + 1);
        }

        long distance = 0;
        char start = 'r';

        final String rvbgyo = "rvbgyo";
        while (!counts.isEmpty()) {
            Character next = null;
            for (int i = 0; i < 6 && next == null; i++) {
                next = rvbgyo.charAt((rvbgyo.indexOf(start) + i) % 6);
                if (!counts.containsKey(next)) {
                    next = null;
                }
            }
            distance += distances.get("" + start + next);
            final int decremented = counts.get(next) - 1;
            if (decremented == 0) {
                counts.remove(next);
            } else {
                counts.put(next, decremented);
            }
            start = next;
        }
        return distance;
    }
}
