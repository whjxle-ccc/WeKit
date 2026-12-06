package dev.kitty.app.dextest

import java.util.Properties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class DexTestWorkerConfigTest {
    @Test
    fun parsesAllWorkerProperties() {
        val config = DexTestWorkerConfig.fromSystemProperties(properties())
        assertEquals(3040L, config.versionCode)
        assertEquals("8.0.69", config.versionName)
        assertFalse(config.isGooglePlay)
        assertNull(config.featureSelectors)
        assertEquals("dexsql", config.engineVersion)
        assertEquals("revision", config.engineRevision)
    }

    @Test
    fun parsesFeatureSelectors() {
        val properties =
            properties().apply {
                setProperty("kitty.dexTest.features", "AntiReadReceipts, AntiSecMsg")
            }

        assertEquals(
            listOf("AntiReadReceipts", "AntiSecMsg"),
            DexTestWorkerConfig.fromSystemProperties(properties).featureSelectors,
        )
    }

    @Test
    fun rejectsInvalidBooleanAndNumber() {
        val booleanProperties =
            properties().apply { setProperty("kitty.dexTest.isGooglePlay", "maybe") }
        assertThrows(IllegalStateException::class.java) {
            DexTestWorkerConfig.fromSystemProperties(booleanProperties)
        }
        val numberProperties =
            properties().apply { setProperty("kitty.dexTest.versionCode", "not-a-number") }
        assertThrows(IllegalStateException::class.java) {
            DexTestWorkerConfig.fromSystemProperties(numberProperties)
        }
    }

    private fun properties() =
        Properties().apply {
            setProperty("kitty.dexTest.apk", "/tmp/wechat.apk")
            setProperty("kitty.dexTest.report", "/tmp/report.json")
            setProperty("kitty.dexTest.engineVersion", "dexsql")
            setProperty("kitty.dexTest.engineRevision", "revision")
            setProperty("kitty.dexTest.versionCode", "3040")
            setProperty("kitty.dexTest.versionName", "8.0.69")
            setProperty("kitty.dexTest.buildTag", "Android_Wechat_RELEASE")
            setProperty("kitty.dexTest.isGooglePlay", "false")
        }
}
