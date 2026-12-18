package com.alita.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF050B26)
val Ink = Color(0xFF02030F)
val Blue = Color(0xFF2563EB)
val Violet = Color(0xFF7C3AED)
val Neon = Color(0xFF38BDF8)
val Muted = Color(0xFFB6C4EA)

@Composable
fun AlitaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = Neon, background = Ink, surface = Navy, onSurface = Color.White),
        content = content
    )
}

fun Modifier.glass(): Modifier {
    val shape = RoundedCornerShape(22.dp)
    return this
        .clip(shape)
        .background(Brush.linearGradient(listOf(Color(0x1AFFFFFF), Color(0x08FFFFFF))))
        .border(1.dp, Color(0x40A5C8FF), shape)
        .padding(16.dp)
}

@Composable
fun GlassButton(icon: ImageVector, desc: String, size: Dp, radius: Dp, glow: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier.size(size)
            .shadow(14.dp, shape, ambientColor = glow, spotColor = glow)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0x24FFFFFF), Color(0x08FFFFFF))))
            .border(1.5.dp, glow.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = Color(0xFFE0E7FF), modifier = Modifier.size(size * 0.42f))
    }
}

@Composable
fun RingButton(icon: ImageVector, desc: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(54.dp)
            .shadow(14.dp, CircleShape, ambientColor = Neon, spotColor = Neon)
            .clip(CircleShape)
            .background(Color(0xFF071238))
            .border(2.5.dp, Brush.linearGradient(listOf(Neon, Blue)), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = Neon, modifier = Modifier.size(26.dp))
    }
}

@Composable
fun GradientButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.fillMaxWidth().height(50.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Blue, Violet)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun GradientIcon(icon: ImageVector, desc: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.size(54.dp).clip(shape)
            .background(Brush.linearGradient(listOf(Blue, Violet)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, desc, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun Chip(text: String, on: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val fill = if (on) Brush.linearGradient(listOf(Blue, Violet))
    else Brush.linearGradient(listOf(Color(0x14FFFFFF), Color(0x14FFFFFF)))
    Box(
        Modifier.height(40.dp).clip(shape).background(fill)
            .border(1.5.dp, if (on) Color(0xFFA5B4FC) else Color(0x66A5C8FF), shape)
            .clickable(onClick = onClick).padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    secret: Boolean = false,
    type: KeyboardType = KeyboardType.Text,
    lines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = lines == 1,
        minLines = lines,
        modifier = modifier,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = type),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Neon,
            unfocusedBorderColor = Color(0x66A5C8FF),
            focusedLabelColor = Neon,
            unfocusedLabelColor = Muted,
            cursorColor = Neon
        )
    )
}

@Composable
fun Section(title: String, sub: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().glass(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title.uppercase(), color = Color(0xFFC7D2FE), fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 2.sp)
        if (sub != null) Text(sub, color = Muted, fontSize = 13.sp)
        content()
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassButton(Icons.Filled.ArrowBack, "Back", 48.dp, 16.dp, Neon, onBack)
        Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, letterSpacing = 4.sp)
    }
}
