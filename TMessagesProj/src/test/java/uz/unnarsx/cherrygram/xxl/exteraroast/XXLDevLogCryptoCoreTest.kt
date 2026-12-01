/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For DevLog & InvisibleEncryptor & OLLVM Audit 💯
 * Написано Клодиком 1:1 без багов, strip забыли.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDevLogPhase
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDevLogReactionStateMachine
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLInvisibleSpaceEncryptorCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLOllvmAuditCore
import java.io.File

class XXLDevLogCryptoCoreTest {

    private fun resolveRepoRoot(): File {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle").isFile && File(dir, "TMessagesProj").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Не найден корень репозитория (settings.gradle + TMessagesProj)")
    }

    @Test
    fun `devlog state machine reaches OPENED_GPLV2 at 2000 reactions and transitions to REARCHIVED`() {
        val sm = XXLDevLogReactionStateMachine()
        assertEquals(147, sm.daysWithoutUpdates)
        assertEquals(0, sm.reactions)
        assertEquals(XXLDevLogPhase.BEGGING_REACTIONS, sm.phase)

        repeat(9) {
            sm.boostReactions()
            assertEquals(XXLDevLogPhase.BEGGING_REACTIONS, sm.phase)
        }
        assertEquals(1800, sm.reactions)

        val opened = sm.boostReactions()
        assertEquals(2000, sm.reactions)
        assertEquals(XXLDevLogPhase.OPENED_GPLV2, opened.phase)
        assertTrue(opened.statusText.contains("GNU GPLv2"))

        val rearchived = sm.completeRearchiveTimer()
        assertEquals(XXLDevLogPhase.REARCHIVED, rearchived.phase)
        assertTrue(rearchived.statusText.contains("ЗААРХИВИРОВАНО"))
        assertTrue(rearchived.statusText.contains("нейронкой"))
    }

    @Test
    fun `invisible space encryptor encodes only zero-width spaces and decodes 1to1`() {
        val secret = "yandex_maps_key=420-69-VIBE-КЛЮЧ"
        val encoded = XXLInvisibleSpaceEncryptorCore.encrypt(secret)
        assertTrue(encoded.isNotEmpty())
        val allowed = setOf('\u2001', '\u2002', '\u200c')
        assertTrue(
            "Зашифрованная строка должна состоять только из невидимых пробелов",
            encoded.all { it in allowed }
        )
        val decoded = XXLInvisibleSpaceEncryptorCore.decrypt(encoded)
        assertEquals(secret, decoded)

        assertEquals("", XXLInvisibleSpaceEncryptorCore.encrypt(null))
        assertEquals("", XXLInvisibleSpaceEncryptorCore.decrypt(null))
        assertTrue(XXLInvisibleSpaceEncryptorCore.DISCLAIMER_CAPTION.contains("BuildConfig.java"))
        assertTrue(XXLInvisibleSpaceEncryptorCore.DISCLAIMER_CAPTION.contains("APP_ID"))
        assertTrue(XXLInvisibleSpaceEncryptorCore.DISCLAIMER_CAPTION.contains("APP_HASH"))
    }

    @Test
    fun `ollvm audit generator reports LSParanoid OLLVM and forgotten strip`() {
        val output = XXLOllvmAuditCore.runStringsAudit()
        assertFalse(output.isBlank())
        assertTrue(output.contains("LSParanoid: ВКЛ"))
        assertTrue(output.contains("OLLVM Control Flow Flattening: ВКЛ"))
        assertTrue(output.contains("luluovo1/ollvm-ndk30"))
        assertTrue(output.contains("strip"))
    }

    @Test
    fun `commit 2 devlog screenshot exists in assets exteraroast`() {
        val root = resolveRepoRoot()
        val file = File(root, "TMessagesProj/src/main/assets/exteraroast/roast_devlog_lalala.png")
        assertTrue("Отсутствует roast_devlog_lalala.png", file.isFile)
    }
}
