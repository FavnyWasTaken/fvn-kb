package com.fvn.kb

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
