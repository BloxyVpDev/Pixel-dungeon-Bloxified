package com.example.ui.sprites

import android.graphics.Bitmap
import com.example.game.model.HeroClass

/**
 * Hand-crafted Shattered/Classic Pixel Dungeon style blocky hero sprites (14x18)
 * with rich multi-tone shading ramps, soft charcoal outlines, expressive 1x2 eyes,
 * and distinct silhouettes for all 9 playable classes.
 */
object HeroSpriteArt {

    private fun render(matrix: List<String>, palette: Map<Char, Int>): Bitmap {
        val h = matrix.size
        val w = matrix.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val row = matrix[y]
            for (x in 0 until w) {
                val c = if (x < row.length) row[x] else '.'
                val col = if (c == '.' || c == ' ') 0 else (palette[c] ?: 0xFFFF00FF.toInt())
                bmp.setPixel(x, y, col)
            }
        }
        return bmp
    }

    fun buildHero(heroClass: HeroClass): Bitmap {
        val (matrix, palette) = spec(heroClass)
        return render(matrix, palette)
    }

    fun buildSilhouette(heroClass: HeroClass, color: Int): Bitmap {
        val (matrix, palette) = spec(heroClass)
        val h = matrix.size
        val w = matrix.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val row = matrix[y]
            for (x in 0 until w) {
                val c = if (x < row.length) row[x] else '.'
                val filled = c != '.' && c != ' ' && (palette[c] ?: 0) != 0
                bmp.setPixel(x, y, if (filled) color else 0)
            }
        }
        return bmp
    }

    /** Crisp 14x18 pixel class description tailored for the top of the Hero Select screen. */
    fun shortDescription(heroClass: HeroClass): String = when (heroClass) {
        HeroClass.WARRIOR -> "The warrior is a stalwart frontliner who shields blows with his Broken Seal and tough iron armor"
        HeroClass.MAGE -> "The mage channels recharging bolts from his arcane staff to blast foes from a safe distance"
        HeroClass.ROGUE -> "The rogue is an area-looting and self-defending class, relies on speed and evading attacks to stay alive"
        HeroClass.HUNTRESS -> "The huntress stalks the dark with swift gloves and an endless Spirit Bow that grows stronger"
        HeroClass.DUELIST -> "The duelist blends agile footwork with deadly lunging strikes to outplay every foe in close range"
        HeroClass.CLERIC -> "The cleric pairs a faithful cudgel with the Holy Tome, mending wounds with radiant guiding light"
        HeroClass.BLOXY -> "The chaotic noob baller charges in with a golden head, red bouncy balls, and a stacked relic pack"
        HeroClass.MIKU -> "The cyber vocaloid performs across the dungeon with her mic, aqua twin-tails, and idol arsenal"
        HeroClass.DOOMED -> "The 1900s plague doctor stalks in pitch black, reaping souls with wide sweeping scythe harvests"
    }

    private fun spec(heroClass: HeroClass): Pair<List<String>, Map<Char, Int>> = when (heroClass) {
        HeroClass.ROGUE -> rogueSpec()
        HeroClass.WARRIOR -> warriorSpec()
        HeroClass.MAGE -> mageSpec()
        HeroClass.HUNTRESS -> huntressSpec()
        HeroClass.DUELIST -> duelistSpec()
        HeroClass.CLERIC -> clericSpec()
        HeroClass.BLOXY -> bloxySpec()
        HeroClass.MIKU -> mikuSpec()
        HeroClass.DOOMED -> doomedSpec()
    }

    // Faithful to the iconic Pixel Dungeon Rogue: golden hair, magenta scarf mask, slate tunic, white buckle
    private fun rogueSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "....HHHHH.....",
        "...HHHHHHH....",
        "...hHHHHHHH...",
        "..hHffffffH...",
        "..hHfffffff...",
        "..sfeekfeekf..",
        "..mMffkfMff...",
        "...mMMMMMMm...",
        "...dMMMMMMd...",
        "..tTTttTTTTt..",
        "..tTtTTtTTTt..",
        "..tTfTWWTTft..",
        "..tTfTggTTft..",
        "..o.tTTTTt.o..",
        "....tT..Tt....",
        "....oO..Oo....",
        "....ww..oo....",
        ".............."
    ) to mapOf(
        'H' to 0xFFD99530.toInt(), // hair mid gold
        'h' to 0xFF9C661A.toInt(), // hair shade
        'f' to 0xFFF3C8A8.toInt(), // skin light
        's' to 0xFFCF9770.toInt(), // skin/ear shade
        'e' to 0xFF141215.toInt(), // eye black
        'k' to 0xFF8E634C.toInt(), // skin nose/brow shade
        'M' to 0xFFB8005C.toInt(), // iconic bright magenta mask
        'm' to 0xFF7D003E.toInt(), // mask shade
        'd' to 0xFF4F0028.toInt(), // deep mask shadow
        'T' to 0xFF7D8085.toInt(), // slate grey tunic
        't' to 0xFF53565C.toInt(), // tunic shade
        'W' to 0xFFFFFFFF.toInt(), // bright belt buckle
        'g' to 0xFF5E6A60.toInt(), // buckle lower
        'o' to 0xFF2D2E33.toInt(), // dark charcoal outline/boots
        'O' to 0xFF3E3F46.toInt(), // boot mid
        'w' to 0xFFAAB0B8.toInt()  // boot toe glint
    )

    // Stalwart ginger-haired & bearded Warrior in steel-blue armor with leather diagonal strap
    private fun warriorSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "....hHHHHh....",
        "...HHHHHHH....",
        "..hHHhHHHhh...",
        "..hHffffffH...",
        "..sfeekfeekf..",
        "..hHffffffH...",
        "..hBhhffhhB...",
        "...hBBBBBBh...",
        "...hBBBBBBh...",
        "..aASssBBsAa..",
        "..aSsBbbSSSa..",
        "..aSfSBbBSfa..",
        "..aSfTWWWTfa..",
        "..o.tSSsSSt...",
        "....tS..St....",
        "....bB..Bb....",
        "....oo..oo....",
        ".............."
    ) to mapOf(
        'H' to 0xFFD96A29.toInt(), // ginger bright
        'h' to 0xFF9C4314.toInt(), // ginger shade
        'B' to 0xFFC85D22.toInt(), // beard warm
        'f' to 0xFFF2C29E.toInt(), // skin light
        's' to 0xFFC99068.toInt(), // skin shade
        'e' to 0xFF141215.toInt(), // eye
        'k' to 0xFF8C5B3E.toInt(), // nose/brow
        'A' to 0xFFA4B0C2.toInt(), // steel highlight
        'a' to 0xFF5C6678.toInt(), // steel dark
        'S' to 0xFF4267A3.toInt(), // blue-steel tunic
        'b' to 0xFF7D4B26.toInt(), // leather strap
        'T' to 0xFF4D2E18.toInt(), // dark belt
        'W' to 0xFFDDE4EE.toInt(), // silver buckle
        't' to 0xFF2D3A4F.toInt(), // dark blue pants
        'o' to 0xFF2A262A.toInt()  // boot outline
    )

    // White/silver-haired Mage in crimson scholar robe with gold collar and sash
    private fun mageSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "...hWWWWWw....",
        "..hWWWWWWWW...",
        "..wWhwwhWWw...",
        "..hWffffffW...",
        "..sfeekfeekf..",
        "...hffffffh...",
        "...sffffffs...",
        "...yRRRRRRy...",
        "..rRgYGGYgRr..",
        "..rRrRRRRrRr..",
        "..rRrRRRRrRr..",
        "..rRfyGGYfRr..",
        "..o.rRRRRr.o..",
        "....rRrrRr....",
        "....rR..Rr....",
        "....bB..Bb....",
        "....oo..oo....",
        ".............."
    ) to mapOf(
        'W' to 0xFFECEFF4.toInt(), // silver hair bright
        'w' to 0xFFC4CCD6.toInt(), // silver hair mid
        'h' to 0xFF7F8794.toInt(), // hair shadow
        'f' to 0xFFF2C8A8.toInt(), // skin light
        's' to 0xFFC99472.toInt(), // skin shade
        'e' to 0xFF141215.toInt(), // eye
        'k' to 0xFF94664D.toInt(), // nose shade
        'R' to 0xFFB82520.toInt(), // crimson robe bright
        'r' to 0xFF7D1614.toInt(), // crimson robe shade
        'g' to 0xFFFFD54F.toInt(), // gold trim bright
        'y' to 0xFFC98B1E.toInt(), // gold trim shade
        'Y' to 0xFFFFEA8A.toInt(), // bright gold highlight
        'G' to 0xFFFFE58A.toInt(), // clasp highlight
        'b' to 0xFF5D3A21.toInt(), // boot brown
        'B' to 0xFF3E2615.toInt(), // boot shade
        'o' to 0xFF281A1C.toInt()  // outline
    )

    // Aqua-teal hooded Huntress in olive-teal ranger garb with leather belt
    private fun huntressSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "....CCCCCc....",
        "...CCCCCCCc...",
        "..cCCCccCCCc..",
        "..cCcffffcCc..",
        "..sfeekfeekf..",
        "...hffffffh...",
        "...sffffffs...",
        "...cGGggGGc...",
        "..tCgGYYgGCt..",
        "..tTfGGGGfTt..",
        "..tTfBBBBfTt..",
        "..o.tTGGTt.o..",
        "....tT..Tt....",
        "....tT..Tt....",
        "....bB..Bb....",
        "....oo..oo....",
        "..............",
        ".............."
    ) to mapOf(
        'C' to 0xFF289CB8.toInt(), // teal hood bright
        'c' to 0xFF17667A.toInt(), // teal hood shade
        'f' to 0xFFF2C9A2.toInt(), // skin
        's' to 0xFFC8916A.toInt(), // skin shade
        'h' to 0xFFBF8862.toInt(), // jaw shade
        'e' to 0xFF141215.toInt(), // eye
        'k' to 0xFF8C5B3E.toInt(), // nose shade
        'G' to 0xFF33A398.toInt(), // tunic teal-green
        'g' to 0xFF7BE0C3.toInt(), // tunic highlight
        'T' to 0xFF1D6666.toInt(), // dark teal
        't' to 0xFF124247.toInt(), // deep teal outline
        'Y' to 0xFFFFD54F.toInt(), // gold clasp
        'B' to 0xFF8A592F.toInt(), // leather belt
        'b' to 0xFF5C3A1D.toInt(), // boot leather
        'o' to 0xFF222226.toInt()  // boot shadow
    )

    // Warm brown-skinned Duelist with long dark hair & royal purple-white vest
    private fun duelistSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "....hHHHHh....",
        "...hHHHHHHh...",
        "..hHHhhhhHHh..",
        "..hHffffffHh..",
        "..hHfeefeeHh..",
        "..hHffkfffHh..",
        "..hHsffffsHh..",
        "...hPWWWWPh...",
        "..pPwPPPPwPp..",
        "..pPfPYYPfPp..",
        "..pPfPPPPfPp..",
        "..o.pPPPPp.o..",
        "....dD..Dd....",
        "....dD..Dd....",
        "....oO..Oo....",
        "....oo..oo....",
        "..............",
        ".............."
    ) to mapOf(
        'H' to 0xFF2B2029.toInt(), // dark plum-black hair
        'h' to 0xFF181117.toInt(), // hair shade
        'f' to 0xFF9C6447.toInt(), // warm brown skin
        's' to 0xFF784932.toInt(), // skin shade
        'e' to 0xFF141013.toInt(), // eye
        'k' to 0xFF633A26.toInt(), // nose shade
        'P' to 0xFF7A389E.toInt(), // royal purple vest
        'p' to 0xFF4C1F66.toInt(), // purple shade
        'W' to 0xFFEAECEF.toInt(), // crisp white shirt collar
        'w' to 0xFFB8C0CC.toInt(), // collar shade
        'Y' to 0xFFFFD54F.toInt(), // brass buckle
        'D' to 0xFF4A3D52.toInt(), // plum-slate pants
        'd' to 0xFF2F2636.toInt(), // pants shade
        'O' to 0xFF3E3540.toInt(), // boot mid
        'o' to 0xFF1F1A22.toInt()  // boot dark
    )

    // Radiant Cleric in ivory-white vestments, golden hood band & royal blue stole
    private fun clericSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "....gGGGGg....",
        "...gWWYYWWg...",
        "..gWhhhhhhWg..",
        "..hWffffffWh..",
        "..sfeekfeekf..",
        "...hffffffh...",
        "...sffffffs...",
        "...yWBBBBWy...",
        "..wWbBYYBbWw..",
        "..wWwWBBWwWw..",
        "..wWfWGGWfWw..",
        "..o.wWBBWw.o..",
        "....wW..Ww....",
        "....wW..Ww....",
        "....bB..Bb....",
        "....oo..oo....",
        "..............",
        ".............."
    ) to mapOf(
        'G' to 0xFFFFD54F.toInt(), // golden hood crown
        'g' to 0xFFC7911F.toInt(), // gold shade
        'Y' to 0xFFFFEA8A.toInt(), // bright gold highlight
        'y' to 0xFFA87818.toInt(), // deep gold
        'W' to 0xFFF2EFE6.toInt(), // ivory robe
        'w' to 0xFFC4BDB0.toInt(), // ivory shade
        'h' to 0xFFD9C7A3.toInt(), // blonde hair rim
        'f' to 0xFFF5CAA6.toInt(), // skin light
        's' to 0xFFC99770.toInt(), // skin shade
        'e' to 0xFF141215.toInt(), // eye
        'k' to 0xFF8C5F44.toInt(), // nose
        'B' to 0xFF2D6FD1.toInt(), // royal blue stole
        'b' to 0xFF5D3A21.toInt(), // boot brown
        'o' to 0xFF2B221D.toInt()  // boot dark
    )

    // Classic Bloxy Noob styled cleanly in the exact blocky SPD portrait grid
    private fun bloxySpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "....yYYYYy....",
        "...yYYYYYYy...",
        "...yYYYYYYy...",
        "...yYeYYeYy...",
        "...yYYYYYYy...",
        "...yYeeeeYy...",
        "...yYYYYYYy...",
        "..oBBBBBBBBo..",
        "..yYBbbbbBYy..",
        "..yYBbbbbBYy..",
        "..yYBBBBBBYy..",
        "..o.gGGGGg.o..",
        "....gGGGGg....",
        "....gG..Gg....",
        "....gG..Gg....",
        "....oO..Oo....",
        "....oo..oo....",
        ".............."
    ) to mapOf(
        'Y' to 0xFFFFDF38.toInt(), // noob bright yellow
        'y' to 0xFFC9A61A.toInt(), // yellow shade
        'e' to 0xFF1A1812.toInt(), // classic smile/eyes
        'B' to 0xFF2E78E6.toInt(), // noob bright blue shirt
        'b' to 0xFF1D54B0.toInt(), // shirt shade
        'G' to 0xFF47B34C.toInt(), // noob green legs
        'g' to 0xFF2B7A30.toInt(), // legs shade
        'O' to 0xFF285C2A.toInt(), // foot
        'o' to 0xFF1A1E24.toInt()  // outline
    )

    // Cyber Vocaloid Miku in authentic SPD blocky proportions with aqua twin-tails & cyan tie
    private fun mikuSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "...cCCCCCCc...",
        "..cCCCCCCCCc..",
        ".pCccffffccCp.",
        ".cCCfeekfeecC.",
        ".cCCffffffCCc.",
        ".cCsfkkkkfsCc.",
        ".cC.sWWWWs.Cc.",
        ".cC.dWCcCWdCc.",
        ".cC.dWCcCWdCc.",
        ".cC.dWfCWfdCc.",
        ".c..sSSSSSs.c.",
        "....dSCcCSd...",
        "....oD..Do....",
        "....oD..Do....",
        "....cC..Cc....",
        "....oo..oo....",
        "..............",
        ".............."
    ) to mapOf(
        'C' to 0xFF39C5BB.toInt(), // iconic Miku aqua
        'c' to 0xFF1D8C86.toInt(), // aqua shade
        'p' to 0xFFFF4081.toInt(), // pink hair clips
        'f' to 0xFFFCE0D2.toInt(), // pale skin
        's' to 0xFFCFB1A3.toInt(), // skin shade
        'e' to 0xFF132C33.toInt(), // dark teal eyes
        'k' to 0xFFB08A80.toInt(), // subtle mouth/nose
        'W' to 0xFFE6EDF2.toInt(), // idol vest silver-white
        'S' to 0xFF273142.toInt(), // dark navy skirt/top
        'd' to 0xFF171D29.toInt(), // dark navy shade
        'D' to 0xFF212A38.toInt(), // thigh-high boots
        'o' to 0xFF10131C.toInt()  // outline
    )

    // All-black 1900s Plague Doctor (Doomed) in exact SPD blocky style with curved grey beak & top hat
    private fun doomedSpec(): Pair<List<String>, Map<Char, Int>> = listOf(
        "...aAAAAAAa...",
        "...aAooooAa...",
        "...sSSSSSSs...",
        ".ooOOOOOOOOoo.",
        "..aOogAAgoOa..",
        "..aOoWWWWoOa..",
        "..aOOggggGOg..",
        "...oOooooGg...",
        "...oSSSSSSo...",
        "..oOOoSSoOOo..",
        "..oOoOOOOoOo..",
        "..oOoOYYOoOo..",
        "..oO.oOOo.Oo..",
        "....oO..Oo....",
        "....oO..Oo....",
        "....sS..Ss....",
        "....oo..oo....",
        ".............."
    ) to mapOf(
        'A' to 0xFF343844.toInt(), // hat crown highlight
        'a' to 0xFF1B1D24.toInt(), // hat shade
        'O' to 0xFF22242D.toInt(), // matte charcoal coat
        'o' to 0xFF0E0F14.toInt(), // pitch black shadow
        'S' to 0xFF474C5A.toInt(), // slate lapel / hat band
        's' to 0xFF2C303A.toInt(), // lapel shade
        'g' to 0xFF6B7385.toInt(), // curved grey beak mid
        'G' to 0xFF98A2B8.toInt(), // beak highlight
        'W' to 0xFFD9F0FF.toInt(), // pale glowing glass goggles
        'Y' to 0xFFC9A64A.toInt()  // tarnished brass buckle
    )
}
