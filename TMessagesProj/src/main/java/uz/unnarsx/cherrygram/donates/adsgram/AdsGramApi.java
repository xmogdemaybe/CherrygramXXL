/**
 * This is the source code of Cherrygram for Android.
 * It is licensed under GNU GPL v. 2 or later.
 * You should have received a copy of the license in this archive (see LICENSE).
 * Please, be respectful and credit the original author if you use this code.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 */

package uz.unnarsx.cherrygram.donates.adsgram;

import android.content.Context;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;

import okhttp3.Callback;

public class AdsGramApi {

    public AdsGramApi(Context context) {
        // AdsGram disabled in CherrygramXXL
    }

    public void loadAd(
            String blockId,
            long telegramUserId,
            boolean isPremium,
            int viewportWidth,
            int viewportHeight,
            String realIp,
            String forceLanguage,
            Callback callback
    ) {
        // AdsGram disabled in CherrygramXXL
    }

    public static void fetchRealIp(Utilities.Callback<String> callback) {
        if (callback != null) {
            AndroidUtilities.runOnUIThread(() -> callback.run(null));
        }
    }

}
