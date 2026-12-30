package com.example.needmoney.ui.category

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.needmoney.data.entity.Category
import com.example.needmoney.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {
    val categories = repository.getAllCategories()

    fun addCategory(name: String, color: androidx.compose.ui.graphics.Color) {
        viewModelScope.launch {
            repository.insertCategory(Category(name = name, color = color.toArgb()))
        }
    }
}