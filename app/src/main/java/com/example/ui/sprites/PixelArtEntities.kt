package com.example.ui.sprites

import com.example.game.model.HeroClass
import com.example.game.model.MobKind

object PixelArtEntities {

    // Shared 16x16 pixel color map for heroes, mobs, and items
    fun colorForChar(c: Char): Int = when (c) {
        '.' -> 0x00000000
        'k' -> 0xFF101118.toInt() // outline black
        'w' -> 0xFFF2F5FA.toInt() // white / highlight
        's' -> 0xFFAAB3C2.toInt() // steel
        'S' -> 0xFF6B7487.toInt() // dark steel
        'f' -> 0xFFF0C29A.toInt() // skin light
        'F' -> 0xFFC99067.toInt() // skin shade
        'r' -> 0xFFD93B3B.toInt() // red
        'R' -> 0xFF8C1E24.toInt() // dark red
        'b' -> 0xFF3E7FE0.toInt() // blue
        'B' -> 0xFF214A91.toInt() // dark blue
        'g' -> 0xFF47B354.toInt() // green
        'G' -> 0xFF24692D.toInt() // dark green
        'y' -> 0xFFFFD04F.toInt() // gold bright
        'Y' -> 0xFFC98724.toInt() // gold dark
        'o' -> 0xFFED7A2B.toInt() // orange
        'p' -> 0xFFA35CE8.toInt() // purple
        'P' -> 0xFF5D2A8C.toInt() // dark purple
        'c' -> 0xFF4CE0E8.toInt() // cyan
        'C' -> 0xFF208794.toInt() // dark cyan
        'd' -> 0xFF8C5A34.toInt() // leather/wood brown
        'D' -> 0xFF4D2F18.toInt() // dark brown
        'm' -> 0xFF9E9E9E.toInt() // grey
        'M' -> 0xFF545454.toInt() // dark grey
        'e' -> 0xFFB8E89E.toInt() // slime/lime
        'E' -> 0xFF57A843.toInt() // slime shade
        'n' -> 0xFFD9CEBA.toInt() // bone / parchment
        'N' -> 0xFF9E917A.toInt() // bone shade
        'h' -> 0xFFFF8A80.toInt() // bright rose
        't' -> 0xFF3B2836.toInt() // shadow / cloak dark
        else -> 0xFFFF00FF.toInt()
    }

    fun heroMatrix(heroClass: HeroClass): List<String> = when (heroClass) {
        HeroClass.WARRIOR -> listOf(
            ".....kkkkkk.....",
            "....krrrrrrk....",
            "...kRssssssRk...",
            "...kSssffssSk...",
            "...kSsfkfksSk...",
            "....kffffffk....",
            "...kYssssssYk...",
            "..kssrrrrrrssk..",
            ".kYsSrrYYrrSsYk.",
            ".kwkSssssssSkwk.",
            "..k.kBBBBBBk.k..",
            "....kBBkkBBk....",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................"
        )
        HeroClass.MAGE -> listOf(
            ".....kkkkkk.....",
            "....kbbbbbbk....",
            "...kBbbYYbbBk...",
            "..kBbbbbbbbbBk..",
            "...kkffffffkk...",
            "....kfkffkfk....",
            "....kFFFFFFk..k.",
            "...kBbbccbbB.kck",
            "..kBBbBccBbB.kYk",
            "..kfkBbbbbBk..dk",
            "...k.kBBBBk...dk",
            "....kBBkkBBk..dk",
            "....kdd..ddk..dk",
            "...kDDD..DDDk.k.",
            "....kkk..kkk....",
            "................"
        )
        HeroClass.ROGUE -> listOf(
            ".....kkkkkk.....",
            "....kGGGGGGk....",
            "...kGggggggGk...",
            "...kGttffttGk...",
            "...kGtfffftGk...",
            "....kfkffkfk....",
            "...kGGGGGGGGk...",
            "..kGGgDDDDgGGk..",
            ".kGGgDddddDgGGk.",
            ".k.kGggggggGksk.",
            "...k.kttttk.kwk.",
            "....kttkkttk.k..",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................"
        )
        HeroClass.HUNTRESS -> listOf(
            ".....kkkkkk.....",
            "....krrrrrrk....",
            "...kRrrffrrRk...",
            "...kRrffffrRk...",
            "...kRfkffkfRk...",
            "....kffffffk..k.",
            "...kggggggggk.dk",
            "..kGgGddddGgGkdk",
            ".kGgkGddddGkgkdk",
            "..k.kgggggggk.dk",
            "....kDDkkDDk..k.",
            "....kgg..ggk....",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................"
        )
        HeroClass.DUELIST -> listOf(
            ".....kkkkkk.....",
            "....kppppppk....",
            "...kPppyppPPk...",
            "...kPffffffPk...",
            "...kPfkwkwfPk...",
            "....kffffffk....",
            "...kwwppppwwk...",
            "..kwwPppppPwwk..",
            ".kfk.PyyyyP.kswk",
            "..k..kPPPPk.ksk.",
            "....kBBkkBBk.k..",
            "....kDD..DDk....",
            "....kdd..ddk....",
            "...kDDD..DDDk...",
            "....kkk..kkk....",
            "................"
        )
        HeroClass.CLERIC -> listOf(
            ".....kkkkkk.....",
            "....kyyyyyyk....",
            "...kYwwYYwwYk...",
            "...kYwffffwYk...",
            "...kYwfkfkwYk...",
            "....kffffffk..k.",
            "...kwwwwwwwwkkyk",
            "..kwwYyyyyYwwkYk",
            ".kYwYwwYYwwYwYdk",
            "..k.kwwwwwwk..dk",
            "....kYYkkYYk..k.",
            "....kww..wwk....",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................"
        )
        HeroClass.BLOXY -> listOf(
            "....kkkkkkkk....",
            "....kyyyyyyk....",
            "....kykyykyk....",
            "....kyyyyyyk....",
            "....kykkkkyk....",
            "....kyyyyyyk....",
            ".kkkkkkkkkkkkkk.",
            ".kyykbbbbbbkyyk.",
            ".kyykbbbbbbkyyk.",
            ".kyykbbbbbbkyyk.",
            ".kkkkBBBBBBkkkk.",
            "....kggkkggk....",
            "....kggkkggk....",
            "....kGGkkGGk....",
            "....kkkkkkkk....",
            "................"
        )
        HeroClass.MIKU -> listOf(
            "....kkkkkkkk....",
            "...kcccccccck...",
            "..kCccffffccCk..",
            ".kcckhfwwfhccck.",
            ".kCckffffffkcCk.",
            "kCcckfkffkfkccCk",
            "kcCkbbwwwwbbkCck",
            "kcCkBbbccbbBkCck",
            "kC.kBBbbbbBBk.ks",
            "k..kBbbwwbbBkwkc",
            "...kBbbBBbbB.kSk",
            "...kBBkkkkBB.kSk",
            "...kBbk..kbB..k.",
            "...kcck..kcck...",
            "...kkkk..kkkk...",
            "................"
        )
        HeroClass.DOOMED -> listOf(
            "....kkkkkkkk....",
            "...kttttttttk...",
            "..kMMMMMMMMMMk..",
            ".kttttttttttttk.",
            "...kMMkwwkMMk...",
            "..kttttkkttttk..",
            ".kttttkkkkttttk.",
            ".ktMMkttttkMMtk.",
            ".ktttkMMMMktttk.",
            ".ktttkttttktttk.",
            "..kttkYYYYkttk..",
            "...kttttttttk...",
            "...kMMk..kMMk...",
            "...kttk..kttk...",
            "...kkkk..kkkk...",
            "................"
        )
    }

    fun mobMatrix(kind: MobKind): List<String> = when (kind) {
        MobKind.RAT, MobKind.ALBINO -> {
            val isAlb = kind == MobKind.ALBINO
            val b = if (isAlb) 'w' else 'm'
            val d = if (isAlb) 'n' else 'M'
            val e = if (isAlb) 'r' else 'k'
            listOf(
                "................",
                "................",
                "................",
                "....kk....kk....",
                "...kh$b k..k$b hk... ".replace(" ", ""),
                "...k$b$b$b kk$b$b$b k...".replace(" ", ""),
                "..k$b$b$e$b$b$b$e$b$b$b k..".replace(" ", ""),
                "..k$b$b$b$b hh$b$b$b$b k..".replace(" ", ""),
                "..k$d$b$b$b$b$b$b$b$b$d k..".replace(" ", ""),
                "...k$d$d$b$b$b$b$d$d k...".replace(" ", ""),
                "...k$d$d$d$d$d$d$d$d k..k".replace(" ", ""),
                "....khh..hhk.khk",
                ".....kk..kk.khk.",
                "...........kkk..",
                "................",
                "................"
            )
        }
        MobKind.SNAKE -> listOf(
            "................",
            "................",
            ".....kkkkk......",
            "....kgggggk.....",
            "...kgkgggkgk....",
            "...kgGGGGgGk....",
            "....kkGrrGkk....",
            ".....kGggGk.....",
            "...kkGggggGkk...",
            "..kGgGyyyyGgGk..",
            "..kGGkkkkkkGGk..",
            "...kGggggggGGk..",
            "....kGGGGGGGGk..",
            ".....kkkkkkkk...",
            "................",
            "................"
        )
        MobKind.GNOLL -> listOf(
            "....kk...kk.....",
            "...kddk.kddk..k.",
            "...kdDDkDDdk.ksk",
            "...kDdkfkdDk.ksk",
            "...kDDDDDDDk..dk",
            "....kDDrrDDk..dk",
            "...kDDDDDDDDk.dk",
            "..kddkddddkddkdk",
            "..kdk.kddk.kdkdk",
            "...k..kDDk..k.dk",
            ".....kDDkDDk..k.",
            "....kddk.kddk...",
            "....kDDk.kDDk...",
            "....kkkk.kkkk...",
            "................",
            "................"
        )
        MobKind.SWARM -> listOf(
            "................",
            "..kwk..kk..kwk..",
            ".kwk..kMMk..kwk.",
            "..kk.kMkkMk.kk..",
            "......kkkk......",
            ".kk..kwk..kwk...",
            "kMMk..kk.kMMk...",
            ".kk.kwk...kk.kk.",
            "....kMMk....kMMk",
            "..kk.kk..kk..kk.",
            ".kMMk...kMMk....",
            "..kk..kwk.kk....",
            ".....kMMk.......",
            "......kk........",
            "................",
            "................"
        )
        MobKind.CRAB -> listOf(
            "................",
            "................",
            "..kkk......kkk..",
            ".krRRk.kk.kRRrk.",
            ".krRkkrRRrkkRrk.",
            ".kRk.kRRRRk.kRk.",
            "..k.kRrkkrRk.k..",
            "..kkRRRRRRRRkk..",
            ".kRrRRrrrrRRrRk.",
            ".kR.kRRRRRRk.Rk.",
            ".kk.krR..Rrk.kk.",
            "....kR....Rk....",
            "...kk......kk...",
            "................",
            "................",
            "................"
        )
        MobKind.SLIME -> listOf(
            "................",
            "................",
            "................",
            "......kkkk......",
            "....kkeeeeeek...",
            "...keewweeeeeek.",
            "..keeewweeeeeeek",
            "..keekeeeekeeeek",
            ".keEEeeeeeeEEeek",
            ".keEEEEeeEEEEeek",
            ".kEEEEEEEEEEEEk.",
            "..kEEEEEEEEEEk..",
            "...kkkkkkkkkk...",
            "................",
            "................",
            "................"
        )
        MobKind.GOO -> listOf(
            "....kkkkkkkk....",
            "..kkttttttttkk..",
            ".kttppppppppttk.",
            ".ktppPPppPPpptk.",
            "kttppckkkckppttk",
            "ktpPpcwwwcpPPptk",
            "ktppPPkkkPPppptk",
            "kttppPppPPpppttk",
            ".ktpPPPPPPPPptk.",
            ".kttppkPPkppptk.",
            "kttPPkkkkkkPPttk",
            "kttPPPPPPPPPPttk",
            ".kttTTTTTTTTttk.",
            "..kkttttttttkk..",
            "...kkkkkkkkkk...",
            "................"
        )
        MobKind.SKELETON -> listOf(
            ".....kkkkkk.....",
            "....knnnnnnk....",
            "...knNnnnnNnk...",
            "...knkknnkknk...",
            "...knnnkknnnk...",
            "....knkknkknk...",
            ".....kkkkkk.....",
            "...knnnNNnnnk...",
            "..knk.knnk.knk..",
            "..k...kNNk...k..",
            "......knnk......",
            ".....kNkkNk.....",
            "....knk..knk....",
            "....kNk..kNk....",
            "....kkk..kkk....",
            "................"
        )
        MobKind.THIEF, MobKind.BANDIT -> {
            val c = if (kind == MobKind.BANDIT) 'p' else 'g'
            val d = if (kind == MobKind.BANDIT) 'P' else 'G'
            listOf(
                ".....kkkkkk.....",
                "....kttttttk....",
                "...kt${c}${c}${c}${c}${c}${c}tk...",
                "...ktkffffktk...",
                "...ktfkwkwftk...",
                "....k${d}ffff${d}k....",
                "...k${c}${c}${c}yy${c}${c}${c}k...",
                "..k${d}${c}${c}kYYk${c}${c}${d}k..",
                "..kskk${d}${d}${d}${d}kksk..",
                "...k.kttttk.k...",
                "....kttkkttk....",
                "....kDD..DDk....",
                "...kddd..dddk...",
                "....kkk..kkk....",
                "................",
                "................"
            )
        }
        MobKind.DM100, MobKind.DM200, MobKind.DM300 -> {
            val trim = when (kind) { MobKind.DM300 -> 'y'; MobKind.DM200 -> 'g'; else -> 'c' }
            val body = if (kind == MobKind.DM300) 'M' else 'S'
            listOf(
                ".....kkkkkk.....",
                "...kksssssskk...",
                "..ks${body}${body}${trim}${trim}${body}${body}sk..",
                ".ks${body}k${trim}ww${trim}k${body}sk.",
                ".ks${body}${body}${trim}${trim}${body}${body}sk.",
                ".ks${body}ssssss${body}sk.",
                "kss${body}sMMMMs${body}ssk",
                "ks.ksMMMMMMsk.sk",
                "k..ks${trim}MMMM${trim}sk..k",
                "...kssssssssk...",
                "....ksMkkMsk....",
                "....kMM..MMk....",
                "...ksss..sssk...",
                "...kkkk..kkkk...",
                "................",
                "................"
            )
        }
        MobKind.GUARD -> listOf(
            ".....kkkkkk.....",
            "....kssssssk....",
            "...kSssSSssSk...",
            "...kSkkrrkkSk...",
            "...kSssssssSk...",
            "....kSSSSSSk....",
            "..kkSssssssSkk..",
            ".kssSrYYYYrSssk.",
            ".kSk.kSSSSk.kSk.",
            "..k..kBBBBk..k..",
            "....kBBkkBBk....",
            "....kSS..SSk....",
            "...ksss..sssk...",
            "....kkk..kkk....",
            "................",
            "................"
        )
        MobKind.NECROMANCER -> listOf(
            ".....kkkkkk.....",
            "....kPPPPPPk....",
            "...kPppppppPk...",
            "...kPkkkkkkPk...",
            "...kPkcwwckPk...",
            "....kPkkkkPk..k.",
            "...kPPPPPPPPkkyk",
            "..kPPpGccGpPPkck",
            "..k.kPppppPk..dk",
            "....kPPPPPPk..dk",
            "....kPPkkPPk..dk",
            "....ktt..ttk..k.",
            "...kttt..tttk...",
            "....kkk..kkk....",
            "................",
            "................"
        )
        MobKind.TENGU -> listOf(
            ".....kkkkkk.....",
            "....krrrrrrk....",
            "...kRwwRRwwRk...",
            "...kRwkrrkwRk...",
            "...kRrrYYrrRk...",
            "....kRRYYRRk....",
            "...kttttttttk...",
            "..kttRrrrrRttk..",
            ".ksk.tRRRRt.ksk.",
            "..k..kttttk..k..",
            "....kttkkttk....",
            "....kRR..RRk....",
            "...krrr..rrrk...",
            "....kkk..kkk....",
            "................",
            "................"
        )
        MobKind.BAT -> listOf(
            "................",
            ".kk..........kk.",
            "kPPk..kkkk..kPPk",
            "kPpPkkPPPPkkPpPk",
            "kpPPpPprrpPpPPpk",
            ".kppPPwPPwPPppk.",
            "..kkPPPPPpppkk..",
            "....kPPPPPPk....",
            ".....kPkkPk.....",
            "......k..k......",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.BRUTE -> listOf(
            "...kk......kk...",
            "..kddk.kk.kddk..",
            "..kDDkYYYYkDDk..",
            "..kDdrkDDkrDdK..".replace('K', 'k'),
            "..kDDDDDDDDDDk..",
            ".kddddSSSSddddk.",
            "kddDDsMMMMsDDddk",
            "kdk.kDDDDDDk.kdk",
            ".k..kDDkkDDk..k.",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "...kDDD..DDDk...",
            "...kkkk..kkkk...",
            "................",
            "................",
            "................"
        )
        MobKind.SHAMAN -> listOf(
            "....kck..kck....",
            "...kcck..kcck...",
            "...kDdkkkkdDk...",
            "...kDdkcckdDk..k",
            "...kDDDDDDDDk.ky",
            "...kDDnnnnDDk.kd",
            "..kddkPPPPkddkkd",
            "..k.kPPPPPPk..kd",
            "....kPPkkPPk..k.",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.SPINNER -> listOf(
            "................",
            ".k...kkkkkk...k.",
            "kMk.kGGGGGGk.kMk",
            ".kMkgGeeeeGgMk..",
            "..kkgGeeGeggkk..",
            "kMMkGekGGkeGkMMk",
            ".k.kGGrrrrGGk.k.",
            "kMMkGGGGGGGGkMMk",
            ".k.k.kGggGk.k.k.",
            "k..k..kkkk..k..k",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.GHOUL -> listOf(
            ".....kkkkkk.....",
            "....kGGGGGGk....",
            "...kGeennneGk...",
            "...kGekkkkeGk...",
            "...kGekwwkeGk...",
            "....kGeeeeGk....",
            "...kDDggggDDk...",
            "..kDkDggggDkDk..",
            "..k..kGGGGk..k..",
            "....kGGkkGGk....",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................",
            "................",
            "................"
        )
        MobKind.ELEMENTAL_FIRE -> listOf(
            "......k..k......",
            ".....ko..ok.....",
            "....koyyyook....",
            "...koyyyyyyok...",
            "..korrYwwYrrork.".replace('k', 'k'),
            "..korrrrrrrrok..",
            "..koRoorrooRok..",
            "...koRRooRrok...",
            "....kRRRRRRk....",
            ".....kRrrRk.....",
            "......kRRk......",
            ".......kk.......",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.ELEMENTAL_FROST -> listOf(
            "......k..k......",
            ".....kc..ck.....",
            "....kcwwwwcck...",
            "...kcwccccwcck..",
            "..kcCCwkkwCCck..",
            "..kcCCCCCCCCck..",
            "..kCccwwwwccCk..",
            "...kCCccccCCk...",
            "....kCCCCCCk....",
            ".....kCccCk.....",
            "......kCCk......",
            ".......kk.......",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.WARLOCK -> listOf(
            ".....kkkkkk.....",
            "....kBBBBBBk....",
            "...kBbbYYbbBk...",
            "...kBkppppkBk...",
            "...kBkpwwpkBk...",
            "....kBkkkkBk..k.",
            "...kBBBBBBBBkkpk",
            "..kBBbYppYbBBkPk",
            "..k.kBbbbbBk..dk",
            "....kBBBBBBk..dk",
            "....kBBkkBBk..k.",
            "....ktt..ttk....",
            "...kttt..tttk...",
            "....kkk..kkk....",
            "................",
            "................"
        )
        MobKind.MONK -> listOf(
            ".....kkkkkk.....",
            "....kffffffk....",
            "...kfFffffFfk...",
            "...kfkfkkfkfk...",
            "...kffffffffk...",
            "....kYYYYYYk....",
            "...koooooooook..",
            "..kfkYYYYYYkfk..",
            "..k..koooook..k.",
            "....kookkook....",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................",
            "................",
            "................"
        )
        MobKind.GOLEM -> listOf(
            "....kkkkkkkk....",
            "...kssssssssk...",
            "..ksMMMMMMMMsk..",
            "..ksMkcwwckMsk..",
            "..ksMMMMMMMMsk..",
            ".kssSyyyyyySssk.",
            "ksSMsMMMMMMsMSSk",
            "ksS.kSSSSSSk.SSk",
            ".k..kMMkkMMk..k.",
            "....kMM..MMk....",
            "...ksss..sssk...",
            "...kSSS..SSSk...",
            "...kkkk..kkkk...",
            "................",
            "................",
            "................"
        )
        MobKind.DWARF_KING -> listOf(
            "...ky.kyyk.yk...",
            "...kYYYYYYYYk...",
            "...kRwwwwwwRk...",
            "...kRwkkkkwRk...",
            "...kRwkrrkwRk...",
            "....kwwwwwwk..k.",
            "...kRRRRRRRRkkyk",
            "..kRRrYYYYrRRkYk",
            "..k.kRrrrrRk..dk",
            "....kRRRRRRk..dk",
            "....kYYkkYYk..k.",
            "....kRR..RRk....",
            "...krrr..rrrk...",
            "....kkk..kkk....",
            "................",
            "................"
        )
        MobKind.SUCCUBUS -> listOf(
            "...kk......kk...",
            "..kRk.kkkk.kRk..",
            "...kkhHHHHhkk...",
            "...khHkkkkHhk...",
            "..kPkhwHHwhkPk..",
            ".kPPkhhhhhhkPPk.",
            ".kpPkRrrrrRkPpk.",
            "..k.kRhhhhRk.k..",
            "....kRRkkRRk....",
            "....khh..hhk....",
            "...kRRR..RRRk...",
            "....kkk..kkk....",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.EVIL_EYE -> listOf(
            "....kkkkkkkk....",
            "..kkPPPPPPPPkk..",
            ".kPPppppppppPPk.",
            "kPPppwwwwwwppPPk",
            "kPPpwkrrrrkwpPPk",
            "kPPpwkrYYrkwpPPk",
            "kPPpwkrrrrkwpPPk",
            "kPPppwwwwwwppPPk",
            ".kPPppppppppPPk.",
            "..kPpkPkPkPkpPk.",
            "...k..k..k..k...",
            "................",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.SCORPIO -> listOf(
            "...........kkk..",
            "..........kYYyk.",
            "..........kRrk..",
            "..kkkk....kRrk..",
            ".kRRRRk..kRRk...",
            "kRrRRrRkkRRk....",
            "kRkrrkRRRRk.....",
            ".kRRRRRRRrk.....",
            ".kR.kRRRk.k.....",
            "kR..kR.Rk..k....",
            "k...k...k.......",
            "................",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.RIPPER -> listOf(
            "...kk......kk...",
            "..kRk.kkkk.kRk..",
            "...kkrRRRRrkk...",
            "...krRywwyRrk...",
            "...krRRRRRRrk...",
            "..ksSRrrrrRSsk..",
            ".kwk.kRRRRk.kwk.",
            "..k..kRRkkRRk...",
            "....kRR..RRk....",
            "...krrr..rrrk...",
            "....kkk..kkk....",
            "................",
            "................",
            "................",
            "................",
            "................"
        )
        MobKind.YOG -> listOf(
            "..kkkkkkkkkkkk..",
            ".kRRRRRRRRRRRRk.",
            "kRrRRRRRRRRRRrRk",
            "kRrRRwwwwwwRRrRk",
            "kRrRwkYYYYkwRrRk",
            "kRrRwkYrrYkwRrRk",
            "kRrRwkYYYYkwRrRk",
            "kRrRRwwwwwwRRrRk",
            "kRRrRRRRRRRRrRRk",
            ".kRRprRRRRrpRRk.",
            ".kRkPRpRRpRPkRk.",
            "..k.kPkPPkPk.k..",
            ".....k....k.....",
            "................",
            "................",
            "................"
        )
        MobKind.MIMIC -> listOf(
            "................",
            "..kkkkkkkkkkkk..",
            ".kBBBBBBBBBBBBk.",
            ".kBbbbbbbbbbbBk.",
            ".kBbwkwwwwkwbBk.",
            ".kBBRRRRRRRRBBk.",
            ".kBbwkwkkwkwbBk.",
            ".kBbbbbbbbbbbBk.",
            ".kBbbbYYYYbbbBk.",
            ".kBbbbYkkYbbbBk.",
            ".kBbbbYYYYbbbBk.",
            ".kBBBBBBBBBBBBk.",
            "..kkkkkkkkkkkk..",
            "................",
            "................",
            "................"
        )
        MobKind.BIG_BALLER -> listOf(
            "....kykykyyk....",
            "...kYYYYYYYYk...",
            "...kywykkywyk...",
            "..kYYYYYYYYYYk..",
            "..kyyRRRRRRyyk..",
            ".kRRrrrrrrrrRRk.",
            "kRRrwwkkkkwwrRRk",
            "kRrwwkkrrkkwwrRk",
            "kRrrkrrrrrrkrrRk",
            "kRRrrrrrrrrrrRRk",
            "kBRRRrrrrrrRRRBk",
            ".kBBRRRRRRRRBBk.",
            ".kBBBBk..kBBBBk.",
            "..kBBk....kBBk..",
            "..kkkk....kkkk..",
            "................"
        )
        MobKind.BIG_NOOB -> listOf(
            "..kkkkkkkkkkkk..",
            ".kyyyyyyyyyyyyk.",
            ".kyykyyyyyykyyk.",
            ".kyyyyyyyyyyyyk.",
            ".kyykYYYYYYkyyk.",
            ".kyyykkkkkkyyyk.",
            "..kkkkkkkkkkkk..",
            ".kBBBBbbbbBBBBk.",
            "kykBbbbbbbbbBkky",
            "kykBbbbbbbbbBkky",
            ".kBBBBbbbbBBBBk.",
            "..kGGggggggGGk..",
            "..kGGk....kGGk..",
            "..kGGk....kGGk..",
            "..kkkk....kkkk..",
            "................"
        )
        MobKind.BALLER_NOOB_FUSION -> listOf(
            "ky..kykykyyk..yk",
            ".k.kYYYYYYYYk.k.",
            "..kyrwykkywry..",
            ".kYYyyyyyyyyYYk.",
            "kRRyrkkkkkkyrRRk",
            "kRrwwkkrrkkwwrRk",
            "kRRrrrrrrrrrrRRk",
            "kyBBRRyyyyRRBBk.",
            "koyBBBBbbBBBByok",
            "kRryBBbbbbBByrRk",
            ".kRGGGGGGGGGGRk.",
            ".kGGgkkkkkkgGGk.",
            ".kGGk.k..k.kGGk.",
            ".kRRk......kRRk.",
            ".kkkk......kkkk.",
            "................"
        )
        MobKind.CTHULU -> listOf(
            "..kGG......GGk..",
            ".kGggk.kk.kggGk.",
            "kGgggkgGGgkgggGk",
            "kGggkGgrrgGkggGk",
            "kGGkgGrrrrGgkgGk",
            ".kkkgGgGGgGgkkk.",
            "...kggGGGGggk...",
            "..kGggkggkggGk..",
            "..kGGgkGGkgGGk..",
            ".kGggkGggGkggGk.",
            ".kggkGGkkGGkggk.",
            "kGgk.kG..Gk.kgGk",
            "kGk..kG..Gk..kGk",
            "kk...kk..kk...kk",
            "................",
            "................"
        )
        MobKind.ALLY_WARRIOR -> heroMatrix(HeroClass.WARRIOR)
        MobKind.ALLY_MAGE -> heroMatrix(HeroClass.MAGE)
        MobKind.ALLY_ROGUE -> heroMatrix(HeroClass.ROGUE)
        MobKind.ALLY_HUNTRESS -> heroMatrix(HeroClass.HUNTRESS)
        MobKind.ALLY_DUELIST -> heroMatrix(HeroClass.DUELIST)
        MobKind.ALLY_CLERIC -> heroMatrix(HeroClass.CLERIC)
        MobKind.ALLY_BLOXY -> heroMatrix(HeroClass.BLOXY)
        MobKind.ALLY_MIKU -> heroMatrix(HeroClass.MIKU)
    }

    // Crisp 12x12 item icons
    fun itemMatrix(key: String): List<String> = when (key) {
        "weapon" -> listOf(
            ".........kkk",
            "........kwwk",
            ".......kwwsk",
            "......kwsSSk",
            ".....kwssSk.",
            ".kk.kwsSSk..",
            ".kykwssSk...",
            "..kyywwk....",
            ".kYdkYyk....",
            ".kdk.kk.....",
            "kyyk........",
            "kkk........."
        )
        "dagger" -> listOf(
            "............",
            "........kkk.",
            ".......kwwk.",
            "......kwSSk.",
            ".....kwswwk.",
            "...k.kwSSk..",
            "..kykwwSk...",
            "..kYyyYk....",
            ".kdkYyk.....",
            ".kdk........",
            "kyk.........",
            ".kk........."
        )
        "axe" -> listOf(
            ".....kkkkk..",
            "....kwwsswk.",
            "...kwwsssSSk",
            "...kwsSSSSsk",
            "....kssyykk.",
            "....kdYyk...",
            "...kdkk.....",
            "..kdk.......",
            ".kdk........",
            "kdk.........",
            "kyk.........",
            ".k.........."
        )
        "spear" -> listOf(
            "........kkkk",
            ".......kwwwk",
            ".......kwwsk",
            "......kwsSSk",
            "......kYSSk.",
            ".....kdyyk..",
            "....kdkk....",
            "...kdk......",
            "..kdk.......",
            ".kdk........",
            "kdk.........",
            "kk.........."
        )
        "shield" -> listOf(
            "..kkkkkkkk..",
            ".kyywwwwyyk.",
            ".kywsSSswyk.",
            ".kyswYYwsyk.",
            ".kysSYySsyk.",
            ".kysSSSSsyk.",
            "..kyssSSyk..",
            "..kYsSSsYk..",
            "...kYssYk...",
            "....kYYk....",
            ".....kk.....",
            "............"
        )
        "bow" -> listOf(
            "...kkkk.....",
            "..kdYYdk....",
            ".kdk..kwk...",
            ".kd...kwk...",
            "kd....kwk...",
            "ky...kwwwk..",
            "kd....kwk...",
            ".kd...kwk...",
            ".kdk..kwk...",
            "..kdYYdk....",
            "...kkkk.....",
            "............"
        )
        "staff" -> listOf(
            "........kkkk",
            ".......kcwwk",
            "......kcwcck",
            "......kcyyCk",
            ".....kdkYYk.",
            "....kdk.kk..",
            "...kdk......",
            "..kdk.......",
            ".kdk........",
            "kyk.........",
            "kk..........",
            "............"
        )
        "armor" -> listOf(
            "..kkk..kkk..",
            ".kswwkkwwsk.",
            "kssswsswSSsk",
            "kYswsswsSYSk",
            ".kYsswwssYk.",
            "..kssYYssk..",
            "..ksSwwSsk..",
            "..ksSSSSsk..",
            "..kSssssSk..",
            "..kSSssSSk..",
            "...kk..kk...",
            "............"
        )
        "potion" -> listOf(
            "....kkkk....",
            "...kddddk...",
            "....kwwk....",
            "...kswwsk...",
            "...kssssk...",
            "..krwrrsrk..",
            ".krwwrrrrrk.",
            ".krwwrRRRrk.",
            ".krrrwRRRrk.",
            "..kRRRRRRk..",
            "...kkkkkk...",
            "............"
        )
        "scroll" -> listOf(
            "..kkkkkkkk..",
            ".kddnnnnwdk.",
            ".knNwwwwNnk.",
            "..kNnrrnNk..",
            "..kNwrrwNk..",
            "..knNrrNnk..",
            "..knnnnnnk..",
            "..knNyyNnk..",
            ".kNNNNNNNNk.",
            ".kddnnnnnndk",
            "..kkkkkkkk..",
            "............"
        )
        "food" -> listOf(
            "............",
            "...kkkkkk...",
            "..kddwwddk..",
            ".kdooyyoodk.",
            ".kdDDDDDddk.",
            "kddwdddddddk",
            "kdDooooDddk.",
            ".kDDDDDDdk..",
            "..kkkkkkk...",
            "............",
            "............",
            "............"
        )
        "waterskin" -> listOf(
            ".....kkk....",
            "....kdddk...",
            "...kccwck...",
            "..kccwwcck..",
            ".kcCCCCCCck.",
            ".kccCCCCcck.",
            ".kccwwwwcck.",
            "..kcccccck..",
            "..kCCCCCCk..",
            "...kkkkkk...",
            "............",
            "............"
        )
        "gold" -> listOf(
            "............",
            ".....kkkk...",
            "...kkyyyyk..",
            "..kyywyywyk.",
            "..kyyyYYYyk.",
            ".kkyyyYyyyk.",
            "kyywyyyYyk..",
            "kyyYYYYYyk..",
            ".kYYYYYYk...",
            "..kkkkkk....",
            "............",
            "............"
        )
        "key" -> listOf(
            "...kkkk.....",
            "..kyyyyk....",
            ".kyw..kyk...",
            ".kyk..kyk...",
            "..kyyyyk....",
            "...kyyk.....",
            "....kyyk....",
            ".....kyyk...",
            "......kyyyk.",
            "......kYkyk.",
            ".......kkk..",
            "............"
        )
        "ring" -> listOf(
            "............",
            "....kkkk....",
            "...kcccck...",
            "..kycwwcyk..",
            ".kywkyykkyk.",
            ".kyk....kyk.",
            ".kyk....kyk.",
            ".kYyk..kyYk.",
            "..kYYYYYYk..",
            "...kkkkkk...",
            "............",
            "............"
        )
        "cloak" -> listOf(
            "...kkkkkk...",
            "..kppppppk..",
            ".kPpPyyPpPk.",
            ".kPppppppPk.",
            "kPPpPPPPpPPk",
            "kPPpPPPPpPPk",
            "kPPpPppPpPPk",
            ".kPpPPPPpPk.",
            ".kPPkPPkPPk.",
            "..kk.kk.kk..",
            "............",
            "............"
        )
        "tome" -> listOf(
            "..kkkkkkkk..",
            ".kbbbbbbbbk.",
            ".kbbyyyybbk.",
            ".kbbywwybbk.",
            ".kbbyyyybbk.",
            ".kbbBBBBbbk.",
            ".kbbbbbbbbk.",
            ".knnnnnnnnk.",
            ".kNNNNNNNNk.",
            "..kkkkkkkk..",
            "............",
            "............"
        )
        "amulet" -> listOf(
            "...kkkkkk...",
            "..kyyyyyyk..",
            ".kykrrrrkyk.",
            ".kykrhhryyk.",
            "kykrrwwrrkyk",
            "kykrRRRRrkyk",
            ".kykRRRRkyk.",
            ".kykyyyykYk.",
            "..kyYYYYYk..",
            "...kkkkkk...",
            "............",
            "............"
        )
        "dead_rose" -> listOf(
            "....kkkk....",
            "...kRrrRk...",
            "..kRrwwrRk..",
            "..kRrRRrRk..",
            "...kRRRRk...",
            "....kGGk....",
            "...kGgGk....",
            "....kGk.k...",
            "...kGGk.k...",
            "....kGk.....",
            ".....k......",
            "............"
        )
        "god_cross" -> listOf(
            "....kkkk....",
            "....kyyk....",
            "....kywk....",
            ".kkkyyyykks.".replace('s', 'k'),
            ".kyywwwwyyk.",
            ".kYYYYYYYYk.",
            ".kkkyYYykks.".replace('s', 'k'),
            "....kyyk....",
            "....kyyk....",
            "....kYYk....",
            "....kYYk....",
            "....kkkk...."
        )
        "scythe" -> listOf(
            ".kkkkkkkkkk.",
            "ksswwwwwwwsk",
            "kSRsSSSSssRk",
            "kkk....kdkk.",
            ".......kdk..",
            "......kdk...",
            ".....kdk....",
            "....kdk.....",
            "...kdk......",
            "..kdk.......",
            ".kdk........",
            ".kk........."
        )
        "hammer" -> listOf(
            "....kkkkkk..",
            "...ksswwwsk.",
            "...kssssSSk.",
            "...kSSSSSSk.",
            "....kSSdkk..",
            "....kdk.....",
            "...kdk......",
            "..kdk.......",
            ".kdk........",
            "kdk.........",
            "kk..........",
            "............"
        )
        "seed" -> listOf(
            "............",
            ".....kkk....",
            "....kgggk...",
            "...kgLLgk...",
            "...krrrrk...",
            "..krwwrrrk..",
            "..krwrrrrk..",
            "..krrRRRrk..",
            "...kRRRRk...",
            "....kkkk....",
            "............",
            "............"
        )
        "wand" -> listOf(
            "........kkkk",
            ".......kccwk",
            "......kcwcck",
            "......kCCcck",
            ".....kYkkk..",
            "....kdyk....",
            "...kdDk.....",
            "..kdDk......",
            ".kdDk.......",
            "kdDk........",
            "kyk.........",
            ".k.........."
        )
        "bag" -> listOf(
            "....kkkk....",
            "...kddddk...",
            "....kyyk....",
            "..kkcccckk..",
            ".kcCCCCCCck.",
            ".kcccyyccck.",
            ".kccCCCCcck.",
            ".kcCCCCCCck.",
            "..kCCCCCCk..",
            "...kkkkkk...",
            "............",
            "............"
        )
        "chalice" -> listOf(
            "..kkkkkkkk..",
            "..kyyyyyyk..",
            "..kyrrrrYk..",
            "...kyRRyk...",
            "...kYYYYk...",
            "....kyyk....",
            "....kYYk....",
            "...kyyyyk...",
            "..kYYYYYYk..",
            "...kkkkkk...",
            "............",
            "............"
        )
        "horn" -> listOf(
            ".......kkk..",
            "......koyyk.",
            ".....kdoowk.",
            "....kddDDk..",
            "...kdddDk...",
            "..kddDDk....",
            ".kyyDDk.....",
            ".kYyyk......",
            "..kkk.......",
            "............",
            "............",
            "............"
        )
        "sandals" -> listOf(
            "............",
            "..kk....kk..",
            ".kggk..kggk.",
            ".kGgk..kGgk.",
            "kdddk..kdddk",
            "kddddk.kdddk",
            "kDDDDk.kDDDk",
            ".kkkk...kkk.",
            "............",
            "............",
            "............",
            "............"
        )
        "talisman" -> listOf(
            "....kkkk....",
            "...kcccck...",
            "..kcwwwwck..",
            ".kcckbbkcck.",
            ".kcckbbkcck.",
            "..kcCCCCck..",
            "...kYYYYk...",
            "....kyyk....",
            "....kYYk....",
            ".....kk.....",
            "............",
            "............"
        )
        "baller_ball" -> listOf(
            "............",
            "...kkkkkk...",
            "..krrrrrrk..",
            ".krrwwrrrrk.",
            ".krrwwrrrrk.",
            ".krrrrrrrrk.",
            ".krrrrrrrrk.",
            ".krRRRRRRrk.",
            "..kRRRRRRk..",
            "...kkkkkk...",
            "............",
            "............"
        )
        "noob_head" -> listOf(
            "............",
            "..kkkkkkkk..",
            ".kyyyyyyyyk.",
            ".kyykyykyyk.",
            ".kyykyykyyk.",
            ".kyyyyyyyyk.",
            ".kykyyyykyk.",
            ".kyykkkkyyk.",
            ".kyyyyyyyyk.",
            ".kYYYYYYYYk.",
            "..kkkkkkkk..",
            "............"
        )
        "silent_dagger" -> listOf(
            "............",
            "........kkk.",
            ".......kMMk.",
            "......kMSMk.",
            ".....kMSMk..",
            "...k.kMSk...",
            "..ktkMSk....",
            "...kttk.....",
            "..kdkk......",
            ".kdk........",
            ".kk.........",
            "............"
        )
        "turkey" -> listOf(
            "............",
            "....kkkkk...",
            "...koooook..",
            "..kooyyoook.",
            "..koooDDook.",
            "..kDDDDDDdk.",
            "...kDDddk...",
            "....kwwk....",
            "...kwwk.....",
            "..kwwk......",
            "..kkk.......",
            "............"
        )
        "big_turkey" -> listOf(
            "..k..kk..k..",
            ".kykkyykkyk.",
            "..kkkkkkkk..",
            ".koyyyyyyok.",
            "koywyyooyyok",
            "kooooDDooook",
            "kDDDDDDDoook",
            ".kDDDDDDDDk.",
            "..kwwDDwwk..",
            "..kwk..kwk..",
            "..kkk..kkk..",
            "............"
        )
        "military_mre" -> listOf(
            "............",
            "..kkkkkkkk..",
            ".kGGGGGGGGk.",
            ".kGgGGgGGgk.",
            ".kGgyyyygGk.",
            ".kGGgYYgGGk.",
            ".kGgGGGGgGk.",
            ".kGGgGGgGGk.",
            ".kGggggggGk.",
            ".kGGGGGGGGk.",
            "..kkkkkkkk..",
            "............"
        )
        "pie" -> listOf(
            "............",
            "............",
            "...kkkkkk...",
            "..koyyyyok..",
            ".koyrryryok.",
            "koyyryyryyok",
            "koyyyyyyyyok",
            ".kddddddddk.",
            ".kDDDDDDDDk.",
            "..kkkkkkkk..",
            "............",
            "............"
        )
        "eye_of_yragre" -> listOf(
            "............",
            "...kYYYYk...",
            "..kYwwwwYk..",
            ".kYwrrprwYk.",
            "kYwrrpkprwYk",
            "kYwrpkokprYk",
            "kYwrrpkprwYk",
            ".kYwrrprwYk.",
            "..kYwwwwYk..",
            "...kYYYYk...",
            "....kppk....",
            ".....kk....."
        )
        "forbidden_cthulu" -> listOf(
            "..kG.kk.Gk..",
            ".kggkGGkggk.",
            ".kGgrkkrgGk.",
            "..kGGccGGk..",
            "..kGggggGk..",
            ".kGgkggkgGk.",
            ".kggkGGkggk.",
            "kGg.kGgk.gGk",
            "kG..k..k..Gk",
            "k...k..k...k",
            "............",
            "............"
        )
        "tp_orb" -> listOf(
            "............",
            "....kkkk....",
            "..kkwwwwkk..",
            ".kwccrrccwk.",
            ".kcrrwwrrck.",
            ".kcrwwwwrck.",
            ".kcrwwwwrck.",
            ".kcrrwwrrck.",
            ".kwccrrccwk.",
            "..kkwwwwkk..",
            "....kkkk....",
            "............"
        )
        "ally_spawner" -> listOf(
            ".....kk.....",
            "....kyyk....",
            "...kywwyk...",
            ".kkkywwykkk.",
            "kyywggggwyyk",
            ".kkwggggwkk.",
            "..kyywwyyk..",
            "..kYkkkkYk..",
            ".kYk.kk.kYk.",
            ".kk..kk..kk.",
            "............",
            "............"
        )
        "miku_mic" -> listOf(
            "......kkkk..",
            ".....kcccck.",
            "....kcwwwwck",
            "....kcsSSsck",
            "....kcsSSsck",
            ".....kSSSSk.",
            "....kkSSkk..",
            "...kSSSk....",
            "..kSssk.....",
            ".kSSsk......",
            ".khhk.......",
            "..kk........"
        )
        "miku_headset" -> listOf(
            "...kkkkkk...",
            "..kSSSSSSk..",
            ".kSk....kSk.",
            ".kSk....kSk.",
            "kcck....kcck",
            "khck....kchk",
            "kcck....kcck",
            ".kkk....kkk.",
            "...k....k...",
            "...kc...k...",
            "....khhk....",
            ".....kk....."
        )
        "miku_cloak" -> listOf(
            "..kkkkkkkk..",
            ".kbwwwwwwbk.",
            ".kBBccccBBk.",
            "kBbbbbbbbbBk",
            "kBBbBwwBbBBk",
            "kBBbBbbBbBBk",
            "kBbbBbbBbbBk",
            "kBbbbbbbbbBk",
            "kBbbbBBbbbBk",
            "kBBbB..BbBBk",
            ".kBBk..kBBk.",
            "..kk....kk.."
        )
        "miku_leek" -> listOf(
            "........kkk.",
            ".......kgggk",
            "......kgGGgk",
            ".....kggGgk.",
            "....kegggk..",
            "...keeegk...",
            "..kweewk....",
            ".kwwwwk.....",
            ".kwwk.......",
            ".kkk........",
            "............",
            "............"
        )
        "merchant_beacon" -> listOf(
            "....kkkk....",
            "...kyyyyk...",
            "..kywwwwyk..",
            "..kywccwyk..",
            ".kkyccccykk.",
            ".kkycwwcykk.",
            "..kyccccyk..",
            "..kyYccYyk..",
            "...kYYYYk...",
            "...kddddk...",
            "..kYYYYYYk..",
            "..kkkkkkkk.."
        )
        else -> listOf(
            "...kkkkkk...",
            "..kssssssk..",
            ".ksswwwwssk.",
            ".ksSSSSSSsk.",
            ".kssYYYYssk.",
            ".ksSSSSSSsk.",
            ".kssssssssk.",
            "..kkkkkkkk..",
            "............",
            "............",
            "............",
            "............"
        )
    }

    fun npcMatrix(key: String): List<String> = when (key) {
        "travelling_merchant" -> listOf(
            ".....kkkkkk.....",
            "....kCCCCCCk....",
            "...kCCccccCCk...",
            "..kCCcffffcCCk..",
            "..kCCcfkfkcCCk..",
            "...kCCffffCCk...",
            "..kdyYYYYYYydk..",
            ".kddYccccccYddk.",
            ".kdDYcYYYYcYDdk.",
            ".kDDkCCCCCCkDDk.",
            "..kk.kCCCCk.kk..",
            ".....kCkkCk.....",
            ".....kD..Dk.....",
            "....kdd..ddk....",
            "....kkk..kkk....",
            "................"
        )
        else -> listOf( // permanent merchant
            ".....kkkkkk.....",
            "....kYYYYYYk....",
            "...kYYyyyyYYk...",
            "...kYyffffyYk...",
            "...kYyfkfkyYk...",
            "....kffffffk....",
            "...kRRRRRRRRk...",
            "..kRRryyyyrrRk..",
            ".kRRryYYYYyrRRk.",
            ".kwkRrrrrrrRkwk.",
            "..k.kRRRRRRk.k..",
            "....kRRkkRRk....",
            "....kDD..DDk....",
            "...kddd..dddk...",
            "....kkk..kkk....",
            "................"
        )
    }
}
