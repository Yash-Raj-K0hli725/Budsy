package com.cranoxz.budsy.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.unit.ColorProvider
import com.cranoxz.budsy.R

class TranscriptionWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val launchIntent = Intent(context, TranscriptionActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        provideContent {
            GlanceTheme {
                WidgetContent(launchIntent)
            }
        }
    }
}

@Composable
private fun WidgetContent(launchActivity: Intent) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(24.dp)
            .background(GlanceTheme.colors.primaryContainer)
            .padding(16.dp)
            .clickable(actionStartActivity(launchActivity)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            provider = ImageProvider(R.drawable.waveform),
            contentDescription = "record task",
            colorFilter = ColorFilter.tint(ColorProvider(Color.White))
        )
    }
}