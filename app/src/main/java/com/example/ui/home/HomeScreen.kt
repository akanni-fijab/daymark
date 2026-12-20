package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CountdownCalculator
import com.example.model.CountdownConfig
import com.example.model.WidgetPreviewSize
import com.example.ui.components.WidgetPreviewCard

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onSelectPreviewSize: (WidgetPreviewSize) -> Unit,
    onSelectCountdown: (String) -> Unit,
    onCreateNew: () -> Unit,
    onEditCountdown: (CountdownConfig) -> Unit,
    onDeleteCountdown: (CountdownConfig) -> Unit,
    onRequestPinWidget: (CountdownConfig?) -> Unit,
    onSyncWidgetsNow: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val todayFormatted = remember(uiState.todayEpochDay) {
        CountdownCalculator.formatFullDate(uiState.todayEpochDay)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateNew,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                    )
                },
                text = { Text(stringResource(R.string.home_new_countdown)) },
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.testTag("new_countdown_fab"),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 16.dp,
                    bottom = 104.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Editorial Hero Banner Card
                item(key = "hero_banner") {
                    HeroHeaderCard(
                        todayFormatted = todayFormatted,
                        onSyncNow = onSyncWidgetsNow,
                    )
                }

                // Active Widget Interactive Showcase or Empty State
                item(key = "widget_showcase") {
                    val active = uiState.activeCountdown
                    if (active != null) {
                        ActiveWidgetShowcase(
                            config = active,
                            todayEpochDay = uiState.todayEpochDay,
                            previewSize = uiState.previewSize,
                            onSelectPreviewSize = onSelectPreviewSize,
                            onEdit = { onEditCountdown(active) },
                            onPinWidget = { onRequestPinWidget(active) },
                        )
                    } else if (!uiState.isLoading) {
                        EmptyCountdownState(
                            onCreateNew = onCreateNew,
                            onPinWidget = { onRequestPinWidget(null) },
                        )
                    }
                }

                // Saved Countdowns & Placed Home Screen Widgets List
                if (uiState.countdowns.isNotEmpty()) {
                    item(key = "list_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.home_active_widgets_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = "${uiState.countdowns.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }

                    items(
                        items = uiState.countdowns,
                        key = { it.id },
                    ) { item ->
                        CountdownListCard(
                            config = item,
                            todayEpochDay = uiState.todayEpochDay,
                            isSelected = item.id == uiState.activeCountdown?.id,
                            onSelect = { onSelectCountdown(item.id) },
                            onEdit = { onEditCountdown(item) },
                            onDelete = if (!item.isPlacedWidget) {
                                { onDeleteCountdown(item) }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroHeaderCard(
    todayFormatted: String,
    onSyncNow: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_daymark_horizon_1797753641582),
                contentDescription = stringResource(R.string.home_horizon_content_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Scrim for crisp high-contrast typography in both Light and Dark mode
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.68f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.42f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.home_midnight_sync),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }

                    IconButton(
                        onClick = onSyncNow,
                        modifier = Modifier.testTag("sync_widgets_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.42f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = stringResource(R.string.home_refresh_now),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    Text(
                        text = todayFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveWidgetShowcase(
    config: CountdownConfig,
    todayEpochDay: Long,
    previewSize: WidgetPreviewSize,
    onSelectPreviewSize: (WidgetPreviewSize) -> Unit,
    onEdit: () -> Unit,
    onPinWidget: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val display = remember(config, todayEpochDay) {
        CountdownCalculator.calculateDisplay(
            targetEpochDay = config.targetEpochDay,
            label = config.label,
            pastBehavior = config.pastBehavior,
            todayEpochDay = todayEpochDay,
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_preview_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )

                SingleChoiceSegmentedButtonRow {
                    val sizes = listOf(
                        WidgetPreviewSize.COMPACT_2X1 to R.string.home_size_compact,
                        WidgetPreviewSize.SQUARE_2X2 to R.string.home_size_square,
                        WidgetPreviewSize.WIDE_4X2 to R.string.home_size_wide,
                    )
                    sizes.forEachIndexed { index, (size, labelRes) ->
                        SegmentedButton(
                            selected = previewSize == size,
                            onClick = { onSelectPreviewSize(size) },
                            shape = SegmentedButtonDefaults.itemShape(index, sizes.size),
                            modifier = Modifier.testTag("preview_size_${size.name.lowercase()}"),
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }

            // Live resizable widget preview — tap directly to edit
            WidgetPreviewCard(
                display = display,
                hasCustomLabel = config.label.trim().isNotEmpty(),
                previewSize = previewSize,
                onClick = onEdit,
                modifier = Modifier.testTag("active_widget_preview_card"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onPinWidget,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pin_widget_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.home_add_widget_cta),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("edit_active_countdown_button"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.home_edit_button))
                }
            }
        }
    }
}

@Composable
private fun EmptyCountdownState(
    onCreateNew: () -> Unit,
    onPinWidget: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }

            Text(
                text = stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface,
            )

            Text(
                text = stringResource(R.string.home_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onPinWidget,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("empty_pin_widget_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.home_add_widget_cta))
            }

            FilledTonalButton(
                onClick = onCreateNew,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("empty_create_countdown_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.home_new_countdown))
            }
        }
    }
}

@Composable
private fun CountdownListCard(
    config: CountdownConfig,
    todayEpochDay: Long,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    val display = remember(config, todayEpochDay) {
        CountdownCalculator.calculateDisplay(
            targetEpochDay = config.targetEpochDay,
            label = config.label,
            pastBehavior = config.pastBehavior,
            todayEpochDay = todayEpochDay,
        )
    }

    val badgeContainer = when {
        display.isToday -> colors.primary
        display.isPast -> colors.tertiaryContainer
        else -> colors.primaryContainer
    }
    val badgeContent = when {
        display.isToday -> colors.onPrimary
        display.isPast -> colors.onTertiaryContainer
        else -> colors.onPrimaryContainer
    }

    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("countdown_item_${config.id}"),
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) colors.surfaceContainerHigh else colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.5f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .width(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(badgeContainer)
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = display.primaryText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (display.primaryText.length >= 5) 16.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = badgeContent,
                    maxLines = 1,
                )
                if (!display.isToday) {
                    Text(
                        text = display.unitText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = badgeContent.copy(alpha = 0.9f),
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = display.subtitleText,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = display.formattedFullDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    shape = CircleShape,
                    color = if (config.isPlacedWidget) {
                        colors.secondaryContainer
                    } else {
                        colors.surfaceContainerHighest
                    },
                ) {
                    Text(
                        text = stringResource(
                            if (config.isPlacedWidget) R.string.home_widget_badge else R.string.home_saved_badge,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (config.isPlacedWidget) {
                            colors.onSecondaryContainer
                        } else {
                            colors.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_item_${config.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.home_edit_button),
                    tint = colors.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = onDelete != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_item_${config.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.home_delete_button),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
