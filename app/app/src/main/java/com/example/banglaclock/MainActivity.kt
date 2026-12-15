package com.example.banglaclock

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import android.widget.*
import android.os.Handler
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private var modern = false
    private var bengali = true
    private var red = Color.rgb(190, 20, 35)
    private lateinit var clock: ClockView
    private lateinit var timeText: TextView
    private lateinit var dateText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            timeText.text = formatTime()
            dateText.text = SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale.getDefault()
            ).format(Date())
            clock.invalidate()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(24, 30, 24, 24)
            setBackgroundColor(Color.rgb(18, 22, 32))
        }

        val title = TextView(this).apply {
            text = "বাংলা ঘড়ি"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = android.view.Gravity.CENTER
        }
        root.addView(title)

        clock = ClockView(this)
        root.addView(clock, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        timeText = TextView(this).apply {
            textSize = 35f
            gravity = android.view.Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(timeText)

        dateText = TextView(this).apply {
            textSize = 16f
            gravity = android.view.Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }
        root.addView(dateText)

        val designs = LinearLayout(this).apply {
            gravity = android.view.Gravity.CENTER
        }

        val classic = Button(this).apply {
            text = "Classic"
            setOnClickListener {
                modern = false
                clock.invalidate()
            }
        }

        val modernButton = Button(this).apply {
            text = "Modern"
            setOnClickListener {
                modern = true
                clock.invalidate()
            }
        }

        designs.addView(classic)
        designs.addView(modernButton)
        root.addView(designs)

        val options = LinearLayout(this).apply {
            gravity = android.view.Gravity.CENTER
        }

        val digitButton = Button(this).apply {
            text = "বাংলা / English"
            setOnClickListener {
                bengali = !bengali
                clock.invalidate()
                timeText.text = formatTime()
            }
        }

        val colorButton = Button(this).apply {
            text = "রং পরিবর্তন"
            setOnClickListener {
                red = if (red == Color.RED)
                    Color.rgb(30, 150, 230)
                else Color.RED
                clock.invalidate()
            }
        }

        options.addView(digitButton)
        options.addView(colorButton)
        root.addView(options)

        setContentView(root)
        handler.post(ticker)
    }

    private fun formatTime(): String {
        val value = SimpleDateFormat(
            "hh:mm:ss a", Locale.getDefault()
        ).format(Date())

        return if (bengali) value.map {
            if (it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it - '0']
            else it
        }.joinToString("") else value
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    inner class ClockView(context: android.content.Context) :
        View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width / 2f
            val cy = height / 2f
            val radius = minOf(width, height) * 0.38f

            paint.color = if (modern)
                Color.rgb(35, 45, 65) else Color.WHITE
            paint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, radius, paint)

            paint.color = red
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 5f
            canvas.drawCircle(cx, cy, radius, paint)

            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = radius * 0.16f

            for (i in 1..12) {
                val angle = Math.PI * i / 6 - Math.PI / 2
                val x = cx + (radius * 0.78 * kotlin.math.cos(angle)).toFloat()
                val y = cy + (radius * 0.78 * kotlin.math.sin(angle)).toFloat() +
                    paint.textSize / 3

                val number = if (bengali)
                    "০১২৩৪৫৬৭৮৯"[i % 10].toString()
                else i.toString()

                paint.color = if (modern) Color.WHITE else Color.BLACK
                canvas.drawText(number, x, y, paint)
            }

            val cal = java.util.Calendar.getInstance()
            val second = cal.get(java.util.Calendar.SECOND)
            val minute = cal.get(java.util.Calendar.MINUTE)
            val hour = cal.get(java.util.Calendar.HOUR)

            drawHand(canvas, cx, cy, radius * 0.48f,
                (hour + minute / 60f) * 30f, 9f)
            drawHand(canvas, cx, cy, radius * 0.68f,
                minute * 6f, 6f)
            drawHand(canvas, cx, cy, radius * 0.76f,
                second * 6f, 3f, red)

            paint.color = red
            canvas.drawCircle(cx, cy, 8f, paint)
        }

        private fun drawHand(
            canvas: Canvas, cx: Float, cy: Float,
            length: Float, degrees: Float, stroke: Float,
            color: Int = Color.BLACK
        ) {
            val angle = Math.toRadians(degrees - 90.0)
            paint.color = color
            paint.strokeWidth = stroke
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(
                cx, cy,
                cx + length * kotlin.math.cos(angle).toFloat(),
                cy + length * kotlin.math.sin(angle).toFloat(),
                paint
            )
        }
    }
}
