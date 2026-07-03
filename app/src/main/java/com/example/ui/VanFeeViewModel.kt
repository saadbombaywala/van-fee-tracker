package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Family
import com.example.data.Payment
import com.example.data.VanFeeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class SortOption { CLASS, NAME, FEE_STATUS }

data class FamilyWithStatus(
    val family: Family,
    val totalPaidThisMonth: Double,
    val isPaidThisMonth: Boolean,
    val isOverdue: Boolean,
    val last6MonthsStatus: List<Boolean> = emptyList()
)

data class DashboardUiState(
    val totalStudents: Int = 0,
    val totalCollectedThisMonth: Double = 0.0,
    val totalPending: Double = 0.0,
    val overdueFamiliesCount: Int = 0,
    val progressPercentage: Float = 0f,
    val families: List<FamilyWithStatus> = emptyList(),
    val payments: List<Payment> = emptyList()
)

class VanFeeViewModel(private val repository: VanFeeRepository) : ViewModel() {
    
    private val currentMonthString = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Calendar.getInstance().time)

    val searchQuery = MutableStateFlow("")
    val sortOption = MutableStateFlow(SortOption.NAME)
    val showPendingOnly = MutableStateFlow(false)

    private fun getLast6Months(): List<String> {
        val months = mutableListOf<String>()
        val cal = Calendar.getInstance()
        val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        for (i in 0..5) {
            months.add(format.format(cal.time))
            cal.add(Calendar.MONTH, -1)
        }
        return months.reversed()
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.allFamilies,
        repository.allPayments
    ) { families, payments ->
        
        var totalCollected = 0.0
        var totalPending = 0.0
        var overdueCount = 0
        
        val last6Months = getLast6Months()
        
        val familiesWithStatus = families.map { family ->
            val familyPayments = payments.filter { it.familyId == family.id }
            val thisMonthPayments = familyPayments.filter { it.monthCovered == currentMonthString }
            val paidThisMonth = thisMonthPayments.sumOf { it.amount }
            
            val isPaid = paidThisMonth >= family.monthlyFeeAmount
            val isOverdue = !isPaid
            
            if (isPaid) {
                totalCollected += family.monthlyFeeAmount
            } else {
                totalCollected += paidThisMonth
                totalPending += (family.monthlyFeeAmount - paidThisMonth)
                overdueCount++
            }
            
            val last6MonthsStatus = last6Months.map { month ->
                val monthPayments = familyPayments.filter { it.monthCovered == month }
                val paid = monthPayments.sumOf { it.amount }
                paid >= family.monthlyFeeAmount
            }
            
            FamilyWithStatus(family, paidThisMonth, isPaid, isOverdue, last6MonthsStatus)
        }
        
        val totalExpected = totalCollected + totalPending
        val progress = if (totalExpected > 0) (totalCollected / totalExpected).toFloat() else 0f
        
        DashboardUiState(
            totalStudents = families.size,
            totalCollectedThisMonth = totalCollected,
            totalPending = totalPending,
            overdueFamiliesCount = overdueCount,
            progressPercentage = progress,
            families = familiesWithStatus,
            payments = payments
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    val filteredAndSortedFamilies = combine(
        uiState,
        searchQuery,
        sortOption,
        showPendingOnly
    ) { state, query, sort, pendingOnly ->
        var list = state.families
        
        if (query.isNotBlank()) {
            list = list.filter { it.family.studentName.contains(query, ignoreCase = true) }
        }
        
        if (pendingOnly) {
            list = list.filter { it.isOverdue }
        }
        
        list = when (sort) {
            SortOption.CLASS -> list.sortedBy { getStandardOrder(it.family.standard) }
            SortOption.NAME -> list.sortedBy { it.family.studentName }
            SortOption.FEE_STATUS -> list.sortedWith(compareBy({ it.isPaidThisMonth }, { it.family.studentName }))
        }
        
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getStandardOrder(standard: String): Int {
        val order = listOf("Junior KG", "Senior KG", "1st", "2nd", "3rd", "4th", "5th", "6th", "7th", "8th", "9th", "10th", "11th", "12th")
        return order.indexOf(standard).takeIf { it != -1 } ?: 99
    }

    fun addFamily(studentName: String, standard: String, parentName: String, phoneNumber: String, route: String, monthlyFeeAmount: Double) {
        viewModelScope.launch {
            repository.insertFamily(
                Family(
                    studentName = studentName,
                    standard = standard,
                    parentName = parentName,
                    phoneNumber = phoneNumber,
                    route = route,
                    monthlyFeeAmount = monthlyFeeAmount
                )
            )
        }
    }

    fun updateFamily(family: Family) {
        viewModelScope.launch {
            repository.insertFamily(family)
        }
    }

    fun deleteFamily(familyId: Int) {
        viewModelScope.launch {
            repository.deleteFamilyById(familyId)
        }
    }

    fun recordPayment(familyId: Int, amount: Double, date: Long, method: String, monthCovered: String, note: String) {
        viewModelScope.launch {
            repository.insertPayment(
                Payment(
                    familyId = familyId,
                    amount = amount,
                    date = date,
                    method = method,
                    monthCovered = monthCovered,
                    note = note
                )
            )
        }
    }
    
    fun getFamilyPayments(familyId: Int) = repository.getPaymentsForFamily(familyId)

    suspend fun getFamilyById(familyId: Int): Family? {
        return repository.getFamilyById(familyId)
    }
}
