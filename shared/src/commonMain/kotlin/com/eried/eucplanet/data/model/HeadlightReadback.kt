package com.eried.eucplanet.data.model

enum class HeadlightMode { OFF, LOW, MEDIUM, HIGH }

/** A measured level. Null level means supported but unknown; null readback means unsupported. */
data class HeadlightReadback(val level: HeadlightMode? = null, val receivedAtNanos: Long = 0L) {
    fun freshLevel(nowNanos: Long, maxAgeMs: Int): HeadlightMode? =
        level.takeIf { nowNanos - receivedAtNanos in 0..maxAgeMs.toLong() * 1_000_000L }
}
