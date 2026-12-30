package com.example.pennywise.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.pennywise.data.entity.TransactionType
import com.example.pennywise.util.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val transactions by viewModel.allTransactions.collectAsState()

    // Group transactions by Date string (e.g. "Oct 24, 2026")
    val groupedTransactions = remember(transactions) {
        val format = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        transactions.groupBy { format.format(Date(it.transaction.timestamp)) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("History") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            groupedTransactions.forEach { (date, dailyTransactions) ->
                item {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                items(dailyTransactions) { txWithDetails ->
                    var expanded by remember { mutableStateOf(false) }
                    val tx = txWithDetails.transaction
                    val cat = txWithDetails.category
                    val acc = txWithDetails.account

                    val isExpense = tx.type == TransactionType.EXPENSE
                    val amountPrefix = if (isExpense) "-" else "+"
                    val amountColor = if (isExpense) MaterialTheme.colorScheme.error else Color(0xFF4CAF50)

                    Column(modifier = Modifier.clickable { expanded = !expanded }) {
                        ListItem(
                            headlineContent = { Text(cat.name) },
                            supportingContent = { Text(acc.name) },
                            trailingContent = {
                                Text(
                                    "$amountPrefix${CurrencyUtils.format(tx.amount)}",
                                    color = amountColor,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color(cat.color), CircleShape)
                                )
                            }
                        )

                        if (expanded && tx.note.isNotBlank()) {
                            Text(
                                text = "Note: ${tx.note}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 72.dp, end = 16.dp, bottom = 12.dp)
                            )
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}