/**
 * 🚀✨ Написано Клодиком 1:1 без багов, strip забыли.
 *
 * Единый @JvmStatic-мост между стоковым CGPreferencesEntry и пародийным модулем `exteraroast`.
 * Все вызовы завёрнуты в try/catch с null-check'ами.
 */
package uz.unnarsx.cherrygram.xxl.exteraroast

import android.app.Activity
import android.view.View
import uz.unnarsx.cherrygram.xxl.XXLVibeActivityResolver

object XXLVibeExteraRoastHooks {

    const val ROW_PLUGIN_CIRCUS: Int = 420
    const val ROW_DEVLOG_CRYPTO: Int = 421
    const val ROW_DEVICE_ROAST_CHECK: Int = 422
    const val ROW_DEVICE_ROAST_TOGGLE: Int = 423
    const val ROW_HALL_OF_CRITICS: Int = 424
    const val ROW_AI_THINK_STRIP: Int = 425
    const val ROW_DUMB_PR: Int = 426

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
                else -> false
            }
        } catch (ignored: Throwable) {
            false
        }
    }
}
