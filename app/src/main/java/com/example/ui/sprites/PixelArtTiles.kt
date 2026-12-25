package com.example.ui.sprites

import com.example.game.model.Region

data class RegionPalette(
    val wallTop: Int,
    val wallFace: Int,
    val wallShadow: Int,
    val wallMortar: Int,
    val wallAccent: Int,
    val floorA: Int,
    val floorB: Int,
    val floorSpeck: Int,
    val floorSpecial: Int,
    val waterDeep: Int,
    val waterMid: Int,
    val waterGlint: Int,
    val grassDark: Int,
    val grassMid: Int,
    val grassLight: Int,
    val doorWood: Int,
    val doorDark: Int,
    val doorTrim: Int
)

object PixelArtTiles {

    // Retextured Pixel Dungeon regional palettes: higher contrast, crisp beveled depth & rich atmosphere
    fun paletteFor(region: Region): RegionPalette = when (region) {
        Region.SEWERS -> RegionPalette(
            wallTop = 0xFF2E433B.toInt(),
            wallFace = 0xFF63806E.toInt(),
            wallShadow = 0xFF1A2823.toInt(),
            wallMortar = 0xFF121C18.toInt(),
            wallAccent = 0xFF5CE05C.toInt(), // luminous sewer moss
            floorA = 0xFF61725E.toInt(),     // crisp damp sandstone
            floorB = 0xFF4F5E4C.toInt(),
            floorSpeck = 0xFF394637.toInt(),
            floorSpecial = 0xFF7B8E76.toInt(),
            waterDeep = 0xFF114C63.toInt(),
            waterMid = 0xFF1E7E9B.toInt(),
            waterGlint = 0xFF8BEFFF.toInt(),
            grassDark = 0xFF235C22.toInt(),
            grassMid = 0xFF3E9C36.toInt(),
            grassLight = 0xFF98F25A.toInt(),
            doorWood = 0xFF9C6638.toInt(),
            doorDark = 0xFF523117.toInt(),
            doorTrim = 0xFFD4DCE8.toInt()
        )
        Region.PRISON -> RegionPalette(
            wallTop = 0xFF433D47.toInt(),
            wallFace = 0xFF7D7270.toInt(),
            wallShadow = 0xFF231F26.toInt(),
            wallMortar = 0xFF171419.toInt(),
            wallAccent = 0xFFCC9958.toInt(), // riveted brass & iron
            floorA = 0xFF6B6561.toInt(),
            floorB = 0xFF57514D.toInt(),
            floorSpeck = 0xFF3D3835.toInt(),
            floorSpecial = 0xFF857D76.toInt(),
            waterDeep = 0xFF16384F.toInt(),
            waterMid = 0xFF275C7C.toInt(),
            waterGlint = 0xFF83CFFF.toInt(),
            grassDark = 0xFF355226.toInt(),
            grassMid = 0xFF558036.toInt(),
            grassLight = 0xFF9AD15A.toInt(),
            doorWood = 0xFF784F32.toInt(),
            doorDark = 0xFF3B2415.toInt(),
            doorTrim = 0xFFCFD9E8.toInt()
        )
        Region.CAVES -> RegionPalette(
            wallTop = 0xFF523523.toInt(),
            wallFace = 0xFF8F5C3D.toInt(),
            wallShadow = 0xFF2C1A10.toInt(),
            wallMortar = 0xFF1A0F08.toInt(),
            wallAccent = 0xFFFFC145.toInt(), // gleaming gold ore veins
            floorA = 0xFF75533C.toInt(),
            floorB = 0xFF614330.toInt(),
            floorSpeck = 0xFF473022.toInt(),
            floorSpecial = 0xFF91684D.toInt(),
            waterDeep = 0xFF164357.toInt(),
            waterMid = 0xFF26718B.toInt(),
            waterGlint = 0xFF82E4F5.toInt(),
            grassDark = 0xFF3B5A24.toInt(),
            grassMid = 0xFF638E34.toInt(),
            grassLight = 0xFFAEE055.toInt(),
            doorWood = 0xFF8E5228.toInt(),
            doorDark = 0xFF47250F.toInt(),
            doorTrim = 0xFFF2C661.toInt()
        )
        Region.CITY -> RegionPalette(
            wallTop = 0xFF313A61.toInt(),
            wallFace = 0xFF6D7AB0.toInt(),
            wallShadow = 0xFF1C2138.toInt(),
            wallMortar = 0xFF121526.toInt(),
            wallAccent = 0xFFFFD85E.toInt(), // royal gilded filigree
            floorA = 0xFF666C91.toInt(),
            floorB = 0xFF535878.toInt(),
            floorSpeck = 0xFF3B3F59.toInt(),
            floorSpecial = 0xFF858CB8.toInt(),
            waterDeep = 0xFF1A3666.toInt(),
            waterMid = 0xFF2D60A6.toInt(),
            waterGlint = 0xFF94CBFF.toInt(),
            grassDark = 0xFF23593D.toInt(),
            grassMid = 0xFF3A8F61.toInt(),
            grassLight = 0xFF7AE8A3.toInt(),
            doorWood = 0xFF7D4538.toInt(),
            doorDark = 0xFF3D1E18.toInt(),
            doorTrim = 0xFFFFDC66.toInt()
        )
        Region.HALLS -> RegionPalette(
            wallTop = 0xFF4F1D2B.toInt(),
            wallFace = 0xFF8F3648.toInt(),
            wallShadow = 0xFF260B12.toInt(),
            wallMortar = 0xFF17050A.toInt(),
            wallAccent = 0xFFFF6140.toInt(), // molten demon veins
            floorA = 0xFF5C313A.toInt(),
            floorB = 0xFF49242C.toInt(),
            floorSpeck = 0xFF30151B.toInt(),
            floorSpecial = 0xFF7D3D4A.toInt(),
            waterDeep = 0xFF781B10.toInt(),
            waterMid = 0xFFCC3B1E.toInt(),
            waterGlint = 0xFFFFB547.toInt(),
            grassDark = 0xFF472C22.toInt(),
            grassMid = 0xFF75452F.toInt(),
            grassLight = 0xFFCC7045.toInt(),
            doorWood = 0xFF632B26.toInt(),
            doorDark = 0xFF301110.toInt(),
            doorTrim = 0xFFFF7D4D.toInt()
        )
        Region.CASTLE -> RegionPalette(
            wallTop = 0xFF363A59.toInt(),
            wallFace = 0xFF6B739C.toInt(),
            wallShadow = 0xFF1B1E30.toInt(),
            wallMortar = 0xFF121421.toInt(),
            wallAccent = 0xFFFFD84F.toInt(), // radiant royal gold
            floorA = 0xFF787D99.toInt(),     // polished marble stone
            floorB = 0xFF646982.toInt(),
            floorSpeck = 0xFF4A4E66.toInt(),
            floorSpecial = 0xFFBA2B43.toInt(), // vivid royal carpet
            waterDeep = 0xFF143E7A.toInt(),
            waterMid = 0xFF246CC7.toInt(),
            waterGlint = 0xFF9CE0FF.toInt(),
            grassDark = 0xFF206135.toInt(),
            grassMid = 0xFF359952.toInt(),
            grassLight = 0xFF80F08A.toInt(),
            doorWood = 0xFF7D4B2B.toInt(),
            doorDark = 0xFF3D2110.toInt(),
            doorTrim = 0xFFFFDC54.toInt()
        )
    }

    // Authentic 16x16 beveled masonry, recessed stairs, and lush dungeon textures
    val WALL: List<String> = listOf(
        "tTttttttttttTttt",
        "ttttttTttttttttt",
        "ttttttttttttttTt",
        "TTTTTTTTTTTTTTTT",
        "mmmmmmmmmmmmmmmm",
        "FFFfffmFFFffFmFF",
        "fffaaamffffffmff",
        "fffaaffffffffmff",
        "ssssssmsSssssmss",
        "mmmmmmmmmmmmmmmm",
        "mFFFffffmFFFffff",
        "mffffffamffffaaf",
        "mfffffffmfffffaf",
        "msssssssmsssssss",
        "KKKKKKKKKKKKKKKK",
        "sSsSsSsSsSsSsSsS"
    )

    val WALL_DECO: List<String> = listOf(
        "tTttttttttttTttt",
        "ttttttTttttttttt",
        "ttttttttttttttTt",
        "TTTTTTTTTTTTTTTT",
        "mmmmmmmmmmmmmmmm",
        "FFFmFYYmFFFFmFFF",
        "fffmYRRyffffmfff",
        "fffmYyyYffamfaff",
        "sssmSSSSsssmssss",
        "mmmmmmmmmmmmmmmm",
        "mFFFffaamFFFffff",
        "mffffaaamffffaff",
        "mfffffaamfffffff",
        "msssssssmsssssss",
        "KKKKKKKKKKKKKKKK",
        "sSsSsSsSsSsSsSsS"
    )

    val FLOOR: List<String> = listOf(
        "aaaaaaabaaaaaaab",
        "aaaaaaabaaaaaaab",
        "aaabaaabaaaaaaab",
        "aaacaaabaaabaaab",
        "aaaaaaabaaabaaab",
        "aaaaaaabaaaaaaab",
        "aaaaaaabaaaaaaab",
        "bbbbbbbbbbbbbbbb",
        "aaabaaaaaaabaaaa",
        "aaabaaaaaaabaaaa",
        "aaabaaaaaaacaaaa",
        "aaabaaabaaabaaaa",
        "aaabaaabaaabaaaa",
        "aaabaaaaaaabaaaa",
        "aaabaaaaaaabaaaa",
        "bbbbbbbbbbbbbbbb"
    )

    val FLOOR_SPECIAL: List<String> = listOf(
        "bbbbbbbbbbbbbbbb",
        "bddddddddddddddg",
        "bdggggggggggggdb",
        "bdgaaaaaaaaaagdb",
        "bdgagddddddgagdb",
        "bdgagdggggdgagdb",
        "bdgagdgddgdgagdb",
        "bdgagdgddgdgagdb",
        "bdgagdgddgdgagdb",
        "bdgagdgddgdgagdb",
        "bdgagdggggdgagdb",
        "bdgagddddddgagdb",
        "bdgaaaaaaaaaagdb",
        "bdggggggggggggdb",
        "bddddddddddddddg",
        "bbbbbbbbbbbbbbbb"
    )

    val DOOR_CLOSED: List<String> = listOf(
        "tttttttttttttttt",
        "tTTTTTTTTTTTTTTt",
        "tmKKKKKKKKKKKKmt",
        "tmKooooooooooKmt",
        "tmKoWWWWWWWWoKmt",
        "tmKoWjwwwwjWoKmt",
        "tmKoWjwwwwjWoKmt",
        "tmKoWjwYYwjWoKmt",
        "tmKoWjwyywjWoKmt",
        "tmKoWjwwwwjWoKmt",
        "tmKoWjwwwwjWoKmt",
        "tmKoWjwwwwjWoKmt",
        "tmKoWWWWWWWWoKmt",
        "tmKKKKKKKKKKKKmt",
        "ssssssssssssssss",
        "bbbbbbbbbbbbbbbb"
    )

    val DOOR_OPEN: List<String> = listOf(
        "tttttttttttttttt",
        "tmKooooooooooKmt",
        "tmKoWaaaaaaWoKmt",
        "tmKoWaaaaaaWoKmt",
        "tmKjwaaaaaawjKmt",
        "tmKjaaaaaaaajKmt",
        "tmaaaaaaaaaaaamt",
        "tmaabaaaaabaabmt",
        "tmaaaaaaaaaaaamt",
        "tmaaaaaacaaaaamt",
        "tmaaaaaaaaaaaamt",
        "tmaabaaaaabaabmt",
        "tmaaaaaaaaaaaamt",
        "tmaaaaaaaaaaaamt",
        "tmaaaaaaabaaaamt",
        "bbbbbbbbbbbbbbbb"
    )

    val DOOR_LOCKED: List<String> = listOf(
        "tttttttttttttttt",
        "tTTTTTTTTTTTTTTt",
        "tmKKKKKKKKKKKKmt",
        "tmKooooooooooKmt",
        "tmKoWWWWWWWWoKmt",
        "tmKoWjYYYYjWoKmt",
        "tmKoWYYyyYYWoKmt",
        "tmKoWYykkyYWoKmt",
        "tmKoWYykkyYWoKmt",
        "tmKoWYYkkYYWoKmt",
        "tmKoWjYYYYjWoKmt",
        "tmKoWjwwwwjWoKmt",
        "tmKoWWWWWWWWoKmt",
        "tmKKKKKKKKKKKKmt",
        "ssssssssssssssss",
        "bbbbbbbbbbbbbbbb"
    )

    val STAIRS_UP: List<String> = listOf(
        "bbbbbbbbbbbbbbbb",
        "bKKKKKKKKKKKKKKb",
        "bKWWWWWWWWWWWWKb",
        "bKWggggggggggWKb",
        "bKWddddddddddWKb",
        "bKWggggggggggWKb",
        "bKWYYYYYYYYYYWKb",
        "bKWddddddddddWKb",
        "bKWggggggggggWKb",
        "bKWddddddddddWKb",
        "bKWYYYYYYYYYYWKb",
        "bKWggggggggggWKb",
        "bKWssssssssssWKb",
        "bKWWWWWWWWWWWWKb",
        "bKKKKKKKKKKKKKKb",
        "bbbbbbbbbbbbbbbb"
    )

    val STAIRS_DOWN: List<String> = listOf(
        "bbbbbbbbbbbbbbbb",
        "bKKKKKKKKKKKKKKb",
        "bKWWWWWWWWWWWWKb",
        "bKWssYYYYYYssWKb",
        "bKWssyyyyyyssWKb",
        "bKWssssssssssWKb",
        "bKWssDDDDDDssWKb",
        "bKWssddddddssWKb",
        "bKWssKKKKKKssWKb",
        "bKWssKkkkkKssWKb",
        "bKWssKkkkkKssWKb",
        "bKWssKkkkkKssWKb",
        "bKWssKKKKKKssWKb",
        "bKWWWWWWWWWWWWKb",
        "bKKKKKKKKKKKKKKb",
        "bbbbbbbbbbbbbbbb"
    )

    val WATER: List<String> = listOf(
        "uuuuuuuuuuuuuuuu",
        "uUUUUUuuuuuUUuuu",
        "uuUUUUUuuuUUUUuu",
        "uuuuuGguuuUUUUuu",
        "uuuuuuuuuuuuuuuu",
        "uuuUUuuuuuUUUuuu",
        "uuUUUUuuuUUUUUuu",
        "uuUUUUuuuuuuuGGu",
        "uGGuuuuUUUUuuuuu",
        "uuuuuuUUUUUUuuuu",
        "uuUUuuuuuuuuuuuu",
        "uuuuuuuuUUUuuuGu",
        "uuuuUUUUuuuuuuuu",
        "uuUUUUuuuuuUUuuu",
        "uuuuuuuuGGuuuuuu",
        "uuuuuuuuuuuuuuuu"
    )

    val GRASS: List<String> = listOf(
        "aaaaeaaaaeaaaaaa",
        "aaaeEaaaeEaaaeaa",
        "aaeeLaaeeLaaeEaa",
        "aaaaaaaaaaaaeaaa",
        "eaaaaaaaeaaaaaaa",
        "EaaaeaaaEaaaeaaa",
        "aaaeEaaaaaaeeLaa",
        "aaaeaaaaaaaaaaaa",
        "aaaaaaaeaaaaaaea",
        "aaaeaaeeEaaaeEea",
        "aaeELaaEaaaaeeaa",
        "aaaeaaaaaaaaaaaa",
        "aaaaaaaeaaaeaaaa",
        "eaaaaaeEaaaeELaa",
        "Eaaaaeeaaaaeaaaa",
        "aaaaaaaaaaaaaaaa"
    )

    val HIGH_GRASS: List<String> = listOf(
        "eEeeLeEeeEeeLeEe",
        "eEeeLeEEeLeeLeEe",
        "EEeLLeEEeLLeEEee",
        "eEELeeEEELeeELee",
        "eEELEeEEELEeEELe",
        "EEeLeEEEeLeEEeEe",
        "eEeLeEeeLeEeLeEe",
        "EeLLeeEeLLeeLLee",
        "eEeeLeEEeeLeEEee",
        "eEEELeEEELeEEELe",
        "EEEeLeEEeLeEEEeE",
        "eEeEeEeEeEeEeEeE",
        "eEeeeeEeeeeEeeee",
        "eeeeeeeeeeeeeeee",
        "eEeeEeeeEeeEeeeE",
        "eeeeeeeeeeeeeeee"
    )

    val EMBERS: List<String> = listOf(
        "bbbbbbbbaabbbbbb",
        "bbKbbbbbKKbbbbbb",
        "bKKKbbKKkkKKbKbb",
        "bKkkkKkkrrkKKKbb",
        "bbKkkrrRrrkkKbbb",
        "bbKKkrRRrkkKKbbb",
        "bbbKKkrrkkKbbbbb",
        "bbbbbKKkkKKbbKbb",
        "bbbKKkkrrkkkKKbb",
        "bbKkkrrRrkkkKKbb",
        "bbKKkrrkkKKKbbbb",
        "bbbKKKKKbbbbbKbb",
        "bbbbbbbbKKbbbbbb",
        "bbKbbbbKkkKbbbbb",
        "bbbbbbbbKKbbbbbb",
        "bbbbbbbbbbbbbbbb"
    )

    val CHASM: List<String> = listOf(
        "ssssssssssssssss",
        "sKKKKKKKKKKKKKKs",
        "sKKKKKKKKKKKKKKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKkkkkkkkkkkkkKs",
        "sKKKKKKKKKKKKKKs",
        "sKKKKKKKKKKKKKKs"
    )

    val ALCHEMY: List<String> = listOf(
        "aaaaaaaaaaaaaaaa",
        "aaaaabbbbbbaaaaa",
        "aaaabCCCCCCbaaaa",
        "aaabCccGGccCbaaa",
        "aaabCcGGGGcCbaaa",
        "aaabCccGGccCbaaa",
        "aaabCccccccCbaaa",
        "aaabCCCCCCCCbaaa",
        "aabbbbbbbbbbbbaa",
        "aabbDDDDDDDDbbaa",
        "aabDDrrRRrrDDbaa",
        "aabDrrRRRRrrDbaa",
        "aaabDDDDDDDDbaaa",
        "aaaabbbbbbbbaaaa",
        "aaaaabaaaaabaaaa",
        "aaaaaaaaaaaaaaaa"
    )

    val TRAP: List<String> = listOf(
        "aaaaaaaaaaaaaaaa",
        "aabbbbbbbbbbbbaa",
        "abbbbbbbbbbbbbba",
        "abbbjjjjjjjjbbba",
        "abbbjkkkkkkjbbba",
        "abbbjkYYYYkjbbba",
        "abbbjkYyyYkjbbba",
        "abbbjkYkkYkjbbba",
        "abbbjkYkkYkjbbba",
        "abbbjkYyyYkjbbba",
        "abbbjkYYYYkjbbba",
        "abbbjkkkkkkjbbba",
        "abbbjjjjjjjjbbba",
        "abbbbbbbbbbbbbba",
        "aabbbbbbbbbbbbaa",
        "aaaaaaaaaaaaaaaa"
    )

    val CHEST: List<String> = listOf(
        "................",
        "................",
        "..kkkkkkkkkkkk..",
        ".kBBBBBBBBBBBBk.",
        ".kBbbbbWWbbbbBk.",
        ".kBbYYYYYYYYbBk.",
        ".kkkkkkkkkkkkkk.",
        ".kBbbbYYYYbbbBk.",
        ".kBbbbYkkYbbbBk.",
        ".kBbbbYYYYbbbBk.",
        ".kBbbbbbbbbbbBk.",
        ".kBBBBBBBBBBBBk.",
        "..kkkkkkkkkkkk..",
        "...kk......kk...",
        "................",
        "................"
    )

    val CHEST_LOCKED: List<String> = listOf(
        "................",
        "................",
        "..kkkkkkkkkkkk..",
        ".kYYYYYYYYYYYYk.",
        ".kYyyyyWWyyyyYk.",
        ".kYyGGGGGGGGyYk.",
        ".kkkkkkkkkkkkkk.",
        ".kYyyyGGGGyyyYk.",
        ".kYyyyGkkGyyyYk.",
        ".kYyyyGGGGyyyYk.",
        ".kYyyyyyyyyyyYk.",
        ".kYYYYYYYYYYYYk.",
        "..kkkkkkkkkkkk..",
        "...kk......kk...",
        "................",
        "................"
    )

    val BONES: List<String> = listOf(
        "................",
        "................",
        "................",
        "....kkkk..kkkk..",
        "...kWWWWkkWWWWk.",
        "...kWWwwkkwwWWk.",
        "....kkWWkkWWkk..",
        "..kk..kkkkkk..k.",
        ".kWWk.kWWWWk.kWk",
        "..kk.kWWWWWWk.k.",
        "....kWwkWWkwWk..",
        ".....kWWWWWWk...",
        "......kWkkWk....",
        ".......kkkk.....",
        "................",
        "................"
    )

    fun colorForTileChar(c: Char, p: RegionPalette): Int = when (c) {
        '.' -> 0x00000000
        't' -> p.wallTop
        'T' -> brighten(p.wallTop, 34)
        'f' -> p.wallFace
        'F' -> brighten(p.wallFace, 30)
        's' -> p.wallShadow
        'S' -> darken(p.wallShadow, 22)
        'm' -> darken(p.wallMortar, 8)
        'a' -> p.floorA
        'b' -> darken(p.floorB, 10)
        'c' -> darken(p.floorSpeck, 14)
        'd' -> p.floorSpecial
        'u' -> p.waterDeep
        'U' -> brighten(p.waterMid, 12)
        'G' -> brighten(p.waterGlint, 22)
        'e' -> p.grassDark
        'E' -> brighten(p.grassMid, 12)
        'L' -> brighten(p.grassLight, 24)
        'w' -> p.doorWood
        'j' -> darken(p.doorDark, 10)
        'o' -> brighten(p.doorTrim, 16)
        'g' -> brighten(p.floorSpecial, 34)
        'k' -> 0xFF0E1018.toInt()
        'K' -> 0xFF06070C.toInt()
        'W' -> 0xFFF7FAFF.toInt()
        'Y' -> 0xFFFFCA52.toInt()
        'y' -> 0xFFD9871E.toInt()
        'B' -> 0xFFA66B32.toInt()
        'C' -> 0xFF6CF2F7.toInt()
        'D' -> 0xFF475069.toInt()
        'r' -> 0xFFE64229.toInt()
        'R' -> 0xFFFFAE42.toInt()
        else -> brighten(p.wallAccent, 18)
    }

    private fun brighten(color: Int, amt: Int): Int {
        val r = ((color shr 16) and 0xFF) + amt
        val g = ((color shr 8) and 0xFF) + amt
        val b = (color and 0xFF) + amt
        return (0xFF shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
    }

    private fun darken(color: Int, amt: Int): Int = brighten(color, -amt)
}
