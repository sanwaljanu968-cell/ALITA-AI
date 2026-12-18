package com.alita.ai

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import kotlin.coroutines.resume

class Listener(private val ctx: Context) {
    suspend fun listen(onRms: (Float) -> Unit): String? = suspendCancellableCoroutine { cont ->
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        val r = SpeechRecognizer.createSpeechRecognizer(ctx)
        r.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val t = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                r.destroy()
                if (cont.isActive) cont.resume(t)
            }
            override fun onError(error: Int) {
                r.destroy()
                if (cont.isActive) cont.resume(null)
            }
            override fun onRmsChanged(rmsdB: Float) { onRms(rmsdB) }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
        }
        r.startListening(i)
        cont.invokeOnCancellation {
            try { r.destroy() } catch (_: Exception) {}
        }
    }
}

class Speaker(private val ctx: Context, private val store: Store) {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var player: MediaPlayer? = null

    init {
        tts = TextToSpeech(ctx.applicationContext) { status -> ttsReady = (status == TextToSpeech.SUCCESS) }
    }

    fun stop() {
        tts?.stop()
        try { player?.release() } catch (_: Exception) {}
        player = null
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }

    suspend fun speak(text: String) {
        stop()
        val key = store.elevenKey
        if (key.isNotBlank()) {
            try {
                val f = File(ctx.cacheDir, "alita_tts.mp3")
                withContext(Dispatchers.IO) { Eleven.synth(key, text, f) }
                playFile(f)
                return
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                // ElevenLabs na chale to phone ki awaaz se bolo
            }
        }
        speakWithTts(text)
    }

    private suspend fun playFile(f: File) = suspendCancellableCoroutine<Unit> { cont ->
        val mp = MediaPlayer()
        player = mp
        mp.setDataSource(f.absolutePath)
        mp.setOnCompletionListener {
            it.release()
            if (player === it) player = null
            if (cont.isActive) cont.resume(Unit)
        }
        mp.setOnErrorListener { m, _, _ ->
            m.release()
            if (cont.isActive) cont.resume(Unit)
            true
        }
        mp.prepare()
        mp.start()
        cont.invokeOnCancellation {
            try { mp.release() } catch (_: Exception) {}
        }
    }

    private suspend fun speakWithTts(text: String) = suspendCancellableCoroutine<Unit> { cont ->
        val t = tts
        if (t == null || !ttsReady) {
            cont.resume(Unit)
            return@suspendCancellableCoroutine
        }
        t.setLanguage(Locale("hi", "IN"))
        t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { if (cont.isActive) cont.resume(Unit) }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { if (cont.isActive) cont.resume(Unit) }
        })
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "alita")
        cont.invokeOnCancellation { t.stop() }
    }
}
