package com.example.needmoney.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.needmoney.data.entity.CategoryWithTotal
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onNavigateBack: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val previousMonthData by viewModel.previousMonthData.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Previous Month Stats") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (previousMonthData.isEmpty()) {
                Text("No data for previous month")
            } else {
                val maxAmount = previousMonthData.maxOf { it.totalAmount }

                Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barWidth = size.width / (previousMonthData.size * 2)
                        val maxHeight = size.height

                        previousMonthData.forEachIndexed { index, data ->
                            val barHeight = (data.totalAmount / maxAmount * maxHeight).toFloat()
                            val x = index * barWidth * 2 + barWidth / 2
                            val y = maxHeight - barHeight

                            drawRoundRect(
                                color = Color(data.categoryColor),
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                LazyColumn {
                    items(previousMonthData) { data ->
                        ListItem(
                            headlineContent = { Text(data.categoryName) },
                            trailingContent = {
                                Text("$${String.format(Locale.getDefault(), "%.2f", data.totalAmount)}")
                            }
                        )
                    }
                }
            }
        }
    }
}