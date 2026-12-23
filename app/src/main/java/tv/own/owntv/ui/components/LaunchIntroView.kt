package tv.own.owntv.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import tv.own.owntv.R
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** A short, local reveal of our own mark, drawn above the already-loaded launch destination. */
internal class LaunchIntroView(context: Context) : View(context) {
    private val mark = requireNotNull(context.getDrawable(R.drawable.lamaz_lumiere_intro)).mutate()
    private val wordmark = requireNotNull(context.getDrawable(R.drawable.lamaz_lumiere_wordmark)).mutate()
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rayColors = intArrayOf(0xFF7061FF.toInt(), 0xFFA38AFF.toInt(), 0xFFEACDFF.toInt(), 0xFF76DDEB.toInt())
    private var progress = 0f
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1120L
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedFraction
            invalidate()
        }
        doOnEnd { (parent as? ViewGroup)?.removeView(this@LaunchIntroView) }
    }

    fun start() = animator.start()

    override fun onDetachedFromWindow() {
        animator.removeAllListeners()
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w == 0 || h == 0) return
        glowPaint.shader = RadialGradient(
            w / 2f, h * 0.43f, min(w, h) * 0.58f,
            0xFF30246B.toInt(), Color.TRANSPARENT, Shader.TileMode.CLAMP,
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val unit = min(w, h) / 720f
        val fade = phase(0.74f, 1f)
        val alpha = ((1f - fade) * 255).roundToInt()
        val layer = canvas.saveLayerAlpha(0f, 0f, w, h, alpha)
        canvas.drawColor(0xFF0F0D19.toInt())
        val energy = sin(phase(0f, 0.76f) * Math.PI).toFloat().coerceAtLeast(0f)
        glowPaint.alpha = (60 + energy * 155).roundToInt()
        canvas.drawRect(0f, 0f, w, h, glowPaint)

        val sweep = phase(0f, 0.65f)
        val rays = canvas.save()
        canvas.rotate(-16f, w / 2f, h / 2f)
        val spread = 28f * unit + sweep * w * 0.42f
        for (index in -4..4) {
            val x = w / 2f + index * spread / 8f
            rayPaint.color = rayColors[(index + 8) % rayColors.size]
            rayPaint.alpha = (energy * (21 + (4 - kotlin.math.abs(index)) * 7)).roundToInt()
            val halfWidth = unit * (0.7f + energy)
            canvas.drawRect(x - halfWidth, -h * 0.2f, x + halfWidth, h * 1.2f, rayPaint)
        }
        canvas.restoreToCount(rays)

        val reveal = phase(0.15f, 0.49f)
        val centerX = w / 2f
        val centerY = h * 0.43f
        val radius = unit * (84f + 18f * reveal)
        mark.alpha = (reveal * 255).roundToInt()
        mark.setBounds(
            (centerX - radius).roundToInt(), (centerY - radius).roundToInt(),
            (centerX + radius).roundToInt(), (centerY + radius).roundToInt(),
        )
        mark.draw(canvas)
        val nameWidth = 354f * unit
        val nameY = centerY + 75f * unit
        wordmark.alpha = (phase(0.31f, 0.59f) * 255).roundToInt()
        wordmark.setBounds(
            (centerX - nameWidth / 2).roundToInt(), nameY.roundToInt(),
            (centerX + nameWidth / 2).roundToInt(), (nameY + nameWidth * 0.4f).roundToInt(),
        )
        wordmark.draw(canvas)
        canvas.restoreToCount(layer)
    }

    private fun phase(start: Float, end: Float): Float = ((progress - start) / (end - start)).coerceIn(0f, 1f)
}
