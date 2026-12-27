package com.hermesvox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The pure route decision: spoken output goes to USAGE_VOICE_COMMUNICATION when the
 * user opted into `tts_voice_usage` OR a Bluetooth SCO communication route is active.
 */
class TtsRoutePolicyTest {

    @Test fun voice_usage_is_true_when_the_pref_is_on_or_bluetooth_sco_is_active() {
        assertEquals(false, TtsPolicy.voiceUsage(false, false))
        assertEquals(true, TtsPolicy.voiceUsage(true, false))
        assertEquals(true, TtsPolicy.voiceUsage(false, true))
        assertEquals(true, TtsPolicy.voiceUsage(true, true))
    }

    @Test fun sherpa_tts_route_decision_delegates_to_the_policy() {
        val source = File("src/main/java/com/hermesvox/SherpaTts.kt").readText()
        assertTrue("SherpaTts delegates to TtsPolicy.voiceUsage(",
            source.contains("TtsPolicy.voiceUsage("))
        assertTrue("SherpaTts detects the Bluetooth SCO communication route",
            source.contains("TYPE_BLUETOOTH_SCO"))
        assertTrue("SherpaTts reads the tts_voice_usage pref",
            source.contains("tts_voice_usage"))
    }
}
