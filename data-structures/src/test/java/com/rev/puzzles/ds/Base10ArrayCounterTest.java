package com.rev.puzzles.ds;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class Base10ArrayCounterTest {

    @Test
    void shouldIncrementTo10() {
        final Base10ArrayCounter arrayCounter = new Base10ArrayCounter();
        for (int i = 0; i < 10; i++) {
            arrayCounter.increment();
        }
        Assertions.assertEquals("10", arrayCounter.toString());
    }

    @Test
    void shouldIncrementTo1234() {
        final Base10ArrayCounter arrayCounter = new Base10ArrayCounter();
        for (int i = 0; i < 1234; i++) {
            arrayCounter.increment();
        }
        Assertions.assertEquals("1234", arrayCounter.toString());
    }
}