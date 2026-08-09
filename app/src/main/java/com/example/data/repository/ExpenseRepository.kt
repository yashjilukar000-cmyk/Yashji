package com.example.data.repository

import com.example.data.db.ExpenseDao
import com.example.data.db.ExpenseEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {

    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()

    suspend fun addExpense(
        title: String,
        amount: Double,
        category: String,
        isIncome: Boolean = false,
        isKhata: Boolean = false,
        khataType: String = "",
        contactName: String = ""
    ) {
        val entity = ExpenseEntity(
            title = title,
            amount = amount,
            category = category,
            isIncome = isIncome,
            isKhata = isKhata,
            khataType = khataType,
            contactName = contactName,
            timestamp = System.currentTimeMillis()
        )
        expenseDao.insertExpense(entity)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun clearAll() {
        expenseDao.deleteAll()
    }
}
