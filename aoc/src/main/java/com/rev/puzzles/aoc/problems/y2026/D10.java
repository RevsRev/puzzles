package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.algo.graph.Dijkstra;
import com.rev.puzzles.algo.graph.Point;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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

    @AocProblemI(year = 2026, day = 10, part = 2)
    public long partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        return 0L;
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
        final Dijkstra.DijkstraResult<Point> dijkstra =
                Dijkstra.doDijkstra(map, robot, Optional.of(p -> map[(int) p.i()][(int) p.j()] == 'S'));

        final Point furthest = dijkstra.furthestPoint().vertx();
        if (map[(int) furthest.i()][(int) furthest.j()] == 'S') {
            return (int) dijkstra.furthestPoint().distance();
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
