package com.alita.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Brain {
    private val rememberCmd = Regex(
        "^\\s*(alita\\s+)?yaad\\s+kar(o|na)?\\s*[:,\\-]?\\s*(.+)$",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val recallCmd = Regex("yaad\\s+dila|kya\\s+yaad\\s+hai", RegexOption.IGNORE_CASE)

    suspend fun reply(store: Store, history: List<Pair<String, String>>, text: String): String {
        val who = store.callName
        val m = rememberCmd.find(text)
        if (m != null) {
            val what = m.groupValues[3].trim()
            if (what.isNotEmpty()) {
                store.addMemory(what)
                return "Ji $who, yaad kar liya."
            }
        }
        if (recallCmd.containsMatchIn(text)) {
            val all = store.memories()
            return if (all.isEmpty()) "$who, abhi koi yaaddasht save nahi hai."
            else "Ji $who, ye yaad hai: " + all.joinToString("; ")
        }
        val key = store.geminiKey
        if (key.isBlank()) return "Pehle Settings mein Gemini API key daal dein, $who."

        val sb = StringBuilder()
        sb.append("Tum ALITA ho, ek female personal AI assistant. Owner ko '$who' keh kar bulao. ")
        sb.append("Roman Urdu mein, chhote, insaan jaise aur naturally jawab do; user jis zubaan mein baat kare usi mein jawab do. ")
        sb.append("Jhoot ya andaza mat do; agar kisi baat ka pata na ho to saaf bolo. ")
        sb.append("Abhi tum sirf baat-cheet kar sakti ho. Phone control, call, SMS, WhatsApp, video editing abhi tumhare paas nahi hain, isliye unka daawa kabhi mat karo. ")
        val mem = store.memories()
        if (mem.isNotEmpty()) sb.append("Owner ki yaaddashtein: ").append(mem.joinToString("; ")).append(". ")
        if (store.shareDetails && (store.fullName.isNotBlank() || store.details.isNotBlank())) {
            sb.append("Owner ki details: ").append(store.fullName).append(" ").append(store.details).append(". ")
        }
        val system = sb.toString()
        val msgs = history + ("user" to text)
        return withContext(Dispatchers.IO) { Gemini.chat(key, store.advanced, system, msgs) }
    }
}
