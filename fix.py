import os
import subprocess

ROOT = "." if os.path.isfile("settings.gradle") else "fvn-kb"

ICONS = {
    "ic_backspace": "M22,3H7c-0.69,0 -1.23,0.35 -1.59,0.88L0,12l5.41,8.11c0.36,0.53 0.9,0.89 1.59,0.89h15c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM22,19H7.07L2.4,12l4.66,-7H22v14zM10.41,17L14,13.41 17.59,17 19,15.59 15.41,12 19,8.41 17.59,7 14,10.59 10.41,7 9,8.41 12.59,12 9,15.59z",
    "ic_enter": "M19,7v4H5.83l3.58,-3.59L8,6l-6,6 6,6 1.41,-1.41L5.83,13H21V7z",
    "ic_search": "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z",
    "ic_clipboard": "M19,2h-4.18C14.4,0.84 13.3,0 12,0c-1.3,0 -2.4,0.84 -2.82,2L5,2c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2L21,4c0,-1.1 -0.9,-2 -2,-2zM12,2c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM19,20L5,20L5,4h2v3h10L17,4h2v16z",
    "ic_pin": "M16,9V4l1,0c0.55,0 1,-0.45 1,-1v0c0,-0.55 -0.45,-1 -1,-1H7C6.45,2 6,2.45 6,3v0c0,0.55 0.45,1 1,1l1,0v5c0,1.66 -1.34,3 -3,3h0v2h5.97v7l1,1l1,-1v-7H19v-2h0C17.34,12 16,10.66 16,9z",
    "ic_delete": "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z",
    "ic_shift": "M12,4.8L18.2,11H15v6H9v-6H5.8L12,4.8zM12,2L1,13h6v6h10v-6h6L12,2z",
    "ic_caps": "M12,5.5L17.5,14h-11L12,5.5zM12,2L3,16h18L12,2zM5,19h14v2H5z",
    "ic_tab": "M11.59,7.41L15.17,11H1v2h14.17l-3.59,3.59L13,18l6,-6 -6,-6 -1.41,1.41zM20,6v12h2V6h-2z",
    "ic_left": "M15,6l-6,6 6,6V6z",
    "ic_right": "M9,6l6,6 -6,6V6z",
    "ic_lang": "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM18.92,8h-2.95c-0.32,-1.25 -0.78,-2.45 -1.38,-3.56 1.84,0.63 3.37,1.91 4.33,3.56zM12,4.04c0.83,1.2 1.48,2.53 1.91,3.96h-3.82c0.43,-1.43 1.08,-2.76 1.91,-3.96zM4.26,14C4.1,13.36 4,12.69 4,12s0.1,-1.36 0.26,-2h3.38c-0.08,0.66 -0.14,1.32 -0.14,2s0.06,1.34 0.14,2H4.26zM5.08,16h2.95c0.32,1.25 0.78,2.45 1.38,3.56 -1.84,-0.63 -3.37,-1.9 -4.33,-3.56zM8.03,8H5.08c0.96,-1.66 2.49,-2.93 4.33,-3.56C8.81,5.55 8.35,6.75 8.03,8zM12,19.96c-0.83,-1.2 -1.48,-2.53 -1.91,-3.96h3.82c-0.43,1.43 -1.08,2.76 -1.91,3.96zM14.34,14H9.66c-0.09,-0.66 -0.16,-1.32 -0.16,-2s0.07,-1.35 0.16,-2h4.68c0.09,0.65 0.16,1.32 0.16,2s-0.07,1.34 -0.16,2zM14.59,19.56c0.6,-1.11 1.06,-2.31 1.38,-3.56h2.95c-0.96,1.65 -2.49,2.93 -4.33,3.56zM16.36,14c0.08,-0.66 0.14,-1.32 0.14,-2s-0.06,-1.34 -0.14,-2h3.38c0.16,0.64 0.26,1.31 0.26,2s-0.1,1.36 -0.26,2h-3.38z",
}

VECTOR = r'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="PATHDATA" />
</vector>
'''

FILES = {}

FILES["app/src/main/java/com/fvn/kb/Ui.kt"] = r'''package com.fvn.kb

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.ViewGroup

object Ui {
    const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    val BG = 0xFF1E1F21.toInt()
    val KEY = 0xFF38393B.toInt()
    val KEY_PRESSED = 0xFF4F5154.toInt()
    val FUNC = 0xFF454746.toInt()
    val FUNC_PRESSED = 0xFF5C5F5D.toInt()
    val ACCENT = 0xFFA8C8FB.toInt()
    val ACCENT_PRESSED = 0xFF86A9E0.toInt()
    val HINT = 0xFFB0B3B8.toInt()
    val TEXT = 0xFFE3E3E3.toInt()

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()

    fun round(context: Context, color: Int, radiusDp: Int = 10): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.setColor(color)
        drawable.cornerRadius = dp(context, radiusDp).toFloat()
        return drawable
    }

    fun pressable(context: Context, normal: Int, pressed: Int, radiusDp: Int = 10): StateListDrawable {
        val states = StateListDrawable()
        states.addState(intArrayOf(android.R.attr.state_pressed), round(context, pressed, radiusDp))
        states.addState(intArrayOf(), round(context, normal, radiusDp))
        return states
    }
}
'''

FILES["app/src/main/java/com/fvn/kb/Layouts.kt"] = r'''package com.fvn.kb

enum class Kind {
    CHAR, TAB, BACKSPACE, CAPS, SHIFT, ENTER, SYM1, SYM2, ALPHA, NUMPAD, LANG, SPACE, LEFT, RIGHT, SPACER
}

enum class Layer {
    RU, EN, SYM1, SYM2, NUM
}

class Key(
    val kind: Kind,
    val label: String = "",
    val hint: String = "",
    val weight: Float = 1f,
    val enLabel: String? = null,
    val popup: List<String> = emptyList()
)

object Layouts {
    private const val KR = 0.06944f
    private const val KE = 0.08065f

    private fun c(label: String, weight: Float, hint: String = "") = Key(Kind.CHAR, label, hint, weight)

    private fun k(kind: Kind, weight: Float) = Key(kind, weight = weight)

    private fun chars(text: String, weight: Float) = text.map { c(it.toString(), weight) }

    private fun numbered(text: String, weight: Float) =
        text.mapIndexed { i, ch -> c(ch.toString(), weight, ((i + 1) % 10).toString()) }

    private val bottom = listOf(
        k(Kind.SYM1, 0.1561f),
        k(Kind.LANG, 0.0808f),
        k(Kind.SPACE, 0.5259f),
        k(Kind.LEFT, 0.0780f),
        k(Kind.RIGHT, 0.0784f),
        k(Kind.SYM1, 0.0808f)
    )

    private val bottomSymbols = listOf(
        k(Kind.ALPHA, 0.1184f),
        k(Kind.NUMPAD, 0.1185f),
        k(Kind.SPACE, 0.5259f),
        k(Kind.LEFT, 0.0780f),
        k(Kind.RIGHT, 0.0784f),
        k(Kind.ALPHA, 0.0808f)
    )

    private val ru = listOf(
        listOf(
            k(Kind.TAB, 0.0833f),
            c("й", KR, "1"), c("ц", KR, "2"), c("у", KR, "3"), c("к", KR, "4"),
            Key(Kind.CHAR, "е", "5", KR, popup = listOf("ё", "е", "5")),
            c("н", KR, "6"), c("г", KR, "7"), c("ш", KR, "8"), c("щ", KR, "9"), c("з", KR, "0"),
            c("х", KR), c("ъ", KR),
            k(Kind.BACKSPACE, 0.0833f)
        ),
        listOf(k(Kind.CAPS, 0.1007f)) + chars("фывапролджэ", KR) + listOf(k(Kind.ENTER, 0.1354f)),
        listOf(k(Kind.SHIFT, 0.1354f)) + chars("ячсмитьбю,.", KR) + listOf(k(Kind.SHIFT, 0.1007f)),
        bottom
    )

    private val en = listOf(
        listOf(k(Kind.TAB, 0.0968f)) + numbered("qwertyuiop", KE) + listOf(k(Kind.BACKSPACE, 0.0968f)),
        listOf(k(Kind.CAPS, 0.1169f)) + chars("asdfghjkl", KE) + listOf(k(Kind.ENTER, 0.1573f)),
        listOf(k(Kind.SHIFT, 0.1573f)) + chars("zxcvbnm,.", KE) + listOf(k(Kind.SHIFT, 0.1169f)),
        bottom
    )

    private val symbols1 = listOf(
        listOf(k(Kind.TAB, 0.0968f)) + chars("1234567890", KE) + listOf(k(Kind.BACKSPACE, 0.0968f)),
        listOf(
            k(Kind.CAPS, 0.1169f),
            c("@", KE), c("#", KE),
            Key(Kind.CHAR, "₽", weight = KE, enLabel = "\$"),
            c("_", KE), c("&", KE), c("-", KE), c("+", KE), c("(", KE), c(")", KE),
            k(Kind.ENTER, 0.1573f)
        ),
        listOf(k(Kind.SYM2, 0.1573f)) + chars("*\"':;!?,./", KE) + listOf(k(Kind.SPACER, 0.0362f)),
        bottomSymbols
    )

    private val symbols2 = listOf(
        listOf(k(Kind.TAB, 0.0968f)) + chars("~`|•√π÷×§∆", KE) + listOf(k(Kind.BACKSPACE, 0.0968f)),
        listOf(k(Kind.CAPS, 0.1169f)) + chars("£€\$¢^°={}", KE) + listOf(k(Kind.ENTER, 0.1573f)),
        listOf(k(Kind.SYM1, 0.1573f)) + chars("%©®™✓[]<>\\", KE) + listOf(k(Kind.SPACER, 0.0362f)),
        bottomSymbols
    )

    private val numpad = listOf(
        listOf(c("1", 0.2f), c("2", 0.2f), c("3", 0.2f), c("+", 0.2f), c("-", 0.2f)),
        listOf(c("4", 0.2f), c("5", 0.2f), c("6", 0.2f), c("*", 0.2f), c("/", 0.2f)),
        listOf(c("7", 0.2f), c("8", 0.2f), c("9", 0.2f), c("=", 0.2f), k(Kind.ALPHA, 0.2f)),
        listOf(c(".", 0.2f), c("0", 0.2f), k(Kind.BACKSPACE, 0.2f), k(Kind.SPACE, 0.2f), k(Kind.ENTER, 0.2f))
    )

    fun rows(layer: Layer): List<List<Key>> = when (layer) {
        Layer.RU -> ru
        Layer.EN -> en
        Layer.SYM1 -> symbols1
        Layer.SYM2 -> symbols2
        Layer.NUM -> numpad
    }
}
'''

FILES["app/src/main/java/com/fvn/kb/KeyboardService.kt"] = r'''package com.fvn.kb

import android.content.ClipboardManager
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo

class KeyboardService : InputMethodService() {
    private lateinit var store: ClipboardStore
    private lateinit var clipboard: ClipboardManager
    private var keyboard: KeyboardView? = null
    private var info: EditorInfo? = null
    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener { onClip() }

    override fun onCreate() {
        super.onCreate()
        store = ClipboardStore(this)
        clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.addPrimaryClipChangedListener(clipListener)
    }

    override fun onDestroy() {
        clipboard.removePrimaryClipChangedListener(clipListener)
        super.onDestroy()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        val view = KeyboardView(this, store)
        keyboard = view
        return view
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        info = editorInfo
        keyboard?.reset()
    }

    private fun onClip() {
        val clip = clipboard.primaryClip ?: return
        if (clip.itemCount == 0 || clip.description?.hasMimeType("text/*") != true) return
        val text = clip.getItemAt(0).coerceToText(this)?.toString() ?: return
        store.add(text)
        keyboard?.onClipboardChanged()
    }

    fun isSearchAction(): Boolean {
        val options = info?.imeOptions ?: 0
        return (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0 &&
            (options and EditorInfo.IME_MASK_ACTION) == EditorInfo.IME_ACTION_SEARCH
    }

    fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    fun sendKey(code: Int) {
        val connection = currentInputConnection ?: return
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    fun enter() {
        val options = info?.imeOptions ?: 0
        val action = options and EditorInfo.IME_MASK_ACTION
        val plain = (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0 ||
            action == EditorInfo.IME_ACTION_NONE ||
            action == EditorInfo.IME_ACTION_UNSPECIFIED
        if (plain) {
            sendKey(KeyEvent.KEYCODE_ENTER)
        } else {
            currentInputConnection?.performEditorAction(action)
        }
    }
}
'''

FILES["app/src/main/java/com/fvn/kb/KeyboardView.kt"] = r'''package com.fvn.kb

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
        content.addView(rowsHost, LinearLayout.LayoutParams(MATCH, dp(ROWS_HEIGHT_DP)))
        addView(content, FrameLayout.LayoutParams(MATCH, WRAP))

        panel.visibility = View.GONE
        addView(panel, FrameLayout.LayoutParams(MATCH, dp(ROWS_HEIGHT_DP), Gravity.BOTTOM))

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
        dismissPopup()
        rowsHost.removeAllViews()
        holders.clear()
        val rows = Layouts.rows(layer)
        for (i in rows.indices) {
            val row = rows[i]
            val views = row.map { key ->
                if (key.kind == Kind.SPACER) View(service) else buildKey(key)
            }
            val line = KeyRow(row, views)
            val params = LinearLayout.LayoutParams(MATCH, dp(ROW_DP))
            if (i > 0) params.topMargin = dp(ROW_GAP_DP)
            rowsHost.addView(line, params)
        }
        refresh()
    }

    private fun buildKey(key: Key): View {
        val holder = Holder(key)
        holder.label.gravity = Gravity.CENTER
        holder.label.maxLines = if (key.kind == Kind.NUMPAD) 2 else 1
        holder.label.setLineSpacing(0f, 0.85f)
        val textSize = when (key.kind) {
            Kind.CHAR -> 21f
            Kind.NUMPAD -> 12f
            else -> 14f
        }
        holder.label.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize)
        holder.view.addView(holder.label, FrameLayout.LayoutParams(MATCH, MATCH))
        val icon = holder.icon
        if (icon != null) {
            val size = if (key.kind == Kind.ENTER) dp(24) else dp(22)
            icon.setImageResource(iconFor(key.kind))
            holder.view.addView(icon, FrameLayout.LayoutParams(size, size, Gravity.CENTER))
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
                popup?.post { highlight(lastX) }
            } else {
                service.commit(holder.key.hint)
                consumeShift()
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
'''

FILES[".github/workflows/build.yml"] = r'''name: build

on:
  push:
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17

      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: "8.7"

      - name: Generate keystore
        run: keytool -genkeypair -keystore app/release.keystore -alias fvn -keyalg RSA -keysize 2048 -validity 10000 -storepass fvnkbpass -keypass fvnkbpass -dname "CN=fvn-kb, O=fvn, C=US"

      - name: Build release APK
        run: gradle assembleRelease --no-daemon

      - uses: actions/upload-artifact@v4
        with:
          name: fvn-kb-release
          path: app/build/outputs/apk/release/app-release.apk

      - name: Publish release
        env:
          GH_TOKEN: ${{ github.token }}
        run: gh release upload latest app/build/outputs/apk/release/app-release.apk --clobber || gh release create latest app/build/outputs/apk/release/app-release.apk --title "Latest" --notes "Auto-built APK"
'''

for name, data in ICONS.items():
    FILES["app/src/main/res/drawable/%s.xml" % name] = VECTOR.replace("PATHDATA", data)

for path, content in FILES.items():
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as handle:
        handle.write(content)

subprocess.run(["git", "add", "."], cwd=ROOT, check=True)
subprocess.run(["git", "commit", "-m", "match gboard layout"], cwd=ROOT, check=True)
subprocess.run(["git", "push"], cwd=ROOT, check=True)
