package com.kai.assistant

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.*
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import java.util.Locale
import kotlin.math.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var input: EditText
    private lateinit var core: KaiCoreView
    private var ttsReady = false
    private var female = false
    private var listening = false
    private val green = Color.rgb(57, 245, 182)
    private val cyan = Color.rgb(44, 205, 255)
    private val muted = Color.rgb(132, 164, 169)
    private val bg = Color.rgb(5, 10, 13)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val brand = TextView(this).apply {
            text = "KAI  //  PERSONAL INTELLIGENCE"
            textSize = 14f; typeface = Typeface.MONOSPACE; setTextColor(green)
            letterSpacing = .06f
        }
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val online = TextView(this).apply {
            text = "● LOCAL UI"; textSize = 10f; typeface = Typeface.MONOSPACE
            setTextColor(green); setPadding(dp(9), dp(7), dp(9), dp(7))
            setBackground(roundBg(Color.rgb(12, 35, 31), green, 1))
        }
        top.addView(online)
        content.addView(top)
        content.addView(gap(18))

        val hero = TextView(this).apply {
            text = "SYSTEM ONLINE  /  READY FOR COMMAND"
            textSize = 10f; typeface = Typeface.MONOSPACE; setTextColor(muted)
            letterSpacing = .08f
        }
        content.addView(hero)
        content.addView(gap(5))

        core = KaiCoreView(this)
        content.addView(core, LinearLayout.LayoutParams(-1, dp(245)))
        val coreLabel = TextView(this).apply {
            text = "K A I   C O R E"
            gravity = Gravity.CENTER; textSize = 12f
            typeface = Typeface.MONOSPACE; setTextColor(green)
            letterSpacing = .18f
        }
        content.addView(coreLabel)
        status = TextView(this).apply {
            text = "Awaiting your command..."
            gravity = Gravity.CENTER; textSize = 12f
            setTextColor(muted)
        }
        content.addView(status)
        content.addView(gap(16))

        content.addView(section("VOICE IDENTITY"))
        val voiceRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val male = actionButton("◉  MALE / ALPHA", true)
        val femaleBtn = actionButton("◉  FEMALE / NOVA", false)
        male.setOnClickListener { female = false; updateVoiceButtons(male, femaleBtn); speak("Male Alpha voice selected.") }
        femaleBtn.setOnClickListener { female = true; updateVoiceButtons(male, femaleBtn); speak("Female Nova voice selected.") }
        voiceRow.addView(male, LinearLayout.LayoutParams(0, dp(46), 1f))
        voiceRow.addView(space(8))
        voiceRow.addView(femaleBtn, LinearLayout.LayoutParams(0, dp(46), 1f))
        content.addView(voiceRow)
        updateVoiceButtons(male, femaleBtn)
        content.addView(gap(16))

        content.addView(section("COMMAND CONSOLE"))
        transcript = TextView(this).apply {
            text = "KAI: Hello. I am ready. Type a command or use the microphone."
            textSize = 13f; setTextColor(Color.rgb(205, 225, 224))
            typeface = Typeface.MONOSPACE
            setPadding(dp(13), dp(12), dp(13), dp(12))
            setBackground(roundBg(Color.rgb(9, 20, 24), Color.rgb(27, 68, 70), 1))
        }
        content.addView(transcript, LinearLayout.LayoutParams(-1, -2))
        content.addView(gap(9))
        val inputRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        input = EditText(this).apply {
            hint = "Enter command..."
            setHintTextColor(Color.rgb(91, 123, 128))
            setTextColor(Color.WHITE); textSize = 14f
            singleLine = true; typeface = Typeface.MONOSPACE
            setPadding(dp(12), 0, dp(12), 0)
            background = roundBg(Color.rgb(11, 25, 29), Color.rgb(38, 82, 85), 1)
        }
        inputRow.addView(input, LinearLayout.LayoutParams(0, dp(49), 1f))
        inputRow.addView(space(8))
        val send = actionButton("SEND", true)
        send.setOnClickListener { submitCommand() }
        inputRow.addView(send, LinearLayout.LayoutParams(dp(76), dp(49)))
        content.addView(inputRow)
        content.addView(gap(9))
        val mic = actionButton("🎙  VOICE INPUT", false)
        mic.setOnClickListener { startListening() }
        content.addView(mic, LinearLayout.LayoutParams(-1, dp(44)))
        content.addView(gap(17))

        content.addView(section("QUICK ACCESS"))
        val grid1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addQuick(grid1, "⌕  WEB SEARCH") { openSearch() }
        addQuick(grid1, "▣  OPEN APPS") { showMessage("App launcher access can be added with Android package visibility and user-approved intents.") }
        content.addView(grid1)
        content.addView(gap(8))
        val grid2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addQuick(grid2, "⌘  CODING") { input.setText("Help me write code"); input.setSelection(input.text.length) }
        addQuick(grid2, "▤  FILES") { openFiles() }
        content.addView(grid2)
        content.addView(gap(17))

        content.addView(section("SYSTEM STATUS"))
        val statusCard = TextView(this).apply {
            text = "CORE     ● ACTIVE\nVOICE    ● DEVICE TTS\nAI LINK  ○ NOT CONNECTED\nMODE     LOCAL INTERFACE"
            textSize = 11f; typeface = Typeface.MONOSPACE
            setTextColor(green); setLineSpacing(dp(5).toFloat(), 1f)
            setPadding(dp(14), dp(13), dp(14), dp(13))
            setBackground(roundBg(Color.rgb(8, 19, 22), Color.rgb(24, 58, 61), 1))
        }
        content.addView(statusCard)
        content.addView(gap(12))
        val foot = TextView(this).apply {
            text = "KAI AI  •  PHASE 1 UI  •  BUILT FOR ANDROID"
            gravity = Gravity.CENTER; textSize = 9f
            typeface = Typeface.MONOSPACE; setTextColor(Color.rgb(75, 105, 109))
        }
        content.addView(foot)
        setContentView(root)
    }

    private fun updateVoiceButtons(male: TextView, femaleBtn: TextView) {
        male.background = roundBg(if (!female) Color.rgb(10, 49, 39) else Color.rgb(10, 22, 26), if (!female) green else Color.rgb(43, 77, 80), 1)
        femaleBtn.background = roundBg(if (female) Color.rgb(10, 49, 39) else Color.rgb(10, 22, 26), if (female) green else Color.rgb(43, 77, 80), 1)
        male.setTextColor(if (!female) green else muted)
        femaleBtn.setTextColor(if (female) green else muted)
    }

    private fun submitCommand() {
        val command = input.text.toString().trim()
        if (command.isEmpty()) return
        transcript.text = "YOU: $command\n\nKAI: I received your command. The interface is active, but an AI model/API is not connected yet."
        input.setText("")
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(input.windowToken, 0)
        status.text = "Command received • AI connection pending"
        core.pulse()
        speak("I received your command. The AI connection is not configured yet.")
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to KAI")
        }
        try { startActivityForResult(intent, 701) }
        catch (_: ActivityNotFoundException) { showMessage("No speech recognition service found. Install or enable a speech recognition app.") }
    }

    @Deprecated("Deprecated by Android but retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 701 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!result.isNullOrBlank()) { input.setText(result); submitCommand() }
        }
    }

    private fun openSearch() {
        val q = input.text.toString().ifBlank { "KAI AI assistant" }
        startActivity(Intent(Intent.ACTION_WEB_SEARCH).putExtra("query", q))
    }

    private fun openFiles() {
        try { startActivity(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)) }
        catch (_: Exception) { showMessage("File picker is unavailable on this device.") }
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts.setLanguage(Locale("en", "IN"))
            tts.setSpeechRate(0.94f)
            tts.setPitch(if (female) 1.08f else 0.88f)
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "KAI_SPEECH")
        } else showMessage("Text-to-speech is still initializing.")
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        if (ttsReady) tts.setLanguage(Locale("en", "IN"))
    }

    private fun showMessage(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    private fun section(label: String) = TextView(this).apply {
        text = "// $label"; textSize = 10f; typeface = Typeface.MONOSPACE
        setTextColor(cyan); letterSpacing = .1f
    }
    private fun actionButton(label: String, selected: Boolean) = TextView(this).apply {
        text = label; gravity = Gravity.CENTER; textSize = 10f
        typeface = Typeface.MONOSPACE; setTextColor(if (selected) green else muted)
        setPadding(dp(6), 0, dp(6), 0)
        background = roundBg(Color.rgb(10, 22, 26), Color.rgb(43, 77, 80), 1)
    }
    private fun addQuick(row: LinearLayout, label: String, action: () -> Unit) {
        val b = actionButton(label, false)
        b.setOnClickListener { action() }
        row.addView(b, LinearLayout.LayoutParams(0, dp(47), 1f))
        row.addView(space(8))
    }
    private fun gap(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun space(w: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(w), 1) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun roundBg(fill: Int, stroke: Int, width: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(fill); cornerRadius = dp(9).toFloat(); setStroke(dp(width), stroke)
        }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        super.onDestroy()
    }
}

class KaiCoreView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val green = Color.rgb(57, 245, 182)
    private val cyan = Color.rgb(44, 205, 255)
    private var phase = 0f
    private var boosted = false
    private val runnable = object : Runnable {
        override fun run() { phase += 0.035f; if (phase > 6.28f) phase = 0f; invalidate(); postDelayed(this, 40) }
    }
    init { post(runnable) }
    fun pulse() { boosted = true; postDelayed({ boosted = false }, 900) }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f; val cy = height / 2f
        val scale = if (boosted) 1.08f else 1f
        val maxR = min(width, height) * .39f * scale
        for (i in 0..3) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = if (i == 0) 2.4f else 1f
            paint.color = if (i % 2 == 0) green else cyan
            paint.alpha = if (i == 0) 210 else 75
            val r = maxR * (0.48f + i * .17f) + sin(phase + i) * 4f
            canvas.drawCircle(cx, cy, r, paint)
        }
        paint.color = green; paint.alpha = 150; paint.strokeWidth = 1.2f
        val orbit = maxR * .88f
        val rect = RectF(cx-orbit, cy-orbit*.48f, cx+orbit, cy+orbit*.48f)
        canvas.save(); canvas.rotate(phase * 18f, cx, cy); canvas.drawOval(rect, paint); canvas.restore()
        canvas.save(); canvas.rotate(-phase * 13f, cx, cy); canvas.drawOval(RectF(cx-orbit*.72f, cy-orbit, cx+orbit*.72f, cy+orbit), paint); canvas.restore()
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, maxR*.62f, intArrayOf(Color.argb(100,57,245,182), Color.argb(25,44,205,255), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, maxR*.62f, glow)
        paint.shader = null; paint.style = Paint.Style.FILL; paint.color = Color.rgb(8, 28, 29); paint.alpha = 255
        canvas.drawCircle(cx, cy, maxR*.38f, paint)
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 2f; paint.color = green
        canvas.drawCircle(cx, cy, maxR*.38f, paint)
        paint.style = Paint.Style.FILL; paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD); paint.textSize = 30f
        canvas.drawText("K", cx, cy + 10f, paint)
        paint.textSize = 8f; paint.typeface = Typeface.MONOSPACE; paint.color = cyan
        canvas.drawText("NEURAL CORE", cx, cy + maxR*.57f, paint)
        // Small orbiting signal nodes
        for (i in 0..5) {
            val a = phase + i * (Math.PI.toFloat() / 3f)
            val rr = maxR * .93f
            paint.color = if (i % 2 == 0) green else cyan
            canvas.drawCircle(cx + cos(a)*rr, cy + sin(a)*rr*.58f, 3.2f, paint)
        }
    }
}
