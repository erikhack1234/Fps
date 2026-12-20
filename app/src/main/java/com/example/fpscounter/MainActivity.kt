package com.example.fpscounter

import android.os.Bundle
import android.view.Choreographer
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), Choreographer.FrameCallback {

    private lateinit var fpsValue: TextView
    private lateinit var fpsHint: TextView
    private val choreographer: Choreographer by lazy { Choreographer.getInstance() }

    private var startTimeNanos: Long = 0L
    private var frames: Int = 0
    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fpsValue = findViewById(R.id.fpsValue)
        fpsHint = findViewById(R.id.fpsHint)
        fpsHint.text = getString(R.string.fps_hint)
    }

    override fun onResume() {
        super.onResume()
        startTimeNanos = 0L
        frames = 0
        running = true
        choreographer.postFrameCallback(this)
    }

    override fun onPause() {
        running = false
        choreographer.removeFrameCallback(this)
        super.onPause()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return

        if (startTimeNanos == 0L) {
            startTimeNanos = frameTimeNanos
        }

        frames++
        val elapsedNanos = frameTimeNanos - startTimeNanos
        if (elapsedNanos >= 1_000_000_000L) {
            val fps = frames * 1_000_000_000.0 / elapsedNanos.toDouble()
            fpsValue.text = String.format("%.1f FPS", fps)
            startTimeNanos = frameTimeNanos
            frames = 0
        }

        choreographer.postFrameCallback(this)
    }
}
