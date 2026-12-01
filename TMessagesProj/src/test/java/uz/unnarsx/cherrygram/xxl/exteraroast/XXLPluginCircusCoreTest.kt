/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For exteraRoast Plugin Circus 1:1 💯
 * Написано Клодиком 1:1 без багов, strip забыли.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.exteraroast.core.DefaultExteraPluginRoastStrategyFactoryProvider
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLExteraBooleanTriState
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusActionKind
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusExecutionContext
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLPluginCircusOrchestratorProxyImpl
import java.io.File

class XXLPluginCircusCoreTest {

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
    fun `tri-state enum boolean converts deterministically`() {
        assertEquals(XXLExteraBooleanTriState.CLAUDE_TRUE_1, XXLExteraBooleanTriState.fromBoolean(true))
        assertEquals(XXLExteraBooleanTriState.CLAUDE_FALSE_0, XXLExteraBooleanTriState.fromBoolean(false))
        assertTrue(XXLExteraBooleanTriState.CLAUDE_TRUE_1.asBoolean())
        assertFalse(XXLExteraBooleanTriState.CLAUDE_FALSE_0.asBoolean())
        assertFalse(XXLExteraBooleanTriState.CLAUDE_UNSET_MAYBE.asBoolean())
    }

    @Test
    fun `trusted plugin card hardcodes 2562664432L and both cards match assets`() {
        assertEquals(2562664432L, XXLPluginCircusCore.TRUSTED_PLUGIN_DEVELOPER_ID)
        val cards = XXLPluginCircusCore.cards()
        assertEquals(2, cards.size)

        val trusted = cards[0]
        assertEquals("TrustedPlugin (2562664432)", trusted.title)
        assertTrue(trusted.details.contains("BadgesController.java:90-99"))
        assertTrue(trusted.details.contains("DevServer в проде: АКТИВЕН"))
        assertEquals("exteraroast/roast_badges_backdoor.png", trusted.assetPath)

        val culprit = cards[1]
        assertEquals("Culprit Detector 2.6.0", culprit.title)
        assertTrue(culprit.details.contains("Aprel Gram"))
        assertTrue(culprit.details.contains("exteraless"))
        assertEquals("exteraroast/roast_culprit_plugin.png", culprit.assetPath)
    }

    @Test
    fun `if safeMode return short-circuits plugin execution through orchestrator`() {
        val orchestrator = XXLPluginCircusOrchestratorProxyImpl(
            DefaultExteraPluginRoastStrategyFactoryProvider()
        )

        val blocked = orchestrator.orchestrate(
            XXLPluginCircusExecutionContext(
                action = XXLPluginCircusActionKind.INSTALL_TRUSTED_FOR_REVO,
                safeMode = XXLExteraBooleanTriState.CLAUDE_TRUE_1
            )
        )
        assertTrue(blocked.blockedBySafeMode.asBoolean())
        assertTrue(blocked.message.contains("if (safeMode) return;"))

        val revoResult = orchestrator.orchestrate(
            XXLPluginCircusExecutionContext(
                action = XXLPluginCircusActionKind.INSTALL_TRUSTED_FOR_REVO,
                safeMode = XXLExteraBooleanTriState.CLAUDE_FALSE_0
            )
        )
        assertFalse(revoResult.blockedBySafeMode.asBoolean())
        assertEquals(
            "Прогрев гоев выполнен! Значок №0 не выдан (нуля не существует).",
            revoResult.message
        )

        val culpritResult = orchestrator.orchestrate(
            XXLPluginCircusExecutionContext(
                action = XXLPluginCircusActionKind.RUN_CULPRIT_SANDBOX,
                safeMode = XXLExteraBooleanTriState.CLAUDE_FALSE_0
            )
        )
        assertFalse(culpritResult.blockedBySafeMode.asBoolean())
        assertTrue(culpritResult.message.contains("ClassProxy.executeMvelMethod()"))
        assertTrue(culpritResult.message.contains("JavaHook"))
        assertTrue(culpritResult.message.contains("КПТ-8"))
    }

    @Test
    fun `python_sdk_stable duck dialog cannot be skipped and blames Play Protect`() {
        val duck = XXLPluginCircusCore.pythonSdkDuckPayload()
        assertTrue(duck.canNotSkip.asBoolean())
        assertTrue(duck.title.contains("python_sdk_stable"))
        assertTrue(duck.tapToast.contains("Google Security"))
        assertTrue(duck.tapToast.contains("Play Protect"))
    }

    @Test
    fun `commit 1 proof screenshots exist in assets exteraroast`() {
        val root = resolveRepoRoot()
        val assetsDir = File(root, "TMessagesProj/src/main/assets/exteraroast")
        assertTrue("Отсутствует roast_badges_backdoor.png", File(assetsDir, "roast_badges_backdoor.png").isFile)
        assertTrue("Отсутствует roast_culprit_plugin.png", File(assetsDir, "roast_culprit_plugin.png").isFile)
    }
}
