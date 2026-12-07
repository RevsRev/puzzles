package com.rev.puzzles.math.ntheory.eq;

import java.util.List;
import java.util.Map;

import com.rev.puzzles.math.ntheory.eq.LinearSimultaneousEquationSolver.Equation;
import com.rev.puzzles.math.ntheory.eq.LinearSimultaneousEquationSolver.Expression;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LinearSimultaneousEquationSolverTest
{

    @Test
    public void shouldSolveTrivialEqualities()
    {
        final LinearSimultaneousEquationSolver solver = LinearSimultaneousEquationSolver.create(List.of(
                Equation.create(new Expression(Map.of("x", 1d), 0d), new Expression(Map.of(), 2d)),
                Equation.create(new Expression(Map.of("y", 3d), 0d), new Expression(Map.of(), 3d)),
                Equation.create(new Expression(Map.of("z", 5d), 10d), new Expression(Map.of(), 20d))
        ));

        solver.solve();
        assertToPrecision(2d, solver.solution("x"));
        assertToPrecision(1d, solver.solution("y"));
        assertToPrecision(2d, solver.solution("z"));
    }

    @Test
    public void shouldSolveSimpleSimultaneousEquation()
    {
        final LinearSimultaneousEquationSolver solver = LinearSimultaneousEquationSolver.create(List.of(
                Equation.create(new Expression(Map.of("x", 3d, "y", 1d), 0d), new Expression(Map.of(), 10d)),
                Equation.create(new Expression(Map.of("x", 1d, "y", 1d), 0d), new Expression(Map.of(), 4d))
        ));

        solver.solve();
        assertToPrecision(3d, solver.solution("x"));
        assertToPrecision(1d, solver.solution("y"));
    }

    @Test
    public void shouldRearrangeToSolveSimpleSimultaneousEquation()
    {
        final LinearSimultaneousEquationSolver solver = LinearSimultaneousEquationSolver.create(List.of(
                Equation.create(new Expression(Map.of("x", 4d, "y", 3d), 2d), new Expression(Map.of("x", 1d, "y", 2d), 12d)),
                Equation.create(new Expression(Map.of("x", 2d, "y", 7d), -2d), new Expression(Map.of("x", 1d, "y", 6d), 2d))
        ));

        solver.solve();
        assertToPrecision(3d, solver.solution("x"));
        assertToPrecision(1d, solver.solution("y"));
    }

    private static void assertToPrecision(final double expected, final double actual)
    {
        final double epsilon = 0.0000001;
        Assertions.assertTrue(Math.abs(expected - actual) < epsilon, "%s not equal to %s".formatted(expected, actual));
    }

}
