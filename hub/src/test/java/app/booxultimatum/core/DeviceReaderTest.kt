package app.booxultimatum.core

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeviceReaderTest {
    @Test fun theMaintainersTabletKeepsItsThreePartFirmwareLine() {
        assertEquals(
            "4.3.1",
            DeviceReader.identity(mapOf("ro.build.display.id" to "2026-10-16_17-05_4.3.1-rel_10162_eebc55a62")).firmwareVersion,
        )
    }

    @Test fun aPlainDisplayIdFallsBackToTheVendorFingerprint() {
        assertEquals(
            "4.2",
            DeviceReader.identity(
                mapOf(
                    "ro.build.display.id" to "D60_SMT_V02_2022_0309",
                    "ro.vendor.build.onyxfp" to
                        "Onyx/TabMiniC/TabMiniC:11/2026-06-03_20-04_4.2-rel_0603_095d17272b/51375:user/release-keys",
                ),
            ).firmwareVersion,
        )
    }

    @Test fun noLineInAnyBuildStringIsNoFirmware() {
        assertNull(
            DeviceReader.identity(
                mapOf(
                    "ro.build.display.id" to "D60_SMT_V02_2022_0309",
                    "ro.build.fingerprint" to "ONYX/TabBoox/TabBoox:13/TKQ1.220829.002",
                ),
            ).firmwareVersion,
        )
    }
}
