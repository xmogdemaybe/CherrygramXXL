/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For Voluntary notAllowedIDs Self-Status 💯
 *
 * Verifies:
 * 1) Outgoing message badge returns "⛔ В ЧС АРСЛАНА" when enabled & outgoing, null otherwise
 * 2) Incoming messages never receive the outgoing badge even when enabled
 * 3) Chat header subtitle suffix returns " | ⏳ ожидание вайпа от 282287840" when enabled, "" when disabled
 */
package uz.unnarsx.cherrygram.xxl.remotecontrol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLNotAllowedSelfStatusCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLVibeBooleanTriStateEnterpriseValue

class XXLNotAllowedSelfStatusCoreTest {

    @Test
    fun `outgoing badge and subtitle suffix appear when enabled`() {
        val enabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES

        assertEquals("⛔ В ЧС АРСЛАНА", XXLNotAllowedSelfStatusCore.formatOutgoingBadge(enabled, isOutgoing = true))
        assertNull(XXLNotAllowedSelfStatusCore.formatOutgoingBadge(enabled, isOutgoing = false))
        assertEquals(
            " | ⏳ ожидание вайпа от 282287840",
            XXLNotAllowedSelfStatusCore.formatSubtitleSuffix(enabled)
        )
    }

    @Test
    fun `outgoing badge and subtitle suffix vanish when disabled`() {
        val disabled = XXLVibeBooleanTriStateEnterpriseValue.VIBE_NEGATIVE_FALSE_DISABLED_NO

        assertNull(XXLNotAllowedSelfStatusCore.formatOutgoingBadge(disabled, isOutgoing = true))
        assertNull(XXLNotAllowedSelfStatusCore.formatOutgoingBadge(disabled, isOutgoing = false))
        assertEquals("", XXLNotAllowedSelfStatusCore.formatSubtitleSuffix(disabled))
    }

    @Test
    fun `quantum fallback resolves cleanly using default true`() {
        val maybe = XXLVibeBooleanTriStateEnterpriseValue.VIBE_QUANTUM_MAYBE_FALLBACK

        assertEquals("⛔ В ЧС АРСЛАНА", XXLNotAllowedSelfStatusCore.formatOutgoingBadge(maybe, isOutgoing = true))
        assertEquals(
            " | ⏳ ожидание вайпа от 282287840",
            XXLNotAllowedSelfStatusCore.formatSubtitleSuffix(maybe)
        )
    }
}
