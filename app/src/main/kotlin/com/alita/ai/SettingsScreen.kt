package com.alita.ai

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar

private val switchColors
    @Composable get() = SwitchDefaults.colors(
        checkedTrackColor = Violet,
        checkedThumbColor = Color.White,
        uncheckedTrackColor = Color(0x5994A3B8),
        uncheckedThumbColor = Color.White,
        uncheckedBorderColor = Color.Transparent
    )

private fun openAppSettings(c: Context) {
    c.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${c.packageName}")))
}

@Composable
private fun PermLayout(name: String, why: String, on: Boolean, onToggle: () -> Unit) {
    Column {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x26A5C8FF)))
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(why, color = Muted, fontSize = 12.5.sp)
            }
            Switch(checked = on, onCheckedChange = { onToggle() }, colors = switchColors)
        }
    }
}

@Composable
private fun RuntimePerm(name: String, why: String, perm: String, tick: Int) {
    val ctx = LocalContext.current
    var bump by remember { mutableIntStateOf(0) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { bump++ }
    val on = remember(tick, bump) {
        (perm == Manifest.permission.POST_NOTIFICATIONS && Build.VERSION.SDK_INT < 33) ||
            ctx.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED
    }
    PermLayout(name, why, on) { if (on) openAppSettings(ctx) else launcher.launch(perm) }
}

@Composable
private fun SpecialPerm(name: String, why: String, tick: Int, check: (Context) -> Boolean, launchIt: (Context) -> Unit) {
    val ctx = LocalContext.current
    val isOn = remember(tick) { check(ctx) }
    PermLayout(name, why, isOn) { launchIt(ctx) }
}

@Composable
private fun PrayerRow(i: Int, store: Store) {
    val ctx = LocalContext.current
    var rev by remember { mutableIntStateOf(0) }
    val h = remember(rev) { store.prayerHour(i) }
    val m = remember(rev) { store.prayerMinute(i) }
    val on = remember(rev) { store.prayerOn(i) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(Alarms.NAMES[i], color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Chip(if (h >= 0) "%02d:%02d".format(h, m) else "Time chuno", false) {
            val now = Calendar.getInstance()
            val onSet = TimePickerDialog.OnTimeSetListener { _, hh, mm ->
                store.setPrayerTime(i, hh, mm)
                Alarms.rescheduleAll(ctx)
                rev++
            }
            TimePickerDialog(
                ctx,
                onSet,
                if (h >= 0) h else now.get(Calendar.HOUR_OF_DAY),
                if (h >= 0) m else now.get(Calendar.MINUTE),
                true
            ).show()
        }
        Switch(
            checked = on,
            onCheckedChange = { v ->
                if (v && store.prayerHour(i) < 0) {
                    Toast.makeText(ctx, "Pehle time chuno", Toast.LENGTH_SHORT).show()
                } else {
                    store.setPrayerOn(i, v)
                    Alarms.rescheduleAll(ctx)
                    rev++
                }
            },
            colors = switchColors
        )
    }
}

@Composable
fun SettingsScreen(store: Store, tick: Int, onBack: () -> Unit, onMemory: () -> Unit) {
    val ctx = LocalContext.current
    fun toast(t: String) { Toast.makeText(ctx, t, Toast.LENGTH_SHORT).show() }

    var callName by remember { mutableStateOf(store.callName) }
    var advanced by remember { mutableStateOf(store.advanced) }
    var gem by remember { mutableStateOf(store.geminiKey) }
    var el by remember { mutableStateOf(store.elevenKey) }
    val nums = remember { mutableStateListOf(store.number(0), store.number(1), store.number(2)) }
    var full by remember { mutableStateOf(store.fullName) }
    var det by remember { mutableStateOf(store.details) }
    var share by remember { mutableStateOf(store.shareDetails) }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        TopBar("SETTINGS", onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Section("Owner", "Aapka naam kya hai? ALITA aapko isi naam se bulayegi.") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (n in listOf("Sir", "Boss", "Sanwal")) Chip(n, callName == n) { callName = n }
                }
                Field("Aapka naam", callName, { callName = it })
                GradientButton("Save") {
                    store.callName = callName.trim().ifBlank { "Sir" }
                    toast("Save ho gaya")
                }
            }

            Section("Mobile model", "Standard = tez (flash). Advanced = zyada samajhdar (pro). Gemini ke asli models account se chune jaate hain.") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("Standard", !advanced) { advanced = false; store.advanced = false }
                    Chip("Advanced", advanced) { advanced = true; store.advanced = true }
                }
            }

            Section("API keys", "Gemini se jawab aur ElevenLabs se awaaz. ElevenLabs key na ho to phone ki awaaz use hoti hai.") {
                Field("Gemini API key", gem, { gem = it }, secret = true)
                Field("ElevenLabs API key", el, { el = it }, secret = true)
                GradientButton("Save keys") {
                    store.geminiKey = gem.trim()
                    store.elevenKey = el.trim()
                    toast("Keys save ho gayi")
                }
            }

            Section("Permissions", "Switch par tap karein. Band karne ke liye system settings khulengi.") {
                RuntimePerm("Microphone", "Aapki awaaz sunne ke liye", Manifest.permission.RECORD_AUDIO, tick)
                RuntimePerm("Notification", "Namaz alarm aur background listening ka notification dikhane ke liye", Manifest.permission.POST_NOTIFICATIONS, tick)
                RuntimePerm("Contacts", "Naam se call/SMS karne ke liye (feature agle stage mein)", Manifest.permission.READ_CONTACTS, tick)
                RuntimePerm("Phone Calls", "Call lagane ke liye (feature agle stage mein)", Manifest.permission.CALL_PHONE, tick)
                RuntimePerm("SMS Read", "SMS padhne ke liye (feature agle stage mein)", Manifest.permission.READ_SMS, tick)
                RuntimePerm("SMS Send", "SMS bhejne ke liye (feature agle stage mein)", Manifest.permission.SEND_SMS, tick)
                SpecialPerm("Accessibility", "Apps chalane aur song play karne ke liye (feature agle stage mein)", tick,
                    { c -> (Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: "").contains(c.packageName) },
                    { c -> c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
                SpecialPerm("Notification Access", "WhatsApp/SMS/voice par message bhejne ke liye (feature agle stage mein)", tick,
                    { c -> NotificationManagerCompat.getEnabledListenerPackages(c).contains(c.packageName) },
                    { c -> c.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
                SpecialPerm("Display over other apps", "Background se apps kholne ke liye (feature agle stage mein)", tick,
                    { c -> Settings.canDrawOverlays(c) },
                    { c -> c.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${c.packageName}"))) })
                SpecialPerm("Battery Unrestricted", "Background mein hamesha listening chalti rahe (feature agle stage mein)", tick,
                    { c -> (c.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(c.packageName) },
                    { c -> c.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${c.packageName}"))) })
            }

            Section("Owner numbers", "3 numbers save hote hain. In par ALITA se baat karna agle stage mein aayega.") {
                for (i in 0..2) Field("Number ${i + 1}", nums[i], { nums[i] = it }, type = KeyboardType.Phone)
                GradientButton("Save") {
                    for (i in 0..2) store.setNumber(i, nums[i].trim())
                    toast("Numbers save ho gaye")
                }
            }

            Section("Owner details") {
                Field("Poora naam", full, { full = it })
                Field("Details", det, { det = it }, lines = 3)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Details share (ALITA ko batayein)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Switch(checked = share, onCheckedChange = { share = it }, colors = switchColors)
                }
                GradientButton("Save") {
                    store.fullName = full.trim()
                    store.details = det.trim()
                    store.shareDetails = share
                    toast("Details save ho gayi")
                }
            }

            Row(Modifier.fillMaxWidth().glass().clickable(onClick = onMemory), verticalAlignment = Alignment.CenterVertically) {
                Text("Yaaddasht", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("›", color = Color(0xFFC7D2FE), fontSize = 24.sp)
            }

            Section("Namaz alarms", "Time chuno, phir switch on karein. Notification permission on rakhein.") {
                for (i in 0..3) PrayerRow(i, store)
            }
        }
    }
}
