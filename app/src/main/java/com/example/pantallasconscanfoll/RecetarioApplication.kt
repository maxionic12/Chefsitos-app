package com.example.pantallasconscanfoll

import android.app.Application
import com.example.pantallasconscanfoll.data.RecetarioDatabase

class RecetarioApplication : Application() {
    val database by lazy { RecetarioDatabase.getDatabase(this) }
}