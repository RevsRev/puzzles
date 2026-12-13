package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class D12 {

    @AocProblemI(year = 2026, day = 12, part = 1, solved = "1063592332412480")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();

        final Map<RoomKey, RecursiveRoom> roomCache = parseRooms(resources);

        final char targetName = 'T';
        final RecursiveRoom mundaneTarget = roomCache.get(new RoomKey(targetName, 0));

        final int depth = 9;
        final RecursiveRoom target =
                new RecursiveRoom(new RoomKey(targetName, depth), mundaneTarget.mundane, mundaneTarget.recursive,
                        roomCache);

        return computeShortestDistance(target);
    }

    private static long computeShortestDistance(final RecursiveRoom target) {
        final Map<Point, Set<PointAndDistance>> connectedEdgePoints = target.connectedEdgePoints();

        long length = Long.MAX_VALUE;
        for (final Map.Entry<Point, Set<PointAndDistance>> pointSetEntry : connectedEdgePoints.entrySet()) {
            final Point point = pointSetEntry.getKey();
            if (point.j != 0) {
                continue;
            }

            for (final PointAndDistance pointAndDistance : pointSetEntry.getValue()) {
                if (pointAndDistance.point.j != target.size - 1) {
                    continue;
                }
                length = Math.min(length, pointAndDistance.distance);
            }
        }
        return length;
    }

    private Map<RoomKey, RecursiveRoom> parseRooms(final List<String> resources) {
        Map<RoomKey, RecursiveRoom> rooms = new HashMap<>();
        String roomNumber = null;
        int roomStart = 0;
        for (int i = 0; i < resources.size(); i++) {
            final String s = resources.get(i);
            if (s.contains("Room")) {
                if (roomNumber != null) {
                    parseRoom(resources, roomStart, i - 2, rooms);
                }
                roomNumber = s.split("\"")[1];
                roomStart = i;
            }
        }

        parseRoom(resources, roomStart, resources.size(), rooms);
        return rooms;
    }

    private void parseRoom(
            final List<String> resources,
            final int roomStart,
            final int roomEnd,
            final Map<RoomKey, RecursiveRoom> roomCache) {
        final char name = resources.get(roomStart).split("\"")[1].toCharArray()[0];
        final List<String> rows = resources.subList(roomStart + 2, roomEnd);

        final List<String> recursiveRows = rows.subList(0, rows.size() / 2);
        final List<String> mundaneRows = rows.subList(rows.size() / 2 + 1, rows.size());

        final RoomKey key = new RoomKey(name, 0);
        final RecursiveRoom recursiveRoom =
                new RecursiveRoom(key,
                        LoaderUtils.linesToCharMatrix(mundaneRows),
                        LoaderUtils.linesToCharMatrix(recursiveRows),
                        roomCache);
        roomCache.put(key, recursiveRoom);
    }

    private record RoomKey(char name, int depth) {
    }

    private static final class RecursiveRoom {
        private final RoomKey roomKey;
        private final char[][] mundane;
        private final char[][] recursive;
        private final Map<RoomKey, RecursiveRoom> roomCache;
        private final long size;

        private Map<Point, Set<PointAndDistance>> connectedEdges = null;

        private RecursiveRoom(final RoomKey key, final char[][] mundane, final char[][] recursive,
                              final Map<RoomKey, RecursiveRoom> roomCache) {
            this.roomKey = key;
            this.roomCache = roomCache;
            this.recursive = recursive;
            this.mundane = mundane;
            this.size = mundane.length * Math.powExact((long) recursive.length, key.depth);
        }

        public Map<Point, Set<PointAndDistance>> connectedEdgePoints() {
            if (connectedEdges != null) {
                return connectedEdges;
            }
            connectedEdges = new HashMap<>();

            final Set<Point> candidates =
                    roomKey.depth == 0 ? getMundaneEdgeCandidates() : getRecursiveEdgeCandidates();
            final Function<Point, Set<PointAndDistance>> neighbourFinder =
                    roomKey.depth == 0 ? this::mundaneNeighbours : this::recursiveNeighbourFinder;

            return doDijkstraOnEdgeCandidates(candidates, neighbourFinder);
        }

        private Set<Point> getRecursiveEdgeCandidates() {
            final Set<Point> candidates = new HashSet<>();
            for (int i = 0; i < recursive.length; i++) {
                int finalI = i;

                final RecursiveRoom top = getRecursiveRoom(0, i);
                top.connectedEdgePoints().keySet().stream().filter(p -> p.i == 0)
                        .forEach(edgePoint -> candidates.add(new Point(0, finalI * top.size + edgePoint.j)));

                final RecursiveRoom right = getRecursiveRoom(i, recursive.length - 1);
                right.connectedEdgePoints().keySet().stream().filter(p -> p.j == right.size - 1)
                        .forEach(edgePoint -> candidates.add(new Point(finalI * right.size + edgePoint.i, size - 1)));

                final RecursiveRoom bottom = getRecursiveRoom(recursive.length - 1, i);
                bottom.connectedEdgePoints().keySet().stream().filter(p -> p.i == bottom.size - 1)
                        .forEach(edgePoint -> candidates.add(new Point(size - 1, finalI * bottom.size + edgePoint.j)));

                final RecursiveRoom left = getRecursiveRoom(i, 0);
                left.connectedEdgePoints().keySet().stream().filter(p -> p.j == 0)
                        .forEach(edgePoint -> candidates.add(new Point(finalI * left.size + edgePoint.i, 0)));
            }
            return candidates;
        }

        private Set<PointAndDistance> recursiveNeighbourFinder(final Point p) {
            final long scale = size / recursive.length;
            int row = Math.toIntExact(p.i / scale);
            int column = Math.toIntExact(p.j / scale);

            final RecursiveRoom center = getRecursiveRoom(row, column);

            final long iOffset = p.i - row * scale;
            final long jOffset = p.j - column * scale;
            final Set<PointAndDistance> connectionsInThisCell = center.connectedEdgePoints()
                    .getOrDefault(new Point(iOffset, jOffset), Set.of());

            final Set<PointAndDistance> connections = new HashSet<>();
            for (final PointAndDistance pointAndDistance : connectionsInThisCell) {
                final Point inCell = pointAndDistance.point();
                if (inCell.i == 0) {
                    if (row != 0) {
                        connections.add(new PointAndDistance(new Point(scale * row - 1, scale * column + inCell.j),
                                pointAndDistance.distance + 1));
                    } else {
                        connections.add(new PointAndDistance(new Point(0, scale * column + inCell.j),
                                pointAndDistance.distance));
                    }
                }
                if (inCell.i == scale - 1) {
                    if (row != recursive.length - 1) {
                        connections.add(new PointAndDistance(new Point(scale * (row + 1), scale * column + inCell.j),
                                pointAndDistance.distance + 1));
                    } else {
                        connections.add(
                                new PointAndDistance(new Point(recursive.length * scale - 1, scale * column + inCell.j),
                                        pointAndDistance.distance));
                    }
                }
                if (inCell.j == 0) {
                    if (column != 0) {
                        connections.add(new PointAndDistance(new Point(scale * row + inCell.i, scale * column - 1),
                                pointAndDistance.distance + 1));
                    } else {
                        connections.add(
                                new PointAndDistance(new Point(scale * row + inCell.i, 0), pointAndDistance.distance));
                    }
                }
                if (inCell.j == scale - 1) {
                    if (column != recursive.length - 1) {
                        connections.add(new PointAndDistance(new Point(scale * row + inCell.i, scale * (column + 1)),
                                pointAndDistance.distance + 1));
                    } else {
                        connections.add(
                                new PointAndDistance(new Point(scale * row + inCell.i, recursive.length * scale - 1),
                                        pointAndDistance.distance));
                    }
                }
            }
            return connections;
        }

        private RecursiveRoom getRecursiveRoom(final int row, final int column) {
            final char name = recursive[row][column];
            return roomCache.computeIfAbsent(new RoomKey(name, roomKey.depth() - 1), k -> new RecursiveRoom(
                    k, getMundane(k.name), getRecursive(k.name), roomCache
            ));
        }

        private Set<Point> getMundaneEdgeCandidates() {
            final Set<Point> candidates = new HashSet<>();
            for (int i = 0; i < mundane.length; i++) {
                if (mundane[0][i] == '.') {
                    candidates.add(new Point(0, i));
                }
            }
            for (int i = 0; i < mundane.length; i++) {
                if (mundane[i][mundane.length - 1] == '.') {
                    candidates.add(new Point(i, mundane.length - 1));
                }
            }
            for (int i = 0; i < mundane.length; i++) {
                if (mundane[mundane.length - 1][i] == '.') {
                    candidates.add(new Point(mundane.length - 1, i));
                }
            }
            for (int i = 0; i < mundane.length; i++) {
                if (mundane[i][0] == '.') {
                    candidates.add(new Point(i, 0));
                }
            }
            return candidates;
        }

        private Set<PointAndDistance> mundaneNeighbours(final Point pt) {
            return Stream.of(
                            new Point(pt.i - 1, pt.j),
                            new Point(pt.i + 1, pt.j),
                            new Point(pt.i, pt.j - 1),
                            new Point(pt.i, pt.j + 1))
                    .filter(p -> {
                        if (p.i < 0 || p.j < 0 || p.i == mundane.length || p.j == mundane.length) {
                            return false;
                        }
                        return mundane[(int) p.i][(int) p.j] == '.';
                    })
                    .map(p -> new PointAndDistance(p, 1))
                    .collect(Collectors.toSet());
        }

        private Map<Point, Set<PointAndDistance>> doDijkstraOnEdgeCandidates(
                final Set<Point> candidates,
                final Function<Point, Set<PointAndDistance>> neighbourFinder) {
            final Map<Point, Long> dijkstra = new HashMap<>();
            for (final Point candidate : candidates) {
                dijkstra.clear();
                doDijkstra(dijkstra, candidate, neighbourFinder);

                for (final Point otherCandidate : candidates) {
                    if (!otherCandidate.equals(candidate)) {
                        if (dijkstra.containsKey(otherCandidate)) {
                            connectedEdges.computeIfAbsent(candidate, _ -> new HashSet<>())
                                    .add(new PointAndDistance(otherCandidate, dijkstra.get(otherCandidate)));
                        }
                    }
                }
            }
            return connectedEdges;
        }

        private void doDijkstra(
                final Map<Point, Long> dijkstra,
                final Point p,
                final Function<Point, Set<PointAndDistance>> neighbourFinder) {
            final Map<Point, Long> nextCandidates = new HashMap<>(Map.of(p, 0L));
            while (!nextCandidates.isEmpty()) {
                final Map.Entry<Point, Long> pointAndDistance =
                        nextCandidates.entrySet().stream().sorted(Comparator.comparingLong(Map.Entry::getValue))
                                .findFirst()
                                .get();
                final long distance = pointAndDistance.getValue();
                final Point point = pointAndDistance.getKey();
                nextCandidates.remove(point);
                dijkstra.put(point, distance);

                neighbourFinder.apply(point).stream().filter(pd -> !dijkstra.containsKey(pd.point)).forEach(
                        neighbour -> {
                            final Long d = dijkstra.getOrDefault(neighbour.point, Long.MAX_VALUE);
                            final long min = Math.min(distance + neighbour.distance, d);
                            nextCandidates.put(neighbour.point, min);
                        }
                );
            }
        }

        private char[][] getRecursive(final char name) {
            return roomCache.get(new RoomKey(name, 0)).recursive;
        }

        private char[][] getMundane(final char name) {
            return roomCache.get(new RoomKey(name, 0)).mundane;
        }
    }


    private record PointAndDistance(Point point, long distance) {

    }

    private record Point(long i, long j) {
    }


}
