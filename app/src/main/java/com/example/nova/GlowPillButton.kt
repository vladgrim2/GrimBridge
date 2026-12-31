package com.example.nova

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton

class GlowPillButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.buttonStyle
) : AppCompatButton(context, attrs, defStyleAttr), NovaLanguage.LocalizedText {

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val focusPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val focusRect = RectF()

    private var fillColor: Int = Color.rgb(0xEA, 0xB3, 0x08)
    private var strokeColor: Int = Color.rgb(0xCA, 0x8A, 0x04)
    private var insetX: Float = dp(6f)
    private var insetY: Float = dp(4f)

    init {
        background = null
        stateListAnimator = null
        isAllCaps = true
    }

    fun setPillStyle(
        fillColor: Int,
        glowColor: Int,
        highlightColor: Int = fillColor,
        insetX: Float = 6f,
        insetY: Float = 4f,
        blurRadius: Float = 0f,
    ) {
        this.fillColor = withAlpha(fillColor, 255)
        this.strokeColor = withAlpha(highlightColor, 255)
        this.insetX = dp(insetX.coerceAtMost(8f))
        this.insetY = dp(insetY.coerceAtMost(6f))
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        drawFlatButton(canvas)
        if (isFocused) drawFocusRing(canvas)
        super.onDraw(canvas)
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        invalidate()
    }

    private fun drawFocusRing(canvas: Canvas) {
        val gap = dp(4f)
        focusRect.set(rect.left - gap, rect.top - gap, rect.right + gap, rect.bottom + gap)
        if (focusRect.width() <= 0f || focusRect.height() <= 0f) return
        val isCircle = kotlin.math.abs(focusRect.width() - focusRect.height()) <= dp(8f)
        val radius = if (isCircle) minOf(focusRect.width(), focusRect.height()) / 2f else dp(16f)

        focusPaint.reset()
        focusPaint.isAntiAlias = true
        focusPaint.style = Paint.Style.STROKE
        focusPaint.strokeWidth = dp(2.5f)
        focusPaint.color = FOCUS_GOLD
        canvas.drawRoundRect(focusRect, radius, radius, focusPaint)
    }

    private fun drawFlatButton(canvas: Canvas) {
        rect.set(insetX, insetY, width - insetX, height - insetY)
        if (rect.width() <= 0f || rect.height() <= 0f) return

        val isCircle = kotlin.math.abs(rect.width() - rect.height()) <= dp(8f)
        val radius = if (isCircle) minOf(rect.width(), rect.height()) / 2f else dp(14f)

        if (isCircle) {
            // Тонкое внешнее кольцо-рамка в стиле Incy
            strokePaint.reset()
            strokePaint.isAntiAlias = true
            strokePaint.style = Paint.Style.STROKE
            strokePaint.strokeWidth = dp(1.5f)
            strokePaint.color = Color.rgb(0x26, 0x26, 0x26)
            val outerGap = dp(5f)
            focusRect.set(rect.left - outerGap, rect.top - outerGap, rect.right + outerGap, rect.bottom + outerGap)
            canvas.drawRoundRect(focusRect, minOf(focusRect.width(), focusRect.height()) / 2f, minOf(focusRect.width(), focusRect.height()) / 2f, strokePaint)
        }

        fillPaint.reset()
        fillPaint.isAntiAlias = true
        fillPaint.style = Paint.Style.FILL
        fillPaint.color = fillColor
        canvas.drawRoundRect(rect, radius, radius, fillPaint)

        strokePaint.reset()
        strokePaint.isAntiAlias = true
        strokePaint.style = Paint.Style.STROKE
        strokePaint.strokeWidth = dp(1f)
        strokePaint.color = strokeColor
        canvas.drawRoundRect(rect, radius, radius, strokePaint)
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(
            alpha.coerceIn(0, 255),
            Color.red(color),
            Color.green(color),
            Color.blue(color),
        )
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    private companion object {
        val FOCUS_GOLD = Color.rgb(0xFF, 0xFF, 0xFF)
    }

    override fun setText(text: CharSequence?, type: BufferType?) = NovaLanguage.onSetText(this, text, type)

    override fun setTextDirect(text: CharSequence?, type: BufferType?) = super.setText(text, type)
}
