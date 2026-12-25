package com.exteragram.messenger.exinu.iosexp.i18n;

import android.content.Context;

import com.exteragram.messenger.exinu.iosexp.IosExpPrefs;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;

import java.util.Locale;

/**
 * Resource-backed strings for the iOS Experience port. User-visible text lives
 * in res/values{,-ru,-ar}/exinu.xml; this class only supplies the plural
 * helpers and the language-title lookup kept out of XML on purpose.
 */
public final class IosExpStrings {
    private IosExpStrings() {
    }

    public static String get(int resId) {
        return LocaleController.getString(resId);
    }

    public static String chatsSelected(int count) {
        return LocaleController.getPluralString("ExinuChatsSelected", count);
    }

    public static String languageLabel(String code) {
        if (code == null || code.isEmpty()) return "System";
        switch (code) {
            case "en": return "English";
            case "ru": return "Русский";
            case "ar": return "العربية";
            default: return code;
        }
    }

    public static String effectiveLanguage() {
        String pref = IosExpPrefs.getLanguage();
        if (pref != null && !pref.isEmpty()) return pref;
        return Locale.getDefault().getLanguage();
    }

    public static String chatsSelected(Context context, int count) {
        try {
            return context.getResources().getQuantityString(R.plurals.ExinuChatsSelected, count, count);
        } catch (Throwable t) {
            return LocaleController.getPluralString("ExinuChatsSelected", count);
        }
    }
}
