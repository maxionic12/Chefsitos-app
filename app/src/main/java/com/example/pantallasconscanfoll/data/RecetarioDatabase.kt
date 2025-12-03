package com.example.pantallasconscanfoll.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Receta::class], version = 1, exportSchema = false)
abstract class RecetarioDatabase : RoomDatabase() {
    abstract fun recetaDao(): RecetaDao

    companion object {
        @Volatile
        private var Instance: RecetarioDatabase? = null

        fun getDatabase(context: Context): RecetarioDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, RecetarioDatabase::class.java, "recetario_database")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}