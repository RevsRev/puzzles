package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.algo.graph.AStar;
import com.rev.puzzles.algo.graph.Dijkstra;
import com.rev.puzzles.algo.graph.Dijkstra.DijkstraResult;
import com.rev.puzzles.algo.graph.VertxAndDistance;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.parse.LoaderUtils;

import java.util.ArrayList;
import java.util.Arrays;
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

        final int[] start = mapsAndRobot.robots();
        final int[] finishingPoints = findElements(mapsAndRobot.map, 'S');

        final Map<Integer, DijkstraResult<Integer>> finishingDijkstraResults = new HashMap<>();
        for (final int finishingPoint : finishingPoints) {
            final DijkstraResult<Integer> dijkstra =
                    Dijkstra.doDijkstra(
                            finishingPoint,
                            Optional.empty(),
                            pos -> getNeighbours(mapsAndRobot.map, pos)
                    );

            finishingDijkstraResults.put(finishingPoint, dijkstra);
        }

        final int[] target = new int[finishingPoints.length];
        for (int i = 0; i < start.length; i++) {
            for (int j = 0; j < start.length; j++) {
                final long distance = finishingDijkstraResults.get(finishingPoints[j]).dijkstra()
                        .getOrDefault(start[i], Long.MAX_VALUE);
                if (distance != Long.MAX_VALUE) {
                    target[i] = finishingPoints[j];
                    break;
                }
            }
        }

        final List<RobotState> route = AStar.aStar(
                new RobotState(start),
                new RobotState(target),
                points -> computeFurthestRobot(finishingDijkstraResults, target, points),
                points -> getNeighbourMovesForAllRobots(mapsAndRobot.map, points)
        );
        return route.size() - 1;
    }

    private Set<VertxAndDistance<RobotState>> getNeighbourMovesForAllRobots(
            final char[][] map,
            final RobotState robotState) {

        final int[] points = robotState.positions;
        final int rowSize = map[0].length;

        final int[] up = new int[points.length];
        final int[] right = new int[points.length];
        final int[] down = new int[points.length];
        final int[] left = new int[points.length];
        for (int k = 0; k < points.length; k++) {
            final int i = points[k] / rowSize;
            final int j = points[k] % rowSize;

            if (i == 0 || charAt(map, (i - 1) * rowSize + j) == '#') {
                up[k] = points[k];
            } else {
                up[k] = (i - 1) * rowSize + j;
            }

            if (i == map.length - 1 || charAt(map, (i + 1) * rowSize + j) == '#') {
                down[k] = points[k];
            } else {
                down[k] = (i + 1) * rowSize + j;
            }

            if (j == 0 || charAt(map, i * rowSize + j - 1) == '#') {
                left[k] = points[k];
            } else {
                left[k] = i * rowSize + j - 1;
            }

            if (j == rowSize - 1 || charAt(map, i * rowSize + j + 1) == '#') {
                right[k] = points[k];
            } else {
                right[k] = i * rowSize + j + 1;
            }
        }

        return Stream.of(up, right, left, down)
                .distinct()
                .map(p -> new VertxAndDistance<>(new RobotState(p), 1))
                .collect(Collectors.toSet());
    }

    private static long computeFurthestRobot(
            final Map<Integer, DijkstraResult<Integer>> dijkstraByTarget,
            final int[] target,
            final RobotState state) {
        long worst = 0;
        final int[] positions = state.positions();
        for (int k = 0; k < positions.length; k++) {
            final long d = dijkstraByTarget.get(target[k]).dijkstra()
                    .getOrDefault(positions[k], Long.MAX_VALUE / 4);
            worst = Math.max(worst, d);
        }
        return worst;
    }

    private long computeDistanceSum(final MapAndRobots mapsAndRobot) {
        long distanceSum = 0;
        for (int robotIdx = 0; robotIdx < mapsAndRobot.robots.length; robotIdx += 1) {
            final long distance = findShortestDistanceToShelter(mapsAndRobot.map, mapsAndRobot.robots[robotIdx]);
            distanceSum += distance;
        }
        return distanceSum;
    }

    private int findShortestDistanceToShelter(final char[][] map, final int robotPosition) {
        final DijkstraResult<Integer> dijkstra =
                Dijkstra.doDijkstra(
                        robotPosition,
                        Optional.of(r -> charAt(map, r) == 'S'),
                        pos -> getNeighbours(map, pos)
                );

        final int furthest = dijkstra.furthestPoint().vertx();
        if (charAt(map, furthest) == 'S') {
            return (int) dijkstra.furthestPoint().distance();
        }

        return Integer.MAX_VALUE;
    }

    private Set<VertxAndDistance<Integer>> getNeighbours(final char[][] map, final Integer pos) {
        final int rowSize = map[0].length;
        final int i = pos / rowSize;
        final int j = pos % rowSize;

        Set<VertxAndDistance<Integer>> neighbours = new HashSet<>();
        if (i != 0 && map[i - 1][j] != '#') {
            neighbours.add(new VertxAndDistance<>((i - 1) * rowSize + j, 1));
        }
        if (j != 0 && map[i][j - 1] != '#') {
            neighbours.add(new VertxAndDistance<>(i * rowSize + j - 1, 1));
        }
        if (i != map.length - 1 && map[i + 1][j] != '#') {
            neighbours.add(new VertxAndDistance<>((i + 1) * rowSize + j, 1));
        }
        if (j != rowSize - 1 && map[i][j + 1] != '#') {
            neighbours.add(new VertxAndDistance<>(i * rowSize + j + 1, 1));
        }
        return neighbours;
    }

    private static char charAt(final char[][] map, final int position) {
        final int i = position / map[0].length;
        final int j = position % map[0].length;
        return map[i][j];
    }

    private static int[] findElements(final char[][] map, final char target) {
        final Set<Integer> found = new HashSet<>();
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                if (map[i][j] == target) {
                    found.add(i * map[0].length + j);
                }
            }
        }
        return found.stream().mapToInt(Integer::intValue).toArray();
    }

    private static MapAndRobots getMapAndRobots(final List<String> map) {
        final char[][] chars = LoaderUtils.linesToCharMatrix(map);
        final List<Integer> robots = new ArrayList<>();
        for (int i = 0; i < chars.length; i++) {
            for (int j = 0; j < chars[0].length; j++) {
                if (chars[i][j] == '@') {
                    robots.add(i * chars[0].length + j);
                    chars[i][j] = '.';
                }
            }
        }
        return new MapAndRobots(chars, robots.stream().mapToInt(Integer::intValue).toArray());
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

    private record MapAndRobots(char[][] map, int[] robots) {
    }

    public record RobotState(int[] positions) {
        @Override
        public boolean equals(final Object o) {
            return o instanceof RobotState(int[] positions1) && Arrays.equals(positions, positions1);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(positions);
        }
    }
}
