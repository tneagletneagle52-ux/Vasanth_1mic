package com.vasanth.mic

import android.app.*
import android.content.Intent
import android.media.*
import android.os.Build
import android.os.IBinder
import android.util.Log
import kotlin.math.max
import kotlin.math.min

/**
 * Real-time local microphone monitor with adjustable digital gain.
 * Audio is played to the phone's selected output (headphones recommended).
 * Android does NOT expose this processed stream as another app's microphone.
 */
class MicForegroundService : Service() {
    @Volatile private var running = false
    @Volatile private var gain = 1.0f
    private var worker: Thread? = null
    private var recorder: AudioRecord? = null
    private var player: AudioTrack? = null

    override fun onCreate() {
        super.onCreate()
        val channelId = "vasanth_mic_service"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "VASANTH MIC audio", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else { Notification.Builder(this) }
            .setContentTitle("VASANTH MIC – Mic Boost")
            .setContentText("Microphone monitor active. Use headphones to avoid feedback.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true).build()
        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { stopAudio(); stopSelf(); return START_NOT_STICKY }
            ACTION_GAIN -> gain = (intent.getFloatExtra(EXTRA_GAIN, 1.0f)).coerceIn(0.0f, 4.0f)
        }
        if (!running) startAudio()
        return START_STICKY
    }

    private fun startAudio() {
        val rate = 44100
        val minIn = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val minOut = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minIn <= 0 || minOut <= 0) { stopSelf(); return }
        val bufferSize = max(minIn, minOut) * 2
        try {
            recorder = AudioRecord(MediaRecorder.AudioSource.MIC, rate,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize)
            player = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                .setAudioFormat(AudioFormat.Builder().setSampleRate(rate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM).build()
            recorder?.startRecording()
            player?.play()
            running = true
            worker = Thread {
                val input = ShortArray(bufferSize / 2)
                while (running) {
                    val count = recorder?.read(input, 0, input.size) ?: break
                    if (count > 0) {
                        val g = gain
                        for (i in 0 until count) {
                            input[i] = (input[i].toInt() * g).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        }
                        player?.write(input, 0, count)
                    } else if (count < 0) {
                        Log.e("VasanthMic", "AudioRecord read error: $count")
                        break
                    }
                }
                stopSelf()
            }.apply { name = "VasanthMicAudio"; start() }
        } catch (e: Exception) {
            Log.e("VasanthMic", "Could not start audio", e)
            stopAudio(); stopSelf()
        }
    }

    private fun stopAudio() {
        running = false
        try { recorder?.stop() } catch (_: Exception) {}
        try { player?.pause(); player?.flush(); player?.stop() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        recorder = null; player = null
    }

    override fun onDestroy() { stopAudio(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.vasanth.mic.STOP"
        const val ACTION_GAIN = "com.vasanth.mic.GAIN"
        const val EXTRA_GAIN = "gain"
    }
}
