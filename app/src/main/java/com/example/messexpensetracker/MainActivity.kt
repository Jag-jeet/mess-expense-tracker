package com.example.messexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.*
import kotlinx.coroutines.launch

import com.example.messexpensetracker.data.BudgetDataStore
import com.example.messexpensetracker.data.DatabaseProvider
import com.example.messexpensetracker.model.Expense
import com.example.messexpensetracker.screens.AddExpenseScreen
import com.example.messexpensetracker.screens.SettingsScreen
import com.example.messexpensetracker.screens.StatisticsScreen
import com.example.messexpensetracker.ui.theme.MessExpenseTrackerTheme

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

                LaunchedEffect(Unit) {
                    expenseDao.getAllExpenses().collect {
                        expenses = it
                    }
                }

                LaunchedEffect(Unit) {
                    dataStore.budgetFlow.collect {
                        budget = it
                    }
                }

                LaunchedEffect(Unit) {
                    dataStore.remainingFlow.collect {
                        remaining = it
                    }
                }

                Scaffold(

                    bottomBar = {

                        NavigationBar {

                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate("home") },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Home") }
                            )

                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate("stats") },
                                icon = { Icon(Icons.Default.BarChart, null) },
                                label = { Text("Stats") }
                            )

                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate("settings") },
                                icon = { Icon(Icons.Default.Settings, null) },
                                label = { Text("Settings") }
                            )
                        }
                    }

                ) { innerPadding ->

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

                        composable("stats") {
                            StatisticsScreen(expenses)
                        }

                        composable("settings") {
                            SettingsScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    expenses: List<Expense>,
    budget: Int,
    remaining: Int,
    onBudgetChange: (Int) -> Unit,
    onAddExpenseClick: () -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {

    var budgetInput by remember { mutableStateOf(budget.toString()) }

    Column(
        modifier = Modifier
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

                Text(
                    text = "Remaining: ₹$remaining",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Today's Expenses",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {

            items(expenses, key = { it.id }) { expense ->

                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = {
                        if (it == SwipeToDismissBoxValue.EndToStart) {
                            onDeleteExpense(expense)
                        }
                        true
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = "Delete",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                ) {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column {

                                Text(
                                    text = expense.meal,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = expense.dish,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = "₹${expense.price}",
                                style = MaterialTheme.typography.titleMedium
                            )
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