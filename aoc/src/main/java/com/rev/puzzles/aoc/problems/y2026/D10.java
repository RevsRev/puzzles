package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class D10 {

    @AocProblemI(year = 2026, day = 10, part = 1, solved = "34741923840")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final List<String> resources = resourceLoader.resources();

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

        long distanceProduct = 1;
        for (final MapAndRobots mapsAndRobot : mapsAndRobots) {
            distanceProduct *= computeDistanceSum(mapsAndRobot);
        }

        return distanceProduct;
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
        final Set<Point> unresolved = new HashSet<>();
        final Set<Point> visited = new HashSet<>();
        final int[][] dijkstra = new int[map.length][map[0].length];
        for (int i = 0; i < dijkstra.length; i++) {
            Arrays.fill(dijkstra[i], Integer.MAX_VALUE);
        }

        dijkstra[robot.i][robot.j] = 0;
        unresolved.add(robot);
        while (!unresolved.isEmpty()) {
            final Point point =
                    unresolved.stream().sorted(Comparator.comparingInt(p -> dijkstra[p.i][p.j])).findFirst().get();
            unresolved.remove(point);
            visited.add(point);
            final int distance = dijkstra[point.i][point.j];

            if (map[point.i][point.j] == 'S') {
                return distance;
            }

            final List<Point> neighbours =
                    neighbourPoints(map, point).stream().filter(p -> map[p.i][p.j] != '#' && !visited.contains(p))
                            .toList();
            for (final Point neighbour : neighbours) {
                dijkstra[neighbour.i][neighbour.j] = Math.min(distance + 1, dijkstra[neighbour.i][neighbour.j]);
            }
            unresolved.addAll(neighbours);
        }
        return Integer.MAX_VALUE;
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

    @AocProblemI(year = 2026, day = 10, part = 2)
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        return 0L;
    }

    private static List<Point> neighbourPoints(final char[][] board, final Point point) {
        final List<Point> retval = new ArrayList<>();
        if (point.i > 0) {
            retval.add(new Point(point.i - 1, point.j));
        }
        if (point.i < board.length - 1) {
            retval.add(new Point(point.i + 1, point.j));
        }

        if (point.j > 0) {
            retval.add(new Point(point.i, point.j - 1));
        }
        if (point.j < board[0].length - 1) {
            retval.add(new Point(point.i, point.j + 1));
        }
        return retval;
    }

    private record MapAndRobots(char[][] map, Set<Point> robots) {
    }

    private record Point(int i, int j) {
    }

}
