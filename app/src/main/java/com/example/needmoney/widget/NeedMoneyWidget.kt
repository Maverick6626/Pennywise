package com.example.needmoney.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.needmoney.MainActivity
import com.example.needmoney.data.dao.AppDatabaseDao
import com.example.needmoney.util.CurrencyUtils
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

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
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis

        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfMonth = calendar.timeInMillis

        val (totalSpent, categoryTotals) = withContext(Dispatchers.IO) {
            val spent = dao.getTotalSpentForMonthSync(startOfMonth, endOfMonth) ?: 0.0
            val cats = dao.getCategoryTotalsForMonthSync(startOfMonth, endOfMonth)
            spent to cats
        }

        val barBitmap = if (categoryTotals.isNotEmpty() && totalSpent > 0.0) {
            createProportionalBarBitmap(
                segments = categoryTotals.map { (it.totalAmount / totalSpent).toFloat() to it.categoryColor }
            )
        } else {
            null
        }

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .cornerRadius(16.dp)
                        .background(GlanceTheme.colors.widgetBackground)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = CurrencyUtils.format(totalSpent),
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    if (barBitmap != null) {
                        Image(
                            provider = ImageProvider(barBitmap),
                            contentDescription = "Spending breakdown",
                            contentScale = ContentScale.FillBounds,
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(10.dp)
                        )
                    } else {
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .cornerRadius(5.dp)
                                .background(GlanceTheme.colors.surfaceVariant)
                        ) {}
                    }
                }
            }
        }
    }

    private fun createProportionalBarBitmap(
        segments: List<Pair<Float, Int>>,
        widthPx: Int = 500,
        heightPx: Int = 20
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = heightPx / 2f

        val clipPath = Path().apply {
            addRoundRect(
                RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()),
                radius,
                radius,
                Path.Direction.CW
            )
        }
        canvas.clipPath(clipPath)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        var currentX = 0f
        val gapPx = 4f

        segments.filter { it.first > 0f }.forEachIndexed { index, (fraction, colorInt) ->
            val segWidth = (fraction * widthPx).coerceAtLeast(6f)
            paint.color = colorInt
            val right = if (index == segments.lastIndex) widthPx.toFloat() else (currentX + segWidth - gapPx)
            canvas.drawRect(currentX, 0f, right.coerceAtLeast(currentX), heightPx.toFloat(), paint)
            currentX += segWidth
        }

        return bitmap
    }
}

class NeedMoneyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NeedMoneyWidget()
}