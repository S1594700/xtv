package com.github.avbox.osc.util

import android.os.Handler
import android.os.Looper
import android.view.Choreographer

object JankMonitor {

    private const val REPORT_THRESHOLD_MS = 300L
    private const val IDLE_GAP_MS = 5000L

    private var running = false
    private var lastFrameNanos = 0L

    fun start() {
        if (running || Looper.myLooper() != Looper.getMainLooper()) return
        running = true
        Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                val last = lastFrameNanos
                lastFrameNanos = frameTimeNanos
                val deltaMs = (frameTimeNanos - last) / 1_000_000L
                // Choreographer 只在产生帧时回调：长时间无帧属于空闲，超过 IDLE_GAP_MS 视为闲置而非卡顿
                if (last != 0L && deltaMs in REPORT_THRESHOLD_MS..IDLE_GAP_MS) {
                    AppLog.i("echo-jank main thread stalled ${deltaMs}ms")
                }
                if (running) Choreographer.getInstance().postFrameCallback(this)
            }
        })
    }
}
