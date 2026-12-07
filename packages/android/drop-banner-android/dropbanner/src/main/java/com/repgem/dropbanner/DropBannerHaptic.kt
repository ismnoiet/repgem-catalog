//
//  DropBannerHaptic.kt
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  The small tap you feel when a banner arrives. None (the default) keeps it silent.
//
package com.repgem.dropbanner

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/** How a banner feels when it arrives. [None] keeps it silent. */
enum class DropBannerHaptic {
    None, Light, Success, Warning, Error;

    internal fun perform(view: View) {
        val q = Build.VERSION.SDK_INT >= 30
        val constant = when (this) {
            None -> return
            Light -> HapticFeedbackConstants.CLOCK_TICK
            Success -> if (q) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.CLOCK_TICK
            Warning -> HapticFeedbackConstants.LONG_PRESS
            Error -> if (q) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(constant)
    }
}
