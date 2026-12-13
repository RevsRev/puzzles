package com.rev.puzzles.algo.graph;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Dijkstra {

    private Dijkstra() {
    }

    public static DijkstraResult<Point> doDijkstra(
            final char[][] grid,
            final Point start,
            final Optional<Predicate<Point>> end
    ) {
        final Function<Point, Set<VertxAndDistance<Point>>> gridNeighbourFinder =
                point -> NeighbourFinders.neighbourPoints(
                        point,
                        Optional.of(p -> grid[(int) p.i()][(int) p.j()] != '#'),
                        grid.length,
                        grid[0].length
                );
        return doDijkstra(start, end, gridNeighbourFinder);
    }

    public static <V> DijkstraResult<V> doDijkstra(
            final V start,
            final Optional<Predicate<V>> end,
            final Function<V, Set<VertxAndDistance<V>>> neighbourFinder) {
        return doDijkstra(new HashMap<V, Long>(), start, end, neighbourFinder);
    }

    public static <V> DijkstraResult<V> doDijkstra(
            final Map<V, Long> dijkstra,
            final V start,
            final Optional<Predicate<V>> stop,
            final Function<V, Set<VertxAndDistance<V>>> neighbourFinder) {

        final Map<V, Long> nextCandidates = new HashMap<>(Map.of(start, 0L));
        long maxDistance = 0;
        V furthest = null;

        while (!nextCandidates.isEmpty()) {
            final Map.Entry<V, Long> vertxAndDistance =
                    nextCandidates.entrySet().stream().min(Comparator.comparingLong(Map.Entry::getValue)).get();
            final long distance = vertxAndDistance.getValue();
            final V vertex = vertxAndDistance.getKey();
            nextCandidates.remove(vertex);
            dijkstra.put(vertex, distance);
            maxDistance = distance;
            furthest = vertex;

            if (stop.isPresent() && stop.get().test(vertex)) {
                return new DijkstraResult<>(dijkstra, new VertxAndDistance<>(furthest, maxDistance));
            }

            neighbourFinder.apply(vertex).stream().filter(pd -> !dijkstra.containsKey(pd.vertx())).forEach(
                    neighbour -> {
                        final Long d = dijkstra.getOrDefault(neighbour.vertx(), Long.MAX_VALUE);
                        final long min = Math.min(distance + neighbour.distance(), d);
                        nextCandidates.put(neighbour.vertx(), min);
                    }
            );
        }
        return new DijkstraResult<>(dijkstra, new VertxAndDistance<>(furthest, maxDistance));
    }

    public record DijkstraResult<V>(Map<V, Long> dijkstra, VertxAndDistance<V> furthestPoint) {
    }


}
