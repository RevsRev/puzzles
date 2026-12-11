package com.rev.puzzles.aoc.problems.y2026;

import java.util.List;
import java.util.Set;

import com.google.common.collect.DiscreteDomain;
import com.google.common.collect.Range;
import com.google.common.collect.RangeSet;
import com.google.common.collect.TreeRangeSet;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;

public final class D11
{
    @AocProblemI(year = 2026, day = 11, part = 1, solved = "3545")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader)
    {
        final List<AccumulatorOperation> operations = parseSoftware(resourceLoader.resources());

        final TreeRangeSet<Long> rangeSet = TreeRangeSet.create(List.of(Range.singleton(2026L)));
        return runSoftware(rangeSet, operations).asRanges().iterator().next().lowerEndpoint();
    }

    @AocProblemI(year = 2026, day = 11, part = 2, solved = "207873533846238")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader)
    {
        final List<AccumulatorOperation> operations = parseSoftware(resourceLoader.resources());

        RangeSet<Long> rangeSet = TreeRangeSet.create(List.of(Range.singleton(2026L)));

        for (int i = operations.size() - 1; i >= 0; i--)
        {
            final AccumulatorOperation opp = operations.get(i);
            rangeSet = opp.inverse(rangeSet);
        }

        long count = 0;
        for (final Range<Long> range : rangeSet.asRanges())
        {
            count += range.upperEndpoint() - range.lowerEndpoint();
        }
        return count;
    }

    private static RangeSet<Long> runSoftware(final RangeSet<Long> input, final List<AccumulatorOperation> operations)
    {
        RangeSet<Long> result = input;
        for (final AccumulatorOperation operation : operations)
        {
            result = operation.compute(result);
        }
        return result;
    }

    private List<AccumulatorOperation> parseSoftware(final List<String> resources)
    {
        return resources.stream().map(this::parseInstruction).toList();
    }

    private AccumulatorOperation parseInstruction(final String s)
    {
        final String rhs = s.split("=")[1].trim();
        final String opp;
        final ProblemPredicate predicate;
        if (rhs.contains("if"))
        {
            final String[] split = rhs.split("if");
            opp = split[0].trim();
            predicate = parsePredicate(split[1].trim());
        }
        else
        {
            opp = rhs;
            predicate = new NoOpPredicate();
        }

        if (opp.contains("+"))
        {
            final long l = Long.parseLong(opp.split("\\+")[1].trim());
            return new AccPlus(l, predicate);
        }

        final long l = Long.parseLong(opp.split(" - ")[0].trim());
        return new AccSub(l, predicate);
    }

    private ProblemPredicate parsePredicate(final String condition)
    {
        if (condition.contains("<"))
        {
            final long l = Long.parseLong(condition.split("<")[1].trim());
            return new LtPredicate(l);
        }

        final long l = Long.parseLong(condition.split(">")[1].trim());
        return new GtPredicate(l);
    }

    private interface AccumulatorOperation
    {
        RangeSet<Long> compute(RangeSet<Long> accumulator);

        RangeSet<Long> inverse(RangeSet<Long> target);
    }

    private interface ProblemPredicate
    {
        RangeSet<Long> intersection(RangeSet<Long> input);

        RangeSet<Long> compliment(RangeSet<Long> input);
    }

    private record NoOpPredicate() implements ProblemPredicate
    {
        @Override
        public RangeSet<Long> intersection(final RangeSet<Long> input)
        {
            return input;
        }

        @Override
        public RangeSet<Long> compliment(final RangeSet<Long> input)
        {
            return TreeRangeSet.create();
        }
    }

    private record LtPredicate(long l) implements ProblemPredicate
    {
        @Override
        public RangeSet<Long> intersection(final RangeSet<Long> input)
        {
            return TreeRangeSet.create(input.subRangeSet(Range.lessThan(l).canonical(DiscreteDomain.longs())));
        }

        @Override
        public RangeSet<Long> compliment(final RangeSet<Long> input)
        {
            return TreeRangeSet.create(input.subRangeSet(Range.greaterThan(l - 1).canonical(DiscreteDomain.longs())));
        }
    }

    private record GtPredicate(long l) implements ProblemPredicate
    {
        @Override
        public RangeSet<Long> intersection(final RangeSet<Long> input)
        {
            return TreeRangeSet.create(input.subRangeSet(Range.greaterThan(l).canonical(DiscreteDomain.longs())));
        }

        @Override
        public RangeSet<Long> compliment(final RangeSet<Long> input)
        {
            return TreeRangeSet.create(input.subRangeSet(Range.lessThan(l + 1).canonical(DiscreteDomain.longs())));
        }
    }

    private record AccPlus(long amount, ProblemPredicate predicate) implements AccumulatorOperation
    {
        @Override
        public RangeSet<Long> compute(final RangeSet<Long> accumulator)
        {
            final RangeSet<Long> intersection = predicate.intersection(accumulator);
            if (intersection.isEmpty())
            {
                return accumulator;
            }
            final Set<Range<Long>> ranges = intersection.asRanges();
            final List<Range<Long>> mapped = ranges.stream()
                    .map(r -> Range.range(r.lowerEndpoint() + amount, r.lowerBoundType(), r.upperEndpoint() + amount, r.upperBoundType()).canonical(DiscreteDomain.longs()))
                    .toList();
            return TreeRangeSet.create(mapped);
        }

        @Override
        public RangeSet<Long> inverse(final RangeSet<Long> target)
        {
            final RangeSet<Long> compliment = predicate.compliment(target);

            final List<Range<Long>> maybePrevious = target.asRanges()
                    .stream()
                    .map(r -> Range.range(r.lowerEndpoint() - amount, r.lowerBoundType(), r.upperEndpoint() - amount, r.upperBoundType()).canonical(DiscreteDomain.longs()))
                    .toList();
            final RangeSet<Long> result = TreeRangeSet.create(maybePrevious);
            compliment.addAll(predicate.intersection(result));
            return compliment;
        }
    }

    private record AccSub(long amount, ProblemPredicate predicate) implements AccumulatorOperation
    {
        @Override
        public RangeSet<Long> compute(final RangeSet<Long> accumulator)
        {
            final RangeSet<Long> intersection = predicate.intersection(accumulator);
            if (intersection.isEmpty())
            {
                return accumulator;
            }
            final Set<Range<Long>> ranges = intersection.asRanges();
            final List<Range<Long>> mapped = ranges.stream()
                    .map(r -> Range.range(amount - r.upperEndpoint(), r.upperBoundType(), amount - r.lowerEndpoint(), r.lowerBoundType()).canonical(DiscreteDomain.longs()))
                    .toList();
            return TreeRangeSet.create(mapped);
        }

        @Override
        public RangeSet<Long> inverse(final RangeSet<Long> target)
        {
            final RangeSet<Long> compliment = predicate.compliment(target);

            final List<Range<Long>> maybePrevious = target.asRanges()
                    .stream()
                    .map(r -> Range.range(amount - r.upperEndpoint(), r.upperBoundType(), amount - r.lowerEndpoint(), r.lowerBoundType()).canonical(DiscreteDomain.longs()))
                    .toList();
            final RangeSet<Long> result = TreeRangeSet.create(maybePrevious);
            final RangeSet<Long> intersection = predicate.intersection(result);
            compliment.addAll(intersection);
            return compliment;
        }
    }
}
