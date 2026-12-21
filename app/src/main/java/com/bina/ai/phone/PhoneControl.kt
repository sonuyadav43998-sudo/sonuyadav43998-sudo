package com.bina.ai.phone

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.provider.AlarmClock
import android.provider.Settings

/**
 * Hindi/English voice ya text commands ko phone actions me badalta hai.
 * handle() null deta hai agar command phone-action nahi hai (tab AI jawab dega).
 */
class PhoneControl(private val ctx: Context) {

    private val aliases = mapOf(
        "व्हाट्सएप" to "whatsapp", "व्हाट्सऐप" to "whatsapp", "वॉट्सएप" to "whatsapp",
        "यूट्यूब" to "youtube", "कैमरा" to "camera", "गूगल" to "google",
        "क्रोम" to "chrome", "इंस्टाग्राम" to "instagram", "फेसबुक" to "facebook",
        "जीमेल" to "gmail", "मैप्स" to "maps", "सेटिंग्स" to "settings", "सेटिंग" to "settings",
        "कैलकुलेटर" to "calculator", "घड़ी" to "clock", "गैलरी" to "gallery",
        "फोटोज" to "photos", "टेलीग्राम" to "telegram", "फोन" to "phone"
    )

    private val stopWords = setOf(
        "open", "kholo", "khol", "do", "app", "please", "ko", "the", "karo",
        "खोलो", "खोल", "दो", "ऐप", "एप", "को", "कृपया", "खोलिए", "खोलें", "करो", "चालू"
    )

    private fun has(t: String, vararg words: String) = words.any { t.contains(it) }

    fun handle(raw: String): String? {
        var t = raw.lowercase().trim()
        aliases.forEach { (k, v) -> t = t.replace(k, v) }

        return when {
            has(t, "battery", "बैटरी") -> battery()
            has(t, "alarm", "अलार्म", "remind", "याद दिला") -> alarm(t)
            has(t, "wifi", "wi-fi", "वाईफाई", "वाई-फाई") &&
                has(t, "setting", "settings", "on", "off", "चालू", "बंद", "open", "खोल") ->
                launch(Intent(Settings.ACTION_WIFI_SETTINGS), "Wi-Fi सेटिंग्स खोल रहा हूँ।")
            has(t, "bluetooth", "ब्लूटूथ") &&
                has(t, "setting", "settings", "on", "off", "चालू", "बंद", "open", "खोल") ->
                launch(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Bluetooth सेटिंग्स खोल रहा हूँ।")
            has(t, "brightness", "ब्राइटनेस") ->
                launch(Intent(Settings.ACTION_DISPLAY_SETTINGS), "डिस्प्ले सेटिंग्स खोल रहा हूँ।")
            t.startsWith("search ") || has(t, "सर्च", "खोजो", "google par", "गूगल पर") -> search(t)
            t.startsWith("open ") || has(t, "kholo", "खोलो", "खोल दो", "खोलिए", "खोलें") -> openApp(t)
            else -> null
        }
    }

    private fun launch(i: Intent, okMsg: String): String = try {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        okMsg
    } catch (e: Exception) {
        "यह काम इस फ़ोन पर नहीं हो पाया।"
    }

    private fun battery(): String {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return "बैटरी की जानकारी नहीं मिली।"
        val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else -1
        return "बैटरी $pct% है" + if (charging) " (चार्ज हो रही है)।" else "।"
    }

    private fun alarm(t: String): String {
        val full = Regex("(\\d{1,2})\\s*[:.]\\s*(\\d{2})").find(t)
        val simple = Regex("(\\d{1,2})\\s*(baje|बजे|am|pm|a\\.m|p\\.m)").find(t)
        var hour: Int
        val minute: Int
        when {
            full != null -> {
                hour = full.groupValues[1].toInt()
                minute = full.groupValues[2].toInt()
            }
            simple != null -> {
                hour = simple.groupValues[1].toInt()
                minute = 0
            }
            else -> return "कितने बजे का अलार्म लगाऊँ? जैसे: \"सुबह 6:30 का अलार्म लगाओ\"।"
        }
        val pm = has(t, "pm", "p.m", "शाम", "रात", "दोपहर", "evening", "night", "afternoon")
        if (pm && hour < 12) hour += 12
        if (hour !in 0..23 || minute !in 0..59) return "समय सही नहीं लगा, फिर से बोलिए।"

        val i = Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, hour)
            .putExtra(AlarmClock.EXTRA_MINUTES, minute)
            .putExtra(AlarmClock.EXTRA_MESSAGE, "BINA AI")
            .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        val hh = hour.toString().padStart(2, '0')
        val mm = minute.toString().padStart(2, '0')
        return launch(i, "अलार्म $hh:$mm के लिए सेट कर दिया।")
    }

    private fun search(t: String): String {
        val q = t.split(Regex("\\s+"))
            .filter { it !in setOf("search", "सर्च", "करो", "खोजो", "google", "गूगल", "par", "पर", "for") }
            .joinToString(" ").trim()
        if (q.isBlank()) return "क्या सर्च करूँ?"
        val url = "https://www.google.com/search?q=" + Uri.encode(q)
        return launch(Intent(Intent.ACTION_VIEW, Uri.parse(url)), "\"$q\" सर्च कर रहा हूँ।")
    }

    private fun openApp(t: String): String {
        val name = t.split(Regex("\\s+")).filter { it !in stopWords }.joinToString(" ").trim()
        if (name.isBlank()) return "कौन सा ऐप खोलूँ?"
        val pm = ctx.packageManager
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(main, 0)
        val hit = apps.firstOrNull { it.loadLabel(pm).toString().lowercase().contains(name) }
            ?: apps.firstOrNull { name.contains(it.loadLabel(pm).toString().lowercase()) }
            ?: return "\"$name\" नाम का ऐप नहीं मिला।"
        val i = pm.getLaunchIntentForPackage(hit.activityInfo.packageName)
            ?: return "यह ऐप खोल नहीं पाया।"
        return launch(i, "${hit.loadLabel(pm)} खोल रहा हूँ।")
    }
}
