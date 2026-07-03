package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.VanFeeRepository

class VanFeeApplication : Application() {
    val database by lazy { 
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "van_fee_database"
        ).fallbackToDestructiveMigration().build()
    }
    
    val repository by lazy { VanFeeRepository(database.vanFeeDao()) }
}
