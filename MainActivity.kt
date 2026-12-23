package com.gunawan.expandmonitor

import android.app.Activity
import android.os.Bundle
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var summary: TextView
    private lateinit var details: TextView
    private lateinit var refreshButton: Button
    private val requestCode = 7312

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener { code, grantResult ->
            if (code == requestCode) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) refresh()
                else showError("Izin Shizuku ditolak.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        buildUi()
        refresh()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFF101418.toInt())
        }
        fun makeText(value: String, size: Float, color: Int, bold: Boolean = false) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, Typeface.BOLD)
                setPadding(0, 8, 0, 8)
            }

        root.addView(makeText("EXPAND MONITOR", 23f, 0xFFFFFFFF.toInt(), true))
        root.addView(makeText("Pemantau Adoptable Storage • Shizuku", 13f, 0xFF9EABB5.toInt()))
        status = makeText("Memeriksa Shizuku…", 14f, 0xFFFFC857.toInt(), true)
        root.addView(status)
        summary = makeText("— GB", 38f, 0xFF75D69C.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(0, 26, 0, 0)
        }
        root.addView(summary)
        root.addView(makeText("RUANG TERSEDIA", 12f, 0xFF9EABB5.toInt()).apply {
            gravity = Gravity.CENTER
        })
        refreshButton = Button(this).apply {
            text = "Refresh sekarang"
            setOnClickListener { refresh() }
        }
        root.addView(refreshButton)
        root.addView(makeText("Detail penyimpanan", 17f, 0xFFFFFFFF.toInt(), true))
        details = makeText("Belum ada data.", 13f, 0xFFD4DCE2.toInt()).apply {
            typeface = Typeface.MONOSPACE
        }
        root.addView(details)
        root.addView(makeText(
            "Aplikasi hanya menjalankan perintah baca (sm list-volumes dan df). " +
                "Tidak ada fungsi format, hapus, atau pindah aplikasi.",
            12f, 0xFF9EABB5.toInt()
        ))
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun refresh() {
        if (!Shizuku.pingBinder()) {
            status.text = "Shizuku belum aktif. Jalankan layanan Shizuku terlebih dahulu."
            summary.text = "—"
            details.text = "Aktifkan Shizuku, lalu tekan Refresh."
            return
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            status.text = "Meminta izin Shizuku…"
            Shizuku.requestPermission(requestCode)
            return
        }
        status.text = "Mengambil data storage…"
        refreshButton.isEnabled = false
        thread {
            val command = """
                echo '=== VOLUME ==='
                sm list-volumes all
                echo '=== DF ==='
                for p in /mnt/expand/*; do
                  [ -d "${'$'}p" ] && df -h "${'$'}p"
                done
            """.trimIndent()
            try {
                val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
                val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
                val error = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
                val exit = process.waitFor()
                runOnUiThread {
                    refreshButton.isEnabled = true
                    val dfSection = output.substringAfter("=== DF ===", "")
                    if (exit == 0 && dfSection.contains("/mnt/expand/")) {
                        status.text = "● Adoptable Storage terdeteksi"
                        val dfLine = dfSection.lines().lastOrNull { it.contains("/mnt/expand/") }
                        val cols = dfLine?.trim()?.split(Regex("\\s+")) ?: emptyList()
                        summary.text = if (cols.size >= 4) cols[3] else "Terdeteksi"
                        details.text = output.trim()
                    } else {
                        status.text = "Partisi /mnt/expand belum terdeteksi"
                        summary.text = "—"
                        details.text = (output + "\n" + error).trim().ifBlank {
                            "Tidak ada partisi Adoptable Storage yang ter-mount."
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    refreshButton.isEnabled = true
                    status.text = "Gagal membaca storage"
                    details.text = e.message ?: e.toString()
                }
            }
        }
    }

    private fun showError(message: String) {
        status.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
