package com.fvn.kb

import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.fvn.kb.Ui.MATCH
import com.fvn.kb.Ui.WRAP

private const val TOTAL_WEIGHT = 14.6f
private const val ROW_DP = 52
private const val TOOLBAR_DP = 36

class KeyboardView(
    private val service: KeyboardService,
    private val store: ClipboardStore
) : FrameLayout(service) {
    private val ui = Handler(Looper.getMainLooper())
    private val rowsHost = LinearLayout(service)
    private val clipButton = ImageView(service)
    private val panel = ClipboardPanel(service, store) { text ->
        service.commit(text)
        hidePanel()
    }
    private val holders = mutableListOf<Holder>()
    private var layer = Layer.RU
    private var lang = Layer.RU
    private var shift = false
    private var caps = false
    private var popup: LinearLayout? = null

    private inner class Holder(val key: Key) {
        val view = FrameLayout(service)
        val label = TextView(service)
        val icon: ImageView? = if (iconFor(key.kind) != 0) ImageView(service) else null
    }

    init {
        setBackgroundColor(Ui.BG)
        val content = LinearLayout(service)
        content.orientation = LinearLayout.VERTICAL

        val toolbar = FrameLayout(service)
        clipButton.setImageResource(R.drawable.ic_clipboard)
        clipButton.setPadding(dp(16), dp(4), dp(16), dp(4))
        clipButton.setOnClickListener { togglePanel() }
        toolbar.addView(clipButton, FrameLayout.LayoutParams(dp(56), dp(28), Gravity.CENTER))
        content.addView(toolbar, LinearLayout.LayoutParams(MATCH, dp(TOOLBAR_DP)))

        rowsHost.orientation = LinearLayout.VERTICAL
        rowsHost.setPadding(dp(2), dp(2), dp(2), dp(2))
        content.addView(rowsHost, LinearLayout.LayoutParams(MATCH, dp(ROW_DP * 4 + 4)))
        addView(content, FrameLayout.LayoutParams(MATCH, WRAP))

        panel.visibility = View.GONE
        addView(panel, FrameLayout.LayoutParams(MATCH, dp(ROW_DP * 4 + 4), Gravity.BOTTOM))

        styleToolbar()
        renderLayer()
    }

    private fun dp(value: Int) = Ui.dp(service, value)

    override fun onDetachedFromWindow() {
        ui.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }

    fun reset() {
        hidePanel()
        dismissPopup()
        shift = false
        caps = false
        layer = lang
        renderLayer()
    }

    fun onClipboardChanged() {
        if (panel.visibility == View.VISIBLE) panel.refresh()
    }

    private fun togglePanel() {
        if (panel.visibility == View.VISIBLE) hidePanel() else showPanel()
    }

    private fun showPanel() {
        dismissPopup()
        panel.refresh()
        panel.visibility = View.VISIBLE
        styleToolbar()
    }

    private fun hidePanel() {
        panel.visibility = View.GONE
        styleToolbar()
    }

    private fun styleToolbar() {
        val open = panel.visibility == View.VISIBLE
        clipButton.background = Ui.pressable(
            service,
            if (open) Ui.ACCENT else Ui.FUNC,
            if (open) Ui.ACCENT_PRESSED else Ui.FUNC_PRESSED
        )
        clipButton.setColorFilter(if (open) Ui.BG else Ui.TEXT)
    }

    private fun iconFor(kind: Kind): Int = when (kind) {
        Kind.TAB -> R.drawable.ic_tab
        Kind.BACKSPACE -> R.drawable.ic_backspace
        Kind.CAPS -> R.drawable.ic_caps
        Kind.SHIFT -> R.drawable.ic_shift
        Kind.ENTER -> R.drawable.ic_enter
        Kind.LEFT -> R.drawable.ic_left
        Kind.RIGHT -> R.drawable.ic_right
        else -> 0
    }

    private fun renderLayer() {
        dismissPopup()
        rowsHost.removeAllViews()
        holders.clear()
        for (row in Layouts.rows(layer)) {
            val line = LinearLayout(service)
            line.orientation = LinearLayout.HORIZONTAL
            rowsHost.addView(line, LinearLayout.LayoutParams(MATCH, 0, 1f))
            val flexCount = row.count { it.flex }
            val fixed = row.filter { !it.flex }.map { it.weight }.sum()
            val flexWeight = if (flexCount > 0) (TOTAL_WEIGHT - fixed) / flexCount else 0f
            for (key in row) {
                val params = LinearLayout.LayoutParams(0, MATCH, if (key.flex) flexWeight else key.weight)
                params.setMargins(dp(2), dp(2), dp(2), dp(2))
                line.addView(buildKey(key), params)
            }
        }
        refresh()
    }

    private fun buildKey(key: Key): View {
        val holder = Holder(key)
        holder.label.gravity = Gravity.CENTER
        holder.label.maxLines = 1
        holder.label.setTextSize(TypedValue.COMPLEX_UNIT_SP, if (key.kind == Kind.CHAR) 20f else 14f)
        holder.view.addView(holder.label, FrameLayout.LayoutParams(MATCH, MATCH))
        val icon = holder.icon
        if (icon != null) {
            icon.setImageResource(iconFor(key.kind))
            holder.view.addView(icon, FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER))
        }
        if (key.hint.isNotEmpty()) {
            val hint = TextView(service)
            hint.text = key.hint
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            hint.setTextColor(Ui.HINT)
            val params = FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP or Gravity.END)
            params.setMargins(0, dp(3), dp(6), 0)
            holder.view.addView(hint, params)
        }
        holder.view.setOnTouchListener(KeyTouch(holder))
        holders.add(holder)
        return holder.view
    }

    private fun refresh() {
        for (holder in holders) style(holder)
    }

    private fun style(holder: Holder) {
        val key = holder.key
        val active = (key.kind == Kind.CAPS && caps) || (key.kind == Kind.SHIFT && shift)
        val colors = when {
            active || key.kind == Kind.ENTER -> intArrayOf(Ui.ACCENT, Ui.ACCENT_PRESSED, Ui.BG)
            key.kind == Kind.CHAR || key.kind == Kind.SPACE -> intArrayOf(Ui.KEY, Ui.KEY_PRESSED, Ui.TEXT)
            else -> intArrayOf(Ui.FUNC, Ui.FUNC_PRESSED, Ui.TEXT)
        }
        holder.view.background = Ui.pressable(service, colors[0], colors[1])
        holder.label.setTextColor(colors[2])
        holder.icon?.setColorFilter(colors[2])
        holder.label.text = textFor(key)
    }

    private fun textFor(key: Key): String = when (key.kind) {
        Kind.CHAR -> cased(key)
        Kind.SPACE -> when (layer) {
            Layer.RU -> "Русский"
            Layer.EN -> "English"
            else -> ""
        }
        Kind.ALPHA -> if (lang == Layer.RU) "АБВ" else "ABC"
        Kind.LANG -> "\uD83C\uDF10"
        Kind.SYM1 -> "?123"
        Kind.SYM2 -> "=<"
        Kind.NUMPAD -> "1234"
        else -> ""
    }

    private fun cased(key: Key): String {
        val base = if (key.enLabel != null && lang == Layer.EN) key.enLabel else key.label
        val letters = layer == Layer.RU || layer == Layer.EN
        return if (letters && (shift || caps)) base.uppercase() else base
    }

    private fun switchTo(target: Layer) {
        layer = target
        renderLayer()
    }

    private fun consumeShift() {
        if (shift) {
            shift = false
            refresh()
        }
    }

    private fun perform(key: Key) {
        when (key.kind) {
            Kind.CHAR -> {
                service.commit(cased(key))
                consumeShift()
            }
            Kind.TAB -> service.commit("\t")
            Kind.BACKSPACE -> service.sendKey(KeyEvent.KEYCODE_DEL)
            Kind.LEFT -> service.sendKey(KeyEvent.KEYCODE_DPAD_LEFT)
            Kind.RIGHT -> service.sendKey(KeyEvent.KEYCODE_DPAD_RIGHT)
            Kind.SPACE -> service.commit(" ")
            Kind.ENTER -> service.enter()
            Kind.SHIFT -> {
                if (caps) {
                    caps = false
                    shift = false
                } else {
                    shift = !shift
                }
                refresh()
            }
            Kind.CAPS -> {
                caps = !caps
                shift = false
                refresh()
            }
            Kind.SYM1 -> switchTo(Layer.SYM1)
            Kind.SYM2 -> switchTo(Layer.SYM2)
            Kind.NUMPAD -> switchTo(Layer.NUM)
            Kind.ALPHA -> switchTo(lang)
            Kind.LANG -> {
                lang = if (lang == Layer.RU) Layer.EN else Layer.RU
                switchTo(lang)
            }
        }
    }

    private fun showPopup(holder: Holder) {
        dismissPopup()
        val upper = shift || caps
        val box = LinearLayout(service)
        box.orientation = LinearLayout.HORIZONTAL
        box.background = Ui.round(service, Ui.KEY)
        box.setPadding(dp(4), dp(4), dp(4), dp(4))
        for (item in holder.key.popup) {
            val text = if (upper) item.uppercase() else item
            val cell = TextView(service)
            cell.text = text
            cell.gravity = Gravity.CENTER
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            cell.setTextColor(Ui.TEXT)
            cell.setOnClickListener { choose(text) }
            box.addView(cell, LinearLayout.LayoutParams(dp(44), dp(40)))
        }
        val boxWidth = holder.key.popup.size * dp(44) + dp(8)
        val boxHeight = dp(48)
        val keyPos = IntArray(2)
        val rootPos = IntArray(2)
        holder.view.getLocationOnScreen(keyPos)
        getLocationOnScreen(rootPos)
        val left = (keyPos[0] - rootPos[0] + holder.view.width / 2 - boxWidth / 2)
            .coerceIn(0, maxOf(0, width - boxWidth))
        val top = maxOf(0, keyPos[1] - rootPos[1] - boxHeight - dp(4))
        val params = FrameLayout.LayoutParams(boxWidth, boxHeight)
        params.leftMargin = left
        params.topMargin = top
        addView(box, params)
        popup = box
    }

    private fun dismissPopup() {
        val box = popup
        if (box != null) removeView(box)
        popup = null
    }

    private fun hitX(view: View, x: Float): Boolean {
        val pos = IntArray(2)
        view.getLocationOnScreen(pos)
        return x >= pos[0] && x < pos[0] + view.width
    }

    private fun highlight(x: Float) {
        val box = popup ?: return
        for (i in 0 until box.childCount) {
            val cell = box.getChildAt(i) as TextView
            val on = hitX(cell, x)
            cell.background = if (on) Ui.round(service, Ui.ACCENT) else null
            cell.setTextColor(if (on) Ui.BG else Ui.TEXT)
        }
    }

    private fun pick(x: Float) {
        val box = popup ?: return
        for (i in 0 until box.childCount) {
            val cell = box.getChildAt(i) as TextView
            if (hitX(cell, x)) {
                choose(cell.text.toString())
                return
            }
        }
    }

    private fun choose(text: String) {
        dismissPopup()
        service.commit(text)
        consumeShift()
    }

    private fun inside(view: View, event: MotionEvent): Boolean =
        event.x >= 0f && event.x <= view.width && event.y >= 0f && event.y <= view.height

    private inner class KeyTouch(private val holder: Holder) : View.OnTouchListener {
        private var longFired = false
        private var cancelled = false
        private var lastX = 0f
        private val repeats = holder.key.kind == Kind.BACKSPACE ||
            holder.key.kind == Kind.LEFT ||
            holder.key.kind == Kind.RIGHT

        private val longRunnable = Runnable {
            longFired = true
            if (holder.key.popup.isNotEmpty()) {
                showPopup(holder)
                highlight(lastX)
            } else {
                service.commit(holder.key.hint)
            }
        }

        private val repeatRunnable = object : Runnable {
            override fun run() {
                perform(holder.key)
                ui.postDelayed(this, 50)
            }
        }

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            lastX = event.rawX
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dismissPopup()
                    longFired = false
                    cancelled = false
                    view.isPressed = true
                    if (repeats) {
                        perform(holder.key)
                        ui.postDelayed(repeatRunnable, 400)
                    } else if (holder.key.hint.isNotEmpty() || holder.key.popup.isNotEmpty()) {
                        ui.postDelayed(longRunnable, ViewConfiguration.getLongPressTimeout().toLong())
                    }
                }
                MotionEvent.ACTION_MOVE -> {
                    if (longFired && popup != null) {
                        highlight(event.rawX)
                    } else if (!cancelled && !inside(view, event)) {
                        cancelled = true
                        stop(view)
                    }
                }
                MotionEvent.ACTION_UP -> {
                    stop(view)
                    if (!cancelled) {
                        if (longFired) {
                            if (popup != null) pick(event.rawX)
                        } else if (!repeats) {
                            perform(holder.key)
                        }
                    }
                }
                MotionEvent.ACTION_CANCEL -> stop(view)
            }
            return true
        }

        private fun stop(view: View) {
            view.isPressed = false
            ui.removeCallbacks(longRunnable)
            ui.removeCallbacks(repeatRunnable)
        }
    }
}
