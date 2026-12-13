package com.rev.puzzles.algo.graph;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class NeighbourFinders {

    private NeighbourFinders() {
    }

    public static Set<VertxAndDistance<Point>> neighbourPoints(final Point point, final int height, final int width) {
        return neighbourPoints(point, Optional.empty(), height, width);
    }

    public static Set<VertxAndDistance<Point>> neighbourPoints(
            final Point point,
            final Optional<Predicate<Point>> filter,
            final int height,
            final int width) {
        final Set<VertxAndDistance<Point>> retval = new HashSet<>();
        if (point.i() > 0) {
            retval.add(new VertxAndDistance<>(new Point(point.i() - 1, point.j()), 1));
        }
        if (point.i() < height - 1) {
            retval.add(new VertxAndDistance<>(new Point(point.i() + 1, point.j()), 1));
        }

        if (point.j() > 0) {
            retval.add(new VertxAndDistance<>(new Point(point.i(), point.j() - 1), 1));
        }
        if (point.j() < width - 1) {
            retval.add(new VertxAndDistance<>(new Point(point.i(), point.j() + 1), 1));
        }

        return filter.map(f -> retval.stream().filter(p -> f.test(p.vertx()))
                .collect(Collectors.toSet()))
                .orElse(retval);
    }

}
