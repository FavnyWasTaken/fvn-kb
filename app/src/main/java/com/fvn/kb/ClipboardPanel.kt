package com.fvn.kb

import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.fvn.kb.Ui.MATCH
import com.fvn.kb.Ui.WRAP

class ClipboardPanel(
    private val service: KeyboardService,
    private val store: ClipboardStore,
    private val onPaste: (String) -> Unit
) : FrameLayout(service) {
    private val list = LinearLayout(service)
    private val empty = TextView(service)

    init {
        setBackgroundColor(Ui.BG)
        isClickable = true
        list.orientation = LinearLayout.VERTICAL
        list.setPadding(dp(4), dp(2), dp(4), dp(2))
        val scroll = ScrollView(service)
        scroll.addView(list, ViewGroup.LayoutParams(MATCH, WRAP))
        addView(scroll, FrameLayout.LayoutParams(MATCH, MATCH))
        empty.text = "Clipboard is empty"
        empty.setTextColor(Ui.HINT)
        empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        addView(empty, FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER))
    }

    private fun dp(value: Int) = Ui.dp(service, value)

    fun refresh() {
        store.prune()
        list.removeAllViews()
        val items = store.pinned() + store.recent()
        empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        for (item in items) {
            val params = LinearLayout.LayoutParams(MATCH, WRAP)
            params.setMargins(0, dp(2), 0, dp(2))
            list.addView(row(item), params)
        }
    }

    private fun row(entry: ClipEntry): View {
        val row = LinearLayout(service)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.background = Ui.pressable(service, Ui.KEY, Ui.KEY_PRESSED)
        row.setOnClickListener { onPaste(entry.text) }

        val text = TextView(service)
        text.text = entry.text
        text.maxLines = 2
        text.ellipsize = TextUtils.TruncateAt.END
        text.setTextColor(Ui.TEXT)
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        text.setPadding(dp(12), dp(8), dp(8), dp(8))
        row.addView(text, LinearLayout.LayoutParams(0, WRAP, 1f))

        val pin = button(R.drawable.ic_pin, if (entry.isPinned) Ui.ACCENT else Ui.HINT) {
            store.togglePin(entry.id)
            refresh()
        }
        row.addView(pin, LinearLayout.LayoutParams(dp(40), dp(40)))

        val delete = button(R.drawable.ic_delete, Ui.HINT) {
            store.delete(entry.id)
            refresh()
        }
        row.addView(delete, LinearLayout.LayoutParams(dp(40), dp(40)))

        return row
    }

    private fun button(resource: Int, color: Int, action: () -> Unit): View {
        val button = ImageView(service)
        button.setImageResource(resource)
        button.setColorFilter(color)
        button.setPadding(dp(10), dp(10), dp(10), dp(10))
        button.setOnClickListener { action() }
        return button
    }
}
