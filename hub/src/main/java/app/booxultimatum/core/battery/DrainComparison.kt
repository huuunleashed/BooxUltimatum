package app.booxultimatum.core.battery

/** A time-weighted drain, with the actual unplugged time that supports it. */
data class DrainSample(val durationMs: Long, val mah: Double) {
    val averageMa: Double? get() = if (durationMs >= 3_600_000L) mah * 3_600_000 / durationMs else null
}

data class DrainPeriod(val inUse: DrainSample, val asleep: DrainSample)

data class DrainComparison(val previous: DrainPeriod, val recent: DrainPeriod) {
    companion object {
        /** Split each measured segment at the window edges. A stuck display still costs charge during sleep. */
        fun from(segments: List<Segment>, nowMs: Long, windowMs: Long): DrainComparison {
            fun period(end: Long): DrainPeriod {
                var useMs = 0L
                var sleepMs = 0L
                var useMah = 0.0
                var sleepMah = 0.0
                for (s in segments) {
                    val charge = s.mah?.takeIf { it.isFinite() && it >= 0 } ?: continue
                    val ms = minOf(end, s.endMs) - maxOf(end - windowMs, s.startMs)
                    if (ms <= 0) continue
                    val part = charge * ms / (s.endMs - s.startMs)
                    when (s.kind) {
                        EpisodeKind.InUse -> { useMs += ms; useMah += part }
                        EpisodeKind.Asleep, EpisodeKind.DisplayOn -> { sleepMs += ms; sleepMah += part }
                        EpisodeKind.Charging, EpisodeKind.Off -> Unit
                    }
                }
                return DrainPeriod(DrainSample(useMs, useMah), DrainSample(sleepMs, sleepMah))
            }
            return DrainComparison(period(nowMs - windowMs), period(nowMs))
        }
    }
}
