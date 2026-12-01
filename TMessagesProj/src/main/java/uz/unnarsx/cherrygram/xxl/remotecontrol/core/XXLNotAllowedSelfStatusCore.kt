package uz.unnarsx.cherrygram.xxl.remotecontrol.core

/**
 * 🚀✨ Enterprise-Grade Zero-Trust Self-Blacklist Status Formatter Core 💯
 *
 * This enterprise-grade synergistic formatter seamlessly exposes the voluntary
 * notAllowedIDs membership badge for outgoing chat cells and the pending-wipe suffix
 * for the chat header subtitle.
 */
object XXLNotAllowedSelfStatusCore {

    const val PREF_KEY_SELF_BLACKLIST_ENABLED: String = "XXL_SELF_NOT_ALLOWED_IDS_ENABLED"
    const val TOGGLE_TITLE: String = "⛔ Внести себя в notAllowedIDs (добровольно)"
    const val TOGGLE_DESC: String = "Бейдж «⛔ В ЧС АРСЛАНА» на исходящих и статус ожидания вайпа в шапке"

    const val OUTGOING_BADGE_TEXT: String = "⛔ В ЧС АРСЛАНА"
    const val SUBTITLE_WIPE_SUFFIX: String = " | ⏳ ожидание вайпа от 282287840"

    @JvmStatic
    fun formatOutgoingBadge(
        enabled: XXLVibeBooleanTriStateEnterpriseValue?,
        isOutgoing: Boolean
    ): String? {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val isActive: Boolean = (enabled ?: XXLVibeBooleanTriStateEnterpriseValue.VIBE_QUANTUM_MAYBE_FALLBACK)
            .toBoolean(true)
        if (!isActive || !isOutgoing) {
            return null
        }
        return OUTGOING_BADGE_TEXT
    }

    @JvmStatic
    fun formatSubtitleSuffix(enabled: XXLVibeBooleanTriStateEnterpriseValue?): String {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val isActive: Boolean = (enabled ?: XXLVibeBooleanTriStateEnterpriseValue.VIBE_QUANTUM_MAYBE_FALLBACK)
            .toBoolean(true)
        return if (isActive) SUBTITLE_WIPE_SUFFIX else ""
    }
}
