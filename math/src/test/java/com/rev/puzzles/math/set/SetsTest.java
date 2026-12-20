package com.rev.puzzles.math.set;

import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;

public final class SetsTest {

    @ParameterizedTest
    @MethodSource("getSizeNTestCases")
    public void testSizeSubsetsOfSizeN(Pair<Pair<Object[], Integer>, List<Object[]>> input) {
        final Object[] in = input.getLeft().getLeft();
        final int size = input.getLeft().getRight();
        final List<Object[]> out = input.getRight();
        Assertions.assertArrayEquals(out.toArray(), SetUtils.subsetsOfSizeN(in, size).toArray());
    }

    @ParameterizedTest
    @MethodSource("getSizeLeqNTestCases")
    public void testSizeSubsetsOfSizeLeqN(Pair<Pair<Integer[], Integer>, List<Integer[]>> input) {
        final Object[] in = input.getLeft().getLeft();
        final int size = input.getLeft().getRight();
        final List<Integer[]> out = input.getRight();
        Assertions.assertArrayEquals(out.toArray(), SetUtils.subsetsOfSizeLeqN(in, size).toArray());
    }

    @ParameterizedTest
    @MethodSource("getDivideIntoBinsTestCases")
    public void testDivideIntoBins(Pair<Pair<long[], Integer>, List<long[][]>> input) {
        final long[] in = input.getLeft().getLeft();
        final int numberOfBins = input.getLeft().getRight();
        final List<long[][]> actual = SetUtils.divideIntoEqualBins(in, numberOfBins);
        final List<long[][]> expected = input.getRight();
        Assertions.assertEquals(expected.size(), actual.size());
        for (int i = 0; i < actual.size(); i++) {
            Assertions.assertArrayEquals(expected.get(i), actual.get(i));
        }
    }

    public static List<Pair<Pair<Object[], Integer>, List<Object[]>>> getSizeNTestCases() {
        return List.of(Pair.of(Pair.of(new Object[]{1}, 1), List.<Object[]>of(new Object[]{1})),
                Pair.of(Pair.of(new Object[]{1, 2}, 1), List.of(new Object[]{1}, new Object[]{2})),
                Pair.of(Pair.of(new Object[]{1, 2, 3, 4}, 2),
                        List.of(new Object[]{1, 2}, new Object[]{1, 3}, new Object[]{1, 4}, new Object[]{2, 3},
                                new Object[]{2, 4}, new Object[]{3, 4})),
                Pair.of(Pair.of(new Object[]{1, 2, 3, 4}, 3),
                        List.of(new Object[]{1, 2, 3}, new Object[]{1, 2, 4}, new Object[]{1, 3, 4},
                                new Object[]{2, 3, 4})));
    }

    public static List<Pair<Pair<Integer[], Integer>, List<Integer[]>>> getSizeLeqNTestCases() {
        return List.of(Pair.of(Pair.of(new Integer[]{1}, 1), List.of(new Integer[0], new Integer[]{1})),
                Pair.of(Pair.of(new Integer[]{1, 2}, 1),
                        List.of(new Integer[0], new Integer[]{1}, new Integer[]{2})),
                Pair.of(Pair.of(new Integer[]{1, 2, 3, 4}, 2),
                        List.of(new Integer[0], new Integer[]{1}, new Integer[]{1, 2}, new Integer[]{1, 3},
                                new Integer[]{1, 4}, new Integer[]{2}, new Integer[]{2, 3}, new Integer[]{2, 4},
                                new Integer[]{3}, new Integer[]{3, 4}, new Integer[]{4})),
                Pair.of(Pair.of(new Integer[]{1, 2, 3, 4}, 3),
                        List.of(new Integer[0], new Integer[]{1}, new Integer[]{1, 2}, new Integer[]{1, 2, 3},
                                new Integer[]{1, 2, 4}, new Integer[]{1, 3}, new Integer[]{1, 3, 4},
                                new Integer[]{1, 4}, new Integer[]{2}, new Integer[]{2, 3}, new Integer[]{2, 3, 4},
                                new Integer[]{2, 4}, new Integer[]{3}, new Integer[]{3, 4}, new Integer[]{4})));
    }

    //TODO - Make more efficient by not returning equivalent (i.e. permuted) solutions
    public static List<Pair<Pair<long[], Integer>, List<long[][]>>> getDivideIntoBinsTestCases() {
        return List.of(Pair.of(Pair.of(new long[]{1L, 1L, 1L}, 3),
                        List.of(new long[][]{{1L}, {1L}, {1L}}, new long[][]{{1L}, {1L}, {1L}}, new long[][]{{1L},
                                        {1L}, {1L}},
                                new long[][]{{1L}, {1L}, {1L}}, new long[][]{{1L}, {1L}, {1L}},
                                new long[][]{{1L}, {1L}, {1L}})), Pair.of(Pair.of(new long[]{1L, 2L, 1L}, 2),
                        List.of(new long[][]{{1L, 1L}, {2L}}, new long[][]{{2L}, {1L, 1L}})),
                Pair.of(Pair.of(new long[]{1L, 1L, 2L, 2L, 3L}, 3),
                        List.of(new long[][]{{1L, 2L}, {1L, 2L}, {3L}}, new long[][]{{1L, 2L}, {1L, 2L}, {3L}},
                                new long[][]{{1L, 2L}, {3L}, {1L, 2L}}, new long[][]{{1L, 2L}, {3L}, {1L, 2L}},
                                new long[][]{{1L, 2L}, {1L, 2L}, {3L}}, new long[][]{{1L, 2L}, {1L, 2L}, {3L}},
                                new long[][]{{3L}, {1L, 2L}, {1L, 2L}}, new long[][]{{3L}, {1L, 2L}, {1L, 2L}},
                                new long[][]{{1L, 2L}, {3L}, {1L, 2L}}, new long[][]{{1L, 2L}, {3L}, {1L, 2L}},
                                new long[][]{{3L}, {1L, 2L}, {1L, 2L}}, new long[][]{{3L}, {1L, 2L}, {1L, 2L}})));
    }

}
