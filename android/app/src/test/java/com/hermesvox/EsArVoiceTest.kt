package com.hermesvox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The opt-in Piper Spanish (Argentina) voice `piper-daniela` (Daniela, high).
 *
 * No device is touched: the catalogue row, the pure policies, Settings wiring and
 * NOTICE are read as data.
 */
class EsArVoiceTest {

    private val validate = "71cbf6b7f646ab74f3c51336151abef41e6c54467ac929ffdb19ed706a07dd7b"
    private val url =
        "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-es_AR-daniela-high.tar.bz2"

    private fun spec() = ModelCatalog.blessed.firstOrNull { it.id == "piper-daniela" }

    @Test fun the_daniela_catalogue_row_exists_with_its_pinned_fields() {
        val s = spec() ?: throw AssertionError("ModelCatalog.blessed has no piper-daniela row")
        assertEquals("Piper · es-AR (Daniela, high)", s.name)
        assertEquals("tts", s.kind)
        assertEquals("vits-piper-es_AR-daniela-high.tar.bz2", s.file)
        assertEquals("sizeMB", 115.6, s.sizeMB, 1e-9)
        assertEquals("sizeMB is the measured decimal megabytes",
            115_562_134 / 1_000_000.0, s.sizeMB, 0.05)
        assertEquals("sha256", validate, s.sha256)
        assertEquals("url", url, s.url)
        assertFalse("opt-in download", s.recommended)
        assertTrue("purpose is plain-language", s.purpose.isNotBlank())
    }

    @Test fun the_daniela_voice_is_opt_in_and_out_of_the_required_set() {
        val s = spec() ?: throw AssertionError("ModelCatalog.blessed has no piper-daniela row")
        assertFalse("piper-daniela must not be in required", s in ModelCatalog.required)
        assertTrue("required only holds recommended voices",
            ModelCatalog.required.all { it.recommended })
    }

    @Test fun the_description_names_the_licence_and_the_language() {
        val s = spec() ?: throw AssertionError("ModelCatalog.blessed has no piper-daniela row")
        assertTrue("desc must name CC BY-SA 4.0: ${s.desc}", s.desc.contains("CC BY-SA 4.0"))
        assertTrue("desc must name Spanish (Argentina): ${s.desc}", s.desc.contains("Spanish (Argentina)"))
    }

    @Test fun notice_attributes_the_daniela_artifact_licence_and_dataset() {
        val notice = File("../../NOTICE").readText()
        assertTrue("NOTICE names the artifact", notice.contains("vits-piper-es_AR-daniela-high"))
        assertTrue("NOTICE names CC BY-SA 4.0", notice.contains("CC BY-SA 4.0"))
        assertTrue("NOTICE names the OpenSLR 61 dataset", notice.contains("https://www.openslr.org/61/"))
    }

    @Test fun the_daniela_voice_is_a_selectable_engine_and_its_policy_mappings_agree() {
        val voice = SherpaVoice.fromModelId("piper-daniela")
        assertEquals(SherpaVoice.PIPER_DANIELA, voice)
        assertEquals("piper-daniela", SherpaVoice.PIPER_DANIELA.modelId)
        assertEquals("piper-daniela", TtsPolicy.modelIdOf("piper-daniela"))
        assertEquals("piper-daniela", TtsPolicy.localEngineOf("piper-daniela"))
        val display = TtsPolicy.displayName("piper-daniela")
        assertEquals(SherpaVoice.PIPER_DANIELA.displayName, display)
        assertTrue("display name is non-blank", display.isNotBlank())
    }

    @Test fun daniela_reports_one_speaker_and_clamps_a_stale_speaker_id_to_zero() {
        assertEquals(1, VoiceSpeakers.knownCount(SherpaVoice.PIPER_DANIELA))
        assertEquals(0, VoiceSpeakers.resolve(
            object : SpeakerPrefs {
                override fun getInt(key: String): Int? = 9
                override fun putInt(key: String, value: Int) {}
            }, SherpaVoice.PIPER_DANIELA, 1))
    }

    @Test fun settings_offer_daniela_and_preview_her_in_spanish() {
        val settings = File("src/main/java/com/hermesvox/SettingsActivity.kt").readText()
        assertTrue("picker token", settings.contains("\"piper-daniela\""))
        assertTrue("picker label",
            settings.contains("Piper · es-AR Daniela (on-device, Spanish)"))
        assertTrue("label mapping",
            settings.contains("\"piper-daniela\" -> \"Piper · es-AR (Daniela)\""))
        assertTrue("Spanish preview set",
            settings.contains("SPANISH_VOICES = setOf(SherpaVoice.PIPER_DANIELA)"))
        assertTrue("Spanish preview phrase",
            settings.contains("\"Hola — así suena mi voz cuando hablemos.\""))
        assertTrue("engine detail label",
            settings.contains("Piper · es-AR (Daniela)"))
    }

    @Test fun daniela_speaker_selection_is_a_profile_voice_key() {
        assertTrue("tts_speaker_piper-daniela must be a profile VOICE key",
            ProfileScope.keys(ProfileScope.Group.VOICE).contains("tts_speaker_piper-daniela"))
        assertNotNull("VoiceSpeakers.key agrees with the profile key",
            ProfileScope.scoped(VoiceSpeakers.key(SherpaVoice.PIPER_DANIELA)))
    }
}
