package com.sanketra.app

import android.app.Application
import com.sanketra.app.data.history.EmergencyHistoryRepository

class SanketraApplication : Application() {
    val emergencyHistoryRepository: EmergencyHistoryRepository by lazy {
        EmergencyHistoryRepository(this)
    }
}
