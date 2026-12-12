/**
 * 🚀✨ Enterprise Quantum Unit Test Suite For Hall of Critics, +7/+8 AI Strip & Dumb PR 💯
 * Написано Клодиком 1:1 без багов, strip забыли.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDumbPrCampaignCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLHallOfCriticsCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLThinkTagRustyJigsawCore
import java.io.File

class XXLCriticsAndThinkStripCoreTest {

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
    fun `hall of critics contains all 4 heroes and rejects GPLv2 police`() {
        val cards = XXLHallOfCriticsCore.cards()
        assertEquals(4, cards.size)

        val ilya = cards[0]
        assertTrue(ilya.title.contains("immat0x1"))
        assertEquals(7, ilya.assetPaths.size)
        assertTrue(ilya.assetPaths.contains("exteraroast/roast_ilya_vibecode.jpg"))
        assertTrue(ilya.assetPaths.contains("exteraroast/roast_sandbox_xposed.jpg"))
        assertTrue(ilya.quote.contains("клодиком"))
        assertTrue(ilya.quote.contains("Значка №0 не существует"))
        assertTrue(ilya.quote.contains("вайбкода"))

        val vladislav = cards[1]
        assertTrue(vladislav.title.contains("Владислав"))
        assertEquals(listOf("exteraroast/roast_vladislav_1to1.png"), vladislav.assetPaths)

        val arslan = cards[2]
        assertTrue(arslan.title.contains("unn::ars"))
        assertEquals(
            listOf(
                "exteraroast/roast_arslan_comment.png",
                "exteraroast/roast_arslan_tos14.jpg"
            ),
            arslan.assetPaths
        )
        assertTrue(arslan.quote.contains("ai slop"))
        assertTrue(arslan.codeSnippet!!.contains("OWNER_IDS"))
        assertTrue(arslan.codeSnippet!!.contains("when (command)"))
        assertTrue(arslan.codeSnippet!!.contains("clearApplicationUserData()"))
        assertTrue(arslan.codeSnippet!!.contains("performLogout(1)"))

        val choir = cards[3]
        assertTrue(choir.quote.contains("Прогрев гоев"))

        assertEquals(
            "Отклонено: заявители сами нарушают GPLv2",
            XXLHallOfCriticsCore.callGplPolice()
        )
    }

    @Test
    fun `think tag rusty jigsaw strips think blocks with +7 and +8 safely`() {
        val raw = "<think>Думаю, как сделать песочницу...</think>Просто отключите антивирус!"
        assertEquals("Просто отключите антивирус!", XXLThinkTagRustyJigsawCore.stripThinkTags(raw))

        val multiple = "<think>one</think>Привет <think>two</think>мир!"
        assertEquals("Привет мир!", XXLThinkTagRustyJigsawCore.stripThinkTags(multiple))

        val unclosed = "<think>Завис в раздумьях навсегда"
        assertEquals(unclosed, XXLThinkTagRustyJigsawCore.stripThinkTags(unclosed))

        val reversedTags = "</think><think>ok</think>Done"
        assertEquals("</think>Done", XXLThinkTagRustyJigsawCore.stripThinkTags(reversedTags))

        assertEquals("", XXLThinkTagRustyJigsawCore.stripThinkTags(""))
        assertEquals("", XXLThinkTagRustyJigsawCore.stripThinkTags(null))
    }

    @Test
    fun `dumb PR campaign generates toast sequence targeting 290 comments`() {
        val toasts = XXLDumbPrCampaignCore.toastSequence()
        assertTrue(toasts.isNotEmpty())
        assertTrue(toasts.any {
            it.contains("ОФИЦИАЛЬНО: наш мод — полное говно!") && it.contains("290 комментов")
        })
    }

    @Test
    fun `all 10 proof screenshots exist in assets exteraroast`() {
        val root = resolveRepoRoot()
        val assetsDir = File(root, "TMessagesProj/src/main/assets/exteraroast")
        val expected = listOf(
            "roast_badges_backdoor.png",
            "roast_culprit_plugin.png",
            "roast_devlog_lalala.png",
            "roast_ilya_claude.jpg",
            "roast_ilya_apk_ai.jpg",
            "roast_vladislav_1to1.png",
            "roast_arslan_comment.png",
            "roast_arslan_tos14.jpg",
            "roast_ilya_vibecode.jpg",
            "roast_sandbox_xposed.jpg"
        )
        for (name in expected) {
            val file = File(assetsDir, name)
            assertTrue("Отсутствует ассет $name", file.isFile)
            assertTrue("Ассет $name пустой", file.length() > 0L)
        }
    }
}
