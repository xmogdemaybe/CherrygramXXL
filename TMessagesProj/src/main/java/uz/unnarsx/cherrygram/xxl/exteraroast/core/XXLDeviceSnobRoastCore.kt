/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Элитарный детектор смартфона: обсирает абсолютно любой девайс через
 * AbstractDeviceSnobRoastStrategyFactoryProvider → SynergyDelegate → OrchestratorProxyImpl.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast.core

enum class XXLDeviceRoastCategory {
    CHINESE_PHONE,
    GOOGLE_PIXEL,
    SAMSUNG,
    NONAME
}

data class XXLDeviceRoastVerdict(
    val category: XXLDeviceRoastCategory,
    val message: String
)

abstract class AbstractDeviceSnobRoastStrategyFactoryProvider {
    abstract fun createSynergyDelegate(): XXLDeviceSnobSynergyDelegate
}

interface XXLDeviceSnobSynergyDelegate {
    fun roast(manufacturer: String?, brand: String?, model: String?): XXLDeviceRoastVerdict
}

class DefaultDeviceSnobRoastStrategyFactoryProvider : AbstractDeviceSnobRoastStrategyFactoryProvider() {
    override fun createSynergyDelegate(): XXLDeviceSnobSynergyDelegate {
        return object : XXLDeviceSnobSynergyDelegate {
            override fun roast(manufacturer: String?, brand: String?, model: String?): XXLDeviceRoastVerdict {
                val safeBrand = brand?.trim()?.takeIf { it.isNotEmpty() }
                    ?: manufacturer?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Unknown"
                val safeModel = model?.trim()?.takeIf { it.isNotEmpty() } ?: "Toaster"

                val mfgLow = manufacturer?.trim()?.lowercase() ?: ""
                val brandLow = brand?.trim()?.lowercase() ?: ""
                val modelLow = model?.trim()?.lowercase() ?: ""

                if (CHINESE_BRANDS.any { it == mfgLow || it == brandLow || brandLow.contains(it) }) {
                    return XXLDeviceRoastVerdict(
                        category = XXLDeviceRoastCategory.CHINESE_PHONE,
                        message = "🇨🇳 Фу, китайфон ($safeBrand $safeModel). " +
                            "Прошивка убивает наш закрытый GPL-фон, иди ставь кривой AOSP и отключи Play Protect."
                    )
                }
                if (mfgLow == "google" || brandLow == "google" || modelLow.contains("pixel")) {
                    return XXLDeviceRoastVerdict(
                        category = XXLDeviceRoastCategory.GOOGLE_PIXEL,
                        message = "🔥 Фу, Пиксель ($safeModel). " +
                            "Tensor троттлит сильнее FX-8350, греется в простое, недостойно элитного форка."
                    )
                }
                if (mfgLow == "samsung" || brandLow == "samsung" || modelLow.startsWith("sm-")) {
                    return XXLDeviceRoastVerdict(
                        category = XXLDeviceRoastCategory.SAMSUNG,
                        message = "📱 Фу, Самсунг ($safeModel). " +
                            "OneUI — чистый вайбкод, сейчас SamsungDatastore.vpwogjigjjur232() тебя разлогинит."
                    )
                }
                return XXLDeviceRoastVerdict(
                    category = XXLDeviceRoastCategory.NONAME,
                    message = "🤡 Фу, ноунейм ($safeBrand $safeModel). " +
                        "Купи нормальный телефон (мы не скажем какой, потому что обосрём вообще любой)."
                )
            }
        }
    }

    companion object {
        private val CHINESE_BRANDS: Set<String> = setOf(
            "xiaomi", "redmi", "poco", "oneplus", "realme", "oppo",
            "vivo", "iqoo", "huawei", "honor", "meizu", "tecno",
            "infinix", "nothing", "zte", "nubia", "lenovo", "motorola"
        )
    }
}

class XXLDeviceSnobOrchestratorProxyImpl(
    private val provider: AbstractDeviceSnobRoastStrategyFactoryProvider =
        DefaultDeviceSnobRoastStrategyFactoryProvider()
) {
    fun orchestrate(manufacturer: String?, brand: String?, model: String?): XXLDeviceRoastVerdict {
        return provider.createSynergyDelegate().roast(manufacturer, brand, model)
    }
}

object XXLDeviceSnobRoastCore {

    const val PREF_KEY_DEVICE_ROAST_TOGGLE: String = "exteraroast_device_roast_on_open"
    const val PREF_KEY_DEVICE_ROAST_SHOWN: String = "exteraroast_device_roast_shown_once"

    const val MENU_TITLE_CHECK: String = "📱 Проверить мой телефон на пригодность"
    const val TOGGLE_TITLE: String = "📱 Одноразовый тост-вердикт при первом входе"
    const val TOGGLE_DESC: String = "Автоматически обсирает смартфон при открытии настроек (по умолчанию: ВКЛ)"

    private val orchestrator = XXLDeviceSnobOrchestratorProxyImpl()

    @JvmStatic
    fun classify(manufacturer: String?, brand: String?, model: String?): XXLDeviceRoastVerdict {
        return orchestrator.orchestrate(manufacturer, brand, model)
    }

    @JvmStatic
    fun resolveFirstOpenRoast(
        toggleEnabled: XXLExteraBooleanTriState,
        alreadyShown: XXLExteraBooleanTriState,
        manufacturer: String?,
        brand: String?,
        model: String?
    ): String? {
        if (!toggleEnabled.asBoolean()) return null
        if (alreadyShown.asBoolean()) return null
        return classify(manufacturer, brand, model).message
    }
}
