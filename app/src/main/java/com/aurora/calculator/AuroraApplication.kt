package com.aurora.calculator

import android.app.Application
import androidx.room.Room
import com.aurora.calculator.data.AuroraDatabase
import com.aurora.calculator.preferences.PreferenceRepository

class AuroraApplication : Application() {
    val database: AuroraDatabase by lazy {
        Room.databaseBuilder(this, AuroraDatabase::class.java, "aurora-history.db").build()
    }
    val preferences: PreferenceRepository by lazy { PreferenceRepository(this) }
}
