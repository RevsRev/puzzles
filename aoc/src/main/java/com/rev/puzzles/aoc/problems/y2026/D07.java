package com.rev.puzzles.aoc.problems.y2026;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.math.ntheory.eq.LinearSimultaneousEquationSolver;
import com.rev.puzzles.math.ntheory.eq.LinearSimultaneousEquationSolver.Equation;
import com.rev.puzzles.math.ntheory.eq.LinearSimultaneousEquationSolver.Expression;

public final class D07 {

    @AocProblemI(year = 2026, day = 7, part = 1, solved = "16372,16681")
    public String partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final String target = "SHOVEL";
        final int x = (int) solveSimultaneousEquations(target, 0, resourceLoader.resources());
        final int y = (int) solveSimultaneousEquations(target, 1, resourceLoader.resources());
        return "%s,%s".formatted(x, y);
    }

    @AocProblemI(year = 2026, day = 7, part = 2, solved = "17808,14704")
    public String partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader) {
        final String target = "X";
        final int x = (int) solveSimultaneousEquations(target, 0, resourceLoader.resources());
        final int y = (int) solveSimultaneousEquations(target, 1, resourceLoader.resources());
        return "%s,%s".formatted(x, y);
    }

    public double solveSimultaneousEquations(final String target, final int indexToSolveFor,
                                             final List<String> resources) {
        final List<Equation> equations = getEquations(indexToSolveFor, resources);
        final LinearSimultaneousEquationSolver solver = LinearSimultaneousEquationSolver.create(equations);
        solver.solve();
        return solver.solution(target);
    }

    private static List<Equation> getEquations(final int indexToSolveFor, final List<String> resources) {
        final List<Equation> equations = new ArrayList<>();
        resources.forEach(s -> {
            final String[] split = s.trim().split("is");
            final String variableName = split[0].trim();
            final String instructionString = split[1].trim();

            if (instructionString.contains("at ")) {
                final String[] coords = instructionString.replace("at ", "").split(",");
                equations.add(Equation.create(new Expression(Map.of(variableName, 1d), 0d),
                        new Expression(Map.of(), Double.parseDouble(coords[indexToSolveFor]))));
            } else if (instructionString.contains(" from ")) {
                final String[] split1 = instructionString.split(" from ");
                final String[] coords = split1[0].split(",");
                equations.add(Equation.create(new Expression(Map.of(variableName, 1d), 0d),
                        new Expression(Map.of(split1[1], 1d), Double.parseDouble(coords[indexToSolveFor]))));
            } else if (instructionString.contains("between ")) {
                final String points = instructionString.replace("between ", "");
                final String[] variables = points.split(" and ");
                equations.add(Equation.create(new Expression(Map.of(variableName, 1d), 0d),
                        new Expression(Map.of(variables[0], 0.5d, variables[1], 0.5d), 0d)));
            } else {
                throw new RuntimeException("Can't parse %s".formatted(instructionString));
            }

        });
        return equations;
    }
}
