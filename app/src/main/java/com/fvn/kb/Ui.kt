package com.fvn.kb

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.view.ViewGroup

object Ui {
    const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    val BG = 0xFF1B1C1E.toInt()
    val KEY = 0xFF2D2F31.toInt()
    val KEY_PRESSED = 0xFF404346.toInt()
    val FUNC = 0xFF232527.toInt()
    val FUNC_PRESSED = 0xFF383B3E.toInt()
    val ACCENT = 0xFFA8C7FA.toInt()
    val ACCENT_PRESSED = 0xFF86A9E0.toInt()
    val HINT = 0xFF9AA0A6.toInt()
    val TEXT = 0xFFE3E3E3.toInt()

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()

    fun round(context: Context, color: Int): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.setColor(color)
        drawable.cornerRadius = dp(context, 8).toFloat()
        return drawable
    }

    fun pressable(context: Context, normal: Int, pressed: Int): StateListDrawable {
        val states = StateListDrawable()
        states.addState(intArrayOf(android.R.attr.state_pressed), round(context, pressed))
        states.addState(intArrayOf(), round(context, normal))
        return states
    }
}
