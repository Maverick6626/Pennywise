package com.example.pennywise.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pennywise.data.dao.AppDatabaseDao
import com.example.pennywise.data.entity.Category
import com.example.pennywise.data.entity.TransactionType
import com.example.pennywise.data.entity.TransactionWithDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

data class MonthStat(
    val monthIndex: Int, // 0..11
    val shortLabel: String,
    val fullLabel: String,
    val totalAmount: Double,
    val transactions: List<TransactionWithDetails>
)

data class StatsUiState(
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val selectedCategoryId: Long? = null, // null = All
    val categories: List<Category> = emptyList(),
    val monthlyStats: List<MonthStat> = emptyList(),
    val yearTotal: Double = 0.0
) {
    val activeMonthStat: MonthStat?
        get() = monthlyStats.getOrNull(selectedMonth)
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    dao: AppDatabaseDao
) : ViewModel() {

    private val shortMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private val fullMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private val selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    private val selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    private val selectedCategoryId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<StatsUiState> = combine(
        dao.getAllTransactions(),
        dao.getAllCategories(),
        selectedYear,
        selectedMonth,
        selectedCategoryId
    ) { allTransactions, categories, year, month, categoryId ->
        val cal = Calendar.getInstance()

        val filteredExpenses = allTransactions.filter { txWithDetails ->
            val tx = txWithDetails.transaction
            if (tx.type != TransactionType.EXPENSE) return@filter false
            if (categoryId != null && tx.categoryId != categoryId) return@filter false
            cal.timeInMillis = tx.timestamp
            cal.get(Calendar.YEAR) == year
        }

        val byMonth = filteredExpenses.groupBy { txWithDetails ->
            cal.timeInMillis = txWithDetails.transaction.timestamp
            cal.get(Calendar.MONTH)
        }

        val monthlyStats = (0..11).map { m ->
            val monthTxs = byMonth[m].orEmpty().sortedByDescending { it.transaction.timestamp }
            MonthStat(
                monthIndex = m,
                shortLabel = shortMonths[m],
                fullLabel = fullMonths[m],
                totalAmount = monthTxs.sumOf { it.transaction.amount },
                transactions = monthTxs
            )
        }

        StatsUiState(
            selectedYear = year,
            selectedMonth = month,
            selectedCategoryId = categoryId,
            categories = categories,
            monthlyStats = monthlyStats,
            yearTotal = monthlyStats.sumOf { it.totalAmount }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun selectYear(year: Int) {
        selectedYear.value = year
    }

    fun selectMonth(monthIndex: Int) {
        selectedMonth.value = monthIndex.coerceIn(0, 11)
    }

    fun selectCategory(categoryId: Long?) {
        selectedCategoryId.value = categoryId
    }
}