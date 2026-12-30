package com.example.needmoney.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.*
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.needmoney.data.dao.AppDatabaseDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.util.Calendar
import java.util.Locale

class NeedMoneyWidget : GlanceAppWidget() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun appDatabaseDao(): AppDatabaseDao
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        )
        val dao = entryPoint.appDatabaseDao()

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfMonth = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfMonth = calendar.timeInMillis

        val totalSpent = dao.getTotalSpentForMonthSync(startOfMonth, endOfMonth) ?: 0.0
        val categoryTotals = dao.getCategoryTotalsForMonthSync(startOfMonth, endOfMonth)

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.background)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Spent this month",
                        style = TextStyle(color = GlanceTheme.colors.onBackground)
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Text(
                        text = "$${String.format(Locale.getDefault(), "%.2f", totalSpent)}",
                        style = TextStyle(
                            color = GlanceTheme.colors.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(16.dp))

                    if (categoryTotals.isNotEmpty() && totalSpent > 0) {
                        categoryTotals.take(3).forEach { cat ->
                            Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = GlanceModifier.size(12.dp).background(androidx.glance.unit.ColorProvider(Color(cat.categoryColor)))
                                ) {}
                                Spacer(modifier = GlanceModifier.width(8.dp))
                                Text(
                                    text = cat.categoryName,
                                    style = TextStyle(color = GlanceTheme.colors.onBackground),
                                    modifier = GlanceModifier.defaultWeight()
                                )
                                Text(
                                    text = "$${String.format(Locale.getDefault(), "%.0f", cat.totalAmount)}",
                                    style = TextStyle(color = GlanceTheme.colors.onBackground, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No expenses yet",
                            style = TextStyle(color = GlanceTheme.colors.onBackground)
                        )
                    }
                }
            }
        }
    }
}

class NeedMoneyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NeedMoneyWidget()
}
