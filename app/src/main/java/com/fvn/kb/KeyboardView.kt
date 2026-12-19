package com.fvn.kb

import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.fvn.kb.Ui.MATCH
import com.fvn.kb.Ui.WRAP
import java.util.Locale

private const val ROW_DP = 50
private const val ROW_GAP_DP = 11
private const val ROWS_TOP_DP = 4
private const val ROWS_BOTTOM_DP = 6
private const val ROWS_HEIGHT_DP = ROW_DP * 4 + ROW_GAP_DP * 3 + ROWS_TOP_DP + ROWS_BOTTOM_DP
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
    private val rowHolders = mutableListOf<List<Holder>>()
    private val rowViews = mutableListOf<View>()
    private val touchHandler = HitboxTouch()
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

    private inner class KeyRow(
        private val keys: List<Key>,
        private val views: List<View>
    ) : ViewGroup(service) {
        private val padX = dp(16)
        private val gap = dp(11)

        init {
            for (v in views) addView(v)
        }

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            val w = MeasureSpec.getSize(widthMeasureSpec)
            val h = MeasureSpec.getSize(heightMeasureSpec)
            val totalSpan = (w - 2 * padX + gap).toFloat()
            val weightSum = keys.sumOf { it.weight.toDouble() }.toFloat()
            var acc = 0f
            for (i in keys.indices) {
                val l = (padX - gap / 2f + (acc / weightSum) * totalSpan + gap / 2f).toInt()
                acc += keys[i].weight
                val r = (padX - gap / 2f + (acc / weightSum) * totalSpan - gap / 2f).toInt()
                views[i].measure(
                    MeasureSpec.makeMeasureSpec(maxOf(0, r - l), MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
                )
            }
            setMeasuredDimension(w, h)
        }

        override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
            val w = right - left
            val h = bottom - top
            val totalSpan = (w - 2 * padX + gap).toFloat()
            val weightSum = keys.sumOf { it.weight.toDouble() }.toFloat()
            var acc = 0f
            for (i in keys.indices) {
                val l = (padX - gap / 2f + (acc / weightSum) * totalSpan + gap / 2f).toInt()
                acc += keys[i].weight
                val r = (padX - gap / 2f + (acc / weightSum) * totalSpan - gap / 2f).toInt()
                views[i].layout(l, 0, maxOf(l, r), h)
            }
        }
    }

    init {
        setBackgroundColor(Ui.BG)
        val content = LinearLayout(service)
        content.orientation = LinearLayout.VERTICAL

        val toolbar = FrameLayout(service)
        clipButton.setImageResource(R.drawable.ic_clipboard)
        clipButton.setPadding(dp(16), dp(4), dp(16), dp(4))
        clipButton.setOnClickListener { togglePanel() }
        toolbar.addView(clipButton, FrameLayout.LayoutParams(dp(56), dp(30), Gravity.CENTER))
        content.addView(toolbar, LinearLayout.LayoutParams(MATCH, dp(TOOLBAR_DP)))

        rowsHost.orientation = LinearLayout.VERTICAL
        rowsHost.setPadding(0, dp(ROWS_TOP_DP), 0, dp(ROWS_BOTTOM_DP))
        rowsHost.setOnTouchListener(touchHandler)
        content.addView(rowsHost, LinearLayout.LayoutParams(MATCH, dp(ROWS_HEIGHT_DP)))
        addView(content, FrameLayout.LayoutParams(MATCH, WRAP))

        panel.visibility = View.GONE
        addView(panel, FrameLayout.LayoutParams(MATCH, dp(ROWS_HEIGHT_DP), Gravity.BOTTOM))

        styleToolbar()
        renderLayer()
    }

    private fun dp(value: Int) = Ui.dp(service, value)

    override fun onDetachedFromWindow() {
        touchHandler.clearAll()
        ui.removeCallbacksAndMessages(null)
        super.onDetachedFromWindow()
    }

    fun reset() {
        touchHandler.clearAll()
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
        touchHandler.clearAll()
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
            if (open) Ui.ACCENT else 0,
            if (open) Ui.ACCENT_PRESSED else Ui.KEY,
            15
        )
        clipButton.setColorFilter(if (open) Ui.BG else Ui.TEXT)
    }

    private fun iconFor(kind: Kind): Int = when (kind) {
        Kind.TAB -> R.drawable.ic_tab
        Kind.BACKSPACE -> R.drawable.ic_backspace
        Kind.CAPS -> R.drawable.ic_caps
        Kind.SHIFT -> R.drawable.ic_shift
        Kind.ENTER -> R.drawable.ic_enter
        Kind.LANG -> R.drawable.ic_lang
        Kind.LEFT -> R.drawable.ic_left
        Kind.RIGHT -> R.drawable.ic_right
        else -> 0
    }

    private fun renderLayer() {
        touchHandler.clearAll()
        dismissPopup()
        rowsHost.removeAllViews()
        holders.clear()
        rowHolders.clear()
        rowViews.clear()
        val rows = Layouts.rows(layer)
        for (i in rows.indices) {
            val row = rows[i]
            val currentHolders = mutableListOf<Holder>()
            val views = row.map { key ->
                if (key.kind == Kind.SPACER) {
                    View(service)
                } else {
                    val holder = buildKey(key)
                    currentHolders.add(holder)
                    holder.view
                }
            }
            val line = KeyRow(row, views)
            val params = LinearLayout.LayoutParams(MATCH, dp(ROW_DP))
            if (i > 0) params.topMargin = dp(ROW_GAP_DP)
            rowsHost.addView(line, params)
            rowHolders.add(currentHolders)
            rowViews.add(line)
        }
        refresh()
    }

    private fun buildKey(key: Key): Holder {
        val holder = Holder(key)
        holder.label.gravity = Gravity.CENTER
        holder.label.maxLines = if (key.kind == Kind.NUMPAD) 2 else 1
        holder.label.setLineSpacing(0f, 0.85f)
        val textSize = when (key.kind) {
            Kind.CHAR -> 25f
            Kind.NUMPAD -> 13f
            else -> 16f
        }
        holder.label.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize)
        holder.view.addView(holder.label, FrameLayout.LayoutParams(MATCH, MATCH))
        val icon = holder.icon
        if (icon != null) {
            val size = if (key.kind == Kind.ENTER) dp(28) else dp(26)
            icon.setImageResource(iconFor(key.kind))
            holder.view.addView(icon, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
        }
        if (key.hint.isNotEmpty()) {
            val hint = TextView(service)
            hint.text = key.hint
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            hint.setTextColor(Ui.HINT)
            val params = FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP or Gravity.END)
            params.setMargins(0, dp(2), dp(5), 0)
            holder.view.addView(hint, params)
        }
        holders.add(holder)
        return holder
    }

    private fun findHolder(x: Float, y: Float): Holder? {
        if (rowViews.isEmpty()) return null
        var bestRow = 0
        var bestRowDist = Float.MAX_VALUE
        for (i in rowViews.indices) {
            val rv = rowViews[i]
            val d = when {
                y < rv.top -> rv.top - y
                y > rv.bottom -> y - rv.bottom
                else -> 0f
            }
            if (d < bestRowDist) {
                bestRowDist = d
                bestRow = i
            }
        }
        val list = rowHolders.getOrNull(bestRow) ?: return null
        var bestHolder: Holder? = null
        var bestKeyDist = Float.MAX_VALUE
        for (holder in list) {
            val v = holder.view
            val d = when {
                x < v.left -> v.left - x
                x > v.right -> x - v.right
                else -> 0f
            }
            if (d < bestKeyDist) {
                bestKeyDist = d
                bestHolder = holder
            }
        }
        return bestHolder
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
        val radius = if (key.kind == Kind.ENTER) 26 else 10
        holder.view.background = Ui.pressable(service, colors[0], colors[1], radius)
        holder.label.setTextColor(colors[2])
        if (key.kind == Kind.ENTER) {
            holder.icon?.setImageResource(if (service.isSearchAction()) R.drawable.ic_search else R.drawable.ic_enter)
        }
        holder.icon?.setColorFilter(colors[2])
        holder.label.text = textFor(key)
    }

    private fun textFor(key: Key): String = when (key.kind) {
        Kind.CHAR -> cased(key)
        Kind.SPACE -> if (lang == Layer.RU) "Русский" else "English"
        Kind.ALPHA -> if (lang == Layer.RU) "АБВ" else "ABC"
        Kind.SYM1 -> "?123"
        Kind.SYM2 -> "=\\<"
        Kind.NUMPAD -> "12\n34"
        else -> ""
    }

    private fun cased(key: Key): String {
        val base = if (key.enLabel != null && lang == Layer.EN) key.enLabel else key.label
        val letters = layer == Layer.RU || layer == Layer.EN
        return if (letters && (shift || caps)) base.uppercase(Locale.ROOT) else base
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
            Kind.SPACER -> Unit
        }
    }

    private fun showPopup(holder: Holder) {
        dismissPopup()
        val upper = shift || caps
        val box = LinearLayout(service)
        box.orientation = LinearLayout.HORIZONTAL
        box.background = Ui.round(service, Ui.FUNC, 10)
        box.setPadding(dp(4), dp(4), dp(4), dp(4))
        for (item in holder.key.popup) {
            val text = if (upper) item.uppercase(Locale.ROOT) else item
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
            cell.background = if (on) Ui.round(service, Ui.ACCENT, 8) else null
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

    private inner class PointerState(val holder: Holder) {
        var longFired = false
        var cancelled = false
        var lastRawX = 0f
        val repeats = holder.key.kind == Kind.BACKSPACE ||
            holder.key.kind == Kind.LEFT ||
            holder.key.kind == Kind.RIGHT

        val longRunnable = Runnable {
            longFired = true
            if (holder.key.popup.isNotEmpty()) {
                showPopup(holder)
                popup?.post { highlight(lastRawX) }
            } else {
                service.commit(holder.key.hint)
                consumeShift()
            }
        }

        val repeatRunnable = object : Runnable {
            override fun run() {
                perform(holder.key)
                ui.postDelayed(this, 50)
            }
        }
    }

    private inner class HitboxTouch : View.OnTouchListener {
        private val pointers = mutableMapOf<Int, PointerState>()

        private fun rawXOf(event: MotionEvent, index: Int): Float {
            val pos = IntArray(2)
            rowsHost.getLocationOnScreen(pos)
            return pos[0] + event.getX(index)
        }

        private fun startPointer(id: Int, x: Float, y: Float, rawX: Float) {
            dismissPopup()
            val holder = findHolder(x, y) ?: return
            val state = PointerState(holder)
            state.lastRawX = rawX
            pointers[id] = state
            holder.view.isPressed = true
            if (state.repeats) {
                perform(holder.key)
                ui.postDelayed(state.repeatRunnable, 400)
            } else if (holder.key.hint.isNotEmpty() || holder.key.popup.isNotEmpty()) {
                ui.postDelayed(state.longRunnable, ViewConfiguration.getLongPressTimeout().toLong())
            }
        }

        private fun stopState(state: PointerState) {
            ui.removeCallbacks(state.longRunnable)
            ui.removeCallbacks(state.repeatRunnable)
            if (pointers.values.none { it !== state && it.holder === state.holder }) {
                state.holder.view.isPressed = false
            }
        }

        private fun finishPointer(id: Int, rawX: Float) {
            val state = pointers.remove(id) ?: return
            stopState(state)
            if (!state.cancelled) {
                if (state.longFired) {
                    if (popup != null) pick(rawX)
                } else if (!state.repeats) {
                    perform(state.holder.key)
                }
            }
        }

        fun clearAll() {
            val copy = pointers.values.toList()
            pointers.clear()
            for (state in copy) {
                ui.removeCallbacks(state.longRunnable)
                ui.removeCallbacks(state.repeatRunnable)
                state.holder.view.isPressed = false
            }
        }

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val idx = event.actionIndex
                    startPointer(event.getPointerId(idx), event.getX(idx), event.getY(idx), rawXOf(event, idx))
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    val idx = event.actionIndex
                    startPointer(event.getPointerId(idx), event.getX(idx), event.getY(idx), rawXOf(event, idx))
                }
                MotionEvent.ACTION_MOVE -> {
                    for (i in 0 until event.pointerCount) {
                        val id = event.getPointerId(i)
                        val state = pointers[id] ?: continue
                        val rawX = rawXOf(event, i)
                        state.lastRawX = rawX
                        if (state.longFired && popup != null) {
                            highlight(rawX)
                        } else if (!state.cancelled) {
                            val hit = findHolder(event.getX(i), event.getY(i))
                            if (hit !== state.holder) {
                                state.cancelled = true
                                stopState(state)
                            }
                        }
                    }
                }
                MotionEvent.ACTION_POINTER_UP -> {
                    val idx = event.actionIndex
                    finishPointer(event.getPointerId(idx), rawXOf(event, idx))
                }
                MotionEvent.ACTION_UP -> {
                    val idx = event.actionIndex
                    finishPointer(event.getPointerId(idx), rawXOf(event, idx))
                }
                MotionEvent.ACTION_CANCEL -> clearAll()
            }
            return true
        }
    }
}
