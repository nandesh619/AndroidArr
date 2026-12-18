package org.androidarr

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.androidarr.host.ServerHostService
import org.androidarr.services.ServiceCatalog

class MainActivity : Activity() {
    private lateinit var statusText: TextView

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

        statusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 8, 0, 12)
        }
        page.addView(statusText)
        refreshHostStatus()

        page.addView(Button(this).apply {
            text = "Start AndroidArr host"
            setOnClickListener { requestNotificationPermissionAndStart() }
        })

        page.addView(Button(this).apply {
            text = "Stop AndroidArr host"
            setOnClickListener {
                stopService(Intent(this@MainActivity, ServerHostService::class.java))
                statusText.text = "HOST STATUS: STOP REQUESTED"
                statusText.postDelayed({ refreshHostStatus() }, 500)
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
            text = "\nDeveloper build 0.1.1 — service binaries are not included yet."
            textSize = 12f
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 24, 0, 0)
        })
        setContentView(page)
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) refreshHostStatus()
    }

    private fun requestNotificationPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
            return
        }
        startHost()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICATIONS) {
            // Android permits starting an FGS without this permission, but ask explicitly
            // so the user can see the ongoing host notification in the notification drawer.
            startHost()
        }
    }

    private fun startHost() {
        statusText.text = "HOST STATUS: STARTING…"
        try {
            startForegroundService(Intent(this, ServerHostService::class.java))
            statusText.postDelayed({ refreshHostStatus() }, 700)
        } catch (t: Throwable) {
            statusText.text = "HOST STATUS: START FAILED\n${t.javaClass.simpleName}: ${t.message}"
        }
    }

    private fun refreshHostStatus() {
        val running = getSharedPreferences(ServerHostService.STATE_PREFS, MODE_PRIVATE)
            .getBoolean(ServerHostService.STATE_RUNNING, false)
        statusText.text = if (running) {
            "HOST STATUS: RUNNING (host process only; no media services installed)"
        } else {
            "HOST STATUS: NOT STARTED"
        }
    }

    companion object {
        private const val REQUEST_NOTIFICATIONS = 4102
    }
}
