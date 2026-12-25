package com.example.ui.sprites

import android.graphics.Bitmap
import com.example.game.model.Region
import com.example.game.model.Tile
import kotlin.math.abs

/**
 * High-detail 32x32 procedural pixel-art tile renderer inspired by classic / Shattered Pixel Dungeon.
 * Uses true running-bond brick masonry, recessed mortar, beveled flagstones, cracked stone variants,
 * arched plank-and-iron oak doors, 3D stepped staircases, caustic water, layered grass, and ornate props.
 */
object ProceduralTileArt {

    private const val S = 32

    private data class RichPalette(
        val wallCapTop: Int,
        val wallCapEdge: Int,
        val wallCornice: Int,
        val wallBrick: Int,
        val wallBrickAlt: Int,
        val wallMortar: Int,
        val wallBase: Int,
        val wallAccent: Int,
        val wallAccentDark: Int,
        val floorA: Int,
        val floorB: Int,
        val floorMortar: Int,
        val floorHighlight: Int,
        val floorSpecial: Int,
        val floorSpecialTrim: Int,
        val waterDeep: Int,
        val waterMid: Int,
        val waterCaustic: Int,
        val waterGlint: Int,
        val grassRoot: Int,
        val grassDark: Int,
        val grassMid: Int,
        val grassLight: Int,
        val grassTip: Int,
        val doorStone: Int,
        val doorStoneHi: Int,
        val doorWood: Int,
        val doorWoodDark: Int,
        val doorWoodHi: Int,
        val iron: Int,
        val ironHi: Int,
        val gold: Int,
        val goldDark: Int,
        val flowerColor: Int
    )

    private fun pal(region: Region): RichPalette = when (region) {
        Region.SEWERS -> RichPalette(
            wallCapTop = 0xFF1F2B28.toInt(),
            wallCapEdge = 0xFF314540.toInt(),
            wallCornice = 0xFF8AA896.toInt(),
            wallBrick = 0xFF567363.toInt(),
            wallBrickAlt = 0xFF476355.toInt(),
            wallMortar = 0xFF18241F.toInt(),
            wallBase = 0xFF283831.toInt(),
            wallAccent = 0xFF4CC458.toInt(),      // lush wet moss vines
            wallAccentDark = 0xFF24662C.toInt(),
            floorA = 0xFF708064.toInt(),          // authentic damp olive flagstones
            floorB = 0xFF606F55.toInt(),
            floorMortar = 0xFF2F3A28.toInt(),
            floorHighlight = 0xFF93A682.toInt(),
            floorSpecial = 0xFF879976.toInt(),
            floorSpecialTrim = 0xFFB8C9A3.toInt(),
            waterDeep = 0xFF0E3F54.toInt(),
            waterMid = 0xFF196E8C.toInt(),
            waterCaustic = 0xFF38A8C9.toInt(),
            waterGlint = 0xFFB5F7FF.toInt(),
            grassRoot = 0xFF1C3B1A.toInt(),
            grassDark = 0xFF235E24.toInt(),
            grassMid = 0xFF3B9939.toInt(),
            grassLight = 0xFF72CF4C.toInt(),
            grassTip = 0xFFBCF774.toInt(),
            doorStone = 0xFF596E64.toInt(),
            doorStoneHi = 0xFF8BA396.toInt(),
            doorWood = 0xFF8F5A30.toInt(),
            doorWoodDark = 0xFF4F2E14.toInt(),
            doorWoodHi = 0xFFBA7C47.toInt(),
            iron = 0xFF4B545E.toInt(),
            ironHi = 0xFF9AA7B5.toInt(),
            gold = 0xFFFFD15C.toInt(),
            goldDark = 0xFFB37417.toInt(),
            flowerColor = 0xFFFFFFFF.toInt()
        )
        Region.PRISON -> RichPalette(
            wallCapTop = 0xFF242129.toInt(),
            wallCapEdge = 0xFF3B3642.toInt(),
            wallCornice = 0xFF9E948F.toInt(),
            wallBrick = 0xFF6E6563.toInt(),
            wallBrickAlt = 0xFF5C5452.toInt(),
            wallMortar = 0xFF1A161D.toInt(),
            wallBase = 0xFF2E2A30.toInt(),
            wallAccent = 0xFF8F99A8.toInt(),      // riveted iron shackles/bars
            wallAccentDark = 0xFF414752.toInt(),
            floorA = 0xFF736B66.toInt(),
            floorB = 0xFF615A56.toInt(),
            floorMortar = 0xFF2E2927.toInt(),
            floorHighlight = 0xFF9C918A.toInt(),
            floorSpecial = 0xFF8A7F78.toInt(),
            floorSpecialTrim = 0xFFC2B5AC.toInt(),
            waterDeep = 0xFF143145.toInt(),
            waterMid = 0xFF225270.toInt(),
            waterCaustic = 0xFF3F84AD.toInt(),
            waterGlint = 0xFFACE0FF.toInt(),
            grassRoot = 0xFF26331B.toInt(),
            grassDark = 0xFF364F24.toInt(),
            grassMid = 0xFF527D34.toInt(),
            grassLight = 0xFF87BA4A.toInt(),
            grassTip = 0xFFC2E87B.toInt(),
            doorStone = 0xFF665F5D.toInt(),
            doorStoneHi = 0xFF9E9591.toInt(),
            doorWood = 0xFF73482B.toInt(),
            doorWoodDark = 0xFF3D2313.toInt(),
            doorWoodHi = 0xFF9C6842.toInt(),
            iron = 0xFF4E5461.toInt(),
            ironHi = 0xFFABB5C7.toInt(),
            gold = 0xFFFFC954.toInt(),
            goldDark = 0xFFAD7117.toInt(),
            flowerColor = 0xFFFFE57F.toInt()
        )
        Region.CAVES -> RichPalette(
            wallCapTop = 0xFF2E1D13.toInt(),
            wallCapEdge = 0xFF4A2F1F.toInt(),
            wallCornice = 0xFFBA7C52.toInt(),
            wallBrick = 0xFF825236.toInt(),
            wallBrickAlt = 0xFF6E432A.toInt(),
            wallMortar = 0xFF21130A.toInt(),
            wallBase = 0xFF3B2214.toInt(),
            wallAccent = 0xFFFFCA45.toInt(),      // sparkling gold ore veins
            wallAccentDark = 0xFFB06D10.toInt(),
            floorA = 0xFF805D44.toInt(),
            floorB = 0xFF6E4E38.toInt(),
            floorMortar = 0xFF382418.toInt(),
            floorHighlight = 0xFFAB7F60.toInt(),
            floorSpecial = 0xFF996F51.toInt(),
            floorSpecialTrim = 0xFFD9B266.toInt(),
            waterDeep = 0xFF12384A.toInt(),
            waterMid = 0xFF1F637D.toInt(),
            waterCaustic = 0xFF3E9AB8.toInt(),
            waterGlint = 0xFF9EEFFF.toInt(),
            grassRoot = 0xFF263317.toInt(),
            grassDark = 0xFF3B5720.toInt(),
            grassMid = 0xFF5D8A30.toInt(),
            grassLight = 0xFF98CC47.toInt(),
            grassTip = 0xFFD3F277.toInt(),
            doorStone = 0xFF70482F.toInt(),
            doorStoneHi = 0xFFAD7450.toInt(),
            doorWood = 0xFF8C4E24.toInt(),
            doorWoodDark = 0xFF4D280F.toInt(),
            doorWoodHi = 0xFFBA713A.toInt(),
            iron = 0xFF594E47.toInt(),
            ironHi = 0xFFC2B2A3.toInt(),
            gold = 0xFFFFD04F.toInt(),
            goldDark = 0xFFB07213.toInt(),
            flowerColor = 0xFFFFF59D.toInt()
        )
        Region.CITY -> RichPalette(
            wallCapTop = 0xFF1C2138.toInt(),
            wallCapEdge = 0xFF2F385C.toInt(),
            wallCornice = 0xFF9BA8E0.toInt(),
            wallBrick = 0xFF5F6DA6.toInt(),
            wallBrickAlt = 0xFF4F5C8F.toInt(),
            wallMortar = 0xFF15192B.toInt(),
            wallBase = 0xFF262D4A.toInt(),
            wallAccent = 0xFFFFD85E.toInt(),      // dwarven gilded filigree
            wallAccentDark = 0xFFAB7A18.toInt(),
            floorA = 0xFF7178A1.toInt(),
            floorB = 0xFF60668C.toInt(),
            floorMortar = 0xFF2E324D.toInt(),
            floorHighlight = 0xFF9CA4D1.toInt(),
            floorSpecial = 0xFF8A92C4.toInt(),
            floorSpecialTrim = 0xFFFFD85E.toInt(),
            waterDeep = 0xFF162C54.toInt(),
            waterMid = 0xFF265191.toInt(),
            waterCaustic = 0xFF4C86D4.toInt(),
            waterGlint = 0xFFBAE0FF.toInt(),
            grassRoot = 0xFF163826.toInt(),
            grassDark = 0xFF1E5738.toInt(),
            grassMid = 0xFF328C5C.toInt(),
            grassLight = 0xFF64CF90.toInt(),
            grassTip = 0xFFA6FFCA.toInt(),
            doorStone = 0xFF535E8F.toInt(),
            doorStoneHi = 0xFF92A0DB.toInt(),
            doorWood = 0xFF7A4133.toInt(),
            doorWoodDark = 0xFF401E17.toInt(),
            doorWoodHi = 0xFFAB6350.toInt(),
            iron = 0xFF5A617A.toInt(),
            ironHi = 0xFFBCC4E0.toInt(),
            gold = 0xFFFFDE6B.toInt(),
            goldDark = 0xFFB0811A.toInt(),
            flowerColor = 0xFF80D8FF.toInt()
        )
        Region.HALLS -> RichPalette(
            wallCapTop = 0xFF260D15.toInt(),
            wallCapEdge = 0xFF421724.toInt(),
            wallCornice = 0xFFC45265.toInt(),
            wallBrick = 0xFF7D2E3D.toInt(),
            wallBrickAlt = 0xFF662230.toInt(),
            wallMortar = 0xFF17050A.toInt(),
            wallBase = 0xFF300D16.toInt(),
            wallAccent = 0xFFFF6D3B.toInt(),      // glowing magma fissures
            wallAccentDark = 0xFFA6220A.toInt(),
            floorA = 0xFF613640.toInt(),
            floorB = 0xFF4F2A33.toInt(),
            floorMortar = 0xFF240E13.toInt(),
            floorHighlight = 0xFF8C515E.toInt(),
            floorSpecial = 0xFF7D3D4A.toInt(),
            floorSpecialTrim = 0xFFFF7D4D.toInt(),
            waterDeep = 0xFF801B0D.toInt(),       // molten lava rivers!
            waterMid = 0xFFD9441E.toInt(),
            waterCaustic = 0xFFFF9126.toInt(),
            waterGlint = 0xFFFFEC85.toInt(),
            grassRoot = 0xFF2E1A14.toInt(),
            grassDark = 0xFF472A1E.toInt(),
            grassMid = 0xFF75422B.toInt(),
            grassLight = 0xFFB8673B.toInt(),
            grassTip = 0xFFFFA85E.toInt(),
            doorStone = 0xFF692632.toInt(),
            doorStoneHi = 0xFFAD4758.toInt(),
            doorWood = 0xFF5C2824.toInt(),
            doorWoodDark = 0xFF30100E.toInt(),
            doorWoodHi = 0xFF8C413A.toInt(),
            iron = 0xFF4A3B40.toInt(),
            ironHi = 0xFFA38890.toInt(),
            gold = 0xFFFF9B42.toInt(),
            goldDark = 0xFFA63E0E.toInt(),
            flowerColor = 0xFFFF8A65.toInt()
        )
        Region.CASTLE -> RichPalette(
            wallCapTop = 0xFF1F2338.toInt(),
            wallCapEdge = 0xFF363D5E.toInt(),
            wallCornice = 0xFFACB6E0.toInt(),
            wallBrick = 0xFF6A74A3.toInt(),
            wallBrickAlt = 0xFF58618C.toInt(),
            wallMortar = 0xFF151829.toInt(),
            wallBase = 0xFF2A2F4A.toInt(),
            wallAccent = 0xFFFFDC54.toInt(),      // royal gold trim
            wallAccentDark = 0xFFAD7D16.toInt(),
            floorA = 0xFF8C92B0.toInt(),          // polished marble slabs
            floorB = 0xFF7A809E.toInt(),
            floorMortar = 0xFF434863.toInt(),
            floorHighlight = 0xFFB8BFE0.toInt(),
            floorSpecial = 0xFFBD2A43.toInt(),    // royal crimson carpet
            floorSpecialTrim = 0xFFFFDC54.toInt(),
            waterDeep = 0xFF12366E.toInt(),
            waterMid = 0xFF2162C2.toInt(),
            waterCaustic = 0xFF4D94F0.toInt(),
            waterGlint = 0xFFC7EAFF.toInt(),
            grassRoot = 0xFF183D22.toInt(),
            grassDark = 0xFF205E32.toInt(),
            grassMid = 0xFF359952.toInt(),
            grassLight = 0xFF6CE07E.toInt(),
            grassTip = 0xFFB3FFB3.toInt(),
            doorStone = 0xFF5E6894.toInt(),
            doorStoneHi = 0xFF9EA8D6.toInt(),
            doorWood = 0xFF824D2B.toInt(),
            doorWoodDark = 0xFF452410.toInt(),
            doorWoodHi = 0xFFB57245.toInt(),
            iron = 0xFF596075.toInt(),
            ironHi = 0xFFC7CFE6.toInt(),
            gold = 0xFFFFDF5E.toInt(),
            goldDark = 0xFFB08016.toInt(),
            flowerColor = 0xFFFFEB3B.toInt()
        )
    }

    fun buildTile(region: Region, tile: Tile, variant: Int = 0, isWallFront: Boolean = true): Bitmap {
        val p = pal(region)
        val v = variant and 3
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        when (tile) {
            Tile.WALL, Tile.SECRET_DOOR, Tile.EMPTY -> {
                if (isWallFront) drawBrickWall(bmp, p, region, v, hasTorch = false)
                else drawWallCap(bmp, p, v)
            }
            Tile.WALL_DECO -> {
                if (isWallFront) drawBrickWall(bmp, p, region, v, hasTorch = true)
                else drawWallCap(bmp, p, v)
            }
            Tile.FLOOR, Tile.TRAP_HIDDEN -> drawFlagstoneFloor(bmp, p, v)
            Tile.FLOOR_SPECIAL, Tile.PEDESTAL -> drawSpecialFloor(bmp, p, region)
            Tile.DOOR, Tile.BARRICADE -> drawDoorClosed(bmp, p, locked = false)
            Tile.LOCKED_DOOR -> drawDoorClosed(bmp, p, locked = true)
            Tile.OPEN_DOOR -> drawDoorOpen(bmp, p)
            Tile.ENTRANCE -> drawStairsUp(bmp, p)
            Tile.EXIT -> drawStairsDown(bmp, p)
            Tile.WATER -> drawWater(bmp, p, v, isLava = region == Region.HALLS)
            Tile.GRASS -> drawGrass(bmp, p, v, tall = false)
            Tile.HIGH_GRASS -> drawGrass(bmp, p, v, tall = true)
            Tile.EMBERS -> drawEmbers(bmp, p, v)
            Tile.CHASM -> drawChasm(bmp, p, v)
            Tile.ALCHEMY -> drawAlchemy(bmp, p)
            Tile.TRAP_VISIBLE, Tile.TRAP_TRIGGERED -> drawTrap(bmp, p, triggered = tile == Tile.TRAP_TRIGGERED)
            Tile.STATUE -> drawStatue(bmp, p, region)
        }
        return bmp
    }

    fun buildProp(kind: String): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        when (kind) {
            "chest" -> drawChest(bmp, locked = false)
            "chest_locked" -> drawChest(bmp, locked = true)
            "bones" -> drawBones(bmp)
            else -> drawChest(bmp, locked = false)
        }
        return bmp
    }

    // -------------------------------------------------------------------------
    // WALLS: Interior top cap vs authentic 2.5D running-bond brick wall facade
    // -------------------------------------------------------------------------

    private fun drawWallCap(bmp: Bitmap, p: RichPalette, v: Int) {
        fill(bmp, 0, 0, S, S, p.wallCapTop)
        // Subtle chiseled stone roof block seams
        for (y in 0 until S) {
            for (x in 0 until S) {
                val n = hash(x, y, 11 + v)
                if (n == 0) bmp.setPixel(x, y, shift(p.wallCapTop, 8))
                else if (n == 1) bmp.setPixel(x, y, shift(p.wallCapTop, -8))
            }
        }
        // Subtle inner stone grid lines so wall mass has architectural texture
        val splitY = 15
        val splitX = if (v % 2 == 0) 14 else 18
        for (x in 0 until S) {
            bmp.setPixel(x, splitY, shift(p.wallCapTop, -10))
            bmp.setPixel(x, splitY + 1, shift(p.wallCapEdge, -6))
        }
        for (y in 0 until splitY) bmp.setPixel(splitX, y, shift(p.wallCapTop, -10))
        val splitX2 = (splitX + 16) % S
        for (y in splitY + 1 until S) bmp.setPixel(splitX2, y, shift(p.wallCapTop, -10))
        // Tiny bevel near outer frame edges
        rectOutline(bmp, 0, 0, S, S, shift(p.wallCapTop, -6))
    }

    private fun drawBrickWall(bmp: Bitmap, p: RichPalette, region: Region, v: Int, hasTorch: Boolean) {
        // 1. Dark recessed top cap (y = 0..6)
        fill(bmp, 0, 0, S, 7, p.wallCapTop)
        for (y in 0..6) {
            for (x in 0 until S) {
                val h = hash(x, y, 3 + v)
                if (h == 0) bmp.setPixel(x, y, shift(p.wallCapTop, 10))
                else if (h == 1) bmp.setPixel(x, y, shift(p.wallCapTop, -9))
            }
        }
        // Crisp 3D overhang lip / cornice (y = 7..8)
        hline(bmp, 0, S - 1, 6, p.wallCapEdge)
        hline(bmp, 0, S - 1, 7, p.wallCornice)
        hline(bmp, 0, S - 1, 8, shift(p.wallCornice, -20))
        hline(bmp, 0, S - 1, 9, p.wallMortar)

        // 2. Three staggered courses of true running-bond bricks (y = 10..29)
        fill(bmp, 0, 10, S, 22, p.wallMortar)
        val courses = listOf(
            Triple(10, 15, listOf(0 to 10, 12 to 22, 24 to 31)),
            Triple(17, 22, listOf(0 to 5, 7 to 17, 19 to 28, 30 to 31)),
            Triple(24, 29, listOf(0 to 11, 13 to 24, 26 to 31))
        )
        courses.forEachIndexed { ci, (y0, y1, spans) ->
            spans.forEachIndexed { bi, (x0, x1) ->
                val base = if ((ci + bi + v) % 3 == 0) p.wallBrickAlt else p.wallBrick
                val jitter = ((hash(ci * 7 + bi, v, 99) % 15) - 7)
                drawSingleBrick(bmp, x0, y0, x1, y1, shift(base, jitter), p.wallMortar, ci * 13 + bi + v)
            }
        }

        // 3. Heavy grounded plinth / drop shadow base (y = 30..31)
        hline(bmp, 0, S - 1, 30, p.wallBase)
        hline(bmp, 0, S - 1, 31, shift(p.wallMortar, -8))

        // 4. Region-specific handcrafted architectural details!
        if (!hasTorch) {
            when (v) {
                1 -> {
                    // Weathered diagonal brick crack
                    val cx = 9 + (region.ordinal % 3) * 5
                    plot(bmp, cx, 11, p.wallMortar)
                    plot(bmp, cx + 1, 12, p.wallMortar)
                    plot(bmp, cx + 1, 13, p.wallMortar)
                    plot(bmp, cx + 2, 14, p.wallMortar)
                    plot(bmp, cx + 2, 15, p.wallMortar)
                    plot(bmp, cx + 3, 18, p.wallMortar)
                    plot(bmp, cx + 4, 19, p.wallMortar)
                    // Highlight beside crack
                    plot(bmp, cx + 1, 11, shift(p.wallBrick, 24))
                    plot(bmp, cx + 2, 13, shift(p.wallBrick, 22))
                }
                2 -> when (region) {
                    Region.SEWERS -> drawMossVine(bmp, p, 4, 8, 12)
                    Region.PRISON -> drawShackle(bmp, p, 14, 17)
                    Region.CAVES -> drawOreCluster(bmp, p, 12, 19)
                    Region.CITY, Region.CASTLE -> drawGoldTrim(bmp, p, 13, 18)
                    Region.HALLS -> drawMagmaVein(bmp, p, 11, 10)
                }
                3 -> when (region) {
                    Region.SEWERS -> {
                        // Small rusty sewer drain grate on lower bricks
                        drawIronGrate(bmp, p, 10, 18, 12, 9)
                        drawMossVine(bmp, p, 24, 8, 9)
                    }
                    Region.PRISON -> drawIronGrate(bmp, p, 9, 13, 14, 10)
                    Region.CAVES -> drawOreCluster(bmp, p, 20, 12)
                    Region.CITY, Region.CASTLE -> {
                        // Carved diamond relief inlay
                        plot(bmp, 15, 19, p.wallAccent); plot(bmp, 16, 19, p.wallAccent)
                        plot(bmp, 14, 20, p.wallAccentDark); plot(bmp, 15, 20, 0xFFFFF4C2.toInt())
                        plot(bmp, 16, 20, p.wallAccent); plot(bmp, 17, 20, p.wallAccentDark)
                        plot(bmp, 15, 21, p.wallAccentDark); plot(bmp, 16, 21, p.wallAccentDark)
                    }
                    Region.HALLS -> drawMagmaVein(bmp, p, 22, 16)
                }
            }
        } else {
            // Ornate wrought-iron torch sconce & wooden torch (animated flame drawn in DungeonCanvas)
            drawWallTorchSconce(bmp, p)
        }
    }

    private fun drawSingleBrick(bmp: Bitmap, x0: Int, y0: Int, x1: Int, y1: Int, col: Int, mortar: Int, seed: Int) {
        val hi = shift(col, 24)
        val lo = shift(col, -22)
        for (y in y0..y1) {
            for (x in x0..x1) {
                var c = col
                if (y == y0) c = hi
                else if (y == y1) c = lo
                else if (x == x0 && x0 > 0) c = shift(col, 14)
                else if (x == x1 && x1 < S - 1) c = shift(col, -14)
                else {
                    val h = hash(x, y, seed)
                    if (h == 0) c = shift(col, 10)
                    else if (h == 1) c = shift(col, -10)
                }
                // Slightly chipped corner pixels for organic pixel-art feel
                if ((x == x0 && y == y0 && x0 > 0) || (x == x1 && y == y1 && x1 < S - 1)) {
                    c = mortar
                }
                bmp.setPixel(x, y, c)
            }
        }
    }

    private fun drawMossVine(bmp: Bitmap, p: RichPalette, x: Int, yStart: Int, len: Int) {
        for (i in 0 until len) {
            val y = yStart + i
            if (y >= S - 1) break
            val ox = if (i % 3 == 0) 0 else if (i % 3 == 1) 1 else -1
            plot(bmp, x + ox, y, p.wallAccentDark)
            if (i % 2 == 0) plot(bmp, x + ox + 1, y, p.wallAccent)
            if (i == 1 || i == 4) plot(bmp, x + ox, y, shift(p.wallAccent, 28))
        }
        plot(bmp, x - 1, yStart, p.wallAccent)
        plot(bmp, x + 2, yStart + 1, p.wallAccentDark)
    }

    private fun drawShackle(bmp: Bitmap, p: RichPalette, x: Int, y: Int) {
        // Wall iron mount plate
        fill(bmp, x, y, 5, 4, p.iron)
        plot(bmp, x + 1, y + 1, p.ironHi)
        plot(bmp, x + 3, y + 1, p.ironHi)
        // Hanging iron ring
        for (dx in 0..4) plot(bmp, x + dx, y + 4, p.iron)
        plot(bmp, x, y + 5, p.iron); plot(bmp, x + 4, y + 5, p.iron)
        plot(bmp, x, y + 6, p.ironHi); plot(bmp, x + 4, y + 6, p.iron)
        plot(bmp, x + 1, y + 7, p.iron); plot(bmp, x + 2, y + 7, p.iron); plot(bmp, x + 3, y + 7, p.iron)
        plot(bmp, x + 1, y + 8, p.wallMortar); plot(bmp, x + 2, y + 8, p.wallMortar); plot(bmp, x + 3, y + 8, p.wallMortar)
    }

    private fun drawOreCluster(bmp: Bitmap, p: RichPalette, x: Int, y: Int) {
        val bright = shift(p.wallAccent, 40)
        plot(bmp, x, y, p.wallAccentDark); plot(bmp, x + 1, y, p.wallAccent)
        plot(bmp, x + 2, y + 1, bright); plot(bmp, x + 1, y + 1, p.wallAccent)
        plot(bmp, x + 3, y + 2, p.wallAccentDark); plot(bmp, x + 2, y + 2, p.wallAccent)
        plot(bmp, x - 1, y + 2, p.wallAccent); plot(bmp, x, y + 3, bright)
    }

    private fun drawGoldTrim(bmp: Bitmap, p: RichPalette, x: Int, y: Int) {
        fill(bmp, x, y, 6, 4, p.wallAccentDark)
        fill(bmp, x + 1, y + 1, 4, 2, p.wallAccent)
        plot(bmp, x + 1, y + 1, 0xFFFFF4C2.toInt())
        hline(bmp, 0, S - 1, 9, p.wallAccentDark)
        hline(bmp, 0, S - 1, 29, p.wallAccentDark)
    }

    private fun drawMagmaVein(bmp: Bitmap, p: RichPalette, x: Int, y: Int) {
        val hot = 0xFFFFE57F.toInt()
        plot(bmp, x, y, p.wallAccentDark); plot(bmp, x + 1, y + 1, p.wallAccent)
        plot(bmp, x + 1, y + 2, hot); plot(bmp, x + 2, y + 3, p.wallAccent)
        plot(bmp, x + 3, y + 4, p.wallAccentDark); plot(bmp, x + 2, y + 4, p.wallAccent)
        plot(bmp, x + 3, y + 5, hot); plot(bmp, x + 4, y + 6, p.wallAccentDark)
    }

    private fun drawIronGrate(bmp: Bitmap, p: RichPalette, x: Int, y: Int, w: Int, h: Int) {
        fill(bmp, x, y, w, h, p.wallMortar)
        rectOutline(bmp, x, y, w, h, p.iron)
        for (bx in x + 2 until x + w - 1 step 3) {
            vline(bmp, bx, y + 1, y + h - 2, p.iron)
            plot(bmp, bx, y + 1, p.ironHi)
        }
        hline(bmp, x + 1, x + w - 2, y + h / 2, p.iron)
    }

    private fun drawWallTorchSconce(bmp: Bitmap, p: RichPalette) {
        // Iron mounting plate
        fill(bmp, 13, 18, 6, 8, p.wallMortar)
        fill(bmp, 14, 19, 4, 6, p.iron)
        plot(bmp, 14, 19, p.ironHi); plot(bmp, 17, 19, p.ironHi)
        // Wooden torch shaft
        fill(bmp, 14, 12, 4, 8, p.doorWoodDark)
        vline(bmp, 15, 12, 18, p.doorWood)
        vline(bmp, 16, 12, 18, p.doorWoodHi)
        // Iron cup bracket
        fill(bmp, 12, 16, 8, 2, p.iron)
        hline(bmp, 13, 18, 16, p.ironHi)
        // Glowing ember base of flame
        fill(bmp, 13, 9, 6, 4, 0xFFFF6D00.toInt())
        fill(bmp, 14, 8, 4, 4, 0xFFFFD04F.toInt())
        fill(bmp, 15, 9, 2, 2, 0xFFFFFFCC.toInt())
    }

    // -------------------------------------------------------------------------
    // FLOORS: 4 rich flagstone variants + ornate special / castle carpet tile
    // -------------------------------------------------------------------------

    private fun drawFlagstoneFloor(bmp: Bitmap, p: RichPalette, v: Int) {
        fill(bmp, 0, 0, S, S, p.floorMortar)
        // 4 distinct tile slab layouts so rooms never look tiled/repetitive!
        val slabs = when (v) {
            0 -> listOf(
                intArrayOf(1, 1, 15, 14),
                intArrayOf(17, 1, 30, 14),
                intArrayOf(1, 16, 9, 30),
                intArrayOf(11, 16, 23, 30),
                intArrayOf(25, 16, 30, 30)
            )
            1 -> listOf(
                intArrayOf(1, 1, 18, 17),
                intArrayOf(20, 1, 30, 11),
                intArrayOf(20, 13, 30, 30),
                intArrayOf(1, 19, 18, 30)
            )
            2 -> listOf(
                intArrayOf(1, 1, 10, 14),
                intArrayOf(12, 1, 30, 14),
                intArrayOf(1, 16, 15, 30),
                intArrayOf(17, 16, 30, 30)
            )
            else -> listOf(
                intArrayOf(1, 1, 30, 12),
                intArrayOf(1, 14, 14, 30),
                intArrayOf(16, 14, 30, 30)
            )
        }
        slabs.forEachIndexed { idx, s ->
            val col = if ((idx + v) % 2 == 0) p.floorA else p.floorB
            val jitter = ((hash(idx * 17, v, 53) % 9) - 4)
            drawFlagSlab(bmp, s[0], s[1], s[2], s[3], shift(col, jitter), p.floorMortar, idx + v * 7)
        }
        // Extra organic details per variant
        when (v) {
            1 -> {
                // Crisp diagonal hairline crack
                plot(bmp, 6, 4, p.floorMortar); plot(bmp, 7, 5, p.floorMortar)
                plot(bmp, 8, 6, p.floorMortar); plot(bmp, 9, 7, p.floorMortar)
                plot(bmp, 9, 8, p.floorMortar); plot(bmp, 10, 9, p.floorMortar)
                plot(bmp, 11, 10, p.floorMortar)
                plot(bmp, 7, 4, p.floorHighlight); plot(bmp, 8, 5, p.floorHighlight)
            }
            2 -> {
                // Tiny scattered pebbles & mortar grit
                plot(bmp, 11, 15, shift(p.floorHighlight, 10))
                plot(bmp, 16, 15, p.floorHighlight)
                plot(bmp, 4, 24, p.floorMortar); plot(bmp, 5, 24, shift(p.floorA, 18))
                plot(bmp, 24, 6, p.floorMortar); plot(bmp, 25, 7, shift(p.floorA, -12))
                plot(bmp, 27, 25, shift(p.floorHighlight, 6))
            }
            3 -> {
                // Chipped corner bevel + subtle moss/dust fleck
                plot(bmp, 14, 12, p.floorMortar); plot(bmp, 15, 13, p.floorMortar)
                plot(bmp, 2, 2, shift(p.floorHighlight, 12))
                plot(bmp, 17, 15, shift(p.floorHighlight, 10))
            }
        }
    }

    private fun drawFlagSlab(bmp: Bitmap, x0: Int, y0: Int, x1: Int, y1: Int, col: Int, mortar: Int, seed: Int) {
        val hi = shift(col, 15)
        val lo = shift(col, -14)
        for (y in y0..y1) {
            for (x in x0..x1) {
                var c = col
                if (y == y0) c = hi
                else if (x == x0) c = shift(col, 10)
                else if (y == y1) c = lo
                else if (x == x1) c = shift(col, -10)
                else {
                    val h = hash(x, y, seed)
                    if (h == 0) c = shift(col, 7)
                    else if (h == 1) c = shift(col, -7)
                }
                if ((x == x0 && y == y0) || (x == x1 && y == y0) || (x == x0 && y == y1) || (x == x1 && y == y1)) {
                    c = mortar
                }
                bmp.setPixel(x, y, c)
            }
        }
    }

    private fun drawSpecialFloor(bmp: Bitmap, p: RichPalette, region: Region) {
        if (region == Region.CASTLE) {
            // Plush crimson royal carpet with gilded gold fringe & diamond centerpiece!
            fill(bmp, 0, 0, S, S, p.floorSpecial)
            for (y in 0 until S) for (x in 0 until S) {
                if ((x + y) % 4 == 0) bmp.setPixel(x, y, shift(p.floorSpecial, -10))
            }
            rectOutline(bmp, 1, 1, S - 2, S - 2, p.floorSpecialTrim)
            rectOutline(bmp, 3, 3, S - 6, S - 6, shift(p.floorSpecial, -28))
            // Center gold diamond medallion
            for (d in -6..6) {
                val w = 6 - abs(d)
                hline(bmp, 16 - w, 15 + w, 16 + d, if (abs(d) == 6 || w == 0) p.floorSpecialTrim else shift(p.floorSpecial, 20))
                plot(bmp, 16 - w, 16 + d, p.floorSpecialTrim)
                plot(bmp, 15 + w, 16 + d, p.floorSpecialTrim)
            }
            fill(bmp, 15, 15, 2, 2, 0xFFFFF4C2.toInt())
        } else {
            // Ornate carved stone shop / pedestal medallion tile
            fill(bmp, 0, 0, S, S, p.floorMortar)
            drawFlagSlab(bmp, 1, 1, 30, 30, p.floorSpecial, p.floorMortar, 77)
            rectOutline(bmp, 4, 4, 24, 24, p.floorSpecialTrim)
            rectOutline(bmp, 5, 5, 22, 22, p.floorMortar)
            for (d in -7..7) {
                val w = 7 - abs(d)
                plot(bmp, 16 - w, 16 + d, p.floorSpecialTrim)
                plot(bmp, 15 + w, 16 + d, p.floorSpecialTrim)
            }
            fill(bmp, 14, 14, 4, 4, shift(p.floorSpecialTrim, 20))
            fill(bmp, 15, 15, 2, 2, p.floorMortar)
        }
    }

    // -------------------------------------------------------------------------
    // DOORS: Authentic Pixel Dungeon arched stone frame + planked oak + iron
    // -------------------------------------------------------------------------

    private fun drawDoorClosed(bmp: Bitmap, p: RichPalette, locked: Boolean) {
        drawFlagstoneFloor(bmp, p, 0)
        // Heavy carved stone top lintel & side jambs
        fill(bmp, 0, 0, S, 7, p.wallCapTop)
        hline(bmp, 0, S - 1, 6, p.wallCapEdge)
        fill(bmp, 0, 7, 5, 23, p.doorStone)
        fill(bmp, 27, 7, 5, 23, p.doorStone)
        vline(bmp, 4, 7, 29, p.doorStoneHi)
        vline(bmp, 27, 7, 29, p.doorStoneHi)
        // Keystone arch lintel above door
        fill(bmp, 4, 4, 24, 4, p.doorStone)
        hline(bmp, 4, 27, 4, p.doorStoneHi)
        fill(bmp, 13, 3, 6, 5, p.doorStoneHi)
        rectOutline(bmp, 13, 3, 6, 5, p.wallMortar)
        // Inner dark door frame shadow
        rectOutline(bmp, 5, 8, 22, 22, p.wallMortar)

        // Recessed 5 vertical oak planks with realistic wood grain
        val plankBounds = listOf(6..9, 10..13, 14..17, 18..21, 22..25)
        plankBounds.forEachIndexed { pi, xr ->
            val tone = if (pi % 2 == 0) p.doorWood else shift(p.doorWood, -10)
            for (y in 9..28) {
                for (x in xr) {
                    var c = tone
                    if (x == xr.first) c = shift(p.doorWoodHi, -6)
                    else if (x == xr.last) c = p.doorWoodDark
                    else if (hash(x, y, 40 + pi) == 0) c = shift(tone, -14)
                    else if (hash(x, y, 41 + pi) == 1) c = shift(tone, 12)
                    bmp.setPixel(x, y, c)
                }
            }
        }
        // Bottom door threshold shadow
        hline(bmp, 6, 25, 29, p.wallMortar)
        hline(bmp, 5, 26, 30, shift(p.floorMortar, -10))

        // Two forged wrought-iron horizontal hinge straps with steel rivets
        listOf(12, 24).forEach { hy ->
            fill(bmp, 6, hy, 20, 3, p.iron)
            hline(bmp, 6, 25, hy, p.ironHi)
            hline(bmp, 6, 25, hy + 2, shift(p.iron, -22))
            listOf(8, 13, 18, 23).forEach { rx ->
                plot(bmp, rx, hy + 1, 0xFFE6EDF7.toInt())
            }
        }

        if (locked) {
            // Heavy diagonal iron chains across the door
            for (i in 0..17) {
                plot(bmp, 7 + i, 10 + i, p.ironHi)
                plot(bmp, 8 + i, 10 + i, p.iron)
                plot(bmp, 24 - i, 10 + i, p.ironHi)
                plot(bmp, 23 - i, 10 + i, p.iron)
            }
            // Big chunky gleaming golden padlock in the center!
            fill(bmp, 12, 16, 8, 7, p.wallMortar)
            fill(bmp, 13, 17, 6, 5, p.gold)
            hline(bmp, 13, 18, 17, 0xFFFFF4C2.toInt())
            hline(bmp, 13, 18, 21, p.goldDark)
            // Padlock keyhole
            plot(bmp, 15, 19, p.wallMortar); plot(bmp, 16, 19, p.wallMortar)
            plot(bmp, 15, 20, p.wallMortar)
            // Padlock shackle arch
            hline(bmp, 13, 18, 13, p.ironHi)
            vline(bmp, 13, 14, 16, p.ironHi)
            vline(bmp, 18, 14, 16, p.iron)
        } else {
            // Brass keyhole plate + pull-ring handle on right plank
            fill(bmp, 20, 17, 4, 5, p.goldDark)
            fill(bmp, 21, 18, 2, 3, p.gold)
            plot(bmp, 21, 19, p.wallMortar)
            plot(bmp, 22, 19, 0xFFFFF4C2.toInt())
            plot(bmp, 21, 20, p.goldDark)
            // Iron knock ring
            plot(bmp, 15, 18, p.gold); plot(bmp, 16, 18, p.gold)
            plot(bmp, 14, 19, p.gold); plot(bmp, 17, 19, p.goldDark)
            plot(bmp, 15, 20, p.goldDark); plot(bmp, 16, 20, p.goldDark)
        }
    }

    private fun drawDoorOpen(bmp: Bitmap, p: RichPalette) {
        drawFlagstoneFloor(bmp, p, 2)
        // Heavy carved stone top lintel & side jambs
        fill(bmp, 0, 0, S, 7, p.wallCapTop)
        hline(bmp, 0, S - 1, 6, p.wallCapEdge)
        fill(bmp, 0, 7, 5, 23, p.doorStone)
        fill(bmp, 27, 7, 5, 23, p.doorStone)
        vline(bmp, 4, 7, 29, p.doorStoneHi)
        vline(bmp, 27, 7, 29, p.doorStoneHi)
        fill(bmp, 4, 4, 24, 4, p.doorStone)
        hline(bmp, 4, 27, 4, p.doorStoneHi)
        fill(bmp, 13, 3, 6, 5, p.doorStoneHi)
        rectOutline(bmp, 13, 3, 6, 5, p.wallMortar)
        // Swung-back wooden door leaves tucked inside jambs
        fill(bmp, 5, 8, 3, 21, p.doorWood)
        vline(bmp, 7, 8, 28, p.doorWoodDark)
        fill(bmp, 24, 8, 3, 21, p.doorWood)
        vline(bmp, 24, 8, 28, p.doorWoodHi)
        // Iron hinges on open leaves
        listOf(12, 24).forEach { hy ->
            fill(bmp, 5, hy, 3, 2, p.ironHi)
            fill(bmp, 24, hy, 3, 2, p.ironHi)
        }
        // Soft shadow cast inside doorway threshold
        hline(bmp, 8, 23, 8, shift(p.floorMortar, -14))
        hline(bmp, 8, 23, 9, shift(p.floorMortar, -6))
    }

    // -------------------------------------------------------------------------
    // STAIRS: True 3D recessed ascending & descending stone staircases
    // -------------------------------------------------------------------------

    private fun drawStairsDown(bmp: Bitmap, p: RichPalette) {
        drawFlagstoneFloor(bmp, p, 0)
        // Carved stone curb frame
        fill(bmp, 3, 3, 26, 26, p.wallMortar)
        rectOutline(bmp, 3, 3, 26, 26, p.doorStoneHi)
        rectOutline(bmp, 4, 4, 24, 24, p.doorStone)
        // 5 descending shaded stone steps stepping inward into darkness!
        val steps = listOf(
            Triple(6, 6, shift(p.floorA, 14)),
            Triple(8, 10, shift(p.floorA, -12)),
            Triple(10, 14, shift(p.floorB, -34)),
            Triple(12, 18, shift(p.wallBase, -12)),
            Triple(14, 22, 0xFF0A0B12.toInt())
        )
        steps.forEach { (inset, y0, col) ->
            fill(bmp, inset, y0, S - inset * 2, 4, col)
            hline(bmp, inset, S - inset - 1, y0, shift(col, 24))
            hline(bmp, inset, S - inset - 1, y0 + 3, 0xFF06070B.toInt())
        }
        // Deep abyss bottom well
        fill(bmp, 10, 22, 12, 5, 0xFF050609.toInt())
        // Warm golden corner indicator studs so exits are instantly readable
        plot(bmp, 5, 5, p.gold); plot(bmp, 26, 5, p.gold)
        plot(bmp, 5, 26, p.goldDark); plot(bmp, 26, 26, p.goldDark)
    }

    private fun drawStairsUp(bmp: Bitmap, p: RichPalette) {
        drawFlagstoneFloor(bmp, p, 0)
        fill(bmp, 3, 3, 26, 26, p.wallMortar)
        rectOutline(bmp, 3, 3, 26, 26, p.doorStoneHi)
        rectOutline(bmp, 4, 4, 24, 24, p.doorStone)
        // Bright ascending stone steps bathed in warm golden daylight!
        val stepColors = listOf(
            0xFFFFF4C2.toInt(),
            0xFFF0D898.toInt(),
            0xFFC9B483.toInt(),
            0xFFA3926D.toInt(),
            0xFF7D7056.toInt()
        )
        stepColors.forEachIndexed { idx, col ->
            val y0 = 6 + idx * 4
            fill(bmp, 6, y0, 20, 4, col)
            hline(bmp, 6, 25, y0, shift(col, 22))
            hline(bmp, 6, 25, y0 + 3, shift(col, -28))
        }
        // Crisp downward arrow chevron highlights pointing UP
        plot(bmp, 15, 7, 0xFFFFFFFF.toInt()); plot(bmp, 16, 7, 0xFFFFFFFF.toInt())
        plot(bmp, 14, 8, 0xFFFFFFFF.toInt()); plot(bmp, 17, 8, 0xFFFFFFFF.toInt())
        // Corner torch studs
        plot(bmp, 5, 5, 0xFFFFFFFF.toInt()); plot(bmp, 26, 5, 0xFFFFFFFF.toInt())
    }

    // -------------------------------------------------------------------------
    // WATER / LAVA, GRASS, EMBERS, CHASM
    // -------------------------------------------------------------------------

    private fun drawWater(bmp: Bitmap, p: RichPalette, v: Int, isLava: Boolean) {
        fill(bmp, 0, 0, S, S, p.waterDeep)
        for (y in 0 until S) {
            for (x in 0 until S) {
                val wave1 = ((x + v * 7) * 3 + y * 2) % 16
                val wave2 = ((x - y * 2 + v * 11) and 15)
                val band = abs(wave1 - 8) + abs(wave2 - 8)
                val c = when {
                    band < 4 -> p.waterCaustic
                    band < 7 -> p.waterMid
                    else -> p.waterDeep
                }
                bmp.setPixel(x, y, c)
            }
        }
        // Crisp shimmering ripple highlights
        val oy = (v * 5) % 10
        hline(bmp, 4, 11, 5 + oy, p.waterGlint)
        hline(bmp, 6, 9, 6 + oy, p.waterCaustic)
        hline(bmp, 18, 26, (14 + oy) % 28, p.waterGlint)
        hline(bmp, 10, 16, (22 + oy) % 28, p.waterGlint)
        if (isLava) {
            // Cooling dark basalt crust patches floating on lava
            fill(bmp, 3, 20, 6, 4, 0xFF2B1210.toInt())
            rectOutline(bmp, 3, 20, 6, 4, 0xFF541C14.toInt())
            fill(bmp, 22, 6, 5, 3, 0xFF2B1210.toInt())
        }
    }

    private fun drawGrass(bmp: Bitmap, p: RichPalette, v: Int, tall: Boolean) {
        if (!tall) {
            drawFlagstoneFloor(bmp, p, v)
        } else {
            fill(bmp, 0, 0, S, S, p.grassRoot)
            for (y in 0 until S) for (x in 0 until S) {
                val h = hash(x, y, 61 + v)
                if (h < 2) bmp.setPixel(x, y, p.grassDark)
                else if (h == 2) bmp.setPixel(x, y, p.grassMid)
            }
        }
        val tuftCount = if (tall) 28 else 10
        for (i in 0 until tuftCount) {
            val bx = (hash(i, v, 101) % 28) + 2
            val by = (hash(i, v, 202) % (if (tall) 26 else 22)) + (if (tall) 4 else 6)
            val h = if (tall) 6 + (hash(i, v, 303) % 5) else 3 + (hash(i, v, 303) % 3)
            val lean = (hash(i, v, 404) % 3) - 1
            for (k in 0 until h) {
                val px = bx + (lean * k) / 3
                val py = by - k
                val col = when {
                    k == h - 1 -> p.grassTip
                    k >= h - 2 -> p.grassLight
                    k >= 1 -> p.grassMid
                    else -> p.grassDark
                }
                plot(bmp, px, py, col)
                if (tall && k in 1 until h - 1) plot(bmp, px + 1, py, p.grassDark)
            }
        }
        // Subtle tiny dewdrop / wildflower speck on some grass variants
        if (v == 1 || v == 3) {
            plot(bmp, 9, 12, p.flowerColor)
            plot(bmp, 22, 20, p.flowerColor)
            if (tall) {
                plot(bmp, 15, 7, p.flowerColor)
                plot(bmp, 25, 11, p.grassTip)
            }
        }
    }

    private fun drawEmbers(bmp: Bitmap, p: RichPalette, v: Int) {
        drawFlagstoneFloor(bmp, p, v)
        fill(bmp, 4, 6, 24, 20, 0xFF292424.toInt())
        for (y in 5..26) for (x in 3..28) {
            val d = abs(x - 16) + abs(y - 16)
            if (d > 14) continue
            val h = hash(x, y, 88 + v)
            val c = when {
                d < 7 && h < 2 -> 0xFFFFB74D.toInt()
                d < 9 && h < 4 -> 0xFFE64A19.toInt()
                h < 6 -> 0xFF3E3535.toInt()
                else -> 0xFF1F1A1A.toInt()
            }
            plot(bmp, x, y, c)
        }
    }

    private fun drawChasm(bmp: Bitmap, p: RichPalette, v: Int) {
        fill(bmp, 0, 0, S, S, 0xFF04050A.toInt())
        // Crumbling top ledge rock overhang
        for (x in 0 until S) {
            val depth = 5 + (hash(x, v, 31) % 3)
            for (y in 0 until depth) {
                val c = when {
                    y == 0 -> p.floorMortar
                    y < depth - 2 -> p.wallBase
                    else -> 0xFF12141F.toInt()
                }
                bmp.setPixel(x, y, c)
            }
        }
        // Subtle vertical depth streaks disappearing into void
        for (x in 4 until S step 7) {
            for (y in 8..28) {
                if (hash(x, y, 71) == 0) bmp.setPixel(x, y, 0xFF0C0F1C.toInt())
            }
        }
    }

    // -------------------------------------------------------------------------
    // ALCHEMY, TRAPS, STATUES, CHESTS, BONES
    // -------------------------------------------------------------------------

    private fun drawAlchemy(bmp: Bitmap, p: RichPalette) {
        drawFlagstoneFloor(bmp, p, 0)
        // Fire hearth stone ring
        fill(bmp, 6, 17, 20, 11, p.wallMortar)
        fill(bmp, 8, 19, 16, 7, 0xFFD9381E.toInt())
        fill(bmp, 10, 20, 12, 5, 0xFFFF9800.toInt())
        fill(bmp, 13, 21, 6, 3, 0xFFFFF176.toInt())
        // Cast-iron bubbling cauldron
        fill(bmp, 6, 6, 20, 14, 0xFF12141A.toInt())
        fill(bmp, 7, 7, 18, 12, 0xFF2D3340.toInt())
        vline(bmp, 8, 8, 17, 0xFF535D73.toInt())
        fill(bmp, 5, 6, 22, 3, 0xFF1D212B.toInt())
        hline(bmp, 6, 25, 6, 0xFF6B7791.toInt())
        // Shimmering glowing emerald/cyan brew inside cauldron
        fill(bmp, 7, 8, 18, 6, 0xFF1DE9B6.toInt())
        fill(bmp, 9, 9, 14, 4, 0xFF64FFDA.toInt())
        plot(bmp, 11, 10, 0xFFFFFFFF.toInt()); plot(bmp, 12, 10, 0xFFFFFFFF.toInt())
        plot(bmp, 19, 11, 0xFFFFFFFF.toInt())
        // Rising magic bubbles above cauldron
        plot(bmp, 11, 4, 0xFF64FFDA.toInt()); plot(bmp, 12, 3, 0xFFFFFFFF.toInt())
        plot(bmp, 20, 4, 0xFF64FFDA.toInt()); plot(bmp, 16, 2, 0xFF1DE9B6.toInt())
    }

    private fun drawTrap(bmp: Bitmap, p: RichPalette, triggered: Boolean) {
        drawFlagstoneFloor(bmp, p, 0)
        // Recessed trap pit bezel
        fill(bmp, 5, 5, 22, 22, p.wallMortar)
        rectOutline(bmp, 5, 5, 22, 22, p.ironHi)
        fill(bmp, 7, 7, 18, 18, if (triggered) 0xFF2A2628.toInt() else 0xFF1B1C24.toInt())
        // Brass corner rivets
        listOf(7 to 7, 23 to 7, 7 to 23, 23 to 23).forEach { (rx, ry) ->
            plot(bmp, rx, ry, p.gold)
        }
        if (triggered) {
            // Bent/darkened spent plate
            for (d in 10..21) {
                plot(bmp, d, d, p.iron)
                plot(bmp, 31 - d, d, p.iron)
            }
        } else {
            // Gleaming razor spikes + ominous glowing amber trigger ring
            rectOutline(bmp, 10, 10, 12, 12, 0xFFFF9800.toInt())
            listOf(12 to 12, 19 to 12, 12 to 19, 19 to 19, 15 to 15).forEach { (sx, sy) ->
                plot(bmp, sx, sy, 0xFFFFFFFF.toInt())
                plot(bmp, sx, sy + 1, p.ironHi)
                plot(bmp, sx + 1, sy + 1, p.iron)
            }
        }
    }

    private fun drawStatue(bmp: Bitmap, p: RichPalette, region: Region) {
        drawSpecialFloor(bmp, p, region)
        fill(bmp, 9, 20, 14, 9, p.doorStone)
        rectOutline(bmp, 9, 20, 14, 9, p.wallMortar)
        hline(bmp, 10, 21, 20, p.doorStoneHi)
        // Guardian bust
        fill(bmp, 11, 8, 10, 12, p.doorStoneHi)
        rectOutline(bmp, 11, 8, 10, 12, p.wallMortar)
        fill(bmp, 12, 5, 8, 5, p.doorStoneHi)
        plot(bmp, 14, 7, p.gold); plot(bmp, 17, 7, p.gold)
    }

    private fun drawChest(bmp: Bitmap, locked: Boolean) {
        val wood = if (locked) 0xFFD4A028.toInt() else 0xFF9C602D.toInt()
        val woodDark = if (locked) 0xFF8C5D0E.toInt() else 0xFF542F13.toInt()
        val woodHi = if (locked) 0xFFFFE57F.toInt() else 0xFFC9874A.toInt()
        val band = if (locked) 0xFF6CF2F7.toInt() else 0xFF4F5A69.toInt()
        val bandHi = if (locked) 0xFFE0FFFF.toInt() else 0xFFAAB8CC.toInt()

        // Contact shadow
        fill(bmp, 5, 25, 22, 3, 0x66000000)
        // Outline + curved lid
        fill(bmp, 4, 8, 24, 18, 0xFF0E1016.toInt())
        fill(bmp, 5, 9, 22, 7, wood)
        hline(bmp, 6, 25, 9, woodHi)
        hline(bmp, 5, 26, 15, woodDark)
        // Lower chest body
        fill(bmp, 5, 17, 22, 8, wood)
        hline(bmp, 5, 26, 24, woodDark)
        // Horizontal seam line
        hline(bmp, 5, 26, 16, 0xFF0E1016.toInt())
        // Left & right riveted bands
        listOf(8, 21).forEach { bx ->
            fill(bmp, bx, 9, 3, 16, band)
            vline(bmp, bx, 9, 24, bandHi)
            plot(bmp, bx + 1, 11, 0xFFFFFFFF.toInt())
            plot(bmp, bx + 1, 21, 0xFFFFFFFF.toInt())
        }
        // Gleaming center clasp / lock plate
        fill(bmp, 14, 14, 4, 6, 0xFF0E1016.toInt())
        fill(bmp, 15, 15, 2, 4, 0xFFFFD04F.toInt())
        plot(bmp, 15, 15, 0xFFFFFFFF.toInt())
        plot(bmp, 15, 17, 0xFF0E1016.toInt())
    }

    private fun drawBones(bmp: Bitmap) {
        val bone = 0xFFE8DEC8.toInt()
        val shade = 0xFFACA086.toInt()
        val dark = 0xFF1A1714.toInt()
        // Crossed femur bones behind skull
        for (i in 0..14) {
            plot(bmp, 7 + i, 23 - i / 2, bone); plot(bmp, 7 + i, 24 - i / 2, shade)
            plot(bmp, 8 + i, 17 + i / 2, bone); plot(bmp, 8 + i, 18 + i / 2, shade)
        }
        // Cracked adventurer skull
        fill(bmp, 10, 7, 12, 10, dark)
        fill(bmp, 11, 8, 10, 7, bone)
        fill(bmp, 13, 15, 6, 2, bone)
        hline(bmp, 12, 19, 8, 0xFFFFFFFF.toInt())
        hline(bmp, 12, 19, 14, shade)
        // Hollow eye sockets & nose
        fill(bmp, 12, 10, 3, 3, dark)
        fill(bmp, 17, 10, 3, 3, dark)
        plot(bmp, 15, 13, dark); plot(bmp, 16, 13, dark)
        // Teeth ticks
        plot(bmp, 14, 16, dark); plot(bmp, 16, 16, dark); plot(bmp, 18, 16, dark)
    }

    // -------------------------------------------------------------------------
    // Pixel Drawing Helpers
    // -------------------------------------------------------------------------

    private fun plot(bmp: Bitmap, x: Int, y: Int, col: Int) {
        if (x in 0 until S && y in 0 until S) bmp.setPixel(x, y, col)
    }

    private fun hline(bmp: Bitmap, x0: Int, x1: Int, y: Int, col: Int) {
        if (y !in 0 until S) return
        val a = x0.coerceIn(0, S - 1)
        val b = x1.coerceIn(0, S - 1)
        for (x in a..b) bmp.setPixel(x, y, col)
    }

    private fun vline(bmp: Bitmap, x: Int, y0: Int, y1: Int, col: Int) {
        if (x !in 0 until S) return
        val a = y0.coerceIn(0, S - 1)
        val b = y1.coerceIn(0, S - 1)
        for (y in a..b) bmp.setPixel(x, y, col)
    }

    private fun fill(bmp: Bitmap, x: Int, y: Int, w: Int, h: Int, col: Int) {
        val x1 = (x + w).coerceAtMost(S)
        val y1 = (y + h).coerceAtMost(S)
        for (py in y.coerceAtLeast(0) until y1) {
            for (px in x.coerceAtLeast(0) until x1) bmp.setPixel(px, py, col)
        }
    }

    private fun rectOutline(bmp: Bitmap, x: Int, y: Int, w: Int, h: Int, col: Int) {
        hline(bmp, x, x + w - 1, y, col)
        hline(bmp, x, x + w - 1, y + h - 1, col)
        vline(bmp, x, y, y + h - 1, col)
        vline(bmp, x + w - 1, y, y + h - 1, col)
    }

    private fun hash(x: Int, y: Int, seed: Int): Int {
        var h = (x * 374761393) xor (y * 668265263) xor (seed * 2147483647)
        h = (h xor (h ushr 13)) * 1274126177
        return abs(h xor (h ushr 16)) % 12
    }

    private fun shift(color: Int, delta: Int): Int {
        val a = (color ushr 24) and 0xFF
        val r = (((color shr 16) and 0xFF) + delta).coerceIn(0, 255)
        val g = (((color shr 8) and 0xFF) + delta).coerceIn(0, 255)
        val b = ((color and 0xFF) + delta).coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
