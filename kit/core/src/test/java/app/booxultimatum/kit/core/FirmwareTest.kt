package app.booxultimatum.kit.core

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FirmwareTest {
    @Test fun theMaintainersTabletReadsItsThreePartLine() {
        assertEquals("4.3.1", Firmware.from("2026-10-16_17-05_4.3.1-rel_10162_eebc55a62"))
    }

    @Test fun theEarlierFirmwareReadsTwoParts() {
        assertEquals("4.3", Firmware.from("2026-08-17_12-29_4.3-rel_0817_fd4f8e9fe"))
    }

    @Test fun aPlainBuildIdFallsBackToTheVendorFingerprint() {
        assertEquals(
            "4.2",
            Firmware.from(
                "D60_SMT_V02_2022_0309",
                "Onyx/TabMiniC/TabMiniC:11/2026-06-03_20-04_4.2-rel_0603_095d17272b/51375:user/release-keys",
            ),
        )
    }

    @Test fun theFirstStringWithALineWins() {
        assertEquals(
            "4.3",
            Firmware.from(
                "2026-08-17_12-29_4.3-rel_0817_fd4f8e9fe",
                "Onyx/TabMiniC/TabMiniC:11/2026-06-03_20-04_4.2-rel_0603_095d17272b/51375:user/release-keys",
            ),
        )
    }

    @Test fun aFingerprintWithNoLineDoesNotChoose() {
        assertNull(Firmware.from("D60_SMT_V02_2022_0309", "ONYX/TabBoox/TabBoox:13/TKQ1.220829.002"))
    }

    @Test fun aVersionWithoutTheReleaseSuffixIsNotAFirmwareLine() {
        assertNull(Firmware.from("D60_SMT_V02_2022_0309", "build_4.2_0603"))
    }
}
