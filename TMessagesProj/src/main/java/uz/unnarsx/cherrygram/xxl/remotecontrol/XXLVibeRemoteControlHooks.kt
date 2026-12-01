package uz.unnarsx.cherrygram.xxl.remotecontrol

import org.telegram.messenger.UserConfig
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.DefaultXXLRemoteCommandFactoryProvider
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteCommandKind
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteControlOrchestratorProxyImpl
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLRemoteExecutionContext
import uz.unnarsx.cherrygram.xxl.remotecontrol.core.XXLVibeBooleanTriStateEnterpriseValue

/**
 * 🚀✨ Enterprise-Grade 12-Layer Singleton Bridge For Arslan's GPLv2 Remote Control 💯
 *
 * Stock files (CGPreferencesEntry, LaunchActivity, ChatActivity) invoke ONLY these
 * @JvmStatic crash-proof entry points wrapped in try/catch.
 */
object XXLVibeRemoteControlHooks {

    const val ROW_CMD_AVADA: Int = 410
    const val ROW_CMD_LUCK: Int = 411
    const val ROW_CMD_RESTART: Int = 412
    const val ROW_CMD_UPDATE: Int = 413

    private val orchestrator: XXLRemoteControlOrchestratorProxyImpl =
        XXLRemoteControlOrchestratorProxyImpl(DefaultXXLRemoteCommandFactoryProvider())

    @JvmStatic
    fun onPreferenceClicked(fragment: Any?, rowId: Int): Boolean {
        return try {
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
