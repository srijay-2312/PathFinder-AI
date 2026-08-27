package com.pathfinder.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CompletionPolicyTest {
    @Test void appliesConfiguredWeights(){assertEquals(80,CompletionPolicy.score(100,100,50,50));}
    @Test void returnsFullMastery(){assertEquals(100,CompletionPolicy.score(100,100,100,100));}
    @Test void zeroEvidenceMeansZeroMastery(){assertEquals(0,CompletionPolicy.score(0,0,0,0));}
}
