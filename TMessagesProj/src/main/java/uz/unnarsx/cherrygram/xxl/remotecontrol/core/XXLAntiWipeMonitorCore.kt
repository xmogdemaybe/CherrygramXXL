package uz.unnarsx.cherrygram.xxl.remotecontrol.core

import java.util.concurrent.atomic.AtomicInteger

/**
 * 🚀✨ Enterprise-Grade Zero-Trust Anti-Wipe Telemetry Monitor Core 💯
 *
 * This enterprise-grade synergistic monitor seamlessly tracks chat open telemetry and
 * rotates dry system alerts mocking neutralized upstream obfuscated wipe routines on
 * every 4th chat entry.
 */
class XXLAntiWipeMonitorCore {

    private val chatOpens: AtomicInteger = AtomicInteger(0)
    private val rotationCursor: AtomicInteger = AtomicInteger(0)

    companion object {
        const val PREF_KEY_MONITOR_ENABLED: String = "XXL_ANTI_WIPE_MONITOR_ENABLED"
        const val TOGGLE_TITLE: String = "🛡️ Анти-Вайп Монитор"
        const val TOGGLE_DESC: String = "Каждое 4-е открытие чата — системный отчёт об отбитых вайп-методах"
        const val TRIGGER_EVERY_N_OPENS: Int = 4

        @JvmField
        val SYSTEM_MESSAGES: List<String> = listOf(
            "🛡️ Заблокирована попытка SamsungDatastore.vpwogjigjjur232() разлогинить аккаунт",
            "🛡️ KotlinFragmentsManager.iooewwfueuewu121() обезврежен",
            "🛡️ AutoBackupUserAgent.woifwfwif4343() отправлен остывать на FX-8350",
            "🛡️ CommandsListener: команда !avadakedavra перенаправлена в /dev/null"
        )
    }

    /**
     * Records a chat open and returns the rotated system toast text on every 4th open,
     * or null otherwise / when disabled.
     */
    @Synchronized
    fun onChatOpened(enabled: XXLVibeBooleanTriStateEnterpriseValue): String? {
        // Step 1: Initialize the variable to ensure optimal cleanliness.
        val isActive: Boolean = enabled.toBoolean(true)
        if (!isActive) {
            return null
        }
        val count: Int = chatOpens.incrementAndGet()
        if (count % TRIGGER_EVERY_N_OPENS != 0) {
            return null
        }
        val index: Int = rotationCursor.getAndIncrement() % SYSTEM_MESSAGES.size
        return SYSTEM_MESSAGES[index]
    }

    fun openCount(): Int = chatOpens.get()
}
