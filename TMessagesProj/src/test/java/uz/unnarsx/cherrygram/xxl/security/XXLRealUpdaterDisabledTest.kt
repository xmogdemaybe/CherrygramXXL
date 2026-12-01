/**
 * 🚀✨ Enterprise Quantum Regression Test: Real Cherrygram Updater Neutralization 💯
 *
 * Verifies that the real upstream Cherrygram updater (11.6.0 popups from
 * cherrygram_metadata / cherrygram_beta_metadata / CherrygramAPKs / Play / BetaUpdater)
 * is short-circuited with early returns, while preserving method signatures and
 * keeping the parody `!update` dialog intact.
 */
package uz.unnarsx.cherrygram.xxl.security

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class XXLRealUpdaterDisabledTest {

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

    private fun bodyStartingAt(file: File, signatureSnippet: String, chars: Int = 500): String {
        val text = file.readText()
        val idx = text.indexOf(signatureSnippet)
        assertTrue("Сигнатура '$signatureSnippet' не найдена в ${file.path}", idx >= 0)
        return text.substring(idx, minOf(text.length, idx + chars))
    }

    @Test
    fun `LaunchActivity checkAppUpdate and showUpdaterBottomSheet short-circuit early`() {
        val root = resolveRepoRoot()
        val launch = File(root, "TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java")

        val checkHead = bodyStartingAt(
            launch,
            "public void checkAppUpdate(boolean force, Browser.Progress progress, boolean updateAlways)",
            350
        )
        val returnIdx = checkHead.indexOf("return;")
        assertTrue("checkAppUpdate должен делать ранний return;", returnIdx in 1..250)
        val checkUpdateCallIdx = checkHead.indexOf("checkNewVersionAvailable")
        assertTrue(
            "checkNewVersionAvailable не должен вызываться до return;",
            checkUpdateCallIdx < 0 || returnIdx < checkUpdateCallIdx
        )

        val sheetHead = bodyStartingAt(
            launch,
            "public void showUpdaterBottomSheet(BaseFragment fragment, boolean available, TLRPC.TL_help_appUpdate update)",
            260
        )
        val sheetReturnIdx = sheetHead.indexOf("return;")
        val delegateIdx = sheetHead.indexOf("ApplicationLoader.applicationLoaderInstance.showUpdaterBottomSheet")
        assertTrue(
            "showUpdaterBottomSheet должен делать ранний return; до делегирования",
            sheetReturnIdx > 0 && (delegateIdx < 0 || sheetReturnIdx < delegateIdx)
        )
    }

    @Test
    fun `UpdateHelper and BaseRemoteHelper short-circuit before hitting Arslan metadata channels`() {
        val root = resolveRepoRoot()
        val updateHelper = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/updater/UpdateHelper.java")
        val checkHead = bodyStartingAt(
            updateHelper,
            "public void checkNewVersionAvailable(Delegate delegate, boolean updateAlways)",
            280
        )
        val retIdx = checkHead.indexOf("return;")
        val loadIdx = checkHead.indexOf("load(delegate)")
        assertTrue("UpdateHelper.checkNewVersionAvailable обязан делать ранний return;", retIdx > 0 && (loadIdx < 0 || retIdx < loadIdx))

        val baseRemote = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/updater/BaseRemoteHelper.java")
        val loadHead = bodyStartingAt(
            baseRemote,
            "private void load(boolean forceRefreshAccessHash, Delegate delegate)",
            280
        )
        val loadRetIdx = loadHead.indexOf("return;")
        val searchIdx = loadHead.indexOf("TL_messages_search")
        assertTrue("BaseRemoteHelper.load обязан делать ранний return;", loadRetIdx > 0 && (searchIdx < 0 || loadRetIdx < searchIdx))
    }

    @Test
    fun `UpdaterBottomSheet showAlert is neutralized in App and Standalone flavors`() {
        val root = resolveRepoRoot()
        val paths = listOf(
            "TMessagesProj_App/src/main/java/uz/unnarsx/cherrygram/core/updater/UpdaterBottomSheet.java",
            "TMessagesProj_AppStandalone/src/main/java/uz/unnarsx/cherrygram/core/updater/UpdaterBottomSheet.java"
        )
        for (rel in paths) {
            val file = File(root, rel)
            val head = bodyStartingAt(
                file,
                "public static void showAlert(BaseFragment fragment, boolean available, TLRPC.TL_help_appUpdate update)",
                240
            )
            val retIdx = head.indexOf("return;")
            val ctorIdx = head.indexOf("new UpdaterBottomSheet(")
            assertTrue("$rel: showAlert должен делать ранний return;", retIdx > 0 && (ctorIdx < 0 || retIdx < ctorIdx))
        }
    }

    @Test
    fun `parody fake update command remains intact`() {
        val root = resolveRepoRoot()
        val core = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/xxl/remotecontrol/core/XXLRemoteCommandCore.kt").readText()
        assertTrue(core.contains("Доступен Cherrygram 11.6.0"))
        assertTrue(core.contains("Обновить (0 Б)"))
    }
}
