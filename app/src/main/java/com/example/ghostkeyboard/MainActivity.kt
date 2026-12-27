package com.example.ghostkeyboard

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.os.Build
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private fun serviceIntent(): Intent {
        return Intent(this, ClipboardService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "GhostKeyboard"
            textSize = 26f
            gravity = Gravity.CENTER
        }

        val startButton = Button(this).apply {
            text = "Start Service"

            setOnClickListener {
                if (Build.VERSION.SDK_INT >= 33) {
                    requestPermissions(
                        arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                        100
                    )
                }

                startForegroundService(serviceIntent())

                Toast.makeText(
                    this@MainActivity,
                    "Service started",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val stopButton = Button(this).apply {
            text = "Stop Service"

            setOnClickListener {
                stopService(serviceIntent())

                Toast.makeText(
                    this@MainActivity,
                    "Service stopped",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        layout.addView(title)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }
}
