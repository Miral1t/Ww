package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IceCyan
import com.example.ui.theme.IceCyanLight
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightTrack
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.TrackBackgroundSlate
import com.example.widget.CountdownSnapshot
import kotlin.math.sin

@Composable
fun WidgetLivePreviewCard(
    snapshot: CountdownSnapshot,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.progress.toFloat().coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "widgetPreviewProgress",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "snowAndBounce")
    val snowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowPhase",
    )
    val bobbingOffset by infiniteTransition.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 450, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "runnerBob",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_live_preview_card"),
        shape = RoundedCornerShape(20.dp),
        color = NightCard,
        border = BorderStroke(1.dp, NightBorder),
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.widget_progress_format, snapshot.percentInt),
                    style = MaterialTheme.typography.labelLarge,
                    color = SnowWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = snapshot.targetPreset.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = onRefreshClick,
                    modifier = Modifier.testTag("preview_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_widget),
                        tint = IceCyanLight,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Animated Runner Track matching widget_new_year_jager.xml
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NightTrack),
            ) {
                val trackWidthDp = maxWidth
                val runnerSlotDp = 42.dp
                val goalSlotDp = 44.dp
                val horizontalPad = 10.dp
                val travelDp = (trackWidthDp - horizontalPad * 2 - runnerSlotDp - goalSlotDp)
                    .coerceAtLeast(0.dp)
                val runnerOffsetX = horizontalPad + travelDp * animatedProgress

                // Festive stars, snow drift & milestone dashes on Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height * 0.72f
                    val startX = 24.dp.toPx()
                    val endX = size.width - 28.dp.toPx()
                    val filledEndX = startX + (endX - startX) * animatedProgress

                    drawLine(
                        color = Color(0xFF473B5E),
                        start = Offset(startX, midY),
                        end = Offset(endX, midY),
                        strokeWidth = 3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                    )

                    if (filledEndX > startX) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(IceCyan, ChampagneGold),
                                startX = startX,
                                endX = endX,
                            ),
                            start = Offset(startX, midY),
                            end = Offset(filledEndX, midY),
                            strokeWidth = 3.dp.toPx(),
                        )
                    }

                    // Gentle drifting snow particles
                    val particleCount = 12
                    for (i in 0 until particleCount) {
                        val baseX = ((i * 0.087f + snowPhase * 0.12f) % 1f) * size.width
                        val baseY = (((i * 0.23f + snowPhase) % 1f) * size.height)
                        val wobble = sin((snowPhase * 6.28f + i).toDouble()).toFloat() * 4f
                        drawCircle(
                            color = Color.White.copy(alpha = 0.22f + (i % 3) * 0.10f),
                            radius = (1.5f + (i % 3) * 0.8f).dp.toPx(),
                            center = Offset(baseX + wobble, baseY),
                        )
                    }
                }

                // Runner Emoji (flipped to face right toward the target bottle)
                Box(
                    modifier = Modifier
                        .offset(x = runnerOffsetX, y = bobbingOffset.dp)
                        .fillMaxHeight()
                        .width(runnerSlotDp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = snapshot.trackTheme.runnerEmoji,
                        fontSize = 28.sp,
                        modifier = Modifier.graphicsLayer { scaleX = -1f },
                    )
                }

                // Target Goal Emoji on the right
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = horizontalPad)
                        .fillMaxHeight()
                        .width(goalSlotDp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = snapshot.trackTheme.goalEmoji,
                        fontSize = 28.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.widget_title_new_year),
                    style = MaterialTheme.typography.titleMedium,
                    color = SnowWhite,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (snapshot.isFinished) {
                        stringResource(R.string.widget_done_timer)
                    } else {
                        stringResource(
                            R.string.widget_timer_format,
                            snapshot.days,
                            snapshot.hours,
                            snapshot.minutes,
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = IceCyanLight,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Gradient progress bar matching widget_progress_drawable.xml
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            ) {
                val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                drawRoundRect(
                    color = TrackBackgroundSlate,
                    cornerRadius = corner,
                )
                if (animatedProgress > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(IceCyan, ChampagneGold),
                        ),
                        size = Size(width = size.width * animatedProgress, height = size.height),
                        cornerRadius = corner,
                    )
                }
            }
        }
    }
}
