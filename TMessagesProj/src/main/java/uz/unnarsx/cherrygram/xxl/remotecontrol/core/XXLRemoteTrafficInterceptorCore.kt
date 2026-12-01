package uz.unnarsx.cherrygram.xxl.remotecontrol.core

import java.util.concurrent.atomic.AtomicLong

/**
 * 🚀✨ Enterprise-Grade Zero-Trust Remote Traffic Interceptor & Shield Core 💯
 *
 * This enterprise-grade synergistic traffic analyzer seamlessly intercepts outgoing
 * remote directives BEFORE network transmission and neutralizes hostile incoming
 * GPLv2 commands behind a KPT-8 thermal paste shield.
 */
class XXLRemoteTrafficInterceptorCore {

    data class IncomingShieldVerdict(
        val detectedCommand: XXLRemoteCommandKind,
        val reflectedCount: Long,
        val shieldBannerText: String
    )

    private val reflectedAttacks: AtomicLong = AtomicLong(0L)

    companion object {
        const val PREF_KEY_INTERCEPT_ENABLED: String = "XXL_REMOTE_CONTROL_INTERCEPT_ENABLED"
        const val TOGGLE_TITLE: String = "🛡️ Перехват команд !luck/!avadakedavra в чатах"
        const val TOGGLE_DESC: String = "Исходящие перехватываются до сети; входящие отбиваются щитом КПТ-8"

        private val INCOMING_BOUNDARY_PATTERNS: List<Pair<XXLRemoteCommandKind, Regex>> = listOf(
            XXLRemoteCommandKind.AVADAKEDAVRA to Regex("(?<!\\S)!avadakedavra(?=\\s|\$|[!.,?])"),
            XXLRemoteCommandKind.LUCK to Regex("(?<!\\S)!luck(?=\\s|\$|[!.,?])"),
            XXLRemoteCommandKind.RESTART to Regex("(?<!\\S)!restart(?=\\s|\$|[!.,?])"),
            XXLRemoteCommandKind.UPDATE to Regex("(?<!\\S)!update(?=\\s|\$|[!.,?])")
        )
    }

    fun shouldInterceptOutgoing(
        rawText: String?,
        enabled: XXLVibeBooleanTriStateEnterpriseValue
    ): Boolean {
        if (!enabled.toBoolean(true)) {
            return false
        }
        return XXLRemoteCommandParser.parse(rawText, 0L) != null
    }

    fun inspectOutgoing(
        rawText: String?,
        selfUserId: Long,
        enabled: XXLVibeBooleanTriStateEnterpriseValue
    ): ParsedXXLRemoteCommand? {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val isActive: Boolean = enabled.toBoolean(true)
        if (!isActive) {
            return null
        }
        return XXLRemoteCommandParser.parse(rawText, selfUserId)
    }

    fun inspectIncoming(
        rawText: String?,
        isOutgoing: Boolean,
        enabled: XXLVibeBooleanTriStateEnterpriseValue
    ): IncomingShieldVerdict? {
        if (!enabled.toBoolean(true) || isOutgoing) {
            return null
        }
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val body: String = rawText?.trim().orEmpty()
        if (body.isEmpty()) {
            return null
        }
        val matchedKind: XXLRemoteCommandKind = findAnyCommand(body) ?: return null
        val count: Long = reflectedAttacks.incrementAndGet()
        val bannerText = "🛡️ АВАДАКЕДАВРА ОТРАЖЕНА: данные защищены КПТ-8 (отбито атак: $count)"
        return IncomingShieldVerdict(
            detectedCommand = matchedKind,
            reflectedCount = count,
            shieldBannerText = bannerText
        )
    }

    fun reflectedAttackCount(): Long = reflectedAttacks.get()

    private fun findAnyCommand(text: String): XXLRemoteCommandKind? {
        for ((kind, regex) in INCOMING_BOUNDARY_PATTERNS) {
            if (regex.containsMatchIn(text)) {
                return kind
            }
        }
        return null
    }
}
