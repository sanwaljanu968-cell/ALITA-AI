package com.alita.ai

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object Gemini {
    private const val BASE = "https://generativelanguage.googleapis.com/v1beta"
    private var cacheKey = ""
    private var models: List<String> = emptyList()
    private val bad = listOf("embedding", "tts", "image", "live", "audio", "vision", "exp", "learnlm", "robotics", "computer-use")

    private fun http(url: String, key: String, body: String?): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 20000
        c.readTimeout = 60000
        c.setRequestProperty("x-goog-api-key", key)
        if (body != null) {
            c.requestMethod = "POST"
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = c.responseCode
        val stream = if (code in 200..299) c.inputStream else c.errorStream
        val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
        if (code !in 200..299) throw RuntimeException("Gemini HTTP $code: " + text.take(200))
        return text
    }

    // Account ke asli models ki list leta hai; Advanced = pro, Standard = flash.
    private fun pick(key: String, advanced: Boolean): List<String> {
        val json = JSONObject(http("$BASE/models?pageSize=200", key, null))
        val arr = json.optJSONArray("models") ?: return emptyList()
        val names = ArrayList<String>()
        for (i in 0 until arr.length()) {
            val m = arr.getJSONObject(i)
            val methods = m.optJSONArray("supportedGenerationMethods") ?: continue
            var ok = false
            for (j in 0 until methods.length()) if (methods.getString(j) == "generateContent") ok = true
            val n = m.getString("name").removePrefix("models/")
            if (ok && n.startsWith("gemini-") && bad.none { n.contains(it) }) names.add(n)
        }
        val want = if (advanced) "pro" else "flash"
        val pref = names.filter { it.contains(want) && !it.contains("lite") }.sortedDescending()
        val rest = names.filter { it !in pref }.sortedDescending()
        return (pref + rest).take(3)
    }

    fun chat(key: String, advanced: Boolean, system: String, messages: List<Pair<String, String>>): String {
        val ck = key + advanced
        if (models.isEmpty() || cacheKey != ck) {
            models = pick(key, advanced)
            cacheKey = ck
        }
        if (models.isEmpty()) throw RuntimeException("Koi Gemini model nahi mila. API key check karein.")
        val contents = JSONArray()
        for ((role, text) in messages.takeLast(14)) {
            contents.put(
                JSONObject().put("role", role)
                    .put("parts", JSONArray().put(JSONObject().put("text", text)))
            )
        }
        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system))))
            .put("contents", contents)
            .toString()
        var last: Exception? = null
        for (m in models) {
            try {
                val out = JSONObject(http("$BASE/models/$m:generateContent", key, body))
                val parts = out.getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts")
                val sb = StringBuilder()
                for (i in 0 until parts.length()) sb.append(parts.getJSONObject(i).optString("text"))
                val t = sb.toString().trim()
                if (t.isNotEmpty()) return t
            } catch (e: Exception) {
                last = e
            }
        }
        throw last ?: RuntimeException("Jawab khaali aaya.")
    }
}

object Eleven {
    // ElevenLabs ki default premade awaaz. Chahein to yahan apni voice id daal dein.
    private const val VOICE = "EXAVITQu4vr4xnSDxMaL"

    fun synth(key: String, text: String, out: File) {
        val c = URL("https://api.elevenlabs.io/v1/text-to-speech/$VOICE?output_format=mp3_44100_128")
            .openConnection() as HttpURLConnection
        c.connectTimeout = 20000
        c.readTimeout = 60000
        c.requestMethod = "POST"
        c.doOutput = true
        c.setRequestProperty("xi-api-key", key)
        c.setRequestProperty("Content-Type", "application/json")
        val body = JSONObject().put("text", text).put("model_id", "eleven_multilingual_v2").toString()
        c.outputStream.use { it.write(body.toByteArray()) }
        if (c.responseCode !in 200..299) throw RuntimeException("ElevenLabs HTTP ${c.responseCode}")
        c.inputStream.use { i -> out.outputStream().use { o -> i.copyTo(o) } }
    }
}
