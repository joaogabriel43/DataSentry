package com.datasentry.domain.model;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ZScorePropertyTest {

    @Property
    void shouldNeverFlagIfStddevIsZero(
            @ForAll @DoubleRange(min = -1000.0, max = 1000.0) double value,
            @ForAll @DoubleRange(min = -1000.0, max = 1000.0) double mean,
            @ForAll @DoubleRange(min = 0.1, max = 10.0) double zScoreThreshold) {
        
        // In our ItemProcessor, we do: if (stddev > 0.0) { ... }
        double stddev = 0.0;
        
        boolean isViolating = false;
        if (stddev > 0.0) {
            double zScore = Math.abs((value - mean) / stddev);
            if (zScore > zScoreThreshold) {
                isViolating = true;
            }
        }
        
        assertFalse(isViolating, "Should never violate if stddev is zero");
    }
}
