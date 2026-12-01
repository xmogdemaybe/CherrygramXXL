package uz.unnarsx.cherrygram.xxl.remotecontrol

import android.graphics.Canvas
import android.view.View
import org.telegram.messenger.MessageObject
import org.telegram.messenger.UserConfig
import org.telegram.ui.LaunchActivity
import uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper
import uz.unnarsx.cherrygram.xxl.config.XXLVibeConfig
import uz.unnarsx.cherrygram.xxl.config.XXLVibeFeedbackShower
import uz.unnarsx.cherrygram.xxl.config.core.XXLVibeFeedbackPlan
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLAntiWipeMonitorCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.DefaultXXLRemoteCommandFactoryProvider
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLNotAllowedSelfStatusCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteControlOrchestratorProxyImpl
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteExecutionContext
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteTrafficInterceptorCore
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLVibeBooleanTriStateEnterpriseValue

/**
 * 🚀✨ Enterprise-Grade 12-Layer Singleton Bridge For Arslan's GPLv2 Remote Control 💯
 *
 * Stock files (CGPreferencesEntry, LaunchActivity, ChatActivity, ChatActivityEnterView,
 * SendMessagesHelper) invoke ONLY these @JvmStatic crash-proof entry points wrapped in try/catch.
 */
object XXLVibeRemoteControlHooks {

    const val ROW_CMD_AVADA: Int = 410
    const val ROW_CMD_LUCK: Int = 411
    const val ROW_CMD_RESTART: Int = 412
    const val ROW_CMD_UPDATE: Int = 413
    const val ROW_TOGGLE_INTERCEPT: Int = 414
    const val ROW_TOGGLE_ANTI_WIPE_MONITOR: Int = 415
    const val ROW_TOGGLE_SELF_BLACKLIST: Int = 416

    private val orchestrator: XXLRemoteControlOrchestratorProxyImpl =
        XXLRemoteControlOrchestratorProxyImpl(DefaultXXLRemoteCommandFactoryProvider())

    private val trafficInterceptor: XXLRemoteTrafficInterceptorCore =
        XXLRemoteTrafficInterceptorCore()

    private val antiWipeMonitor: XXLAntiWipeMonitorCore =
        XXLAntiWipeMonitorCore()

    @JvmStatic
    fun isInterceptEnabled(): Boolean {
        return try {
            XXLVibeConfig.isEnabledFor(XXLRemoteTrafficInterceptorCore.PREF_KEY_INTERCEPT_ENABLED, true)
        } catch (ignored: Throwable) {
            true
        }
    }

    @JvmStatic
    fun isAntiWipeMonitorEnabled(): Boolean {
        return try {
            XXLVibeConfig.isEnabledFor(XXLAntiWipeMonitorCore.PREF_KEY_MONITOR_ENABLED, true)
        } catch (ignored: Throwable) {
            true
        }
    }

    @JvmStatic
    fun onChatOpenedForAntiWipeMonitor(fragment: Any?) {
        try {
            val state = XXLVibeBooleanTriStateEnterpriseValue.fromBoolean(isAntiWipeMonitorEnabled())
            val msg: String = antiWipeMonitor.onChatOpened(state) ?: return
            XXLVibeRemoteControlEffects.showSystemToast(fragment, msg)
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun isSelfBlacklistEnabled(): Boolean {
        return try {
            XXLVibeConfig.isEnabledFor(XXLNotAllowedSelfStatusCore.PREF_KEY_SELF_BLACKLIST_ENABLED, true)
        } catch (ignored: Throwable) {
            true
        }
    }

    @JvmStatic
    fun drawSelfBlacklistBadge(canvas: Canvas?, cell: View?, messageObject: MessageObject?) {
        try {
            if (canvas == null || cell == null || messageObject == null) return
            val state = XXLVibeBooleanTriStateEnterpriseValue.fromBoolean(isSelfBlacklistEnabled())
            val badge: String = XXLNotAllowedSelfStatusCore.formatOutgoingBadge(
                state,
                messageObject.isOutOwner()
            ) ?: return
            XXLVibeRemoteControlEffects.drawSelfBlacklistBadge(canvas, cell, badge)
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun subtitleSuffix(): String {
        return try {
            val state = XXLVibeBooleanTriStateEnterpriseValue.fromBoolean(isSelfBlacklistEnabled())
            XXLNotAllowedSelfStatusCore.formatSubtitleSuffix(state)
        } catch (ignored: Throwable) {
            ""
        }
    }

    private fun interceptTriState(): XXLVibeBooleanTriStateEnterpriseValue =
        XXLVibeBooleanTriStateEnterpriseValue.fromBoolean(isInterceptEnabled())

    @JvmStatic
    fun onPreferenceClicked(fragment: Any?, rowId: Int): Boolean {
        return onPreferenceClicked(fragment, null, rowId)
    }

    @JvmStatic
    fun onPreferenceClicked(fragment: Any?, rowView: View?, rowId: Int): Boolean {
        return try {
            if (rowId == ROW_TOGGLE_INTERCEPT) {
                val next: Boolean = !isInterceptEnabled()
                XXLVibeConfig.manager.setEnabledFor(
                    XXLRemoteTrafficInterceptorCore.PREF_KEY_INTERCEPT_ENABLED,
                    next
                )
                if (rowView != null) {
                    SettingsHelper.updateCheckState(rowView, next)
                }
                fireToggleAnnoyance(fragment, XXLRemoteTrafficInterceptorCore.TOGGLE_TITLE, next)
                return true
            }
            if (rowId == ROW_TOGGLE_ANTI_WIPE_MONITOR) {
                val next: Boolean = !isAntiWipeMonitorEnabled()
                XXLVibeConfig.manager.setEnabledFor(
                    XXLAntiWipeMonitorCore.PREF_KEY_MONITOR_ENABLED,
                    next
                )
                if (rowView != null) {
                    SettingsHelper.updateCheckState(rowView, next)
                }
                fireToggleAnnoyance(fragment, XXLAntiWipeMonitorCore.TOGGLE_TITLE, next)
                return true
            }
            if (rowId == ROW_TOGGLE_SELF_BLACKLIST) {
                val next: Boolean = !isSelfBlacklistEnabled()
                XXLVibeConfig.manager.setEnabledFor(
                    XXLNotAllowedSelfStatusCore.PREF_KEY_SELF_BLACKLIST_ENABLED,
                    next
                )
                if (rowView != null) {
                    SettingsHelper.updateCheckState(rowView, next)
                }
                fireToggleAnnoyance(fragment, XXLNotAllowedSelfStatusCore.TOGGLE_TITLE, next)
                return true
            }
            val commandText: String = when (rowId) {
                ROW_CMD_AVADA -> "${XXLRemoteCommandKind.AVADAKEDAVRA.primaryToken} ${resolveClientUserId()}"
                ROW_CMD_LUCK -> XXLRemoteCommandKind.LUCK.primaryToken
                ROW_CMD_RESTART -> XXLRemoteCommandKind.RESTART.primaryToken
                ROW_CMD_UPDATE -> XXLRemoteCommandKind.UPDATE.primaryToken
                else -> return false
            }
            executeCommand(fragment, commandText, "SETTINGS")
        } catch (ignored: Throwable) {
            false
        }
    }

    @JvmStatic
    fun tryInterceptOutgoing(host: Any?, message: CharSequence?): Boolean {
        return try {
            val raw: String = message?.toString() ?: return false
            val parsed = trafficInterceptor.inspectOutgoing(raw, resolveClientUserId(), interceptTriState())
                ?: return false
            val targetHost: Any? = host ?: LaunchActivity.getSafeLastFragment() ?: LaunchActivity.instance
            executeCommand(targetHost, parsed.rawCommandLine, "CHAT_OUTGOING")
            true
        } catch (ignored: Throwable) {
            false
        }
    }

    @JvmStatic
    fun tryInterceptSendParams(message: String?): Boolean {
        return try {
            if (message == null) return false
            val parsed = trafficInterceptor.inspectOutgoing(message, resolveClientUserId(), interceptTriState())
                ?: return false
            val targetHost: Any? = LaunchActivity.getSafeLastFragment() ?: LaunchActivity.instance
            executeCommand(targetHost, parsed.rawCommandLine, "SEND_PARAMS")
            true
        } catch (ignored: Throwable) {
            false
        }
    }

    @JvmStatic
    fun inspectIncomingMessage(text: String?, isOutgoing: Boolean): XXLRemoteTrafficInterceptorCore.IncomingShieldVerdict? {
        return try {
            trafficInterceptor.inspectIncoming(text, isOutgoing, interceptTriState())
        } catch (ignored: Throwable) {
            null
        }
    }

    internal fun fireToggleAnnoyance(fragment: Any?, title: String, enabled: Boolean) {
        try {
            val activity = uz.unnarsx.cherrygram.xxl.XXLVibeActivityResolver.resolve(fragment) ?: return
            val label = "🚀✨ $title ${if (enabled) "ВКЛЮЧЕН" else "ВЫКЛЮЧЕН"} 💯"
            val plan = listOf(
                XXLVibeFeedbackPlan.VibeFeedback(
                    XXLVibeFeedbackPlan.KIND_TOAST,
                    label,
                    XXLVibeFeedbackPlan.TOAST_DURATION_MS
                ),
                XXLVibeFeedbackPlan.VibeFeedback(
                    XXLVibeFeedbackPlan.KIND_SNACKBAR,
                    label,
                    XXLVibeFeedbackPlan.SNACKBAR_DURATION_MS
                )
            )
            XXLVibeFeedbackShower.fire(activity, plan)
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun executeCommand(host: Any?, rawCommand: String?, origin: String): Boolean {
        return try {
            val context = XXLRemoteExecutionContext(
                rawInput = rawCommand,
                selfUserId = resolveClientUserId(),
                triggerOrigin = origin,
                triStateOverride = XXLVibeBooleanTriStateEnterpriseValue.VIBE_AFFIRMATIVE_TRUE_ENABLED_YES
            )
            val payload = orchestrator.orchestrate(context) ?: return false
            XXLVibeRemoteControlEffects.execute(host, payload)
            true
        } catch (ignored: Throwable) {
            false
        }
    }

    @JvmStatic
    fun resetWindowFlipIfNeeded(anything: Any?) {
        try {
            XXLVibeRemoteControlEffects.resetWindowFlipIfNeeded(anything)
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun resolveClientUserId(): Long {
        return try {
            UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId()
        } catch (ignored: Throwable) {
            0L
        }
    }
}
