package com.rev.puzzles.aoc.problems.y2025;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class D02 {

    @AocProblemI(year = 2025, day = 2, part = 1)
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        List<Long> ids = getIds(resourceLoader);

        long invalidIdSum = 0;

        for (int i = 0; i < ids.size(); i++) {
            final long id = ids.get(i);
            if (!isValidId(id)) {
                invalidIdSum += id;
            }
        }
        return invalidIdSum;
    }

    @AocProblemI(year = 2025, day = 2, part = 2)
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        List<Long> ids = getIds(resourceLoader);

        long invalidIdSum = 0;

        for (int i = 0; i < ids.size(); i++) {
            final long id = ids.get(i);
            if (!isValidIdPart2(id)) {
                invalidIdSum += id;
            }
        }
        return invalidIdSum;
    }

    private static List<Long> getIds(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> idRanges = Arrays.stream(resourceLoader.resources().get(0).split(",")).toList();
        List<Long> ids = new ArrayList<>();

        for (final String idRange : idRanges) {
            final String[] split = idRange.split("-");
            final long start = Long.parseLong(split[0]);
            final long end = Long.parseLong(split[1]);
            for (long i = start; i <= end; i++) {
                ids.add(i);
            }
        }
        return ids;
    }

    private boolean isValidId(final long id) {
        final char[] s = ("" + id).toCharArray();

        if (s.length % 2 == 1) {
            return true;
        }
        return !Arrays.equals(s, 0, s.length / 2, s, s.length / 2, s.length);
    }

    private static boolean isValidIdPart2(final long id) {
        final char[] asChars = ("" + id).toCharArray();

        for (int bucketSize = 1; bucketSize <= asChars.length / 2; bucketSize++) {
            if (asChars.length % bucketSize != 0) {
                continue;
            }
            final int numBuckets = asChars.length / bucketSize;
            boolean isValidBucketSize = false;
            for (int j = 1; j < numBuckets; j++) {
                if (!Arrays.equals(asChars, 0, bucketSize, asChars, j * bucketSize, (j + 1) * bucketSize))
                {
                    isValidBucketSize = true;
                    break;
                }
            }

            if (!isValidBucketSize) {
                return false;
            }
        }
        return true;
    }
}
