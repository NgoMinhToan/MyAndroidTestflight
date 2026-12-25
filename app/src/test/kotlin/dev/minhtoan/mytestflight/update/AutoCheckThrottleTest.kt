package dev.minhtoan.mytestflight.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoCheckThrottleTest {

    private val throttle = AutoCheckThrottle(minIntervalMs = 1_000)

    @Test
    fun `the first check is always due`() {
        assertTrue(throttle.isDue(nowMs = 0))
    }

    @Test
    fun `returning soon after a check waits, returning later checks again`() {
        throttle.onChecked(nowMs = 5_000)
        assertFalse(throttle.isDue(nowMs = 5_999))
        assertTrue(throttle.isDue(nowMs = 6_000))
    }

    @Test
    fun `a failed check may be repeated at once`() {
        throttle.onChecked(nowMs = 5_000)
        throttle.onFailed()
        assertTrue(throttle.isDue(nowMs = 5_001))
    }
}
