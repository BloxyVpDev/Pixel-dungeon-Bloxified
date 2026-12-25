package com.example.ui.sprites

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.game.data.MikuCatalog
import com.example.game.model.*

object SpriteCache {
    private val tileCache = mutableMapOf<String, ImageBitmap>()
    private val heroCache = mutableMapOf<HeroClass, ImageBitmap>()
    private val heroSilhouetteCache = mutableMapOf<Pair<HeroClass, Boolean>, ImageBitmap>()
    private val mobCache = mutableMapOf<MobKind, ImageBitmap>()
    private val itemCache = mutableMapOf<String, ImageBitmap>()

    private fun compile(matrix: List<String>, enhanceBevel: Boolean = false, colorMapper: (Char) -> Int): ImageBitmap {
        val h = matrix.size
        val w = matrix.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) {
            val row = matrix[y]
            for (x in 0 until w) {
                val c = if (x < row.length) row[x] else '.'
                var col = colorMapper(c)
                if (enhanceBevel && col != 0 && c != 'k' && c != '.') {
                    val upEmpty = y == 0 || (x >= matrix[y - 1].length || matrix[y - 1][x] == '.' || matrix[y - 1][x] == 'k')
                    val downEmpty = y == h - 1 || (x >= matrix[y + 1].length || matrix[y + 1][x] == '.' || matrix[y + 1][x] == 'k')
                    val grad = ((h / 2 - y) * 3).coerceIn(-12, 16)
                    val rim = when {
                        upEmpty -> 14
                        downEmpty -> -16
                        else -> 0
                    }
                    col = shiftBrightness(col, grad + rim)
                }
                bmp.setPixel(x, y, col)
            }
        }
        return bmp.asImageBitmap()
    }

    private fun shiftBrightness(color: Int, delta: Int): Int {
        val a = (color ushr 24) and 0xFF
        if (a == 0) return 0
        val r = (((color shr 16) and 0xFF) + delta).coerceIn(0, 255)
        val g = (((color shr 8) and 0xFF) + delta).coerceIn(0, 255)
        val b = ((color and 0xFF) + delta).coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun tile(region: Region, tile: Tile, variant: Int = 0, isWallFront: Boolean = true): ImageBitmap {
        val v = variant and 3
        val key = "hd_${region.name}_${tile.name}_${v}_${if (isWallFront) 1 else 0}"
        return tileCache.getOrPut(key) {
            ProceduralTileArt.buildTile(region, tile, v, isWallFront).asImageBitmap()
        }
    }

    fun overlayProp(kind: String): ImageBitmap {
        val key = "hd_prop_$kind"
        return tileCache.getOrPut(key) {
            ProceduralTileArt.buildProp(kind).asImageBitmap()
        }
    }

    fun hero(heroClass: HeroClass): ImageBitmap = heroCache.getOrPut(heroClass) {
        HeroSpriteArt.buildHero(heroClass).asImageBitmap()
    }

    fun heroSilhouette(heroClass: HeroClass, light: Boolean): ImageBitmap =
        heroSilhouetteCache.getOrPut(heroClass to light) {
            val col = if (light) 0xFFCACACA.toInt() else 0xFF424242.toInt()
            HeroSpriteArt.buildSilhouette(heroClass, col).asImageBitmap()
        }

    fun mob(kind: MobKind): ImageBitmap = mobCache.getOrPut(kind) {
        compile(PixelArtEntities.mobMatrix(kind), enhanceBevel = true) { PixelArtEntities.colorForChar(it) }
    }

    fun npc(kind: String): ImageBitmap = npcFrame(kind, 0)

    fun npcFrame(kind: String, frame: Int): ImageBitmap {
        val f = frame.mod(TraderSpriteArt.FRAME_COUNT)
        return tileCache.getOrPut("npc2_${kind}_$f") {
            TraderSpriteArt.buildFrame(kind, f).asImageBitmap()
        }
    }

    fun bagIcon(tab: BagTab): ImageBitmap {
        val key = "hd_bag_logo_${tab.name}"
        return itemCache.getOrPut(key) {
            ProceduralGearArt.buildBagIcon(tab).asImageBitmap()
        }
    }

    fun item(item: ItemInstance): ImageBitmap {
        val key = when {
            item.category == ItemCategory.AMULET -> "amulet"
            item.category == ItemCategory.GOLD -> "gold"
            item.category == ItemCategory.KEY -> "key"
            item.category == ItemCategory.FOOD -> when (item.defId) {
                "big_turkey" -> "big_turkey"
                "turkey" -> "turkey"
                "military_mre" -> "military_mre"
                "pie" -> "pie"
                else -> "food"
            }
            item.category == ItemCategory.WATERSKIN -> "waterskin"
            item.category == ItemCategory.POTION && item.defId.startsWith("miku_pot_") -> item.defId
            item.category == ItemCategory.POTION -> "potion_${item.potionKind?.name ?: "x"}"
            item.category == ItemCategory.SEED && item.defId.startsWith("miku_seed_") -> item.defId
            item.category == ItemCategory.SEED -> "seed_${item.seedKind?.name ?: "x"}"
            item.category == ItemCategory.SCROLL && item.defId.startsWith("miku_scroll_") -> item.defId
            item.category == ItemCategory.SCROLL -> "scroll_${item.scrollKind?.name ?: "x"}"
            item.category == ItemCategory.WAND -> "wand_${item.wandKind?.name ?: "x"}"
            item.category == ItemCategory.ARMOR -> "armor_${item.defId}"
            item.category == ItemCategory.WEAPON -> "weapon_${item.defId}"
            item.category == ItemCategory.RING -> "ring_${item.ringKind?.name ?: "x"}"
            item.category == ItemCategory.BAG -> "bag_${item.bagKind?.name ?: "MAIN"}"
            item.artifactKind == ArtifactKind.DEAD_ROSE -> "dead_rose"
            item.artifactKind == ArtifactKind.GOD_CROSS -> "god_cross"
            item.artifactKind == ArtifactKind.CHALICE_OF_BLOOD -> "chalice"
            item.artifactKind == ArtifactKind.HORN_OF_PLENTY -> "horn"
            item.artifactKind == ArtifactKind.SANDALS_OF_NATURE -> "sandals"
            item.artifactKind == ArtifactKind.TALISMAN -> "talisman"
            item.artifactKind == ArtifactKind.CLOAK_OF_SHADOWS -> "cloak"
            item.artifactKind == ArtifactKind.HOLY_TOME -> "tome"
            item.artifactKind == ArtifactKind.SPIRIT_BOW -> "bow"
            item.artifactKind == ArtifactKind.MAGE_STAFF -> "staff"
            item.artifactKind == ArtifactKind.EYE_OF_YRAGRE -> "eye_of_yragre"
            item.artifactKind == ArtifactKind.FORBIDDEN_CTHULU -> "forbidden_cthulu"
            item.defId == "miku_headset" -> "miku_headset"
            item.defId == "baller_red_ball" -> "baller_ball"
            item.defId == "tp_boss_world" -> "tp_boss_world"
            item.defId == "tp_enemy_world" -> "tp_enemy_world"
            item.defId == "tp_farm_world" -> "tp_farm_world"
            item.defId == "ally_spawner" -> "ally_spawner"
            item.defId == "merchant_beacon" -> "merchant_beacon"
            else -> item.defId
        }
        return itemCache.getOrPut("hd5_$key") {
            ProceduralGearArt.tryBuildScythe(item.defId)?.let { return@getOrPut it.asImageBitmap() }
            if (item.category == ItemCategory.WEAPON) {
                ProceduralGearArt.tryBuildWeapon(item.defId)?.let { return@getOrPut it.asImageBitmap() }
            }
            if (item.category == ItemCategory.ARMOR) {
                ProceduralGearArt.tryBuildArmor(item.defId)?.let { return@getOrPut it.asImageBitmap() }
            }
            if (item.defId == "repair_tool") {
                return@getOrPut ProceduralGearArt.buildRepairTool().asImageBitmap()
            }
            ExpansionItemArt.tryBuild(item)?.let { return@getOrPut it.asImageBitmap() }
            ProceduralItemArt.tryBuildItem(key, item)?.let { return@getOrPut it.asImageBitmap() }
            val baseKey = when {
                key.startsWith("potion_") || key.startsWith("miku_pot_") -> "potion"
                key.startsWith("seed_") || key.startsWith("miku_seed_") -> "seed"
                key.startsWith("scroll_") || key.startsWith("miku_scroll_") -> "scroll"
                key.startsWith("wand_") -> "wand"
                key.startsWith("armor_") -> "armor"
                key.startsWith("ring_") -> "ring"
                key.startsWith("bag_") -> "bag"
                key.startsWith("tp_") -> "tp_orb"
                item.defId == "miku_microphone" -> "miku_mic"
                item.defId == "miku_leek_katana" -> "miku_leek"
                item.defId == "miku_prism_guitar" || item.defId == "miku_synth_keyblade" -> "weapon"
                item.defId == "miku_twin_scythe" || item.defId == "void_sovereign_scythe" -> "scythe"
                item.defId == "miku_echo_lance" -> "spear"
                item.defId == "miku_starlight_baton" -> "staff"
                item.defId == "miku_kaito_cloak" -> "miku_cloak"
                item.defId == "noob_head" -> "noob_head"
                item.defId == "silent_dagger" -> "silent_dagger"
                item.defId.contains("scythe") -> "scythe"
                item.defId.contains("hammer") || item.defId.contains("mace") -> "hammer"
                item.defId.contains("bloodblade") -> "bloodblade"
                item.defId.contains("dagger") || item.defId.contains("dirk") || item.defId.contains("sai") || item.defId.contains("knife") -> "dagger"
                item.defId.contains("axe") -> "axe"
                item.defId.contains("spear") || item.defId.contains("glaive") || item.defId.contains("javelin") || item.defId.contains("trident") -> "spear"
                item.defId.contains("shield") -> "shield"
                item.defId.contains("staff") -> "staff"
                item.category == ItemCategory.WEAPON -> "weapon"
                else -> key
            }
            val matrix = PixelArtEntities.itemMatrix(baseKey)
            compile(matrix, enhanceBevel = true) { c ->
                when {
                    key.startsWith("wand_") && (c == 'c' || c == 'C') -> {
                        val hex = item.wandKind?.colorHex?.toInt() ?: 0xFF53A8FF.toInt()
                        if (c == 'c') hex else darkenHex(hex, 55)
                    }
                    key.startsWith("potion_") && (c == 'r' || c == 'R') -> {
                        val hex = item.potionKind?.colorHex?.toInt() ?: 0xFFE53935.toInt()
                        if (c == 'r') hex else darkenHex(hex, 50)
                    }
                    key.startsWith("seed_") && (c == 'r' || c == 'R') -> {
                        val hex = item.seedKind?.colorHex?.toInt() ?: 0xFF47B354.toInt()
                        if (c == 'r') hex else darkenHex(hex, 50)
                    }
                    key == "seed_S15_SILVIA_SEED" && c == 'w' -> 0xFFFFEA00.toInt()
                    key == "seed_UNOBTAINABLE_URAS" && c == 'w' -> 0xFFE0FFFF.toInt()
                    key.startsWith("miku_pot_") && (c == 'r' || c == 'R') -> {
                        val hex = MikuCatalog.POTION_COLORS[key] ?: 0xFF00E5FF.toInt()
                        if (c == 'r') hex else darkenHex(hex, 50)
                    }
                    key.startsWith("miku_pot_") && c == 'w' -> 0xFFE0FFFF.toInt()
                    key.startsWith("miku_seed_") && (c == 'r' || c == 'R') -> {
                        val hex = MikuCatalog.SEED_COLORS[key] ?: 0xFF4CE0E8.toInt()
                        if (c == 'r') hex else darkenHex(hex, 50)
                    }
                    key.startsWith("miku_seed_") && c == 'w' -> 0xFFE0FFFF.toInt()
                    key.startsWith("miku_scroll_") && c == 'r' -> {
                        MikuCatalog.SCROLL_COLORS[key] ?: 0xFF4CE0E8.toInt()
                    }
                    key == "miku_scroll_mega_upgrade" && c == 'n' -> 0xFFD9FFFF.toInt()
                    key == "miku_scroll_all_enchant" && c == 'n' -> 0xFFFFF8CC.toInt()
                    key == "scroll_DEATH" && c == 'r' -> 0xFF7B1FA2.toInt()
                    key == "scroll_UPGRADE" && c == 'r' -> 0xFF29B6F6.toInt()
                    key == "scroll_ENCHANT" && c == 'r' -> 0xFFFFD04F.toInt()
                    key == "scroll_IDENTIFY" && c == 'r' -> 0xFF26C6DA.toInt()
                    key == "scroll_REMOVE_CURSE" && c == 'r' -> 0xFFCFD8DC.toInt()
                    key == "scroll_MAGIC_MAPPING" && c == 'r' -> 0xFF66BB6A.toInt()
                    key == "scroll_REBIRTH" && c == 'r' -> 0xFFFFEB3B.toInt()
                    key == "bloodblade" && (c == 's' || c == 'S' || c == 'w') -> {
                        when (c) {
                            'w' -> 0xFFFF8A80.toInt()
                            's' -> 0xFFD93B3B.toInt()
                            else -> 0xFF8C1E24.toInt()
                        }
                    }
                    item.category == ItemCategory.WEAPON && item.defId != "noob_head" && item.defId != "silent_dagger" && key != "bloodblade" && (c == 's' || c == 'S') -> {
                        val tint = when (item.tier) {
                            1 -> 0xFFA2ABB8.toInt() // iron
                            2 -> 0xFFB8C4D4.toInt() // forged steel
                            3 -> 0xFF90D5E8.toInt() // fine silver-cyan
                            4 -> 0xFF78A4F0.toInt() // runic blue steel
                            5 -> 0xFFFFD166.toInt() // masterwork gold-steel
                            else -> 0xFFE05263.toInt() // mythic floor 16+ crimson
                        }
                        if (c == 's') tint else darkenHex(tint, 52)
                    }
                    key == "armor_noob" && (c == 's' || c == 'S') -> {
                        val tint = 0xFF3E7FE0.toInt() // Roblox Noob bright blue torso
                        if (c == 's') tint else darkenHex(tint, 48)
                    }
                    key == "tp_boss_world" && (c == 'r' || c == 'c') -> if (c == 'r') 0xFFFF1744.toInt() else 0xFFFFD04F.toInt()
                    key == "tp_enemy_world" && (c == 'r' || c == 'c') -> if (c == 'r') 0xFFAB47BC.toInt() else 0xFFFF6D00.toInt()
                    key == "tp_farm_world" && (c == 'r' || c == 'c') -> if (c == 'r') 0xFF47B354.toInt() else 0xFFFFEA00.toInt()
                    key == "void_scythe" && (c == 's' || c == 'S' || c == 'w') -> when (c) {
                        'w' -> 0xFFEA80FC.toInt()
                        's' -> 0xFF7B1FA2.toInt()
                        else -> 0xFF311B92.toInt()
                    }
                    key == "miku_scythe" && (c == 's' || c == 'S' || c == 'w') -> when (c) {
                        'w' -> 0xFFE0FFFF.toInt()
                        's' -> 0xFF00E5FF.toInt()
                        else -> 0xFF006064.toInt()
                    }
                    key == "miku_guitar" && (c == 's' || c == 'S' || c == 'w') -> when (c) {
                        'w' -> 0xFFFF80AB.toInt()
                        's' -> 0xFF4CE0E8.toInt()
                        else -> 0xFF214A91.toInt()
                    }
                    key == "miku_keyblade" && (c == 's' || c == 'S' || c == 'w') -> when (c) {
                        'w' -> 0xFFFFFF8D.toInt()
                        's' -> 0xFFFF4081.toInt()
                        else -> 0xFF4A148C.toInt()
                    }
                    key == "miku_lance" && (c == 's' || c == 'S' || c == 'w') -> when (c) {
                        'w' -> 0xFFFFFFFF.toInt()
                        's' -> 0xFF18FFFF.toInt()
                        else -> 0xFF00838F.toInt()
                    }
                    key == "miku_baton" && (c == 's' || c == 'S' || c == 'c') -> when (c) {
                        'c' -> 0xFFFFEA00.toInt()
                        's' -> 0xFF80DEEA.toInt()
                        else -> 0xFF006064.toInt()
                    }
                    key == "armor_titan" && (c == 's' || c == 'S') -> if (c == 's') 0xFFFFC400.toInt() else 0xFF8C1E24.toInt()
                    key == "armor_miku_idol" && (c == 's' || c == 'S') -> if (c == 's') 0xFF00E5FF.toInt() else 0xFF102027.toInt()
                    key == "armor_miku_rin" && (c == 's' || c == 'S') -> if (c == 's') 0xFFFFD54F.toInt() else 0xFFF57F17.toInt()
                    key == "armor_miku_luka" && (c == 's' || c == 'S') -> if (c == 's') 0xFFF48FB1.toInt() else 0xFF880E4F.toInt()
                    key == "armor_miku_diva" && (c == 's' || c == 'S') -> if (c == 's') 0xFFEA80FC.toInt() else 0xFF006064.toInt()
                    key.startsWith("armor_") && (c == 's' || c == 'S') -> {
                        val tint = when (item.tier) {
                            1 -> 0xFF9E9282.toInt() // cloth
                            2 -> 0xFF8C5B35.toInt() // leather
                            3 -> 0xFF9BA4B5.toInt() // mail
                            4 -> 0xFFB88846.toInt() // scale
                            5 -> 0xFFCBD4E6.toInt() // plate
                            else -> 0xFF8E6FC7.toInt() // mythic t6
                        }
                        if (c == 's') tint else darkenHex(tint, 48)
                    }
                    key == "ring_BALLER" && c == 'c' -> 0xFFE53935.toInt()
                    key.startsWith("ring_") && c == 'c' -> {
                        val colors = listOf(0xFFE53935, 0xFFFFB300, 0xFF42A5F5, 0xFF66BB6A, 0xFFAB47BC, 0xFF26C6DA, 0xFFEC407A, 0xFFFF7043)
                        colors[(item.ringKind?.ordinal ?: 0) % colors.size].toInt()
                    }
                    else -> PixelArtEntities.colorForChar(c)
                }
            }
        }
    }

    private fun darkenHex(color: Int, amt: Int): Int {
        val r = (((color shr 16) and 0xFF) - amt).coerceIn(0, 255)
        val g = (((color shr 8) and 0xFF) - amt).coerceIn(0, 255)
        val b = ((color and 0xFF) - amt).coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }
}
