package com.example.game.data

import com.example.game.model.ItemCategory
import com.example.game.model.ItemInstance
import kotlin.random.Random

/**
 * Dedicated catalog for the 7 pixel-art Scythes (matching the 7 user reference designs)
 * and Doomed's all-black 1900s Plague Doctor coat.
 * Kept separate from GameCatalogs.MELEE_WEAPONS / ARMORS to preserve base catalog size invariants.
 */
object ScytheCatalog {

    const val ID_HARVEST = "scythe_harvest"
    const val ID_CRIMSON = "scythe_crimson"
    const val ID_FROST = "scythe_frost"
    const val ID_TEMPEST = "scythe_tempest"
    const val ID_ASHEN = "scythe_ashen"
    const val ID_ULAST = "ulast_scythe"
    const val ID_VIOLET = "violet_scythe"
    const val ID_SOLARIS = "scythe_solaris"
    const val ID_VENOM = "scythe_venom"
    const val ID_SERAPHIM = "scythe_seraphim"
    const val ID_BLOODMOON = "scythe_bloodmoon"
    const val ID_CHRONO = "scythe_chrono"

    val ALL_SCYTHE_IDS: List<String> = listOf(
        ID_HARVEST,
        ID_CRIMSON,
        ID_FROST,
        ID_TEMPEST,
        ID_ASHEN,
        ID_ULAST,
        ID_VIOLET,
        ID_SOLARIS,
        ID_VENOM,
        ID_SERAPHIM,
        ID_BLOODMOON,
        ID_CHRONO
    )

    /** Scythes allowed in normal random dungeon drops (Ulast is F16 merchant ONLY; Violet is DM-300 ONLY). */
    val LOOTABLE_SCYTHE_IDS: List<String> = listOf(
        ID_CRIMSON,
        ID_FROST,
        ID_TEMPEST,
        ID_ASHEN,
        ID_SOLARIS,
        ID_VENOM,
        ID_SERAPHIM,
        ID_BLOODMOON,
        ID_CHRONO
    )

    fun isScythe(defId: String): Boolean =
        defId in ALL_SCYTHE_IDS || defId.contains("scythe")

    fun swingColorFor(defId: String): Long = when (defId) {
        ID_HARVEST -> 0xFFECEFF1
        ID_CRIMSON -> 0xFFFF1744
        ID_FROST -> 0xFF26C6DA
        ID_TEMPEST -> 0xFF00E5FF
        ID_ASHEN -> 0xFF90A4AE
        ID_ULAST -> 0xFFEA00FF
        ID_VIOLET -> 0xFFB347FF
        ID_SOLARIS -> 0xFFFFD54F
        ID_VENOM -> 0xFF76FF03
        ID_SERAPHIM -> 0xFF81D4FA
        ID_BLOODMOON -> 0xFFFF1744
        ID_CHRONO -> 0xFF40C4FF
        "miku_twin_scythe" -> 0xFF00F0FF
        "void_sovereign_scythe" -> 0xFFAB47BC
        else -> 0xFFFF1744
    }

    fun createScythe(defId: String, level: Int = 0, identified: Boolean = true): ItemInstance = when (defId) {
        ID_HARVEST -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_HARVEST,
            name = "Harvest Scythe",
            category = ItemCategory.WEAPON,
            tier = 1,
            level = level,
            identified = identified,
            baseMin = 3,
            baseMax = 10,
            reach = 2,
            accMod = 1.1f,
            price = 80,
            desc = "Doomed's bent-wood iron reaper. Effect: Reap Harvest — restores +4 HP on every kill and bleeds foes."
        )
        ID_CRIMSON -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_CRIMSON,
            name = "Crimson Reaper",
            category = ItemCategory.WEAPON,
            tier = 3,
            level = level,
            identified = identified,
            baseMin = 5,
            baseMax = 16,
            reach = 2,
            accMod = 1.15f,
            price = 190,
            desc = "Dark iron blade with ruby pommel. Effect: Blood Siphon — drains 25% of damage dealt as HP and inflicts Bleeding."
        )
        ID_FROST -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_FROST,
            name = "Soulfrost Scythe",
            category = ItemCategory.WEAPON,
            tier = 3,
            level = level,
            identified = identified,
            baseMin = 5,
            baseMax = 15,
            reach = 2,
            accMod = 1.18f,
            price = 210,
            desc = "Bone-hafted glacial reaper. Effect: Chilling Harvest — chills foes (25% chance to freeze) with bonus frost damage."
        )
        ID_TEMPEST -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_TEMPEST,
            name = "Tempest Scythe",
            category = ItemCategory.WEAPON,
            tier = 4,
            level = level,
            identified = identified,
            baseMin = 7,
            baseMax = 20,
            reach = 2,
            accMod = 1.2f,
            price = 260,
            desc = "Crackling azure flame scythe. Effect: Storm Arc — arcs lightning to nearby foes (stronger in water!)."
        )
        ID_ASHEN -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_ASHEN,
            name = "Ashen Scythe",
            category = ItemCategory.WEAPON,
            tier = 4,
            level = level,
            identified = identified,
            baseMin = 7,
            baseMax = 21,
            reach = 2,
            accMod = 1.22f,
            surpriseBonus = 0.6f,
            price = 275,
            desc = "Sleek obsidian-black curved reaper. Effect: Phantom Cleave — sweeps adjacent enemies and deals +60% surprise damage."
        )
        ID_ULAST -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_ULAST,
            name = "Ulast Scythe",
            category = ItemCategory.WEAPON,
            tier = 5,
            level = level,
            identified = true,
            baseMin = 10,
            baseMax = 28,
            reach = 2,
            accMod = 1.3f,
            price = 500,
            isLimited = true,
            desc = "Exclusive Floor 16 Merchant weapon (500g)! Serrated magenta-rune blade. Effect: Void Rend — ignores armor, cleaves adjacent foes, and inflicts Hex + Bleeding."
        )
        ID_VIOLET -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_VIOLET,
            name = "Violet Scythe",
            category = ItemCategory.WEAPON,
            tier = 6,
            level = level,
            identified = true,
            baseMin = 13,
            baseMax = 34,
            reach = 2,
            accMod = 1.35f,
            surpriseBonus = 0.5f,
            price = 850,
            isLimited = true,
            desc = "Dropped ONLY by the Scrap Metal Boss (DM-300)! Bone-wrapped lightning reaper. Effect: Scrap Overload — unleashes violet lightning across nearby foes, stuns (Paralyzed), and shatters armor."
        )
        ID_SOLARIS -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_SOLARIS,
            name = "Solaris Scythe",
            category = ItemCategory.WEAPON,
            tier = 5,
            level = level,
            identified = identified,
            baseMin = 9,
            baseMax = 25,
            reach = 2,
            accMod = 1.25f,
            price = 420,
            desc = "Radiant gold sunburst reaper on a silk-wrapped marble shaft. Effect: Solar Flare — ignites foes (Burning) and scorches nearby enemies."
        )
        ID_VENOM -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_VENOM,
            name = "Abyssal Venom Scythe",
            category = ItemCategory.WEAPON,
            tier = 4,
            level = level,
            identified = identified,
            baseMin = 6,
            baseMax = 18,
            reach = 2,
            accMod = 1.2f,
            price = 310,
            desc = "Serpent-bone reaper with dripping acid barbs and fang collar. Effect: Venomous Blight — inflicts Poison, Ooze, and Vulnerable."
        )
        ID_SERAPHIM -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_SERAPHIM,
            name = "Seraphim Scythe",
            category = ItemCategory.WEAPON,
            tier = 5,
            level = level,
            identified = identified,
            baseMin = 9,
            baseMax = 26,
            reach = 2,
            accMod = 1.28f,
            price = 440,
            desc = "Angel-wing crested celestial reaper etched with gold filigree. Effect: Divine Judgment — smites undead/dark foes, heals +3 HP, and purges Hex."
        )
        ID_BLOODMOON -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_BLOODMOON,
            name = "Bloodmoon Scythe",
            category = ItemCategory.WEAPON,
            tier = 6,
            level = level,
            identified = identified,
            baseMin = 12,
            baseMax = 32,
            reach = 2,
            accMod = 1.3f,
            surpriseBonus = 0.55f,
            price = 620,
            desc = "Gothic serrated eclipse reaper wrapped in scarlet bandages. Effect: Lunar Harvest — drains 30% HP, inflicts Bleeding & Terror, and cleaves adjacent foes."
        )
        ID_CHRONO -> ItemInstance(
            id = GameCatalogs.newId(),
            defId = ID_CHRONO,
            name = "Chrono Astral Scythe",
            category = ItemCategory.WEAPON,
            tier = 6,
            level = level,
            identified = identified,
            baseMin = 11,
            baseMax = 30,
            reach = 2,
            accMod = 1.32f,
            price = 640,
            desc = "Clockwork astrolabe reaper forged from cosmic nebula and starlight. Effect: Time Fracture — chills/freezes time, grants Haste, and echoes astral damage."
        )
        else -> createScythe(ID_HARVEST, level, identified)
    }

    fun randomLootScythe(depth: Int, rng: Random): ItemInstance {
        val pool = when {
            depth < 8 -> listOf(ID_CRIMSON, ID_FROST, ID_VENOM)
            depth < 14 -> listOf(ID_CRIMSON, ID_FROST, ID_TEMPEST, ID_ASHEN, ID_VENOM, ID_SOLARIS, ID_SERAPHIM)
            else -> LOOTABLE_SCYTHE_IDS
        }
        val id = pool[rng.nextInt(pool.size)]
        val lvl = if (rng.nextFloat() < 0.35f) 1 else 0
        return createScythe(id, level = lvl, identified = true)
    }

    fun createPlagueCoat(): ItemInstance = ItemInstance(
        id = GameCatalogs.newId(),
        defId = "plague_coat",
        name = "Plague Doctor Coat",
        category = ItemCategory.ARMOR,
        tier = 2,
        level = 1,
        identified = true,
        price = 160,
        desc = "Heavy all-black 1900s waxed leather trench coat & buckled harness worn by Doomed."
    )
}
