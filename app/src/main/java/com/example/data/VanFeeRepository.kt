package com.example.data

import kotlinx.coroutines.flow.Flow

class VanFeeRepository(private val dao: VanFeeDao) {
    val allFamilies: Flow<List<Family>> = dao.getAllFamilies()
    val allPayments: Flow<List<Payment>> = dao.getAllPayments()

    suspend fun getFamilyById(id: Int): Family? = dao.getFamilyById(id)

    fun getPaymentsForFamily(familyId: Int): Flow<List<Payment>> = dao.getPaymentsForFamily(familyId)

    suspend fun insertFamily(family: Family) = dao.insertFamily(family)
    
    suspend fun deleteFamilyById(id: Int) = dao.deleteFamilyById(id)

    suspend fun insertPayment(payment: Payment) = dao.insertPayment(payment)
    
    suspend fun deletePaymentById(id: Int) = dao.deletePaymentById(id)
}
