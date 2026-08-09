package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val isIncome: Boolean = false,
    val isKhata: Boolean = false,
    val khataType: String = "", // "GIVE" or "TAKE"
    val contactName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
