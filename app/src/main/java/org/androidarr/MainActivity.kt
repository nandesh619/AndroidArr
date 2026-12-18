package org.androidarr

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.androidarr.host.ServerHostService
import org.androidarr.services.ServiceCatalog

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
        }

        page.addView(TextView(this).apply {
            text = "AndroidArr"
            textSize = 30f
            setTextColor(0xFF171717.toInt())
        })
        page.addView(TextView(this).apply {
            text = "Your Android media server"
            textSize = 15f
            setPadding(0, 4, 0, 24)
        })

        page.addView(TextView(this).apply {
            text = "HOST STATUS: NOT STARTED"
            textSize = 14f
            setPadding(0, 8, 0, 12)
        })

        page.addView(Button(this).apply {
            text = "Start AndroidArr host"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, ServerHostService::class.java))
            }
        })

        page.addView(Button(this).apply {
            text = "Stop AndroidArr host"
            setOnClickListener {
                stopService(Intent(this@MainActivity, ServerHostService::class.java))
            }
        })

        page.addView(TextView(this).apply {
            text = "\nMANAGED SERVICES\n"
            textSize = 18f
        })

        ServiceCatalog.all.forEach { service ->
            page.addView(TextView(this).apply {
                text = "${service.displayName}\n${service.description}\nNot installed — runtime integration pending"
                textSize = 14f
                setPadding(0, 10, 0, 10)
            })
        }

        page.addView(TextView(this).apply {
            text = "\nDeveloper build 0.1.0 — service binaries are not included yet."
            textSize = 12f
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 24, 0, 0)
        })
        setContentView(page)
    }
}
