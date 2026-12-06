package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class D01 {

    @AocProblemI(year = 2026, day = 1, part = 1, solved = "57062816")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final Comparator<Map.Entry<Integer, Integer>> comparator = (e1, e2) -> e2.getValue().compareTo(e1.getValue());
        final int[] ints = LoaderUtils.linesToIntArray(resourceLoader.resources(), s -> new String[]{s});
        return computeCountProducts(ints, comparator);
    }

    @AocProblemI(year = 2026, day = 1, part = 2, solved = "163021374")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final Comparator<Map.Entry<Integer, Integer>> comparator = Map.Entry.comparingByValue();
        final int[] ints = LoaderUtils.linesToIntArray(resourceLoader.resources(), s -> new String[]{s});
        return computeCountProducts(ints, comparator);
    }

    private long computeCountProducts(final int[] ints, final Comparator<Map.Entry<Integer, Integer>> comparator) {
        final Map<Integer, Integer> counts = new HashMap<>();
        for (final int anInt : ints) {
            Integer count = counts.computeIfAbsent(anInt, k -> 0);
            final Integer value = count + 1;
            counts.put(anInt, value);
        }

        final List<Map.Entry<Integer, Integer>> sorted = counts.entrySet().stream().sorted(
                comparator).toList();

        long mult = 1;
        for (int i = 0; i < 3; i++) {
            mult = mult * (long) sorted.get(i).getKey();
        }

        return mult;
    }
}
