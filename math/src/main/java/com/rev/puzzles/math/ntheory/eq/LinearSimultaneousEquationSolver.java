package com.rev.puzzles.math.ntheory.eq;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LinearSimultaneousEquationSolver
{

    private final Map<String, Integer> variablesIndex;
    private final double[][] matrix;
    private final Map<Integer, Double> solutions = new HashMap<>();

    LinearSimultaneousEquationSolver(final Map<String, Integer> variablesIndex, final double[][] matrix)
    {
        this.variablesIndex = variablesIndex;
        this.matrix = matrix;
    }

    public void solve() {
        final Set<Integer> resolvedColumns = new HashSet<>();
        //reduce
        for (int i = 0; i < matrix.length; i++)
        {
            int column = -1;
            double value = 0;
            for (int j = 0; j < variablesIndex.size(); j++)
            {
                if (!resolvedColumns.contains(j) && matrix[i][j] != 0)
                {
                    resolvedColumns.add(j);
                    column = j;
                    final double nonNormalisedValue = matrix[i][j];
                    for (int p = 0; p < matrix[i].length; p++)
                    {
                        matrix[i][p] = matrix[i][p] / nonNormalisedValue; //so our coefficient is 1
                    }

                    value = matrix[i][j]; //1
                    break;
                }
            }

            if (column == -1)
            {
                throw new RuntimeException("No solution found");
            }

            for (int k = i + 1; k < matrix.length; k++)
            {
                final double multiplier = matrix[k][column] / value;
                if (multiplier != 0)
                {
                    for (int j = 0; j < matrix[k].length; j++)
                    {
                        matrix[k][j] = matrix[k][j] - multiplier * matrix[i][j];
                    }
                }
            }
        }

        //walk back
        final Map<Integer, Double> solutions = new HashMap<>();
        for (int i = matrix.length - 1; i >= 0; i--)
        {
            final List<Integer> unresolvedColumns = new ArrayList<>();
            double resolvedSum = matrix[i][matrix[i].length - 1]; //the constant term
            for (int j = 0; j < variablesIndex.size(); j++)
            {
                if (matrix[i][j] != 0)
                {
                    if (solutions.containsKey(j))
                    {
                        resolvedSum += matrix[i][j] * solutions.get(j);
                    }
                    else {
                        unresolvedColumns.add(j);
                    }
                }
            }

            if (!unresolvedColumns.isEmpty())
            {
                final double answer = -1 * resolvedSum / unresolvedColumns.size();
                unresolvedColumns.forEach(k -> solutions.put(k, answer)); //if overdetermined, arbitrarily split?
            }
        }

        this.solutions.putAll(solutions);
    }

    public static LinearSimultaneousEquationSolver create(final List<Equation> equations)
    {
        final List<String> variables = equations.stream()
                .map(Equation::lhs)
                .map(Expression::variablesAndCoefficients)
                .map(Map::keySet)
                .flatMap(Collection::stream)
                .distinct()
                .toList();

        final Map<String, Integer> variablesIndex = new HashMap<>();
        for (int i = 0; i < variables.size(); i++)
        {
            variablesIndex.put(variables.get(i), i);
        }

        final double[][] matrix = new double[equations.size()][variables.size() + 1]; //last column is constants

        for (int i = 0; i < equations.size(); i++)
        {
            final Equation equation = equations.get(i);
            final int equationIndex = i;
            equation.lhs().variablesAndCoefficients().forEach(
                    (variable, coefficient) -> {
                        final Integer index = variablesIndex.get(variable);
                        matrix[equationIndex][index] = coefficient;
                    }
            );
            matrix[equationIndex][variablesIndex.size()] = equation.lhs().constant();
        }

        return new LinearSimultaneousEquationSolver(variablesIndex, matrix);
    }

    public double solution(final String variable)
    {
        final Integer index = variablesIndex.get(variable);
        if (index == null)
        {
            throw new IllegalArgumentException("Variable " + variable + " not found");
        }

        return solutions.get(index);
    }

    public record Expression(Map<String, Double> variablesAndCoefficients, Double constant)
    {
    }

    public record Equation(Expression lhs)
    {
        public static Equation create(final Expression lhs, final Expression rhs)
        {
            final Map<String, Double> lhsVariables = new HashMap<>(lhs.variablesAndCoefficients);
            rhs.variablesAndCoefficients.forEach(
                    (k, v) -> {
                        lhsVariables.computeIfAbsent(k, ignored -> 0d);
                        lhsVariables.compute(k, (k1, v1) -> v1 - rhs.variablesAndCoefficients.get(k1));
                    }
            );
            return new Equation(new Expression(lhsVariables, lhs.constant - rhs.constant));
        }
    }

}
