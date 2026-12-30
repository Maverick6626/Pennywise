package com.example.needmoney.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.needmoney.data.entity.TransactionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToCategories: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val totalSpent by viewModel.totalSpent.collectAsState()
    val transactions by viewModel.recentTransactions.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NeedMoney") },
                actions = {
                    IconButton(onClick = onNavigateToCategories) {
                        Icon(Icons.Default.List, contentDescription = "Categories")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAddTransaction) {
                Icon(Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Spent this month", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "$${String.format(Locale.getDefault(), "%.2f", totalSpent ?: 0.0)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                "Recent Transactions",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(transactions) { txWithCat ->
                    val tx = txWithCat.transaction
                    val cat = txWithCat.category
                    val isExpense = tx.type == TransactionType.EXPENSE
                    val amountPrefix = if (isExpense) "-" else "+"
                    val amountColor = if (isExpense) MaterialTheme.colorScheme.error else Color(0xFF4CAF50)

                    ListItem(
                        headlineContent = { Text(cat.name) },
                        supportingContent = { 
                            if (tx.note.isNotBlank()) Text(tx.note) 
                        },
                        trailingContent = {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "$amountPrefix$${String.format(Locale.getDefault(), "%.2f", tx.amount)}",
                                    color = amountColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(tx.timestamp)),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(cat.color), CircleShape)
                            )
                        }
                    )
                    Divider()
                }
            }
        }
    }
}