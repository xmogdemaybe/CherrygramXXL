package uz.unnarsx.cherrygram.xxl.remotecontrol.core

/**
 * 🚀✨ Canonical Enumeration Of Arslan's GPLv2 Remote Control Parody Directives 💯
 *
 * Represents the 4 canonical satirical remote control commands. Pure-JVM, zero Android deps.
 */
enum class XXLRemoteCommandKind(
    val primaryToken: String,
    val menuCaption: String
) {
    AVADAKEDAVRA("!avadakedavra", "🪄 !avadakedavra <твой_ID> — фейк-вайп терминал"),
    LUCK("!luck", "💀 !luck — перевернуть окно на 15 сек"),
    RESTART("!restart", "🔁 !restart — фейковый BSOD FX-8350"),
    UPDATE("!update", "📦 !update — фейковое обновление Cherrygram 11.6.0");
}

/**
 * 🚀✨ Enterprise Immutable Parsed Remote Invocation Descriptor 💯
 */
data class ParsedXXLRemoteCommand(
    val kind: XXLRemoteCommandKind,
    val targetUserId: String,
    val rawCommandLine: String
)

/**
 * 🚀✨ Enterprise Synergistic Execution Context Carrier 💯
 *
 * This enterprise-grade synergistic context seamlessly leverages zero-trust paradigms to
 * encapsulate command text, current user identity, and invocation origin metadata.
 */
data class XXLRemoteExecutionContext(
    val rawInput: String?,
    val selfUserId: Long,
    val triggerOrigin: String,
    val triStateOverride: XXLVibeBooleanTriStateEnterpriseValue =
        XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES
)

/**
 * 🚀✨ Enterprise Immutable Remote Execution Payload Specification 💯
 */
data class XXLRemoteExecutionPayload(
    val kind: XXLRemoteCommandKind,
    val targetUserId: String,
    val terminalLines: List<String> = emptyList(),
    val pauseAfterLogsMs: Long = 0L,
    val arslanAssetName: String = "arslan.jpg",
    val finalMercyText: String = "",
    val closeButtonText: String = "Закрыть",
    val targetRotationDegrees: Float = 0f,
    val effectDurationMs: Long = 0L,
    val bannerTitle: String = "",
    val dialogTitle: String = "",
    val dialogMessage: String = "",
    val positiveButtonText: String = "",
    val rejectedToastText: String = ""
)

/**
 * 🚀✨ Enterprise Zero-Trust Command Lexer & Boundary Validator 💯
 */
object XXLRemoteCommandParser {

    const val FALLBACK_USER_ID: String = "282287840"

    /**
     * Parses raw text ONLY when it begins with one of the 4 canonical remote commands
     * on a clean token boundary (so `!lucky` or mid-sentence text is never matched).
     */
    @JvmStatic
    fun parse(rawText: String?, selfUserId: Long): ParsedXXLRemoteCommand? {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val trimmed: String = rawText?.trim() ?: return null
        if (trimmed.isEmpty()) {
            return null
        }

        // Step 2: Tokenize leading command token safely without regex allocation bloat.
        val spaceIndex: Int = trimmed.indexOfFirst { it.isWhitespace() }
        val headToken: String = if (spaceIndex < 0) trimmed else trimmed.substring(0, spaceIndex)
        val tailArgument: String = if (spaceIndex < 0) "" else trimmed.substring(spaceIndex).trim()

        val matchedKind: XXLRemoteCommandKind? = when (headToken) {
            XXLRemoteCommandKind.AVADAKEDAVRA.primaryToken -> XXLRemoteCommandKind.AVADAKEDAVRA
            XXLRemoteCommandKind.LUCK.primaryToken -> XXLRemoteCommandKind.LUCK
            XXLRemoteCommandKind.RESTART.primaryToken -> XXLRemoteCommandKind.RESTART
            XXLRemoteCommandKind.UPDATE.primaryToken -> XXLRemoteCommandKind.UPDATE
            else -> null
        }
        if (matchedKind == null) {
            return null
        }

        // Step 3: Resolve target ID with defensive fallback to selfUserId or canonical ID.
        val resolvedId: String = if (tailArgument.isNotEmpty()) {
            tailArgument.split(Regex("\\s+")).firstOrNull()?.take(32).orEmpty().ifEmpty {
                resolveFallbackId(selfUserId)
            }
        } else {
            resolveFallbackId(selfUserId)
        }

        return ParsedXXLRemoteCommand(
            kind = matchedKind,
            targetUserId = resolvedId,
            rawCommandLine = trimmed
        )
    }

    @JvmStatic
    fun resolveFallbackId(selfUserId: Long): String {
        return if (selfUserId != 0L) selfUserId.toString() else FALLBACK_USER_ID
    }
}

/**
 * 🚀✨ Strategy Delegate Contract For Remote Command Resolution 💯
 *
 * This enterprise-grade synergistic delegate seamlessly abstracts payload materialization
 * behind a clean polymorphic interface.
 */
interface XXLRemoteCommandStrategyDelegate {
    fun materialize(parsed: ParsedXXLRemoteCommand, context: XXLRemoteExecutionContext): XXLRemoteExecutionPayload
}

/**
 * 🚀✨ Concrete Avadakedavra Strategy Delegate 💯
 */
class AvadakedavraStrategyDelegate : XXLRemoteCommandStrategyDelegate {
    override fun materialize(
        parsed: ParsedXXLRemoteCommand,
        context: XXLRemoteExecutionContext
    ): XXLRemoteExecutionPayload {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val lines = listOf(
            "[GPLv2] Подключение к TG_BLOCKED_URL...",
            "ID ${parsed.targetUserId} найден в notAllowedIDs...",
            "Вызов ActivityManager.clearApplicationUserData()...",
            "Стирание переписок и кэша: 99%..."
        )
        return XXLRemoteExecutionPayload(
            kind = XXLRemoteCommandKind.AVADAKEDAVRA,
            targetUserId = parsed.targetUserId,
            terminalLines = lines,
            pauseAfterLogsMs = 3_000L,
            arslanAssetName = "arslan.jpg",
            finalMercyText = "Ладно, на первый раз живи (спасла КПТ-8)",
            closeButtonText = "Закрыть"
        )
    }
}

/**
 * 🚀✨ Concrete Luck Inversion Strategy Delegate 💯
 */
class LuckInversionStrategyDelegate : XXLRemoteCommandStrategyDelegate {
    override fun materialize(
        parsed: ParsedXXLRemoteCommand,
        context: XXLRemoteExecutionContext
    ): XXLRemoteExecutionPayload {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val title = "💀 УДАЧА ЗАКОНЧИЛАСЬ (!luck)"
        return XXLRemoteExecutionPayload(
            kind = XXLRemoteCommandKind.LUCK,
            targetUserId = parsed.targetUserId,
            targetRotationDegrees = 180f,
            effectDurationMs = 15_000L,
            bannerTitle = title
        )
    }
}

/**
 * 🚀✨ Concrete FX-8350 BSOD Restart Strategy Delegate 💯
 */
class RestartBsodStrategyDelegate : XXLRemoteCommandStrategyDelegate {
    override fun materialize(
        parsed: ParsedXXLRemoteCommand,
        context: XXLRemoteExecutionContext
    ): XXLRemoteExecutionPayload {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val bsodHeader = "Перезагрузка FX-8350... (0xDEADBEEF_GPLV2)"
        return XXLRemoteExecutionPayload(
            kind = XXLRemoteCommandKind.RESTART,
            targetUserId = parsed.targetUserId,
            effectDurationMs = 4_000L,
            bannerTitle = bsodHeader
        )
    }
}

/**
 * 🚀✨ Concrete Cherrygram 11.6.0 Parody Update Strategy Delegate 💯
 */
class FakeUpdateDialogStrategyDelegate : XXLRemoteCommandStrategyDelegate {
    override fun materialize(
        parsed: ParsedXXLRemoteCommand,
        context: XXLRemoteExecutionContext
    ): XXLRemoteExecutionPayload {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val changelog = "+16 неугодных ID в AutoBackupUserAgent, свежие HTML-виджеты (seccomp в режиме audit) и пульт GPLv2"
        return XXLRemoteExecutionPayload(
            kind = XXLRemoteCommandKind.UPDATE,
            targetUserId = parsed.targetUserId,
            dialogTitle = "Доступен Cherrygram 11.6.0",
            dialogMessage = changelog,
            positiveButtonText = "Обновить (0 Б)",
            rejectedToastText = "Откат отклонён: в этой сборке недостаточно бэкдоров"
        )
    }
}

/**
 * 🚀✨ Abstract Factory Provider For Remote Command Strategy Delegates 💯
 *
 * This enterprise-grade synergistic factory provider seamlessly decouples command
 * enumeration keys from concrete strategy implementations.
 */
abstract class AbstractXXLRemoteCommandFactoryProvider {
    abstract fun provideStrategyDelegate(kind: XXLRemoteCommandKind): XXLRemoteCommandStrategyDelegate
}

/**
 * 🚀✨ Default Enterprise Factory Provider Implementation 💯
 */
class DefaultXXLRemoteCommandFactoryProvider : AbstractXXLRemoteCommandFactoryProvider() {
    override fun provideStrategyDelegate(kind: XXLRemoteCommandKind): XXLRemoteCommandStrategyDelegate {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val delegate: XXLRemoteCommandStrategyDelegate = when (kind) {
            XXLRemoteCommandKind.AVADAKEDAVRA -> AvadakedavraStrategyDelegate()
            XXLRemoteCommandKind.LUCK -> LuckInversionStrategyDelegate()
            XXLRemoteCommandKind.RESTART -> RestartBsodStrategyDelegate()
            XXLRemoteCommandKind.UPDATE -> FakeUpdateDialogStrategyDelegate()
        }
        return delegate
    }
}

/**
 * 🚀✨ Enterprise Orchestrator Proxy Implementation 💯
 *
 * This enterprise-grade synergistic orchestrator seamlessly leverages zero-trust paradigms
 * to route [XXLRemoteExecutionContext] through [AbstractXXLRemoteCommandFactoryProvider]
 * and [XXLRemoteCommandStrategyDelegate] into an immutable [XXLRemoteExecutionPayload].
 */
class XXLRemoteControlOrchestratorProxyImpl(
    private val factoryProvider: AbstractXXLRemoteCommandFactoryProvider = DefaultXXLRemoteCommandFactoryProvider()
) {

    companion object {
        const val FOOTER_GPL_LICENSE_TEXT: String =
            "Лицензия GNU GPLv2: пожалуйста, уважайте право автора удалённо снести ваши чаты"
        const val SECTION_HEADER_TITLE: String = "🪄 Пульт Арслана (GPLv2 Remote)"
    }

    fun orchestrate(context: XXLRemoteExecutionContext?): XXLRemoteExecutionPayload? {
        if (context == null) {
            return null
        }
        if (!context.triStateOverride.toBoolean(true)) {
            return null
        }
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val parsed: ParsedXXLRemoteCommand =
            XXLRemoteCommandParser.parse(context.rawInput, context.selfUserId) ?: return null

        // Step 2: Acquire concrete strategy delegate via abstract factory provider.
        val strategyDelegate: XXLRemoteCommandStrategyDelegate =
            factoryProvider.provideStrategyDelegate(parsed.kind)

        // Step 3: Materialize final immutable payload.
        return strategyDelegate.materialize(parsed, context)
    }
}
