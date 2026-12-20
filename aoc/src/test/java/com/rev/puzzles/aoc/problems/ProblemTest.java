package com.rev.puzzles.aoc.problems;

import com.rev.puzzles.aoc.framework.AocCoordinate;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.aoc.framework.AocResourceLoader;
import com.rev.puzzles.aoc.framework.TestExecutionListener;
import com.rev.puzzles.framework.framework.ProblemExecutor;
import com.rev.puzzles.framework.framework.impl.AnnotationProblemLoader;
import com.rev.puzzles.framework.framework.impl.DefaultExecutor;
import com.rev.puzzles.framework.framework.impl.DefaultProblemEngine;
import com.rev.puzzles.framework.framework.problem.ProblemResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.MultipleFailuresError;

import java.util.ArrayList;
import java.util.List;

public final class ProblemTest {

    private static final String AOC_PROBLEMS_PACKAGE = "com.rev.puzzles.aoc.problems";

    private static final TestExecutionListener<AocCoordinate> EXECUTION_LISTENER = new TestExecutionListener<>();
    private static final AocResourceLoader RESOURCE_LOADER = new AocResourceLoader();
    private static final AnnotationProblemLoader<AocProblemI, AocCoordinate> PROBLEM_LOADER =
            new AnnotationProblemLoader<>(
                    AOC_PROBLEMS_PACKAGE,
                    AocProblemI.class,
                    problemI -> new AocCoordinate(problemI.year(), problemI.day(), problemI.part()),
                    problemI -> !problemI.solved().isBlank() && !problemI.longRunning()
            );
    private static final ProblemExecutor<AocCoordinate> PROBLEM_EXECUTOR = DefaultExecutor.create(EXECUTION_LISTENER,
            RESOURCE_LOADER);
    private static final List<AocCoordinate> SOLVED_PROBLEMS =
            PROBLEM_LOADER.loadProblemsInRange(null, null).keySet().stream().toList();

    @ParameterizedTest
    @MethodSource("solvedProblems")
    public void verifyProblem(final AocCoordinate coordinate) {
        final DefaultProblemEngine<AocCoordinate> engine =
                new DefaultProblemEngine<>(PROBLEM_LOADER, PROBLEM_EXECUTOR, coordinate, coordinate);

        engine.run();

        final List<Throwable> errors = new ArrayList<>();

        final ProblemResult<AocCoordinate, ?> result = EXECUTION_LISTENER.getResult(coordinate);


        final AocProblemI annotation = PROBLEM_LOADER.getAnnotation(result.getCoordinate())
                .orElseThrow(() -> new RuntimeException(
                        "Got a result for a problem (%s) we didn't load?!".formatted(result.getCoordinate())));
        result.getProblemResult().ifPresentOrElse(
                solution -> {
                    if (!solution.toString().equals(annotation.solved())) {
                        errors.add(new AssertionFailedError(
                                "AOC problem %s did not give correct result. Expected '%s' but was '%s".formatted(
                                        result.getCoordinate(),
                                        annotation.solved(),
                                        solution
                                )));
                    }
                },
                () -> errors.add(result.getError()
                        .orElseThrow(() -> new RuntimeException(
                                "Problem (%s) failed but there was no error?!".formatted(result.getCoordinate()))))
        );

        if (!errors.isEmpty()) {
            throw new MultipleFailuresError("Test failed", errors);
        }
    }

    public static List<AocCoordinate> solvedProblems() {
        return SOLVED_PROBLEMS;
    }
}
