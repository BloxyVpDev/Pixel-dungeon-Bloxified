package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.data.GameCatalogs
import com.example.game.model.HeroClass
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteImage
import com.example.ui.sprites.HeroSpriteArt
import com.example.ui.sprites.SpriteCache
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.sin

private val OliveFrameDark = Color(0xFF232118)
private val OliveFrameOuter = Color(0xFF474434)
private val OliveFrameBevel = Color(0xFFA09980)
private val OlivePanelBg = Color(0xFF3E3C2F)
private val BackdropSlate = Color(0xFF7B7B7B)

@Composable
fun HeroSelectScreen(
    selectedClass: HeroClass,
    onSelect: (HeroClass) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showInfoDialog by remember { mutableStateOf(false) }

    val lightSilhouette = remember(selectedClass) { SpriteCache.heroSilhouette(selectedClass, light = true) }
    val darkSilhouette = remember(selectedClass) { SpriteCache.heroSilhouette(selectedClass, light = false) }
    val heroBitmap = remember(selectedClass) { SpriteCache.hero(selectedClass) }

    val infinite = rememberInfiniteTransition(label = "hero_select_bg")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_drift"
    )
    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_breath"
    )

    // Snappy bounce-in animation when switching classes
    val heroPopScale = remember { Animatable(1f) }
    LaunchedEffect(selectedClass) {
        heroPopScale.snapTo(0.84f)
        heroPopScale.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 420f))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackdropSlate)
    ) {
        // 1. Iconic repeating light/dark tiled hero silhouette wallpaper
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cols = 4
            val tileW = (size.width / cols).toInt().coerceAtLeast(1)
            val tileH = (tileW * 1.48f).toInt().coerceAtLeast(1)
            val gapX = (tileW * 0.06f).toInt()
            val gapY = (tileH * 0.08f).toInt()
            val cellW = tileW + gapX
            val cellH = tileH + gapY
            val scrollY = (drift * cellH * 2f).toInt()
            val rows = (size.height / cellH).toInt() + 4

            for (r in -2..rows) {
                // Alternate rows of light grey and dark charcoal silhouettes just like the classic screen
                val isLightRow = (r % 2 == 0)
                val img = if (isLightRow) lightSilhouette else darkSilhouette
                val staggerX = if (isLightRow) 0 else (cellW * 0.14f).toInt()
                val drawY = r * cellH + (scrollY % (cellH * 2)) - cellH * 2
                for (c in -1..cols) {
                    val drawX = c * cellW + staggerX - gapX
                    drawImage(
                        image = img,
                        dstOffset = IntOffset(drawX, drawY),
                        dstSize = IntSize(tileW, tileH),
                        filterQuality = FilterQuality.None,
                        alpha = 0.90f
                    )
                }
            }

            // Subtle dark vignette at very top & bottom so white text & dock stay razor-sharp
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x66000000),
                        Color.Transparent,
                        Color.Transparent,
                        Color(0x55000000)
                    )
                )
            )
        }

        // 2. Foreground UI respecting notches & navigation bars
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isCompactHeight = maxHeight < 420.dp
                val showcaseHeight = if (isCompactHeight) {
                    (maxHeight * 0.46f).coerceIn(110.dp, 180.dp)
                } else {
                    (minOf(maxWidth * 0.56f, maxHeight * 0.46f)).coerceIn(170.dp, 280.dp)
                }
                val showcaseWidth = showcaseHeight * (14f / 18f)

                // Top-right retro pixel Exit/Back button
                RetroExitButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header: Hero Name + Outlined Description
                    Spacer(Modifier.height(if (isCompactHeight) 8.dp else 20.dp))

                    OutlinedPixelText(
                        text = selectedClass.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isCompactHeight) 22.sp else 28.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 48.dp)
                    )

                    Spacer(Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                    OutlinedPixelText(
                        text = HeroSpriteArt.shortDescription(selectedClass),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = MonoBodyFont,
                            fontSize = if (isCompactHeight) 11.sp else 13.sp,
                            lineHeight = if (isCompactHeight) 14.sp else 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.widthIn(max = 360.dp)
                    )

                    // Center stage: Giant crisp pixel hero with gentle idle bob
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val bobPx = sin(breathPhase) * 6f
                        HeroPixelPortrait(
                            bitmap = heroBitmap,
                            modifier = Modifier
                                .size(width = showcaseWidth, height = showcaseHeight)
                                .graphicsLayer {
                                    translationY = bobPx
                                    scaleX = heroPopScale.value
                                    scaleY = heroPopScale.value
                                }
                                .semantics { contentDescription = "${selectedClass.title} preview" }
                        )
                    }

                    // Lower Action Row: [ Stairs | ClassName ]  [ i ]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = if (isCompactHeight) 8.dp else 14.dp)
                    ) {
                        RetroStartButton(
                            className = selectedClass.title,
                            onClick = onStart
                        )
                        RetroInfoButton(
                            onClick = { showInfoDialog = true }
                        )
                    }
                }
            }

            // 3. Full-width Bottom Class Selector Strip (beveled olive-bronze pixel dock)
            HeroPortraitDock(
                selectedClass = selectedClass,
                onSelect = onSelect
            )
        }
    }

    if (showInfoDialog) {
        HeroInfoDialog(
            heroClass = selectedClass,
            onDismiss = { showInfoDialog = false },
            onStart = {
                showInfoDialog = false
                onStart()
            }
        )
    }
}

@Composable
private fun OutlinedPixelText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Crisp 4-way dark pixel outline using offset layers for authentic readability over light/dark silhouettes
        val offsets = listOf(
            Offset(-1.5f, 0f),
            Offset(1.5f, 0f),
            Offset(0f, -1.5f),
            Offset(0f, 1.5f),
            Offset(1.5f, 1.5f)
        )
        offsets.forEach { off ->
            Text(
                text = text,
                style = style.copy(color = Color(0xEE141414), shadow = null),
                textAlign = textAlign,
                modifier = Modifier.offset(x = off.x.dp, y = off.y.dp)
            )
        }
        Text(
            text = text,
            style = style.copy(
                shadow = Shadow(
                    color = Color(0xAA000000),
                    offset = Offset(2f, 3f),
                    blurRadius = 1f
                )
            ),
            textAlign = textAlign
        )
    }
}

@Composable
private fun RetroExitButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backDesc = stringResource(R.string.cd_back)
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = backDesc }
            .testTag("hero_select_back"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(Color(0xFF8C8C8C))
                .border(2.dp, Color(0xFF2B2B2B))
                .padding(2.dp)
                .border(1.5.dp, Color(0xFFD0D0D0)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val u = size.width / 8f
                // Doorway frame
                drawRect(Color(0xFFD9D9D9), Offset(1f * u, 1f * u), Size(4.5f * u, 1f * u))
                drawRect(Color(0xFFD9D9D9), Offset(1f * u, 1f * u), Size(1f * u, 6f * u))
                drawRect(Color(0xFFD9D9D9), Offset(1f * u, 6f * u), Size(4.5f * u, 1f * u))
                drawRect(Color(0xFF424242), Offset(2f * u, 2f * u), Size(2.8f * u, 4f * u))
                // Exit arrow pointing right
                drawRect(Color(0xFFEEEEEE), Offset(3.5f * u, 3.4f * u), Size(3.2f * u, 1.2f * u))
                drawRect(Color(0xFFEEEEEE), Offset(5.5f * u, 2.2f * u), Size(1.2f * u, 3.6f * u))
                drawRect(Color(0xFFEEEEEE), Offset(6.5f * u, 3.0f * u), Size(1.0f * u, 2.0f * u))
            }
        }
    }
}

@Composable
private fun RetroStartButton(
    className: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .heightIn(min = 52.dp)
            .widthIn(min = 164.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(OliveFrameDark)
            .padding(2.dp)
            .background(OliveFrameOuter)
            .border(1.5.dp, OliveFrameBevel)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("enter_dungeon_button")
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        // Iconic descending stone staircase pixel icon
        Canvas(
            modifier = Modifier
                .size(34.dp)
                .background(Color(0xFF3A3A3A))
                .border(2.dp, Color(0xFFA0A0A0))
                .padding(3.dp)
        ) {
            val steps = 6
            val sw = size.width / steps
            val sh = size.height / steps
            // Dark stairwell cavity
            drawRect(Color(0xFF202020), Offset.Zero, size)
            for (i in 0 until steps) {
                val shade = (0xA8 - i * 18).coerceAtLeast(0x28)
                val col = Color(shade, shade, shade)
                drawRect(
                    color = col,
                    topLeft = Offset(i * sw, i * sh),
                    size = Size(sw + 0.5f, size.height - i * sh)
                )
            }
            // Crisp top edge frame
            drawRect(Color(0xFFD0D0D0), Offset.Zero, size, style = Stroke(width = 1.5f))
        }

        OutlinedPixelText(
            text = className,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = MonoBodyFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}

@Composable
private fun RetroInfoButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Hero details" }
            .testTag("hero_info_button"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF3AA6F7), Color(0xFF0A66B8)))
                )
                .border(2.dp, Color(0xFF07325C))
                .padding(2.dp)
                .border(1.5.dp, Color(0xFF8CD5FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "i",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoBodyFont,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    shadow = Shadow(Color(0xAA000000), Offset(1f, 2f), 1f)
                )
            )
        }
    }
}

@Composable
private fun HeroPortraitDock(
    selectedClass: HeroClass,
    onSelect: (HeroClass) -> Unit
) {
    val entries = HeroClass.entries
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(OliveFrameDark)
            .border(width = 2.dp, color = OliveFrameBevel)
            .padding(vertical = 3.dp, horizontal = 2.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val slotMinWidth = 48.dp
            val fitAll = maxWidth >= (slotMinWidth * entries.size)
            if (fitAll) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    entries.forEach { hc ->
                        DockPortraitCell(
                            heroClass = hc,
                            isSelected = hc == selectedClass,
                            onSelect = { onSelect(hc) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    entries.forEach { hc ->
                        DockPortraitCell(
                            heroClass = hc,
                            isSelected = hc == selectedClass,
                            onSelect = { onSelect(hc) },
                            modifier = Modifier.width(54.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockPortraitCell(
    heroClass: HeroClass,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bmp = remember(heroClass) { SpriteCache.hero(heroClass) }
    val bg = if (isSelected) Color(0xFF5A5643) else OlivePanelBg
    val borderCol = if (isSelected) Color(0xFFF5E6A3) else Color(0xFF6B6652)

    Box(
        modifier = modifier
            .height(58.dp)
            .background(bg)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = borderCol
            )
            .clickable(role = Role.Button, onClick = onSelect)
            .semantics { contentDescription = heroClass.title }
            .testTag("hero_card_${heroClass.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        HeroPixelPortrait(
            bitmap = bmp,
            alpha = if (isSelected) 1f else 0.72f,
            modifier = Modifier
                .size(width = if (isSelected) 35.dp else 30.dp, height = if (isSelected) 45.dp else 39.dp)
        )
    }
}

@Composable
private fun HeroPixelPortrait(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    Canvas(modifier = modifier) {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            alpha = alpha,
            filterQuality = FilterQuality.None
        )
    }
}

@Composable
private fun HeroInfoDialog(
    heroClass: HeroClass,
    onDismiss: () -> Unit,
    onStart: () -> Unit
) {
    val starterWeapon = remember(heroClass) { GameCatalogs.starterWeapon(heroClass) }
    val starterArtifact = remember(heroClass) { GameCatalogs.starterArtifact(heroClass) }
    val heroBmp = remember(heroClass) { SpriteCache.hero(heroClass) }

    Dialog(onDismissRequest = onDismiss) {
        PixelPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            borderColor = TorchAmberBright
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroPixelPortrait(
                        bitmap = heroBmp,
                        modifier = Modifier.size(width = 50.dp, height = 64.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = heroClass.title.uppercase(),
                            style = MaterialTheme.typography.headlineMedium.copy(color = TorchAmberBright)
                        )
                        Text(
                            text = heroClass.tagline,
                            style = MaterialTheme.typography.bodySmall.copy(color = ShieldCyan)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            StatPill("HP ${heroClass.baseHp}", HealthGreen)
                            StatPill("STR ${heroClass.baseStr}", XpGold)
                            StatPill("ATK ${heroClass.baseAtkSkill}", WarningOrange)
                            StatPill("DEF ${heroClass.baseDefSkill}", ArcaneBlue)
                        }
                    }
                }

                Text(
                    text = heroClass.perkSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(color = ParchmentText)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GearPreviewChip(starterWeapon.name, SpriteCache.item(starterWeapon))
                    starterArtifact?.let { art ->
                        GearPreviewChip(art.name, SpriteCache.item(art))
                    }
                }

                Text(
                    text = "Paths: ${heroClass.subClassA}  •  ${heroClass.subClassB}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelButton(
                        text = "CLOSE",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        testTag = "hero_info_close"
                    )
                    PixelButton(
                        text = "PLAY",
                        onClick = onStart,
                        primary = true,
                        modifier = Modifier.weight(1f),
                        testTag = "hero_info_play"
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, color: Color) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
            color = color,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier
            .background(DungeonVoid, RoundedCornerShape(3.dp))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun GearPreviewChip(name: String, bitmap: ImageBitmap) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .background(DungeonObsidian, RoundedCornerShape(4.dp))
            .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        PixelSpriteImage(bitmap = bitmap, size = 24.dp)
        Text(text = name, style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
    }
}
