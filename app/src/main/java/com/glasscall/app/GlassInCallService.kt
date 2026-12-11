package com.glasscall.app

import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService

class GlassInCallService : InCallService() {

    override fun onCreate() {
        super.onCreate()
        CallManager.service = this
    }

    override fun onDestroy() {
        CallManager.service = null
        super.onDestroy()
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallManager.onCallAdded(applicationContext, call)
        CallNotifier.show(applicationContext, CallManager.ui.value)
        // Also try to open the UI directly (works when the app is allowed to start activities).
        runCatching { startActivity(CallNotifier.launchIntent(applicationContext)) }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        CallManager.onCallRemoved(call)
        CallNotifier.cancel(applicationContext)
    }

    @Deprecated("Deprecated in Java")
    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        CallManager.setAudio(audioState.isMuted, audioState.route == CallAudioState.ROUTE_SPEAKER)
    }
}
