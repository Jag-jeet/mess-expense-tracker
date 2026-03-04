package com.example.messexpensetracker

import android.os.Bundle
import java.util.Calendar
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val dataStore = BudgetDataStore(this)
        val database = DatabaseProvider.getDatabase(this)
        val expenseDao = database.expenseDao()

        super.onCreate(savedInstanceState)

        setContent {

            MessExpenseTrackerTheme {

                val navController = rememberNavController()
                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route

                var expenses by remember { mutableStateOf(listOf<Expense>()) }
                var remaining by remember { mutableStateOf(0) }

                // Load expenses
                LaunchedEffect(Unit) {
                    expenseDao.getAllExpenses().collect {
                        expenses = it
                    }
                }

                // Load remaining balance
                LaunchedEffect(Unit) {
                    dataStore.remainingFlow.collect {
                        remaining = it
                    }
                }

                Scaffold(

                    topBar = {
                        TopAppBar(
                            title = { Text("Mess Expense Tracker") }
                        )
                    },

                    floatingActionButton = {

                        if (currentRoute == "home") {

                            FloatingActionButton(
                                onClick = { navController.navigate("addExpense") }
                            ) {
                                Text("+")
                            }
                        }
                    },

                    bottomBar = {

                        NavigationBar {

                            NavigationBarItem(
                                selected = currentRoute == "home",
                                onClick = { navController.navigate("home") },
                                icon = { Icon(Icons.Default.Home, null) },
                                label = { Text("Home") }
                            )

                            NavigationBarItem(
                                selected = currentRoute == "stats",
                                onClick = { navController.navigate("stats") },
                                icon = { Icon(Icons.Default.BarChart, null) },
                                label = { Text("Stats") }
                            )

                            NavigationBarItem(
                                selected = currentRoute == "settings",
                                onClick = { navController.navigate("settings") },
                                icon = { Icon(Icons.Default.Settings, null) },
                                label = { Text("Settings") }
                            )
                        }
                    }

                ) { padding ->

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(padding)
                    ) {

                        composable("home") {

                            HomeScreen(
                                expenses = expenses,
                                remaining = remaining,

                                onDelete = { expense ->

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
    remaining: Int,
    onDelete: (Expense) -> Unit
) {

    val todayExpenses = expenses.filter {

        val today = Calendar.getInstance()

        val expenseCal = Calendar.getInstance()
        expenseCal.timeInMillis = it.timestamp

        today.get(Calendar.DAY_OF_YEAR) == expenseCal.get(Calendar.DAY_OF_YEAR) &&
                today.get(Calendar.YEAR) == expenseCal.get(Calendar.YEAR)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Card(
            modifier = Modifier
                .size(200.dp)
                .padding(16.dp),
            shape = CircleShape
        ) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Text("Remaining")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("₹$remaining", style = MaterialTheme.typography.headlineLarge)
                }
            }
        }

        LazyColumn {

            items(todayExpenses, key = { it.id }) { expense ->

                val dismissState = rememberSwipeToDismissBoxState(

                    confirmValueChange = {

                        if (it == SwipeToDismissBoxValue.EndToStart) {
                            onDelete(expense)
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
                                .padding(end = 24.dp),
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
                            .padding(8.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Column {

                                Text(expense.meal)
                                Text(expense.dish)
                            }

                            Text("₹${expense.price}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsScreen(expenses: List<Expense>) {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Statistics Coming Soon")
    }
}

@Composable
fun SettingsScreen() {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Settings Coming Soon")
    }
}