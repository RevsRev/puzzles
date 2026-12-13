package com.rev.puzzles.algo.graph;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Function;

public final class AStar {

    private AStar() {
    }

    public static <V> List<V> aStar(
            final V start,
            final V end,
            final Function<V, Long> heuristic,
            final Function<V, Set<VertxAndDistance<V>>> neighbourFinder
    ) {

        final Map<V, V> cameFrom = new HashMap<>();
        final Map<V, Long> gScore = new HashMap<>();
        final PriorityQueue<HeuristicEntry<V>> open =
                new PriorityQueue<>(Comparator.comparingLong(HeuristicEntry::fScore));

        open.add(new HeuristicEntry<>(start, heuristic.apply(start)));
        gScore.put(start, 0L);

        while (!open.isEmpty()) {
            final HeuristicEntry<V> currentEntry = open.poll();
            final V current = currentEntry.vertex();

            final long g = gScore.get(current);
            if (currentEntry.fScore() > g + heuristic.apply(current)) {
                continue;
            }

            if (end.equals(current)) {
                return constructPath(current, cameFrom);
            }

            final Set<VertxAndDistance<V>> neighbours = neighbourFinder.apply(current);
            for (final VertxAndDistance<V> neighbour : neighbours) {
                final long tentativeGScore = g + neighbour.distance();
                if (!gScore.containsKey(neighbour.vertx()) || tentativeGScore < gScore.get(neighbour.vertx())) {
                    cameFrom.put(neighbour.vertx(), current);
                    gScore.put(neighbour.vertx(), tentativeGScore);
                    open.add(new HeuristicEntry<>(neighbour.vertx(),
                            tentativeGScore + heuristic.apply(neighbour.vertx())));
                }
            }
        }
        return null;
    }

    private static <V> List<V> constructPath(final V end, final Map<V, V> cameFrom) {
        final List<V> queue = new LinkedList<>();
        V working = end;
        queue.add(working);
        while (cameFrom.containsKey(working)) {
            final V previous = cameFrom.get(working);
            queue.addFirst(previous);
            working = previous;
        }
        return queue;
    }

    private record HeuristicEntry<V>(V vertex, long fScore) {

    }

}
