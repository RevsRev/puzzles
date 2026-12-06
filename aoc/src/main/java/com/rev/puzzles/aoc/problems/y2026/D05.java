package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public final class D05 {

    @AocProblemI(year = 2026, day = 5, part = 1, solved = "25836")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<Button> buttons =
                Arrays.stream(resourceLoader.resources().get(0).split(" ")).map(Button::fromString).toList();

        Set<Long> found = new HashSet<>();
        long sum = 0;
        for (int i = 0; i < buttons.size(); i++) {
            for (int j = 0; j < buttons.size(); j++) {
                for (int k = 0; k < buttons.size(); k++) {
                    long start = 0;
                    final long result = buttons.get(i).apply(buttons.get(j).apply(buttons.get(k).apply(start)));
                    if (!found.contains(result)) {
                        sum += result;
                        found.add(result);
                    }
                }
            }
        }
        return sum;
    }

    @AocProblemI(year = 2026, day = 5, part = 2, solved = "38417765")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {

        final List<Button> buttons =
                Arrays.stream(resourceLoader.resources().get(0).split(" ")).map(Button::fromString).toList();

        long sum = 0;
        final Queue<Long> queue = new ArrayDeque<>();
        final Set<Long> seen = new HashSet<>();
        queue.add(0L);
        while (!queue.isEmpty()) {
            final Long remove = queue.remove();
            for (final Button button : buttons) {
                final long apply = button.apply(remove);
                if (!seen.contains(apply)) {
                    seen.add(apply);
                    queue.add(apply);
                    sum += apply;
                }
            }
        }
        return sum;
    }

    interface Button {
        default long apply(long input) {
            final long result = applyImpl(input);
            if (result >= 10000) {
                return input;
            }
            return result;
        }

        long applyImpl(long input);

        static Button fromString(final String s) {
            final String sanitised = s.trim()
                    .replaceAll("\\[", "")
                    .replace("]", "");

            if (sanitised.equals("oct")) {
                return new Oct();
            }
            if (sanitised.equals("bksp")) {
                return new Backspace();
            }
            if (sanitised.contains("*")) {
                return new Mult(Long.parseLong(sanitised.replaceAll("\\*", "")));
            }
            if (sanitised.contains("/")) {
                return new Div(Long.parseLong(sanitised.replace("/", "")));
            }
            if (sanitised.contains("->")) {
                final String[] split = sanitised.split("->");
                return new Replace(split[0], split[1]);
            }
            return new Append(Long.parseLong(sanitised));
        }
    }

    static class Mult implements Button {
        private final long multiplier;

        Mult(final long multiplier) {
            this.multiplier = multiplier;
        }

        @Override
        public long applyImpl(final long input) {
            return input * multiplier;
        }

    }

    static class Div implements Button {

        private final long divisor;

        Div(final long divisor) {
            this.divisor = divisor;
        }

        @Override
        public long applyImpl(final long input) {
            return input / divisor;
        }

    }

    static class Oct implements Button {

        @Override
        public long applyImpl(final long input) {
            final String octalString = Long.toOctalString(input);
            return Long.parseLong(octalString);
        }

    }

    static class Replace implements Button {

        private final String from;
        private final String to;

        Replace(final String from, final String s) {
            this.from = from;
            to = s;
        }

        @Override
        public long applyImpl(final long input) {
            return Long.parseLong(("" + input).replaceAll(from, to));
        }

    }

    static class Append implements Button {
        private final long append;

        Append(final long append) {
            this.append = append;
        }

        @Override
        public long applyImpl(final long input) {
            return input * 10 + append;
        }

    }

    static class Backspace implements Button {

        @Override
        public long applyImpl(final long input) {
            return input / 10;
        }

    }
}
