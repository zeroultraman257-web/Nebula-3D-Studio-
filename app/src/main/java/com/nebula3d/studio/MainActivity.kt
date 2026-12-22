package com.nebula3d.studio

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateUtils
import android.view.View
import android.widget.*

fun Context.dp(v: Int) = (v * resources.displayMetrics.density).toInt()
fun Context.box(vararg colors: String) = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
    IntArray(2) { Color.parseColor(colors[it % colors.size]) }).apply { cornerRadius = dp(12).toFloat() }
fun Context.label(t: String, size: Float, color: String = "#EDEFFF") =
    TextView(this).apply { text = t; textSize = size; setTextColor(Color.parseColor(color)) }

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private lateinit var title: TextView
    private var query = ""

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val side = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(16), dp(12), dp(16)); setBackgroundColor(Color.parseColor("#15172A"))
            addView(label("Nebula 3D Studio", 17f))
            addView(label("+ New Project", 15f, "#FFFFFF").apply {
                background = box("#2B6BFF", "#5B3DF5"); setPadding(dp(14), dp(12), dp(14), dp(12))
                setOnClickListener { ask("New Project", "Untitled Project") { openEditor(Store.create(this@MainActivity, it)) } }
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })
        }
        val search = EditText(this).apply {
            hint = "Cari proyek…"; setSingleLine(); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable) { query = s.toString(); refresh() }
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            })
        }
        title = label("", 20f)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0)
            addView(search); addView(title)
            addView(ScrollView(context).apply { addView(list) })
        }
        setContentView(LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor("#10121F"))
            addView(side, dp(190), -1); addView(main, 0, -1); (main.layoutParams as LinearLayout.LayoutParams).weight = 1f
        })
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val items = Store.list(this).filter { it.name.contains(query, ignoreCase = true) }
        title.text = "Recent Projects (${items.size})"
        list.removeAllViews()
        if (items.isEmpty()) list.addView(label("Belum ada proyek. Ketuk + New Project.", 14f, "#8C90B0"))
        for (p in items) {
            val row = LinearLayout(this).apply {
                background = box("#1C1F36"); setPadding(dp(14), dp(10), dp(6), dp(10))
                setOnClickListener { openEditor(p) }
            }
            val opened = DateUtils.getRelativeTimeSpanString(p.data.optLong("opened"))
            row.addView(label("${p.name}\nDibuka $opened", 15f), LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(label("⋮", 22f).apply { setPadding(dp(16), 0, dp(16), 0); setOnClickListener { menu(it, p) } })
            list.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        }
    }

    private fun menu(anchor: View, p: Project) = PopupMenu(this, anchor).apply {
        listOf("Rename", "Duplicate", "Delete").forEach { menu.add(it) }
        setOnMenuItemClickListener { item ->
            when (item.title) {
                "Rename" -> ask("Rename", p.name) { p.name = it; p.save(); refresh() }
                "Duplicate" -> { Store.create(this@MainActivity, p.name + " (salinan)", p.data); refresh() }
                else -> AlertDialog.Builder(this@MainActivity).setMessage("Hapus \"${p.name}\"?")
                    .setPositiveButton("Hapus") { _, _ -> p.file.delete(); refresh() }
                    .setNegativeButton("Batal", null).show()
            }
            true
        }
        show()
    }

    private fun ask(head: String, initial: String, done: (String) -> Unit) {
        val input = EditText(this).apply { setText(initial); setSingleLine(); selectAll() }
        AlertDialog.Builder(this).setTitle(head).setView(input)
            .setPositiveButton("OK") { _, _ -> done(input.text.toString().trim().ifEmpty { initial }) }
            .setNegativeButton("Batal", null).show()
    }

    private fun openEditor(p: Project) {
        p.data.put("opened", System.currentTimeMillis()); p.save()
        startActivity(Intent(this, EditorActivity::class.java).putExtra("path", p.file.path))
    }
}
