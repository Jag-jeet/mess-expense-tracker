package com.example.messexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

import com.example.messexpensetracker.model.Expense
import com.example.messexpensetracker.screens.AddExpenseScreen
import com.example.messexpensetracker.ui.theme.MessExpenseTrackerTheme
import com.example.messexpensetracker.data.BudgetDataStore
import com.example.messexpensetracker.data.DatabaseProvider

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val dataStore = BudgetDataStore(this)
        val database = DatabaseProvider.getDatabase(this)
        val expenseDao = database.expenseDao()

        super.onCreate(savedInstanceState)

        setContent {

            MessExpenseTrackerTheme {

                val navController = rememberNavController()

                var expenses by remember { mutableStateOf(listOf<Expense>()) }
                var budget by remember { mutableStateOf(5000) }
                var remaining by remember { mutableStateOf(5000) }

                // Load expenses from Room
                LaunchedEffect(Unit) {
                    expenseDao.getAllExpenses().collect {
                        expenses = it
                    }
                }

                // Load saved budget
                LaunchedEffect(Unit) {
                    dataStore.budgetFlow.collect {
                        budget = it
                    }
                }

                // Load remaining balance
                LaunchedEffect(Unit) {
                    dataStore.remainingFlow.collect {
                        remaining = it
                    }
                }

                Scaffold { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable("home") {

                            HomeScreen(
                                expenses = expenses,
                                budget = budget,
                                remaining = remaining,

                                onBudgetChange = {

                                    budget = it
                                    remaining = it

                                    lifecycleScope.launch {
                                        dataStore.saveBudget(it)
                                    }
                                },

                                onAddExpenseClick = {
                                    navController.navigate("addExpense")
                                },

                                onDeleteExpense = { expense ->

                                    lifecycleScope.launch {
                                        expenseDao.deleteExpense(expense)
                                    }

                                    remaining += expense.price

                                    lifecycleScope.launch {
                                        dataStore.updateRemaining(remaining)
                                    }
                                }
                            )
                        }

                        composable("addExpense") {

                            AddExpenseScreen(

                                onSave = { dish, price, meal ->

                                    val newExpense = Expense(
                                        meal = meal,
                                        dish = dish,
                                        price = price,
                                        timestamp = System.currentTimeMillis()
                                    )

                                    lifecycleScope.launch {
                                        expenseDao.insertExpense(newExpense)
                                    }

                                    remaining -= price

                                    lifecycleScope.launch {
                                        dataStore.updateRemaining(remaining)
                                    }

                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    expenses: List<Expense>,
    budget: Int,
    remaining: Int,
    onBudgetChange: (Int) -> Unit,
    onAddExpenseClick: () -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {

    var budgetInput by remember { mutableStateOf(budget.toString()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Mess Expense Tracker",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text("Monthly Budget")

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = budgetInput,
                    onValueChange = {
                        budgetInput = it

                        if (it.isNotEmpty()) {
                            onBudgetChange(it.toInt())
                        }
                    },
                    label = { Text("Enter Budget") }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Remaining: ₹$remaining")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Today's Expenses",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {

            items(expenses) { expense ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Column {
                            Text(expense.meal)
                            Text(expense.dish)
                        }

                        Row {

                            Text("₹${expense.price}")

                            Spacer(modifier = Modifier.width(10.dp))

                            TextButton(
                                onClick = { onDeleteExpense(expense) }
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAddExpenseClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Expense")
        }
    }
}