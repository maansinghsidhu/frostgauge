package com.northfield.frostgauge.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.frostgauge.MainActivity
import com.northfield.frostgauge.R
import com.northfield.frostgauge.data.SettingsRepository
import com.northfield.frostgauge.domain.PtEngine
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.domain.UnitSystem
import java.util.Locale

private val StepDeltaKey = ActionParameters.Key<Double>("step_delta_psig")

class StepPressureAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val delta = parameters[StepDeltaKey] ?: 0.0
        SettingsRepository(context).stepWidgetPressure(delta)
        FrostGaugeWidget().update(context, glanceId)
    }
}

class FrostGaugeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val settings = SettingsRepository(context).getSnapshot()
        val spec = RefrigerantCatalog.findById(settings.pinnedWidgetRefrigerantId)
        val pressurePsig = settings.widgetPressurePsig
        val bubbleF = PtEngine.saturationTempF(spec.bubbleCurve, pressurePsig, settings.elevationFt)
        val dewF = PtEngine.saturationTempF(spec.dewCurve, pressurePsig, settings.elevationFt)

        provideContent {
            WidgetContent(
                context = context,
                code = spec.code,
                safetyLabel = spec.safetyClass.label,
                pressurePsig = pressurePsig,
                bubbleF = bubbleF,
                dewF = dewF,
                unitSystem = settings.unitSystem,
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            val manager = GlanceAppWidgetManager(context)
            val ids = manager.getGlanceIds(FrostGaugeWidget::class.java)
            ids.forEach { glanceId ->
                FrostGaugeWidget().update(context, glanceId)
            }
        }
    }
}

@Composable
private fun WidgetContent(
    context: Context,
    code: String,
    safetyLabel: String,
    pressurePsig: Double,
    bubbleF: Double,
    dewF: Double,
    unitSystem: UnitSystem,
) {
    val bgDark = ColorProvider(Color(0xFF0A1018))
    val cardBg = ColorProvider(Color(0xFF152130))
    val cyan = ColorProvider(Color(0xFF00D8EC))
    val coral = ColorProvider(Color(0xFFFF6B6B))
    val textPrimary = ColorProvider(Color(0xFFE8F0F8))
    val textMuted = ColorProvider(Color(0xFF9BB1C7))

    val pressureText =
        if (unitSystem == UnitSystem.METRIC) {
            String.format(Locale.US, "%.2f bar", PtEngine.psigToBarGauge(pressurePsig))
        } else {
            String.format(Locale.US, "%.0f PSIG", pressurePsig)
        }
    val bubbleText =
        if (unitSystem == UnitSystem.METRIC) {
            String.format(Locale.US, "%.1f°C", PtEngine.fahrenheitToCelsius(bubbleF))
        } else {
            String.format(Locale.US, "%.1f°F", bubbleF)
        }
    val dewText =
        if (unitSystem == UnitSystem.METRIC) {
            String.format(Locale.US, "%.1f°C", PtEngine.fahrenheitToCelsius(dewF))
        } else {
            String.format(Locale.US, "%.1f°F", dewF)
        }

    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(bgDark)
                .padding(12.dp)
                .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = "$code · $safetyLabel",
                style = TextStyle(color = cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = pressureText,
                style = TextStyle(color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = "${context.getString(R.string.widget_bubble)}: $bubbleText",
                style = TextStyle(color = coral, fontSize = 13.sp, fontWeight = FontWeight.Medium),
            )
            Spacer(modifier = GlanceModifier.width(12.dp))
            Text(
                text = "${context.getString(R.string.widget_dew)}: $dewText",
                style = TextStyle(color = textMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium),
            )
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        WidgetStepRow(context = context, cardBg = cardBg, textPrimary = textPrimary, cyan = cyan)
    }
}

@Composable
private fun WidgetStepRow(
    context: Context,
    cardBg: ColorProvider,
    textPrimary: ColorProvider,
    cyan: ColorProvider,
) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = context.getString(R.string.widget_step_down),
            modifier =
                GlanceModifier
                    .background(cardBg)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(
                        actionRunCallback<StepPressureAction>(
                            actionParametersOf(StepDeltaKey to -5.0),
                        ),
                    ),
            style = TextStyle(color = textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold),
        )
        Spacer(modifier = GlanceModifier.width(8.dp))
        Text(
            text = context.getString(R.string.widget_step_up),
            modifier =
                GlanceModifier
                    .background(cardBg)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(
                        actionRunCallback<StepPressureAction>(
                            actionParametersOf(StepDeltaKey to 5.0),
                        ),
                    ),
            style = TextStyle(color = cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold),
        )
    }
}

class FrostGaugeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FrostGaugeWidget()
}
