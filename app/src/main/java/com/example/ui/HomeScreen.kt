package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.WidgetLivePreviewCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldContainer
import com.example.ui.theme.EvergreenMint
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceCyanContainer
import com.example.ui.theme.IceCyanLight
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightDeep
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SnowWhite
import com.example.widget.CountdownSnapshot
import com.example.widget.MilestoneItem
import com.example.widget.TargetPreset
import com.example.widget.TrackThemePreset
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: NewYearUiState,
    onSelectTargetPreset: (TargetPreset) -> Unit,
    onSelectTrackTheme: (TrackThemePreset) -> Unit,
    onPinWidgetClick: () -> Boolean,
    onRefreshWidgetsClick: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showHowTo by rememberSaveable { mutableStateOf(false) }

    val snapshot = uiState.snapshot

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NightDeep,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NightDeep,
                            NightCard,
                            NightDeep,
                        ),
                    ),
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                HeroHeader(
                    snapshot = snapshot,
                    activeWidgetCount = uiState.activeWidgetCount,
                )

                // Live Ticking Countdown Tiles
                CountdownDigitsRow(snapshot = snapshot)

                // Live Widget Preview + Pin & Refresh CTAs
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.widget_preview_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = SnowWhite,
                    )

                    WidgetLivePreviewCard(
                        snapshot = snapshot,
                        onRefreshClick = {
                            onRefreshWidgetsClick()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    context.getString(R.string.widgets_updated_snackbar),
                                )
                            }
                        },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                val launched = onPinWidgetClick()
                                scope.launch {
                                    if (launched) {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.pin_widget_requested),
                                        )
                                    } else {
                                        showHowTo = true
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.pin_widget_manual_hint),
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("pin_widget_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IceCyan,
                                contentColor = NightDeep,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddToHomeScreen,
                                contentDescription = stringResource(R.string.cd_pin_widget),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.pin_widget_button),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onRefreshWidgetsClick()
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.widgets_updated_snackbar),
                                    )
                                }
                            },
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("refresh_widgets_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NightBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = IceCyanLight,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh_widget),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Widget Customization Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = NightCard,
                    border = BorderStroke(1.dp, NightBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.section_settings_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = SnowWhite,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.target_time_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateTextMuted,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TargetPreset.entries.forEach { preset ->
                                    val selected = preset == snapshot.targetPreset
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectTargetPreset(preset) },
                                        modifier = Modifier.testTag("target_chip_${preset.id}"),
                                        label = {
                                            Text(
                                                text = preset.fullTitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ChampagneGoldContainer,
                                            selectedLabelColor = ChampagneGold,
                                            containerColor = NightCardElevated,
                                            labelColor = SnowWhite,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = NightBorder,
                                            selectedBorderColor = ChampagneGold,
                                        ),
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.style_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateTextMuted,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TrackThemePreset.entries.forEach { theme ->
                                    val selected = theme == snapshot.trackTheme
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectTrackTheme(theme) },
                                        modifier = Modifier.testTag("theme_chip_${theme.id}"),
                                        label = {
                                            Text(
                                                text = theme.label,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = IceCyanContainer,
                                            selectedLabelColor = IceCyanLight,
                                            containerColor = NightCardElevated,
                                            labelColor = SnowWhite,
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = NightBorder,
                                            selectedBorderColor = IceCyan,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                // Milestones Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = NightCard,
                    border = BorderStroke(1.dp, NightBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.section_milestones_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = SnowWhite,
                        )
                        snapshot.milestones.forEach { milestone ->
                            MilestoneRow(milestone = milestone)
                        }
                    }
                }

                // Manual Instructions Card (for launchers that don't support auto-pinning)
                Surface(
                    onClick = { showHowTo = !showHowTo },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_guide_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = NightCardElevated,
                    border = BorderStroke(1.dp, NightBorder),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = IceCyanLight,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.how_to_add_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = SnowWhite,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (showHowTo) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = null,
                                tint = SlateTextMuted,
                            )
                        }
                        AnimatedVisibility(
                            visible = showHowTo,
                            enter = expandVertically(),
                            exit = shrinkVertically(),
                        ) {
                            Text(
                                text = stringResource(R.string.pin_widget_manual_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateTextMuted,
                                modifier = Modifier.padding(top = 10.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HeroHeader(
    snapshot: CountdownSnapshot,
    activeWidgetCount: Int,
) {
    val exactPercent = String.format(Locale.US, "%.1f%%", snapshot.progress * 100.0)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.widget_title_new_year),
                style = MaterialTheme.typography.headlineSmall,
                color = SnowWhite,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = IceCyanLight,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateTextMuted,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ChampagneGoldContainer,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = exactPercent,
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = SlateTextMuted,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.active_widgets_count, activeWidgetCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateTextMuted,
                )
            }
        }
    }
}

@Composable
private fun CountdownDigitsRow(snapshot: CountdownSnapshot) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_countdown_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DigitTile(
            value = snapshot.days,
            label = stringResource(R.string.label_days),
            accent = ChampagneGold,
            modifier = Modifier.weight(1f),
        )
        DigitTile(
            value = snapshot.hours,
            label = stringResource(R.string.label_hours),
            accent = IceCyanLight,
            modifier = Modifier.weight(1f),
        )
        DigitTile(
            value = snapshot.minutes,
            label = stringResource(R.string.label_minutes),
            accent = IceCyanLight,
            modifier = Modifier.weight(1f),
        )
        DigitTile(
            value = snapshot.seconds,
            label = stringResource(R.string.label_seconds),
            accent = EvergreenMint,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DigitTile(
    value: Long,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = NightCard,
        border = BorderStroke(1.dp, NightBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = String.format(Locale.US, "%02d", value),
                style = MaterialTheme.typography.displaySmall,
                color = accent,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateTextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MilestoneRow(milestone: MilestoneItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (milestone.reached) {
                    IceCyanContainer.copy(alpha = 0.35f)
                } else {
                    NightCardElevated.copy(alpha = 0.6f)
                },
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (milestone.reached) {
                Icons.Rounded.CheckCircle
            } else {
                Icons.Rounded.RadioButtonUnchecked
            },
            contentDescription = null,
            tint = if (milestone.reached) EvergreenMint else SlateTextMuted,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = milestone.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (milestone.reached) FontWeight.SemiBold else FontWeight.Normal,
                color = if (milestone.reached) SnowWhite else SlateTextMuted,
            )
            Text(
                text = milestone.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateTextMuted,
            )
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    if (milestone.reached) ChampagneGoldContainer else NightCard,
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = "${milestone.thresholdPercent}%",
                style = MaterialTheme.typography.labelMedium,
                color = if (milestone.reached) ChampagneGold else SlateTextMuted,
            )
        }
    }
}
