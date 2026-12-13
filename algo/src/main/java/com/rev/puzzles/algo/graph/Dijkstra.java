package com.rev.puzzles.algo.graph;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

public final class Dijkstra {

    private Dijkstra() {
    }

    public static <V> HashMap<V, Long> doDijkstra(
            final V start,
            final Optional<V> end,
            final Function<V, Set<VertxAndDistance<V>>> neighbourFinder) {
        final HashMap<V, Long> results = new HashMap<>();
        doDijkstra(results, start, end, neighbourFinder);
        return results;
    }

    public static <V> void doDijkstra(
            final Map<V, Long> dijkstra,
            final V start,
            final Optional<V> end,
            final Function<V, Set<VertxAndDistance<V>>> neighbourFinder) {

        final Map<V, Long> nextCandidates = new HashMap<>(Map.of(start, 0L));

        while (!nextCandidates.isEmpty()) {
            final Map.Entry<V, Long> vertxAndDistance =
                    nextCandidates.entrySet().stream().min(Comparator.comparingLong(Map.Entry::getValue)).get();
            final long distance = vertxAndDistance.getValue();
            final V vertex = vertxAndDistance.getKey();
            nextCandidates.remove(vertex);
            dijkstra.put(vertex, distance);

            if (end.isPresent() && end.get().equals(vertex)) {
                return;
            }

            neighbourFinder.apply(vertex).stream().filter(pd -> !dijkstra.containsKey(pd.vertx())).forEach(
                    neighbour -> {
                        final Long d = dijkstra.getOrDefault(neighbour.vertx(), Long.MAX_VALUE);
                        final long min = Math.min(distance + neighbour.distance(), d);
                        nextCandidates.put(neighbour.vertx(), min);
                    }
            );
        }
    }

}
