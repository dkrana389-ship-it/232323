package com.glasscall.app

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val CallGreen = Color(0xFF30D158)
val CallRed = Color(0xFFFF453A)

// ------------------------------------------------------------------ building blocks

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 34.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .shadow(
                elevation = 28.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))
                )
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 900f)
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.70f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                shape
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
fun Caption(text: String, alpha: Float = 0.62f) {
    Text(
        text = text,
        color = Color.White.copy(alpha = alpha),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 2.4.sp
    )
}

@Composable
fun Avatar(ui: CallUi, size: Dp, pulse: Boolean = false, dim: Boolean = false) {
    val inf = rememberInfiniteTransition(label = "pulse")
    val p by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "p"
    )
    Box(Modifier.size(size + 56.dp), contentAlignment = Alignment.Center) {
        if (pulse) {
            for (i in 0..1) {
                val t = (p + i * 0.5f) % 1f
                Box(
                    Modifier
                        .size(size + 14.dp + (42.dp * t))
                        .border(1.dp, Color.White.copy(alpha = 0.22f * (1f - t)), CircleShape)
                )
            }
        }
        Box(Modifier.size(size + 14.dp).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFC89880), Color(0xFF3A3254)))),
            contentAlignment = Alignment.Center
        ) {
            val photo = ui.photo
            if (photo != null) {
                Image(
                    bitmap = photo.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(if (dim) 0.75f else 1f)
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_person),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = if (dim) 0.7f else 0.9f),
                    modifier = Modifier.size(size * 0.62f)
                )
            }
        }
    }
}

@Composable
fun RoundCallButton(color: Color, icon: Int, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(66.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(color.copy(alpha = 0.55f), Color.Transparent),
                            radius = size.minDimension * 0.95f
                        )
                    )
                }
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(color.copy(alpha = 1f), color.copy(alpha = 0.82f))))
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.05f))
                    ),
                    CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp)
    }
}

@Composable
fun GlassControl(icon: Int, label: String, active: Boolean, onClick: () -> Unit) {
    val fill = if (active) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.85f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.10f)))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(fill)
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.08f))
                    ),
                    CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = if (active) Color(0xFF1C1A28) else Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp)
    }
}

@Composable
fun KeyButton(label: String, size: Dp = 56.dp, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.10f))
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.06f))
                ),
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Light)
    }
}

@Composable
fun KeypadGrid(onDigit: (Char) -> Unit) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                row.forEach { k -> KeyButton(k) { onDigit(k[0]) } }
            }
        }
    }
}

@Composable
fun PillButton(text: String, primary: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val fill = if (primary) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.93f), Color.White.copy(alpha = 0.88f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.10f)))
    }
    Box(
        modifier
            .height(54.dp)
            .clip(shape)
            .background(fill)
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f))
                ),
                shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (primary) Color(0xFF1C1A28) else Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun Elapsed(connectedAt: Long) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(connectedAt) {
        while (true) {
            now = System.currentTimeMillis()
            delay(500)
        }
    }
    Text(
        text = formatDuration(((now - connectedAt) / 1000).coerceAtLeast(0)),
        style = TextStyle(
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 26.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 1.sp,
            fontFeatureSettings = "tnum"
        )
    )
}

fun formatDuration(s: Long): String =
    if (s >= 3600) "%d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
    else "%02d:%02d".format(s / 60, s % 60)

private fun CallUi.title() = name.ifBlank { number.ifBlank { "Unknown" } }
private fun CallUi.subtitle() = if (name.isBlank()) "" else number

// ------------------------------------------------------------------ screens

private enum class Screen { Incoming, Active, Ended, None }

@Composable
fun CallScreen(onClose: () -> Unit) {
    val ui by CallManager.ui.collectAsStateWithLifecycle()
    LaunchedEffect(ui.phase) {
        if (ui.phase == Phase.Idle) onClose()
    }
    val screen = when (ui.phase) {
        Phase.Incoming -> Screen.Incoming
        Phase.Dialing, Phase.Active -> Screen.Active
        Phase.Ended -> Screen.Ended
        Phase.Idle -> Screen.None
    }
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (fadeIn(tween(450)) + scaleIn(initialScale = 0.95f, animationSpec = tween(450))) togetherWith
                    (fadeOut(tween(250)) + scaleOut(targetScale = 1.03f, animationSpec = tween(250)))
            },
            label = "screen"
        ) { s ->
            when (s) {
                Screen.Incoming -> IncomingContent(ui)
                Screen.Active -> ActiveContent(ui)
                Screen.Ended -> EndedContent(ui)
                Screen.None -> Box(Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun IncomingContent(ui: CallUi) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.9f))
        GlassCard(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(26.dp))
            Caption("INCOMING CALL")
            Spacer(Modifier.height(6.dp))
            Avatar(ui, 112.dp, pulse = true)
            Text(
                ui.title(),
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            if (ui.subtitle().isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(ui.subtitle(), color = Color.White.copy(alpha = 0.74f), fontSize = 16.sp, letterSpacing = 0.5.sp)
            }
            Spacer(Modifier.height(30.dp))
        }
        Spacer(Modifier.weight(1.1f))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 34.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RoundCallButton(CallRed, R.drawable.ic_call_end, "Decline") { CallManager.reject() }
            RoundCallButton(CallGreen, R.drawable.ic_call, "Accept") { CallManager.answer() }
        }
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun ActiveContent(ui: CallUi) {
    var keypad by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(CallGreen, CircleShape))
                Spacer(Modifier.size(8.dp))
                Caption(if (ui.phase == Phase.Active) "CONNECTED" else "CALLING")
            }
            Spacer(Modifier.height(4.dp))
            Avatar(ui, 84.dp)
            Text(
                ui.title(),
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(8.dp))
            if (ui.phase == Phase.Active) {
                Elapsed(ui.connectedAtMs)
            } else {
                Text("Calling…", color = Color.White.copy(alpha = 0.8f), fontSize = 20.sp, fontWeight = FontWeight.Light)
            }
            Spacer(Modifier.height(26.dp))
        }
        Spacer(Modifier.weight(1f))
        GlassCard(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(28.dp))
            if (keypad) {
                KeypadGrid { ch ->
                    CallManager.dtmf(ch)
                    scope.launch {
                        delay(150)
                        CallManager.stopDtmf()
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Hide keypad",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { keypad = false }.padding(8.dp)
                )
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    GlassControl(R.drawable.ic_mic_off, "Mute", ui.muted) { CallManager.toggleMute() }
                    GlassControl(R.drawable.ic_dialpad, "Keypad", false) { keypad = true }
                    GlassControl(R.drawable.ic_volume_up, "Speaker", ui.speaker) { CallManager.toggleSpeaker() }
                }
            }
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth(0.84f).height(1.dp).background(Color.White.copy(alpha = 0.14f)))
            Spacer(Modifier.height(24.dp))
            RoundCallButton(CallRed, R.drawable.ic_call_end, "End call") { CallManager.hangup() }
            Spacer(Modifier.height(26.dp))
        }
        Spacer(Modifier.height(40.dp))
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Box(Modifier.fillMaxWidth(0.86f).height(1.dp).background(Color.White.copy(alpha = 0.14f)))
    Row(
        Modifier.fillMaxWidth(0.86f).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White.copy(alpha = 0.62f), fontSize = 15.sp)
        Text(value, color = Color.White.copy(alpha = 0.96f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EndedContent(ui: CallUi) {
    val ctx = LocalContext.current
    val started = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ui.startedAtMs))
    val type = when {
        ui.incoming && ui.answered -> "Incoming · Answered"
        ui.incoming && ui.declined -> "Incoming · Declined"
        ui.incoming -> "Incoming · Missed"
        ui.answered -> "Outgoing · Answered"
        else -> "Outgoing · Not answered"
    }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(44.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Spacer(Modifier.height(24.dp))
            Caption("CALL ENDED", 0.58f)
            Spacer(Modifier.height(4.dp))
            Avatar(ui, 76.dp, dim = true)
            Text(
                ui.title(),
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            if (ui.subtitle().isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(ui.subtitle(), color = Color.White.copy(alpha = 0.66f), fontSize = 15.sp)
            }
            Spacer(Modifier.height(22.dp))
            SummaryRow("Duration", formatDuration(ui.durationSec))
            SummaryRow("Started", started)
            SummaryRow("Type", type)
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            PillButton("Message", primary = false, modifier = Modifier.weight(1f)) {
                if (ui.number.isNotBlank()) {
                    runCatching {
                        ctx.startActivity(
                            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${ui.number}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            }
            PillButton("Call back", primary = true, modifier = Modifier.weight(1f)) {
                CallManager.callBack(ctx, ui.number)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Done",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 15.sp,
            modifier = Modifier.clickable { CallManager.reset() }.padding(12.dp)
        )
        Spacer(Modifier.height(30.dp))
    }
}
