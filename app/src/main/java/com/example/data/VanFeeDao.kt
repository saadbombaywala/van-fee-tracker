package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VanFeeDao {
    @Query("SELECT * FROM families ORDER BY studentName ASC")
    fun getAllFamilies(): Flow<List<Family>>

    @Query("SELECT * FROM families WHERE id = :id")
    suspend fun getFamilyById(id: Int): Family?

    @Query("SELECT * FROM payments WHERE familyId = :familyId ORDER BY date DESC")
    fun getPaymentsForFamily(familyId: Int): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY date DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamily(family: Family)

    @Query("DELETE FROM families WHERE id = :id")
    suspend fun deleteFamilyById(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePaymentById(id: Int)
}
