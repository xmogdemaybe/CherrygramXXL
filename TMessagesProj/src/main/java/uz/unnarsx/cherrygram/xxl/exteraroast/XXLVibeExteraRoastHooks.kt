/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Единый @JvmStatic-мост между стоковым CGPreferencesEntry и пародийным модулем `exteraroast`.
 * Все вызовы завёрнуты в try/catch с null-check'ами.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import android.app.Activity
import android.app.AlertDialog
import android.os.Build
import android.view.View
import android.widget.Toast
import uz.unnarsx.cherrygram.preferences.helpers.SettingsHelper
import uz.unnarsx.cherrygram.xxl.XXLVibeActivityResolver
import uz.unnarsx.cherrygram.xxl.config.XXLVibeConfig
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLDeviceSnobRoastCore
import uz.unnarsx.cherrygram.xxl.exteraroast.core.XXLExteraBooleanTriState

object XXLVibeExteraRoastHooks {

    const val ROW_PLUGIN_CIRCUS: Int = 420
    const val ROW_DEVLOG_CRYPTO: Int = 421
    const val ROW_DEVICE_ROAST_CHECK: Int = 422
    const val ROW_DEVICE_ROAST_TOGGLE: Int = 423
    const val ROW_HALL_OF_CRITICS: Int = 424
    const val ROW_AI_THINK_STRIP: Int = 425
    const val ROW_DUMB_PR: Int = 426

    @JvmStatic
    fun isDeviceRoastOnOpenEnabled(): Boolean {
        return try {
            XXLVibeConfig.isEnabledFor(XXLDeviceSnobRoastCore.PREF_KEY_DEVICE_ROAST_TOGGLE, true)
        } catch (ignored: Throwable) {
            true
        }
    }

    @JvmStatic
    fun onSettingsFirstOpened(fragment: Any?) {
        try {
            val activity: Activity = XXLVibeActivityResolver.resolve(fragment) ?: return
            val toggle = XXLExteraBooleanTriState.fromBoolean(isDeviceRoastOnOpenEnabled())
            val alreadyShown = XXLExteraBooleanTriState.fromBoolean(
                XXLVibeConfig.isEnabledFor(XXLDeviceSnobRoastCore.PREF_KEY_DEVICE_ROAST_SHOWN, false)
            )
            val msg = XXLDeviceSnobRoastCore.resolveFirstOpenRoast(
                toggleEnabled = toggle,
                alreadyShown = alreadyShown,
                manufacturer = Build.MANUFACTURER,
                brand = Build.BRAND,
                model = Build.MODEL
            ) ?: return
            XXLVibeConfig.manager.setEnabledFor(XXLDeviceSnobRoastCore.PREF_KEY_DEVICE_ROAST_SHOWN, true)
            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
        } catch (ignored: Throwable) {
        }
    }

    @JvmStatic
    fun onPreferenceClicked(fragment: Any?, rowView: View?, rowId: Int): Boolean {
        return try {
            val activity: Activity = XXLVibeActivityResolver.resolve(fragment) ?: return false
            when (rowId) {
                ROW_PLUGIN_CIRCUS -> {
                    XXLPluginCircusDialog.show(activity)
                    true
                }
                ROW_DEVLOG_CRYPTO -> {
                    XXLDevLogCryptoDialog.show(activity)
                    true
                }
                ROW_DEVICE_ROAST_CHECK -> {
                    val verdict = XXLDeviceSnobRoastCore.classify(
                        Build.MANUFACTURER,
                        Build.BRAND,
                        Build.MODEL
                    )
                    AlertDialog.Builder(activity)
                        .setTitle("📱 Вердикт элитарного детектора")
                        .setMessage(verdict.message)
                        .setPositiveButton("Принять унижение", null)
                        .show()
                    true
                }
                ROW_DEVICE_ROAST_TOGGLE -> {
                    val next = !isDeviceRoastOnOpenEnabled()
                    XXLVibeConfig.manager.setEnabledFor(
                        XXLDeviceSnobRoastCore.PREF_KEY_DEVICE_ROAST_TOGGLE,
                        next
                    )
                    if (rowView != null) {
                        SettingsHelper.updateCheckState(rowView, next)
                    }
                    Toast.makeText(
                        activity,
                        if (next) "📱 Вердикт при входе: ВКЛ" else "📱 Вердикт при входе: ВЫКЛ",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
                ROW_HALL_OF_CRITICS -> {
                    XXLCriticsAndPrDialogs.showHallOfCritics(activity)
                    true
                }
                ROW_AI_THINK_STRIP -> {
                    XXLCriticsAndPrDialogs.showAiThinkStripTest(activity)
                    true
                }
                ROW_DUMB_PR -> {
                    XXLCriticsAndPrDialogs.runDumbPrCampaign(activity)
                    true
                }
                else -> false
            }
        } catch (ignored: Throwable) {
            false
        }
    }
}
