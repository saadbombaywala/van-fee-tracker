package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "families")
data class Family(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val standard: String,
    val parentName: String,
    val phoneNumber: String,
    val route: String,
    val monthlyFeeAmount: Double
)
