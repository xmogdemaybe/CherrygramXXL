/**
 * This is the source code of Cherrygram for Android.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 * Please, be respectful and credit the original author if you use this code.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 */

package uz.unnarsx.cherrygram.core.firebase.crashlytics

import android.content.Context
import org.telegram.tgnet.TLRPC

object FirebaseCrashlyticsHelper {

    fun updateUser(user: TLRPC.User?) {
        // Firebase Crashlytics disabled in CherrygramXXL
    }

    fun logAsNonFatal(e: Throwable) {
        // Firebase Crashlytics disabled in CherrygramXXL
    }

    fun logToCrashlytics(context: Context?, userId: Long) {
        // Firebase Crashlytics disabled in CherrygramXXL
    }

    class BlaBlaBlaDebug(message: String) : Exception(message)

}
