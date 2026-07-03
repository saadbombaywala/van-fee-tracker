package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = Family::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("familyId"),
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("familyId")]
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val familyId: Int,
    val amount: Double,
    val date: Long, // Epoch millis
    val method: String, // "Cash", "UPI", "Bank Transfer"
    val monthCovered: String, // e.g., "July 2026"
    val note: String
)
