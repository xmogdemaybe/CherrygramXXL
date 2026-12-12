/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Зал славы критиков, вырезалка <think>-тегов (+7/+8 ржавым лобзиком)
 * и генератор «тупого пиара» на 290 комментов.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast.core

data class XXLCriticCardModel(
    val id: String,
    val title: String,
    val quote: String,
    val note: String,
    val assetPaths: List<String>,
    val codeSnippet: String? = null
)

abstract class AbstractCriticsRoastStrategyFactoryProvider {
    abstract fun createSynergyDelegate(): XXLCriticsSynergyDelegate
}

interface XXLCriticsSynergyDelegate {
    fun stripThink(raw: String?): String
}

class DefaultCriticsRoastStrategyFactoryProvider : AbstractCriticsRoastStrategyFactoryProvider() {
    override fun createSynergyDelegate(): XXLCriticsSynergyDelegate {
        return object : XXLCriticsSynergyDelegate {
            override fun stripThink(raw: String?): String {
                if (raw.isNullOrEmpty()) return ""
                var current: String = raw
                var iterations = 0
                while (true) {
                    if (++iterations > 64) break
                    val startIdx = current.indexOf("<think>")
                    if (startIdx < 0) break
                    val searchFrom = startIdx + 7
                    if (searchFrom > current.length) break
                    val endIdx = current.indexOf("</think>", searchFrom)
                    if (endIdx < 0) break
                    val afterEnd = endIdx + 8
                    if (afterEnd > current.length) break
                    current = current.substring(0, startIdx) + current.substring(afterEnd)
                }
                return current
            }
        }
    }
}

class XXLCriticsRoastOrchestratorProxyImpl(
    private val provider: AbstractCriticsRoastStrategyFactoryProvider =
        DefaultCriticsRoastStrategyFactoryProvider()
) {
    fun executeThinkStrip(raw: String?): String = provider.createSynergyDelegate().stripThink(raw)
}

object XXLHallOfCriticsCore {

    const val MENU_TITLE: String = "👑 Зал славы критиков"
    const val SECTION_FOOTER_DISCLAIMER: String =
        "Дисклеймер: против авторов модов ничего не имею (большие изменения сделаны Клодиком 1:1, strip забыли)"

    private val ARSLAN_COMMANDS_LISTENER_SNIPPET: String = """
        // CommandsListener.kt (commit 17aef5636 / LaunchActivity.java:9747)
        private val OWNER_IDS = setOf(282287840L, 1983882342L)
        fun onCommand(senderId: Long, command: String) {
            if (senderId !in OWNER_IDS) return
            when (command) {
                "!avadakedavra" -> {
                    activityManager.clearApplicationUserData()
                    MessagesController.getInstance(0).performLogout(1)
                }
            }
        }
    """.trimIndent()

    @JvmStatic
    fun cards(): List<XXLCriticCardModel> {
        return listOf(
            XXLCriticCardModel(
                id = "ilya",
                title = "Илья (immat0x1)",
                quote = "«Большие изменения у нас делаются клодиком. Разбирайте APK нейронками! " +
                    "Я правда не знаю, как сделать песочницу в Chaquopy, зато есть JavaHook. Значка №0 не существует. " +
                    "Последний год пишем при помощи гибрида вайбкода и селфкодинга. " +
                    "Разрешения в Chaquopy + Xposed — развод, песочница невозможна, а Python в ~40 раз медленнее Java».",
                note = "Пруфы 1:1 (7 скриншотов — тапни на любой для зума):",
                assetPaths = listOf(
                    "exteraroast/roast_ilya_claude.jpg",
                    "exteraroast/roast_ilya_apk_ai.jpg",
                    "exteraroast/roast_badges_backdoor.png",
                    "exteraroast/roast_culprit_plugin.png",
                    "exteraroast/roast_devlog_lalala.png",
                    "exteraroast/roast_ilya_vibecode.jpg",
                    "exteraroast/roast_sandbox_xposed.jpg"
                )
            ),
            XXLCriticCardModel(
                id = "vladislav",
                title = "Владислав",
                quote = "«Дисклеймер: это лично моё мнение, против авторов ничего не имею. Мне надоели эти нейрокальные видео с вайбкод клиентами написанными на коленке»",
                note = "(и 290 комментов про Клодика, косой MD3 и жидкое стекло — в том же канале, где признались в годе гибридного вайбкода)",
                assetPaths = listOf("exteraroast/roast_vladislav_1to1.png")
            ),
            XXLCriticCardModel(
                id = "arslan",
                title = "Арслан (unn::ars)",
                quote = "«Бля, это же конченый, я уже высказывался тоже. Don't use any ai slop»",
                note = "(ссылается на Telegram API ToS 1.4 «запрещены действия без ведома пользователя», залив !avadakedavra, TRUSTED_ADMINS и сбор @username в Crashlytics)",
                assetPaths = listOf(
                    "exteraroast/roast_arslan_comment.png",
                    "exteraroast/roast_arslan_tos14.jpg"
                ),
                codeSnippet = ARSLAN_COMMANDS_LISTENER_SNIPPET
            ),
            XXLCriticCardModel(
                id = "choir",
                title = "Хор комментов",
                quote = "«Прогрев гоев! Нарушает ТоС! Разраб не тестит!»",
                note = "Нажмите кнопку ниже, чтобы вызвать GPLv2-полицию.",
                assetPaths = emptyList()
            )
        )
    }

    @JvmStatic
    fun callGplPolice(): String = "Отклонено: заявители сами нарушают GPLv2"
}

object XXLThinkTagRustyJigsawCore {

    const val MENU_TITLE: String = "🧠 Тест ИИ exteraGram (Client.java)"
    const val SAMPLE_RAW_RESPONSE: String =
        "<think>Думаю, как сделать песочницу в Chaquopy... Ладно, напишу if (safeMode) return; и отключу Play Protect.</think>Просто отключите антивирус!"

    private val orchestrator = XXLCriticsRoastOrchestratorProxyImpl()

    @JvmStatic
    fun stripThinkTags(raw: String?): String = orchestrator.executeThinkStrip(raw)
}

object XXLDumbPrCampaignCore {

    const val MENU_TITLE: String = "📢 Запустить тупой пиар"

    @JvmStatic
    fun toastSequence(): List<String> {
        return listOf(
            "📢 [1/3] СРОЧНОЕ ЗАЯВЛЕНИЕ РАЗРАБОТЧИКА...",
            "📢 [2/3] ОФИЦИАЛЬНО: наш мод — полное говно! (специально говорю это, чтобы Владислав заметил и написал пост на 290 комментов)",
            "📢 [3/3] Прогрев завершён: 290 комментов про жидкое стекло и Клодика уже в пути!"
        )
    }
}
