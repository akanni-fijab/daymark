package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CountdownDisplay
import com.example.model.WidgetPreviewSize

/**
 * Interactive Material You preview of the Daymark home screen widget across resizable buckets.
 */
@Composable
fun WidgetPreviewCard(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
    previewSize: WidgetPreviewSize,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val containerColor = if (display.isToday) {
        colors.primaryContainer
    } else {
        colors.surfaceContainerHigh
    }
    val gradientAccent = if (display.isToday) {
        colors.primary.copy(alpha = 0.14f)
    } else if (display.isPast) {
        colors.tertiary.copy(alpha = 0.08f)
    } else {
        colors.primary.copy(alpha = 0.09f)
    }

    val shape = RoundedCornerShape(26.dp)
    val sizeModifier = when (previewSize) {
        WidgetPreviewSize.COMPACT_2X1 -> Modifier
            .fillMaxWidth(0.76f)
            .height(84.dp)

        WidgetPreviewSize.SQUARE_2X2 -> Modifier
            .size(176.dp)

        WidgetPreviewSize.WIDE_4X2 -> Modifier
            .fillMaxWidth()
            .height(144.dp)
    }

    val cardContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(containerColor, containerColor),
                    ),
                )
                .background(
                    Brush.radialGradient(
                        colors = listOf(gradientAccent, containerColor.copy(alpha = 0f)),
                    ),
                ),
        ) {
            AnimatedContent(
                targetState = Triple(previewSize, display.primaryText, display.unitText),
                transitionSpec = {
                    fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                        fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                },
                label = "widget_preview_transition",
            ) { (size, _, _) ->
                when (size) {
                    WidgetPreviewSize.COMPACT_2X1 -> CompactWidgetPreview(
                        display = display,
                        hasCustomLabel = hasCustomLabel,
                    )

                    WidgetPreviewSize.SQUARE_2X2 -> SquareWidgetPreview(
                        display = display,
                        hasCustomLabel = hasCustomLabel,
                    )

                    WidgetPreviewSize.WIDE_4X2 -> WideWidgetPreview(
                        display = display,
                        hasCustomLabel = hasCustomLabel,
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = sizeModifier,
                shape = shape,
                color = containerColor,
                tonalElevation = 4.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.outlineVariant.copy(alpha = 0.55f),
                ),
                content = cardContent,
            )
        } else {
            Surface(
                modifier = sizeModifier,
                shape = shape,
                color = containerColor,
                tonalElevation = 4.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.outlineVariant.copy(alpha = 0.55f),
                ),
                content = cardContent,
            )
        }
    }
}

@Composable
private fun CompactWidgetPreview(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val primaryColor = if (display.isToday) colors.onPrimaryContainer else colors.onSurface
    val accentColor = if (display.isPast) colors.tertiary else colors.primary
    val secondaryColor = if (display.isToday) {
        colors.onPrimaryContainer.copy(alpha = 0.78f)
    } else {
        colors.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = display.primaryText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (display.primaryText.length > 4) 22.sp else 28.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = primaryColor,
                maxLines = 1,
            )
            if (!display.isToday) {
                Text(
                    text = display.unitText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = display.subtitleText,
                style = MaterialTheme.typography.titleMedium,
                color = primaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (hasCustomLabel) {
                Text(
                    text = display.formattedShortDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SquareWidgetPreview(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val primaryColor = if (display.isToday) colors.onPrimaryContainer else colors.onSurface
    val accentColor = if (display.isPast) colors.tertiary else colors.primary
    val secondaryColor = if (display.isToday) {
        colors.onPrimaryContainer.copy(alpha = 0.75f)
    } else {
        colors.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = if (hasCustomLabel) display.formattedShortDate.uppercase() else "COUNTDOWN",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            ),
            color = secondaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Column {
            Text(
                text = display.primaryText,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = when {
                        display.primaryText.length >= 6 -> 30.sp
                        display.primaryText.length >= 4 -> 38.sp
                        else -> 48.sp
                    },
                ),
                color = primaryColor,
                maxLines = 1,
            )
            Text(
                text = display.unitText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
            )
        }

        Text(
            text = display.subtitleText,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = primaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WideWidgetPreview(
    display: CountdownDisplay,
    hasCustomLabel: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val badgeBg = when {
        display.isToday -> colors.primary
        display.isPast -> colors.tertiaryContainer
        else -> colors.primaryContainer
    }
    val badgeFg = when {
        display.isToday -> colors.onPrimary
        display.isPast -> colors.onTertiaryContainer
        else -> colors.onPrimaryContainer
    }
    val titleColor = if (display.isToday) colors.onPrimaryContainer else colors.onSurface
    val subColor = if (display.isToday) {
        colors.onPrimaryContainer.copy(alpha = 0.78f)
    } else {
        colors.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(114.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = display.primaryText,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = when {
                        display.primaryText.length >= 6 -> 24.sp
                        display.primaryText.length >= 4 -> 32.sp
                        else -> 42.sp
                    },
                ),
                color = badgeFg,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                text = display.unitText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = badgeFg.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }

        Spacer(modifier = Modifier.width(18.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = when {
                    display.isToday -> "TODAY"
                    display.isPast -> "PAST MILESTONE"
                    else -> "COUNTDOWN"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.9.sp,
                ),
                color = subColor,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = display.subtitleText,
                style = MaterialTheme.typography.titleLarge,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (hasCustomLabel) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = display.formattedFullDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
