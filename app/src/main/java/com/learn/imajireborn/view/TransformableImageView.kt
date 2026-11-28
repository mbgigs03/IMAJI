package com.learn.imajireborn.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.withMatrix
import kotlin.math.hypot

class TransformableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var bitmap: Bitmap? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // 4 corner points in destination (dst)
    private val dst = arrayOf(
        PointF(200f, 200f), PointF(600f, 200f),
        PointF(200f, 600f), PointF(600f, 600f)
    )

    private val src = arrayOf(
        PointF(0f, 0f), PointF(1f, 0f),
        PointF(0f, 1f), PointF(1f, 1f)
    )

    private var activePoint: Int = -1
    private var isLocked = false

    fun setBitmap(bmp: Bitmap) {
        bitmap = bmp
        invalidate()
    }

    fun setLocked(locked: Boolean) {
        isLocked = locked
        invalidate()
    }

    override fun getMatrix(): Matrix {
        val matrix = Matrix()
        val srcPts = FloatArray(8)
        val dstPts = FloatArray(8)
        for (i in 0 until 4) {
            srcPts[i * 2] = src[i].x * bitmap!!.width
            srcPts[i * 2 + 1] = src[i].y * bitmap!!.height
            dstPts[i * 2] = dst[i].x
            dstPts[i * 2 + 1] = dst[i].y
        }
        matrix.setPolyToPoly(srcPts, 0, dstPts, 0, 4)
        return matrix
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        bitmap?.let {
            canvas.withMatrix(getMatrix()) {
                drawBitmap(it, 0f, 0f, paint)
            }

            if (!isLocked) {
                paint.color = Color.WHITE
                for (point in dst) {
                    canvas.drawCircle(point.x, point.y, 20f, paint)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isLocked) return false

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                activePoint = dst.indexOfFirst {
                    hypot(event.x - it.x, event.y - it.y) < 50f
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (activePoint != -1) {
                    dst[activePoint].x = event.x
                    dst[activePoint].y = event.y
                    invalidate()
                }
            }

            MotionEvent.ACTION_UP -> {
                activePoint = -1
            }
        }
        return true
    }

    fun hasBitmap(): Boolean {
        return bitmap != null
    }
}
