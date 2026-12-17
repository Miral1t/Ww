package com.example

import com.example.widget.CountdownCalculator
import com.example.widget.TargetPreset
import com.example.widget.TrackThemePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountdownCalculatorTest {
    @Test
    fun `start timestamp yields zero progress`() {
        val snapshot = CountdownCalculator.compute(
            nowMs = CountdownCalculator.startMs,
            targetPreset = TargetPreset.PARTY_2026,
            trackTheme = TrackThemePreset.JAGER_CLASSIC,
        )
        assertEquals(0, snapshot.percentInt)
        assertFalse(snapshot.isFinished)
    }

    @Test
    fun `midpoint timestamp yields 50 percent progress`() {
        val targetMs = CountdownCalculator.targetMsFor(TargetPreset.PARTY_2026)
        val midpoint = (CountdownCalculator.startMs + targetMs) / 2L
        val snapshot = CountdownCalculator.compute(nowMs = midpoint)
        assertEquals(50, snapshot.percentInt)
        assertTrue(snapshot.milestones[2].reached)
        assertFalse(snapshot.milestones[3].reached)
    }

    @Test
    fun `target timestamp yields 100 percent and finished state`() {
        val targetMs = CountdownCalculator.targetMsFor(TargetPreset.PARTY_2026)
        val snapshot = CountdownCalculator.compute(nowMs = targetMs + 60_000L)
        assertEquals(100, snapshot.percentInt)
        assertTrue(snapshot.isFinished)
        assertEquals(0L, snapshot.days)
        assertEquals(0L, snapshot.hours)
        assertEquals(0L, snapshot.minutes)
    }
}
