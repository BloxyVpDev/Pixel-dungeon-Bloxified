package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.DungeonLevel
import com.example.game.model.HeroClass
import com.example.game.model.Region
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelSpriteImage
import com.example.ui.sprites.SpriteCache
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TitleScreen(
    previewLevel: DungeonLevel,
    hasSavedRun: Boolean,
    soundEnabled: Boolean,
    onNewRun: () -> Unit,
    onContinueRun: () -> Unit,
    onRankings: () -> Unit,
    onBadges: () -> Unit,
    onToggleSound: () -> Unit,
    onSettings: () -> Unit = {},
    showCastleConfirm: Boolean = false,
    onTitleTap: () -> Unit = {},
    onCastleConfirm: () -> Unit = {},
    onCastleDismiss: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "title_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "torch_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DungeonVoid)
    ) {
        // Atmospheric scrolling pixel-art dungeon background preview
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tileSize = (size.minDimension / 9.5f).roundToInt().coerceAtLeast(36)
            val cols = (size.width / tileSize).toInt() + 2
            val rows = (size.height / tileSize).toInt() + 2
            val camX = previewLevel.entrance.x - cols / 2 + (sin(pulse) * 1.1f).toFloat()
            val camY = previewLevel.entrance.y - rows / 2
            val region = Region.SEWERS

            for (ry in 0 until rows) {
                for (rx in 0 until cols) {
                    val wx = (camX + rx).toInt()
                    val wy = (camY + ry).toInt()
                    val sx = ((rx - (camX - camX.toInt())) * tileSize).toFloat().roundToInt()
                    val sy = ((ry - (camY - camY.toInt())) * tileSize).toFloat().roundToInt()
                    val tile = previewLevel.tileAt(wx, wy)
                    val variant = ((wx * 37) xor (wy * 17) xor (wx * wy * 7)) and 3
                    val southTile = previewLevel.tileAt(wx, wy + 1)
                    val wallSet = setOf(
                        com.example.game.model.Tile.WALL,
                        com.example.game.model.Tile.WALL_DECO,
                        com.example.game.model.Tile.SECRET_DOOR,
                        com.example.game.model.Tile.EMPTY
                    )
                    val isWallFront = southTile !in wallSet
                    if (tile in wallSet && !isWallFront) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(sx.toFloat(), sy.toFloat()),
                            size = androidx.compose.ui.geometry.Size(tileSize + 1f, tileSize + 1f)
                        )
                    } else {
                        val bmp = SpriteCache.tile(region, tile, variant = variant, isWallFront = isWallFront)
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset(sx, sy),
                            dstSize = IntSize(tileSize + 1, tileSize + 1),
                            filterQuality = FilterQuality.None
                        )
                    }
                }
            }
            // Warm flickering torch vignette overlay
            val glowAlpha = 0.24f + sin(pulse * 2.5f) * 0.05f
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TorchAmber.copy(alpha = glowAlpha),
                        DungeonObsidian.copy(alpha = 0.72f),
                        DungeonVoid.copy(alpha = 0.94f)
                    ),
                    center = Offset(size.width / 2f, size.height * 0.36f),
                    radius = size.maxDimension * 0.7f
                )
            )
        }

        // Top-right settings + sound buttons
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(DungeonPanel.copy(alpha = 0.85f))
                    .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                    .testTag("title_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = TorchAmberBright
                )
            }
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(DungeonPanel.copy(alpha = 0.85f))
                    .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                    .testTag("title_sound_toggle")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = stringResource(R.string.cd_sound_toggle),
                    tint = if (soundEnabled) TorchAmberBright else MutedStoneText
                )
            }
        }

        // Centerpiece Title + Hero showcase + Actions (scrollable for landscape mode)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
        ) {
            Spacer(Modifier.height(12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Iconic pixel emblem strip: Warrior, Mage, Rogue, Huntress
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    HeroClass.entries.take(4).forEach { hc ->
                        PixelSpriteImage(bitmap = SpriteCache.hero(hc), size = 40.dp)
                    }
                }

                Text(
                    text = "PIXEL\nDUNGEON",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 38.sp,
                        lineHeight = 42.sp,
                        color = TorchAmberBright,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(4f, 6f),
                            blurRadius = 2f
                        )
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onTitleTap
                        )
                        .testTag("secret_title_trigger")
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "OFFLINE ROGUELIKE REMAKE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = ParchmentText.copy(alpha = 0.85f),
                        letterSpacing = 2.sp
                    )
                )
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (hasSavedRun) {
                    PixelButton(
                        text = "CONTINUE RUN",
                        onClick = onContinueRun,
                        primary = true,
                        testTag = "continue_run_button",
                        modifier = Modifier.fillMaxWidth(),
                        leadingContent = {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = DungeonVoid)
                        }
                    )
                    PixelButton(
                        text = "NEW GAME",
                        onClick = onNewRun,
                        primary = false,
                        testTag = "new_game_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PixelButton(
                        text = "PLAY",
                        onClick = onNewRun,
                        primary = true,
                        testTag = "play_button",
                        modifier = Modifier.fillMaxWidth(),
                        leadingContent = {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = DungeonVoid)
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PixelButton(
                        text = "RANKINGS",
                        onClick = onRankings,
                        testTag = "rankings_button",
                        modifier = Modifier.weight(1f),
                        leadingContent = {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = XpGold, modifier = Modifier.size(18.dp))
                        }
                    )
                    PixelButton(
                        text = "BADGES",
                        onClick = onBadges,
                        testTag = "badges_button",
                        modifier = Modifier.weight(1f),
                        leadingContent = {
                            Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = ShieldCyan, modifier = Modifier.size(18.dp))
                        }
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "25 Depths • 6 Heroes • 5 Bosses • 100% Offline",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedStoneText,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        if (showCastleConfirm) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable(onClick = onCastleDismiss)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .background(DungeonPanel, RoundedCornerShape(6.dp))
                        .border(2.dp, DungeonBorderLight, RoundedCornerShape(6.dp))
                        .clickable(enabled = false) {}
                        .padding(18.dp)
                        .testTag("castle_confirm_dialog"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Continue?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = ParchmentText,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Do you want to continue?",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelButton(
                            text = "NO",
                            onClick = onCastleDismiss,
                            modifier = Modifier.weight(1f),
                            testTag = "castle_confirm_no"
                        )
                        PixelButton(
                            text = "YES",
                            onClick = onCastleConfirm,
                            primary = true,
                            modifier = Modifier.weight(1f),
                            testTag = "castle_confirm_yes"
                        )
                    }
                }
            }
        }
    }
}
