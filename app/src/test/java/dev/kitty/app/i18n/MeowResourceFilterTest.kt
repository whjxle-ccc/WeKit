package dev.kitty.app.i18n

import dev.kitty.app.R
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MeowResourceFilterTest {
    @Test
    fun acceptsOnlyKittyResourcePackageIds() {
        assertTrue(MeowResourceFilter.isKittyResource(R.string.settings_title))
        assertFalse(MeowResourceFilter.isKittyResource(0x7f010001))
        assertFalse(MeowResourceFilter.isKittyResource(android.R.string.ok))
    }
}
