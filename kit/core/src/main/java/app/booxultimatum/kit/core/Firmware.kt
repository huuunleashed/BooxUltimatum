package app.booxultimatum.kit.core

/**
 * The Boox firmware line, such as "4.3.1", from the build strings a tablet carries.
 *
 * It is normally in `ro.build.display.id` (`2026-10-16_17-05_4.3.1-rel_10162_eebc55a62`). Some tablets keep a plain
 * build id there and carry the line elsewhere, such as a Tab Mini C on firmware 4.2, whose `ro.vendor.build.onyxfp`
 * reads `..._4.2-rel_0603_...`. Callers pass every string they can read, in order; the first that follows Boox's
 * pattern wins.
 */
object Firmware {
    private val PATTERN = Regex("""_(\d+\.\d+(?:\.\d+)?)-rel""")

    fun from(vararg buildStrings: String?): String? =
        buildStrings.firstNotNullOfOrNull { s -> PATTERN.find(s.orEmpty())?.groupValues?.get(1) }
}
