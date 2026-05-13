package com.example.simple_apps

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.SurfaceView
import kotlin.math.abs
import java.util.*

class SnakeView(context: Context) : SurfaceView(context), Runnable {

    private var thread: Thread? = null
    private var isPlaying = false

    private val paint = Paint()
    private val snake = ArrayList<Point>()
    private var food = Point()

    private var direction = "RIGHT"
    private var nextDirection = "RIGHT"

    private var cellSize = 40
    private var score = 0
    private var isGameOver = false

    private var startX = 0f
    private var startY = 0f

    init {
        resetGame()
    }

    private fun resetGame() {
        snake.clear()
        snake.add(Point(10, 10))
        snake.add(Point(9, 10))
        snake.add(Point(8, 10))

        direction = "RIGHT"
        nextDirection = "RIGHT"
        score = 0
        isGameOver = false

        spawnFood()
    }

    private fun spawnFood() {
        val random = Random()
        food.x = random.nextInt(25)
        food.y = random.nextInt(40)
    }

    override fun run() {
        while (isPlaying) {
            update()
            draw()
            sleep()
        }
    }

    private fun update() {
        if (isGameOver) return

        direction = nextDirection

        val head = Point(snake[0].x, snake[0].y)

        when (direction) {
            "UP" -> head.y--
            "DOWN" -> head.y++
            "LEFT" -> head.x--
            "RIGHT" -> head.x++
        }

        if (head.x < 0 || head.y < 0 || head.x > 25 || head.y > 40) {
            isGameOver = true
            return
        }

        for (i in snake) {
            if (i == head) {
                isGameOver = true
                return
            }
        }

        snake.add(0, head)

        if (head.x == food.x && head.y == food.y) {
            score += 10
            spawnFood()
        } else {
            snake.removeAt(snake.size - 1)
        }
    }

    private fun draw() {
        if (holder.surface.isValid) {
            val canvas = holder.lockCanvas()

            canvas.drawColor(Color.parseColor("#121212"))

            // Grid
            paint.color = Color.parseColor("#1E1E1E")
            for (i in 0..25) {
                canvas.drawLine((i * cellSize).toFloat(), 0f, (i * cellSize).toFloat(), height.toFloat(), paint)
            }
            for (i in 0..40) {
                canvas.drawLine(0f, (i * cellSize).toFloat(), width.toFloat(), (i * cellSize).toFloat(), paint)
            }

            // Snake
            for ((index, p) in snake.withIndex()) {
                paint.color = if (index == 0) Color.parseColor("#00FFAA") else Color.parseColor("#00CC88")

                canvas.drawRoundRect(
                    RectF(
                        (p.x * cellSize).toFloat(),
                        (p.y * cellSize).toFloat(),
                        ((p.x + 1) * cellSize).toFloat(),
                        ((p.y + 1) * cellSize).toFloat()
                    ),
                    12f,
                    12f,
                    paint
                )
            }

            // Food
            paint.color = Color.RED
            canvas.drawCircle(
                (food.x * cellSize + cellSize / 2).toFloat(),
                (food.y * cellSize + cellSize / 2).toFloat(),
                (cellSize / 2).toFloat(),
                paint
            )

            // Score
            paint.color = Color.WHITE
            paint.textSize = 70f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("Score: $score", (width / 2).toFloat(), 80f, paint)

            // Game Over
            if (isGameOver) {
                paint.color = Color.RED
                paint.textSize = 100f
                canvas.drawText("GAME OVER", (width / 2).toFloat(), (height / 2).toFloat(), paint)

                paint.color = Color.WHITE
                paint.textSize = 50f
                canvas.drawText("Tap to Restart", (width / 2).toFloat(), (height / 2 + 80).toFloat(), paint)
            }

            holder.unlockCanvasAndPost(canvas)
        }
    }

    private fun sleep() {
        try {
            Thread.sleep(120)
        } catch (_: Exception) {
        }
    }

    fun resume() {
        isPlaying = true
        thread = Thread(this)
        thread!!.start()
    }

    fun pause() {
        isPlaying = false
        thread?.join()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {

        if (isGameOver) {
            resetGame()
            return true
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                startY = event.y
            }

            MotionEvent.ACTION_UP -> {
                val dx = event.x - startX
                val dy = event.y - startY

                if (abs(dx) > abs(dy)) {
                    if (dx > 0 && direction != "LEFT") nextDirection = "RIGHT"
                    else if (dx < 0 && direction != "RIGHT") nextDirection = "LEFT"
                } else {
                    if (dy > 0 && direction != "UP") nextDirection = "DOWN"
                    else if (dy < 0 && direction != "DOWN") nextDirection = "UP"
                }
            }
        }
        return true
    }
}