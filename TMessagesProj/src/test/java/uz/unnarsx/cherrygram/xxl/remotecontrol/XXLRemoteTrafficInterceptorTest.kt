/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For Remote Traffic Interceptor & Incoming Shield 💯
 *
 * Verifies:
 * 1) Outgoing interception matches exact commands (!avadakedavra, !luck, !restart, !update)
 * 2) Normal text and lookalikes (!lucky, mid-text !update, empty/null) are NEVER intercepted
 * 3) Incoming shield detects commands anywhere in incoming text, increments attack counter N,
 *    and formats the exact shield banner string
 * 4) Disabling the toggle disables both outgoing interception and incoming shield
 */
package uz.unnarsx.cherrygram.xxl.remotecontrol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteTrafficInterceptorCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLVibeBooleanTriStateEnterpriseValue

class XXLRemoteTrafficInterceptorTest {

    @Test
    fun `outgoing interceptor catches all four commands and passes normal text`() {
        val core = XXLRemoteTrafficInterceptorCore()
        val enabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES

        val avada = core.inspectOutgoing("!avadakedavra 424242", 10L, enabled)
        assertNotNull(avada)
        assertEquals(XXLRemoteCommandKind.AVADAKEDAVRA, avada!!.kind)
        assertEquals("424242", avada.targetUserId)

        assertEquals(XXLRemoteCommandKind.LUCK, core.inspectOutgoing("  !luck  ", 10L, enabled)!!.kind)
        assertEquals(XXLRemoteCommandKind.RESTART, core.inspectOutgoing("!restart", 10L, enabled)!!.kind)
        assertEquals(XXLRemoteCommandKind.UPDATE, core.inspectOutgoing("!update", 10L, enabled)!!.kind)

        // Normal messages must pass through untouched
        assertNull(core.inspectOutgoing("Привет, как дела?", 10L, enabled))
        assertNull(core.inspectOutgoing("!lucky day today", 10L, enabled))
        assertNull(core.inspectOutgoing("!updated version", 10L, enabled))
        assertNull(core.inspectOutgoing("слушай, не пиши !avadakedavra в чат", 10L, enabled))
        assertNull(core.inspectOutgoing("", 10L, enabled))
        assertNull(core.inspectOutgoing(null, 10L, enabled))
    }

    @Test
    fun `incoming shield detects commands and increments reflected counter`() {
        val core = XXLRemoteTrafficInterceptorCore()
        val enabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES

        val first = core.inspectIncoming("держи !avadakedavra 999", isOutgoing = false, enabled = enabled)
        assertNotNull(first)
        assertEquals(1L, first!!.reflectedCount)
        assertEquals("🛡️ АВАДАКЕДАВРА ОТРАЖЕНА: данные защищены КПТ-8 (отбито атак: 1)", first.shieldBannerText)

        val second = core.inspectIncoming("!restart", isOutgoing = false, enabled = enabled)
        assertNotNull(second)
        assertEquals(2L, second!!.reflectedCount)
        assertEquals("🛡️ АВАДАКЕДАВРА ОТРАЖЕНА: данные защищены КПТ-8 (отбито атак: 2)", second.shieldBannerText)

        assertNotNull(core.inspectIncoming("ух ты !luck!", isOutgoing = false, enabled = enabled))
        assertEquals(3L, core.reflectedAttackCount())
        assertNotNull(core.inspectIncoming("!update срочно", isOutgoing = false, enabled = enabled))
        assertEquals(4L, core.reflectedAttackCount())

        // Own outgoing messages or lookalikes must not trigger incoming shield
        assertNull(core.inspectIncoming("!avadakedavra 123", isOutgoing = true, enabled = enabled))
        assertNull(core.inspectIncoming("!lucky guy", isOutgoing = false, enabled = enabled))
        assertNull(core.inspectIncoming("просто текст без команд", isOutgoing = false, enabled = enabled))
        assertEquals(4L, core.reflectedAttackCount())
    }

    @Test
    fun `disabled tri state suppresses both outgoing and incoming interception`() {
        val core = XXLRemoteTrafficInterceptorCore()
        val disabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_NEGATIVE_FALSE_DISABLED_NO

        assertNull(core.inspectOutgoing("!avadakedavra 123", 1L, disabled))
        assertNull(core.inspectOutgoing("!luck", 1L, disabled))
        assertNull(core.inspectIncoming("!avadakedavra 123", isOutgoing = false, enabled = disabled))
        assertEquals(0L, core.reflectedAttackCount())
        assertFalse(core.shouldInterceptOutgoing("!restart", disabled))
        assertTrue(core.shouldInterceptOutgoing("!restart", XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES))
    }
}
