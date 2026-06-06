package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.FocusRepository

class MainApplication : Application() {

    lateinit var database: AppDatabase
    lateinit var repository: FocusRepository

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "sk_focus_db"
        ).fallbackToDestructiveMigration().build()
        
        repository = FocusRepository(database.focusDao())
    }
}
