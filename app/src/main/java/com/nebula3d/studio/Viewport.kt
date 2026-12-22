package com.nebula3d.studio

import android.content.Context
import android.opengl.GLES30.*
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.MotionEvent
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object NativeMesh {
    init { System.loadLibrary("nebula") }
    external fun cube(): FloatArray
}

class Camera {
    @Volatile var yaw = .7f
    @Volatile var pitch = .5f
    @Volatile var dist = 9f
    @Volatile var x = 0f
    @Volatile var y = 0f
    @Volatile var z = 0f
    @Volatile var moveX = 0f
    @Volatile var moveY = 0f
    fun save() = floatArrayOf(yaw, pitch, dist, x, y, z)
    fun load(a: FloatArray) { yaw = a[0]; pitch = a[1]; dist = a[2]; x = a[3]; y = a[4]; z = a[5] }
    fun reset() = load(floatArrayOf(.7f, .5f, 9f, 0f, 0f, 0f))
}

class Viewport(c: Context, private val cam: Camera) : GLSurfaceView(c) {
    private var lx = 0f
    private var ly = 0f
    private var span = 0f
    private var count = 0

    init { setEGLContextClientVersion(3); setRenderer(SceneRenderer(cam)) }

    // 1 jari: orbit. 2 jari: pinch zoom + geser target.
    override fun onTouchEvent(e: MotionEvent): Boolean {
        val n = e.pointerCount
        var px = 0f
        var py = 0f
        for (i in 0 until n) { px += e.getX(i) / n; py += e.getY(i) / n }
        val s = if (n > 1) hypot(e.getX(0) - e.getX(1), e.getY(0) - e.getY(1)) else 0f
        if (e.actionMasked == MotionEvent.ACTION_MOVE && n == count) {
            val dx = px - lx
            val dy = py - ly
            if (n == 1) {
                cam.yaw -= dx * .006f
                cam.pitch = (cam.pitch + dy * .006f).coerceIn(-1.5f, 1.5f)
            } else {
                if (s > 10 && span > 10) cam.dist = (cam.dist * span / s).coerceIn(2.5f, 60f)
                val k = cam.dist * .0012f
                cam.x -= cos(cam.yaw) * dx * k
                cam.z += sin(cam.yaw) * dx * k
                cam.y += dy * k
            }
        }
        lx = px; ly = py; span = s
        count = if (e.actionMasked == MotionEvent.ACTION_POINTER_UP) 0 else n
        return true
    }
}

private class SceneRenderer(private val cam: Camera) : GLSurfaceView.Renderer {
    private var program = 0
    private var cube = 0
    private var cubeCount = 0
    private var grid = 0
    private var gridCount = 0
    private var axes = 0
    private var aspect = 1f
    private var last = 0L
    private val proj = FloatArray(16)
    private val look = FloatArray(16)
    private val mvp = FloatArray(16)

    private fun shader(type: Int, src: String): Int {
        val s = glCreateShader(type); glShaderSource(s, src); glCompileShader(s)
        val ok = IntArray(1); glGetShaderiv(s, GL_COMPILE_STATUS, ok, 0)
        check(ok[0] != 0) { glGetShaderInfoLog(s) }
        return s
    }

    private fun buffer(d: FloatArray): Int {
        val id = IntArray(1); glGenBuffers(1, id, 0); glBindBuffer(GL_ARRAY_BUFFER, id[0])
        val b = ByteBuffer.allocateDirect(d.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        b.put(d); b.position(0)
        glBufferData(GL_ARRAY_BUFFER, d.size * 4, b, GL_STATIC_DRAW)
        return id[0]
    }

    private fun line(out: MutableList<Float>, a: FloatArray, b: FloatArray) {
        for (p in listOf(a, b)) { p.forEach { out.add(it) }; repeat(3) { out.add(0f) } }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        program = glCreateProgram()
        glAttachShader(program, shader(GL_VERTEX_SHADER, "#version 300 es\nlayout(location=0) in vec3 p;layout(location=1) in vec3 n;uniform mat4 m;out vec3 v;void main(){v=n;gl_Position=m*vec4(p,1.0);}"))
        glAttachShader(program, shader(GL_FRAGMENT_SHADER, "#version 300 es\nprecision mediump float;in vec3 v;uniform vec3 c;uniform float lit;out vec4 o;void main(){float d=lit>0.5?0.35+0.65*max(dot(normalize(v),normalize(vec3(0.5,0.8,0.6))),0.0):1.0;o=vec4(c*d,1.0);}"))
        glLinkProgram(program)
        val mesh = NativeMesh.cube(); cube = buffer(mesh); cubeCount = mesh.size / 6
        val g = mutableListOf<Float>()
        for (i in -10..10) {
            line(g, floatArrayOf(i.toFloat(), -1f, -10f), floatArrayOf(i.toFloat(), -1f, 10f))
            line(g, floatArrayOf(-10f, -1f, i.toFloat()), floatArrayOf(10f, -1f, i.toFloat()))
        }
        grid = buffer(g.toFloatArray()); gridCount = g.size / 6
        val a = mutableListOf<Float>()
        line(a, floatArrayOf(-10f, -.99f, 0f), floatArrayOf(10f, -.99f, 0f))   // X
        line(a, floatArrayOf(0f, -1f, 0f), floatArrayOf(0f, 3f, 0f))           // Y
        line(a, floatArrayOf(0f, -.99f, -10f), floatArrayOf(0f, -.99f, 10f))   // Z
        axes = buffer(a.toFloatArray())
        glEnable(GL_DEPTH_TEST)
        glClearColor(.075f, .08f, .13f, 1f)
    }

    override fun onSurfaceChanged(gl: GL10?, w: Int, h: Int) { glViewport(0, 0, w, h); aspect = w.toFloat() / h }

    private fun draw(id: Int, mode: Int, first: Int, n: Int, r: Float, g: Float, b: Float, lit: Float = 0f) {
        glBindBuffer(GL_ARRAY_BUFFER, id)
        glVertexAttribPointer(0, 3, GL_FLOAT, false, 24, 0)
        glVertexAttribPointer(1, 3, GL_FLOAT, false, 24, 12)
        glUniform3f(glGetUniformLocation(program, "c"), r, g, b)
        glUniform1f(glGetUniformLocation(program, "lit"), lit)
        glDrawArrays(mode, first, n)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(.05f)
        last = now
        val speed = cam.dist * .6f * dt
        cam.x += (sin(cam.yaw) * cam.moveY + cos(cam.yaw) * cam.moveX) * speed
        cam.z += (cos(cam.yaw) * cam.moveY - sin(cam.yaw) * cam.moveX) * speed

        Matrix.perspectiveM(proj, 0, 45f, aspect, .1f, 300f)
        val flat = cos(cam.pitch) * cam.dist
        Matrix.setLookAtM(look, 0, cam.x + flat * sin(cam.yaw), cam.y + sin(cam.pitch) * cam.dist, cam.z + flat * cos(cam.yaw),
            cam.x, cam.y, cam.z, 0f, 1f, 0f)
        Matrix.multiplyMM(mvp, 0, proj, 0, look, 0)

        glClear(GL_COLOR_BUFFER_BIT or GL_DEPTH_BUFFER_BIT)
        glUseProgram(program)
        glUniformMatrix4fv(glGetUniformLocation(program, "m"), 1, false, mvp, 0)
        glEnableVertexAttribArray(0); glEnableVertexAttribArray(1)
        draw(grid, GL_LINES, 0, gridCount, .2f, .22f, .34f)
        draw(axes, GL_LINES, 0, 2, .9f, .2f, .3f)
        draw(axes, GL_LINES, 2, 2, .25f, .8f, .3f)
        draw(axes, GL_LINES, 4, 2, .2f, .45f, 1f)
        draw(cube, GL_TRIANGLES, 0, cubeCount, .68f, .68f, .85f, 1f)
    }
}
