package com.example.pennywise.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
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
import com.example.pennywise.MainActivity
import com.example.pennywise.data.dao.AppDatabaseDao
import com.example.pennywise.util.CurrencyUtils
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class PennywiseWidget : GlanceAppWidget() {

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
            createPillBarBitmap(
                segments = categoryTotals.map { (it.totalAmount / totalSpent).toFloat() to it.categoryColor }
            )
        } else {
            null
        }

        val pillBackground = ColorProvider(
            day = Color(0xFFFFFFFF),
            night = Color(0xFF0A0A0C)
        )
        val primaryTextColor = ColorProvider(
            day = Color(0xFF111111),
            night = Color(0xFFFFFFFF)
        )
        val emptyBarColor = ColorProvider(
            day = Color(0xFFE5E5EA),
            night = Color(0xFF2C2C2E)
        )

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(48.dp)
                    .background(pillBackground)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = CurrencyUtils.format(totalSpent),
                    maxLines = 1,
                    style = TextStyle(
                        color = primaryTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                if (barBitmap != null) {
                    Image(
                        provider = ImageProvider(barBitmap),
                        contentDescription = "Spending breakdown",
                        contentScale = ContentScale.FillBounds,
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(16.dp)
                    )
                } else {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .cornerRadius(8.dp)
                            .background(emptyBarColor)
                    ) {}
                }
            }
        }
    }

    private fun createPillBarBitmap(
        segments: List<Pair<Float, Int>>,
        widthPx: Int = 600,
        heightPx: Int = 36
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

        val validSegments = segments.filter { it.first > 0f }
        validSegments.forEachIndexed { index, (fraction, colorInt) ->
            val segWidth = (fraction * widthPx).coerceAtLeast(8f)
            paint.color = colorInt
            val right = if (index == validSegments.lastIndex) widthPx.toFloat() else (currentX + segWidth)
            canvas.drawRect(currentX, 0f, right, heightPx.toFloat(), paint)
            currentX += segWidth
        }

        return bitmap
    }
}

class PennywiseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PennywiseWidget()
}