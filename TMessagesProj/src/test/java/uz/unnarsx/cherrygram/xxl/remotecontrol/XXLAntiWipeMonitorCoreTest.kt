/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For Fake Anti-Wipe Monitor 💯
 *
 * Verifies:
 * 1) Fires strictly on every 4th chat open (4, 8, 12, 16, ...)
 * 2) Cycles through the 4 exact upstream-obfuscated method defense messages in order
 * 3) Respects disabled tri-state without incrementing or firing
 */
package uz.unnarsx.cherrygram.xxl.remotecontrol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLAntiWipeMonitorCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLVibeBooleanTriStateEnterpriseValue

class XXLAntiWipeMonitorCoreTest {

    @Test
    fun `fires strictly every fourth chat open and cycles four exact messages`() {
        val core = XXLAntiWipeMonitorCore()
        val enabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES

        val expectedMessages = listOf(
            "🛡️ Заблокирована попытка SamsungDatastore.vpwogjigjjur232() разлогинить аккаунт",
            "🛡️ KotlinFragmentsManager.iooewwfueuewu121() обезврежен",
            "🛡️ AutoBackupUserAgent.woifwfwif4343() отправлен остывать на FX-8350",
            "🛡️ CommandsListener: команда !avadakedavra перенаправлена в /dev/null"
        )

        val collected = mutableListOf<String>()
        for (openIdx in 1..20) {
            val toast = core.onChatOpened(enabled)
            if (openIdx % 4 == 0) {
                assertEquals(expectedMessages[(openIdx / 4 - 1) % 4], toast)
                collected.add(toast!!)
            } else {
                assertNull("Открытие #$openIdx не должно выводить тост", toast)
            }
        }
        assertEquals(5, collected.size)
        assertEquals(expectedMessages[0], collected[4])
    }

    @Test
    fun `disabled monitor never emits toast`() {
        val core = XXLAntiWipeMonitorCore()
        val disabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_NEGATIVE_FALSE_DISABLED_NO
        for (i in 1..12) {
            assertNull(core.onChatOpened(disabled))
        }
        assertEquals(0, core.openCount())
    }
}
