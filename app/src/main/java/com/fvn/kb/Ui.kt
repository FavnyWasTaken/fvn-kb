package com.fvn.kb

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
