package com.vasanth.mic

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val gold = Color.rgb(245, 196, 81)
    private val bg = Color.rgb(10, 8, 6)
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 24, 22, 24); setBackgroundColor(bg)
        }
        fun heading(s:String, size:Float=18f) = TextView(this).apply {
            text=s; textSize=size; setTextColor(gold); gravity=Gravity.CENTER
            setTypeface(null, android.graphics.Typeface.BOLD); setPadding(4,12,4,8)
        }
        fun note(s:String) = TextView(this).apply {
            text=s; textSize=12f; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER
            setPadding(4,4,4,8)
        }
        fun slider(title:String, max:Int, initial:Int, suffix:String="") {
            root.addView(note("$title: $initial$suffix"))
            root.addView(SeekBar(this).apply { this.max=max; progress=initial })
        }
        fun action(title:String, detail:String) {
            val b=Button(this).apply { text=title; isAllCaps=false; setTextColor(gold)
                setBackgroundColor(Color.rgb(32,24,12)) }
            root.addView(b, LinearLayout.LayoutParams(-1,52).apply { setMargins(0,4,0,4) })
            b.setOnClickListener { Toast.makeText(this,detail,Toast.LENGTH_SHORT).show() }
        }

        root.addView(heading("👑 VASANTH MIC 👑",28f))
        root.addView(note("ALL IN ONE MIC • Speak • Change • Enjoy"))
        status=heading("● MIC SERVICE: STOPPED",16f); root.addView(status)
        root.addView(heading("MIC BOOST"))
        slider("Digital mic gain (0–4x)",200,100,"%")
        root.addView(heading("6-BAND EQUALIZER"))
        listOf("60 Hz","230 Hz","910 Hz","3.6 kHz","7.5 kHz","16 kHz").forEach { slider(it,24,12," / 24") }
        root.addView(heading("VOICE CHANGER"))
        listOf("Normal","Deep","Robot","Chipmunk","Echo","Distortion").forEach { action("🎭 $it","Voice effect UI preview only; audio effect not connected.") }
        root.addView(heading("SOUND EFFECTS"))
        listOf("Bass / Treble","Noise Gate","Echo","Distortion","Background Soundboard").forEach {
            action("🔊 $it","Control preview only; processing is not connected.")
        }
        root.addView(heading("BACKGROUND SERVICE"))
        root.addView(note("Keeps a foreground-service notification while allowed by Android. It does not route processed mic audio into other apps."))
        val start=Button(this).apply { text="START BACKGROUND SERVICE"; isAllCaps=false }
        val stop=Button(this).apply { text="STOP SERVICE"; isAllCaps=false }
        root.addView(start); root.addView(stop)
        start.setOnClickListener { requestAndStart() }
        stop.setOnClickListener { stopService(Intent(this,MicForegroundService::class.java)); status.text="● MIC SERVICE: STOPPED" }
        root.addView(heading("IMPORTANT",14f))
        root.addView(note("This is an Android UI/service starter. Chrome-extension features have not been ported as working Android audio processing. Android normally prevents one app from replacing another app's microphone input."))
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun requestAndStart() {
        if (ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.RECORD_AUDIO),10); return
        }
        if (Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(this,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.POST_NOTIFICATIONS),11); return
        }
        ContextCompat.startForegroundService(this,Intent(this,MicForegroundService::class.java))
        status.text="● BACKGROUND SERVICE: RUNNING"
    }
    override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults)
        if(grantResults.isNotEmpty() && grantResults[0]==PackageManager.PERMISSION_GRANTED) requestAndStart()
        else Toast.makeText(this,"Permission is required",Toast.LENGTH_LONG).show()
    }
}
