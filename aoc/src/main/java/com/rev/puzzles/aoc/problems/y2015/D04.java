package com.rev.puzzles.aoc.problems.y2015;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.ds.Base10ArrayCounter;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.framework.framework.problem.ProblemExecutionException;

import java.nio.charset.StandardCharsets;
import java.security.DigestException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public final class D04 {

    private final MessageDigest digest = MessageDigest.getInstance("MD5");

    public D04() throws NoSuchAlgorithmException {
    }

    @AocProblemI(year = 2015, day = 4, part = 1, solved = "282749")
    public int partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) throws DigestException {
        final byte[] input = resourceLoader.resources().get(0).getBytes(StandardCharsets.US_ASCII);
        final int length = input.length;
        final byte[] counting = new byte[length + 10];
        System.arraycopy(input, 0, counting, 0, length);

        final Base10ArrayCounter counter = new Base10ArrayCounter();
        final byte[] hash = new byte[16];

        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            counter.increment();
            counter.copyInto(counting, length);
            digest.update(counting, 0, length + counter.numDigits());
            digest.digest(hash, 0, 16);

            if (((char) hash[0]) == 0 && ((char) hash[1]) == 0 && ((char) hash[2]) < 16) {
                return counter.count();
            }
        }
        throw new ProblemExecutionException();
    }

    @AocProblemI(year = 2015, day = 4, part = 2, solved = "9962624", longRunning = true)
    public int partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) throws DigestException {
        final byte[] input = resourceLoader.resources().get(0).getBytes(StandardCharsets.US_ASCII);
        final int length = input.length;
        final byte[] counting = new byte[length + 10];
        System.arraycopy(input, 0, counting, 0, length);

        final Base10ArrayCounter counter = new Base10ArrayCounter();
        final byte[] hash = new byte[16];

        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            counter.increment();
            counter.copyInto(counting, length);
            digest.update(counting, 0, length + counter.numDigits());
            digest.digest(hash, 0, 16);

            if (((char) hash[0]) == 0 && ((char) hash[1]) == 0 && ((char) hash[2]) == 0) {
                return counter.count();
            }
        }
        throw new ProblemExecutionException();
    }
}
