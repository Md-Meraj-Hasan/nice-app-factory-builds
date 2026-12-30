package com.nicefactory.mp3editorstudio.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.math.max
import kotlin.random.Random

/**
 * Self-contained 60fps Canvas game loop with touch steering, obstacle spawning,
 * AABB collision detection, live score, pause/resume, and tap-to-restart.
 */
class GameEngineView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), SurfaceHolder.Callback, Runnable {

    companion object {
        /**
         * Pure JVM-testable helper: axis-aligned bounding box collision detection.
         */
        fun checkAabbOverlap(
            ax: Float, ay: Float, aw: Float, ah: Float,
            bx: Float, by: Float, bw: Float, bh: Float
        ): Boolean {
            return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
        }
    }

    private data class Obstacle(var x: Float, var y: Float, val w: Float, val h: Float, val speed: Float)

    @Volatile
    private var running = false
    @Volatile
    private var paused = false
    private var gameThread: Thread? = null

    private var playerX = 0f
    private var playerSize = 72f
    private val obstacles = mutableListOf<Obstacle>()
    private var spawnTimer = 0f
    private var score = 0
    private var highScore = 0
    private var gameOver = false

    var onScoreChanged: ((Int, Int) -> Unit)? = null

    private val bgPaint = Paint().apply { color = Color.parseColor("#0F172A") }
    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#14B8A6") }
    private val obstaclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F43F5E") }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 42f
        isFakeBoldText = true
    }

    init {
        holder.addCallback(this)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        if (playerX <= 0f && width > 0) {
            playerX = width / 2f - playerSize / 2f
        }
        resumeLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        playerX = playerX.coerceIn(0f, max(0f, width - playerSize))
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        pauseLoop()
    }

    fun resumeLoop() {
        if (running) return
        running = true
        paused = false
        gameThread = Thread(this, "GameEngineLoop").also { it.start() }
    }

    fun pauseLoop() {
        running = false
        try {
            gameThread?.join(500L)
        } catch (_: InterruptedException) {
        }
        gameThread = null
    }

    fun setPaused(shouldPause: Boolean) {
        paused = shouldPause
    }

    fun resetGame() {
        synchronized(obstacles) {
            obstacles.clear()
        }
        score = 0
        spawnTimer = 0f
        gameOver = false
        playerX = max(0f, width / 2f - playerSize / 2f)
        onScoreChanged?.invoke(score, highScore)
    }

    override fun run() {
        var lastTimeNs = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            val dt = ((now - lastTimeNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastTimeNs = now

            if (!paused && !gameOver && width > 0 && height > 0) {
                update(dt)
            }
            renderFrame()

            try {
                Thread.sleep(16L)
            } catch (_: InterruptedException) {
                break
            }
        }
    }

    private fun update(dt: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val playerY = h - playerSize * 2f

        spawnTimer += dt
        if (spawnTimer >= 0.75f) {
            spawnTimer = 0f
            val ow = 56f + Random.nextFloat() * 48f
            val ox = Random.nextFloat() * max(1f, w - ow)
            val speed = 260f + score * 6f
            synchronized(obstacles) {
                obstacles.add(Obstacle(ox, -ow, ow, 48f, speed))
            }
        }

        synchronized(obstacles) {
            val it = obstacles.iterator()
            while (it.hasNext()) {
                val o = it.next()
                o.y += o.speed * dt
                if (checkAabbOverlap(playerX, playerY, playerSize, playerSize, o.x, o.y, o.w, o.h)) {
                    gameOver = true
                    if (score > highScore) highScore = score
                    post { onScoreChanged?.invoke(score, highScore) }
                    break
                }
                if (o.y > h) {
                    it.remove()
                    score += 1
                    if (score > highScore) highScore = score
                    val s = score
                    val hs = highScore
                    post { onScoreChanged?.invoke(s, hs) }
                }
            }
        }
    }

    private fun renderFrame() {
        val canvas: Canvas = holder.lockCanvas() ?: return
        try {
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
            val playerY = height - playerSize * 2f
            canvas.drawRoundRect(playerX, playerY, playerX + playerSize, playerY + playerSize, 16f, 16f, playerPaint)

            synchronized(obstacles) {
                for (o in obstacles) {
                    canvas.drawRoundRect(o.x, o.y, o.x + o.w, o.y + o.h, 12f, 12f, obstaclePaint)
                }
            }

            canvas.drawText("Score: $score  Best: $highScore", 32f, 64f, textPaint)
            if (gameOver) {
                canvas.drawText("Game Over — Tap to Restart", 32f, height / 2f, textPaint)
            }
        } finally {
            holder.unlockCanvasAndPost(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (gameOver) {
                    resetGame()
                    return true
                }
                playerX = (event.x - playerSize / 2f).coerceIn(0f, max(0f, width - playerSize))
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                playerX = (event.x - playerSize / 2f).coerceIn(0f, max(0f, width - playerSize))
                return true
            }
            MotionEvent.ACTION_UP -> {
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
