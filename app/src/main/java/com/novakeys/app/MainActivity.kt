package com.novakeys.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private val accessStatus by lazy { TextView(this).apply { textSize = 15f } }

    override fun onResume() {
        super.onResume()
        accessStatus.text = if (NovaAccess.isOn) "Auto-read is ON" else "Auto-read is OFF"
        accessStatus.setTextColor(if (NovaAccess.isOn) Color.parseColor("#1B7F5C") else Color.parseColor("#B3261E"))
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(40), dp(20), dp(20)) }
        fun text(t: String, size: Float = 15f, color: Int = Color.DKGRAY) =
            TextView(this).apply { text = t; textSize = size; setTextColor(color); setPadding(0, dp(6), 0, dp(6)) }
        fun btn(t: String, click: () -> Unit) = Button(this).apply {
            text = t; setTextColor(Color.WHITE); isAllCaps = false
            background = GradientDrawable().apply { cornerRadius = dp(24).toFloat(); setColor(Color.parseColor("#6C5CE7")) }
            setOnClickListener { click() }
            layoutParams = LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(8) }
        }
        root.addView(text("Lumi Keys", 32f, Color.BLACK))
        root.addView(text("AI keyboard: fix, rewrite, reply, translate, voice typing, clipboard, emoji."))
        root.addView(btn("1. Enable keyboard") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })
        root.addView(btn("2. Switch to Lumi Keys") {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() })

        // AI provider
        root.addView(text("3. AI provider (Gemini is the main one)", 15f, Color.BLACK))
        var sel = Prefs.provider(this)
        val key = EditText(this).apply {
            setSingleLine()
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val model = EditText(this).apply { setSingleLine() }
        fun load() {
            key.hint = when (sel) { 0 -> "Claude key (sk-ant-...)"; 1 -> "Gemini key (AIza...)"; 2 -> "DeepSeek key (sk-...)"; else -> "Groq key (gsk_...)" }
            key.setText(Prefs.key(this, sel))
            model.hint = "Model (default: ${Prefs.DEFAULT_MODELS[sel]})"
            model.setText(Prefs.p(this).getString("model$sel", ""))
        }
        val provs = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        // Gemini is the main AI, so it comes first; Groq is the fast free one.
        listOf(1, 3, 2, 0).forEach { i ->
            provs.addView(RadioButton(this).apply { text = Prefs.PROVIDERS[i]; id = 200 + i; isChecked = sel == i })
        }
        provs.setOnCheckedChangeListener { _, id ->
            sel = id - 200
            Prefs.p(this).edit().putInt("provider", sel).apply()
            load()
        }
        root.addView(provs)
        root.addView(key)
        root.addView(model)
        root.addView(btn("Save key") {
            Prefs.p(this).edit()
                .putString(if (sel == 0) "key" else "key$sel", key.text.toString().trim())
                .putString("model$sel", model.text.toString().trim())
                .putInt("provider", sel).apply()
            Toast.makeText(this, "Saved for ${Prefs.PROVIDERS[sel]}", Toast.LENGTH_SHORT).show() })
        load()

        root.addView(text("4. Auto-read their messages", 15f, Color.BLACK))
        root.addView(text("Lets Reply read their latest message from the open chat, so you never copy it. Works only in WeChat, QQ, WhatsApp, Telegram, Messenger, Instagram, LINE and Signal. It looks only when you tap Reply or Meaning, and stores nothing."))
        root.addView(accessStatus)
        root.addView(btn("Open Accessibility settings") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })

        root.addView(text("5. Memory", 15f, Color.BLACK))
        root.addView(text("When you tap Use this on a Reply, Lumi Keys remembers what they said and what you sent, so later replies stay consistent and don't repeat or contradict you. It is stored only on this phone, and the latest messages are sent to your AI with each Reply."))
        root.addView(CheckBox(this).apply {
            text = "Remember our conversation"; isChecked = Memory.enabled(context)
            setOnCheckedChangeListener { _, on -> Memory.setEnabled(context, on) } })
        root.addView(text("About them (optional): their name, where they live, what they like, what you two have planned. The AI uses this in every reply."))
        val notes = EditText(this).apply {
            hint = "e.g. Their name is ..., they live in ..., we met ..."
            setText(Memory.notes(context))
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            minLines = 3; gravity = android.view.Gravity.TOP
        }
        root.addView(notes)
        root.addView(btn("Save notes") {
            Memory.setNotes(this, notes.text.toString())
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show() })
        val memoryCount = text("")
        fun showCount() { memoryCount.text = "${Memory.count(this)} messages remembered" }
        showCount()
        root.addView(memoryCount)
        root.addView(btn("Clear remembered messages") { Memory.clear(this); showCount()
            Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show() })

        root.addView(text("Theme", 15f, Color.BLACK))
        val themes = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        listOf("Dark", "Light", "Violet", "AMOLED black").forEachIndexed { i, n ->
            themes.addView(RadioButton(this).apply { text = n; id = 100 + i; isChecked = Prefs.theme(context) == i })
        }
        themes.setOnCheckedChangeListener { _, id -> Prefs.p(this).edit().putInt("theme", id - 100).apply() }
        root.addView(themes)
        root.addView(CheckBox(this).apply {
            text = "Vibrate on key press"; isChecked = Prefs.haptic(context)
            setOnCheckedChangeListener { _, c -> Prefs.p(context).edit().putBoolean("haptic", c).apply() } })
        // Vibration strength, like Gboard: off keeps Android's keyboard tap; on uses the slider.
        val strengthLabel = text("Vibration strength: ${Prefs.vibeStrength(this)}", 14f)
        val strength = SeekBar(this).apply {
            max = 99; progress = Prefs.vibeStrength(context) - 1; isEnabled = Prefs.customVibe(context)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar, p: Int, fromUser: Boolean) {
                    strengthLabel.text = "Vibration strength: ${p + 1}"
                    if (fromUser) { Prefs.p(context).edit().putInt("vibeStrength", p + 1).apply(); Haptics.preview(context, p + 1) }
                }
                override fun onStartTrackingTouch(sb: SeekBar) {}
                override fun onStopTrackingTouch(sb: SeekBar) {}
            })
        }
        strengthLabel.alpha = if (Prefs.customVibe(this)) 1f else 0.4f
        root.addView(CheckBox(this).apply {
            text = "Custom vibration strength"; isChecked = Prefs.customVibe(context)
            setOnCheckedChangeListener { _, c ->
                Prefs.p(context).edit().putBoolean("customVibe", c).apply()
                strength.isEnabled = c; strengthLabel.alpha = if (c) 1f else 0.4f
                if (c) Haptics.preview(context, Prefs.vibeStrength(context))
            } })
        root.addView(strengthLabel)
        root.addView(strength)
        root.addView(CheckBox(this).apply {
            text = "Auto-correct spelling when I press space"; isChecked = Prefs.autocorrect(context)
            setOnCheckedChangeListener { _, c -> Prefs.p(context).edit().putBoolean("autocorrectOn", c).apply() } })
        root.addView(text("Press Delete right after a correction to keep what you typed. Word list: FrequencyWords by Hermit Dave, CC BY-SA 4.0.", 12f))
        root.addView(text("Lumi Keys learns from your typing to get smarter: your words, phrases, names and Sinhala words. It stays on this phone, and nothing is learned in password or private boxes.", 12f))
        root.addView(btn("Clear what Lumi Keys learned from my typing") {
            UserWords.clear(this)
            Prefs.p(this).edit().remove("learned").apply()
            Toast.makeText(this, "Cleared", Toast.LENGTH_SHORT).show()
        })
        root.addView(CheckBox(this).apply {
            text = "Glide typing (slide across letters to type a word)"; isChecked = Prefs.glide(context)
            setOnCheckedChangeListener { _, c -> Prefs.p(context).edit().putBoolean("glide", c).apply() } })
        root.addView(CheckBox(this).apply {
            text = "Number row"; isChecked = Prefs.numberRow(context)
            setOnCheckedChangeListener { _, c -> Prefs.p(context).edit().putBoolean("numberRow", c).apply() } })
        root.addView(text("Sinhala keyboard", 15f, Color.BLACK))
        val sinhala = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        listOf("Off", "Singlish", "Wijesekara").forEachIndexed { i, n ->
            sinhala.addView(RadioButton(this).apply { text = n; id = 400 + i; isChecked = Prefs.sinhala(context) == i })
        }
        sinhala.setOnCheckedChangeListener { _, id -> Prefs.p(this).edit().putInt("sinhala", id - 400).apply() }
        root.addView(sinhala)
        root.addView(text("With Sinhala on, the key next to space switches EN / සිං (hold it for emoji). Singlish works like Helakuru: kohomadha → කොහොමද. t ට th ත, d ඩ dh ද, thh ථ dhh ධ; q ද; capitals N ණ L ළ T ඨ D ඪ S ෂ B ඹ G ඝ P ඵ A ඇ E ඓ; zdh ඳ zga ඟ zka ඤ zha ඥ; x ං, kru කෘ.", 12f))
        root.addView(text("Keyboard height", 15f, Color.BLACK))
        val heights = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        listOf("Small", "Normal", "Tall").forEachIndexed { i, n ->
            heights.addView(RadioButton(this).apply { text = n; id = 300 + i; isChecked = Prefs.height(context) == i })
        }
        heights.setOnCheckedChangeListener { _, id -> Prefs.p(this).edit().putInt("height", id - 300).apply() }
        root.addView(heights)
        root.addView(text("Tips: hold a letter for accents and its number, hold . for punctuation, slide left on Delete to erase whole words.", 12f))
        root.addView(text("Try it here:"))
        root.addView(EditText(this).apply {
            hint = "Tap and type with Lumi Keys"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
