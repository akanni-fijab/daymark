package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.data.CountdownRepository
import com.example.model.CountdownCalculator
import com.example.model.CountdownDisplay
import com.example.model.PastDateBehavior
import com.example.ui.theme.DaymarkDarkColorScheme
import com.example.ui.theme.DaymarkLightColorScheme

private val DaymarkGlanceFallbackColors = ColorProviders(
    light = DaymarkLightColorScheme,
    dark = DaymarkDarkColorScheme,
)

class DaymarkWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            SIZE_COMPACT_2X1,
            SIZE_SQUARE_2X2,
            SIZE_WIDE_4X2,
            SIZE_LARGE_4X3,
        ),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val repository = CountdownRepository(context)
        val repoConfig = repository.getWidgetConfig(appWidgetId)
        val currentEpochDay = CountdownCalculator.todayEpochDay()

        val configureIntent = Intent(context, WidgetConfigActivity::class.java).apply {
            action = "com.example.ACTION_CONFIGURE_WIDGET_$appWidgetId"
            data = Uri.parse("daymark://widget/$appWidgetId")
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val configureAction = actionStartActivity(configureIntent)

        provideContent {
            val prefs = currentState<Preferences>()
            val targetDay = prefs[KEY_TARGET_EPOCH_DAY] ?: repoConfig?.targetEpochDay
            val label = prefs[KEY_LABEL] ?: repoConfig?.label.orEmpty()
            val pastBehavior = PastDateBehavior.fromStored(
                prefs[KEY_PAST_BEHAVIOR] ?: repoConfig?.pastBehavior?.name,
            )
            // Read KEY_LAST_SYNC_DAY so midnight updates trigger recomposition
            val syncedDay = prefs[KEY_LAST_SYNC_DAY]
            val effectiveToday = maxOf(currentEpochDay, syncedDay ?: currentEpochDay)

            val display = targetDay?.let { day ->
                CountdownCalculator.calculateDisplay(
                    targetEpochDay = day,
                    label = label,
                    pastBehavior = pastBehavior,
                    todayEpochDay = effectiveToday,
                )
            }

            DaymarkGlanceTheme {
                WidgetRoot(
                    display = display,
                    hasCustomLabel = label.trim().isNotEmpty(),
                    onTap = configureAction,
                )
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, "Tap to configure Daymark")
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    companion object {
        val KEY_TARGET_EPOCH_DAY = longPreferencesKey("target_epoch_day")
        val KEY_LABEL = stringPreferencesKey("event_label")
        val KEY_PAST_BEHAVIOR = stringPreferencesKey("past_behavior")
        val KEY_LAST_SYNC_DAY = longPreferencesKey("last_sync_day")

        private val SIZE_COMPACT_2X1 = DpSize(110.dp, 56.dp)
        private val SIZE_SQUARE_2X2 = DpSize(110.dp, 110.dp)
        private val SIZE_WIDE_4X2 = DpSize(240.dp, 110.dp)
        private val SIZE_LARGE_4X3 = DpSize(240.dp, 210.dp)
    }
}

@Composable
private fun DaymarkGlanceTheme(content: @Composable () -> Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        GlanceTheme(content = content)
    } else {
        GlanceTheme(colors = DaymarkGlanceFallbackColors, content = content)
    }
}

@Composable
private fun WidgetRoot(
    display: CountdownDisplay?,
    hasCustomLabel: Boolean,
    onTap: Action,
) {
    val size = LocalSize.current
    val backgroundColor = when {
        display == null -> GlanceTheme.colors.widgetBackground
        display.isToday -> GlanceTheme.colors.primaryContainer
        display.isPast -> GlanceTheme.colors.widgetBackground
        else -> GlanceTheme.colors.widgetBackground
    }

    val roundedModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        GlanceModifier.cornerRadius(android.R.dimen.system_app_widget_background_radius)
    } else {
        GlanceModifier.cornerRadius(24.dp)
    }

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .then(roundedModifier)
            .background(backgroundColor)
            .clickable(onTap),
        contentAlignment = Alignment.Center,
    ) {
        if (display == null) {
            UnconfiguredContent(size = size)
        } else {
            when {
                size.height < 96.dp -> CompactWideLayout(
                    display = display,
                    hasCustomLabel = hasCustomLabel,
                )

                size.width >= 220.dp && size.height >= 190.dp -> LargeStatementLayout(
                    display = display,
                    hasCustomLabel = hasCustomLabel,
                )

                size.width >= 220.dp -> MediumWideLayout(
                    display = display,
                    hasCustomLabel = hasCustomLabel,
                )

                else -> SquareCardLayout(
                    display = display,
                    hasCustomLabel = hasCustomLabel,
                )
            }
        }
    }
}

@Composable
private fun UnconfiguredContent(size: DpSize) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(if (size.height < 96.dp) 12.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Daymark",
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = if (size.height < 96.dp) 14.sp else 16.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = "Tap to set date",
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
        )
    }
}

/**
 * 2x1 compact horizontal layout: crisp count pill on the left, event name & date on the right.
 */
@Composable
private fun CompactWideLayout(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val primaryColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurface
    }
    val accentColor = when {
        display.isToday -> GlanceTheme.colors.primary
        display.isPast -> GlanceTheme.colors.tertiary
        else -> GlanceTheme.colors.primary
    }
    val subtitleColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurfaceVariant
    }

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = display.primaryText,
                style = TextStyle(
                    color = primaryColor,
                    fontSize = if (display.primaryText.length > 4) 20.sp else 26.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (!display.isToday) {
                Text(
                    text = display.unitText,
                    style = TextStyle(
                        color = accentColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = GlanceModifier.width(12.dp))

        Column(
            modifier = GlanceModifier.defaultWeight(),
            horizontalAlignment = Alignment.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = display.subtitleText,
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            if (hasCustomLabel) {
                Spacer(modifier = GlanceModifier.height(1.dp))
                Text(
                    text = display.formattedShortDate,
                    style = TextStyle(
                        color = subtitleColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * 2x2 default square layout: subtle date header, giant centered day figure, and clean event footer.
 */
@Composable
private fun SquareCardLayout(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val primaryColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurface
    }
    val accentColor = when {
        display.isToday -> GlanceTheme.colors.primary
        display.isPast -> GlanceTheme.colors.tertiary
        else -> GlanceTheme.colors.primary
    }
    val secondaryColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurfaceVariant
    }

    val numberSize = when {
        display.primaryText.length >= 6 -> 26.sp
        display.primaryText.length >= 4 -> 34.sp
        else -> 44.sp
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = if (hasCustomLabel) display.formattedShortDate.uppercase() else "COUNTDOWN",
            style = TextStyle(
                color = secondaryColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )

        Spacer(modifier = GlanceModifier.defaultWeight())

        Text(
            text = display.primaryText,
            style = TextStyle(
                color = primaryColor,
                fontSize = numberSize,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )

        Text(
            text = display.unitText,
            style = TextStyle(
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )

        Spacer(modifier = GlanceModifier.defaultWeight())

        Text(
            text = display.subtitleText,
            style = TextStyle(
                color = primaryColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )
    }
}

/**
 * 4x2 wide layout: elevated tonal count badge on the left, bold event title & full date on the right.
 */
@Composable
private fun MediumWideLayout(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val badgeBg = when {
        display.isToday -> GlanceTheme.colors.primary
        display.isPast -> GlanceTheme.colors.tertiaryContainer
        else -> GlanceTheme.colors.primaryContainer
    }
    val badgeFg = when {
        display.isToday -> GlanceTheme.colors.onPrimary
        display.isPast -> GlanceTheme.colors.onTertiaryContainer
        else -> GlanceTheme.colors.onPrimaryContainer
    }
    val titleColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurface
    }
    val subColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurfaceVariant
    }

    val badgeTextSize = when {
        display.primaryText.length >= 6 -> 24.sp
        display.primaryText.length >= 4 -> 32.sp
        else -> 40.sp
    }

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxHeight()
                .width(108.dp)
                .cornerRadius(18.dp)
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = display.primaryText,
                style = TextStyle(
                    color = badgeFg,
                    fontSize = badgeTextSize,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
            Text(
                text = display.unitText,
                style = TextStyle(
                    color = badgeFg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
        }

        Spacer(modifier = GlanceModifier.width(16.dp))

        Column(
            modifier = GlanceModifier.defaultWeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = if (display.isToday) "TODAY" else if (display.isPast) "PAST MILESTONE" else "COUNTDOWN",
                style = TextStyle(
                    color = subColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = display.subtitleText,
                style = TextStyle(
                    color = titleColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 2,
            )
            if (hasCustomLabel) {
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = display.formattedFullDate,
                    style = TextStyle(
                        color = subColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * 4x3 / 4x4 large statement layout with spacious editorial rhythm.
 */
@Composable
private fun LargeStatementLayout(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val primaryColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurface
    }
    val accentColor = when {
        display.isToday -> GlanceTheme.colors.primary
        display.isPast -> GlanceTheme.colors.tertiary
        else -> GlanceTheme.colors.primary
    }
    val subColor = if (display.isToday) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onSurfaceVariant
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            modifier = GlanceModifier
                .cornerRadius(12.dp)
                .background(
                    if (display.isToday) GlanceTheme.colors.primary else GlanceTheme.colors.secondaryContainer,
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = display.formattedFullDate,
                style = TextStyle(
                    color = if (display.isToday) GlanceTheme.colors.onPrimary else GlanceTheme.colors.onSecondaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }

        Spacer(modifier = GlanceModifier.defaultWeight())

        Text(
            text = display.primaryText,
            style = TextStyle(
                color = primaryColor,
                fontSize = if (display.primaryText.length >= 6) 44.sp else 60.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )

        Text(
            text = display.unitText.uppercase(),
            style = TextStyle(
                color = accentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )

        Spacer(modifier = GlanceModifier.defaultWeight())

        Text(
            text = if (hasCustomLabel) display.subtitleText else "Target Date",
            style = TextStyle(
                color = primaryColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 2,
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = "Tap to edit date",
            style = TextStyle(
                color = subColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
            ),
            maxLines = 1,
        )
    }
}
