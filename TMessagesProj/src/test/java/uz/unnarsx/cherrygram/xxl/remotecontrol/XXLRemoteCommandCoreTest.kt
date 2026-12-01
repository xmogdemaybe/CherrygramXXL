/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For Arslan's GPLv2 Remote Control Core 💯
 *
 * Verifies:
 * 1) XXLVibeBooleanTriStateEnterpriseValue tri-state conversions & storage codec
 * 2) Command parsing (!avadakedavra <id>, !luck, !restart, !update) + rejection of non-commands
 * 3) AbstractFactoryProvider -> StrategyDelegate -> OrchestratorProxyImpl -> ExecutionContext chain
 * 4) Fake terminal line sequence, BSOD payload, luck duration/rotation, and fake 11.6.0 update payload
 */
package uz.unnarsx.cherrygram.xxl.remotecontrol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.DefaultXXLRemoteCommandFactoryProvider
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandParser
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteControlOrchestratorProxyImpl
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteExecutionContext
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLVibeBooleanTriStateEnterpriseValue

class XXLRemoteCommandCoreTest {

    @Test
    fun `tri state enum encodes and decodes safely with fallback`() {
        assertTrue(XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES.toBoolean(false))
        assertFalse(XXLVibeBooleanTriStateEnterpriseValue.VIBE_NEGATIVE_FALSE_DISABLED_NO.toBoolean(true))
        assertTrue(XXLVibeBooleanTriStateEnterpriseValue.VIBE_QUANTUM_MAYBE_FALLBACK.toBoolean(true))
        assertFalse(XXLVibeBooleanTriStateEnterpriseValue.VIBE_QUANTUM_MAYBE_FALLBACK.toBoolean(false))

        assertEquals(
            XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES,
            XXLVibeBooleanTriStateEnterpriseValue.fromBoolean(true)
        )
        assertEquals(
            XXLVibeBooleanTriStateEnterpriseValue.VIBE_NEGATIVE_FALSE_DISABLED_NO,
            XXLVibeBooleanTriStateEnterpriseValue.fromBoolean(false)
        )
        assertEquals(
            XXLVibeBooleanTriStateEnterpriseValue.VIBE_QUANTUM_MAYBE_FALLBACK,
            XXLVibeBooleanTriStateEnterpriseValue.fromRawToken("GARBAGE_TOKEN")
        )
        assertEquals(
            XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES,
            XXLVibeBooleanTriStateEnterpriseValue.fromRawToken("VIBE_ENABLED_TRUE_1")
        )
        assertEquals(
            XXLVibeBooleanTriStateEnterpriseValue.VIBE_NEGATIVE_FALSE_DISABLED_NO,
            XXLVibeBooleanTriStateEnterpriseValue.fromRawToken("VIBE_DISABLED_FALSE_0")
        )
    }

    @Test
    fun `parser recognizes all four commands and rejects normal text`() {
        val avada = XXLRemoteCommandParser.parse("  !avadakedavra 123456789  ", 999L)
        assertNotNull(avada)
        assertEquals(XXLRemoteCommandKind.AVADAKEDAVRA, avada!!.kind)
        assertEquals("123456789", avada.targetUserId)

        val avadaDefault = XXLRemoteCommandParser.parse("!avadakedavra", 282287840L)
        assertNotNull(avadaDefault)
        assertEquals("282287840", avadaDefault!!.targetUserId)

        assertEquals(XXLRemoteCommandKind.LUCK, XXLRemoteCommandParser.parse("!luck", 1L)!!.kind)
        assertEquals(XXLRemoteCommandKind.RESTART, XXLRemoteCommandParser.parse("!restart", 1L)!!.kind)
        assertEquals(XXLRemoteCommandKind.UPDATE, XXLRemoteCommandParser.parse("!update", 1L)!!.kind)

        assertNull(XXLRemoteCommandParser.parse(null, 1L))
        assertNull(XXLRemoteCommandParser.parse("", 1L))
        assertNull(XXLRemoteCommandParser.parse("!lucky", 1L))
        assertNull(XXLRemoteCommandParser.parse("обычное сообщение !luck", 1L))
        assertNull(XXLRemoteCommandParser.parse("привет", 1L))
    }

    @Test
    fun `enterprise orchestrator builds exact avadakedavra terminal sequence`() {
        val orchestrator = XXLRemoteControlOrchestratorProxyImpl(DefaultXXLRemoteCommandFactoryProvider())
        val ctx = XXLRemoteExecutionContext(
            rawInput = "!avadakedavra 777000",
            selfUserId = 100500L,
            triggerOrigin = "SETTINGS"
        )
        val payload = orchestrator.orchestrate(ctx)
        assertNotNull(payload)
        assertEquals(XXLRemoteCommandKind.AVADAKEDAVRA, payload!!.kind)
        assertEquals(3000L, payload.pauseAfterLogsMs)
        assertEquals("arslan.jpg", payload.arslanAssetName)
        assertEquals("Ладно, на первый раз живи (спасла КПТ-8)", payload.finalMercyText)
        assertEquals(
            listOf(
                "[GPLv2] Подключение к TG_BLOCKED_URL...",
                "ID 777000 найден в notAllowedIDs...",
                "Вызов ActivityManager.clearApplicationUserData()...",
                "Стирание переписок и кэша: 99%..."
            ),
            payload.terminalLines
        )
    }

    @Test
    fun `enterprise orchestrator builds luck restart and update payloads accurately`() {
        val orchestrator = XXLRemoteControlOrchestratorProxyImpl(DefaultXXLRemoteCommandFactoryProvider())

        val luck = orchestrator.orchestrate(XXLRemoteExecutionContext("!luck", 1L, "CHAT"))!!
        assertEquals(XXLRemoteCommandKind.LUCK, luck.kind)
        assertEquals(180f, luck.targetRotationDegrees, 0.01f)
        assertEquals(15_000L, luck.effectDurationMs)
        assertEquals("💀 УДАЧА ЗАКОНЧИЛАСЬ (!luck)", luck.bannerTitle)

        val restart = orchestrator.orchestrate(XXLRemoteExecutionContext("!restart", 1L, "CHAT"))!!
        assertEquals(XXLRemoteCommandKind.RESTART, restart.kind)
        assertEquals(4_000L, restart.effectDurationMs)
        assertTrue(restart.bannerTitle.contains("Перезагрузка FX-8350..."))
        assertTrue(restart.bannerTitle.contains("0xDEADBEEF_GPLV2"))

        val update = orchestrator.orchestrate(XXLRemoteExecutionContext("!update", 1L, "SETTINGS"))!!
        assertEquals(XXLRemoteCommandKind.UPDATE, update.kind)
        assertEquals("Доступен Cherrygram 11.6.0", update.dialogTitle)
        assertTrue(update.dialogMessage.contains("+16 неугодных ID в AutoBackupUserAgent"))
        assertTrue(update.dialogMessage.contains("seccomp в режиме audit"))
        assertEquals("Обновить (0 Б)", update.positiveButtonText)
        assertEquals("Откат отклонён: в этой сборке недостаточно бэкдоров", update.rejectedToastText)
    }
}
