package com.example.ui.sprites

import android.graphics.Bitmap
import com.example.game.data.ScytheCatalog
import kotlin.math.abs

/**
 * Ultra-detailed 40x40 pixel-art renderer for the 5 masterwork Scythes:
 * - Solaris Scythe (radiant sunburst gold blade, silk-wrapped marble shaft, flame corona)
 * - Abyssal Venom Scythe (serpent bone-jade shaft, fang collar, dripping toxic barbs)
 * - Seraphim Scythe (angel-wing collar crest, ivory & gold filigree feathered blade)
 * - Bloodmoon Scythe (eclipse moon socket, scarlet bandage wraps, serrated gothic crimson edge)
 * - Chrono Astral Scythe (astrolabe clockwork hub, brass & nebula galaxy blade with stars)
 *
 * All 5 share the exact reference scythe orientation:
 * shaft runs bottom-left -> top-right with handle knob, sharp down-right rear counter-spike,
 * and sweeping curved blade arching left across the top and down on the left.
 * Normalized grip center sits cleanly at (0.42f, 0.58f) = pixel (16.8, 23.2).
 */
object DetailedScytheArt {
    private const val S = 40
    private const val INK = 0xFF090A0F.toInt()

    fun tryBuild(defId: String): Bitmap? = when (defId) {
        ScytheCatalog.ID_SOLARIS -> buildSolaris()
        ScytheCatalog.ID_VENOM -> buildVenom()
        ScytheCatalog.ID_SERAPHIM -> buildSeraphim()
        ScytheCatalog.ID_BLOODMOON -> buildBloodmoon()
        ScytheCatalog.ID_CHRONO -> buildChrono()
        else -> null
    }

    private fun drawDetailedBase(
        shaftMain: Int,
        shaftHi: Int,
        shaftDark: Int,
        wrapColor: Int,
        wrapHi: Int,
        bladeDark: Int,
        bladeBody: Int,
        bladeMid: Int,
        bladeHi: Int,
        bladeEdge: Int,
        collarMain: Int,
        collarHi: Int,
        collarAccent: Int,
        pommelMain: Int,
        pommelHi: Int,
        serrated: Boolean = false,
        runeColor: Int? = null,
        rearWingColor: Int = bladeBody,
        rearWingHi: Int = bladeHi,
        extra: (Bitmap) -> Unit = {}
    ): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)

        // 1. Thick shaded diagonal shaft from bottom-left (5, 35) to top-right knob (34, 6)
        for (i in 0..29) {
            val x = 5 + i
            val y = 35 - i
            // Dark pixel outline envelope
            for (ox in -2..2) for (oy in -2..2) {
                if (abs(ox) + abs(oy) <= 3) plot(bmp, x + ox, y + oy, INK)
            }
        }
        for (i in 0..29) {
            val x = 5 + i
            val y = 35 - i
            val isWrap = i in 8..16 && i % 2 == 0
            val isUpperBand = i in 22..25
            val isRing = i == 7 || i == 17 || i == 21
            val cHi = when {
                isRing -> collarHi
                isWrap -> wrapHi
                isUpperBand -> collarHi
                else -> shaftHi
            }
            val cMid = when {
                isRing -> collarMain
                isWrap -> wrapColor
                isUpperBand -> collarMain
                else -> shaftMain
            }
            val cDark = when {
                isRing -> shift(collarMain, -36)
                isWrap -> shift(wrapColor, -34)
                else -> shaftDark
            }
            plot(bmp, x - 1, y - 1, cHi)
            plot(bmp, x, y - 1, cHi)
            plot(bmp, x, y, cMid)
            plot(bmp, x - 1, y, cMid)
            plot(bmp, x + 1, y, cDark)
            plot(bmp, x, y + 1, cDark)
            if (isWrap) plot(bmp, x + 1, y - 1, wrapHi)
        }

        // 2. Ornate multi-pixel pommel cap at bottom-left (4, 36)
        fill(bmp, 2, 33, 7, 6, INK)
        fill(bmp, 3, 34, 5, 4, pommelMain)
        plot(bmp, 4, 34, pommelHi); plot(bmp, 5, 34, pommelHi)
        plot(bmp, 3, 35, pommelHi); plot(bmp, 4, 35, collarAccent)
        plot(bmp, 6, 36, shift(pommelMain, -40)); plot(bmp, 5, 37, shift(pommelMain, -35))
        plot(bmp, 2, 38, INK); plot(bmp, 3, 38, pommelMain); plot(bmp, 2, 37, pommelHi)

        // 3. Top-right handle knob protruding cleanly past socket collar
        fill(bmp, 32, 3, 6, 6, INK)
        fill(bmp, 33, 4, 4, 4, collarMain)
        plot(bmp, 34, 4, collarHi); plot(bmp, 35, 5, collarHi)
        plot(bmp, 34, 5, collarAccent); plot(bmp, 36, 6, shift(collarMain, -35))

        // 4. Dramatic rear counter-spike / half-crescent wing curving down-right from collar
        val rearPts = listOf(
            30 to 11, 31 to 11, 32 to 11,
            31 to 12, 32 to 12, 33 to 12,
            32 to 13, 33 to 13, 34 to 13, 35 to 13,
            33 to 14, 34 to 14, 35 to 14, 36 to 14,
            34 to 15, 35 to 15, 36 to 15,
            35 to 16, 36 to 16, 37 to 16,
            36 to 17, 37 to 17,
            37 to 18
        )
        rearPts.forEach { (rx, ry) ->
            plot(bmp, rx - 1, ry, INK); plot(bmp, rx + 1, ry, INK)
            plot(bmp, rx, ry - 1, INK); plot(bmp, rx, ry + 1, INK)
        }
        rearPts.forEach { (rx, ry) ->
            val col = when {
                rx >= 36 && ry >= 16 -> bladeEdge
                ry == 11 || rx - ry >= 21 -> rearWingHi
                ry >= 15 -> shift(rearWingColor, -28)
                else -> rearWingColor
            }
            plot(bmp, rx, ry, col)
        }

        // 5. Sweeping HD crescent scythe blade arching left from socket (30,8) to sharp left tip (2,18)!
        for (x in 2..30) {
            val t = (30 - x) / 28f // 0 near socket -> 1 at left tip
            val yTop = when {
                x >= 25 -> 7 - (30 - x) / 2              // 7 -> 5
                x >= 18 -> 4 - if (x in 20..22) 1 else 0 // arch peak at y=3
                x >= 11 -> 3 + (18 - x) / 3              // 3 -> 5
                x >= 6 -> 6 + (11 - x)                   // 6 -> 11
                else -> 11 + (6 - x) * 2                 // sweep steeply down to tip y=19
            }.coerceIn(2, 20)

            val thickness = when {
                x >= 26 -> 8
                x >= 22 -> 9
                x >= 17 -> 8
                x >= 12 -> 7
                x >= 8 -> 6
                x >= 5 -> 5
                x >= 3 -> 4
                else -> 2
            }
            val serrationOffset = if (serrated && x in 7..25 && x % 3 == 0) 2 else 0
            val yBot = (yTop + thickness - 1 + serrationOffset).coerceAtMost(S - 2)

            // Crisp dark outline above and below
            plot(bmp, x, yTop - 1, INK)
            plot(bmp, x, yBot + 1, INK)
            if (x == 2) {
                for (y in yTop..yBot) plot(bmp, 1, y, INK)
            }
            if (x == 30) {
                for (y in yTop..yBot) plot(bmp, 31, y, INK)
            }

            // Layered 5-tone pixel shading with dorsal spine shadow, inner fuller, bevel & razor edge!
            for (y in yTop..yBot) {
                val distBot = yBot - y
                val distTop = y - yTop
                val col = when {
                    distBot == 0 -> bladeEdge
                    distBot == 1 -> bladeHi
                    distBot == 2 && x in 4..28 -> bladeMid
                    distTop == 0 -> bladeDark
                    distTop == 1 && runeColor != null && (x + y) % 5 == 0 -> runeColor
                    distTop == 2 && runeColor != null && (x * 2 + y) % 6 == 0 -> shift(runeColor, 28)
                    distTop == 1 -> shift(bladeBody, -24)
                    t < 0.14f && distTop in 2..4 -> shift(bladeMid, 12)
                    else -> bladeBody
                }
                plot(bmp, x, y, col)
            }

            // Razor shine streak sweeping diagonally across middle of blade
            if (x in 10..26 && (x % 7 == 0)) {
                plot(bmp, x, yTop + 2, bladeHi)
                plot(bmp, x + 1, yTop + 3, bladeEdge)
            }
        }

        // 6. Sculpted multi-layer socket collar hub locking blade, shaft & rear spike
        fill(bmp, 27, 7, 7, 7, INK)
        fill(bmp, 28, 8, 5, 5, collarMain)
        hline(bmp, 28, 32, 8, collarHi)
        vline(bmp, 28, 8, 12, collarHi)
        fill(bmp, 29, 9, 3, 3, collarAccent)
        plot(bmp, 30, 10, 0xFFFFFFFF.toInt())
        plot(bmp, 32, 12, shift(collarMain, -40))

        extra(bmp)
        return bmp
    }

    // 1. SOLARIS SCYTHE — Sunburst gold & white marble, crimson silk wrap, roaring fire corona
    private fun buildSolaris(): Bitmap = drawDetailedBase(
        shaftMain = 0xFFEAE2CF.toInt(),
        shaftHi = 0xFFFFFFFF.toInt(),
        shaftDark = 0xFFA6987B.toInt(),
        wrapColor = 0xFFB71C1C.toInt(),
        wrapHi = 0xFFEF5350.toInt(),
        bladeDark = 0xFF7A3800.toInt(),
        bladeBody = 0xFFD98200.toInt(),
        bladeMid = 0xFFFFB300.toInt(),
        bladeHi = 0xFFFFE57F.toInt(),
        bladeEdge = 0xFFFFFFFF.toInt(),
        collarMain = 0xFFC68600.toInt(),
        collarHi = 0xFFFFEA00.toInt(),
        collarAccent = 0xFFFF5722.toInt(),
        pommelMain = 0xFFD98200.toInt(),
        pommelHi = 0xFFFFF59D.toInt(),
        runeColor = 0xFFFFF176.toInt(),
        rearWingColor = 0xFFD98200.toInt(),
        rearWingHi = 0xFFFFEA00.toInt(),
        extra = { bmp ->
            val gold = 0xFFFFD54F.toInt()
            val fire = 0xFFFF6D00.toInt()
            val white = 0xFFFFFFFF.toInt()
            // Radiant sunburst spikes emerging around the socket hub
            listOf(27 to 5, 29 to 4, 31 to 4, 33 to 5, 25 to 6).forEach { (sx, sy) ->
                plot(bmp, sx, sy, gold); plot(bmp, sx, sy - 1, fire)
            }
            // Dancing flame tongues along top edge of blade
            listOf(10 to 3, 14 to 1, 18 to 1, 22 to 1, 26 to 2).forEach { (fx, fy) ->
                plot(bmp, fx, fy, fire)
                plot(bmp, fx + 1, fy, gold)
                plot(bmp, fx + 1, fy - 1, white)
            }
            // Floating solar embers
            plot(bmp, 6, 6, gold); plot(bmp, 8, 22, fire)
            plot(bmp, 3, 24, gold); plot(bmp, 20, 17, white)
            plot(bmp, 15, 19, gold)
        }
    )

    // 2. ABYSSAL VENOM SCYTHE — Serpent jade-bone shaft, fangs, dripping toxic barbs
    private fun buildVenom(): Bitmap = drawDetailedBase(
        shaftMain = 0xFF1D3B2B.toInt(),
        shaftHi = 0xFF3E7554.toInt(),
        shaftDark = 0xFF0E1F16.toInt(),
        wrapColor = 0xFFC5C29D.toInt(),
        wrapHi = 0xFFECEAD0.toInt(),
        bladeDark = 0xFF0A2914.toInt(),
        bladeBody = 0xFF1B5E20.toInt(),
        bladeMid = 0xFF43A047.toInt(),
        bladeHi = 0xFF76FF03.toInt(),
        bladeEdge = 0xFFCCFF90.toInt(),
        collarMain = 0xFF2E3D2F.toInt(),
        collarHi = 0xFF81C784.toInt(),
        collarAccent = 0xFF76FF03.toInt(),
        pommelMain = 0xFF2E7D32.toInt(),
        pommelHi = 0xFFCCFF90.toInt(),
        serrated = true,
        runeColor = 0xFFAEEA00.toInt(),
        rearWingColor = 0xFF2E7D32.toInt(),
        rearWingHi = 0xFF76FF03.toInt(),
        extra = { bmp ->
            val acid = 0xFF76FF03.toInt()
            val dark = 0xFF1B5E20.toInt()
            val pale = 0xFFCCFF90.toInt()
            // Twin ivory serpent fangs flanking the collar socket
            plot(bmp, 27, 13, 0xFFECEAD0.toInt()); plot(bmp, 26, 14, 0xFFFFFFFF.toInt())
            plot(bmp, 31, 14, 0xFFECEAD0.toInt()); plot(bmp, 31, 15, 0xFFECEAD0.toInt())
            // Dripping venom drops hanging beneath the curved edge
            listOf(3 to 21, 3 to 23, 8 to 19, 8 to 21, 14 to 17, 14 to 19, 21 to 16).forEachIndexed { idx, (dx, dy) ->
                plot(bmp, dx, dy, if (idx % 2 == 0) acid else dark)
                plot(bmp, dx, dy + 1, pale)
            }
            // Spine venom thorns
            listOf(12 to 4, 17 to 2, 23 to 2).forEach { (tx, ty) ->
                plot(bmp, tx, ty - 1, INK); plot(bmp, tx, ty, acid)
            }
        }
    )

    // 3. SERAPHIM SCYTHE — Celestial ivory & rose-gold halo shaft, feathered angel-wing crest
    private fun buildSeraphim(): Bitmap = drawDetailedBase(
        shaftMain = 0xFFE3D7C5.toInt(),
        shaftHi = 0xFFFFFBF2.toInt(),
        shaftDark = 0xFFB09E84.toInt(),
        wrapColor = 0xFF29B6F6.toInt(),
        wrapHi = 0xFFB3E5FC.toInt(),
        bladeDark = 0xFF5D7694.toInt(),
        bladeBody = 0xFF9FB8D4.toInt(),
        bladeMid = 0xFFD9EBFF.toInt(),
        bladeHi = 0xFFFFF3C4.toInt(),
        bladeEdge = 0xFFFFFFFF.toInt(),
        collarMain = 0xFFD4A24C.toInt(),
        collarHi = 0xFFFFE57F.toInt(),
        collarAccent = 0xFF4FC3F7.toInt(),
        pommelMain = 0xFFD4A24C.toInt(),
        pommelHi = 0xFFFFFFFF.toInt(),
        runeColor = 0xFF81D4FA.toInt(),
        rearWingColor = 0xFFD9EBFF.toInt(),
        rearWingHi = 0xFFFFFFFF.toInt(),
        extra = { bmp ->
            val gold = 0xFFFFD54F.toInt()
            val white = 0xFFFFFFFF.toInt()
            val sky = 0xFF81D4FA.toInt()
            // Delicate feathered angel wing arching upward behind the collar
            val featherPts = listOf(
                31 to 6, 32 to 5, 33 to 4, 34 to 3, 35 to 2,
                32 to 7, 33 to 6, 34 to 5, 35 to 4, 36 to 3,
                34 to 8, 35 to 7, 36 to 6, 37 to 5,
                35 to 9, 36 to 8, 37 to 7
            )
            featherPts.forEach { (fx, fy) ->
                plot(bmp, fx - 1, fy, INK); plot(bmp, fx + 1, fy, INK)
                plot(bmp, fx, fy - 1, INK); plot(bmp, fx, fy + 1, INK)
            }
            featherPts.forEachIndexed { idx, (fx, fy) ->
                plot(bmp, fx, fy, if (idx % 3 == 0) white else if (idx % 2 == 0) 0xFFE1F5FE.toInt() else gold)
            }
            // Floating golden halo ring accent above the blade arch
            listOf(18 to 1, 19 to 0, 20 to 0, 21 to 0, 22 to 1, 20 to 2).forEach { (hx, hy) ->
                plot(bmp, hx, hy, gold)
            }
            plot(bmp, 16, 15, sky); plot(bmp, 10, 18, white); plot(bmp, 24, 15, gold)
        }
    )

    // 4. BLOODMOON SCYTHE — Cracked midnight iron, scarlet wraps, serrated gothic ruby edge
    private fun buildBloodmoon(): Bitmap = drawDetailedBase(
        shaftMain = 0xFF1F161D.toInt(),
        shaftHi = 0xFF47333E.toInt(),
        shaftDark = 0xFF0E090C.toInt(),
        wrapColor = 0xFF8E0000.toInt(),
        wrapHi = 0xFFFF5252.toInt(),
        bladeDark = 0xFF14070B.toInt(),
        bladeBody = 0xFF400914.toInt(),
        bladeMid = 0xFF9C0E28.toInt(),
        bladeHi = 0xFFFF1744.toInt(),
        bladeEdge = 0xFFFFCDD2.toInt(),
        collarMain = 0xFF2B1B24.toInt(),
        collarHi = 0xFFFF5252.toInt(),
        collarAccent = 0xFFFF1744.toInt(),
        pommelMain = 0xFF8E0000.toInt(),
        pommelHi = 0xFFFF8A80.toInt(),
        serrated = true,
        runeColor = 0xFFFF5252.toInt(),
        rearWingColor = 0xFF700A1B.toInt(),
        rearWingHi = 0xFFFF1744.toInt(),
        extra = { bmp ->
            val ruby = 0xFFFF1744.toInt()
            val darkRed = 0xFF8E0000.toInt()
            val rose = 0xFFFFCDD2.toInt()
            // Glowing crimson crescent blood-moon sigil above collar hub
            listOf(27 to 4, 28 to 3, 29 to 3, 30 to 4, 28 to 5, 29 to 5).forEach { (mx, my) ->
                plot(bmp, mx, my, ruby)
            }
            plot(bmp, 29, 4, rose)
            // Dorsal gothic bat-wing spikes along the spine
            listOf(10 to 5, 14 to 2, 19 to 1, 24 to 2).forEach { (sx, sy) ->
                plot(bmp, sx, sy - 1, INK); plot(bmp, sx - 1, sy, INK)
                plot(bmp, sx, sy, darkRed); plot(bmp, sx + 1, sy, ruby)
            }
            // Orbiting crimson blood droplets & shards
            plot(bmp, 4, 22, ruby); plot(bmp, 2, 24, darkRed); plot(bmp, 7, 25, rose)
            plot(bmp, 15, 18, ruby); plot(bmp, 22, 18, darkRed); plot(bmp, 26, 20, ruby)
        }
    )

    // 5. CHRONO ASTRAL SCYTHE — Brass clockwork astrolabe hub & cosmic nebula starfield blade
    private fun buildChrono(): Bitmap = drawDetailedBase(
        shaftMain = 0xFF1A2238.toInt(),
        shaftHi = 0xFF3F5282.toInt(),
        shaftDark = 0xFF0D1120.toInt(),
        wrapColor = 0xFFC59B27.toInt(),
        wrapHi = 0xFFFFE082.toInt(),
        bladeDark = 0xFF0E1033.toInt(),
        bladeBody = 0xFF283593.toInt(),
        bladeMid = 0xFF0288D1.toInt(),
        bladeHi = 0xFF40C4FF.toInt(),
        bladeEdge = 0xFFE1F5FE.toInt(),
        collarMain = 0xFFC59B27.toInt(),
        collarHi = 0xFFFFE57F.toInt(),
        collarAccent = 0xFF00E5FF.toInt(),
        pommelMain = 0xFFC59B27.toInt(),
        pommelHi = 0xFF80D8FF.toInt(),
        runeColor = 0xFF80D8FF.toInt(),
        rearWingColor = 0xFF283593.toInt(),
        rearWingHi = 0xFF40C4FF.toInt(),
        extra = { bmp ->
            val brass = 0xFFFFD54F.toInt()
            val cyan = 0xFF00E5FF.toInt()
            val white = 0xFFFFFFFF.toInt()
            val violet = 0xFFB388FF.toInt()
            // Brass astrolabe ring framing the socket hub
            listOf(
                27 to 6, 29 to 5, 31 to 5, 33 to 6,
                26 to 8, 34 to 8, 26 to 11, 34 to 11,
                27 to 13, 29 to 14, 31 to 14, 33 to 13
            ).forEach { (ax, ay) ->
                plot(bmp, ax, ay, brass)
            }
            // Floating orbital ring bisecting the mid-shaft
            listOf(12 to 23, 13 to 22, 15 to 21, 17 to 21, 19 to 22, 20 to 23, 18 to 24, 14 to 24).forEach { (ox, oy) ->
                plot(bmp, ox, oy, cyan)
            }
            // Crisp twinkling stars scattered inside the cosmic nebula blade
            listOf(9 to 9, 13 to 7, 17 to 6, 21 to 7, 24 to 8, 6 to 13, 19 to 9).forEachIndexed { idx, (sx, sy) ->
                plot(bmp, sx, sy, if (idx % 2 == 0) white else violet)
            }
            // Trailing astral dust sparkles
            plot(bmp, 4, 21, cyan); plot(bmp, 11, 18, white); plot(bmp, 22, 16, brass)
            plot(bmp, 7, 3, white); plot(bmp, 16, 1, cyan)
        }
    )

    private fun plot(bmp: Bitmap, x: Int, y: Int, col: Int) {
        if (x in 0 until S && y in 0 until S) bmp.setPixel(x, y, col)
    }

    private fun hline(bmp: Bitmap, x0: Int, x1: Int, y: Int, col: Int) {
        if (y !in 0 until S) return
        for (x in x0.coerceIn(0, S - 1)..x1.coerceIn(0, S - 1)) bmp.setPixel(x, y, col)
    }

    private fun vline(bmp: Bitmap, x: Int, y0: Int, y1: Int, col: Int) {
        if (x !in 0 until S) return
        for (y in y0.coerceIn(0, S - 1)..y1.coerceIn(0, S - 1)) bmp.setPixel(x, y, col)
    }

    private fun fill(bmp: Bitmap, x: Int, y: Int, w: Int, h: Int, col: Int) {
        for (py in y.coerceAtLeast(0) until (y + h).coerceAtMost(S)) {
            for (px in x.coerceAtLeast(0) until (x + w).coerceAtMost(S)) bmp.setPixel(px, py, col)
        }
    }

    private fun shift(color: Int, delta: Int): Int {
        val a = (color ushr 24) and 0xFF
        val r = (((color shr 16) and 0xFF) + delta).coerceIn(0, 255)
        val g = (((color shr 8) and 0xFF) + delta).coerceIn(0, 255)
        val b = ((color and 0xFF) + delta).coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
