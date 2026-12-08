package com.example.yangialifbo

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AlifboService : AccessibilityService() {

    private val apostrophes = listOf("'", "ʻ", "ʼ", "‘", "’", "`", "´")

    private fun convert(w: String): String {
        var s = w
        for (a in apostrophes) {
            s = s.replace("O$a", "Ö").replace("o$a", "ö")
                .replace("G$a", "Ğ").replace("g$a", "ğ")
        }
        return s
            .replace("SH", "Ş").replace("Sh", "Ş").replace("sh", "ş").replace("sH", "ş")
            .replace("CH", "Ç").replace("Ch", "Ç").replace("ch", "ç").replace("cH", "ç")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return
        val node = event.source ?: return
        if (node.isPassword) return

        val text = node.text?.toString() ?: return
        if (event.addedCount != 1) return

        val pos = event.fromIndex
        if (pos < 0 || pos >= text.length || text[pos] != ' ') return

        val before = text.substring(0, pos)
        val wordStart = before.lastIndexOfAny(charArrayOf(' ', '\n', '\t')) + 1
        val word = before.substring(wordStart)
        if (word.isEmpty()) return

        val converted = convert(word)
        if (converted == word) return

        val newText = text.substring(0, wordStart) + converted + text.substring(pos)

        val setText = Bundle()
        setText.putCharSequence(
            AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, newText
        )
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, setText)

        val cursor = wordStart + converted.length + 1
        val sel = Bundle()
        sel.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT, cursor)
        sel.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT, cursor)
        node.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, sel)
    }

    override fun onInterrupt() {}
}
