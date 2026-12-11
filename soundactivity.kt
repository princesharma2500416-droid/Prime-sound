package com.hilao.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*

class SoundActivity : Activity() {

    private val vc = VoiceChanger()
    private lateinit var voiceBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
            setBackgroundColor(Color.parseColor("#121212"))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)

        root.addView(title("🎚️ Sound Mixer"))

        // ----- Mixer -----
        val ok = MixerEngine.init()
        if (!ok) {
            root.addView(text("⚠️ Is phone me global effects support nahi mil raha."))
        } else {
            root.addView(slider("Bass", 0) { MixerEngine.setBass(it) })
            root.addView(slider("Treble", 50) { MixerEngine.setTreble(it) })
            root.addView(slider("Surround", 0) { MixerEngine.setSurround(it) })
            root.addView(slider("Echo", 0) { MixerEngine.setEcho(it) })
            root.addView(slider("Loudness (dhire dhire badhao)", 0) { MixerEngine.setLoud(it) })

            root.addView(title("Equalizer"))
            for (i in 0 until MixerEngine.bandCount) {
                root.addView(slider("${MixerEngine.bandFreqs[i]} Hz", 50) { MixerEngine.setBand(i, it) })
            }
        }

        // ----- Voice changer (permission ke baad hi dikhega) -----
        voiceBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE }
        root.addView(voiceBox)
        buildVoiceBox()

        AlertDialog.Builder(this)
            .setTitle("Voice change")
            .setMessage("Kya aapko voice change karna hai?")
            .setPositiveButton("Haan") { _, _ -> askMicPermission() }
            .setNegativeButton("Nahi", null)
            .show()
    }

    private fun buildVoiceBox() {
        voiceBox.addView(title("🎤 Voice Changer (earphone lagao!)"))

        val sw = Switch(this).apply {
            text = "Voice changer chalu"
            setTextColor(Color.WHITE)
            setOnCheckedChangeListener { _, on -> if (on) vc.start() else vc.stop() }
        }
        voiceBox.addView(sw)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun btn(name: String, action: () -> Unit) = Button(this).apply {
            text = name; setOnClickListener { action() }
        }
        row.addView(btn("Normal") { vc.normal() })
        row.addView(btn("Bhaari") { vc.bhaari() })
        row.addView(btn("Patli") { vc.patli() })
        row.addView(btn("Chipmunk") { vc.chipmunk() })
        voiceBox.addView(HorizontalScrollView(this).apply { addView(row) })

        voiceBox.addView(slider("Voice volume", 33) { vc.gain = it / 33f })
    }

    private fun askMicPermission() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            voiceBox.visibility = View.VISIBLE
        } else {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 11)
        }
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, res: IntArray) {
        super.onRequestPermissionsResult(code, perms, res)
        if (code == 11 && res.isNotEmpty() && res[0] == PackageManager.PERMISSION_GRANTED) {
            voiceBox.visibility = View.VISIBLE
        } else {
            Toast.makeText(this, "Mic permission nahi mili, voice change nahi chalega", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        vc.stop()
    }

    // ---------- chhote helper ----------
    private fun title(t: String) = TextView(this).apply {
        text = t; textSize = 20f; setTextColor(Color.WHITE); setPadding(0, 40, 0, 10)
    }
    private fun text(t: String) = TextView(this).apply { text = t; setTextColor(Color.WHITE) }

    private fun slider(name: String, start: Int, onChange: (Int) -> Unit): LinearLayout {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 10, 0, 10) }
        box.addView(text(name))
        box.addView(SeekBar(this).apply {
            max = 100; progress = start
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) onChange(p) }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        return box
    }
}