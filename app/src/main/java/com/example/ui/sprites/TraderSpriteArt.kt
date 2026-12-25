package com.example.ui.sprites

import android.graphics.Bitmap

/**
 * Hand-crafted pixel-art Trader/Merchant matching the red-cap, grey-haired,
 * cream-shirt, crimson-apron sprite with 4 smooth idle animation frames:
 *   0 = neutral stand
 *   1 = gentle exhale / head & torso settle 1px down (feet planted)
 *   2 = cute blink + subtle breathe
 *   3 = slight arm shift / welcoming wave + inhale
 */
object TraderSpriteArt {

    const val FRAME_COUNT = 4

    // Exact colors matching the reference merchant sprite
    private val basePalette = mapOf(
        'k' to 0xFF100A0A.toInt(), // crisp dark outline
        'R' to 0xFFA62D31.toInt(), // red flat cap highlight
        'r' to 0xFF7D1E22.toInt(), // red cap shade
        'B' to 0xFF311B18.toInt(), // dark brown cap band
        'b' to 0xFF522526.toInt(), // band inner maroon stripe
        'H' to 0xFF666260.toInt(), // grey hair mid
        'h' to 0xFF474341.toInt(), // grey hair shade
        'f' to 0xFFF2BE94.toInt(), // warm peach skin
        's' to 0xFFD99E74.toInt(), // skin ear / side shade
        'w' to 0xFFA6785D.toInt(), // chin beard/jaw shadow
        'e' to 0xFF120C0D.toInt(), // cute tall black eyes
        'c' to 0xFFEAE0D0.toInt(), // cream shirt light
        'C' to 0xFFCEC1AE.toInt(), // cream shirt shade
        'A' to 0xFF8F2326.toInt(), // crimson apron mid
        'a' to 0xFF661619.toInt(), // crimson apron shade
        'p' to 0xFF3E3B3E.toInt(), // charcoal trousers
        'P' to 0xFF282628.toInt(), // dark trouser shade
        't' to 0xFF472C1E.toInt(), // brown leather boots
        'T' to 0xFF2E1A11.toInt(), // boot shade
        'g' to 0xFFFFD54F.toInt()  // optional gold clasp (permanent shopkeeper)
    )

    // Frame 0: Exact neutral pose (18 cols x 20 rows)
    private val frame0 = listOf(
        "......kkkkkk......",
        "....kkRRRRRRkk....",
        "...kRRRRRRRRRRk...",
        "..kRRRRRRRRRRRRk..",
        "..kRRRRRRRRRRRRk..",
        ".kRrrrBBBBBBBBk...",
        ".krBBBBbRRRRbBk...",
        "..khHHhHHHHHHhHk..",
        "..khHHfffffffHHk..",
        "..khsffeffeffsk...",
        "...kfffeffeffsk...",
        "...kssfffffffsk...",
        "...k.kwwwwwswk....",
        "..kcckAcccccAkk...",
        ".kcCCkAAcccAAkCk..",
        ".kcCkAAAaaaAAkCk..",
        ".kffkAAaaaaaAkfk..",
        "..kk.kppppppk.kk..",
        "...ktttk..ktttk...",
        "...kkkkk..kkkkk..."
    )

    // Frame 1: Gentle breathe down (head & shoulders drop 1px, feet stay planted!)
    private val frame1 = listOf(
        "..................",
        "......kkkkkk......",
        "....kkRRRRRRkk....",
        "...kRRRRRRRRRRk...",
        "..kRRRRRRRRRRRRk..",
        "..kRRRRRRRRRRRRk..",
        ".kRrrrBBBBBBBBk...",
        ".krBBBBbRRRRbBk...",
        "..khHHhHHHHHHhHk..",
        "..khHHfffffffHHk..",
        "..khsffeffeffsk...",
        "...kfffeffeffsk...",
        "...kssfffffffsk...",
        "..kcckwwwwwswkck..",
        ".kcCCkAAcccAAkCk..",
        ".kcCkAAAaaaAAkCk..",
        ".kffkAAaaaaaAkfk..",
        "..kk.kppppppk.kk..",
        "...ktttk..ktttk...",
        "...kkkkk..kkkkk..."
    )

    // Frame 2: Cute idle blink (1px horizontal closed eyes) + slight settle
    private val frame2 = listOf(
        "..................",
        "......kkkkkk......",
        "....kkRRRRRRkk....",
        "...kRRRRRRRRRRk...",
        "..kRRRRRRRRRRRRk..",
        "..kRRRRRRRRRRRRk..",
        ".kRrrrBBBBBBBBk...",
        ".krBBBBbRRRRbBk...",
        "..khHHhHHHHHHhHk..",
        "..khHHfffffffHHk..",
        "..khsffffffffsk...",
        "...kffefeffefsk...",
        "...kssfffffffsk...",
        "..kcckwwwwwswkck..",
        ".kcCCkAAcccAAkCk..",
        ".kcCkAAAaaaAAkCk..",
        ".kffkAAaaaaaAkfk..",
        "..kk.kppppppk.kk..",
        "...ktttk..ktttk...",
        "...kkkkk..kkkkk..."
    )

    // Frame 3: Welcoming gentle arm bob (right hand lifts 1px)
    private val frame3 = listOf(
        "......kkkkkk......",
        "....kkRRRRRRkk....",
        "...kRRRRRRRRRRk...",
        "..kRRRRRRRRRRRRk..",
        "..kRRRRRRRRRRRRk..",
        ".kRrrrBBBBBBBBk...",
        ".krBBBBbRRRRbBk...",
        "..khHHhHHHHHHhHk..",
        "..khHHfffffffHHk..",
        "..khsffeffeffsk...",
        "...kfffeffeffsk...",
        "...kssfffffffsk...",
        "...k.kwwwwwswk.k..",
        "..kcckAcccccAkkfk.",
        ".kcCCkAAcccAAkCk..",
        ".kcCkAAAaaaAAkCk..",
        ".kffkAAaaaaaAkk...",
        "..kk.kppppppk.....",
        "...ktttk..ktttk...",
        "...kkkkk..kkkkk..."
    )

    private val frames = listOf(frame0, frame1, frame2, frame3)

    /** Smooth natural idle cycle sequence mapped from a continuous animPhase. */
    private val idleSequence = intArrayOf(0, 0, 1, 1, 0, 3, 0, 2, 1, 0)

    fun idleFrameIndex(animPhase: Float, speed: Float = 2.6f): Int {
        val idx = ((animPhase * speed).toInt()).mod(idleSequence.size)
        return idleSequence[idx]
    }

    fun buildFrame(kind: String, frameIndex: Int): Bitmap {
        val baseRows = frames[frameIndex.coerceIn(0, frames.lastIndex)]
        val isShopkeeper = kind != "travelling_merchant"
        val h = baseRows.size
        val w = baseRows.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val row = baseRows[y]
            for (x in 0 until w) {
                var c = if (x < row.length) row[x] else '.'
                // Subtle golden brass buckle/badge on permanent shopkeeper so SHOP vs TRADER are instantly distinct
                if (isShopkeeper && y == 14 && x == 8 && (c == 'c' || c == 'A')) {
                    c = 'g'
                } else if (isShopkeeper && y == 5 && x == 6 && c == 'B') {
                    c = 'g'
                }
                val col = if (c == '.' || c == ' ') 0 else (basePalette[c] ?: 0xFFFF00FF.toInt())
                bmp.setPixel(x, y, col)
            }
        }
        return bmp
    }
}
