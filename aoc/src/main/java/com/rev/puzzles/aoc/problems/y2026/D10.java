package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.algo.graph.AStar;
import com.rev.puzzles.algo.graph.Dijkstra;
import com.rev.puzzles.algo.graph.Dijkstra.DijkstraResult;
import com.rev.puzzles.algo.graph.Point;
import com.rev.puzzles.algo.graph.VertxAndDistance;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class D10 {

    @AocProblemI(year = 2026, day = 10, part = 1, solved = "34741923840")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();
        final List<MapAndRobots> mapsAndRobots = parseMapsAndRobots(resources);

        long distanceProduct = 1;
        for (final MapAndRobots mapsAndRobot : mapsAndRobots) {
            distanceProduct *= computeDistanceSum(mapsAndRobot);
        }

        return distanceProduct;
    }

    @AocProblemI(year = 2026, day = 10, part = 2, solved = "801472512")
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();
        final List<MapAndRobots> mapsAndRobots = parseMapsAndRobots(resources);

        long instructionLengthProduct = 1;
        for (final MapAndRobots mapsAndRobot : mapsAndRobots) {
            instructionLengthProduct *= computeShortestInstructionLength(mapsAndRobot);
        }
        return instructionLengthProduct;
    }

    private long computeShortestInstructionLength(final MapAndRobots mapsAndRobot) {

        final Set<Point> start = mapsAndRobot.robots();
        final Set<Point> finishingPoints = findElements(mapsAndRobot.map, 'S');

        final Map<Point, DijkstraResult<Point>> finishingDijkstraResults = new HashMap<>();
        for (final Point finishingPoint : finishingPoints) {
            final DijkstraResult<Point> finishingDijkstra =
                    Dijkstra.doDijkstra(mapsAndRobot.map, finishingPoint, Optional.empty());
            finishingDijkstraResults.put(finishingPoint, finishingDijkstra);
        }

        final List<Set<Point>> route = AStar.aStar(
                start,
                finishingPoints,
                points -> computeDistancesFromEnd(finishingDijkstraResults, points).values().stream()
                        .max(Long::compareTo).get(),
                points -> getNeighbourMovesForAllRobots(mapsAndRobot.map, points)
        );
        return route.size() - 1;
    }

    private Set<VertxAndDistance<Set<Point>>> getNeighbourMovesForAllRobots(
            final char[][] map,
            final Set<Point> points) {

        final Set<Point> up = points.stream().map(
                p -> {
                    if (p.i() == 0
                            || map[(int) p.i() - 1][(int) p.j()] == '#') {
                        return p;
                    }
                    return new Point(p.i() - 1, p.j());
                }).collect(Collectors.toSet());

        final Set<Point> right = points.stream().map(
                p -> {
                    if (p.j() == map[0].length - 1
                            || map[(int) p.i()][(int) p.j() + 1] == '#') {
                        return p;
                    }
                    return new Point(p.i(), p.j() + 1);
                }).collect(Collectors.toSet());

        final Set<Point> down = points.stream().map(
                p -> {
                    if (p.i() == map.length - 1
                            || map[(int) p.i() + 1][(int) p.j()] == '#') {
                        return p;
                    }
                    return new Point(p.i() + 1, p.j());
                }).collect(Collectors.toSet());

        final Set<Point> left = points.stream().map(
                p -> {
                    if (p.j() == 0
                            || map[(int) p.i()][(int) p.j() - 1] == '#') {
                        return p;
                    }
                    return new Point(p.i(), p.j() - 1);
                }).collect(Collectors.toSet());

        return Stream.of(up, right, left, down)
                .distinct()
                .map(p -> new VertxAndDistance<>(p, 1))
                .collect(Collectors.toSet());
    }

    private static Map<Point, Long> computeDistancesFromEnd(
            final Map<Point, DijkstraResult<Point>> finishingDijkstraResults,
            final Set<Point> robotPositions) {
        final Map<Point, Long> distancesFromEnd = new HashMap<>();
        for (final Point p : robotPositions) {
            long distanceBefore = Long.MAX_VALUE;
            for (final DijkstraResult<Point> finishingDijkstra : finishingDijkstraResults.values()) {
                final Long distance = finishingDijkstra.dijkstra().getOrDefault(p, Long.MAX_VALUE);
                distanceBefore = Math.min(distanceBefore, distance);
            }
            distancesFromEnd.put(p, distanceBefore);
        }
        return distancesFromEnd;
    }

    private long computeDistanceSum(final MapAndRobots mapsAndRobot) {
        long distanceSum = 0;
        for (final Point robot : mapsAndRobot.robots()) {
            final long distance = findShortestDistanceToShelter(mapsAndRobot.map, robot);
            distanceSum += distance;
        }
        return distanceSum;
    }

    private int findShortestDistanceToShelter(final char[][] map, final Point robot) {
        final DijkstraResult<Point> dijkstra =
                Dijkstra.doDijkstra(map, robot, Optional.of(p -> map[(int) p.i()][(int) p.j()] == 'S'));

        final Point furthest = dijkstra.furthestPoint().vertx();
        if (map[(int) furthest.i()][(int) furthest.j()] == 'S') {
            return (int) dijkstra.furthestPoint().distance();
        }

        return Integer.MAX_VALUE;
    }

    private static Set<Point> findElements(final char[][] map, final char target) {
        final Set<Point> found = new HashSet<>();
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                if (map[i][j] == target) {
                    found.add(new Point(i, j));
                }
            }
        }
        return found;
    }

    private static MapAndRobots getMapAndRobots(final List<String> map) {
        final char[][] chars = LoaderUtils.linesToCharMatrix(map);
        final Set<Point> robots = new HashSet<>();
        for (int i = 0; i < chars.length; i++) {
            for (int j = 0; j < chars[0].length; j++) {
                if (chars[i][j] == '@') {
                    robots.add(new Point(i, j));
                    chars[i][j] = '.';
                }
            }
        }
        return new MapAndRobots(chars, robots);
    }

    private static List<MapAndRobots> parseMapsAndRobots(final List<String> resources) {
        final List<MapAndRobots> mapsAndRobots = new ArrayList<>();
        final List<String> map = new ArrayList<>();
        for (int i = 0; i < resources.size(); i++) {
            if (resources.get(i).isBlank()) {
                mapsAndRobots.add(getMapAndRobots(map));
                map.clear();
            } else {
                map.add(resources.get(i));
            }
        }
        mapsAndRobots.add(getMapAndRobots(map));
        return mapsAndRobots;
    }

    private record MapAndRobots(char[][] map, Set<Point> robots) {
    }
}
