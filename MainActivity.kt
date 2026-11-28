package com.swel.swiftlauncher

import android.app.Activity
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.view.WindowManager
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {
    companion object {
        init { System.loadLibrary("swift_voxel") }
        @JvmStatic external fun nativeVersion(): String
        @JvmStatic external fun nativeBlockCount(): Int
        @JvmStatic external fun nativePlaceBlock(x: Int, y: Int, z: Int, block: Int): Int
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(GameView())
    }

    inner class GameView : View(this) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var pointerX = 0f
        private var pointerY = 0f
        private var hasPointer = false
        private var blocks = 0
        private var selected = 1

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            canvas.drawColor(Color.rgb(112, 177, 220))

            // Distant hills
            paint.color = Color.rgb(87, 145, 93)
            canvas.drawOval(-w * .2f, h * .42f, w * .55f, h * 1.05f, paint)
            canvas.drawOval(w * .35f, h * .38f, w * 1.15f, h * 1.1f, paint)

            // Ground plane and block-grid prototype
            val cell = min(w / 11f, h / 7f)
            val startX = w * .5f
            val startY = h * .58f
            for (row in 0..3) {
                for (col in -4..4) {
                    val x = startX + (col - row * .5f) * cell
                    val y = startY + row * cell * .48f
                    drawCube(canvas, x, y, cell * .72f,
                        if ((row + col) % 3 == 0) Color.rgb(115, 164, 78) else Color.rgb(130, 177, 83))
                }
            }

            // HUD
            paint.color = Color.argb(190, 20, 30, 25)
            canvas.drawRoundRect(RectF(24f, 22f, 410f, 112f), 18f, 18f, paint)
            paint.color = Color.WHITE
            paint.textSize = 28f
            canvas.drawText("SWIFT  /  RUST EDITION", 45f, 59f, paint)
            paint.textSize = 19f
            canvas.drawText("Native voxel prototype  •  Blocks: $blocks", 45f, 89f, paint)

            // Place-block button
            paint.color = Color.rgb(40, 104, 64)
            canvas.drawRoundRect(RectF(w - 230f, h - 112f, w - 35f, h - 35f), 18f, 18f, paint)
            paint.color = Color.WHITE
            paint.textSize = 25f
            canvas.drawText("PLACE BLOCK", w - 210f, h - 64f, paint)

            // Cursor: visible on touch and mouse
            if (hasPointer) {
                paint.color = Color.WHITE
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f
                canvas.drawCircle(pointerX, pointerY, 13f, paint)
                canvas.drawLine(pointerX - 19f, pointerY, pointerX + 19f, pointerY, paint)
                canvas.drawLine(pointerX, pointerY - 19f, pointerX, pointerY + 19f, paint)
                paint.style = Paint.Style.FILL
            }
        }

        private fun drawCube(c: Canvas, x: Float, y: Float, s: Float, top: Int) {
            val half = s * .5f
            val depth = s * .32f
            val path = android.graphics.Path().apply {
                moveTo(x, y - depth); lineTo(x + half, y); lineTo(x, y + depth); lineTo(x - half, y); close()
            }
            paint.color = top
            c.drawPath(path, paint)
            val left = android.graphics.Path().apply {
                moveTo(x - half, y); lineTo(x, y + depth); lineTo(x, y + depth + s * .42f); lineTo(x - half, y + s * .42f); close()
            }
            paint.color = Color.rgb(91, 128, 62); c.drawPath(left, paint)
            val right = android.graphics.Path().apply {
                moveTo(x + half, y); lineTo(x, y + depth); lineTo(x, y + depth + s * .42f); lineTo(x + half, y + s * .42f); close()
            }
            paint.color = Color.rgb(73, 109, 55); c.drawPath(right, paint)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            pointerX = event.x; pointerY = event.y; hasPointer = true
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.x > width - 250f && event.y > height - 140f) {
                    blocks += nativePlaceBlock(blocks, 0, 0, selected).coerceAtLeast(0)
                }
            }
            invalidate()
            return true
        }

        override fun onGenericMotionEvent(event: MotionEvent): Boolean {
            if (event.action == MotionEvent.ACTION_HOVER_MOVE || event.action == MotionEvent.ACTION_MOVE) {
                pointerX = event.x; pointerY = event.y; hasPointer = true; invalidate()
                return true
            }
            if (event.action == MotionEvent.ACTION_BUTTON_PRESS) {
                blocks += nativePlaceBlock(blocks, 0, 0, selected).coerceAtLeast(0)
                invalidate()
                return true
            }
            return super.onGenericMotionEvent(event)
        }
    }
}
