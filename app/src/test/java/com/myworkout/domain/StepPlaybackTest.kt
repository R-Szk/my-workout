package com.myworkout.domain

import org.junit.Assert.*
import org.junit.Test

class StepPlaybackTest {
    @Test
    fun imagesPlayForwardThenBackwardWithoutRepeatingEndpoints() {
        assertEquals(listOf(0, 1, 2, 1, 0, 1, 2, 1, 0), (0L..8L).map(StepPlayback::frameAt))
    }

    @Test
    fun eachFrameHasAOneSecondInterval() {
        assertEquals(1000L, StepPlayback.INTERVAL_MILLIS)
    }
}
