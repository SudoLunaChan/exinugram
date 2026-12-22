package com.exteragram.messenger.exinu.helpers

import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.tgnet.TLRPC

/**
 * ExInuGram: adapted from Inugram (MIT) helpers/dialogs/SuggestionFilter.
 */
object SuggestionFilter {
    @JvmStatic
    fun filterPromoData(res: TLRPC.TL_help_promoData) {
        val pending = res.pending_suggestions ?: return
        pending.removeAll { suggestion ->
            when (suggestion) {
                "BIRTHDAY_SETUP" -> ExInuConfig.hideSuggestionBirthdaySetup
                "BIRTHDAY_CONTACTS_TODAY" -> ExInuConfig.hideSuggestionBirthdayContacts
                "VALIDATE_PASSWORD", "SETUP_PASSWORD" -> ExInuConfig.hideSuggestionPassword
                "VALIDATE_PHONE_NUMBER" -> ExInuConfig.hideSuggestionPhone
                "PREMIUM_ANNUAL", "PREMIUM_UPGRADE", "PREMIUM_RESTORE",
                "PREMIUM_CHRISTMAS", "PREMIUM_GRACE" -> ExInuConfig.hideSuggestionPremium
                else -> false
            }
        }
        if (ExInuConfig.hideSuggestionCustom) {
            res.custom_pending_suggestion = null
        }
    }
}
