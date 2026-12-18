package com.alita.ai

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class Status { Idle, Listening, Thinking, Speaking }

@Composable
fun VoiceOrb(active: Boolean, onClick: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "orb")
    val s by inf.animateFloat(1f, 1.6f, infiniteRepeatable(tween(2800, easing = LinearEasing)), label = "ring")
    val b by inf.animateFloat(1f, 1.04f, infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "breathe")
    Box(Modifier.size(280.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(270.dp).border(1.dp, Color(0x2E60A5FA), CircleShape))
        Box(Modifier.size(210.dp).border(1.dp, Color(0x47A78BFA), CircleShape))
        if (active) {
            Box(Modifier.size(170.dp).scale(s).border(2.dp, Violet.copy(alpha = ((1.6f - s) / 0.6f).coerceIn(0f, 1f)), CircleShape))
        }
        Box(
            Modifier.size(170.dp).scale(b)
                .shadow(30.dp, CircleShape, ambientColor = Violet, spotColor = Blue)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF6D4BF0), Color(0xFFB026E0))))
                .border(1.5.dp, Color(0xBFC7D2FE), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Mic, "Voice", tint = Color.White, modifier = Modifier.size(68.dp))
        }
    }
}

@Composable
fun Waveform(active: Boolean, level: Float) {
    val inf = rememberInfiniteTransition(label = "wave")
    val ph by inf.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "ph")
    Row(Modifier.height(44.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 0 until 11) {
            val h = if (active) 6f + (sin(ph + i * 0.7f) + 1f) / 2f * (10f + level * 28f) else 6f
            Box(
                Modifier.width(5.dp).height(h.dp).clip(RoundedCornerShape(3.dp))
                    .background(Brush.verticalGradient(listOf(Neon, Violet)))
            )
        }
    }
}

@Composable
fun HomeScreen(
    store: Store,
    history: MutableList<Pair<String, String>>,
    onChat: () -> Unit,
    onSettings: () -> Unit,
    onMemory: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val listener = remember { Listener(ctx) }
    val speaker = remember { Speaker(ctx, store) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    var status by remember { mutableStateOf(Status.Idle) }
    var level by remember { mutableFloatStateOf(0f) }
    var shown by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }

    fun start() {
        job = scope.launch {
            try {
                status = Status.Listening
                val heard = listener.listen { level = (it / 10f).coerceIn(0f, 1f) }
                if (heard.isNullOrBlank()) {
                    shown = "Samajh nahi aaya, dobara bolein."
                    return@launch
                }
                shown = heard
                status = Status.Thinking
                val ans = Brain.reply(store, history.toList(), heard)
                history.add("user" to heard)
                history.add("model" to ans)
                shown = ans
                status = Status.Speaking
                speaker.speak(ans)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                shown = "Masla aaya: ${e.message}"
            } finally {
                status = Status.Idle
                level = 0f
            }
        }
    }

    val micPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) start() }

    fun onMic() {
        if (status != Status.Idle) {
            job?.cancel()
            speaker.stop()
            status = Status.Idle
            return
        }
        if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
        else micPerm.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            RingButton(Icons.Filled.Menu, "Yaaddasht", onMemory, Modifier.align(Alignment.CenterStart))
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(R.drawable.alita_logo), "ALITA AI logo", Modifier.size(96.dp))
                Text("ALITA AI", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = 7.sp)
            }
            GlassButton(Icons.Filled.Settings, "Settings", 56.dp, 20.dp, Violet, onSettings, Modifier.align(Alignment.CenterEnd))
        }
        Spacer(Modifier.weight(1f))
        VoiceOrb(active = status != Status.Idle, onClick = { onMic() })
        Spacer(Modifier.height(12.dp))
        Waveform(active = status != Status.Idle, level = level)
        Text(
            when (status) {
                Status.Idle -> "Mic dabakar bolein"
                Status.Listening -> "Sun rahi hoon..."
                Status.Thinking -> "Soch rahi hoon..."
                Status.Speaking -> "Bol rahi hoon..."
            },
            color = Neon, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        Text(shown, color = Muted, fontSize = 14.sp, maxLines = 4, textAlign = TextAlign.Center)
        Spacer(Modifier.weight(1f))
        GlassButton(Icons.Filled.ChatBubbleOutline, "Chat", 76.dp, 26.dp, Neon, onChat)
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun Bubble(text: String, mine: Boolean) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Text(
            text, color = Color.White, fontSize = 15.sp,
            modifier = Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(18.dp))
                .background(if (mine) Violet else Color(0x26FFFFFF)).padding(12.dp)
        )
    }
}

@Composable
fun ChatScreen(store: Store, history: MutableList<Pair<String, String>>, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(history.size, busy) {
        if (history.isNotEmpty()) listState.animateScrollToItem(history.size - 1)
    }

    fun send() {
        val t = input.trim()
        if (t.isEmpty() || busy) return
        input = ""
        val prior = history.toList()
        history.add("user" to t)
        busy = true
        scope.launch {
            val ans = try {
                Brain.reply(store, prior, t)
            } catch (e: Exception) {
                "Masla aaya: ${e.message}"
            }
            history.add("model" to ans)
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        TopBar("CHAT", onBack)
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 16.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(history.size) { i -> Bubble(history[i].second, history[i].first == "user") }
            if (busy) item { Text("ALITA soch rahi hai...", color = Muted, fontSize = 13.sp) }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Field("Message likhein", input, { input = it }, Modifier.weight(1f))
            GradientIcon(Icons.Filled.Send, "Send") { send() }
        }
    }
}

@Composable
fun MemoryScreen(store: Store, onBack: () -> Unit) {
    val list = remember { mutableStateListOf<String>().also { it.addAll(store.memories()) } }
    var newText by remember { mutableStateOf("") }
    var editIdx by remember { mutableIntStateOf(-1) }
    var editText by remember { mutableStateOf("") }
    fun save() { store.setMemories(list.toList()) }

    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        TopBar("YAADDASHT", onBack)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Field("Nayi yaaddasht", newText, { newText = it }, Modifier.weight(1f))
            GradientIcon(Icons.Filled.Add, "Add") {
                if (newText.isNotBlank()) {
                    list.add(newText.trim())
                    newText = ""
                    save()
                }
            }
        }
        if (list.isEmpty()) {
            Text(
                "Abhi koi yaaddasht nahi. \"ALITA yaad karo ...\" bolein ya upar likhein.",
                color = Muted, fontSize = 14.sp, modifier = Modifier.padding(16.dp)
            )
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list.size) { i ->
                Row(Modifier.fillMaxWidth().glass(), verticalAlignment = Alignment.CenterVertically) {
                    Text(list[i], color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { editIdx = i; editText = list[i] }) { Icon(Icons.Filled.Edit, "Edit", tint = Neon) }
                    IconButton(onClick = { list.removeAt(i); save() }) { Icon(Icons.Filled.Delete, "Delete", tint = Color(0xFFFCA5A5)) }
                }
            }
        }
    }

    if (editIdx >= 0) {
        AlertDialog(
            onDismissRequest = { editIdx = -1 },
            confirmButton = {
                TextButton(onClick = {
                    if (editText.isNotBlank() && editIdx < list.size) {
                        list[editIdx] = editText.trim()
                        save()
                    }
                    editIdx = -1
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editIdx = -1 }) { Text("Cancel") } },
            title = { Text("Yaaddasht badlein") },
            text = { Field("Yaaddasht", editText, { editText = it }) }
        )
    }
}
