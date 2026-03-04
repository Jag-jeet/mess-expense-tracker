package com.example.messexpensetracker.screens
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.messexpensetracker.model.Expense
@Composable
fun StatisticsScreen(expenses: List<Expense>) {

    val grouped = expenses.groupBy { it.meal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Expense Statistics",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        grouped.forEach { (meal, items) ->

            val total = items.sumOf { it.price }

            Text(
                text = "$meal : ₹$total",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}