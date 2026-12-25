package com.example.ui.sprites

import android.graphics.Bitmap
import com.example.game.model.ArtifactKind
import com.example.game.model.FoodKind
import com.example.game.model.ItemCategory
import com.example.game.model.ItemInstance
import kotlin.math.abs

/**
 * Hand-crafted 24x24 pixel-art icons for the 16 new Foods and 8 new Accessories.
 * Ensures every single new shop item, feast, and relic reads vividly at inventory size.
 */
object ExpansionItemArt {
    private const val S = 24
    private const val INK = 0xFF0A0B10.toInt()

    fun tryBuild(item: ItemInstance): Bitmap? {
        if (item.category == ItemCategory.FOOD) {
            val fk = FoodKind.entries.firstOrNull { it.defId == item.defId } ?: return null
            return buildFood(fk)
        }
        if (item.category == ItemCategory.ARTIFACT) {
            return buildAccessory(item.artifactKind ?: return null)
        }
        return null
    }

    private fun buildFood(kind: FoodKind): Bitmap? = when (kind) {
        FoodKind.BREAD -> buildBread()
        FoodKind.CHEESE -> buildCheese()
        FoodKind.APPLE -> buildApple()
        FoodKind.BERRY_CAKE -> buildCake()
        FoodKind.ROAST_BEEF -> buildMeat(0xFF8D2824.toInt(), 0xFFD96459.toInt(), 0xFFEFEBE9.toInt())
        FoodKind.STEW -> buildBowl(0xFF6D4C41.toInt(), 0xFF8D6E63.toInt(), 0xFFD7CCC8.toInt())
        FoodKind.HONEY -> buildJar(0xFFFFB300.toInt(), 0xFFFFE57F.toInt())
        FoodKind.FISH -> buildFish()
        FoodKind.RAMEN -> buildBowl(0xFFE65100.toInt(), 0xFFFFCC80.toInt(), 0xFF66BB6A.toInt())
        FoodKind.SUSHI -> buildSushi()
        FoodKind.CHOCOLATE -> buildChocolate()
        FoodKind.DRAGON_PEPPER -> buildPepper()
        FoodKind.SOUP -> buildBowl(0xFF2E7D32.toInt(), 0xFF81C784.toInt(), 0xFFFFF59D.toInt())
        FoodKind.WAFFLE -> buildWaffle()
        FoodKind.STEAK -> buildMeat(0xFF5D1D1D.toInt(), 0xFFB71C1C.toInt(), 0xFFFFD54F.toInt())
        FoodKind.NECTAR -> buildJar(0xFF40C4FF.toInt(), 0xFFE1F5FE.toInt())
        else -> null
    }

    private fun buildAccessory(kind: ArtifactKind): Bitmap? = when (kind) {
        ArtifactKind.VAMPIRE_FANG -> buildFang()
        ArtifactKind.PHOENIX_FEATHER -> buildFeather()
        ArtifactKind.STORM_COMPASS -> buildCompass()
        ArtifactKind.IRON_HEART -> buildHeart()
        ArtifactKind.SHADOW_LANTERN -> buildLantern()
        ArtifactKind.MIDAS_COIN -> buildMidasCoin()
        ArtifactKind.CHRONO_HOURGLASS -> buildHourglass()
        ArtifactKind.CELESTIAL_CROWN -> buildCrown()
        else -> null
    }

    // ---- Foods ----
    private fun buildBread(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 3, 9, 18, 9, INK); fill(bmp, 5, 7, 14, 3, INK)
        fill(bmp, 4, 10, 16, 7, 0xFFC57C36.toInt())
        fill(bmp, 6, 8, 12, 3, 0xFFE6A453.toInt())
        hline(bmp, 7, 15, 8, 0xFFFFD18A.toInt())
        listOf(7, 11, 15).forEach { x -> plot(bmp, x, 11, 0xFF7A4415.toInt()); plot(bmp, x + 1, 12, 0xFF7A4415.toInt()) }
        return bmp
    }

    private fun buildCheese(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 10, 16, 9, INK); fill(bmp, 7, 7, 12, 4, INK)
        fill(bmp, 5, 11, 14, 7, 0xFFFFB300.toInt())
        fill(bmp, 8, 8, 10, 4, 0xFFFFE066.toInt())
        listOf(8 to 14, 14 to 13, 12 to 16, 15 to 16).forEach { (x, y) -> fill(bmp, x, y, 2, 2, 0xFFD98200.toInt()) }
        return bmp
    }

    private fun buildApple(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 11, 3, 2, 4, 0xFF5D4037.toInt())
        fill(bmp, 13, 3, 4, 3, INK); fill(bmp, 13, 4, 3, 2, 0xFF66BB6A.toInt())
        fill(bmp, 5, 7, 14, 13, INK); fill(bmp, 6, 8, 12, 11, 0xFFFFB300.toInt())
        fill(bmp, 7, 9, 8, 7, 0xFFFFE57F.toInt())
        plot(bmp, 8, 10, 0xFFFFFFFF.toInt()); plot(bmp, 8, 11, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildCake(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 9, 16, 11, INK)
        fill(bmp, 5, 13, 14, 6, 0xFFD99E68.toInt())
        fill(bmp, 5, 10, 14, 4, 0xFFFFF8E1.toInt())
        hline(bmp, 5, 18, 15, 0xFFE91E63.toInt())
        fill(bmp, 10, 6, 4, 4, INK); fill(bmp, 11, 7, 2, 2, 0xFFFF1744.toInt()); plot(bmp, 11, 7, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildMeat(body: Int, hi: Int, bone: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 8, 16, 11, INK); fill(bmp, 5, 9, 14, 9, body)
        fill(bmp, 6, 10, 10, 5, hi)
        fill(bmp, 10, 11, 4, 4, bone); plot(bmp, 11, 12, INK)
        plot(bmp, 7, 11, 0xFFFFCDD2.toInt())
        return bmp
    }

    private fun buildBowl(broth: Int, top1: Int, top2: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 3, 10, 18, 9, INK); fill(bmp, 4, 12, 16, 6, 0xFF8D6E63.toInt())
        hline(bmp, 5, 18, 17, 0xFF4E342E.toInt())
        fill(bmp, 4, 9, 16, 4, INK); fill(bmp, 5, 10, 14, 3, broth)
        plot(bmp, 7, 11, top1); plot(bmp, 10, 10, top2); plot(bmp, 14, 11, top1); plot(bmp, 16, 10, top2)
        // Steam wisps
        plot(bmp, 9, 5, 0xFFFFFFFF.toInt()); plot(bmp, 10, 4, 0xFFE0E0E0.toInt()); plot(bmp, 14, 6, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildJar(liquid: Int, hi: Int): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 7, 4, 10, 3, INK); fill(bmp, 8, 5, 8, 2, 0xFF8D6E63.toInt())
        fill(bmp, 6, 7, 12, 13, INK); fill(bmp, 7, 8, 10, 11, liquid)
        fill(bmp, 8, 9, 3, 7, hi); plot(bmp, 9, 10, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildFish(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 6, 9, 12, 8, INK); fill(bmp, 7, 10, 10, 6, 0xFF78909C.toInt())
        hline(bmp, 8, 15, 11, 0xFFCFD8DC.toInt())
        fill(bmp, 17, 8, 4, 10, INK); fill(bmp, 18, 10, 2, 6, 0xFF546E7A.toInt())
        plot(bmp, 8, 11, INK); plot(bmp, 11, 13, 0xFFECEFF1.toInt()); plot(bmp, 13, 12, 0xFFECEFF1.toInt())
        return bmp
    }

    private fun buildSushi(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        listOf(4, 12).forEach { ox ->
            fill(bmp, ox, 9, 8, 9, INK)
            fill(bmp, ox + 1, 12, 6, 5, 0xFFECEFF1.toInt())
            fill(bmp, ox + 1, 10, 6, 3, if (ox == 4) 0xFF40C4FF.toInt() else 0xFFFF7043.toInt())
            plot(bmp, ox + 2, 10, 0xFFFFFFFF.toInt())
        }
        return bmp
    }

    private fun buildChocolate(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 5, 5, 14, 15, INK); fill(bmp, 6, 6, 12, 13, 0xFF4E342E.toInt())
        for (ry in 0..2) for (rx in 0..1) {
            fill(bmp, 7 + rx * 5, 7 + ry * 4, 4, 3, 0xFF6D4C41.toInt())
            plot(bmp, 7 + rx * 5, 7 + ry * 4, 0xFF8D6E63.toInt())
        }
        return bmp
    }

    private fun buildPepper(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 13, 4, 4, 4, INK); fill(bmp, 14, 5, 2, 2, 0xFF43A047.toInt())
        fill(bmp, 7, 7, 9, 11, INK); fill(bmp, 5, 13, 5, 6, INK)
        fill(bmp, 8, 8, 7, 9, 0xFFD50000.toInt()); fill(bmp, 6, 14, 4, 4, 0xFFFF1744.toInt())
        plot(bmp, 9, 9, 0xFFFF8A80.toInt()); plot(bmp, 10, 10, 0xFFFFD54F.toInt())
        return bmp
    }

    private fun buildWaffle(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 4, 7, 16, 12, INK); fill(bmp, 5, 8, 14, 10, 0xFFD98200.toInt())
        for (y in 8..17 step 3) for (x in 5..18 step 3) fill(bmp, x, y, 2, 2, 0xFFFFD54F.toInt())
        fill(bmp, 10, 10, 4, 3, 0xFFFFF59D.toInt())
        return bmp
    }

    // ---- Accessories ----
    private fun buildFang(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 7, 3, 10, 6, INK); fill(bmp, 8, 4, 8, 4, 0xFFB71C1C.toInt())
        for (i in 0..10) {
            val w = ((10 - i) / 2).coerceAtLeast(1)
            fill(bmp, 12 - w, 8 + i, w * 2, 1, INK)
            fill(bmp, 12 - (w - 1).coerceAtLeast(0), 8 + i, (w * 2 - 2).coerceAtLeast(1), 1, 0xFFECEFF1.toInt())
        }
        plot(bmp, 12, 18, 0xFFFF1744.toInt()); plot(bmp, 12, 19, 0xFFFF5252.toInt())
        return bmp
    }

    private fun buildFeather(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        for (i in 0..15) {
            val x = 5 + i
            val y = 19 - i
            plot(bmp, x, y, 0xFFFFD54F.toInt())
            if (i in 3..14) {
                fill(bmp, x - 2, y - 2, 3, 3, 0xFFFF6D00.toInt())
                plot(bmp, x - 1, y - 1, 0xFFFFEA00.toInt())
                plot(bmp, x + 1, y - 1, 0xFFFF1744.toInt())
            }
        }
        plot(bmp, 18, 4, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildCompass(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 5, 5, 14, 14, INK); fill(bmp, 6, 6, 12, 12, 0xFFD4A24C.toInt())
        fill(bmp, 8, 8, 8, 8, 0xFF1565C0.toInt())
        plot(bmp, 12, 9, 0xFF00E5FF.toInt()); plot(bmp, 11, 12, 0xFFFFFFFF.toInt())
        plot(bmp, 12, 14, 0xFFFF5252.toInt()); plot(bmp, 14, 12, 0xFF80D8FF.toInt())
        return bmp
    }

    private fun buildHeart(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 5, 6, 6, 6, INK); fill(bmp, 13, 6, 6, 6, INK); fill(bmp, 6, 10, 12, 6, INK); fill(bmp, 9, 15, 6, 4, INK)
        fill(bmp, 6, 7, 4, 5, 0xFF78909C.toInt()); fill(bmp, 14, 7, 4, 5, 0xFF546E7A.toInt())
        fill(bmp, 7, 10, 10, 5, 0xFF90A4AE.toInt()); fill(bmp, 10, 15, 4, 3, 0xFF607D8B.toInt())
        plot(bmp, 12, 11, 0xFF40C4FF.toInt()); plot(bmp, 11, 11, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildLantern(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 9, 3, 6, 3, INK); hline(bmp, 10, 13, 4, 0xFF90A4AE.toInt())
        fill(bmp, 6, 6, 12, 14, INK); fill(bmp, 7, 7, 10, 12, 0xFF26123B.toInt())
        fill(bmp, 9, 9, 6, 8, 0xFF9C27B0.toInt()); fill(bmp, 10, 10, 4, 5, 0xFFEA80FC.toInt())
        plot(bmp, 12, 12, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildMidasCoin(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 5, 5, 14, 14, INK); fill(bmp, 6, 6, 12, 12, 0xFFFFB300.toInt())
        fill(bmp, 8, 8, 8, 8, 0xFFFFEA00.toInt())
        fill(bmp, 10, 9, 4, 6, 0xFFC68600.toInt()); plot(bmp, 9, 8, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun buildHourglass(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 5, 3, 14, 3, INK); fill(bmp, 6, 4, 12, 2, 0xFFD4A24C.toInt())
        fill(bmp, 5, 18, 14, 3, INK); fill(bmp, 6, 18, 12, 2, 0xFFD4A24C.toInt())
        fill(bmp, 7, 6, 10, 5, INK); fill(bmp, 8, 6, 8, 4, 0xFF40C4FF.toInt())
        fill(bmp, 10, 10, 4, 4, INK); plot(bmp, 11, 11, 0xFFFFFFFF.toInt()); plot(bmp, 12, 12, 0xFF80D8FF.toInt())
        fill(bmp, 7, 13, 10, 5, INK); fill(bmp, 8, 14, 8, 4, 0xFF00B0FF.toInt())
        return bmp
    }

    private fun buildCrown(): Bitmap {
        val bmp = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888)
        fill(bmp, 3, 12, 18, 7, INK); fill(bmp, 4, 13, 16, 5, 0xFFFFB300.toInt())
        listOf(4, 10, 16).forEach { px -> fill(bmp, px, 6, 4, 7, INK); fill(bmp, px + 1, 7, 2, 6, 0xFFFFEA00.toInt()) }
        plot(bmp, 11, 15, 0xFF40C4FF.toInt()); plot(bmp, 6, 15, 0xFFFF1744.toInt()); plot(bmp, 16, 15, 0xFFFF1744.toInt())
        plot(bmp, 11, 7, 0xFFFFFFFF.toInt())
        return bmp
    }

    private fun plot(bmp: Bitmap, x: Int, y: Int, col: Int) {
        if (x in 0 until S && y in 0 until S) bmp.setPixel(x, y, col)
    }

    private fun hline(bmp: Bitmap, x0: Int, x1: Int, y: Int, col: Int) {
        if (y !in 0 until S) return
        for (x in x0.coerceIn(0, S - 1)..x1.coerceIn(0, S - 1)) bmp.setPixel(x, y, col)
    }

    private fun fill(bmp: Bitmap, x: Int, y: Int, w: Int, h: Int, col: Int) {
        for (py in y.coerceAtLeast(0) until (y + h).coerceAtMost(S)) {
            for (px in x.coerceAtLeast(0) until (x + w).coerceAtMost(S)) bmp.setPixel(px, py, col)
        }
    }
}
