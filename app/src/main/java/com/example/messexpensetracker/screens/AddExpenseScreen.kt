package com.example.messexpensetracker.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddExpenseScreen(onSave: (String, Int, String) -> Unit) {

    var dish by remember { mutableStateOf("Type the dish") }
    var price by remember { mutableStateOf("Rs. ") }
    var meal by remember { mutableStateOf("Breakfast/ Lunch/ Snacks/ Dinner") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Add Expense",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = dish,
            onValueChange = { dish = it },
            label = { Text("Dish Name") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        TextField(
            value = meal,
            onValueChange = { meal = it },
            label = { Text("Meal Type") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (price.isNotEmpty()) {
                    onSave(dish, price.toInt(), meal)
                }
            }
        ) {
            Text("Save Expense")
        }

    }
}