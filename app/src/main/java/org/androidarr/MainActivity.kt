package org.androidarr

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.androidarr.host.ElfExecutionProbe

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 28, 24, 24) }
        page.addView(TextView(this).apply { text = "AndroidArr — Feasibility Spike 0.1"; textSize = 23f })
        page.addView(TextView(this).apply {
            text = "Checks execution of a bundled ARM64 ELF from the APK native-library directory and from writable app storage. No media services are installed."
            textSize = 14f; setPadding(0, 12, 0, 16)
        })
        val report = TextView(this).apply {
            text = "Press Run ELF execution tests. Keep SELinux enforcing."
            textSize = 12f; setTextIsSelectable(true); setPadding(0, 18, 0, 0)
        }
        page.addView(Button(this).apply {
            text = "Run ELF execution tests"
            setOnClickListener { report.text = ElfExecutionProbe.run(this@MainActivity) }
        })
        page.addView(Button(this).apply {
            text = "Copy report"
            setOnClickListener {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("AndroidArr ELF report", report.text))
            }
        })
        page.addView(ScrollView(this).apply {
            addView(report, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }, LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        setContentView(page)
    }
}
