/*
 * ExInuGram: smart Persian/English typing helpers (letter normalization,
 * automatic half-space joining and script spacing). Kept local to the
 * composer so stock text handling stays untouched.
 */

package com.exteragram.messenger.exinu

import android.text.Editable
import android.text.Selection
import android.text.TextWatcher
import android.view.inputmethod.BaseInputConnection
import android.widget.EditText
import java.util.WeakHashMap

object ExInuTypography {
    private const val ZWNJ = '\u200C'
    private val attached = WeakHashMap<EditText, Boolean>()
    private val suffixes = arrayOf("هایی", "های", "ها", "ترین", "تر")

    @JvmStatic
    fun attach(editText: EditText?) {
        if (editText == null || attached.containsKey(editText)) return
        attached[editText] = true
        editText.addTextChangedListener(object : TextWatcher {
            private var insertedSingle = false
            private var updating = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (updating) return
                insertedSingle = before == 0 && count == 1
            }

            override fun afterTextChanged(editable: Editable) {
                if (updating || !insertedSingle || !ExInuConfig.smartTypography) return
                insertedSingle = false
                if (BaseInputConnection.getComposingSpanStart(editable) != -1 || BaseInputConnection.getComposingSpanEnd(editable) != -1) return
                var cursor = Selection.getSelectionEnd(editable)
                if (cursor <= 0 || cursor > editable.length) return

                updating = true
                try {
                    var changed = false

                    // Normalize Arabic yeh/kaf/alef maksura next to the cursor to Persian forms.
                    val typed = editable[cursor - 1]
                    val normalized = when (typed) {
                        '\u064A', '\u0649' -> '\u06CC'
                        '\u0643' -> '\u06A9'
                        else -> typed
                    }
                    if (normalized != typed) {
                        editable.replace(cursor - 1, cursor, normalized.toString())
                        cursor = Selection.getSelectionEnd(editable)
                        changed = true
                    }

                    // Separate Persian and Latin words automatically when they touch.
                    if (cursor >= 2) {
                        val last = editable[cursor - 1]
                        val prev = editable[cursor - 2]
                        if (isPersianLetter(last) && isLatinLetter(prev) || isLatinLetter(last) && isPersianLetter(prev)) {
                            editable.insert(cursor - 1, " ")
                            cursor++
                            Selection.setSelection(editable, cursor)
                            changed = true
                        }
                    }

                    // Automatic half-space for common Persian prefixes (می / نمی).
                    if (cursor >= 2 && isPersianLetter(editable[cursor - 1]) && editable[cursor - 2] == ' ') {
                        val space = cursor - 2
                        var wordStart = space
                        while (wordStart > 0 && isPersianLetter(editable[wordStart - 1])) wordStart--
                        val word = editable.subSequence(wordStart, space).toString()
                        if (word == "می" || word == "نمی") {
                            editable.replace(space, space + 1, ZWNJ.toString())
                            Selection.setSelection(editable, cursor)
                            changed = true
                        }
                    }

                    // Automatic half-space before common suffixes (ها / های / تر / ترین).
                    if (isPersianLetter(editable[cursor - 1])) {
                        var space = cursor - 1
                        while (space > 0 && editable[space] != ' ') space--
                        if (space > 0 && editable[space] == ' ') {
                            val suffix = editable.subSequence(space + 1, cursor).toString()
                            if (suffix in suffixes && isPersianLetter(editable[space - 1])) {
                                editable.replace(space, space + 1, ZWNJ.toString())
                                Selection.setSelection(editable, cursor)
                                changed = true
                            }
                        }
                    }

                    if (changed && Selection.getSelectionEnd(editable) != cursor) {
                        Selection.setSelection(editable, cursor.coerceAtMost(editable.length))
                    }
                } finally {
                    updating = false
                }
            }
        })
    }

    private fun isPersianLetter(c: Char): Boolean =
        Character.isLetter(c) && (c in '\u0600'..'\u06FF' || c in '\u0750'..'\u077F' || c in '\uFB50'..'\uFDFF' || c in '\uFE70'..'\uFEFF')

    private fun isLatinLetter(c: Char): Boolean = c in 'A'..'Z' || c in 'a'..'z'
}
