package com.rev.puzzles.aoc.problems.y2015;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.framework.util.arr.ArrayUtils;
import com.rev.puzzles.math.set.SetUtils;

import java.util.Comparator;
import java.util.List;

public final class D24 {

    @AocProblemI(year = 2015, day = 24, part = 1, solved = "11266889531")
    public Long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final Long[] packages = loadPackages(resourceLoader);
        final long target = ArrayUtils.sum(packages) / 3;
        final SetUtils.Constraint<Long> constraint =
                new SetUtils.Constraint<>((i, arr) -> ArrayUtils.sum(arr, i) > target,
                        (i, arr) -> ArrayUtils.sum(arr, i) == target);
        final List<Long[]> candidates =
                SetUtils.constrainedSetsOfSizeLeqN(packages, packages.length / 3, constraint);

        candidates.sort(Comparator.<Long[]>comparingLong(a -> a.length)
                .thenComparingLong(ArrayUtils::mult));

        for (final Long[] candidate : candidates) {
            final long quantumEntanglement = ArrayUtils.mult(candidate);
            final Long[] remaining = SetUtils.copyRemoveAll(packages, candidate);
            final List<Long[]> middles =
                    SetUtils.constrainedSetsOfSizeLeqN(remaining, remaining.length / 2, constraint);
            if (!middles.isEmpty()) {
                return quantumEntanglement;
            }
        }
        throw new RuntimeException("Could not find a solution!");
    }

    @AocProblemI(year = 2015, day = 24, part = 2, solved = "77387711")
    public Long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final Long[] packages = loadPackages(resourceLoader);
        final long target = ArrayUtils.sum(packages) / 4;
        final SetUtils.Constraint<Long> constraint =
                new SetUtils.Constraint<>((i, arr) -> ArrayUtils.sum(arr, i) > target,
                        (i, arr) -> ArrayUtils.sum(arr, i) == target);
        final List<Long[]> candidates =
                SetUtils.constrainedSetsOfSizeLeqN(packages, packages.length / 4, constraint);

        candidates.sort(Comparator.<Long[]>comparingLong(a -> a.length)
                .thenComparingLong(ArrayUtils::mult));

        for (final Long[] candidate : candidates) {
            final long quantumEntanglement = ArrayUtils.mult(candidate);
            final Long[] remaining = SetUtils.copyRemoveAll(packages, candidate);
            final List<Long[]> leftMiddles =
                    SetUtils.constrainedSetsOfSizeLeqN(remaining, remaining.length / 3, constraint);
            for (Long[] leftMiddle : leftMiddles) {
                final Long[] remainingLeft = SetUtils.copyRemoveAll(remaining, leftMiddle);
                final List<Long[]> rightMiddles =
                        SetUtils.constrainedSetsOfSizeLeqN(remainingLeft, remaining.length / 2, constraint);
                if (!rightMiddles.isEmpty()) {
                    return quantumEntanglement;
                }
            }
        }
        throw new RuntimeException("Could not find a solution!");
    }

    private Long[] loadPackages(final ProblemResourceLoader<List<String>> resourceLoader) {
        List<String> lines = resourceLoader.resources();
        Long[] packages = new Long[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            packages[i] = Long.parseLong(lines.get(i));
        }
        return packages;
    }
}
