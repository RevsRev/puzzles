package com.rev.puzzles.aoc.problems;

import com.rev.puzzles.aoc.framework.AocCoordinate;
import com.rev.puzzles.aoc.framework.AocProblemI;
import com.rev.puzzles.aoc.framework.AocResourceLoader;
import com.rev.puzzles.aoc.framework.TestExecutionListener;
import com.rev.puzzles.framework.framework.ProblemExecutor;
import com.rev.puzzles.framework.framework.impl.AnnotationProblemLoader;
import com.rev.puzzles.framework.framework.impl.DefaultExecutor;
import com.rev.puzzles.framework.framework.impl.DefaultProblemEngine;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;
import org.opentest4j.MultipleFailuresError;

import java.util.ArrayList;
import java.util.List;

public final class ProblemTest {

    private static final String AOC_PROBLEMS_PACKAGE = "com.rev.puzzles.aoc.problems";

    @Test
    public void verify()
    {
        final TestExecutionListener<AocCoordinate> executorListener = new TestExecutionListener<>();
        final AocResourceLoader resourceLoader = new AocResourceLoader();
        final AnnotationProblemLoader<AocProblemI, AocCoordinate> problemLoader =
                new AnnotationProblemLoader<>(
                        AOC_PROBLEMS_PACKAGE,
                        AocProblemI.class,
                        problemI -> new AocCoordinate(problemI.year(), problemI.day(), problemI.part()),
                        problemI -> !problemI.solved().isBlank()
                );

        final ProblemExecutor<AocCoordinate> problemExecutor = DefaultExecutor.create(executorListener, resourceLoader);

        final DefaultProblemEngine<AocCoordinate> engine =
                new DefaultProblemEngine<>(problemLoader, problemExecutor, null, null);

        engine.run();

        final List<Throwable> errors = new ArrayList<>();

        executorListener.getResults().forEach(result -> {
            final AocProblemI annotation = problemLoader.getAnnotation(result.getCoordinate())
                    .orElseThrow(() -> new RuntimeException("Got a result for a problem (%s) we didn't load?!".formatted(result.getCoordinate())));
            result.getProblemResult().ifPresentOrElse(
                    solution -> {
                        if (!solution.toString().equals(annotation.solved())) {
                            errors.add(new AssertionFailedError("AOC problem %s did not give correct result. Expected '%s' but was '%s".formatted(
                                    result.getCoordinate(),
                                    annotation.solved(),
                                    solution
                            )));
                        }
                    },
                    () -> errors.add(result.getError()
                            .orElseThrow(() -> new RuntimeException("Problem (%s) failed but there was no error?!".formatted(result.getCoordinate()))))
            );
        });

        if (!errors.isEmpty()) {
            throw new MultipleFailuresError("Test failed", errors);
        }
    }
}
