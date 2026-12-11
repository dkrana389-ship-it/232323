package com.glasscall.app

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {

    private var isDefault by mutableStateOf(false)
    private var prefill by mutableStateOf("")

    private val roleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { refresh() }
    private val permLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        readIntent(intent)
        setContent {
            HomeScreen(
                isDefault = isDefault,
                prefill = prefill,
                onMakeDefault = { requestDefault() },
                onPerms = { requestPerms() },
                onPreview = {
                    CallManager.startDemo()
                    startActivity(CallNotifier.launchIntent(this))
                },
                onCall = { placeCall(it) }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun readIntent(i: Intent?) {
        i?.data?.schemeSpecificPart?.let { if (it.isNotBlank()) prefill = it }
    }

    private fun refresh() {
        val rm = getSystemService(RoleManager::class.java)
        isDefault = rm.isRoleHeld(RoleManager.ROLE_DIALER)
    }

    private fun requestDefault() {
        val rm = getSystemService(RoleManager::class.java)
        if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
            roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_DIALER))
        }
    }

    private fun requestPerms() {
        val perms = mutableListOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_CONTACTS)
        if (Build.VERSION.SDK_INT >= 33) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        permLauncher.launch(perms.toTypedArray())
    }

    private fun placeCall(number: String) {
        if (number.isBlank()) return
        if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            requestPerms()
            return
        }
        runCatching {
            getSystemService(TelecomManager::class.java)
                .placeCall(Uri.fromParts("tel", number, null), null)
        }
    }
}

@Composable
private fun HomeScreen(
    isDefault: Boolean,
    prefill: String,
    onMakeDefault: () -> Unit,
    onPerms: () -> Unit,
    onPreview: () -> Unit,
    onCall: (String) -> Unit
) {
    var number by remember { mutableStateOf("") }
    LaunchedEffect(prefill) {
        if (prefill.isNotEmpty()) number = prefill
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF120D2B), Color(0xFF2D1650), Color(0xFF6B2D5C))
                )
            )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(28.dp))
            Text("Glass Call", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(18.dp))

            GlassCard(Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(20.dp))
                Caption(if (isDefault) "DEFAULT PHONE APP: ON" else "DEFAULT PHONE APP: OFF")
                Spacer(Modifier.height(14.dp))
                Column(
                    Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isDefault) {
                        PillButton("Set as default phone app", primary = true, modifier = Modifier.fillMaxWidth()) {
                            onMakeDefault()
                        }
                    }
                    PillButton("Allow permissions", primary = false, modifier = Modifier.fillMaxWidth()) {
                        onPerms()
                    }
                    PillButton("Preview call screen", primary = false, modifier = Modifier.fillMaxWidth()) {
                        onPreview()
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            Spacer(Modifier.height(26.dp))
            Text(
                text = number.ifEmpty { "Enter number" },
                color = if (number.isEmpty()) Color.White.copy(alpha = 0.4f) else Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            KeypadGrid { ch -> number += ch }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.size(56.dp))
                Box(
                    Modifier
                        .size(66.dp)
                        .background(CallGreen, CircleShape)
                        .clickable { onCall(number) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_call),
                        contentDescription = "Call",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Box(
                    Modifier
                        .size(56.dp)
                        .clickable { if (number.isNotEmpty()) number = number.dropLast(1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⌫", color = Color.White.copy(alpha = 0.85f), fontSize = 24.sp)
                }
            }
            Spacer(Modifier.height(36.dp))
        }
    }
}
