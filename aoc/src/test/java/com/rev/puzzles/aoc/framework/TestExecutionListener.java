package com.rev.puzzles.aoc.framework;

import com.rev.puzzles.framework.framework.ExecutorListener;
import com.rev.puzzles.framework.framework.problem.ProblemCoordinate;
import com.rev.puzzles.framework.framework.problem.ProblemResult;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public final class TestExecutionListener<C extends ProblemCoordinate<C>> implements ExecutorListener<C> {

    private final Map<C, ProblemResult<C, ?>> results = new HashMap<>();

    @Override
    public void executorStarted() {
        //do nothing
    }

    @Override
    public void problemSolved(final ProblemResult<C, ?> result) {
        results.put(result.getCoordinate(), result);
    }

    @Override
    public void executorStopped() {
        //do nothing
    }

    @Override
    public void problemStarted(final C coordinate) {

    }

    public ProblemResult<C, ?> getResult(final C coordinate) {
        return results.get(coordinate);
    }
}
