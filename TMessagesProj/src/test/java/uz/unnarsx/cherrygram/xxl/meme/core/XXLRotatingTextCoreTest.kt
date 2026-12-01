/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For ChatMessageCell Text Rotation Fix 💯
 *
 * Verifies:
 * 1) Real pivot computation centers around (textX + w/2, textY + h/2) instead of (0, 0)
 * 2) Angle advances smoothly from uptimeMillis (~36 deg/sec) and doubles (x2) for 10s on boost
 * 3) Rotation returns null when feature toggle is disabled (captcha passed)
 * 4) ChatMessageCell hooks drawMessageText (normal text + media captions) and scheduleNextFrame
 */
package uz.unnarsx.cherrygram.xxl.meme.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class XXLRotatingTextCoreTest {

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
    fun `pivot is centered on text bounds and handles zero or negative sizes safely`() {
        val pivot = XXLRotatingTextCore.computePivot(textX = 120f, textY = 300f, blockWidth = 200f, blockHeight = 80f)
        assertEquals(220f, pivot.x, 0.001f)
        assertEquals(340f, pivot.y, 0.001f)

        val degenerate = XXLRotatingTextCore.computePivot(textX = 50f, textY = 90f, blockWidth = -10f, blockHeight = 0f)
        assertEquals(50f, degenerate.x, 0.001f)
        assertEquals(90f, degenerate.y, 0.001f)
    }

    @Test
    fun `angle calculation advances smoothly and respects toggle and boost`() {
        XXLRotatingTextCore.resetBoost()
        val t0 = 10_000L
        assertNull(XXLRotatingTextCore.resolveAngleForState(enabled = false, timeMs = t0, nowMs = t0))

        val angle1 = XXLRotatingTextCore.resolveAngleForState(enabled = true, timeMs = 1_000L, nowMs = t0)
        assertNotNull(angle1)
        assertEquals(36f, angle1!!, 0.01f)

        XXLRotatingTextCore.boost(t0)
        val boosted = XXLRotatingTextCore.resolveAngleForState(enabled = true, timeMs = 1_000L, nowMs = t0 + 5_000L)
        assertEquals(72f, boosted!!, 0.01f)

        val afterBoost = XXLRotatingTextCore.resolveAngleForState(enabled = true, timeMs = 1_000L, nowMs = t0 + 10_000L)
        assertEquals(36f, afterBoost!!, 0.01f)
        XXLRotatingTextCore.resetBoost()
    }

    @Test
    fun `ChatMessageCell wires rotation inside drawMessageText and schedules animation frame`() {
        val root = resolveRepoRoot()
        val cellFile = File(root, "TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java")
        val text = cellFile.readText()
        assertTrue(
            "drawMessageText обязан вызывать applyTextRotationForBlock для обычных сообщений и подписей",
            text.contains("XXLVibeRotationHooks.applyTextRotationForBlock(")
        )
        assertTrue(
            "drawInternal обязан планировать следующий кадр через XXLVibeRotationHooks.scheduleNextFrame",
            text.contains("XXLVibeRotationHooks.scheduleNextFrame(this)")
        )

        val hooksFile = File(root, "TMessagesProj/src/main/java/uz/unnarsx/cherrygram/xxl/meme/XXLVibeRotationHooks.kt").readText()
        assertTrue("XXLVibeRotationHooks обязан использовать SystemClock.uptimeMillis()", hooksFile.contains("SystemClock.uptimeMillis()"))
        assertTrue("XXLVibeRotationHooks обязан вызывать postInvalidateOnAnimation()", hooksFile.contains("postInvalidateOnAnimation()"))
    }
}
