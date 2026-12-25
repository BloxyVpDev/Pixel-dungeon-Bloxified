package com.example.game.data

import com.example.game.model.ItemCategory
import com.example.game.model.ItemInstance
import kotlin.random.Random

/**
 * Dedicated catalog for the 7 unique Boss-Exclusive Armors.
 * Every dungeon boss drops 2 randomized armors from this pool;
 * bosses on Floor 20+ also drop a randomized scythe alongside them.
 * Kept separate from GameCatalogs.ARMORS to preserve base catalog size invariants.
 */
object BossGearCatalog {

    const val ID_OOZE_CARAPACE = "boss_ooze_carapace"
    const val ID_TENGU_SHROUD = "boss_tengu_shroud"
    const val ID_SCRAP_EXOSUIT = "boss_scrap_exosuit"
    const val ID_DWARVEN_AEGIS = "boss_dwarven_aegis"
    const val ID_ABYSSAL_CHITIN = "boss_abyssal_chitin"
    const val ID_CELESTIAL_REGALIA = "boss_celestial_regalia"
    const val ID_VOID_SOVEREIGN = "boss_void_sovereign"

    val ALL_BOSS_ARMOR_IDS: List<String> = listOf(
        ID_OOZE_CARAPACE,
        ID_TENGU_SHROUD,
        ID_SCRAP_EXOSUIT,
        ID_DWARVEN_AEGIS,
        ID_ABYSSAL_CHITIN,
        ID_CELESTIAL_REGALIA,
        ID_VOID_SOVEREIGN
    )

    fun isBossArmor(defId: String): Boolean = defId in ALL_BOSS_ARMOR_IDS

    fun createBossArmor(defId: String, level: Int = 1, identified: Boolean = true): ItemInstance = when (defId) {
        ID_OOZE_CARAPACE -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_OOZE_CARAPACE,
            name = "Goo Carapace",
            category = ItemCategory.ARMOR,
            tier = 4,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 130,
            maxDurability = 130,
            price = 340,
            isLimited = true,
            desc = "Boss Armor. Emerald gelatinous shell threaded with glowing acid veins and spiked ribs."
        )
        ID_TENGU_SHROUD -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_TENGU_SHROUD,
            name = "Tengu Shadow Shroud",
            category = ItemCategory.ARMOR,
            tier = 4,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 125,
            maxDurability = 125,
            price = 360,
            isLimited = true,
            desc = "Boss Armor. Crimson-and-obsidian shinobi mantle bound with a golden sash and razor pauldrons."
        )
        ID_SCRAP_EXOSUIT -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_SCRAP_EXOSUIT,
            name = "DM-300 Exosuit",
            category = ItemCategory.ARMOR,
            tier = 5,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 155,
            maxDurability = 155,
            price = 440,
            isLimited = true,
            desc = "Boss Armor. Riveted bronze automaton chassis with amber hazard stripes and heavy steam shoulders."
        )
        ID_DWARVEN_AEGIS -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_DWARVEN_AEGIS,
            name = "Dwarven King Aegis",
            category = ItemCategory.ARMOR,
            tier = 5,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 150,
            maxDurability = 150,
            price = 460,
            isLimited = true,
            desc = "Boss Armor. Royal sapphire & hammered gold crowned plate bearing a blazing ruby crest."
        )
        ID_ABYSSAL_CHITIN -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_ABYSSAL_CHITIN,
            name = "Abyssal Chitin",
            category = ItemCategory.ARMOR,
            tier = 6,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 165,
            maxDurability = 165,
            price = 520,
            isLimited = true,
            desc = "Boss Armor. Volcanic obsidian plates split by glowing magma fissures forged deep below."
        )
        ID_CELESTIAL_REGALIA -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_CELESTIAL_REGALIA,
            name = "Celestial Regalia",
            category = ItemCategory.ARMOR,
            tier = 6,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 160,
            maxDurability = 160,
            price = 560,
            isLimited = true,
            desc = "Boss Armor. Pearl-white and sky-gold seraph cuirass crowned with luminous star-wing pauldrons."
        )
        ID_VOID_SOVEREIGN -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_VOID_SOVEREIGN,
            name = "Void Sovereign Plate",
            category = ItemCategory.ARMOR,
            tier = 6,
            level = level,
            identified = identified,
            curseKnown = identified,
            durability = 170,
            maxDurability = 170,
            price = 620,
            isLimited = true,
            desc = "Boss Armor. Cosmic indigo & violet battleplate humming around a glowing cyan rift core."
        )
        else -> createBossArmor(ID_OOZE_CARAPACE, level, identified)
    }

    /** Returns 2 distinct randomized Boss Armors scaled slightly with dungeon depth. */
    fun randomTwoBossArmors(depth: Int, rng: Random): List<ItemInstance> {
        val shuffled = ALL_BOSS_ARMOR_IDS.shuffled(rng).take(2)
        val bonusLvl = (depth / 10).coerceIn(1, 3)
        return shuffled.map { createBossArmor(it, level = bonusLvl, identified = true) }
    }
}
