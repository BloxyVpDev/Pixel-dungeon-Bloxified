package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.data.ScytheCatalog
import com.example.game.model.*
import com.example.ui.sprites.ArticulatedActorRenderer
import com.example.ui.sprites.SpriteCache
import com.example.ui.theme.HealthGreen
import com.example.ui.theme.HealthRed
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.TorchAmber
import com.example.ui.theme.TorchAmberBright
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DungeonCanvas(
    hero: HeroState,
    level: DungeonLevel,
    floatingTexts: List<FloatingText>,
    vfx: List<VisualEffect>,
    movePath: List<GridPos>,
    renderTick: Int,
    screenShake: Float,
    cameraResetToken: Int,
    aimingActive: Boolean,
    examiningActive: Boolean,
    onTileTap: (Int, Int) -> Unit,
    onTileLongPress: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1.15f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var animFrame by remember { mutableIntStateOf(0) }

    // Smooth camera reset when descending stairs or pressing recenter
    LaunchedEffect(cameraResetToken) {
        panOffset = Offset.Zero
    }

    val currentHero by rememberUpdatedState(hero)
    val currentLevel by rememberUpdatedState(level)
    val currentZoom by rememberUpdatedState(zoom)
    val currentPan by rememberUpdatedState(panOffset)
    val currentOnTap by rememberUpdatedState(onTileTap)
    val currentOnLongPress by rememberUpdatedState(onTileLongPress)

    // 60fps local Canvas animation loop: zero HUD recompositions during smooth per-tile walking & lunging!
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                val h = currentHero
                val mobs = currentLevel.mobs
                val walkSpeed = 7.8f // tiles per second (~128ms per tile glide)
                val maxStep = walkSpeed * dt
                var dirty = false

                fun advanceAxis(cur: Float, target: Float): Float {
                    val d = target - cur
                    return when {
                        kotlin.math.abs(d) <= maxStep -> {
                            if (d != 0f) dirty = true
                            target
                        }
                        d > 0f -> { dirty = true; cur + maxStep }
                        else -> { dirty = true; cur - maxStep }
                    }
                }

                // Teleport guard (stairs / fadeleaf): snap if more than 3 tiles away
                val heroDx = h.x - h.visualX
                val heroDy = h.y - h.visualY
                val heroMoving = kotlin.math.abs(heroDx) > 0.005f || kotlin.math.abs(heroDy) > 0.005f
                if (kotlin.math.abs(heroDx) > 3f || kotlin.math.abs(heroDy) > 3f) {
                    h.visualX = h.x.toFloat()
                    h.visualY = h.y.toFloat()
                    h.moveTimer = 0f
                    dirty = true
                } else {
                    if (heroDx < -0.005f) h.facingLeft = true else if (heroDx > 0.005f) h.facingLeft = false
                    h.visualX = advanceAxis(h.visualX, h.x.toFloat())
                    h.visualY = advanceAxis(h.visualY, h.y.toFloat())
                }
                if (heroMoving) {
                    h.walkPhase += dt * 16.5f
                    h.moveTimer = 0.22f
                    dirty = true
                } else if (h.moveTimer > 0f) {
                    h.walkPhase += dt * 11f
                    h.moveTimer = (h.moveTimer - dt).coerceAtLeast(0f)
                    dirty = true
                }
                if (h.lungeAge > 0f) {
                    if (h.lungeX < -0.01f) h.facingLeft = true else if (h.lungeX > 0.01f) h.facingLeft = false
                    h.lungeAge = (h.lungeAge - dt * 4.4f).coerceAtLeast(0f)
                    dirty = true
                }
                if (h.hitFlash > 0f) {
                    h.hitFlash = (h.hitFlash - dt * 4.5f).coerceAtLeast(0f)
                    dirty = true
                }

                for (i in mobs.indices) {
                    val m = mobs[i]
                    val mdx = m.x - m.visualX
                    val mdy = m.y - m.visualY
                    val mMoving = kotlin.math.abs(mdx) > 0.005f || kotlin.math.abs(mdy) > 0.005f
                    if (kotlin.math.abs(mdx) > 3f || kotlin.math.abs(mdy) > 3f) {
                        m.visualX = m.x.toFloat()
                        m.visualY = m.y.toFloat()
                        m.moveTimer = 0f
                        dirty = true
                    } else {
                        if (mdx < -0.005f) m.facingLeft = true else if (mdx > 0.005f) m.facingLeft = false
                        m.visualX = advanceAxis(m.visualX, m.x.toFloat())
                        m.visualY = advanceAxis(m.visualY, m.y.toFloat())
                    }
                    if (mMoving) {
                        m.walkPhase += dt * 15f
                        m.moveTimer = 0.22f
                        dirty = true
                    } else if (m.moveTimer > 0f) {
                        m.walkPhase += dt * 10f
                        m.moveTimer = (m.moveTimer - dt).coerceAtLeast(0f)
                        dirty = true
                    }
                    if (m.lungeAge > 0f) {
                        if (m.lungeX < -0.01f) m.facingLeft = true else if (m.lungeX > 0.01f) m.facingLeft = false
                        m.lungeAge = (m.lungeAge - dt * 4.4f).coerceAtLeast(0f)
                        dirty = true
                    }
                    if (m.hitFlash > 0f) {
                        m.hitFlash = (m.hitFlash - dt * 4.5f).coerceAtLeast(0f)
                        dirty = true
                    }
                }
                if (dirty) animFrame++
            }
        }
    }

    val inf = rememberInfiniteTransition(label = "dungeon_bob")
    val animPhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "bob"
    )

    val textPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
            setShadowLayer(4f, 1f, 2f, android.graphics.Color.BLACK)
        }
    }
    val statusPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.MONOSPACE
            isFakeBoldText = true
        }
    }

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    fun tapToWorld(tap: Offset, w: Float, h: Float): GridPos {
        val tilePx = (minOf(w, h) / 10f) * currentZoom
        val camX = currentHero.visualX + 0.5f - (currentPan.x / tilePx)
        val camY = currentHero.visualY + 0.5f - (currentPan.y / tilePx)
        return GridPos(
            ((tap.x - w / 2f) / tilePx + camX).toInt(),
            ((tap.y - h / 2f) / tilePx + camY).toInt()
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .semantics { contentDescription = "Dungeon floor map" }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    zoom = (zoom * gestureZoom).coerceIn(0.65f, 2.3f)
                    panOffset += pan
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { tap ->
                        val p = tapToWorld(tap, size.width.toFloat(), size.height.toFloat())
                        if (currentLevel.inBounds(p.x, p.y)) currentOnTap(p.x, p.y)
                    },
                    onLongPress = { tap ->
                        val p = tapToWorld(tap, size.width.toFloat(), size.height.toFloat())
                        if (currentLevel.inBounds(p.x, p.y)) currentOnLongPress(p.x, p.y)
                    }
                )
            }
    ) {
        // Consume renderTick and local 60fps animFrame strictly inside Canvas draw lambda
        val _tick = renderTick
        val _frame = animFrame
        canvasSize = IntSize(size.width.roundToInt(), size.height.roundToInt())

        drawRect(Color.Black)

        val tilePx = (size.minDimension / 10f) * zoom
        val shakeX = if (screenShake > 0.01f) (sin(animPhase * 28f) * screenShake * 10f) else 0f
        val shakeY = if (screenShake > 0.01f) (cos(animPhase * 32f) * screenShake * 8f) else 0f

        val heroLunge = if (hero.lungeAge > 0.01f) sin(hero.lungeAge * kotlin.math.PI).toFloat() else 0f
        val drawHeroX = hero.visualX + hero.lungeX * heroLunge
        val drawHeroY = hero.visualY + hero.lungeY * heroLunge

        val camX = hero.visualX + 0.5f - (panOffset.x / tilePx)
        val camY = hero.visualY + 0.5f - (panOffset.y / tilePx)
        val halfW = size.width / 2f + shakeX
        val halfH = size.height / 2f + shakeY

        val minX = ((camX - halfW / tilePx).toInt() - 1).coerceAtLeast(0)
        val maxX = ((camX + (size.width - halfW) / tilePx).toInt() + 1).coerceAtMost(level.width - 1)
        val minY = ((camY - halfH / tilePx).toInt() - 1).coerceAtLeast(0)
        val maxY = ((camY + (size.height - halfH) / tilePx).toInt() + 1).coerceAtMost(level.height - 1)

        val region = Region.forDepth(level.depth)
        val tileInt = tilePx.roundToInt() + 1

        // 1. Draw tiles + authentic 2.5D shadows, variation, animated water & fog of war
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                val idx = level.idx(x, y)
                val explored = level.explored[idx]
                val visible = level.visible[idx]
                val sx = (halfW + (x - camX) * tilePx).roundToInt()
                val sy = (halfH + (y - camY) * tilePx).roundToInt()
                val tile = level.tileAt(x, y)
                val renderTile = if (!explored && (tile == Tile.TRAP_HIDDEN || tile == Tile.SECRET_DOOR)) {
                    if (tile == Tile.SECRET_DOOR) Tile.WALL else Tile.FLOOR
                } else tile
                val variant = ((x * 37) xor (y * 17) xor (x * y * 7)) and 3
                val southTile = if (y + 1 < level.height) level.tileAt(x, y + 1) else Tile.WALL
                val isWallLike = renderTile in setOf(Tile.WALL, Tile.WALL_DECO, Tile.SECRET_DOOR, Tile.EMPTY)
                val isWallFront = southTile !in setOf(Tile.WALL, Tile.WALL_DECO, Tile.SECRET_DOOR, Tile.EMPTY)
                if ((!explored && !visible) || (isWallLike && !isWallFront)) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(sx.toFloat(), sy.toFloat()),
                        size = Size(tileInt.toFloat(), tileInt.toFloat())
                    )
                    continue
                }
                val bmp = SpriteCache.tile(region, renderTile, variant = variant, isWallFront = isWallFront)
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(sx, sy),
                    dstSize = IntSize(tileInt, tileInt),
                    alpha = if (visible) 1f else 0.58f,
                    filterQuality = FilterQuality.None
                )

                if (visible) {
                    // Authentic Pixel Dungeon 4-neighbor ambient occlusion around walls
                    if (tile.passable) {
                        val northSolid = y > 0 && level.tileAt(x, y - 1) in setOf(Tile.WALL, Tile.WALL_DECO, Tile.SECRET_DOOR, Tile.BARRICADE)
                        val westSolid = x > 0 && level.tileAt(x - 1, y) in setOf(Tile.WALL, Tile.WALL_DECO, Tile.SECRET_DOOR)
                        val eastSolid = x + 1 < level.width && level.tileAt(x + 1, y) in setOf(Tile.WALL, Tile.WALL_DECO, Tile.SECRET_DOOR)
                        if (northSolid) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.48f), Color.Transparent),
                                    startY = sy.toFloat(),
                                    endY = sy + tilePx * 0.40f
                                ),
                                topLeft = Offset(sx.toFloat(), sy.toFloat()),
                                size = Size(tileInt.toFloat(), tilePx * 0.40f)
                            )
                        }
                        if (westSolid) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.24f), Color.Transparent),
                                    startX = sx.toFloat(),
                                    endX = sx + tilePx * 0.22f
                                ),
                                topLeft = Offset(sx.toFloat(), sy.toFloat()),
                                size = Size(tilePx * 0.22f, tileInt.toFloat())
                            )
                        }
                        if (eastSolid) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.24f)),
                                    startX = sx + tilePx * 0.78f,
                                    endX = sx + tileInt.toFloat()
                                ),
                                topLeft = Offset(sx + tilePx * 0.78f, sy.toFloat()),
                                size = Size(tilePx * 0.22f, tileInt.toFloat())
                            )
                        }
                    }

                    // Warm lantern falloff tint for distant visible tiles so rooms have rich atmosphere
                    val distSq = (x - drawHeroX) * (x - drawHeroX) + (y - drawHeroY) * (y - drawHeroY)
                    if (distSq > 9f) {
                        val dim = ((distSq - 9f) / 36f).coerceIn(0f, 0.22f)
                        drawRect(
                            color = Color(0xFF0A0E1A).copy(alpha = dim),
                            topLeft = Offset(sx.toFloat(), sy.toFloat()),
                            size = Size(tileInt.toFloat(), tileInt.toFloat())
                        )
                    }

                    // Subtle animated water shimmer ripples (or lava glow in Halls)
                    if (tile == Tile.WATER) {
                        val wave = sin(animPhase * 2.2f + x * 1.1f + y * 0.7f)
                        if (wave > 0.25f) {
                            val wy = sy + tilePx * (0.28f + 0.16f * wave)
                            val wx = sx + tilePx * 0.20f
                            val glintColor = if (region == Region.HALLS) Color(0xFFFFE082) else Color.White
                            drawLine(
                                color = glintColor.copy(alpha = 0.28f * wave),
                                start = Offset(wx, wy),
                                end = Offset(wx + tilePx * 0.34f, wy),
                                strokeWidth = (tilePx * 0.055f).coerceAtLeast(1.5f)
                            )
                        }
                    }

                    // Animated crackling wall torch flame + glow on front-facing WALL_DECO tiles
                    if (tile == Tile.WALL_DECO && isWallFront) {
                        val flick = sin(animPhase * 7.5f + x * 2.3f + y).toFloat()
                        val tcx = sx + tilePx * 0.50f
                        val tcy = sy + tilePx * 0.33f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    TorchAmberBright.copy(alpha = 0.34f + flick * 0.06f),
                                    Color(0xFFFF6D00).copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                center = Offset(tcx, tcy),
                                radius = tilePx * 1.55f
                            ),
                            center = Offset(tcx, tcy),
                            radius = tilePx * 1.55f
                        )
                        // Pixelated flickering flame tongue
                        val fh = tilePx * (0.14f + flick * 0.03f)
                        drawCircle(
                            color = Color(0xFFFF6D00).copy(alpha = 0.9f),
                            radius = tilePx * 0.09f,
                            center = Offset(tcx, tcy)
                        )
                        drawCircle(
                            color = Color(0xFFFFE066).copy(alpha = 0.95f),
                            radius = tilePx * 0.055f,
                            center = Offset(tcx + flick * 1.2f, tcy - fh * 0.25f)
                        )
                        // Rising glowing spark mote
                        val sparkT = ((animPhase * 0.9f + x * 0.37f) % 1f)
                        drawCircle(
                            color = Color(0xFFFFF59D).copy(alpha = (1f - sparkT) * 0.85f),
                            radius = (tilePx * 0.03f).coerceAtLeast(1.2f),
                            center = Offset(
                                tcx + sin(sparkT * 9f + x) * tilePx * 0.06f,
                                tcy - tilePx * 0.08f - sparkT * tilePx * 0.28f
                            )
                        )
                    }
                } else {
                    drawRect(
                        color = Color(0xFF060812).copy(alpha = if (explored) 0.16f else 0.28f),
                        topLeft = Offset(sx.toFloat(), sy.toFloat()),
                        size = Size(tileInt.toFloat(), tileInt.toFloat())
                    )
                }
            }
        }

        // 2. Subtle warm torchlight glow around the hero
        val heroScreenX = halfW + (drawHeroX + 0.5f - camX) * tilePx
        val heroScreenY = halfH + (drawHeroY + 0.5f - camY) * tilePx
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    TorchAmber.copy(alpha = 0.16f + sin(animPhase * 3f) * 0.03f),
                    Color.Transparent
                ),
                center = Offset(heroScreenX, heroScreenY),
                radius = tilePx * 4.8f
            ),
            center = Offset(heroScreenX, heroScreenY),
            radius = tilePx * 4.8f
        )

        // 2b. Subtle auto-walk path preview dots & destination ring
        if (movePath.isNotEmpty()) {
            movePath.forEachIndexed { idx, p ->
                val px = halfW + (p.x + 0.5f - camX) * tilePx
                val py = halfH + (p.y + 0.5f - camY) * tilePx
                if (idx == movePath.lastIndex) {
                    drawCircle(
                        color = TorchAmberBright.copy(alpha = 0.85f),
                        radius = tilePx * 0.24f + sin(animPhase * 6f) * (tilePx * 0.03f),
                        center = Offset(px, py),
                        style = Stroke(width = 2.5f)
                    )
                } else {
                    drawCircle(
                        color = TorchAmberBright.copy(alpha = 0.42f),
                        radius = tilePx * 0.09f,
                        center = Offset(px, py)
                    )
                }
            }
        }
        if (examiningActive) {
            drawRect(
                color = ShieldCyan.copy(alpha = 0.4f + sin(animPhase * 5f) * 0.15f),
                topLeft = Offset(2f, 2f),
                size = Size(size.width - 4f, size.height - 4f),
                style = Stroke(width = 4f)
            )
        }

        // 3. Draw Permanent Merchant & Travelling Merchant NPCs (animated idle!)
        level.shopPos?.let { sp ->
            if (level.explored[level.idx(sp.x, sp.y)]) {
                val visible = level.visible[level.idx(sp.x, sp.y)]
                val sx = halfW + (sp.x - camX) * tilePx
                val sy = halfH + (sp.y - camY) * tilePx
                val frameIdx = com.example.ui.sprites.TraderSpriteArt.idleFrameIndex(animPhase, speed = 2.0f)
                val npcBreathScaleY = 1f + sin(animPhase * 2.2f) * 0.025f
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = if (visible) 0.28f else 0.14f),
                    radius = tilePx * 0.48f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.54f)
                )
                drawOval(
                    color = Color.Black.copy(alpha = if (visible) 0.45f else 0.2f),
                    topLeft = Offset(sx + tilePx * 0.2f, sy + tilePx * 0.80f),
                    size = Size(tilePx * 0.6f, tilePx * 0.16f)
                )
                val drawW = (tilePx * 0.84f).roundToInt()
                val drawH = (tilePx * 0.94f * npcBreathScaleY).roundToInt()
                drawImage(
                    image = SpriteCache.npcFrame("merchant", frameIdx),
                    dstOffset = IntOffset((sx + (tilePx - drawW) * 0.5f).roundToInt(), (sy + tilePx * 0.92f - drawH).roundToInt()),
                    dstSize = IntSize(drawW, drawH),
                    alpha = if (visible) 1f else 0.65f,
                    filterQuality = FilterQuality.None
                )
                drawIntoCanvas { c ->
                    statusPaint.color = android.graphics.Color.parseColor("#FFD54F")
                    statusPaint.textSize = (tilePx * 0.28f).coerceAtLeast(10f)
                    c.nativeCanvas.drawText("SHOP", sx + tilePx * 0.5f, sy + tilePx * 0.02f, statusPaint)
                }
            }
        }
        level.travellingMerchantPos?.let { tp ->
            if (level.explored[level.idx(tp.x, tp.y)]) {
                val visible = level.visible[level.idx(tp.x, tp.y)]
                val sx = halfW + (tp.x - camX) * tilePx
                val sy = halfH + (tp.y - camY) * tilePx
                val frameIdx = com.example.ui.sprites.TraderSpriteArt.idleFrameIndex(animPhase + 1.4f, speed = 2.5f)
                val npcBreathScaleY = 1f + sin(animPhase * 2.5f + 1.1f) * 0.028f
                drawCircle(
                    color = Color(0xFF4CE0E8).copy(alpha = if (visible) 0.26f else 0.13f),
                    radius = tilePx * 0.48f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.54f)
                )
                drawOval(
                    color = Color.Black.copy(alpha = if (visible) 0.45f else 0.2f),
                    topLeft = Offset(sx + tilePx * 0.2f, sy + tilePx * 0.80f),
                    size = Size(tilePx * 0.6f, tilePx * 0.16f)
                )
                val drawW = (tilePx * 0.84f).roundToInt()
                val drawH = (tilePx * 0.94f * npcBreathScaleY).roundToInt()
                drawImage(
                    image = SpriteCache.npcFrame("travelling_merchant", frameIdx),
                    dstOffset = IntOffset((sx + (tilePx - drawW) * 0.5f).roundToInt(), (sy + tilePx * 0.92f - drawH).roundToInt()),
                    dstSize = IntSize(drawW, drawH),
                    alpha = if (visible) 1f else 0.65f,
                    filterQuality = FilterQuality.None
                )
                drawIntoCanvas { c ->
                    statusPaint.color = android.graphics.Color.parseColor("#4CE0E8")
                    statusPaint.textSize = (tilePx * 0.26f).coerceAtLeast(10f)
                    c.nativeCanvas.drawText("TRADER", sx + tilePx * 0.5f, sy + tilePx * 0.02f, statusPaint)
                }
            }
        }

        // 4. Draw Heaps / Items / Chests
        level.heaps.forEach { (pos, heap) ->
            if (!level.explored[level.idx(pos.x, pos.y)]) return@forEach
            val visible = level.visible[level.idx(pos.x, pos.y)]
            val sx = (halfW + (pos.x - camX) * tilePx).roundToInt()
            val sy = (halfH + (pos.y - camY) * tilePx).roundToInt()
            val itemBmp = when {
                heap.lockedChest -> SpriteCache.overlayProp("chest_locked")
                heap.isChest -> SpriteCache.overlayProp("chest")
                heap.items.isNotEmpty() -> SpriteCache.item(heap.items.first())
                else -> return@forEach
            }
            val pad = (tilePx * 0.12f).roundToInt()
            val sz = (tilePx * 0.76f).roundToInt()
            drawImage(
                image = itemBmp,
                dstOffset = IntOffset(sx + pad, sy + pad),
                dstSize = IntSize(sz, sz),
                alpha = if (visible) 1f else 0.45f,
                filterQuality = FilterQuality.None
            )
        }

        // 5. Draw Monsters & Bosses
        val bob = sin(animPhase * 2f) * (tilePx * 0.035f)
        level.mobs.forEach { mob ->
            if (mob.hp <= 0) return@forEach
            val visible = level.visible[level.idx(mob.x, mob.y)] || hero.buffs.containsKey(BuffType.MIND_VISION)
            if (!visible) return@forEach
            val mobLunge = if (mob.lungeAge > 0.01f) sin(mob.lungeAge * kotlin.math.PI).toFloat() else 0f
            val drawMobX = mob.visualX + mob.lungeX * mobLunge
            val drawMobY = mob.visualY + mob.lungeY * mobLunge
            val sx = halfW + (drawMobX - camX) * tilePx
            val sy = halfH + (drawMobY - camY) * tilePx
            val mWalkAmt = (mob.moveTimer / 0.22f).coerceIn(0f, 1f)
            val mWalkSin = sin(mob.walkPhase)
            val mWalkBounce = abs(mWalkSin)
            val mPhaseOffset = (mob.id % 17L) * 0.65f
            val mIdleBreath = sin(animPhase * 2.1f + mPhaseOffset) * (1f - mWalkAmt * 0.65f)
            val mShadowScale = 1f - mWalkBounce * 0.26f * mWalkAmt
            // Ground shadow (reacts to hop & breathing)
            drawOval(
                color = Color.Black.copy(alpha = 0.42f * mShadowScale.coerceIn(0.6f, 1f)),
                topLeft = Offset(sx + tilePx * (0.5f - 0.32f * mShadowScale), sy + tilePx * 0.76f),
                size = Size(tilePx * 0.64f * mShadowScale, tilePx * 0.2f * mShadowScale)
            )
            // Footstep dust puff while walking
            if (mWalkAmt > 0.18f) {
                val puffAlpha = (mWalkAmt * (1f - mWalkBounce) * 0.55f).coerceIn(0f, 0.5f)
                val puffX = sx + tilePx * (if (mob.facingLeft) 0.72f else 0.28f)
                val puffY = sy + tilePx * 0.8f
                drawCircle(
                    color = Color(0xFFD7CCC8).copy(alpha = puffAlpha),
                    radius = tilePx * (0.08f + (1f - mWalkBounce) * 0.07f),
                    center = Offset(puffX, puffY)
                )
            }
            // Boss/ally/aim halo
            if (mob.kind == MobKind.BALLER_NOOB_FUSION) {
                val aura = when (mob.fusionStage) {
                    3 -> Color(0xFFFFEA00)
                    2 -> Color(0xFFFF6D00)
                    else -> Color(0xFFFF1744)
                }
                drawCircle(
                    color = aura.copy(alpha = 0.36f + sin(animPhase * 6f) * 0.12f),
                    radius = tilePx * (0.98f + mob.fusionStage * 0.08f),
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.44f)
                )
            } else if (mob.kind == MobKind.BIG_BALLER) {
                drawCircle(
                    color = Color(0xFFFF1744).copy(alpha = 0.34f + sin(animPhase * 5f) * 0.1f),
                    radius = tilePx * 0.88f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.46f)
                )
            } else if (mob.kind == MobKind.BIG_NOOB) {
                drawCircle(
                    color = Color(0xFFFFD04F).copy(alpha = 0.32f + sin(animPhase * 4.5f) * 0.1f),
                    radius = tilePx * 0.86f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.46f)
                )
            } else if (mob.kind == MobKind.CTHULU) {
                drawCircle(
                    color = Color(0xFF00E676).copy(alpha = 0.28f + sin(animPhase * 4f) * 0.08f),
                    radius = tilePx * 0.78f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.46f)
                )
            } else if (mob.kind.isBoss) {
                drawCircle(
                    color = Color(0xFFE53935).copy(alpha = 0.26f + sin(animPhase * 4f) * 0.08f),
                    radius = tilePx * 0.56f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.52f)
                )
            } else if (aimingActive && !mob.allied) {
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = tilePx * 0.5f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.5f),
                    style = Stroke(width = 2.5f)
                )
            } else if (mob.allied) {
                drawCircle(
                    color = HealthGreen.copy(alpha = 0.35f),
                    radius = tilePx * 0.46f,
                    center = Offset(sx + tilePx * 0.5f, sy + tilePx * 0.52f)
                )
            }

            val mWalkHop = -mWalkBounce * tilePx * 0.12f * mWalkAmt
            with(ArticulatedActorRenderer) {
                drawMob(
                    kind = mob.kind,
                    topLeftX = sx,
                    topLeftY = sy + mWalkHop,
                    tilePx = tilePx,
                    facingLeft = mob.facingLeft,
                    walkPhase = mob.walkPhase,
                    walkAmt = mWalkAmt,
                    animPhase = animPhase,
                    lungeAge = mob.lungeAge,
                    hitFlash = mob.hitFlash,
                    id = mob.id
                )
            }
            // Expressive mob/ally swing arc during attack
            if (mob.lungeAge in 0.14f..0.88f) {
                val arcAlpha = (sin(mob.lungeAge * kotlin.math.PI).toFloat() * 0.85f).coerceIn(0f, 0.85f)
                val arcColor = when {
                    mob.kind == MobKind.ALLY_MIKU -> Color(0xFF00E5FF)
                    mob.kind == MobKind.CTHULU -> Color(0xFF00E676)
                    mob.allied -> Color(0xFF80D8FF)
                    else -> Color(0xFFFF6E40)
                }
                val startAng = if (mob.facingLeft) 115f else -65f
                drawArc(
                    color = arcColor.copy(alpha = arcAlpha),
                    startAngle = startAng,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(sx + tilePx * (if (mob.facingLeft) -0.18f else 0.22f), sy + tilePx * 0.06f),
                    size = Size(tilePx * 0.96f, tilePx * 0.82f),
                    style = Stroke(width = (tilePx * 0.1f).coerceAtLeast(3f), cap = StrokeCap.Round)
                )
            }

            // Mini HP bar when damaged
            if (mob.hp < mob.maxHp && !mob.kind.isBoss) {
                val barW = tilePx * 0.72f
                val barX = sx + tilePx * 0.14f
                val barY = sy - tilePx * 0.08f
                val ratio = (mob.hp.toFloat() / mob.maxHp.toFloat()).coerceIn(0f, 1f)
                drawRect(Color.Black, Offset(barX, barY), Size(barW, 5f))
                drawRect(if (mob.allied) HealthGreen else HealthRed, Offset(barX + 1f, barY + 1f), Size((barW - 2f) * ratio, 3f))
            }

            // Status marker (!, z, CHARGE)
            val marker = when {
                mob.chargingBeam -> "!" to "#FF3366"
                mob.sleeping -> "z" to "#90CAF9"
                mob.buffs.containsKey(BuffType.TERROR) -> "?" to "#FFB74D"
                else -> null
            }
            marker?.let { (txt, colHex) ->
                drawIntoCanvas { c ->
                    statusPaint.color = android.graphics.Color.parseColor(colHex)
                    statusPaint.textSize = (tilePx * 0.34f).coerceAtLeast(13f)
                    c.nativeCanvas.drawText(txt, sx + tilePx * 0.8f, sy + tilePx * 0.16f + bob * 0.5f, statusPaint)
                }
            }
        }

        // 6. Draw Hero (with 60fps walk cycle, dust puffs, idle breathing, facing flip & attack swing arc)
        val hx = halfW + (drawHeroX - camX) * tilePx
        val hy = halfH + (drawHeroY - camY) * tilePx
        // Subtle flickering warm lantern glow around the hero
        val lanternFlick = sin(animPhase * 4.8f).toFloat() * 0.025f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD87A).copy(alpha = 0.16f + lanternFlick),
                    Color(0xFFFFA726).copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(hx + tilePx * 0.5f, hy + tilePx * 0.5f),
                radius = tilePx * 2.8f
            ),
            center = Offset(hx + tilePx * 0.5f, hy + tilePx * 0.5f),
            radius = tilePx * 2.8f
        )
        val hWalkAmt = (hero.moveTimer / 0.22f).coerceIn(0f, 1f)
        val hWalkSin = sin(hero.walkPhase)
        val hWalkBounce = abs(hWalkSin)
        val hIdleBreath = sin(animPhase * 2.2f) * (1f - hWalkAmt * 0.65f)
        val hShadowScale = 1f - hWalkBounce * 0.26f * hWalkAmt
        drawOval(
            color = Color.Black.copy(alpha = 0.48f * hShadowScale.coerceIn(0.6f, 1f)),
            topLeft = Offset(hx + tilePx * (0.5f - 0.32f * hShadowScale), hy + tilePx * 0.78f),
            size = Size(tilePx * 0.64f * hShadowScale, tilePx * 0.2f * hShadowScale)
        )
        // Footstep dust puff behind moving hero
        if (hWalkAmt > 0.18f) {
            val puffAlpha = (hWalkAmt * (1f - hWalkBounce) * 0.62f).coerceIn(0f, 0.6f)
            val puffColor = if (hero.heroClass == HeroClass.MIKU) Color(0xFFB2EBF2) else Color(0xFFD7CCC8)
            val puffX = hx + tilePx * (if (hero.facingLeft) 0.72f else 0.28f)
            val puffY = hy + tilePx * 0.82f
            drawCircle(
                color = puffColor.copy(alpha = puffAlpha),
                radius = tilePx * (0.09f + (1f - hWalkBounce) * 0.08f),
                center = Offset(puffX, puffY)
            )
        }
        if (hero.shield > 0) {
            drawCircle(
                color = ShieldCyan.copy(alpha = 0.28f),
                radius = tilePx * 0.52f,
                center = Offset(hx + tilePx * 0.5f, hy + tilePx * 0.52f),
                style = Stroke(width = 2.5f)
            )
        }
        val hInvisible = hero.buffs.containsKey(BuffType.INVISIBLE)
        with(ArticulatedActorRenderer) {
            drawHero(
                heroClass = hero.heroClass,
                topLeftX = hx,
                topLeftY = hy,
                tilePx = tilePx,
                facingLeft = hero.facingLeft,
                walkPhase = hero.walkPhase,
                walkAmt = hWalkAmt,
                animPhase = animPhase,
                lungeAge = hero.lungeAge,
                weapon = hero.weapon,
                armor = hero.armor
            )
        }
        if (hero.hitFlash > 0.12f) {
            drawCircle(
                color = Color.Red.copy(alpha = (hero.hitFlash * 0.42f).coerceIn(0f, 0.45f)),
                radius = tilePx * 0.44f,
                center = Offset(hx + tilePx * 0.5f, hy + tilePx * 0.52f)
            )
        }
        if (hInvisible) {
            drawCircle(
                color = ShieldCyan.copy(alpha = 0.24f),
                radius = tilePx * 0.46f,
                center = Offset(hx + tilePx * 0.5f, hy + tilePx * 0.52f),
                style = Stroke(width = 2f)
            )
        }
        // Hero weapon swing slash arc during attack lunge (extra dramatic for scythes!)
        if (hero.lungeAge in 0.08f..0.92f) {
            val weaponId = hero.weapon?.defId ?: ""
            val isScythe = ScytheCatalog.isScythe(weaponId)
            val arcAlpha = (sin(hero.lungeAge * PI).toFloat() * 0.92f).coerceIn(0f, 0.92f)
            val arcColor = when {
                isScythe -> Color(ScytheCatalog.swingColorFor(weaponId))
                hero.heroClass == HeroClass.MIKU -> Color(0xFF00E5FF)
                hero.heroClass == HeroClass.BLOXY -> Color(0xFFFFD54F)
                else -> Color(0xFFF2F5FA)
            }
            val startAng = if (hero.facingLeft) 105f else -75f
            val sweep = if (isScythe) 165f else 135f
            val arcW = tilePx * (if (isScythe) 1.38f else 0.98f)
            val arcH = tilePx * (if (isScythe) 1.18f else 0.86f)
            val arcLeft = hx + tilePx * (if (hero.facingLeft) (if (isScythe) -0.48f else -0.22f) else (if (isScythe) 0.10f else 0.24f))
            val arcTop = hy + tilePx * (if (isScythe) -0.10f else 0.04f)
            if (isScythe) {
                drawArc(
                    color = arcColor.copy(alpha = arcAlpha * 0.4f),
                    startAngle = startAng,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = Size(arcW, arcH),
                    style = Stroke(width = (tilePx * 0.22f).coerceAtLeast(6f), cap = StrokeCap.Round)
                )
            }
            drawArc(
                color = arcColor.copy(alpha = arcAlpha),
                startAngle = startAng,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(arcLeft, arcTop),
                size = Size(arcW, arcH),
                style = Stroke(width = (tilePx * (if (isScythe) 0.12f else 0.10f)).coerceAtLeast(3.5f), cap = StrokeCap.Round)
            )
            if (isScythe) {
                drawArc(
                    color = Color.White.copy(alpha = arcAlpha * 0.85f),
                    startAngle = startAng + 10f,
                    sweepAngle = sweep - 20f,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = Size(arcW, arcH),
                    style = Stroke(width = (tilePx * 0.045f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
                )
            }
        }

        // 7. Visual Effects (slashes, beams, projectiles, blasts)
        vfx.forEach { fx ->
            val t = (fx.age / fx.duration).coerceIn(0f, 1f)
            val col = Color(fx.colorHex).copy(alpha = 1f - t)
            val fxX = halfW + (fx.fromX + 0.5f - camX) * tilePx
            val fxY = halfH + (fx.fromY + 0.5f - camY) * tilePx
            val txX = halfW + (fx.toX + 0.5f - camX) * tilePx
            val txY = halfH + (fx.toY + 0.5f - camY) * tilePx
            when (fx.kind) {
                VfxKind.SLASH -> {
                    val r = tilePx * 0.4f
                    drawLine(col, Offset(txX - r, txY - r), Offset(txX + r, txY + r), strokeWidth = 5f * (1f - t) + 1f)
                    drawLine(col, Offset(txX + r * 0.6f, txY - r), Offset(txX - r * 0.6f, txY + r), strokeWidth = 3f)
                }
                VfxKind.PROJECTILE -> {
                    val px = fxX + (txX - fxX) * t
                    val py = fxY + (txY - fxY) * t
                    drawCircle(col.copy(alpha = 1f), radius = tilePx * 0.16f, center = Offset(px, py))
                }
                VfxKind.BEAM -> {
                    drawLine(col, Offset(fxX, fxY), Offset(txX, txY), strokeWidth = (10f * (1f - t)).coerceAtLeast(2f))
                }
                VfxKind.BLAST -> {
                    drawCircle(col, radius = tilePx * (0.4f + t * 1.4f), center = Offset(txX, txY))
                }
                VfxKind.SCYTHE_SWING -> {
                    val baseDeg = Math.toDegrees(atan2((txY - fxY).toDouble(), (txX - fxX).toDouble())).toFloat()
                    val rad = tilePx * (0.95f + t * 0.52f)
                    val topLeft = Offset(fxX - rad, fxY - rad)
                    val sz = Size(rad * 2f, rad * 2f)
                    val sweep = 155f * (0.45f + 0.55f * (1f - t * 0.4f))
                    val start = baseDeg - 85f + t * 28f
                    drawArc(
                        color = col.copy(alpha = (1f - t) * 0.42f),
                        startAngle = start,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = sz,
                        style = Stroke(width = (tilePx * 0.30f * (1f - t * 0.55f)).coerceAtLeast(4f), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = col.copy(alpha = (1f - t) * 0.95f),
                        startAngle = start + 6f,
                        sweepAngle = sweep - 12f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = sz,
                        style = Stroke(width = (tilePx * 0.13f * (1f - t * 0.5f)).coerceAtLeast(2.5f), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = (1f - t) * 0.9f),
                        startAngle = start + 14f,
                        sweepAngle = (sweep - 28f).coerceAtLeast(20f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = sz,
                        style = Stroke(width = (tilePx * 0.045f * (1f - t * 0.4f)).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                    )
                }
                VfxKind.LEVEL_UP, VfxKind.SPARK, VfxKind.HEAL -> {
                    drawCircle(
                        col,
                        radius = tilePx * (0.25f + t * 0.9f),
                        center = Offset(txX, txY),
                        style = Stroke(width = 3.5f)
                    )
                }
            }
        }

        // 8. Floating Combat Numbers
        drawIntoCanvas { canvas ->
            floatingTexts.forEach { ft ->
                val alpha = ((1f - ft.age / 0.95f) * 255).toInt().coerceIn(0, 255)
                val sx = halfW + (ft.x + 0.5f - camX) * tilePx
                val sy = halfH + (ft.y + 0.25f - camY) * tilePx
                textPaint.color = ft.colorHex.toInt()
                textPaint.alpha = alpha
                textPaint.textSize = if (ft.isCrit) (tilePx * 0.44f).coerceAtLeast(20f) else (tilePx * 0.34f).coerceAtLeast(15f)
                canvas.nativeCanvas.drawText(ft.text, sx, sy, textPaint)
            }
        }
    }
}
