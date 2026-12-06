package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.math.linalg.matrix.Mat2;
import com.rev.puzzles.math.linalg.vec.Vec2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public final class D06 {

    @AocProblemI(year = 2026, day = 6, part = 1, solved = "1282")
    public long partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final Map<Long, List<Long>> connections = createConnections(resourceLoader);

        final long[][] grid = parseToGrid(connections, new HashMap<>());
        return grid[grid.length / 2][grid.length / 2];
    }

    @AocProblemI(year = 2026, day = 6, part = 2, solved = "42,37")
    public String partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final Map<Long, List<Long>> connections = createConnections(resourceLoader);

        final Map<Long, Vec2> coordCapture = new HashMap<>();
        parseToGrid(connections, coordCapture);

        final List<Vec2> positions = List.of(
                coordCapture.get(1L),
                coordCapture.get(2L),
                coordCapture.get(3L)
        );

        final List<Vec2> desiredPositions = List.of(
                new Vec2(47, 30),
                new Vec2(29, 59),
                new Vec2(56, 35)
        );

        final Mat2 reflect = new Mat2(-1, 0, 0, -1);
        final Mat2 rot90 = new Mat2(0, 1, -1, 0);
        Mat2 solution = new Mat2(1, 0, 0, 1);

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 2; j++) {
                final Optional<Vec2> translation = getTranslationToSolve(solution, positions, desiredPositions);
                if (translation.isPresent()) {
                    final Vec2 coords = solution.mult(coordCapture.get(2026L)).plus(translation.get());
                    return "%s,%s".formatted((int) coords.getX(), (int) coords.getY());
                }
                solution = solution.mult(reflect);
            }
            solution = solution.mult(rot90);
        }
        throw new RuntimeException("Could not find solution!");
    }

    private static Map<Long, List<Long>> createConnections(
            final ProblemResourceLoader<List<String>> resourceLoader) {
        final Map<Long, List<Long>> connections = new HashMap<>();
        resourceLoader.resources().forEach(
                s -> {
                    final String[] split = s.trim().split("-");
                    final long aNode = Long.parseLong(split[0]);
                    final List<Long> otherNodes = Arrays.stream(split[1].split(",")).map(Long::parseLong).toList();

                    for (final Long otherNode : otherNodes) {
                        connections.computeIfAbsent(aNode, ignored -> new ArrayList<>()).add(otherNode);
                        connections.computeIfAbsent(otherNode, ignored -> new ArrayList<>()).add(aNode);
                    }
                }
        );
        return connections;
    }

    private static long[][] parseToGrid(final Map<Long, List<Long>> connections, final Map<Long, Vec2> coordCapture) {
        final int size = (int) Math.sqrt(connections.size());
        final long[][] grid = new long[size][size];
        long start =
                connections.entrySet().stream().filter(e -> e.getValue().size() == 2).findAny().map(Map.Entry::getKey)
                        .orElseThrow();
        Set<Long> allocated = new HashSet<>();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = start;
                coordCapture.put(start, new Vec2(i, j));
                allocated.add(start);
                final List<Long> nextOptions = connections.get(start);

                final int finalI = i;
                final int finalJ = j;
                final long next;
                if (i == 0) {
                    if (j == size - 1) {
                        final Stream<Long> stream = connections.get(grid[i][0]).stream()
                                .filter(l -> !allocated.contains(l))
                                .filter(l -> l != grid[finalI][1]);
                        next = stream.findAny().orElseThrow(() -> new RuntimeException(
                                "No next option for (%s,%s) in grid of size %s".formatted(finalI, finalJ, size)));
                    } else {
                        next = nextOptions.stream().filter(l -> connections.get(l).size() <= 3)
                                .filter(l -> !allocated.contains(l))
                                .findAny()
                                .orElseThrow(() -> new RuntimeException(
                                        "No next option for (%s,%s) in grid of size %s".formatted(finalI, finalJ,
                                                size)));
                    }
                } else {
                    if (j == size - 1) {
                        if (i == size - 1) {
                            continue;
                        }
                        final Stream<Long> stream = connections.get(grid[i][0]).stream()
                                .filter(l -> !allocated.contains(l))
                                .filter(l -> l != grid[finalI][1])
                                .filter(l -> l != grid[finalI - 1][0]);
                        next = stream.findAny().orElseThrow(() -> new RuntimeException(
                                "No next option for (%s,%s) in grid of size %s".formatted(finalI, finalJ, size)));
                    } else {
                        next = nextOptions.stream()
                                .filter(l -> connections.get(l).contains(grid[finalI - 1][finalJ + 1]))
                                .filter(l -> !allocated.contains(l))
                                .findAny()
                                .orElseThrow(() -> new RuntimeException(
                                        "No next option for (%s,%s) in grid of size %s".formatted(finalI, finalJ,
                                                size)));
                    }
                }
                start = next;
            }
        }
        return grid;
    }

    private static Optional<Vec2> getTranslationToSolve(
            final Mat2 solution,
            final List<Vec2> positions,
            final List<Vec2> desiredPositions) {
        final Vec2 requiredTranslation =
                new Vec2(desiredPositions.get(0)).plus(solution.mult(positions.get(0)).mult(-1));
        boolean translationWorks = true;
        for (int posIndex = 1; posIndex < positions.size(); posIndex++) {
            final Vec2 otherRequiredTranslation =
                    new Vec2(desiredPositions.get(posIndex)).plus(solution.mult(positions.get(posIndex)).mult(-1));
            if (!requiredTranslation.equals(otherRequiredTranslation)) {
                translationWorks = false;
                break;
            }
        }
        if (translationWorks) {
            return Optional.of(requiredTranslation);
        }
        return Optional.empty();
    }
}
