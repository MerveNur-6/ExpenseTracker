package com.example.expensetracker.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ExpenseRepository {
    private val _items = MutableStateFlow<List<Expense>>(emptyList())
    val items = _items.asStateFlow()

    fun add(e: Expense) { _items.value = _items.value + e }
    fun delete(id: String) { _items.value = _items.value.filterNot { it.id == id } }
}

