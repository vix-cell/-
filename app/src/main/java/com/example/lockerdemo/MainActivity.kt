package com.example.lockerdemo

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*
import java.util.Locale
import java.util.UUID

class MainActivity : Activity() {
    private val bg = Color.rgb(15, 10, 13)
    private val panel = Color.rgb(34, 20, 25)
    private val red = Color.rgb(255, 75, 85)
    private val white = Color.WHITE
    private val muted = Color.rgb(190, 170, 175)
    private val demoCode = "230213"
    private val prefs by lazy { getSharedPreferences("locker_demo", MODE_PRIVATE) }

    private lateinit var timerView: TextView
    private lateinit var statusView: TextView
    private lateinit var codeInput: EditText
    private var timerHandler = android.os.Handler(mainLooper)
    private var timerRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        applyImmersivePresentation()

        if (prefs.getBoolean("unlocked", false)) {
            showGranted()
        } else {
            ensureDemoDeadline()
            showLocker()
        }
    }

    // Hides system bars for presentation only. Android's system gestures and
    // system-level exit controls remain available to the device owner.
    private fun applyImmersivePresentation() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )
    }

    private fun ensureDemoDeadline() {
        if (!prefs.contains("deadline")) {
            prefs.edit().putLong("deadline", System.currentTimeMillis() + 30L * 60L * 1000L).apply()
        }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(8, 8, 8, 8)
        }
    }

    private fun actionButton(value: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = value
            isAllCaps = false
            setOnClickListener { action() }
        }
    }

    private fun showLocker() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 22, 24, 24)
            setBackgroundColor(bg)
        }

        root.addView(label("⚠  SECURITY INCIDENT", 14f, red, true))
        root.addView(label("YOUR FILES HAVE BEEN ENCRYPTED", 25f, white, true))
        root.addView(label(
            "SIMULATION ONLY — NO FILES WERE ACCESSED OR ENCRYPTED",
            12f, Color.rgb(255, 190, 100), true
        ))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16, 14, 16, 14)
            setBackgroundColor(panel)
        }
        card.addView(label("TIME REMAINING (DEMO)", 12f, muted, true))
        timerView = label("00:30:00", 34f, red, true)
        card.addView(timerView)
        root.addView(card)

        val androidId = android.provider.Settings.Secure.getString(
            contentResolver, android.provider.Settings.Secure.ANDROID_ID
        ) ?: "unknown"
        val deviceId = UUID.nameUUIDFromBytes(androidId.toByteArray())
            .toString().uppercase(Locale.US).take(12)
        root.addView(label("DEMO DEVICE ID: $deviceId", 12f, muted))

        root.addView(label(
            "This is a cybersecurity awareness demonstration. The app does not scan, " +
                "change, encrypt, delete, or upload personal data. The countdown is cosmetic.",
            14f, white
        ))

        root.addView(label("ENTER DEMO UNLOCK CODE", 14f, muted, true))
        codeInput = EditText(this).apply {
            hint = "6-digit code"
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setTextColor(white)
            setHintTextColor(muted)
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        root.addView(codeInput)

        root.addView(actionButton("UNLOCK DEMO") {
            if (codeInput.text.toString() == demoCode) {
                prefs.edit().putBoolean("unlocked", true).apply()
                stopTimer()
                showGranted()
            } else {
                statusView.text = "INVALID DEMO CODE — TRY AGAIN"
                statusView.setTextColor(red)
            }
        })

        statusView = label("STATUS: SIMULATION ACTIVE", 13f, muted, true)
        root.addView(statusView)
        root.addView(actionButton("CLOSE DEMO") { finish() })
        root.addView(label(
            "Presentation mode only. You can leave using Android system navigation.",
            11f, muted
        ))

        setContentView(ScrollView(this).apply { addView(root) })
        startTimerUpdates()
    }

    private fun startTimerUpdates() {
        stopTimer()
        timerRunnable = object : Runnable {
            override fun run() {
                val remaining = (prefs.getLong("deadline", System.currentTimeMillis()) -
                    System.currentTimeMillis()).coerceAtLeast(0L)
                val total = remaining / 1000L
                timerView.text = String.format(
                    Locale.US, "%02d:%02d:%02d",
                    total / 3600L, (total % 3600L) / 60L, total % 60L
                )
                if (remaining == 0L) {
                    statusView.text = "DEMO TIMER FINISHED — NO DATA AFFECTED"
                } else {
                    timerHandler.postDelayed(this, 1000L)
                }
            }
        }
        timerHandler.post(timerRunnable!!)
    }

    private fun stopTimer() {
        timerRunnable?.let { timerHandler.removeCallbacks(it) }
        timerRunnable = null
    }

    private fun showGranted() {
        stopTimer()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(bg)
        }
        root.addView(label("✓", 64f, Color.rgb(90, 220, 140), true))
        root.addView(label("ACCESS GRANTED", 28f, white, true))
        root.addView(label("The demonstration code was accepted.", 16f, muted))
        root.addView(label("No files were ever encrypted or modified.", 13f, Color.rgb(255, 190, 100)))
        root.addView(actionButton("RESET DEMO") {
            prefs.edit().clear().apply()
            ensureDemoDeadline()
            showLocker()
        })
        root.addView(actionButton("EXIT") { finish() })
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        applyImmersivePresentation()
    }

    override fun onDestroy() {
        stopTimer()
        super.onDestroy()
    }
}
