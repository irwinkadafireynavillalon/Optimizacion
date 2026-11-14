package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun translucentBimetallicBorder(width: Dp = 1.5.dp): BorderStroke {
    return BorderStroke(
        width = width,
        brush = Brush.linearGradient(
            colors = listOf(
                GoldPure.copy(alpha = 0.72f),
                SilverBright.copy(alpha = 0.55f),
                ElectricViolet.copy(alpha = 0.65f),
                SilverLiquid.copy(alpha = 0.55f),
                GoldPure.copy(alpha = 0.75f)
            )
        )
    )
}

@Composable
fun borderGradient(width: Dp = 1.5.dp): BorderStroke = translucentBimetallicBorder(width)

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val activeTheme = LocalKdfTheme.current
    val isPearl = activeTheme == KdfThemeId.BIMETALLIC_REAL_PEARL
    val cardBrush = if (isPearl) {
        Brush.verticalGradient(
            colors = listOf(
                WhitePure.copy(alpha = 0.92f),
                PearlTint.copy(alpha = 0.88f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                OnyxSurface.copy(alpha = 0.86f),
                DarkPurpleSurface.copy(alpha = 0.78f),
                ObsidianBlack.copy(alpha = 0.90f)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(brush = cardBrush, shape = RoundedCornerShape(18.dp))
            .border(
                border = translucentBimetallicBorder(1.5.dp),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            content()
        }
    }
}

@Composable
fun BimetallicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val buttonBrush = Brush.horizontalGradient(
        colors = if (enabled) {
            listOf(
                ObsidianBlack.copy(alpha = 0.92f),
                DeepViolet.copy(alpha = 0.88f),
                ObsidianBlack.copy(alpha = 0.92f)
            )
        } else {
            listOf(
                OnyxSurface.copy(alpha = 0.5f),
                OnyxSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .shadow(6.dp, CircleShape)
            .height(52.dp)
            .clip(CircleShape),
        color = Color.Transparent,
        border = translucentBimetallicBorder(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(buttonBrush)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldPure,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp
                ),
                color = if (enabled) AmethystLight else SilverDark
            )
        }
    }
}

@Composable
fun SkeuomorphicIconContainer(
    icon: ImageVector,
    contentDescription: String? = null,
    size: Dp = 56.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(8.dp, CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DarkPurpleSurface,
                        ObsidianBlack
                    )
                ),
                shape = CircleShape
            )
            .border(
                width = 2.dp,
                brush = Brush.sweepGradient(
                    listOf(
                        GoldPure.copy(alpha = 0.85f),
                        SilverBright.copy(alpha = 0.7f),
                        ElectricViolet.copy(alpha = 0.8f),
                        SilverBright.copy(alpha = 0.7f),
                        GoldPure.copy(alpha = 0.85f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = GoldPure,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

fun Modifier.luxuryBackground(): Modifier = this.drawBehind {
    // Deep Obsidian + Royal Purple radial glow + Gold/Silver/White subtle star filigree
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                ObsidianBlack,
                Color(0xFF0B0616),
                ObsidianBlack
            )
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                DeepViolet.copy(alpha = 0.32f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.85f, size.height * 0.15f),
            radius = size.minDimension * 0.7f
        )
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                GoldPure.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.15f, size.height * 0.8f),
            radius = size.minDimension * 0.6f
        )
    )
    val step = 44.dp.toPx()
    var row = 0
    var y = 0f
    while (y < size.height) {
        var col = 0
        var x = if (row % 2 == 0) 0f else step / 2f
        while (x < size.width) {
            val dotColor = when ((row + col) % 3) {
                0 -> GoldPure.copy(alpha = 0.12f)
                1 -> SilverBright.copy(alpha = 0.10f)
                else -> ElectricViolet.copy(alpha = 0.14f)
            }
            drawCircle(
                color = dotColor,
                radius = 1.6.dp.toPx(),
                center = Offset(x, y)
            )
            x += step
            col++
        }
        y += step
        row++
    }
}
