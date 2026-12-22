package com.exteragram.messenger.exinu

import android.os.Build
import android.view.View

/**
 * Small UI helpers shared by ExInuGram hooks.
 */
object ExInuUiUtils {
    @JvmStatic
    fun setAutofillHint(view: View?, hint: String) {
        if (view == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        view.setAutofillHints(hint)
    }
}
