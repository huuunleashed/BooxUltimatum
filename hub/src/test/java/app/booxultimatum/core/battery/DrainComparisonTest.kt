package app.booxultimatum.core.battery

import app.booxultimatum.core.BatterySnapshot
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DrainComparisonTest {
    private val hour = 3_600_000L
    private val sample = BatteryRows.parse(sequenceOf("0,tick,50,1850,4000,25,0,0,0,0")).single()

    private fun segment(start: Long, end: Long, kind: EpisodeKind, mah: Double?) =
        Segment(sample.copy(epoch = start), sample.copy(epoch = end), kind, mah, 0.0)

    @Test fun splitsChargeAndTimeAtBothEdgesAndTheSharedBoundary() {
        val c = DrainComparison.from(listOf(
            segment(-hour, 3 * hour, EpisodeKind.InUse, 400.0),
            segment(3 * hour, 5 * hour, EpisodeKind.Asleep, 10.0),
        ), 4 * hour, 2 * hour)
        assertEquals(DrainSample(2 * hour, 200.0), c.previous.inUse)
        assertEquals(100.0, c.recent.inUse.averageMa)
        assertEquals(5.0, c.recent.asleep.averageMa)
        assertNull(c.previous.asleep.averageMa)
    }

    @Test fun weightsByTimeAndIncludesStuckDisplayInWhatSleepCost() {
        val c = DrainComparison.from(listOf(
            segment(0, hour, EpisodeKind.Charging, 300.0),
            segment(hour, 2 * hour, EpisodeKind.Off, 500.0),
            segment(2 * hour, 5 * hour, EpisodeKind.Asleep, 15.0),
            segment(5 * hour, 6 * hour, EpisodeKind.DisplayOn, 105.0),
        ), 6 * hour, 6 * hour)
        assertEquals(30.0, c.recent.asleep.averageMa)
        assertEquals(4 * hour, c.recent.asleep.durationMs)
        assertNull(c.recent.inUse.averageMa)
    }

    @Test fun missingOrBriefReadingsAreNotReportedAsZeroDrain() {
        val c = DrainComparison.from(listOf(
            segment(0, hour, EpisodeKind.Asleep, null),
            segment(hour, hour, EpisodeKind.InUse, 2.0),
            segment(hour, 2 * hour, EpisodeKind.InUse, Double.NaN),
            segment(2 * hour, 3 * hour - 1, EpisodeKind.Asleep, 0.0),
        ), 3 * hour, 3 * hour)
        assertNull(c.recent.asleep.averageMa)
        assertNull(c.recent.inUse.averageMa)
        assertEquals(0.0, DrainSample(hour, 0.0).averageMa)
    }

    @Test fun anActualReadingCanMatchTheFallbackExactly() {
        assertNull(Timelines.learnedCapacity(emptyList()))
        assertNull(Timelines.learnedCapacity(listOf(sample.copy(level = 49))))
        assertEquals(3700.0, Timelines.learnedCapacity(listOf(sample)))
    }

    @Test fun optionalCapacityExtrasUseMicroampHoursAndRejectMissingValues() {
        assertEquals(3717.0, BatterySnapshot.capacityMah(3717000))
        assertEquals(3700.0, BatterySnapshot.capacityMah(3700000))
        listOf(null, 0, -1, Int.MAX_VALUE).forEach { assertNull(BatterySnapshot.capacityMah(it)) }
    }
}
