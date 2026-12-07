package com.rev.puzzles.aoc.problems.y2026;

import com.rev.puzzles.algo.dp.DynamicProgram;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.aoc.framework.AocVisualisation;
import com.rev.puzzles.framework.framework.ProblemResourceLoader;
import com.rev.puzzles.math.linalg.vec.Vec2;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartFrame;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.annotations.XYTextAnnotation;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class D07
{

    @AocProblemI(year = 2026, day = 7, part = 1, solved = "16372,16681")
    public String partOneImpl(final ProblemResourceLoader<List<String>> resourceLoader)
    {
        final String target = "SHOVEL";
        final Vec2 point = getPoint(target, resolveExpressions(resourceLoader.resources()));
        return "%s,%s".formatted((int)point.getX(), (int)point.getY());
    }

    @AocProblemI(year = 2026, day = 7, part = 2)
    public String partTwoImpl(final ProblemResourceLoader<List<String>> resourceLoader)
    {
        final String target = "X";
        final Vec2 point = getPoint(target, resolveExpressions(resourceLoader.resources()));
        return "%s,%s".formatted((int)point.getX(), (int)point.getY());
    }

    @AocVisualisation(year = 2026, day = 7, part = 2)
    public void visualise(final ProblemResourceLoader<List<String>> resourceLoader)
    {
        final Map<String, Set<SimpleExpression>> expressions = resolveExpressions(resourceLoader.resources());
        final Map<String, Vec2> points = new HashMap<>();
        expressions.forEach((key, set) -> {
            try
            {
                points.put(key, getPoint(key, expressions));
            }
            catch (final Exception e)
            {
                //can't visualise this point :(
            }
        });

        plotPoints(points);
    }

    private static void plotPoints(final Map<String, Vec2> points)
    {
        final XYSeries pointSeries = new XYSeries("points", false, true);
        for (final Map.Entry<String, Vec2> entry : points.entrySet())
        {
            pointSeries.addOrUpdate(entry.getValue().getX(), entry.getValue().getY());
        }

        final XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(pointSeries);

        final JFreeChart scatterChart = ChartFactory.createScatterPlot(
                "Resolved points",
                "X",
                "Y",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        final XYPlot plot = scatterChart.getXYPlot();
        final XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(false, true);
        renderer.setSeriesPaint(0, Color.RED);
        plot.setRenderer(renderer);

        for (final Map.Entry<String, Vec2> entry : points.entrySet())
        {
            final XYTextAnnotation annotation =
                    new XYTextAnnotation(entry.getKey(), entry.getValue().getX(), entry.getValue().getY());
            plot.addAnnotation(annotation);
        }

        final ChartFrame frame = new ChartFrame("Plot", scatterChart);
        frame.pack();
        frame.setVisible(true);
    }

    private static Vec2 getPoint(
            final String target, final Map<String, Set<SimpleExpression>> expressions)
    {

        final Map<String, Set<String>> visitedInComputation = new HashMap<>();
        final DynamicProgram<String, Vec2> dp = new DynamicProgram<>((program, s) -> {
            final Set<SimpleExpression> instructionStrings = expressions.get(s);
            final Set<String> visited = visitedInComputation.computeIfAbsent(s, k -> new HashSet<>());
            if (instructionStrings == null)
            {
                throw new RuntimeException("WAHH?");
            }

            for (final SimpleExpression expression : instructionStrings)
            {
                try
                {
                    if (expression instanceof EqualVec equalVec)
                    {
                        return new Vec2(equalVec.x, equalVec.y);
                    }
                    else if (expression instanceof Diff diff)
                    {
                        if (!visited.contains(diff.from))
                        {
                            visited.add(diff.from);
                            final Vec2 offset =
                                    new Vec2(diff.delX, diff.delY);
                            final Vec2 from = program.compute(diff.from);
                            return offset.plus(from);
                        }
                    }
                    else if (expression instanceof Between between)
                    {
                        final List<String> points = between.points.stream().toList();
                        if (!visited.contains(points.get(0)) || !visited.contains(points.get(1)))
                        {
                            visited.add(points.get(0));
                            visited.add(points.get(1));
                            final Vec2 first = program.compute(points.get(0));
                            final Vec2 second = program.compute(points.get(1));
                            return new Vec2(first).plus(second).mult(0.5);
                        }
                    }
                    else if (expression instanceof BetweenRearranged betweenRearranged)
                    {
                        if (!visited.contains(betweenRearranged.first) || !visited.contains(betweenRearranged.second))
                        {
                            visited.add(betweenRearranged.first);
                            visited.add(betweenRearranged.second);
                            final Vec2 first = new Vec2(program.compute(betweenRearranged.first));
                            final Vec2 second = new Vec2(program.compute(betweenRearranged.second));
                            return new Vec2(first).mult(2).plus(second.mult(-1));
                        }
                    }
                    else if (expression instanceof EqualVar equalVar)
                    {
                        if (!visited.contains(equalVar.rhs))
                        {
                            visited.add(equalVar.rhs);
                            return program.compute(equalVar.rhs);
                        }
                    }
                    else
                    {
                        final String formatted = "Can't parse %s, %s".formatted(s, expression);
//                        System.out.println(formatted);
                        throw new RuntimeException(formatted);
                    }
                }
                catch (final RuntimeException e)
                {
//                    System.out.printf("Can't process %s, %s%n", s, expression);
                    //can't compute this point, keep going
                }

            }
            final String formatted = "Can't parse instructions %s, %s".formatted(s, instructionStrings);
//            System.out.println(formatted);
            throw new RuntimeException(formatted);
        });

        try
        {
            return dp.compute(target);
        }
        catch (final RuntimeException e)
        {
            throw e;
        }
    }

    private static Map<String, Set<SimpleExpression>> resolveExpressions(final List<String> resources)
    {
        final Map<String, Set<SimpleExpression>> expressions = new HashMap<>();
        resources.forEach(equation -> {
            final String[] split = equation.trim().split("is");
            final String lhs = split[0].trim();
            final String instruction = split[1].trim();
            final SimpleExpression expression = SimpleExpression.parse(instruction);

            final Set<SimpleExpression> expressionsForThisVar = expressions.computeIfAbsent(lhs, k -> new HashSet<>());
            expressionsForThisVar.add(expression);
            if (expression instanceof Diff diff)
            {
                final Diff rearranged = new Diff(lhs, -diff.delX, -diff.delY);
                expressions.computeIfAbsent(diff.from, k -> new HashSet<>()).add(rearranged);
            }
            if (expression instanceof Between between)
            {
                final List<String> list = between.points.stream().toList();
                final String first = list.get(0);
                final String second = list.get(1);
                expressions.computeIfAbsent(first, k -> new HashSet<>()).add(new BetweenRearranged(lhs, second));
                expressions.computeIfAbsent(second, k -> new HashSet<>()).add(new BetweenRearranged(lhs, first));
            }
        });

        //now enrich with equal to
        final Map<SimpleExpression, Set<String>> equalTo = new HashMap<>();
        for (final Map.Entry<String, Set<SimpleExpression>> stringSetEntry : expressions.entrySet())
        {
            stringSetEntry.getValue().forEach(expression -> equalTo.computeIfAbsent(expression, k -> new HashSet<>()).add(stringSetEntry.getKey()));
        }
        equalTo.forEach(
                (expression, keys) -> {
                    final List<String> list = keys.stream().toList();
                    for (int i = 0; i < list.size(); i++)
                    {
                        for (int j = i + 1; j < list.size(); j++)
                        {
                            expressions.computeIfAbsent(list.get(i), k -> new HashSet<>()).add(new EqualVar(list.get(j)));
                            expressions.computeIfAbsent(list.get(j), k -> new HashSet<>()).add(new EqualVar(list.get(i)));
                        }
                    }
                }
        );
        return expressions;
    }

    interface SimpleExpression
    {
        static SimpleExpression parse(final String instructionString)
        {

            if (instructionString.contains("at "))
            {
                return EqualVec.parse(instructionString);
            }
            else if (instructionString.contains(" from "))
            {
                return Diff.parse(instructionString);
            }
            else if (instructionString.contains("between "))
            {
                return Between.parse(instructionString);
            }
            else
            {
                throw new RuntimeException("Can't parse %s".formatted(instructionString));
            }
        }
    }

    record Between(Set<String> points) implements SimpleExpression
    {
        static Between parse(String instructionString)
        {
            final String points = instructionString.replace("between ", "");
            final String[] split = points.split(" and ");
            return new Between(Set.of(split[0], split[1]));
        }
    }

    record BetweenRearranged(String first, String second) implements SimpleExpression
    {
    }

    record EqualVar(String rhs) implements SimpleExpression
    {
    }

    record EqualVec(long x, long y) implements SimpleExpression
    {
        static EqualVec parse(final String instructionString)
        {
            final String[] split = instructionString.replace("at ", "").split(",");
            return new EqualVec(Long.parseLong(split[0]), Long.parseLong(split[1]));
        }
    }

    record Diff(String from, long delX, long delY) implements SimpleExpression
    {
        static Diff parse(final String instructionString)
        {
            final String[] split = instructionString.split(" from ");
            final String[] offsetSplit = split[0].split(",");
            return new Diff(split[1], Long.parseLong(offsetSplit[0]), Long.parseLong(offsetSplit[1]));
        }
    }
}
