package com.example.ui.sprites

import android.graphics.Bitmap
import com.example.game.data.ScytheCatalog
import com.example.game.model.BagTab
import com.example.game.model.ItemInstance
import kotlin.math.abs

/**
 * High-detail 24x24 pixel-art renderer for:
 * - All 7 user-requested Scythes (faithfully matched to the 7 attached reference images)
 * - Every individual weapon (distinct shape & palette per defId)
 * - Every individual armor (distinct cut, collar, trim, pattern & palette per defId)
 * - All 8 crisp Inventory / Bag Tab pixel logos (including the main Backpack HUD button logo)
 */
object ProceduralGearArt {
    private const val S = 24
    private const val INK = 0xFF0A0B10.toInt()

    // -------------------------------------------------------------------------
    // 1. ALL SCYTHES — unified exact direction matching image_234e226b.png:
    //    shaft runs bottom-left (3,21) -> top-right (19,5) with top-right knob,
    //    sharp rear spike curving down-right, and main curved blade sweeping
    //    from top-right leftward across the top and curving down on the left!
    // -------------------------------------------------------------------------
    fun tryBuildScythe(defId: String): Bitmap? {
        DetailedScytheArt.tryBuild(defId)?.let { return it }
        return when (defId) {
            ScytheCatalog.ID_HARVEST -> buildHarvestScythe()       // Classic wood + silver steel (Doomed starter)
            ScytheCatalog.ID_CRIMSON -> buildCrimsonScythe()       // Charcoal + ruby gems + gunmetal blood blade
            ScytheCatalog.ID_FROST -> buildFrostScythe()           // Bone ivory shaft + icy cyan-teal blade
            ScytheCatalog.ID_TEMPEST -> buildTempestScythe()       // Dark charred shaft + cyan flame crests & tail
            ScytheCatalog.ID_ASHEN -> buildAshenScythe()           // Obsidian-black shaft + sleek slate-grey blade
            ScytheCatalog.ID_ULAST -> buildUlastScythe()           // Floor 16 Merchant (500g): magenta runes + horns
            ScytheCatalog.ID_VIOLET -> buildVioletScythe()         // DM-300 Boss drop: razor-white edge + violet lightning + bone spiral grip
            "unobtainable_scythe" -> buildUlastScythe()
            "void_sovereign_scythe" -> buildVioletScythe()
            "miku_twin_scythe" -> buildMikuTwinScythe()
            else -> null
        }
    }

    /**
     * Core reference scythe silhouette matching image_234e226b.png exactly.
     * Normalized shaft grip center is (10, 14) -> (0.42f, 0.58f) in 24x24 space.
     */
    private fun drawReferenceScythe(
        shaftMain: Int,
        shaftHi: Int,
        shaftDark: Int,
        bladeBody: Int,
        bladeHi: Int,
        bladeEdge: Int,
        collarColor: Int,
        pommelColor: Int = shaftDark,
        pommelHi: Int = shaftHi,
        shaftGems: List<Int> = emptyList(),
        edgeGlow: Int? = null,
        runeColor: Int? = null,
        rearSpikeColor: Int = bladeBody,
        rearSpikeHi: Int = bladeHi,
        extraDecor: (Bitmap) -> Unit = {}
    ): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)

        // 1. Diagonal shaft from bottom-left (3,21) straight up-right to top-right knob (20,4)
        for (i in 0..17) {
            val x = 3 + i
            val y = 21 - i
            plot(bmp, x - 1, y, INK)
            plot(bmp, x, y - 1, INK)
            plot(bmp, x + 1, y, INK)
            plot(bmp, x, y + 1, INK)
            plot(bmp, x + 1, y + 1, INK)
            val isGem = i in shaftGems
            val main = when {
                isGem -> runeColor ?: pommelHi
                i == 0 -> pommelColor
                i in 15..16 -> collarColor
                else -> shaftMain
            }
            val hi = when {
                isGem -> pommelHi
                i == 0 -> pommelHi
                i in 15..16 -> shift(collarColor, 36)
                else -> shaftHi
            }
            plot(bmp, x, y, main)
            plot(bmp, x, y - 1, if (i == 17) shaftHi else hi)
            if (i < 17) plot(bmp, x + 1, y, if (isGem) (runeColor ?: pommelColor) else shaftDark)
        }
        // Short wood/cap pommel base at bottom-left
        plot(bmp, 2, 21, INK); plot(bmp, 2, 22, INK); plot(bmp, 3, 22, INK); plot(bmp, 4, 22, INK)
        plot(bmp, 3, 21, pommelColor); plot(bmp, 3, 20, pommelHi)
        // Top-right handle knob protruding cleanly past socket collar
        plot(bmp, 19, 3, INK); plot(bmp, 20, 3, INK); plot(bmp, 21, 4, INK); plot(bmp, 21, 5, INK)
        plot(bmp, 20, 4, shaftHi); plot(bmp, 19, 4, shaftMain)

        // 2. Small sharp rear counter-spike curving down-right from socket collar (exact match to reference!)
        val spike = listOf(
            18 to 7, 19 to 7,
            19 to 8, 20 to 8,
            20 to 9, 21 to 9,
            20 to 10, 21 to 10,
            21 to 11
        )
        spike.forEach { (sx, sy) ->
            plot(bmp, sx - 1, sy, INK)
            plot(bmp, sx + 1, sy, INK)
            plot(bmp, sx, sy - 1, INK)
            plot(bmp, sx, sy + 1, INK)
        }
        plot(bmp, 19, 7, rearSpikeHi); plot(bmp, 20, 8, rearSpikeHi)
        plot(bmp, 19, 8, rearSpikeColor); plot(bmp, 20, 9, rearSpikeColor)
        plot(bmp, 21, 9, rearSpikeHi); plot(bmp, 21, 10, shift(rearSpikeColor, -25))

        // 3. Sweeping reaper blade arching from socket (17,5) LEFT across top & curving DOWN on left tip (2,9)!
        for (x in 2..17) {
            val t = (17 - x) / 15f
            // Arch up to y=2..3 at mid, curve down cleanly to y=8..9 at left tip
            val yTop = when {
                x >= 13 -> 4 - (17 - x) / 3      // 4 -> 3
                x >= 7 -> 2 + if (x == 12 || x == 7) 1 else 0
                x >= 4 -> 3 + (7 - x) / 2        // 3 -> 4
                else -> 5 + (4 - x) * 2          // 5 -> 9
            }.coerceIn(2, 10)
            val thickness = when {
                x >= 14 -> 5
                x >= 10 -> 4
                x >= 6 -> 4
                x >= 4 -> 3
                x == 3 -> 3
                else -> 2
            }
            val yBot = yTop + thickness - 1
            // Crisp dark pixel outline above and below
            plot(bmp, x, yTop - 1, INK)
            plot(bmp, x, yBot + 1, INK)
            if (x == 2) {
                for (y in yTop..yBot) plot(bmp, 1, y, INK)
            }
            for (y in yTop..yBot) {
                val c = when {
                    y == yBot -> edgeGlow ?: bladeEdge                     // bright gleaming lower cutting edge!
                    y == yBot - 1 && x >= 5 -> bladeHi                     // crisp inner bevel highlight
                    y == yTop && runeColor != null && x % 4 == 2 -> runeColor
                    y == yTop + 1 && runeColor != null && x % 3 == 0 -> runeColor
                    y == yTop -> shift(bladeBody, -24)                     // darker top spine shadow
                    else -> bladeBody
                }
                plot(bmp, x, y, c)
            }
            // Diagonal glint near socket base matching image_234e226b.png
            if (t < 0.16f && x == 16) plot(bmp, x, yTop + 2, bladeEdge)
        }

        // 4. Socket collar hub binding blade securely to shaft
        plot(bmp, 16, 6, INK); plot(bmp, 17, 7, INK); plot(bmp, 18, 6, INK)
        plot(bmp, 17, 5, collarColor); plot(bmp, 17, 6, shift(collarColor, 34))
        plot(bmp, 18, 5, shift(collarColor, 26)); plot(bmp, 18, 6, collarColor)

        extraDecor(bmp)
        return bmp
    }

    // 1. Harvest Scythe (Doomed starter — exact brown wood & steel match to image_234e226b.png!)
    private fun buildHarvestScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF7D5029.toInt(),
        shaftHi = 0xFFA36E3D.toInt(),
        shaftDark = 0xFF523217.toInt(),
        bladeBody = 0xFF7F8A96.toInt(),
        bladeHi = 0xFFB8C2CC.toInt(),
        bladeEdge = 0xFFE6ECF2.toInt(),
        collarColor = 0xFF5C6672.toInt(),
        rearSpikeColor = 0xFF7F8A96.toInt(),
        rearSpikeHi = 0xFFB8C2CC.toInt()
    )

    // 2. Crimson Reaper (charcoal shaft, ruby gems, crimson pommel, gunmetal blood blade)
    private fun buildCrimsonScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF231E24.toInt(),
        shaftHi = 0xFF423944.toInt(),
        shaftDark = 0xFF141115.toInt(),
        bladeBody = 0xFF5E5E66.toInt(),
        bladeHi = 0xFF9EA2AD.toInt(),
        bladeEdge = 0xFFFF5252.toInt(),
        collarColor = 0xFF3E3D45.toInt(),
        pommelColor = 0xFFB71C1C.toInt(),
        pommelHi = 0xFFFF5252.toInt(),
        shaftGems = listOf(4, 9, 13),
        edgeGlow = 0xFFFF1744.toInt(),
        runeColor = 0xFFB71C1C.toInt(),
        rearSpikeColor = 0xFF4A4A52.toInt(),
        rearSpikeHi = 0xFFFF5252.toInt()
    )

    // 3. Soulfrost Scythe (pale bone/ivory shaft, bone collar & rear claw, glowing icy cyan-teal blade)
    private fun buildFrostScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFFBCBDA1.toInt(),
        shaftHi = 0xFFE5E6CE.toInt(),
        shaftDark = 0xFF7D8069.toInt(),
        bladeBody = 0xFF146478.toInt(),
        bladeHi = 0xFF4DD0E1.toInt(),
        bladeEdge = 0xFFB2F5FF.toInt(),
        collarColor = 0xFFCFD0B6.toInt(),
        pommelColor = 0xFFA2A48A.toInt(),
        pommelHi = 0xFFF2F3DF.toInt(),
        rearSpikeColor = 0xFFBCBDA1.toInt(),
        rearSpikeHi = 0xFFE5E6CE.toInt()
    )

    // 4. Tempest Scythe (charred wood shaft, cyan flame tail, electric cyan-blue flame crests!)
    private fun buildTempestScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF2B1B17.toInt(),
        shaftHi = 0xFF52352C.toInt(),
        shaftDark = 0xFF1A0F0D.toInt(),
        bladeBody = 0xFF0057A8.toInt(),
        bladeHi = 0xFF00B8FF.toInt(),
        bladeEdge = 0xFF9BF6FF.toInt(),
        collarColor = 0xFF3A4958.toInt(),
        pommelColor = 0xFF00B8FF.toInt(),
        pommelHi = 0xFF9BF6FF.toInt(),
        shaftGems = listOf(11),
        runeColor = 0xFF00E5FF.toInt(),
        rearSpikeColor = 0xFF2B1B17.toInt(),
        rearSpikeHi = 0xFF00E5FF.toInt(),
        extraDecor = { bmp ->
            val cyan = 0xFF00B8FF.toInt()
            val hi = 0xFF9BF6FF.toInt()
            val blue = 0xFF0057A8.toInt()
            // Electric flame tail trailing off the bottom-left pommel
            plot(bmp, 2, 18, cyan); plot(bmp, 1, 17, hi); plot(bmp, 1, 19, blue)
            // Roaring flame tongues licking up off the top blade spine
            listOf(6 to 1, 9 to 1, 12 to 1, 15 to 2).forEach { (fx, fy) ->
                plot(bmp, fx, fy, hi)
                plot(bmp, fx + 1, fy + 1, cyan)
            }
        }
    )

    // 5. Ashen Scythe (pure matte obsidian-black shaft, sleek long slate-grey curved blade)
    private fun buildAshenScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF202226.toInt(),
        shaftHi = 0xFF3F434A.toInt(),
        shaftDark = 0xFF111214.toInt(),
        bladeBody = 0xFF6B7078.toInt(),
        bladeHi = 0xFFA5ABB5.toInt(),
        bladeEdge = 0xFFD9DEE6.toInt(),
        collarColor = 0xFF2F3238.toInt(),
        rearSpikeColor = 0xFF454952.toInt(),
        rearSpikeHi = 0xFF8C929C.toInt()
    )

    // 6. Ulast Scythe (Floor 16 Merchant ONLY, 500g!) — obsidian blade + glowing magenta runes + crown spikes!
    private fun buildUlastScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF111921.toInt(),
        shaftHi = 0xFF2E3845.toInt(),
        shaftDark = 0xFF090D12.toInt(),
        bladeBody = 0xFF17222D.toInt(),
        bladeHi = 0xFF455363.toInt(),
        bladeEdge = 0xFFFF80FF.toInt(),
        collarColor = 0xFF26323F.toInt(),
        pommelColor = 0xFFEA00FF.toInt(),
        pommelHi = 0xFFFFB2FF.toInt(),
        shaftGems = listOf(5, 10, 14),
        edgeGlow = 0xFFEA00FF.toInt(),
        runeColor = 0xFFFF40FF.toInt(),
        rearSpikeColor = 0xFF17222D.toInt(),
        rearSpikeHi = 0xFFEA00FF.toInt(),
        extraDecor = { bmp ->
            val obs = 0xFF111921.toInt()
            val mag = 0xFFEA00FF.toInt()
            val hi = 0xFFFF9BFF.toInt()
            // Jagged dorsal crown horns above the blade collar
            plot(bmp, 14, 1, obs); plot(bmp, 14, 2, mag); plot(bmp, 15, 2, hi)
            plot(bmp, 18, 1, obs); plot(bmp, 18, 2, hi); plot(bmp, 19, 2, mag)
            plot(bmp, 9, 1, mag)
        }
    )

    // 7. Violet Scythe (DM-300 Scrap Metal Boss ONLY!) — razor-white edge, black core, neon violet lightning, bone spiral grip!
    private fun buildVioletScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF181124.toInt(),
        shaftHi = 0xFF9C27B0.toInt(),
        shaftDark = 0xFF0E0A14.toInt(),
        bladeBody = 0xFF15101F.toInt(),
        bladeHi = 0xFFBA68C8.toInt(),
        bladeEdge = 0xFFFFFFFF.toInt(),
        collarColor = 0xFF4A148C.toInt(),
        pommelColor = 0xFF9C27B0.toInt(),
        pommelHi = 0xFFFFFFFF.toInt(),
        shaftGems = listOf(3, 6),
        edgeGlow = 0xFFFFFFFF.toInt(),
        runeColor = 0xFFE040FB.toInt(),
        rearSpikeColor = 0xFF4A148C.toInt(),
        rearSpikeHi = 0xFFE040FB.toInt(),
        extraDecor = { bmp ->
            val bone = 0xFFE8DEC8.toInt()
            val thorn = 0xFF6B0F1A.toInt()
            // Bone-wrapped spiral thorn upper grip along the shaft
            listOf(9, 11, 13).forEach { i ->
                val x = 3 + i
                val y = 21 - i
                plot(bmp, x, y, bone)
                plot(bmp, x + 1, y - 1, thorn)
            }
            // Violet glowing core block at top-right collar
            plot(bmp, 18, 5, 0xFFE040FB.toInt())
            plot(bmp, 18, 6, 0xFFFFFFFF.toInt())
        }
    )

    // Bonus: Miku Twin Scythe in matching reference direction!
    private fun buildMikuTwinScythe(): Bitmap = drawReferenceScythe(
        shaftMain = 0xFF1F2A3A.toInt(),
        shaftHi = 0xFF39C5BB.toInt(),
        shaftDark = 0xFF111822.toInt(),
        bladeBody = 0xFF00838F.toInt(),
        bladeHi = 0xFF00E5FF.toInt(),
        bladeEdge = 0xFFE0FFFF.toInt(),
        collarColor = 0xFFFF4081.toInt(),
        pommelColor = 0xFFFF4081.toInt(),
        pommelHi = 0xFFFFFFFF.toInt(),
        shaftGems = listOf(5, 11),
        runeColor = 0xFFFF4081.toInt(),
        rearSpikeColor = 0xFF00E5FF.toInt(),
        rearSpikeHi = 0xFFFFFFFF.toInt()
    )

    // -------------------------------------------------------------------------
    // 2. UNIQUE TEXTURES FOR ALL 23+ WEAPONS
    // -------------------------------------------------------------------------
    fun tryBuildWeapon(defId: String): Bitmap? {
        tryBuildScythe(defId)?.let { return it }
        return when (defId) {
            "worn_shortsword" -> buildBladeVariant(0xFFA0A8B4.toInt(), 0xFF7D5830.toInt(), 0xFF8C96A6.toInt(), length = 9, width = 1, cross = 2)
            "shortsword" -> buildBladeVariant(0xFFD0D8E4.toInt(), 0xFFB08028.toInt(), 0xFF6B4226.toInt(), length = 10, width = 1, cross = 3)
            "sword" -> buildBladeVariant(0xFFE0E8F2.toInt(), 0xFFFFD04F.toInt(), 0xFF5D4037.toInt(), length = 11, width = 2, cross = 3)
            "longsword" -> buildBladeVariant(0xFFB8D4F5.toInt(), 0xFFFFCA28.toInt(), 0xFF283593.toInt(), length = 13, width = 2, cross = 4)
            "greatsword" -> buildBladeVariant(0xFFE8F0FF.toInt(), 0xFFFFD54F.toInt(), 0xFF4E342E.toInt(), length = 14, width = 3, cross = 4)
            "runic_blade" -> buildBladeVariant(0xFF4CE0E8.toInt(), 0xFF9C27B0.toInt(), 0xFF1A237E.toInt(), length = 12, width = 2, cross = 3, rune = 0xFF80FFFF.toInt())
            "bloodblade" -> buildBladeVariant(0xFFE53935.toInt(), 0xFFFFCA28.toInt(), 0xFF3E1014.toInt(), length = 13, width = 2, cross = 3, rune = 0xFFFF8A80.toInt())
            "rapier" -> buildBladeVariant(0xFFECEFF1.toInt(), 0xFFFFD04F.toInt(), 0xFF6A1B9A.toInt(), length = 14, width = 1, cross = 2, curvedGuard = true)
            "scimitar" -> buildCurvedSaber(0xFFDDE6F2.toInt(), 0xFFFFD04F.toInt())
            "dagger" -> buildBladeVariant(0xFFC0CBD9.toInt(), 0xFF6E7785.toInt(), 0xFF5D4037.toInt(), length = 7, width = 1, cross = 2)
            "dirk" -> buildBladeVariant(0xFF90A4AE.toInt(), 0xFF263238.toInt(), 0xFF4A148C.toInt(), length = 8, width = 1, cross = 2, rune = 0xFFEA80FC.toInt())
            "assassins_blade" -> buildBladeVariant(0xFF37474F.toInt(), 0xFF9C27B0.toInt(), 0xFF14151B.toInt(), length = 9, width = 2, cross = 2, rune = 0xFFFF1744.toInt())
            "gloves" -> buildGloves()
            "cudgel" -> buildClub(0xFF8D6E63.toInt(), 0xFF4E342E.toInt(), spiked = false)
            "mace" -> buildClub(0xFF90A4AE.toInt(), 0xFF546E7A.toInt(), spiked = true)
            "war_hammer" -> buildHammer(0xFFCFD8DC.toInt(), 0xFFFFD04F.toInt())
            "noob_god_hammer" -> buildHammer(0xFFFFEA00.toInt(), 0xFF1E88E5.toInt())
            "hand_axe" -> buildAxeVariant(0xFFBCC5D1.toInt(), 0xFF8D5A34.toInt(), doubleHead = false)
            "battle_axe" -> buildAxeVariant(0xFFD6E0EC.toInt(), 0xFF5D4037.toInt(), doubleHead = true)
            "greataxe" -> buildAxeVariant(0xFFFFCA28.toInt(), 0xFF3E2723.toInt(), doubleHead = true)
            "spear" -> buildPolearm(0xFFB8C4D4.toInt(), 0xFF8C5A34.toInt(), wide = false)
            "glaive" -> buildPolearm(0xFF80D8FF.toInt(), 0xFF4E342E.toInt(), wide = true)
            "whip" -> buildWhip()
            else -> null
        }
    }

    private fun buildBladeVariant(blade: Int, guard: Int, grip: Int, length: Int, width: Int, cross: Int, rune: Int? = null, curvedGuard: Boolean = false): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val bHi = shift(blade, 50); val bLo = shift(blade, -45)
        val start = 20 - length
        for (i in 0..length) {
            val x = 7 + (i * (14 - (12 - length).coerceAtLeast(0) / 2)) / length.coerceAtLeast(1)
            val y = 16 - i
            plot(bmp, x - 1, y - 1, INK); plot(bmp, x + width, y + 1, INK)
            for (w in 0 until width) {
                val c = when {
                    rune != null && i % 3 == 1 && w == 0 -> rune
                    w == 0 -> bHi
                    w == width - 1 -> bLo
                    else -> blade
                }
                plot(bmp, x + w, y, c)
            }
        }
        plot(bmp, (7 + 14).coerceAtMost(21), (16 - length - 1).coerceAtLeast(1), 0xFFFFFFFF.toInt())
        for (d in -cross..cross) {
            plot(bmp, 7 + d, 16 + d, guard)
            if (curvedGuard && d > 0) plot(bmp, 7 + d, 15 + d, guard)
        }
        for (i in 1..3) plot(bmp, 7 - i, 16 + i, grip)
        fill(bmp, 2, 19, 3, 3, INK); plot(bmp, 3, 20, guard)
        if (start < 0) plot(bmp, 20, 2, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildCurvedSaber(blade: Int, guard: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val bHi = shift(blade, 48)
        for (i in 0..12) {
            val x = 7 + i
            val y = (16 - i - (i * i) / 28).coerceIn(2, 21)
            plot(bmp, x, y - 1, INK); plot(bmp, x, y + 2, INK)
            plot(bmp, x, y, bHi); plot(bmp, x, y + 1, blade)
        }
        for (d in -3..3) plot(bmp, 7 + d, 16 + d, guard)
        for (i in 1..3) plot(bmp, 7 - i, 16 + i, 0xFF6B3E1E.toInt())
        return bmp
    }

    private fun buildGloves(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 7, 7, 10, INK); fill(bmp, 5, 8, 5, 8, 0xFF8C5A34.toInt())
        fill(bmp, 13, 6, 7, 10, INK); fill(bmp, 14, 7, 5, 8, 0xFFBA7C47.toInt())
        listOf(5, 7, 9, 14, 16, 18).forEach { sx ->
            plot(bmp, sx, 9, 0xFFE6EDF7.toInt())
        }
        return bmp
    }

    private fun buildClub(head: Int, shaft: Int, spiked: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        for (i in 0..11) {
            val x = 4 + i; val y = 19 - i
            plot(bmp, x, y, shaft); plot(bmp, x, y + 1, INK)
        }
        fill(bmp, 12, 3, 8, 8, INK); fill(bmp, 13, 4, 6, 6, head)
        hline(bmp, 13, 17, 4, shift(head, 40))
        if (spiked) {
            listOf(15 to 2, 20 to 6, 12 to 6, 16 to 11).forEach { (sx, sy) -> plot(bmp, sx, sy, 0xFFFFFFFF.toInt()) }
        }
        return bmp
    }

    private fun buildHammer(metal: Int, trim: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        for (i in 0..13) {
            val x = 4 + i; val y = 19 - i
            plot(bmp, x, y, 0xFF7D4B28.toInt()); plot(bmp, x + 1, y, 0xFF4D2F18.toInt())
        }
        fill(bmp, 10, 3, 11, 8, INK)
        fill(bmp, 11, 4, 9, 6, metal)
        hline(bmp, 11, 19, 4, shift(metal, 45))
        vline(bmp, 15, 4, 9, trim)
        return bmp
    }

    private fun buildAxeVariant(steel: Int, wood: Int, doubleHead: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val sHi = shift(steel, 45)
        for (i in 0..14) {
            val x = 4 + i; val y = 19 - i
            plot(bmp, x - 1, y, INK); plot(bmp, x, y, wood); plot(bmp, x + 1, y, INK)
        }
        for (y in 4..12) for (x in 12..20) {
            if (x - 12 + abs(y - 8) in 3..7) plot(bmp, x, y, if (x >= 18) sHi else steel)
        }
        if (doubleHead) {
            for (y in 4..12) for (x in 6..14) {
                if (14 - x + abs(y - 8) in 3..7) plot(bmp, x, y, if (x <= 8) sHi else steel)
            }
        }
        return bmp
    }

    private fun buildPolearm(steel: Int, wood: Int, wide: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        for (i in 0..14) {
            val x = 3 + i; val y = 20 - i
            plot(bmp, x, y, wood); plot(bmp, x + 1, y, INK)
        }
        for (i in 0..6) {
            val x = 14 + i; val y = 9 - i
            plot(bmp, x - 1, y - 1, INK); plot(bmp, x, y, steel)
            plot(bmp, x, y - 1, 0xFFFFFFFF.toInt())
            if (wide) plot(bmp, x + 1, y + 1, shift(steel, -35))
        }
        return bmp
    }

    private fun buildWhip(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val leather = 0xFF8C5A34.toInt()
        for (i in 0..5) plot(bmp, 4 + i, 19 - i, 0xFF5D4037.toInt())
        val pts = listOf(10 to 13, 12 to 11, 15 to 9, 17 to 10, 18 to 13, 15 to 15, 13 to 18, 16 to 20, 20 to 18, 21 to 14, 19 to 10, 20 to 6)
        pts.forEach { (x, y) -> plot(bmp, x, y, leather); plot(bmp, x, y + 1, INK) }
        plot(bmp, 20, 5, 0xFFFFD04F.toInt())
        return bmp
    }

    // -------------------------------------------------------------------------
    // 3. UNIQUE TEXTURES FOR ALL 16+ ARMORS
    // -------------------------------------------------------------------------
    fun tryBuildArmor(defId: String): Bitmap? = when (defId) {
        "plague_coat" -> buildArmorStyled(0xFF17181E.toInt(), 0xFF2B2E38.toInt(), 0xFFFFD54F.toInt(), style = "trench")
        "cloth" -> buildArmorStyled(0xFF9E917E.toInt(), 0xFF7D705E.toInt(), 0xFF5D4037.toInt(), style = "tunic")
        "padded_vest" -> buildArmorStyled(0xFF7D6A52.toInt(), 0xFFA69276.toInt(), 0xFF4A3728.toInt(), style = "quilt")
        "leather" -> buildArmorStyled(0xFF8C5A34.toInt(), 0xFFBA7C47.toInt(), 0xFFFFD04F.toInt(), style = "vest")
        "studded_leather" -> buildArmorStyled(0xFF6B4832.toInt(), 0xFF996847.toInt(), 0xFFCFD8DC.toInt(), style = "studded")
        "ranger_coat" -> buildArmorStyled(0xFF2E6B38.toInt(), 0xFF479452.toInt(), 0xFF8D6E63.toInt(), style = "trench")
        "mail" -> buildArmorStyled(0xFF8D99AE.toInt(), 0xFFBAC4D4.toInt(), 0xFF455A64.toInt(), style = "chain")
        "chain_hauberk" -> buildArmorStyled(0xFF6C7A8F.toInt(), 0xFF99A7BA.toInt(), 0xFFFFD04F.toInt(), style = "chain")
        "brigandine" -> buildArmorStyled(0xFF8E2424.toInt(), 0xFFC62828.toInt(), 0xFFCFD8DC.toInt(), style = "studded")
        "scale" -> buildArmorStyled(0xFFB5893D.toInt(), 0xFFE3B45B.toInt(), 0xFF5D4037.toInt(), style = "scale")
        "lamellar" -> buildArmorStyled(0xFF546E7A.toInt(), 0xFF90A4AE.toInt(), 0xFFFF7043.toInt(), style = "scale")
        "obsidian_mail" -> buildArmorStyled(0xFF2D233D.toInt(), 0xFF5B477A.toInt(), 0xFFFF6D00.toInt(), style = "chain")
        "plate" -> buildArmorStyled(0xFFB8C4D4.toInt(), 0xFFEBF2FA.toInt(), 0xFFFFD04F.toInt(), style = "plate")
        "paladin_plate" -> buildArmorStyled(0xFFE8EEF7.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFC400.toInt(), style = "plate")
        "dragonscale" -> buildArmorStyled(0xFF1B5E3A.toInt(), 0xFF43A047.toInt(), 0xFFFFEA00.toInt(), style = "scale")
        "dread_plate" -> buildArmorStyled(0xFF4A1424.toInt(), 0xFF880E4F.toInt(), 0xFFFF5252.toInt(), style = "plate")
        "void_mantle" -> buildArmorStyled(0xFF26123B.toInt(), 0xFF6A1B9A.toInt(), 0xFF00E5FF.toInt(), style = "trench")
        "noob_shirt" -> buildArmorStyled(0xFF1E88E5.toInt(), 0xFF64B5F6.toInt(), 0xFFFFEA00.toInt(), style = "tunic")
        "forbidden_titan_armor" -> buildArmorStyled(0xFFFFB300.toInt(), 0xFFFFF176.toInt(), 0xFFFF1744.toInt(), style = "plate")
        "miku_kaito_cloak" -> buildArmorStyled(0xFF1565C0.toInt(), 0xFF42A5F5.toInt(), 0xFFECEFF1.toInt(), style = "trench")
        "miku_idol_suit" -> buildArmorStyled(0xFF263238.toInt(), 0xFF00E5FF.toInt(), 0xFFFF4081.toInt(), style = "tunic")
        "miku_rin_coat" -> buildArmorStyled(0xFFFBC02D.toInt(), 0xFFFFF176.toInt(), 0xFF263238.toInt(), style = "trench")
        "miku_luka_mantle" -> buildArmorStyled(0xFFEC407A.toInt(), 0xFFF8BBD0.toInt(), 0xFFFFD54F.toInt(), style = "trench")
        "miku_diva_plate" -> buildArmorStyled(0xFF7B1FA2.toInt(), 0xFF00E5FF.toInt(), 0xFFFFEA00.toInt(), style = "plate")
        // 7 Distinct Boss-Exclusive Armors
        "boss_ooze_carapace" -> buildArmorStyled(0xFF1B5E20.toInt(), 0xFF76FF03.toInt(), 0xFF00E676.toInt(), style = "scale")
        "boss_tengu_shroud" -> buildArmorStyled(0xFF1E1318.toInt(), 0xFFD50000.toInt(), 0xFFFFD54F.toInt(), style = "trench")
        "boss_scrap_exosuit" -> buildArmorStyled(0xFF795548.toInt(), 0xFFD49254.toInt(), 0xFFFFC107.toInt(), style = "studded")
        "boss_dwarven_aegis" -> buildArmorStyled(0xFF0D47A1.toInt(), 0xFF42A5F5.toInt(), 0xFFFFD54F.toInt(), style = "plate")
        "boss_abyssal_chitin" -> buildArmorStyled(0xFF211717.toInt(), 0xFFFF5722.toInt(), 0xFFFFAB00.toInt(), style = "scale")
        "boss_celestial_regalia" -> buildArmorStyled(0xFFE8F1FA.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFD54F.toInt(), style = "plate")
        "boss_void_sovereign" -> buildArmorStyled(0xFF140E36.toInt(), 0xFF7C4DFF.toInt(), 0xFF00E5FF.toInt(), style = "plate")
        else -> null
    }

    private fun buildArmorStyled(base: Int, hi: Int, trim: Int, style: String): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val lo = shift(base, -40)
        // Shoulders/pauldrons
        val pW = if (style == "plate") 7 else 5
        fill(bmp, 2, 5, pW, 6, INK); fill(bmp, 3, 6, pW - 2, 4, hi)
        fill(bmp, S - 2 - pW, 5, pW, 6, INK); fill(bmp, S - 1 - pW, 6, pW - 2, 4, base)
        // Torso body (trench coats flare longer!)
        val bH = if (style == "trench") 17 else 15
        fill(bmp, 5, 4, 14, bH, INK)
        fill(bmp, 6, 5, 12, bH - 2, base)
        // Neck scoop
        fill(bmp, 9, 4, 6, 3, 0x00000000); hline(bmp, 9, 14, 6, INK)
        // Pattern by armor archetype
        when (style) {
            "trench" -> {
                vline(bmp, 11, 7, 4 + bH - 2, lo); vline(bmp, 12, 7, 4 + bH - 2, INK)
                plot(bmp, 9, 8, hi); plot(bmp, 14, 8, hi) // lapels
                plot(bmp, 10, 10, trim); plot(bmp, 10, 13, trim) // brass buttons
            }
            "chain" -> for (y in 7..16 step 2) for (x in 7..16 step 2) plot(bmp, x + ((y / 2) % 2), y, hi)
            "scale" -> for (y in 7..16 step 3) for (x in 6..16 step 3) {
                hline(bmp, x, x + 1, y, hi); plot(bmp, x, y + 1, lo)
            }
            "studded" -> listOf(8 to 8, 15 to 8, 8 to 11, 15 to 11, 11 to 9).forEach { (rx, ry) -> plot(bmp, rx, ry, trim) }
            "quilt" -> for (y in 7..16) for (x in 6..17) if ((x + y) % 4 == 0) plot(bmp, x, y, hi)
            "plate" -> {
                fill(bmp, 7, 7, 4, 6, hi)
                fill(bmp, 13, 8, 4, 7, lo)
                vline(bmp, 11, 7, 13, trim)
            }
            else -> fill(bmp, 7, 7, 4, 6, hi)
        }
        // Belt & buckle
        hline(bmp, 6, 17, 14, trim)
        fill(bmp, 11, 13, 2, 3, shift(trim, 35))
        return bmp
    }

    // -------------------------------------------------------------------------
    // 4. BRAND-NEW 24x24 INVENTORY & BAG TAB PIXEL LOGOS
    // -------------------------------------------------------------------------
    fun buildBagIcon(tab: BagTab): Bitmap = when (tab) {
        BagTab.MAIN -> buildBackpackLogo()
        BagTab.SCROLL_HOLDER -> buildScrollHolderLogo()
        BagTab.POTION_HOLDER -> buildPotionRackLogo()
        BagTab.SEED_POUCH -> buildSeedPouchLogo()
        BagTab.ACCESSORY_HOLDER -> buildVelvetBoxLogo()
        BagTab.WEAPON_BAG -> buildWeaponRackLogo()
        BagTab.ARMOR_BAG -> buildArmorBagLogo()
        BagTab.COIN_BAG -> buildCoinSackLogo()
    }

    private fun buildBackpackLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val leather = 0xFF9E6230.toInt()
        val hi = 0xFFD49254.toInt()
        val lo = 0xFF5C3516.toInt()
        val gold = 0xFFFFD54F.toInt()
        // Handle loop
        fill(bmp, 9, 2, 6, 3, INK); fill(bmp, 10, 3, 4, 1, lo)
        // Main pack body
        fill(bmp, 4, 5, 16, 16, INK)
        fill(bmp, 5, 6, 14, 14, leather)
        hline(bmp, 6, 17, 6, hi); hline(bmp, 5, 18, 19, lo)
        // Top flap
        fill(bmp, 5, 6, 14, 6, lo); fill(bmp, 6, 7, 12, 4, hi)
        // Two gleaming brass buckle straps
        listOf(7, 15).forEach { sx ->
            vline(bmp, sx, 6, 17, lo)
            fill(bmp, sx - 1, 11, 3, 3, INK)
            plot(bmp, sx, 12, gold)
        }
        // Front pocket
        fill(bmp, 8, 14, 8, 5, INK); fill(bmp, 9, 15, 6, 3, 0xFFBA7C47.toInt())
        return bmp
    }

    private fun buildScrollHolderLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 6, 3, 12, 18, INK)
        fill(bmp, 7, 4, 10, 16, 0xFFE6D3AD.toInt())
        hline(bmp, 7, 16, 12, 0xFF8C5528.toInt())
        fill(bmp, 10, 10, 4, 4, 0xFFD93B3B.toInt())
        return bmp
    }

    private fun buildPotionRackLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 10, 6, 10, INK); fill(bmp, 5, 11, 4, 8, 0xFFE53935.toInt())
        fill(bmp, 14, 10, 6, 10, INK); fill(bmp, 15, 11, 4, 8, 0xFF29B6F6.toInt())
        fill(bmp, 9, 5, 6, 15, INK); fill(bmp, 10, 6, 4, 13, 0xFF43A047.toInt())
        plot(bmp, 11, 9, 0xFFFFFFFF.toInt()); plot(bmp, 6, 13, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildSeedPouchLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 6, 8, 12, 12, INK); fill(bmp, 7, 9, 10, 10, 0xFF3E8E41.toInt())
        hline(bmp, 7, 16, 9, 0xFFFFD54F.toInt())
        fill(bmp, 10, 4, 4, 4, 0xFF72CF4C.toInt())
        plot(bmp, 11, 14, 0xFFBCF774.toInt()); plot(bmp, 13, 13, 0xFFFFEA00.toInt())
        return bmp
    }

    private fun buildVelvetBoxLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 7, 16, 12, INK); fill(bmp, 5, 8, 14, 10, 0xFF6A1B9A.toInt())
        hline(bmp, 5, 18, 11, 0xFFFFD54F.toInt())
        fill(bmp, 10, 10, 4, 4, 0xFF4CE0E8.toInt())
        plot(bmp, 11, 11, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildWeaponRackLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        for (i in 0..14) {
            plot(bmp, 4 + i, 19 - i, 0xFFDCE6F2.toInt())
            plot(bmp, 19 - i, 19 - i, 0xFFA8B4C4.toInt())
        }
        plot(bmp, 8, 15, 0xFFFFD54F.toInt()); plot(bmp, 15, 15, 0xFFFFD54F.toInt())
        return bmp
    }

    private fun buildArmorBagLogo(): Bitmap = buildArmorStyled(0xFF4F8AE0.toInt(), 0xFF90CAF9.toInt(), 0xFFFFD54F.toInt(), "plate")

    private fun buildCoinSackLogo(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 5, 8, 14, 13, INK); fill(bmp, 6, 9, 12, 11, 0xFFD4A028.toInt())
        fill(bmp, 7, 10, 10, 5, 0xFFFFE066.toInt())
        hline(bmp, 6, 17, 9, 0xFF8C5D0E.toInt())
        plot(bmp, 9, 12, 0xFFFFFFFF.toInt()); plot(bmp, 14, 15, 0xFFFFFFFF.toInt())
        return bmp
    }

    /** Crisp 24x24 diagonal steel blacksmith wrench with C-jaw head and leather grip wrap. */
    fun buildRepairTool(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val steelDark = 0xFF4D6078.toInt()
        val steelMid = 0xFF8FA8C8.toInt()
        val steelHi = 0xFFD8ECFF.toInt()
        val cyanGlow = 0xFF4FC3F7.toInt()
        val gripDark = 0xFF5D3A1A.toInt()
        val gripLight = 0xFF8F5E30.toInt()

        // Diagonal shaft from bottom-left (4, 19) to top-right (15, 8)
        for (i in 0..11) {
            val x = 4 + i
            val y = 19 - i
            fill(bmp, x - 1, y - 1, 4, 4, INK)
        }
        // Inner shaft steel & grip wrap
        for (i in 0..11) {
            val x = 4 + i
            val y = 19 - i
            val isGrip = i in 2..6
            val base = if (isGrip) gripDark else steelDark
            val mid = if (isGrip) gripLight else steelMid
            plot(bmp, x, y, mid)
            plot(bmp, x + 1, y, base)
            plot(bmp, x, y + 1, base)
            if (!isGrip) plot(bmp, x, y - 1, steelHi)
        }
        // Bottom-left pommel ring with cyan repair sheen
        fill(bmp, 2, 18, 5, 5, INK)
        fill(bmp, 3, 19, 3, 3, steelMid)
        plot(bmp, 4, 20, cyanGlow)
        // Top-right C-jaw wrench head
        fill(bmp, 12, 3, 9, 9, INK)
        fill(bmp, 13, 4, 7, 7, steelDark)
        fill(bmp, 13, 4, 6, 5, steelMid)
        hline(bmp, 14, 18, 4, steelHi)
        vline(bmp, 13, 4, 8, steelHi)
        // Carve out open C-jaw slot pointing top-right
        fill(bmp, 17, 4, 4, 4, 0x00000000)
        plot(bmp, 16, 6, INK)
        plot(bmp, 16, 7, INK)
        plot(bmp, 17, 8, INK)
        plot(bmp, 18, 8, INK)
        plot(bmp, 19, 8, INK)
        plot(bmp, 16, 5, INK)
        plot(bmp, 16, 4, INK)
        plot(bmp, 17, 3, INK)
        // Small cyan oil/anvil glint on the wrench collar
        plot(bmp, 14, 8, cyanGlow)
        plot(bmp, 15, 7, 0xFFFFFFFF.toInt())
        return bmp
    }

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
