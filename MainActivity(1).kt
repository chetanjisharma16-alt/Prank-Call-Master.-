package com.prankcallmaster

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private var hindi = true
    private lateinit var root: LinearLayout
    private lateinit var nameInput: EditText
    private lateinit var numberInput: EditText
    private lateinit var secondsInput: EditText
    private var timer: CountDownTimer? = null

    private fun t(en: String, hi: String) = if (hindi) hi else en
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        home()
    }

    private fun setup(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(24), dp(22), dp(22))
            setBackgroundColor(Color.rgb(12, 17, 28))
        }
        setContentView(ScrollView(this).apply { addView(root) })
        label(title, 26, Color.WHITE, true)
    }

    private fun label(text: String, size: Int = 16, color: Int = Color.WHITE, bold: Boolean = false) {
        root.addView(TextView(this).apply {
            this.text = text; textSize = size.toFloat(); setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(8))
        }, LinearLayout.LayoutParams(-1, -2))
    }

    private fun field(hint: String, value: String = ""): EditText {
        val e = EditText(this).apply {
            this.hint = hint; setText(value); textSize = 17f
            setHintTextColor(Color.LTGRAY); setTextColor(Color.WHITE)
            setSingleLine(true); setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.rgb(35, 43, 58))
        }
        root.addView(e, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(10) })
        return e
    }

    private fun btn(text: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            this.text = text; textSize = 16f; isAllCaps = false
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(10) })
    }

    private fun home() {
        setup("📞 Prank Call Master")
        label("Fake Voice Call  •  Fake Video Call", 15, Color.LTGRAY)
        btn(if (hindi) "English / हिंदी बदलें" else "Switch English / हिंदी") {
            hindi = !hindi; home()
        }
        label(t("Caller name", "कॉलर का नाम"), 14, Color.LTGRAY)
        nameInput = field("e.g. Rahul Sharma", "Rahul Sharma")
        label(t("Display number", "दिखाने वाला नंबर"), 14, Color.LTGRAY)
        numberInput = field("e.g. 9876543210", "9876543210")
        label(t("Start after (seconds)", "कितने सेकंड बाद कॉल आए"), 14, Color.LTGRAY)
        secondsInput = field("5", "5")
        label(t("This app only simulates a call on this phone. It does not place real calls.", "यह ऐप केवल इसी फोन पर नकली कॉल दिखाता है। यह असली कॉल नहीं करता।"), 13, Color.rgb(255, 205, 100))
        btn(t("Start Fake Voice Call", "नकली वॉइस कॉल शुरू करें")) { schedule(false) }
        btn(t("Start Fake Video Call", "नकली वीडियो कॉल शुरू करें")) { schedule(true) }
        btn(t("Preview incoming call now", "अभी कॉल स्क्रीन देखें")) { incoming(false) }
    }

    private fun schedule(video: Boolean) {
        val sec = secondsInput.text.toString().toIntOrNull()?.coerceIn(0, 300) ?: 5
        val who = nameInput.text.toString().ifBlank { "Unknown Caller" }
        val num = numberInput.text.toString()
        setup(t("Prank scheduled", "प्रैंक शेड्यूल हो गया"))
        label("$who\n$num", 20)
        label(t("Incoming screen will open in $sec seconds.", "$sec सेकंड में नकली कॉल स्क्रीन खुलेगी।"), 16, Color.LTGRAY)
        btn(t("Cancel", "रद्द करें")) { timer?.cancel(); home() }
        timer?.cancel()
        timer = object : CountDownTimer(sec * 1000L, 1000) {
            override fun onTick(ms: Long) { }
            override fun onFinish() { incoming(video) }
        }.start()
    }

    private fun incoming(video: Boolean) {
        val who = nameInput.text.toString().ifBlank { "Rahul Sharma" }
        val num = numberInput.text.toString().ifBlank { "Unknown number" }
        setup(if (video) "Incoming video call" else "Incoming call")
        label(if (video) "▣" else "●", 58, Color.rgb(110, 190, 255), true)
        label(who, 30, Color.WHITE, true)
        label(num, 16, Color.LTGRAY)
        label(if (video) "VIDEO CALL • SIMULATED" else "AUDIO CALL • SIMULATED", 13, Color.rgb(255, 205, 100))
        btn(t("✓  Accept", "✓  कॉल उठाएँ")) { activeCall(who, video) }
        btn(t("✕  Decline", "✕  कॉल काटें")) { home() }
    }

    private fun activeCall(who: String, video: Boolean) {
        setup(if (video) "Video call" else "Voice call")
        if (video) {
            label("▣", 72, Color.rgb(110, 190, 255), true)
            label(t("Video preview placeholder", "वीडियो प्रीव्यू"), 18)
            label(t("No camera is used in this demo.", "इस डेमो में कैमरा इस्तेमाल नहीं होता।"), 13, Color.LTGRAY)
        } else label("●", 64, Color.rgb(90, 220, 150), true)
        label(who, 26, Color.WHITE, true)
        label(t("Connected • simulated", "कॉल जुड़ी • नकली"), 15, Color.LTGRAY)
        btn(t("End call", "कॉल समाप्त करें")) { home() }
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
