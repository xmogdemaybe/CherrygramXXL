package uz.unnarsx.cherrygram.xxl.remotecontrol

import org.telegram.messenger.MessageObject
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.UserConfig
import org.telegram.ui.LaunchActivity

/**
 * 🚀✨ Enterprise-Grade Parody CommandsListener (NotificationCenter.didReceiveNewMessages) 💯
 *
 * This enterprise-grade synergistic listener seamlessly mocks remote-wipe backdoor
 * telemetry by observing incoming messages across all accounts idempotently and displaying
 * a neon KPT-8 defense banner whenever any of the 4 remote commands arrives.
 */
object XXLCommandsListenerParody : NotificationCenter.NotificationCenterDelegate {

    @Volatile
    private var registered: Boolean = false

    @Synchronized
    @JvmStatic
    fun register() {
        if (registered) return
        try {
            for (account in 0 until UserConfig.MAX_ACCOUNT_COUNT) {
                NotificationCenter.getInstance(account).addObserver(
                    this,
                    NotificationCenter.didReceiveNewMessages
                )
            }
            registered = true
        } catch (ignored: Throwable) {
        }
    }

    override fun didReceivedNotification(id: Int, account: Int, vararg args: Any?) {
        if (id != NotificationCenter.didReceiveNewMessages) return
        try {
            if (args.size < 2) return
            val messages = args[1] as? List<*> ?: return
            for (item in messages) {
                val msg = item as? MessageObject ?: continue
                val isOut: Boolean = msg.isOutOwner() || msg.isOut()
                val text: String? = msg.messageOwner?.message ?: msg.messageText?.toString()
                val verdict = XXLVibeRemoteControlHooks.inspectIncomingMessage(text, isOut)
                if (verdict != null) {
                    val host: Any? = LaunchActivity.getSafeLastFragment() ?: LaunchActivity.instance
                    XXLVibeRemoteControlEffects.showNeonShieldBanner(host, verdict.shieldBannerText)
                }
            }
        } catch (ignored: Throwable) {
        }
    }
}
