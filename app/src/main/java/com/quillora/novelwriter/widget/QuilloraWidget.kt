// File: app/src/main/java/com/quillora/novelwriter/widget/QuilloraWidget.kt
// Glance home-screen widget (skeleton): brand block + Continue Writing action, plus its receiver.

package com.quillora.novelwriter.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Text
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.quillora.novelwriter.MainActivity
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.WidgetPalette

private data class WidgetTexts(
    val title: String,
    val tagline: String,
    val action: String,
)

class QuilloraWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val texts = WidgetTexts(
            title = context.getString(R.string.widget_title),
            tagline = context.getString(R.string.widget_tagline),
            action = context.getString(R.string.widget_continue),
        )
        provideContent {
            QuilloraWidgetContent(texts)
        }
    }
}

@Composable
private fun QuilloraWidgetContent(texts: WidgetTexts) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(WidgetPalette.background))
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = texts.title,
            style = TextStyle(
                color = ColorProvider(WidgetPalette.title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = texts.tagline,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(WidgetPalette.tagline),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        Spacer(modifier = GlanceModifier.defaultWeight())
        Button(
            text = texts.action,
            onClick = actionStartActivity<MainActivity>(),
            modifier = GlanceModifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = ColorProvider(WidgetPalette.buttonBackground),
                contentColor = ColorProvider(WidgetPalette.buttonContent),
            ),
        )
    }
}

class QuilloraWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuilloraWidget()
}
