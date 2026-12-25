package dev.minhtoan.mytestflight.update

/**
 * Keeps automatic update checks apart. The app returns to the foreground after every install,
 * rotation and permission screen, and GitHub allows only 60 anonymous requests an hour.
 */
class AutoCheckThrottle(private val minIntervalMs: Long = 60_000) {

    private var lastCheckAt: Long? = null

    fun isDue(nowMs: Long): Boolean = lastCheckAt?.let { nowMs - it >= minIntervalMs } ?: true

    fun onChecked(nowMs: Long) {
        lastCheckAt = nowMs
    }

    /** A failed check found out nothing, so the next return may try again at once. */
    fun onFailed() {
        lastCheckAt = null
    }
}
