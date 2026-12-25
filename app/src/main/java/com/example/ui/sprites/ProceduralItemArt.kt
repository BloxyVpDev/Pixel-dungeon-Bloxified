package com.example.ui.sprites

import android.graphics.Bitmap
import com.example.game.data.MikuCatalog
import com.example.game.model.ItemCategory
import com.example.game.model.ItemInstance
import kotlin.math.abs

/**
 * High-detail 24x24 procedural pixel-art item renderer inspired by Shattered Pixel Dungeon.
 * Renders glass flasks with curved highlights, wax-sealed parchment scrolls, beveled swords,
 * ornate faceted wands, hammered plate armor, shimmering gold coin stacks, rings, and seeds.
 * Returns null for bespoke named items so SpriteCache falls back to their custom matrices.
 */
object ProceduralItemArt {
    private const val S = 24
    private const val INK = 0xFF0E1017.toInt()

    fun tryBuildItem(key: String, item: ItemInstance): Bitmap? = when {
        key.startsWith("potion_") || key.startsWith("miku_pot_") -> {
            val liquid = if (key.startsWith("miku_pot_")) {
                MikuCatalog.POTION_COLORS[key] ?: 0xFF00E5FF.toInt()
            } else {
                item.potionKind?.colorHex?.toInt() ?: 0xFFE53935.toInt()
            }
            buildPotion(liquid)
        }
        key.startsWith("scroll_") || key.startsWith("miku_scroll_") -> {
            val rune = when {
                key.startsWith("miku_scroll_") -> MikuCatalog.SCROLL_COLORS[key] ?: 0xFF4CE0E8.toInt()
                key == "scroll_DEATH" -> 0xFF9C27B0.toInt()
                key == "scroll_UPGRADE" -> 0xFF29B6F6.toInt()
                key == "scroll_ENCHANT" -> 0xFFFFD04F.toInt()
                key == "scroll_IDENTIFY" -> 0xFF26C6DA.toInt()
                key == "scroll_REMOVE_CURSE" -> 0xFFECEFF1.toInt()
                key == "scroll_MAGIC_MAPPING" -> 0xFF66BB6A.toInt()
                key == "scroll_REBIRTH" -> 0xFFFFEB3B.toInt()
                else -> 0xFFD93B3B.toInt()
            }
            buildScroll(rune, glowing = key == "miku_scroll_mega_upgrade" || key == "miku_scroll_all_enchant")
        }
        key.startsWith("wand_") -> {
            val gem = item.wandKind?.colorHex?.toInt() ?: 0xFF53A8FF.toInt()
            buildWand(gem)
        }
        key.startsWith("seed_") || key.startsWith("miku_seed_") -> {
            val col = if (key.startsWith("miku_seed_")) {
                MikuCatalog.SEED_COLORS[key] ?: 0xFF4CE0E8.toInt()
            } else {
                item.seedKind?.colorHex?.toInt() ?: 0xFF47B354.toInt()
            }
            buildSeed(col, special = key == "seed_S15_SILVIA_SEED" || key == "seed_UNOBTAINABLE_URAS")
        }
        key.startsWith("ring_") -> {
            val colors = listOf(0xFFE53935, 0xFFFFB300, 0xFF42A5F5, 0xFF66BB6A, 0xFFAB47BC, 0xFF26C6DA, 0xFFEC407A, 0xFFFF7043)
            val gem = if (key == "ring_BALLER") 0xFFFF1744.toInt()
            else colors[(item.ringKind?.ordinal ?: 0) % colors.size].toInt()
            buildRing(gem)
        }
        key == "gold" -> buildGold()
        key == "key" -> buildKey()
        key == "weapon" || key == "bloodblade" -> {
            val blade = if (key == "bloodblade") 0xFFE53935.toInt() else weaponTierColor(item.tier)
            buildSword(blade, isBlood = key == "bloodblade")
        }
        key == "dagger" -> buildDagger(weaponTierColor(item.tier))
        key == "axe" -> buildAxe(weaponTierColor(item.tier))
        key == "spear" -> buildSpear(weaponTierColor(item.tier))
        key == "shield" -> buildShield(weaponTierColor(item.tier))
        key == "bow" -> buildBow()
        key == "staff" -> buildStaff()
        key == "armor" || key.startsWith("armor_") -> {
            val tint = when (key) {
                "armor_noob" -> 0xFF3E7FE0.toInt()
                "armor_titan" -> 0xFFFFC400.toInt()
                "armor_miku_idol" -> 0xFF00E5FF.toInt()
                "armor_miku_rin" -> 0xFFFFD54F.toInt()
                "armor_miku_luka" -> 0xFFF48FB1.toInt()
                "armor_miku_diva" -> 0xFFEA80FC.toInt()
                else -> when (item.tier) {
                    1 -> 0xFFA69885.toInt()
                    2 -> 0xFF94613A.toInt()
                    3 -> 0xFFA7B1C2.toInt()
                    4 -> 0xFFC29048.toInt()
                    5 -> 0xFFD9E3F5.toInt()
                    else -> 0xFF9E78E0.toInt()
                }
            }
            buildArmor(tint)
        }
        else -> null
    }

    private fun weaponTierColor(tier: Int): Int = when (tier) {
        1 -> 0xFFABB4C4.toInt()
        2 -> 0xFFC2CFE0.toInt()
        3 -> 0xFF91DBEE.toInt()
        4 -> 0xFF7CABFA.toInt()
        5 -> 0xFFFFD466.toInt()
        else -> 0xFFEB596D.toInt()
    }

    private fun buildPotion(liquid: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val liqHi = shift(liquid, 48)
        val liqLo = shift(liquid, -42)
        // Cork stopper
        fill(bmp, 9, 2, 6, 3, INK)
        fill(bmp, 10, 3, 4, 2, 0xFFBA7C47.toInt())
        hline(bmp, 10, 12, 3, 0xFFD99E68.toInt())
        // Glass flask rim & neck
        fill(bmp, 8, 5, 8, 2, INK)
        hline(bmp, 9, 14, 5, 0xFFDDF5FF.toInt())
        fill(bmp, 9, 7, 6, 3, INK)
        fill(bmp, 10, 7, 4, 3, 0xFFB8E2F2.toInt())
        vline(bmp, 10, 7, 9, 0xFFFFFFFF.toInt())
        // Round bulbous flask body outline + liquid
        for (y in 9..20) {
            val dy = y - 14.5f
            val rx = when {
                y == 9 || y == 20 -> 4
                y == 10 || y == 19 -> 6
                else -> 7
            }
            for (dx in -rx..rx) {
                val x = 12 + dx
                val isEdge = abs(dx) == rx || y == 20 || (y == 9 && abs(dx) >= 2)
                val col = when {
                    isEdge -> INK
                    y <= 11 -> if (dx == -3 || dx == -2) 0xFFFFFFFF.toInt() else 0xFFCDEBF7.toInt()
                    y == 12 -> liqHi
                    else -> {
                        val shade = (dx * 4) + (dy.toInt() * 5)
                        when {
                            shade < -18 -> liqHi
                            shade > 16 -> liqLo
                            else -> liquid
                        }
                    }
                }
                plot(bmp, x, y, col)
            }
        }
        // Crisp curved glass specular reflection on left side
        vline(bmp, 7, 13, 16, 0xFFFFFFFF.toInt())
        plot(bmp, 8, 12, 0xFFFFFFFF.toInt())
        plot(bmp, 8, 17, 0xFFE6FAFF.toInt())
        // Tiny bubble highlights inside potion
        plot(bmp, 14, 15, 0xFFFFFFFF.toInt())
        plot(bmp, 12, 17, liqHi)
        return bmp
    }

    private fun buildScroll(rune: Int, glowing: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val paper = if (glowing) 0xFFFFF8E1.toInt() else 0xFFE8D8B5.toInt()
        val paperLo = shift(paper, -32)
        val paperHi = shift(paper, 22)
        val wood = 0xFF8C5528.toInt()
        val woodHi = 0xFFBF7D45.toInt()

        // Top rolled scroll cylinder
        fill(bmp, 4, 3, 16, 4, INK)
        fill(bmp, 5, 4, 14, 2, paper)
        hline(bmp, 5, 18, 4, paperHi)
        fill(bmp, 3, 4, 2, 2, woodHi)
        fill(bmp, 19, 4, 2, 2, wood)

        // Unrolled parchment body
        fill(bmp, 5, 7, 14, 11, INK)
        fill(bmp, 6, 7, 12, 11, paper)
        vline(bmp, 6, 7, 17, paperHi)
        vline(bmp, 17, 7, 17, paperLo)

        // Horizontal ornate ink text lines
        listOf(9, 12, 15).forEach { ry ->
            hline(bmp, 8, 15, ry, paperLo)
        }
        // Colored arcane wax seal / ribbon band in center
        val runeHi = shift(rune, 42)
        val runeLo = shift(rune, -36)
        hline(bmp, 6, 17, 12, runeLo)
        fill(bmp, 9, 9, 6, 6, INK)
        fill(bmp, 10, 10, 4, 4, rune)
        plot(bmp, 10, 10, runeHi)
        plot(bmp, 11, 11, 0xFFFFFFFF.toInt())
        plot(bmp, 13, 13, runeLo)

        // Bottom rolled scroll cylinder
        fill(bmp, 4, 17, 16, 4, INK)
        fill(bmp, 5, 18, 14, 2, paperLo)
        hline(bmp, 5, 18, 18, paper)
        fill(bmp, 3, 18, 2, 2, woodHi)
        fill(bmp, 19, 18, 2, 2, wood)
        return bmp
    }

    private fun buildWand(gem: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val wood = 0xFF8F5930.toInt()
        val woodHi = 0xFFC78850.toInt()
        val woodLo = 0xFF4F2E14.toInt()
        val gold = 0xFFFFD04F.toInt()
        val gemHi = shift(gem, 52)
        val gemLo = shift(gem, -45)

        // Diagonal wooden shaft from bottom-left (3,20) to upper-right (15,8)
        for (i in 0..12) {
            val x = 3 + i
            val y = 20 - i
            plot(bmp, x - 1, y - 1, INK)
            plot(bmp, x + 1, y + 1, INK)
            plot(bmp, x, y - 1, woodHi)
            plot(bmp, x, y, wood)
            plot(bmp, x + 1, y, woodLo)
        }
        // Gold pommel cap
        fill(bmp, 2, 19, 3, 3, INK)
        plot(bmp, 3, 20, gold)

        // Gold collar prongs cradling the crystal orb
        fill(bmp, 14, 6, 4, 4, INK)
        fill(bmp, 15, 7, 2, 2, gold)
        plot(bmp, 15, 7, 0xFFFFF4C2.toInt())

        // Glowing faceted arcane gem orb at tip (18,5)
        for (y in 2..9) for (x in 15..22) {
            val d = abs(x - 18) + abs(y - 5)
            when {
                d == 4 -> plot(bmp, x, y, INK)
                d <= 3 -> {
                    val col = when {
                        x == 17 && y == 4 -> 0xFFFFFFFF.toInt()
                        d <= 1 -> gemHi
                        x + y > 24 -> gemLo
                        else -> gem
                    }
                    plot(bmp, x, y, col)
                }
            }
        }
        // Crisp sparkle pixel beside orb
        plot(bmp, 14, 2, 0xFFFFFFFF.toInt())
        plot(bmp, 22, 8, gemHi)
        return bmp
    }

    private fun buildSeed(col: Int, special: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val hi = shift(col, 48)
        val lo = shift(col, -44)
        // Little fresh sprouting leaf on top
        fill(bmp, 11, 4, 5, 4, INK)
        plot(bmp, 12, 5, 0xFF72CF4C.toInt()); plot(bmp, 13, 5, 0xFFBCF774.toInt())
        plot(bmp, 14, 4, 0xFF72CF4C.toInt()); plot(bmp, 11, 6, 0xFF2E7D32.toInt())
        // Plump teardrop seed body
        for (y in 7..19) {
            val rx = when {
                y == 7 || y == 19 -> 2
                y == 8 || y == 18 -> 4
                y == 9 || y == 17 -> 5
                else -> 6
            }
            for (dx in -rx..rx) {
                val x = 12 + dx
                val edge = abs(dx) == rx || y == 19 || (y == 7 && abs(dx) >= 1)
                val c = when {
                    edge -> INK
                    special && (dx == 0 || y == 13) -> 0xFFFFEA00.toInt()
                    dx <= -2 && y in 10..14 -> hi
                    dx >= 2 || y >= 16 -> lo
                    else -> col
                }
                plot(bmp, x, y, c)
            }
        }
        // Crisp glossy sheen dot
        plot(bmp, 9, 11, 0xFFFFFFFF.toInt())
        plot(bmp, 9, 12, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildSword(steel: Int, isBlood: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val sHi = if (isBlood) 0xFFFFB2AB.toInt() else shift(steel, 54)
        val sLo = if (isBlood) 0xFF8C1E24.toInt() else shift(steel, -46)
        val gold = 0xFFFFD04F.toInt()
        val goldLo = 0xFFAD7117.toInt()
        val grip = 0xFF6B3E1E.toInt()

        // Double-edged diagonal blade from (8,15) to (20,3)
        for (i in 0..12) {
            val x = 8 + i
            val y = 15 - i
            plot(bmp, x - 2, y - 1, INK)
            plot(bmp, x + 2, y + 1, INK)
            plot(bmp, x - 1, y - 1, sHi)
            plot(bmp, x, y - 1, 0xFFFFFFFF.toInt())
            plot(bmp, x, y, steel)
            plot(bmp, x + 1, y, sLo)
        }
        // Sharp tip outline
        plot(bmp, 20, 2, INK); plot(bmp, 21, 3, INK); plot(bmp, 21, 2, INK)

        // Ornate gilded crossguard
        for (d in -3..3) {
            val gx = 8 + d
            val gy = 15 + d
            plot(bmp, gx, gy - 1, INK); plot(bmp, gx, gy + 1, INK)
            plot(bmp, gx, gy, if (d < 0) gold else goldLo)
        }
        plot(bmp, 8, 15, 0xFFFFF4C2.toInt())
        // Leather-wrapped hilt
        for (i in 1..3) {
            plot(bmp, 7 - i, 16 + i, INK)
            plot(bmp, 9 - i, 16 + i, INK)
            plot(bmp, 8 - i, 16 + i, if (i % 2 == 0) grip else goldLo)
        }
        // Heavy golden pommel
        fill(bmp, 2, 19, 4, 4, INK)
        fill(bmp, 3, 20, 2, 2, gold)
        plot(bmp, 3, 20, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildDagger(steel: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val sHi = shift(steel, 52)
        val sLo = shift(steel, -44)
        for (i in 0..8) {
            val x = 10 + i
            val y = 13 - i
            plot(bmp, x - 1, y - 1, INK); plot(bmp, x + 1, y + 1, INK)
            plot(bmp, x, y - 1, sHi)
            plot(bmp, x, y, steel)
            plot(bmp, x + 1, y, sLo)
        }
        plot(bmp, 19, 4, INK)
        // Small iron crossguard & grip
        for (d in -2..2) plot(bmp, 9 + d, 14 + d, if (d == 0) 0xFFFFD04F.toInt() else 0xFF7D8596.toInt())
        for (i in 1..4) plot(bmp, 9 - i, 14 + i, 0xFF6B3E1E.toInt())
        fill(bmp, 4, 18, 3, 3, INK)
        plot(bmp, 5, 19, 0xFFFFD04F.toInt())
        return bmp
    }

    private fun buildAxe(steel: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val sHi = shift(steel, 50)
        val sLo = shift(steel, -42)
        // Diagonal sturdy oak shaft
        for (i in 0..14) {
            val x = 4 + i
            val y = 19 - i
            plot(bmp, x - 1, y, INK); plot(bmp, x + 1, y, INK)
            plot(bmp, x, y, 0xFF8C5A34.toInt())
            plot(bmp, x, y - 1, 0xFFBA7C47.toInt())
        }
        // Gleaming curved battle-axe blade head
        for (y in 4..13) for (x in 11..20) {
            val dist = (x - 12) + abs(y - 8)
            if (dist in 3..8) {
                val c = when {
                    dist == 8 || y == 4 || y == 13 -> INK
                    dist == 7 -> 0xFFFFFFFF.toInt()
                    dist >= 5 -> sHi
                    else -> if (y > 9) sLo else steel
                }
                plot(bmp, x, y, c)
            }
        }
        return bmp
    }

    private fun buildSpear(steel: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val sHi = shift(steel, 50)
        for (i in 0..13) {
            val x = 3 + i
            val y = 20 - i
            plot(bmp, x, y, 0xFF8C5A34.toInt())
            plot(bmp, x, y + 1, 0xFF4D2F18.toInt())
        }
        // Razor spearhead
        for (i in 0..5) {
            val x = 15 + i
            val y = 8 - i
            plot(bmp, x - 1, y - 1, INK); plot(bmp, x + 1, y + 1, INK)
            plot(bmp, x, y - 1, 0xFFFFFFFF.toInt())
            plot(bmp, x, y, sHi)
            plot(bmp, x + 1, y, steel)
        }
        plot(bmp, 15, 8, 0xFFFFD04F.toInt())
        return bmp
    }

    private fun buildShield(steel: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val sHi = shift(steel, 42)
        val sLo = shift(steel, -38)
        val gold = 0xFFFFD04F.toInt()
        for (y in 3..20) {
            val rx = when {
                y < 12 -> 7
                else -> (7 - (y - 11) * 0.72f).toInt().coerceAtLeast(1)
            }
            for (dx in -rx..rx) {
                val x = 12 + dx
                val edge = abs(dx) == rx || y == 3 || y == 20
                val trim = abs(dx) == rx - 1 || y == 4
                val c = when {
                    edge -> INK
                    trim -> gold
                    dx == 0 || y == 10 -> gold
                    dx < 0 && y < 12 -> sHi
                    dx > 1 || y > 13 -> sLo
                    else -> steel
                }
                plot(bmp, x, y, c)
            }
        }
        plot(bmp, 11, 9, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildBow(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val wood = 0xFF9C602D.toInt()
        val woodHi = 0xFFC9874A.toInt()
        // Curved bow limbs
        for (y in 3..20) {
            val curve = ((11.5f - y) * (11.5f - y) / 14f).toInt()
            val x = 7 + curve
            plot(bmp, x - 1, y, INK); plot(bmp, x + 1, y, INK)
            plot(bmp, x, y, if (y == 11 || y == 12) 0xFFFFD04F.toInt() else if (y < 11) woodHi else wood)
        }
        // Taut glowing bowstring
        vline(bmp, 15, 4, 19, 0xFFE6FAFF.toInt())
        // Nocked gleaming arrow
        hline(bmp, 7, 19, 11, 0xFF8C5A34.toInt())
        plot(bmp, 19, 10, 0xFFFFFFFF.toInt()); plot(bmp, 20, 11, 0xFFFFFFFF.toInt()); plot(bmp, 19, 12, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildStaff(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        for (i in 0..14) {
            val x = 4 + i
            val y = 19 - i
            plot(bmp, x, y, 0xFF7D4B28.toInt())
            plot(bmp, x, y + 1, 0xFF422410.toInt())
        }
        fill(bmp, 15, 3, 6, 6, INK)
        fill(bmp, 16, 4, 4, 4, 0xFF4CE0E8.toInt())
        fill(bmp, 17, 5, 2, 2, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildArmor(tint: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val hi = shift(tint, 44)
        val lo = shift(tint, -44)
        val gold = 0xFFFFD04F.toInt()
        // Pauldrons (shoulders)
        fill(bmp, 2, 5, 6, 6, INK); fill(bmp, 3, 6, 4, 4, hi)
        fill(bmp, 16, 5, 6, 6, INK); fill(bmp, 17, 6, 4, 4, tint)
        // Chest cuirass body
        fill(bmp, 5, 4, 14, 16, INK)
        fill(bmp, 6, 5, 12, 14, tint)
        // Neck scoop cutout
        fill(bmp, 9, 4, 6, 3, 0x00000000)
        hline(bmp, 9, 14, 6, INK)
        // Beveled breastplate highlight & bottom shade
        fill(bmp, 7, 7, 4, 7, hi)
        vline(bmp, 8, 8, 12, shift(hi, 22))
        fill(bmp, 13, 8, 4, 9, lo)
        hline(bmp, 6, 17, 18, lo)
        // Ornate gilded belt & chest crest
        hline(bmp, 6, 17, 14, gold)
        fill(bmp, 11, 13, 2, 3, 0xFFFFF4C2.toInt())
        hline(bmp, 6, 17, 15, 0xFFAD7117.toInt())
        // Lower tassets split
        fill(bmp, 11, 17, 2, 3, 0x00000000)
        vline(bmp, 10, 17, 19, INK); vline(bmp, 13, 17, 19, INK)
        return bmp
    }

    private fun buildRing(gem: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val gold = 0xFFFFD04F.toInt()
        val goldLo = 0xFFB07213.toInt()
        for (y in 8..19) for (x in 6..17) {
            val dx = abs(x - 11.5f)
            val dy = abs(y - 13.5f)
            val d = dx * dx + dy * dy
            when {
                d in 26f..36f -> plot(bmp, x, y, INK)
                d in 14f..26f -> plot(bmp, x, y, if (y < 14) gold else goldLo)
                d in 9f..14f -> plot(bmp, x, y, INK)
            }
        }
        // Gleaming inset ring gemstone
        fill(bmp, 9, 4, 6, 6, INK)
        fill(bmp, 10, 5, 4, 4, gem)
        plot(bmp, 10, 5, 0xFFFFFFFF.toInt())
        plot(bmp, 13, 8, shift(gem, -48))
        return bmp
    }

    private fun buildGold(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val coin = 0xFFFFD04F.toInt()
        val coinHi = 0xFFFFF4C2.toInt()
        val coinLo = 0xFFB07213.toInt()
        listOf(7 to 13, 15 to 12, 11 to 16, 12 to 9).forEach { (cx, cy) ->
            for (y in cy - 3..cy + 3) for (x in cx - 3..cx + 3) {
                val d = abs(x - cx) + abs(y - cy)
                when {
                    d == 4 -> plot(bmp, x, y, INK)
                    d <= 3 -> plot(bmp, x, y, when {
                        x == cx - 1 && y == cy - 1 -> coinHi
                        x > cx || y > cy -> coinLo
                        else -> coin
                    })
                }
            }
        }
        return bmp
    }

    private fun buildKey(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        val gold = 0xFFFFD04F.toInt()
        val goldLo = 0xFFB07213.toInt()
        fill(bmp, 4, 7, 8, 8, INK)
        fill(bmp, 5, 8, 6, 6, gold)
        fill(bmp, 7, 10, 2, 2, INK)
        hline(bmp, 12, 20, 10, INK); hline(bmp, 12, 20, 12, INK)
        hline(bmp, 12, 19, 11, gold)
        plot(bmp, 19, 11, 0xFFFFFFFF.toInt())
        fill(bmp, 15, 13, 2, 3, goldLo)
        fill(bmp, 18, 13, 2, 4, gold)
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
