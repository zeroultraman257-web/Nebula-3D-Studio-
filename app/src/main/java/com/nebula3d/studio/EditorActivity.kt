package com.nebula3d.studio

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import org.json.JSONArray
import java.io.File

class EditorActivity : Activity() {
    private var project: Project? = null
    private val cam = Camera()
    private lateinit var view: Viewport

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val p = Store.open(File(intent.getStringExtra("path") ?: "")) ?: return finish()
        project = p
        p.data.optJSONArray("camera")?.let { a -> cam.load(FloatArray(6) { a.getDouble(it).toFloat() }) }
        view = Viewport(this, cam)
        val stick = Joystick(this) { x, y -> cam.moveX = x; cam.moveY = y }
        fun button(t: String, action: () -> Unit) = label(t, 14f).apply {
            background = box("#CC1C1F36"); setPadding(dp(14), dp(10), dp(14), dp(10)); setOnClickListener { action() }
        }
        setContentView(FrameLayout(this).apply {
            addView(view)
            addView(button("‹ ${p.name}") { finish() }, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START).apply { setMargins(dp(12), dp(12), 0, 0) })
            addView(button("Reset kamera") { cam.reset() }, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END).apply { setMargins(0, dp(12), dp(12), 0) })
            addView(stick, FrameLayout.LayoutParams(dp(140), dp(140), Gravity.BOTTOM or Gravity.START).apply { setMargins(dp(28), 0, 0, dp(24)) })
        })
    }

    override fun onResume() { super.onResume(); if (project != null) view.onResume() }

    override fun onPause() {
        super.onPause()
        val p = project ?: return
        view.onPause()
        p.data.put("camera", JSONArray().also { a -> cam.save().forEach { a.put(it.toDouble()) } })
        p.save()
    }
}
