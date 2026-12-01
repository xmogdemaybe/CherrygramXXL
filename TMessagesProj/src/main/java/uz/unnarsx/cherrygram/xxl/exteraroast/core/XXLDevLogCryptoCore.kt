/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Enterprise-ядро для DevLog (lalalalala), InvisibleEncryptor (криптография пробелами)
 * и аудита OLLVM + LSParanoid без strip.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast.core

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

enum class XXLDevLogPhase {
    BEGGING_REACTIONS,
    OPENED_GPLV2,
    REARCHIVED
}

data class XXLDevLogSnapshot(
    val daysWithoutUpdates: Int,
    val reactions: Int,
    val phase: XXLDevLogPhase,
    val statusText: String
)

abstract class AbstractDevLogCryptoStrategyFactoryProvider {
    abstract fun createSynergyDelegate(): XXLDevLogCryptoSynergyDelegate
}

interface XXLDevLogCryptoSynergyDelegate {
    fun buildAuditBanner(): String
}

class DefaultDevLogCryptoStrategyFactoryProvider : AbstractDevLogCryptoStrategyFactoryProvider() {
    override fun createSynergyDelegate(): XXLDevLogCryptoSynergyDelegate {
        return object : XXLDevLogCryptoSynergyDelegate {
            override fun buildAuditBanner(): String = XXLOllvmAuditCore.runStringsAudit()
        }
    }
}

class XXLDevLogCryptoOrchestratorProxyImpl(
    private val provider: AbstractDevLogCryptoStrategyFactoryProvider =
        DefaultDevLogCryptoStrategyFactoryProvider()
) {
    fun executeAudit(): String = provider.createSynergyDelegate().buildAuditBanner()
}

class XXLDevLogReactionStateMachine {

    val daysWithoutUpdates: Int = 147
    var reactions: Int = 0
        private set
    var phase: XXLDevLogPhase = XXLDevLogPhase.BEGGING_REACTIONS
        private set

    fun snapshot(): XXLDevLogSnapshot {
        val text = when (phase) {
            XXLDevLogPhase.BEGGING_REACTIONS ->
                "Дней без обновлений: $daysWithoutUpdates (мы не вайбкод, мы полируем)\n" +
                    "Давайте 2000 🔥 и сольем ещё что-то (сейчас: $reactions / 2000)"
            XXLDevLogPhase.OPENED_GPLV2 ->
                "✅ Репо открыто по GNU GPLv2 (реакций: $reactions)! Успейте склонировать за 2.5 сек..."
            XXLDevLogPhase.REARCHIVED ->
                "🔒 Снова ЗААРХИВИРОВАНО (команда недовольна). Идите разбирайте APK нейронкой!"
        }
        return XXLDevLogSnapshot(
            daysWithoutUpdates = daysWithoutUpdates,
            reactions = reactions,
            phase = phase,
            statusText = text
        )
    }

    fun boostReactions(delta: Int = 200): XXLDevLogSnapshot {
        if (phase == XXLDevLogPhase.REARCHIVED) {
            reactions = 0
            phase = XXLDevLogPhase.BEGGING_REACTIONS
        }
        reactions += delta.coerceAtLeast(0)
        if (reactions >= 2000 && phase == XXLDevLogPhase.BEGGING_REACTIONS) {
            phase = XXLDevLogPhase.OPENED_GPLV2
        }
        return snapshot()
    }

    fun completeRearchiveTimer(): XXLDevLogSnapshot {
        if (phase == XXLDevLogPhase.OPENED_GPLV2) {
            phase = XXLDevLogPhase.REARCHIVED
        }
        return snapshot()
    }
}

object XXLInvisibleSpaceEncryptorCore {

    private const val BIT_ZERO: Char = '\u2001'
    private const val BIT_ONE: Char = '\u2002'
    private const val BYTE_SEP: Char = '\u200c'

    const val DEFAULT_YANDEX_SECRET: String = "yandex_maps_api_key=vibe_1488_em_quad"
    const val DISCLAIMER_CAPTION: String =
        "Бэкапы и Яндекс.Карты спрятаны в пробелы! (P.S. APP_ID и APP_HASH всё ещё лежат открыто в BuildConfig.java)"

    @JvmStatic
    fun encrypt(plainText: String?): String {
        if (plainText.isNullOrEmpty()) return ""
        return try {
            val bytes = plainText.toByteArray(StandardCharsets.UTF_8)
            val sb = StringBuilder(bytes.size * 9)
            bytes.forEachIndexed { idx, byteVal ->
                val unsigned = byteVal.toInt() and 0xFF
                for (bit in 7 downTo 0) {
                    val isOne = ((unsigned ushr bit) and 1) == 1
                    sb.append(if (isOne) BIT_ONE else BIT_ZERO)
                }
                if (idx < bytes.lastIndex) {
                    sb.append(BYTE_SEP)
                }
            }
            sb.toString()
        } catch (ignored: Throwable) {
            ""
        }
    }

    @JvmStatic
    fun decrypt(encodedText: String?): String {
        if (encodedText.isNullOrEmpty()) return ""
        return try {
            val out = ByteArrayOutputStream()
            val chunks = encodedText.split(BYTE_SEP)
            for (chunk in chunks) {
                if (chunk.length != 8) return ""
                var value = 0
                for (ch in chunk) {
                    value = value shl 1
                    when (ch) {
                        BIT_ONE -> value = value or 1
                        BIT_ZERO -> {}
                        else -> return ""
                    }
                }
                out.write(value)
            }
            String(out.toByteArray(), StandardCharsets.UTF_8)
        } catch (ignored: Throwable) {
            ""
        }
    }
}

object XXLOllvmAuditCore {

    const val MENU_TITLE: String = "📜 DevLog & Enterprise-Криптография"
    const val ASSET_DEVLOG_LALALA: String = "exteraroast/roast_devlog_lalala.png"

    @JvmStatic
    fun runStringsAudit(): String {
        return buildString {
            appendLine("$ strings lib/arm64-v8a/metadata_parser.so | grep -E 'ollvm|LSParanoid|sdk'")
            appendLine("LSParanoid: ВКЛ")
            appendLine("OLLVM Control Flow Flattening: ВКЛ")
            appendLine("Забытый strip: ОБНАРУЖЕН (luluovo1/ollvm-ndk30 + все пути SDK на блюдечке)")
            appendLine("/home/builder/Android/Sdk/ndk/30.0.1488/toolchains/luluovo1/ollvm-ndk30/bin/clang++")
            append("Написано Клодиком 1:1 без багов, strip забыли.")
        }
    }
}
