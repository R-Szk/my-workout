package com.myworkout.domain

object StepPlayback {
    const val INTERVAL_MILLIS = 1000L
    private val frames = intArrayOf(0, 1, 2, 1)

    fun frameAt(tick: Long): Int {
        require(tick >= 0)
        return frames[(tick % frames.size).toInt()]
    }
}
