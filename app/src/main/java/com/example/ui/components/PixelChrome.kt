package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.roundToInt

/**
 * Beveled dark stone panel inspired by classic Pixel Dungeon dialogs and HUD chrome.
 */
@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = DungeonPanel,
    borderColor: Color = DungeonBorderLight,
    innerShadowColor: Color = DungeonVoid,
    padding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .border(2.dp, innerShadowColor, RoundedCornerShape(4.dp))
            .padding(2.dp)
            .border(1.dp, borderColor, RoundedCornerShape(2.dp))
            .padding(padding),
        content = content
    )
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    primary: Boolean = false,
    enabled: Boolean = true,
    danger: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null
) {
    val bgTop = when {
        !enabled -> DungeonPanel
        danger -> Color(0xFFB52F2F)
        primary -> TorchAmberBright
        else -> DungeonPanelElevated
    }
    val bgBot = when {
        !enabled -> DungeonSlate
        danger -> Color(0xFF7D1D1D)
        primary -> TorchAmberDeep
        else -> DungeonPanel
    }
    val textCol = when {
        !enabled -> SubtleText
        primary -> DungeonVoid
        else -> ParchmentText
    }
    val borderCol = when {
        !enabled -> DungeonBorder
        danger -> NegativeRed
        primary -> Color(0xFFFFE599)
        else -> DungeonBorderLight
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
            .border(1.5.dp, DungeonVoid, RoundedCornerShape(4.dp))
            .padding(1.5.dp)
            .border(1.dp, borderCol, RoundedCornerShape(3.dp))
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leadingContent?.invoke()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = textCol
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Draws an ImageBitmap strictly with nearest-neighbor scaling (FilterQuality.None)
 * so pixel-art sprites always stay razor-sharp.
 */
@Composable
fun PixelSpriteImage(
    bitmap: ImageBitmap,
    size: Dp,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    Canvas(modifier = modifier.size(size)) {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt()),
            alpha = alpha,
            filterQuality = FilterQuality.None
        )
    }
}

@Composable
fun PixelBar(
    value: Int,
    maxValue: Int,
    fillColor: Color,
    modifier: Modifier = Modifier,
    shieldValue: Int = 0,
    height: Dp = 10.dp,
    bgColor: Color = DungeonVoid
) {
    val ratio = (value.toFloat() / maxValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val shieldRatio = (shieldValue.toFloat() / maxValue.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(2.dp))
            .background(bgColor)
            .border(1.dp, DungeonBorder, RoundedCornerShape(2.dp))
    ) {
        val w = size.width
        val h = size.height
        // Main fill
        drawRect(
            color = fillColor,
            topLeft = Offset(1f, 1f),
            size = androidx.compose.ui.geometry.Size(((w - 2f) * ratio).coerceAtLeast(0f), (h - 2f).coerceAtLeast(0f))
        )
        // Top gloss pixel line
        drawRect(
            color = Color.White.copy(alpha = 0.25f),
            topLeft = Offset(1f, 1f),
            size = androidx.compose.ui.geometry.Size(((w - 2f) * ratio).coerceAtLeast(0f), ((h - 2f) * 0.35f).coerceAtLeast(0f))
        )
        // Shield overlay bar (cyan)
        if (shieldRatio > 0f) {
            drawRect(
                color = ShieldCyan.copy(alpha = 0.78f),
                topLeft = Offset(1f, h * 0.55f),
                size = androidx.compose.ui.geometry.Size(((w - 2f) * shieldRatio).coerceAtLeast(0f), h * 0.38f)
            )
        }
    }
}
