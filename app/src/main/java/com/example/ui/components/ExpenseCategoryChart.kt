package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ExpenseEntity

@Composable
fun ExpenseCategoryChart(
    expenses: List<ExpenseEntity>
) {
    val expenseList = expenses.filter { !it.isIncome }
    val totalExpense = expenseList.sumOf { it.amount }

    // Group by category
    val categoryTotals = expenseList
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val categoryColors = listOf(
        Color(0xFF0B6653), // Emerald
        Color(0xFFE37400), // Saffron
        Color(0xFF2B80FF), // Blue
        Color(0xFF9C27B0), // Purple
        Color(0xFFE91E63), // Pink
        Color(0xFF009688), // Teal
        Color(0xFFFF9800), // Orange
        Color(0xFF795548)  // Brown
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Category Breakdown",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Total Spent: ₹${"%.2f".format(totalExpense)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (totalExpense <= 0) {
                Text(
                    text = "No expenses recorded yet. Add your first expense below!",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                // Stacked Bar Chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    var colorIdx = 0
                    categoryTotals.forEach { (cat, amount) ->
                        val fraction = (amount / totalExpense).toFloat().coerceIn(0.01f, 1f)
                        val color = categoryColors[colorIdx % categoryColors.size]
                        Box(
                            modifier = Modifier
                                .weight(fraction)
                                .height(14.dp)
                                .background(color)
                        )
                        colorIdx++
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Legend List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    var colorIdx = 0
                    categoryTotals.entries.take(5).forEach { (cat, amount) ->
                        val pct = ((amount / totalExpense) * 100).toInt()
                        val color = categoryColors[colorIdx % categoryColors.size]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
                                )
                            }
                            Text(
                                text = "₹${"%.0f".format(amount)} ($pct%)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                        colorIdx++
                    }
                }
            }
        }
    }
}
