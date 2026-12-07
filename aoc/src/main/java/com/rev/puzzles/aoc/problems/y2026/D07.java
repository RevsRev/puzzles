package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.algo.dp.DynamicProgram;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.math.linalg.vec.Vec2;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class D07 {

    @AocProblemI(year = 2026, day = 7, part = 1, solved = "16372,16681")
    public String partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final String target = "SHOVEL";
        return getString(resourceLoader, target);
    }

    private static String getString(final ProblemResourceLoader<List<String>> resourceLoader,
                                    final String target) {
        final Map<String, Set<String>> unresolvedCoords = new HashMap<>();
        for (final String resource : resourceLoader.resources()) {
            final String[] split = resource.split("is");
            final String key = split[0].trim();
            final Set<String> instructions = unresolvedCoords.computeIfAbsent(key, k -> new HashSet<>());
            final String instructionString = split[1].trim();
            instructions.add(instructionString);

            if (instructionString.contains("between ")) {
                final String points = instructionString.replace("between ", "");
                final String[] betweenPoints = points.split(" and ");
                unresolvedCoords.computeIfAbsent(betweenPoints[1],
                        k -> new HashSet<>()).add("CUSTOM %s:%s".formatted(key, betweenPoints[0]));
                unresolvedCoords.computeIfAbsent(betweenPoints[0],
                        k -> new HashSet<>()).add("CUSTOM %s:%s".formatted(key, betweenPoints[1]));
            }

        }

        final Map<String, Set<String>> visitedInComputation = new HashMap<>();
        final DynamicProgram<String, Vec2> dp = new DynamicProgram<>((program, s) -> {
            final Set<String> instructionStrings = unresolvedCoords.get(s);
            final Set<String> visited = visitedInComputation.computeIfAbsent(s, k -> new HashSet<>());
            if (instructionStrings == null) {
                throw new RuntimeException("WAHH?");
            }

            for (final String instructionString : instructionStrings) {
                if (instructionString == null) {
                    continue;
                }

                if (instructionString.contains("at ")) {
                    final String[] split = instructionString.replace("at ", "").split(",");
                    return new Vec2(Double.parseDouble(split[0]), Double.parseDouble(split[1]));
                } else if (instructionString.contains(" from ")) {
                    final String[] split = instructionString.split(" from ");
                    final String[] offsetSplit = split[0].split(",");
                    if (!visited.contains(split[1])) {
                        visited.add(split[1]);
                        final Vec2 offset =
                                new Vec2(Double.parseDouble(offsetSplit[0]), Double.parseDouble(offsetSplit[1]));
                        final Vec2 from = program.compute(split[1]);
                        return offset.plus(from);
                    }
                } else if (instructionString.contains("between ")) {
                    final String points = instructionString.replace("between ", "");
                    final String[] split = points.split(" and ");
                    if (!visited.contains(split[0]) || !visited.contains(split[1])) {
                        visited.add(split[0]);
                        visited.add(split[1]);
                        final Vec2 first = program.compute(split[0]);
                        final Vec2 second = program.compute(split[1]);
                        return new Vec2(first).plus(second).mult(0.5);
                    }
                } else if (instructionString.contains("CUSTOM ")) {
                    final String custom = instructionString.replace("CUSTOM ", "");
                    final String[] split = custom.split(":");
                    final Vec2 first = new Vec2(program.compute(split[0]));
                    final Vec2 second = new Vec2(program.compute(split[1]));
                    return first.mult(2d).plus(second.mult(-1));
                } else {
                    throw new RuntimeException("Can't parse %s".formatted(s));
                }
            }
            throw new RuntimeException("Can't parse instructions %s".formatted(instructionStrings));
        });

        final Vec2 shovel = dp.compute(target);
        return "%s,%s".formatted(shovel.getX(), shovel.getY());
    }

    @AocProblemI(year = 2026, day = 7, part = 2)
    public String partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final String target = "X";
        return getString(resourceLoader, target);
    }
}
