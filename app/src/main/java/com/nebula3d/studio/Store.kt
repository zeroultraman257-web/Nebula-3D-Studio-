package com.nebula3d.studio

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.util.UUID

class Project(val file: File, val data: JSONObject) {
    var name: String
        get() = data.optString("name")
        set(v) { data.put("name", v) }
    fun save() {
        val tmp = File(file.path + ".tmp")
        tmp.writeText(data.toString())
        check(tmp.renameTo(file)) { "Gagal menyimpan proyek" }
    }
}

object Store {
    private fun dir(c: Context) = File(c.filesDir, "projects").apply { mkdirs() }
    fun open(f: File) = runCatching { Project(f, JSONObject(f.readText())) }.getOrNull()
    fun list(c: Context) = dir(c).listFiles { f -> f.extension == "json" }.orEmpty()
        .mapNotNull { open(it) }.sortedByDescending { it.data.optLong("opened") }
    fun create(c: Context, name: String, source: JSONObject? = null): Project {
        val data = JSONObject(source?.toString() ?: "{}")
        data.put("version", 1).put("scene", "cube").put("name", name).put("opened", System.currentTimeMillis())
        return Project(File(dir(c), "${UUID.randomUUID()}.json"), data).also { it.save() }
    }
}
