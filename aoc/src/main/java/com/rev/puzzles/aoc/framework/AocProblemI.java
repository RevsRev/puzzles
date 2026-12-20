package com.rev.puzzles.aoc.framework;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface AocProblemI {
    int year();

    int day();

    int part();

    String solved() default "";

    //Used to skip longer problems in unit tests
    boolean longRunning() default false;
}
