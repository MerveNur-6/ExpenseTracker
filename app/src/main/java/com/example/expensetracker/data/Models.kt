package com.example.expensetracker.data

import java.time.LocalDate
import java.util.UUID

enum class Category { Food, Transport, Shopping, Bills, Entertainment, Health, Other }

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val category: Category = Category.Food,   // default for now
    val date: LocalDate = LocalDate.now(),
    val notes: String = ""
)
