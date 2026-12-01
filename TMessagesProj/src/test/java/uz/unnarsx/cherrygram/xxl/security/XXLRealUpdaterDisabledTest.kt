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

    private fun methodBodyStartingAt(file: File, signatureSnippet: String): String {
        val text = file.readText()
        val sigIdx = text.indexOf(signatureSnippet)
        assertTrue("Сигнатура '$signatureSnippet' не найдена в ${file.path}", sigIdx >= 0)
        val openBrace = text.indexOf('{', sigIdx + signatureSnippet.length)
        assertTrue("Открывающая '{' не найдена для '$signatureSnippet' в ${file.path}", openBrace >= 0)

        var depth = 0
        var i = openBrace
        while (i < text.length) {
            when (text[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) {
                        return text.substring(openBrace, i + 1)
                    }
                }
            }
            i++
        }
        error("Не найдена закрывающая '}' для '$signatureSnippet' в ${file.path}")
    }

    private fun assertEarlyReturnBefore(body: String, label: String, forbiddenCall: String) {
        val retIdx = body.indexOf("return;")
        assertTrue("$label: обязан делать return;", retIdx >= 0)
        val forbiddenIdx = body.indexOf(forbiddenCall)
        assertTrue(
            "$label: '$forbiddenCall' не должен вызываться до return;",
            forbiddenIdx < 0 || retIdx < forbiddenIdx
        )
    }

    @Test
    fun `LaunchActivity checkAppUpdate and showUpdaterBottomSheet short-circuit early`() {
        val root = resolveRepoRoot()
        val launch = File(root, "TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java")

        val checkBody = methodBodyStartingAt(
            launch,
            "public void checkAppUpdate(boolean force, Browser.Progress progress, boolean updateAlways)"
        )
        assertEarlyReturnBefore(checkBody, "LaunchActivity.checkAppUpdate", "checkNewVersionAvailable")

        val sheetBody = methodBodyStartingAt(
            launch,
            "public void showUpdaterBottomSheet(BaseFragment fragment, boolean available, TLRPC.TL_help_appUpdate update)"
        )
        assertEarlyReturnBefore(
            sheetBody,
            "LaunchActivity.showUpdaterBottomSheet",
            "ApplicationLoader.applicationLoaderInstance.showUpdaterBottomSheet"
        )
    }

    @Test
    fun `UpdateHelper and BaseRemoteHelper short-circuit before hitting Arslan metadata channels`() {
        val root = resolveRepoRoot()
        val updateHelper = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/updater/UpdateHelper.java")
        val checkBody = methodBodyStartingAt(
            updateHelper,
            "public void checkNewVersionAvailable(Delegate delegate, boolean updateAlways)"
        )
        assertEarlyReturnBefore(checkBody, "UpdateHelper.checkNewVersionAvailable", "load(delegate)")

        val baseRemote = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/core/updater/BaseRemoteHelper.java")
        val loadBody = methodBodyStartingAt(
            baseRemote,
            "private void load(boolean forceRefreshAccessHash, Delegate delegate)"
        )
        assertEarlyReturnBefore(loadBody, "BaseRemoteHelper.load", "TL_messages_search")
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
            val body = methodBodyStartingAt(
                file,
                "public static void showAlert(BaseFragment fragment, boolean available, TLRPC.TL_help_appUpdate update)"
            )
            assertEarlyReturnBefore(body, "$rel showAlert", "new UpdaterBottomSheet(")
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
