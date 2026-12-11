package com.glasscall.app

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class Phase { Idle, Incoming, Dialing, Active, Ended }

data class CallUi(
    val phase: Phase = Phase.Idle,
    val name: String = "",
    val number: String = "",
    val photo: Bitmap? = null,
    val incoming: Boolean = true,
    val answered: Boolean = false,
    val declined: Boolean = false,
    val startedAtMs: Long = 0L,
    val connectedAtMs: Long = 0L,
    val durationSec: Long = 0L,
    val muted: Boolean = false,
    val speaker: Boolean = false,
    val demo: Boolean = false
)

/** Single source of truth for the call UI. The InCallService feeds it, the UI reads it. */
object CallManager {
    private val _ui = MutableStateFlow(CallUi())
    val ui: StateFlow<CallUi> = _ui

    private var call: Call? = null
    var service: GlassInCallService? = null

    private val callback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            sync(state)
        }
    }

    // ---- fed by GlassInCallService -------------------------------------------------

    fun onCallAdded(ctx: Context, c: Call) {
        call?.unregisterCallback(callback)
        call = c
        c.registerCallback(callback)
        val number = c.details?.handle?.schemeSpecificPart.orEmpty()
        val info = ContactLookup.find(ctx, number)
        val name = info?.name ?: c.details?.callerDisplayName.orEmpty()
        val incoming = c.details?.callDirection == Call.Details.DIRECTION_INCOMING
        _ui.value = CallUi(
            phase = if (incoming) Phase.Incoming else Phase.Dialing,
            name = name,
            number = number,
            photo = info?.photo,
            incoming = incoming,
            startedAtMs = System.currentTimeMillis()
        )
        sync(c.state)
    }

    fun onCallRemoved(c: Call) {
        if (c === call) {
            c.unregisterCallback(callback)
            call = null
            finish()
        }
    }

    fun setAudio(muted: Boolean, speaker: Boolean) {
        _ui.update { if (it.demo) it else it.copy(muted = muted, speaker = speaker) }
    }

    private fun sync(state: Int) {
        val cur = _ui.value
        if (cur.demo) return
        val now = System.currentTimeMillis()
        when (state) {
            Call.STATE_RINGING -> _ui.value = cur.copy(phase = Phase.Incoming)
            Call.STATE_DIALING, Call.STATE_CONNECTING ->
                _ui.value = cur.copy(phase = Phase.Dialing)
            Call.STATE_ACTIVE -> _ui.value =
                if (cur.connectedAtMs == 0L) {
                    cur.copy(phase = Phase.Active, answered = true, connectedAtMs = now)
                } else {
                    cur.copy(phase = Phase.Active)
                }
            Call.STATE_DISCONNECTED -> finish()
        }
    }

    private fun finish() {
        val cur = _ui.value
        if (cur.phase == Phase.Ended || cur.phase == Phase.Idle) return
        val secs = if (cur.connectedAtMs > 0) (System.currentTimeMillis() - cur.connectedAtMs) / 1000 else 0L
        _ui.value = cur.copy(phase = Phase.Ended, durationSec = secs, muted = false, speaker = false)
    }

    // ---- actions from the UI -------------------------------------------------------

    fun answer() {
        if (_ui.value.demo) {
            _ui.update { it.copy(phase = Phase.Active, answered = true, connectedAtMs = System.currentTimeMillis()) }
        } else {
            call?.answer(VideoProfile.STATE_AUDIO_ONLY)
        }
    }

    fun reject() {
        _ui.update { it.copy(declined = true) }
        if (_ui.value.demo) finish() else call?.reject(false, null)
    }

    fun hangup() {
        if (_ui.value.demo) finish() else call?.disconnect()
    }

    @Suppress("DEPRECATION")
    fun toggleMute() {
        if (_ui.value.demo) {
            _ui.update { it.copy(muted = !it.muted) }
        } else {
            service?.setMuted(!_ui.value.muted)
        }
    }

    @Suppress("DEPRECATION")
    fun toggleSpeaker() {
        if (_ui.value.demo) {
            _ui.update { it.copy(speaker = !it.speaker) }
        } else {
            val route = if (_ui.value.speaker) CallAudioState.ROUTE_WIRED_OR_EARPIECE else CallAudioState.ROUTE_SPEAKER
            service?.setAudioRoute(route)
        }
    }

    fun dtmf(ch: Char) {
        if (!_ui.value.demo) call?.playDtmfTone(ch)
    }

    fun stopDtmf() {
        if (!_ui.value.demo) call?.stopDtmfTone()
    }

    fun callBack(ctx: Context, number: String) {
        val demo = _ui.value.demo
        reset()
        if (demo || number.isBlank()) return
        runCatching {
            ctx.getSystemService(TelecomManager::class.java)
                .placeCall(Uri.fromParts("tel", number, null), null)
        }
    }

    fun reset() {
        _ui.value = CallUi()
    }

    fun startDemo() {
        _ui.value = CallUi(
            phase = Phase.Incoming,
            name = "Aarav Mehta",
            number = "+91 98765 43210",
            incoming = true,
            startedAtMs = System.currentTimeMillis(),
            demo = true
        )
    }
}
