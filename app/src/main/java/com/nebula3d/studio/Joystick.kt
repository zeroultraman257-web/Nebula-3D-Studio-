package com.nebula3d.studio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class Joystick(c: Context, private val onMove: (Float, Float) -> Unit) : View(c) {
    private var kx = 0f
    private var ky = 0f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        val r = width / 2f
        paint.color = Color.parseColor("#552B6BFF"); canvas.drawCircle(r, r, r, paint)
        paint.color = Color.parseColor("#CC5B5DF5"); canvas.drawCircle(r + kx * r * .6f, r + ky * r * .6f, r * .35f, paint)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val r = width / 2f
        var x = (e.x - r) / r
        var y = (e.y - r) / r
        val len = hypot(x, y)
        if (len > 1) { x /= len; y /= len }
        val end = e.actionMasked == MotionEvent.ACTION_UP || e.actionMasked == MotionEvent.ACTION_CANCEL
        if (end || len < .12f) { x = 0f; y = 0f }   // dead zone
        kx = x; ky = y; onMove(x, y); invalidate()
        return true
    }
}
