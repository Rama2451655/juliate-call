package com.rama.riya

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable


/** One selectable colour theme. All colours are plain RGB triples so the drawable can build its shaders from them. */
class AppTheme(
    val id: String, val label: String,
    val base: IntArray,            // 3 background gradient colours (top, middle, bottom) packed as Color ints
    val glow: Array<IntArray>,     // 4 drifting light colours r,g,b
    val wave: Array<IntArray>,     // 3 wave colours r,g,b
    val particle: IntArray,        // r,g,b
    val edge: IntArray,            // glass border r,g,b
    val accent: IntArray,          // 3 button gradient colours (Color ints)
    val swatch: IntArray           // 3 preview colours (Color ints)
) {
    /** Main tint for links, nav and outline buttons (Ocean Night keeps the original iOS blue). */
    val tint: Int get() = when (id) {
        "violet" -> Color.rgb(191, 110, 255); "sunset" -> Color.rgb(255, 140, 60)
        "forest" -> Color.rgb(50, 215, 120); "amoled" -> Color.rgb(205, 205, 220)
        else -> Color.rgb(10, 132, 255)
    }
    /** Second highlight colour for titles and gradients (Ocean Night keeps the original purple). */
    val hi: Int get() = when (id) {
        "violet" -> Color.rgb(255, 100, 200); "sunset" -> Color.rgb(255, 90, 100)
        "forest" -> Color.rgb(130, 225, 70); "amoled" -> Color.rgb(150, 150, 172)
        else -> Color.rgb(191, 90, 242)
    }
}

/** Decides whether the live background moves: off by the switch, in Battery Saver, or (optionally) when the battery is 15% or less and not charging. */
object Motion {
    fun apply(ctx: android.content.Context) {
        val p = ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE)
        val saver = try { ctx.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode ?: false } catch (e: Exception) { false }
        var low = false
        if (p.getBoolean("low_batt_still", true)) {
            try {
                val i = ctx.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
                if (i != null) {
                    val lv = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                    val sc = i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100)
                    val st = i.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
                    val charging = st == android.os.BatteryManager.BATTERY_STATUS_CHARGING || st == android.os.BatteryManager.BATTERY_STATUS_FULL
                    low = lv >= 0 && sc > 0 && lv * 100 / sc <= 15 && !charging
                }
            } catch (e: Exception) { }
        }
        AuroraDrawable.animate = p.getBoolean("bg_anim", true) && !saver && !low
    }
}

/** The 5 themes. The choice is saved in the "riya" preferences under "theme". */
object Themes {
    val all = listOf(
        AppTheme("ocean", "Ocean Night",
            intArrayOf(Color.rgb(3, 9, 20), Color.rgb(6, 20, 40), Color.rgb(2, 8, 18)),
            arrayOf(intArrayOf(0, 190, 255), intArrayOf(20, 235, 170), intArrayOf(45, 105, 255), intArrayOf(120, 245, 255)),
            arrayOf(intArrayOf(0, 200, 255), intArrayOf(20, 230, 175), intArrayOf(50, 110, 255)),
            intArrayOf(150, 235, 255), intArrayOf(120, 220, 255),
            intArrayOf(Color.rgb(0, 205, 190), Color.rgb(20, 140, 255), Color.rgb(85, 100, 255)),
            intArrayOf(Color.rgb(0, 190, 255), Color.rgb(20, 235, 170), Color.rgb(45, 105, 255))),
        AppTheme("violet", "Violet Dream",
            intArrayOf(Color.rgb(12, 4, 24), Color.rgb(26, 10, 48), Color.rgb(10, 3, 20)),
            arrayOf(intArrayOf(170, 80, 255), intArrayOf(255, 70, 190), intArrayOf(90, 90, 255), intArrayOf(230, 170, 255)),
            arrayOf(intArrayOf(180, 90, 255), intArrayOf(255, 80, 190), intArrayOf(100, 100, 255)),
            intArrayOf(235, 190, 255), intArrayOf(200, 140, 255),
            intArrayOf(Color.rgb(160, 80, 255), Color.rgb(230, 70, 200), Color.rgb(255, 110, 150)),
            intArrayOf(Color.rgb(170, 80, 255), Color.rgb(255, 70, 190), Color.rgb(90, 90, 255))),
        AppTheme("sunset", "Sunset Ember",
            intArrayOf(Color.rgb(22, 6, 6), Color.rgb(42, 14, 10), Color.rgb(16, 4, 4)),
            arrayOf(intArrayOf(255, 110, 40), intArrayOf(255, 60, 100), intArrayOf(255, 190, 60), intArrayOf(255, 170, 130)),
            arrayOf(intArrayOf(255, 120, 40), intArrayOf(255, 70, 100), intArrayOf(255, 190, 60)),
            intArrayOf(255, 210, 160), intArrayOf(255, 160, 100),
            intArrayOf(Color.rgb(255, 150, 30), Color.rgb(255, 80, 70), Color.rgb(230, 40, 120)),
            intArrayOf(Color.rgb(255, 110, 40), Color.rgb(255, 60, 100), Color.rgb(255, 190, 60))),
        AppTheme("forest", "Emerald Forest",
            intArrayOf(Color.rgb(2, 14, 8), Color.rgb(5, 30, 18), Color.rgb(2, 10, 6)),
            arrayOf(intArrayOf(30, 220, 120), intArrayOf(150, 235, 60), intArrayOf(0, 170, 140), intArrayOf(170, 255, 200)),
            arrayOf(intArrayOf(30, 220, 120), intArrayOf(0, 180, 150), intArrayOf(150, 230, 60)),
            intArrayOf(190, 255, 200), intArrayOf(110, 230, 160),
            intArrayOf(Color.rgb(30, 200, 110), Color.rgb(0, 170, 150), Color.rgb(110, 200, 60)),
            intArrayOf(Color.rgb(30, 220, 120), Color.rgb(150, 235, 60), Color.rgb(0, 170, 140))),
        AppTheme("amoled", "Pure Black",
            intArrayOf(Color.rgb(0, 0, 0), Color.rgb(6, 6, 8), Color.rgb(0, 0, 0)),
            arrayOf(intArrayOf(120, 120, 140), intArrayOf(80, 80, 100), intArrayOf(150, 150, 170), intArrayOf(200, 200, 215)),
            arrayOf(intArrayOf(110, 110, 130), intArrayOf(80, 80, 100), intArrayOf(140, 140, 160)),
            intArrayOf(210, 210, 225), intArrayOf(150, 150, 170),
            intArrayOf(Color.rgb(90, 90, 105), Color.rgb(120, 120, 140), Color.rgb(150, 150, 170)),
            intArrayOf(Color.rgb(0, 0, 0), Color.rgb(90, 90, 105), Color.rgb(200, 200, 215)))
    )

    @Volatile var index = 0
    /** Soft glow colour of the current theme with the given alpha (for shadows and thin borders). */
    fun glow(alpha: Int): Int = Color.argb(alpha, current.edge[0], current.edge[1], current.edge[2])
    val current: AppTheme get() = all[index.coerceIn(0, all.size - 1)]

    /** Reads the saved choice. Call at the start of every screen. */
    fun load(ctx: android.content.Context) {
        val id = ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE).getString("theme", "ocean")
        index = all.indexOfFirst { it.id == id }.let { if (it < 0) 0 else it }
    }

    fun save(ctx: android.content.Context, i: Int) {
        index = i
        ctx.applicationContext.getSharedPreferences("riya", android.content.Context.MODE_PRIVATE).edit().putString("theme", all[i].id).apply()
    }
}

/**
 * Live background (5 themes, see Themes). Default OCEAN NIGHT: Deep midnight-navy with slowly drifting cyan, emerald and electric-blue light, three layers
 * of soft flowing waves along the bottom and tiny glowing particles that float upward. Calm, clean and light on battery:
 * nothing is allocated per frame, the animation is capped at ~20 fps (and is off in Battery Saver) and stops by itself when the screen is hidden.
 * AuroraDrawable.animate = false gives a still version.
 */
class AuroraDrawable(private val density: Float) : Drawable() {
    private val th = Themes.current
    companion object { @Volatile var animate = true }

    private class Glow(val shader: RadialGradient, val fx: Float, val fy: Float, val r: Float,
                       val ax: Float, val ay: Float, val sp: Float, val ph: Float, val alpha: Int)

    private var w = 0f
    private var h = 0f
    private var t = 5f
    private var t0 = 0L
    private var lastInv = 0L
    private var anim: android.animation.ValueAnimator? = null
    private var baseShader: LinearGradient? = null
    private var vignette: RadialGradient? = null
    private val waveShader = arrayOfNulls<LinearGradient>(3)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val screen = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SCREEN)
    private val path = android.graphics.Path()

    private fun unit(r: Int, g: Int, b: Int) = RadialGradient(0f, 0f, 1f,
        intArrayOf(Color.argb(255, r, g, b), Color.argb(100, r, g, b), Color.argb(0, r, g, b)), floatArrayOf(0f, 0.40f, 1f), Shader.TileMode.CLAMP)

    private val glows = listOf(
        Glow(unit(th.glow[0][0], th.glow[0][1], th.glow[0][2]), 0.15f, 0.10f, 0.95f, 0.10f, 0.05f, 0.16f, 0.0f, 120),
        Glow(unit(th.glow[1][0], th.glow[1][1], th.glow[1][2]), 0.90f, 0.45f, 0.80f, 0.08f, 0.07f, 0.13f, 2.1f, 95),
        Glow(unit(th.glow[2][0], th.glow[2][1], th.glow[2][2]), 0.30f, 0.85f, 0.95f, 0.09f, 0.05f, 0.18f, 4.0f, 110),
        Glow(unit(th.glow[3][0], th.glow[3][1], th.glow[3][2]), 0.65f, 0.20f, 0.35f, 0.14f, 0.06f, 0.24f, 1.2f, 55)
    )

    // floating particles (fixed random layout, motion is computed from time)
    private val rnd = java.util.Random(5L)
    private val partN = 38
    private val px = FloatArray(partN) { rnd.nextFloat() }
    private val pph = FloatArray(partN) { rnd.nextFloat() }
    private val psp = FloatArray(partN) { 0.012f + rnd.nextFloat() * 0.028f }
    private val pr = FloatArray(partN) { 0.9f + rnd.nextFloat() * 2.2f }
    private val psw = FloatArray(partN) { 6f + rnd.nextFloat() * 14f }

    override fun onBoundsChange(b: Rect) {
        w = b.width().toFloat()
        h = b.height().toFloat()
        if (w <= 0f || h <= 0f) { baseShader = null; vignette = null; return }
        baseShader = LinearGradient(0f, 0f, 0f, h,
            th.base, floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        vignette = RadialGradient(w * 0.5f, h * 0.5f, Math.hypot(w.toDouble(), h.toDouble()).toFloat() * 0.62f,
            intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(0, 0, 0, 0), Color.argb(120, 0, 4, 10)), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        val top = h * 0.60f
        val cols = th.wave
        for (i in 0..2) {
            val c = cols[i]
            waveShader[i] = LinearGradient(0f, top, 0f, h,
                intArrayOf(Color.argb(95 - i * 15, c[0], c[1], c[2]), Color.argb(8, c[0], c[1], c[2])), null, Shader.TileMode.CLAMP)
        }
    }

    // ---------------------------------------------------------------- animation clock
    override fun setVisible(visible: Boolean, restart: Boolean): Boolean {
        val changed = super.setVisible(visible, restart)
        if (visible) startAnim() else stopAnim()
        return changed
    }

    private fun startAnim() {
        if (!animate || anim != null) return
        val a = android.animation.ValueAnimator.ofFloat(0f, 1f)
        a.duration = 1000L
        a.repeatCount = android.animation.ValueAnimator.INFINITE
        a.interpolator = android.view.animation.LinearInterpolator()
        t0 = android.os.SystemClock.uptimeMillis() - (t * 1000f).toLong()
        a.addUpdateListener {
            if (!animate) { stopAnim(); invalidateSelf() }
            else {
                val now = android.os.SystemClock.uptimeMillis()
                if (now - lastInv >= 48L) { lastInv = now; t = (now - t0) / 1000f; invalidateSelf() }
            }
        }
        anim = a
        a.start()
    }

    private fun stopAnim() { anim?.cancel(); anim = null }

    // ---------------------------------------------------------------- frame
    override fun draw(canvas: Canvas) {
        if (w <= 0f || h <= 0f) return
        val tt = t
        // 1) midnight base
        paint.xfermode = null
        paint.shader = baseShader
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)

        // 2) drifting light
        paint.xfermode = screen
        val big = Math.max(w, h)
        for (g in glows) {
            val cx = w * (g.fx + g.ax * Math.sin((tt * g.sp + g.ph).toDouble()).toFloat())
            val cy = h * (g.fy + g.ay * Math.cos((tt * g.sp * 0.9f + g.ph).toDouble()).toFloat())
            val r = g.r * big
            canvas.save()
            canvas.translate(cx, cy)
            canvas.scale(r, r)
            paint.shader = g.shader
            paint.alpha = g.alpha
            canvas.drawCircle(0f, 0f, 1f, paint)
            canvas.restore()
        }

        // 3) three layers of flowing waves
        for (i in 0..2) {
            val baseY = h * (0.72f + 0.065f * i)
            val amp = h * (0.022f + 0.007f * i)
            val k = (2.0 * Math.PI / (w * (1.00f - 0.18f * i))).toFloat()
            val sp = 0.45f + 0.22f * i
            val ph = i * 1.7f
            path.reset()
            path.moveTo(0f, h)
            var x = 0f
            val step = Math.max(8f, w / 36f)
            while (x <= w + step) {
                val y = baseY + amp * Math.sin((k * x + tt * sp + ph).toDouble()).toFloat() +
                    amp * 0.5f * Math.sin((k * 1.9f * x - tt * sp * 0.7f).toDouble()).toFloat()
                path.lineTo(x, y)
                x += step
            }
            path.lineTo(w + step, h)
            path.close()
            paint.shader = waveShader[i]
            paint.alpha = 255
            canvas.drawPath(path, paint)
        }

        // 4) tiny glowing particles floating up
        paint.shader = null
        for (i in 0 until partN) {
            val f = (tt * psp[i] + pph[i]) % 1f
            val y = h * (1.05f - 1.1f * f)
            val x = px[i] * w + Math.sin((tt * 0.55f + pph[i] * 6.28f).toDouble()).toFloat() * psw[i] * density
            val fade = Math.sin((f * Math.PI)).toFloat()
            paint.color = Color.argb((150 * fade).toInt().coerceIn(0, 255), th.particle[0], th.particle[1], th.particle[2])
            canvas.drawCircle(x, y, pr[i] * density, paint)
        }

        // 5) soft edge shading
        paint.xfermode = null
        paint.shader = vignette
        paint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}

/** Glass, inset and neon-accent surfaces used by every screen. */
object Fx {
    val cyan: Int get() = Color.rgb(Themes.current.edge[0] - 20, Themes.current.edge[1] - 10, Themes.current.edge[2])

    /** Frosted glass card: translucent white gradient with a thin cyan edge. */
    fun glass(radius: Float, density: Float): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.argb(58, 255, 255, 255), Color.argb(20, 255, 255, 255))).apply {
            cornerRadius = radius
            setStroke(maxOf(1, (density * 1.3f).toInt()), Color.argb(110, Themes.current.edge[0], Themes.current.edge[1], Themes.current.edge[2]))
        }

    /** Recessed field / unselected control. */
    fun inset(radius: Float): GradientDrawable = GradientDrawable().apply {
        setColor(Color.argb(38, 255, 255, 255))
        cornerRadius = radius
        setStroke(1, Color.argb(30, 255, 255, 255))
    }

    /** Primary button: teal to blue to indigo gradient. */
    fun accent(radius: Float): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            Themes.current.accent).apply {
            cornerRadius = radius
            setStroke(1, Color.argb(100, 255, 255, 255))
        }
}

/** Shown once per app launch. */
object Boot { @Volatile var shown = false }

/**
 * Neon microphone button. A glowing ring turns slowly while the assistant is busy (listening, thinking, speaking)
 * and sits still and dim when it is stopped. The animation loop only runs while something is happening and the window is visible.
 */
class NeonMicView(ctx: android.content.Context) : android.view.View(ctx) {
    @Volatile var mode = "stopped"       // stopped | idle | listening | thinking | speaking
        set(v) { if (field != v) { field = v; if (v == "stopped" || v == "idle") stopLoop() else startLoop(); invalidate() } }

    private val d = resources.displayMetrics.density
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3.2f * d }
    private val disk = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.argb(150, 8, 10, 26) }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val icon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.6f * d; strokeCap = Paint.Cap.ROUND }
    private val body = android.graphics.RectF()
    private val cup = android.graphics.RectF()
    private var sweep: android.graphics.SweepGradient? = null
    private var haze: RadialGradient? = null
    private var angle = 0f
    private var last = 0L
    private var looping = false
    private val frame = object : Runnable {
        override fun run() {
            if (!looping) return
            val now = System.nanoTime()
            if (last != 0L) angle = (angle + (now - last) / 1_000_000_000f * (if (mode == "listening") 110f else 60f)) % 360f
            last = now
            invalidate()
            postOnAnimation(this)
        }
    }

    private fun startLoop() { if (looping || windowVisibility != VISIBLE || !isAttachedToWindow) return; looping = true; last = 0L; postOnAnimation(frame) }
    private fun stopLoop() { looping = false; removeCallbacks(frame) }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); if (mode != "stopped" && mode != "idle") startLoop() }
    override fun onDetachedFromWindow() { stopLoop(); super.onDetachedFromWindow() }
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) { if (mode != "stopped" && mode != "idle") startLoop() } else stopLoop()
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val cx = w / 2f; val cy = h / 2f
        sweep = android.graphics.SweepGradient(cx, cy,
            Themes.current.accent.let { intArrayOf(it[0], it[1], it[2], Color.rgb(Themes.current.particle[0], Themes.current.particle[1], Themes.current.particle[2]), it[0]) }, null)
        haze = RadialGradient(cx, cy, minOf(w, h) / 2f, intArrayOf(Color.argb(120, 100, 150, 255), Color.argb(0, 100, 150, 255)), null, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val r = minOf(w, h) / 2f - 8f * d
        val on = mode != "stopped"
        if (on) { glow.shader = haze; canvas.drawCircle(cx, cy, minOf(w, h) / 2f, glow) }
        canvas.drawCircle(cx, cy, r, disk)
        if (on) {
            ring.shader = sweep
            canvas.save(); canvas.rotate(angle, cx, cy); canvas.drawCircle(cx, cy, r, ring); canvas.restore()
        } else {
            ring.shader = null; ring.color = Color.argb(120, 142, 142, 147)
            canvas.drawCircle(cx, cy, r, ring)
        }
        icon.color = if (on) Color.WHITE else Color.rgb(142, 142, 147)
        val u = r / 10f
        body.set(cx - 2.4f * u, cy - 5.6f * u, cx + 2.4f * u, cy + 1.6f * u)
        canvas.drawRoundRect(body, 2.4f * u, 2.4f * u, icon)
        cup.set(cx - 4.4f * u, cy - 3.2f * u, cx + 4.4f * u, cy + 3.8f * u)
        canvas.drawArc(cup, 0f, 180f, false, icon)
        canvas.drawLine(cx, cy + 3.8f * u, cx, cy + 6.2f * u, icon)
        canvas.drawLine(cx - 2.2f * u, cy + 6.2f * u, cx + 2.2f * u, cy + 6.2f * u, icon)
    }
}
