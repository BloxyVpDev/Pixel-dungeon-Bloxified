package com.example.game.data

import com.example.game.model.*
import kotlin.random.Random

data class WeaponTemplate(
    val defId: String,
    val name: String,
    val tier: Int,
    val minDmg: Int,
    val maxDmg: Int,
    val accMod: Float = 1f,
    val delayMod: Float = 1f,
    val reach: Int = 1,
    val defBonus: Int = 0,
    val drBonus: Int = 0,
    val surpriseBonus: Float = 0f,
    val desc: String
)

data class ArmorTemplate(
    val defId: String,
    val name: String,
    val tier: Int,
    val desc: String
)

object GameCatalogs {
    private var nextId = 1000L
    fun newId(): Long = ++nextId
    fun syncMinId(min: Long) { if (min >= nextId) nextId = min + 1 }

    // 23 unique melee weapons (including deadly Floor 16+ mythic weapons)
    val MELEE_WEAPONS: List<WeaponTemplate> = listOf(
        // Tier 1 (Starters)
        WeaponTemplate("worn_shortsword", "Worn Shortsword", 1, 1, 10, desc = "A trusty iron blade passed down by warriors."),
        WeaponTemplate("dagger", "Dagger", 1, 1, 8, surpriseBonus = 0.75f, desc = "Light blade dealing +75% damage on surprise attacks."),
        WeaponTemplate("gloves", "Studded Gloves", 1, 1, 5, delayMod = 0.5f, desc = "Strikes twice as fast as ordinary weapons."),
        WeaponTemplate("rapier", "Rapier", 1, 1, 8, defBonus = 1, desc = "Agile thrusting sword granting +1 Defense."),
        WeaponTemplate("cudgel", "Cudgel", 1, 1, 8, accMod = 1.4f, desc = "Balanced wooden club with +40% accuracy."),
        // Tier 2
        WeaponTemplate("shortsword", "Shortsword", 2, 2, 15, desc = "Well-forged steel blade suited for early depths."),
        WeaponTemplate("hand_axe", "Hand Axe", 2, 2, 12, accMod = 1.32f, desc = "Reliable axe with +32% accuracy."),
        WeaponTemplate("spear", "Spear", 2, 2, 20, delayMod = 1.5f, reach = 2, desc = "Long reach (2 tiles) but slower swings."),
        WeaponTemplate("dirk", "Dirk", 2, 2, 12, surpriseBonus = 0.67f, desc = "Cruel knife dealing +67% surprise damage."),
        // Tier 3
        WeaponTemplate("sword", "Sword", 3, 3, 20, desc = "Solid knightly blade balancing power and speed."),
        WeaponTemplate("mace", "Mace", 3, 3, 16, accMod = 1.28f, desc = "Crushing weapon with +28% accuracy."),
        WeaponTemplate("scimitar", "Scimitar", 3, 3, 16, delayMod = 0.8f, desc = "Swift curved saber striking 25% faster."),
        WeaponTemplate("whip", "Whip", 3, 3, 14, reach = 3, desc = "Cracks across 3 tiles to strike distant foes."),
        // Tier 4
        WeaponTemplate("longsword", "Longsword", 4, 4, 25, desc = "Deadly broad blade forged for veteran delvers."),
        WeaponTemplate("battle_axe", "Battle Axe", 4, 4, 20, accMod = 1.24f, desc = "Heavy cleaver with +24% accuracy."),
        WeaponTemplate("runic_blade", "Runic Blade", 4, 4, 20, desc = "Channels upgrades with +6 max damage per level."),
        WeaponTemplate("assassins_blade", "Assassin's Blade", 4, 4, 20, surpriseBonus = 0.5f, desc = "Lethal blade dealing +50% surprise damage."),
        // Tier 5 (Endgame)
        WeaponTemplate("greatsword", "Greatsword", 5, 5, 26, desc = "Monumental steel blade capable of slaying giants."),
        WeaponTemplate("war_hammer", "War Hammer", 5, 6, 24, accMod = 1.25f, desc = "Devastating maul with +25% accuracy and crushing might."),
        WeaponTemplate("glaive", "Glaive", 5, 5, 30, delayMod = 1.4f, reach = 2, desc = "Towering polearm with 2-tile reach."),
        WeaponTemplate("greataxe", "Greataxe", 5, 6, 34, desc = "Requires extra Strength, delivers colossal blows."),
        // Floor 16+ Deadly Mythic Weapons
        WeaponTemplate("bloodblade", "Bloodblade", 6, 9, 32, accMod = 1.2f, surpriseBonus = 0.4f, desc = "Deadly Floor 16+ relic blade that hungers for foes."),
        WeaponTemplate("unobtainable_scythe", "Unobtainable Scythe", 6, 11, 35, reach = 2, accMod = 1.25f, desc = "Mythic forbidden scythe found on Floor 16! Reaps souls across 2 tiles.")
    )

    // 16 unique armors across Tiers 1–6
    val ARMORS: List<ArmorTemplate> = listOf(
        ArmorTemplate("cloth", "Cloth Armor", 1, "Lightweight tunic offering minimal protection."),
        ArmorTemplate("padded_vest", "Padded Vest", 1, "Quilted cloth providing light cushioned guard."),
        ArmorTemplate("leather", "Leather Armor", 2, "Supple cured hide balancing mobility and guard."),
        ArmorTemplate("studded_leather", "Studded Leather", 2, "Riveted hide reinforced with iron studs."),
        ArmorTemplate("ranger_coat", "Ranger Coat", 2, "Sturdy forest cloak woven with tough sinew."),
        ArmorTemplate("mail", "Mail Armor", 3, "Interlocking steel rings deflecting sharp strikes."),
        ArmorTemplate("chain_hauberk", "Chain Hauberk", 3, "Heavy linked mail protecting torso and arms."),
        ArmorTemplate("brigandine", "Brigandine", 3, "Steel plates sewn inside crimson leather."),
        ArmorTemplate("scale", "Scale Armor", 4, "Overlapping bronze plates forged for harsh caves."),
        ArmorTemplate("lamellar", "Lamellar Armor", 4, "Laced iron scales built for agile warriors."),
        ArmorTemplate("obsidian_mail", "Obsidian Mail", 4, "Volcanic stone plates resisting fierce blows."),
        ArmorTemplate("plate", "Plate Armor", 5, "Heavy knightly harness shielding against ruin."),
        ArmorTemplate("paladin_plate", "Paladin Plate", 5, "Gleaming consecrated steel blessed for battle."),
        ArmorTemplate("dragonscale", "Dragonscale", 5, "Shining scales forged from subterranean wyrms."),
        ArmorTemplate("dread_plate", "Dread Plate", 6, "Towering abyssal armor found deep in the City."),
        ArmorTemplate("void_mantle", "Void Mantle", 6, "Forbidden shadow-forged plate of immense protection.")
    )

    val BADGE_INFO: Map<String, Pair<String, String>> = mapOf(
        "first_blood" to Pair("First Blood", "Slay your first dungeon monster."),
        "boss_goo" to Pair("Oozebane", "Defeat Goo in the Sewers."),
        "boss_tengu" to Pair("Mask Breaker", "Defeat Tengu in the Prison."),
        "boss_dm300" to Pair("Scrap Metal", "Dismantle DM-300 in the Caves."),
        "boss_king" to Pair("Regicide", "Overthrow the Dwarf King."),
        "boss_yog" to Pair("Godslayer", "Slay Yog-Dzewa and claim the Amulet."),
        "boss_big_baller" to Pair("Castle Breaker", "Defeat Big Baller in the Grand Castle."),
        "boss_big_noob" to Pair("Noob Toppler", "Defeat Big Noob in the Grand Castle."),
        "boss_fusion" to Pair("Titan Slayer", "Vanquish all 3 stages of the Baller-Noob Titan!"),
        "depth_10" to Pair("Prison Delver", "Reach depth 10."),
        "depth_20" to Pair("City Explorer", "Reach depth 20."),
        "rich_500" to Pair("Coin Hoarder", "Amass 500 gold in a single run."),
        "collector" to Pair("Treasure Hunter", "Identify a +3 or higher item."),
        "veteran" to Pair("Seasoned Hero", "Reach hero level 10."),
        "victory" to Pair("Amulet Bearer", "Escape with the Amulet of Yendor!")
    )

    fun starterWeapon(heroClass: HeroClass): ItemInstance = when (heroClass) {
        HeroClass.WARRIOR -> fromWeaponTemplate(MELEE_WEAPONS.first { it.defId == "worn_shortsword" }, identified = true)
        HeroClass.MAGE -> ItemInstance(
            id = newId(), defId = "mage_staff", name = "Mage's Staff",
            category = ItemCategory.WEAPON, tier = 1, level = 0, identified = true,
            baseMin = 1, baseMax = 8, charges = 4, maxCharges = 4,
            artifactKind = ArtifactKind.MAGE_STAFF,
            desc = "Channels Magic Missile bolts at distant foes and strikes in melee."
        )
        HeroClass.ROGUE -> fromWeaponTemplate(MELEE_WEAPONS.first { it.defId == "dagger" }, identified = true)
        HeroClass.HUNTRESS -> fromWeaponTemplate(MELEE_WEAPONS.first { it.defId == "gloves" }, identified = true)
        HeroClass.DUELIST -> fromWeaponTemplate(MELEE_WEAPONS.first { it.defId == "rapier" }, identified = true)
        HeroClass.CLERIC -> fromWeaponTemplate(MELEE_WEAPONS.first { it.defId == "cudgel" }, identified = true)
        HeroClass.BLOXY -> createNoobHead()
        HeroClass.MIKU -> MikuCatalog.createMicrophone()
        HeroClass.DOOMED -> ScytheCatalog.createScythe(ScytheCatalog.ID_HARVEST, level = 1, identified = true)
    }

    fun starterArmor(heroClass: HeroClass): ItemInstance = when (heroClass) {
        HeroClass.BLOXY -> createNoobShirt()
        HeroClass.MIKU -> MikuCatalog.createKaitosCloak()
        HeroClass.DOOMED -> ScytheCatalog.createPlagueCoat()
        else -> ItemInstance(
            id = newId(),
            defId = "cloth",
            name = "Cloth Armor",
            category = ItemCategory.ARMOR,
            tier = 1,
            level = 0,
            identified = true,
            brokenSealAttached = heroClass == HeroClass.WARRIOR,
            desc = if (heroClass == HeroClass.WARRIOR) {
                "Affixed with the Warrior's Broken Seal, granting a regenerating shield."
            } else {
                "Lightweight tunic offering basic protection."
            }
        )
    }

    fun starterArtifact(heroClass: HeroClass): ItemInstance? = when (heroClass) {
        HeroClass.ROGUE -> ItemInstance(
            id = newId(), defId = "cloak_of_shadows", name = "Cloak of Shadows",
            category = ItemCategory.ARTIFACT, tier = 1, identified = true,
            artifactKind = ArtifactKind.CLOAK_OF_SHADOWS, charges = 4, maxCharges = 4,
            desc = "Tap to vanish into shadow for 4 turns and land surprise attacks."
        )
        HeroClass.HUNTRESS -> ItemInstance(
            id = newId(), defId = "spirit_bow", name = "Spirit Bow",
            category = ItemCategory.ARTIFACT, tier = 1, identified = true,
            artifactKind = ArtifactKind.SPIRIT_BOW, charges = 999, maxCharges = 999,
            desc = "Fires endless enchanted arrows whose power scales with your level."
        )
        HeroClass.CLERIC -> ItemInstance(
            id = newId(), defId = "holy_tome", name = "Holy Tome",
            category = ItemCategory.ARTIFACT, tier = 1, identified = true,
            artifactKind = ArtifactKind.HOLY_TOME, charges = 4, maxCharges = 4,
            desc = "Unleashes Guiding Light to sear and expose a distant enemy."
        )
        HeroClass.BLOXY -> createBallerRing()
        HeroClass.MIKU -> MikuCatalog.createHeadset()
        else -> null
    }

    fun starterThrown(heroClass: HeroClass): ItemInstance? = when (heroClass) {
        HeroClass.WARRIOR -> ItemInstance(
            id = newId(), defId = "throwing_stone", name = "Throwing Stone",
            category = ItemCategory.THROWN, tier = 1, quantity = 3, identified = true,
            baseMin = 2, baseMax = 5, desc = "Heavy cobble tossed to stun distant foes."
        )
        HeroClass.ROGUE -> ItemInstance(
            id = newId(), defId = "throwing_knife", name = "Throwing Knife",
            category = ItemCategory.THROWN, tier = 1, quantity = 3, identified = true,
            baseMin = 2, baseMax = 6, surpriseBonus = 0.75f,
            desc = "Balanced throwing blade strong on surprise hits."
        )
        HeroClass.DUELIST -> ItemInstance(
            id = newId(), defId = "throwing_spike", name = "Throwing Spike",
            category = ItemCategory.THROWN, tier = 1, quantity = 3, identified = true,
            baseMin = 3, baseMax = 7, desc = "Barbed dueling spike with high piercing damage."
        )
        HeroClass.BLOXY -> createBallerBalls(10)
        else -> null
    }

    fun createNoobHead(): ItemInstance = ItemInstance(
        id = newId(),
        defId = "noob_head",
        name = "The Noob Head",
        category = ItemCategory.WEAPON,
        tier = 1,
        level = 0,
        identified = true,
        baseMin = 90,
        baseMax = 320,
        accMod = 1.25f,
        price = 500,
        desc = "A massive blocky yellow head swung with legendary noob force (90-320 damage)."
    )

    fun createSilentDagger(): ItemInstance = ItemInstance(
        id = newId(),
        defId = "silent_dagger",
        name = "Silent Dagger",
        category = ItemCategory.WEAPON,
        tier = 1,
        level = 0,
        identified = true,
        baseMin = 12,
        baseMax = 38,
        accMod = 1.2f,
        surpriseBonus = 1.5f,
        price = 180,
        desc = "Whisper-quiet blade built for lethal surprise ambushes."
    )

    fun createNoobShirt(): ItemInstance = ItemInstance(
        id = newId(),
        defId = "noob_shirt",
        name = "Noob Shirt",
        category = ItemCategory.ARMOR,
        tier = 1,
        level = 0,
        identified = true,
        armorGlyph = ArmorGlyph.REVENGE,
        price = 300,
        desc = "Iconic blue blocky shirt enchanted with Revenge: reflects the exact damage attackers deal back to them."
    )

    fun createBallerBalls(qty: Int = 10): ItemInstance = ItemInstance(
        id = newId(),
        defId = "baller_red_ball",
        name = "Baller's Red Ball",
        category = ItemCategory.THROWN,
        tier = 1,
        quantity = qty,
        identified = true,
        baseMin = 90,
        baseMax = 90,
        price = 40,
        desc = "STOP POSTING ABOUT BALLER! Deals an exact 90 damage to enemies when thrown."
    )

    fun createBallerRing(): ItemInstance = ItemInstance(
        id = newId(),
        defId = "ring_baller",
        name = "Baller Ring",
        category = ItemCategory.RING,
        tier = 3,
        level = 1,
        identified = true,
        ringKind = RingKind.BALLER,
        price = 260,
        desc = "Automatically throws a red ball at a nearby visible enemy every turn."
    )

    fun createWaterskin(): ItemInstance = ItemInstance(
        id = newId(), defId = "waterskin", name = "Waterskin",
        category = ItemCategory.WATERSKIN, identified = true,
        charges = 4, maxCharges = 20,
        desc = "Stores collected dewdrops. Sip to restore health and sustain your journey."
    )

    fun createFood(name: String = "Food Ration", qty: Int = 1): ItemInstance = ItemInstance(
        id = newId(), defId = if (name.contains("Pasty")) "pasty" else "ration",
        name = name, category = ItemCategory.FOOD, quantity = qty, identified = true,
        price = if (name.contains("Pasty")) 40 else 30,
        desc = "Nourishing provisions that restore hunger and calm a growling stomach."
    )

    fun createFoodKind(kind: FoodKind, qty: Int = 1): ItemInstance = ItemInstance(
        id = newId(),
        defId = kind.defId,
        name = kind.displayName,
        category = ItemCategory.FOOD,
        quantity = qty,
        identified = true,
        price = kind.price,
        desc = kind.desc
    )

    fun createPotion(kind: PotionKind, identified: Boolean = false, qty: Int = 1): ItemInstance = ItemInstance(
        id = newId(), defId = "potion_${kind.name.lowercase()}", name = "Potion of ${kind.title}",
        category = ItemCategory.POTION, quantity = qty, identified = identified,
        potionKind = kind, price = when (kind) {
            PotionKind.HEALING -> 60
            PotionKind.STRENGTH, PotionKind.EXPERIENCE -> 90
            else -> 40
        },
        desc = kind.desc
    )

    fun createScroll(kind: ScrollKind, identified: Boolean = false, qty: Int = 1): ItemInstance = ItemInstance(
        id = newId(), defId = "scroll_${kind.name.lowercase()}", name = "Scroll of ${kind.title}",
        category = ItemCategory.SCROLL, quantity = qty, identified = identified,
        scrollKind = kind, price = when (kind) {
            ScrollKind.UPGRADE -> 95
            ScrollKind.IDENTIFY, ScrollKind.REMOVE_CURSE -> 50
            ScrollKind.MAGIC_MAPPING -> 60
            else -> 45
        },
        desc = kind.desc
    )

    fun createKey(golden: Boolean = false): ItemInstance = ItemInstance(
        id = newId(), defId = if (golden) "golden_key" else "iron_key",
        name = if (golden) "Golden Key" else "Iron Key",
        category = ItemCategory.KEY, identified = true,
        desc = if (golden) "Opens a locked treasure chest." else "Unlocks a sealed dungeon door."
    )

    fun createGold(amount: Int): ItemInstance = ItemInstance(
        id = newId(), defId = "gold", name = "Gold",
        category = ItemCategory.GOLD, quantity = amount, identified = true,
        desc = "Gleaming dungeon coins spent at merchant shops."
    )

    fun createAmulet(): ItemInstance = ItemInstance(
        id = newId(), defId = "amulet", name = "Amulet of Yendor",
        category = ItemCategory.AMULET, identified = true,
        desc = "The legendary artifact granting mastery over the dungeon!"
    )

    fun fromWeaponTemplate(
        t: WeaponTemplate,
        level: Int = 0,
        identified: Boolean = false,
        enchant: WeaponEnchant? = null,
        curse: WeaponCurse? = null
    ): ItemInstance = ItemInstance(
        id = newId(), defId = t.defId, name = t.name,
        category = ItemCategory.WEAPON, tier = t.tier, level = level,
        identified = identified, cursed = curse != null, curseKnown = identified && curse != null,
        weaponEnchant = enchant, weaponCurse = curse,
        baseMin = t.minDmg, baseMax = t.maxDmg,
        accMod = t.accMod, delayMod = t.delayMod, reach = t.reach,
        defBonus = t.defBonus, drBonus = t.drBonus, surpriseBonus = t.surpriseBonus,
        price = 45 * t.tier + level * 35,
        desc = t.desc
    )

    fun createSeed(kind: SeedKind, qty: Int = 1): ItemInstance = ItemInstance(
        id = newId(), defId = "seed_${kind.name.lowercase()}", name = kind.title,
        category = ItemCategory.SEED, quantity = qty, identified = true,
        seedKind = kind, price = 25, desc = kind.desc
    )

    fun createAccessory(kind: ArtifactKind): ItemInstance {
        val price = when (kind) {
            ArtifactKind.VAMPIRE_FANG -> 280
            ArtifactKind.STORM_COMPASS -> 290
            ArtifactKind.IRON_HEART -> 300
            ArtifactKind.SHADOW_LANTERN -> 310
            ArtifactKind.MIDAS_COIN -> 360
            ArtifactKind.PHOENIX_FEATHER -> 420
            ArtifactKind.CHRONO_HOURGLASS -> 480
            ArtifactKind.CELESTIAL_CROWN -> 560
            else -> 140
        }
        return ItemInstance(
            id = newId(), defId = "acc_${kind.name.lowercase()}", name = kind.title,
            category = ItemCategory.ARTIFACT, tier = 3, identified = true,
            artifactKind = kind, charges = kind.maxCharges, maxCharges = kind.maxCharges,
            price = price, desc = kind.desc
        )
    }

    fun createEyeOfYragre(): ItemInstance = ItemInstance(
        id = newId(), defId = "eye_of_yragre", name = "The Eye of Yragre",
        category = ItemCategory.ARTIFACT, tier = 6, level = 5, identified = true, curseKnown = true,
        artifactKind = ArtifactKind.EYE_OF_YRAGRE,
        charges = ArtifactKind.EYE_OF_YRAGRE.maxCharges,
        maxCharges = ArtifactKind.EYE_OF_YRAGRE.maxCharges,
        price = 999, desc = ArtifactKind.EYE_OF_YRAGRE.desc
    )

    fun createForbiddenCthulu(): ItemInstance = ItemInstance(
        id = newId(), defId = "forbidden_cthulu", name = "The Forbidden Cthulu",
        category = ItemCategory.ARTIFACT, tier = 6, level = 5, identified = true, curseKnown = true,
        artifactKind = ArtifactKind.FORBIDDEN_CTHULU,
        charges = ArtifactKind.FORBIDDEN_CTHULU.maxCharges,
        maxCharges = ArtifactKind.FORBIDDEN_CTHULU.maxCharges,
        price = 50_000, desc = ArtifactKind.FORBIDDEN_CTHULU.desc
    )

    fun createBossWorldTeleporter(): ItemInstance = ItemInstance(
        id = newId(), defId = "tp_boss_world", name = "Boss World Teleporter",
        category = ItemCategory.MISC, tier = 6, identified = true, curseKnown = true,
        price = 10_000,
        desc = "Reusable portal orb. Warps you to Boss World to battle all 5 dungeon bosses at once!"
    )

    fun createEnemyWorldTeleporter(): ItemInstance = ItemInstance(
        id = newId(), defId = "tp_enemy_world", name = "Enemy World Teleporter",
        category = ItemCategory.MISC, tier = 6, identified = true, curseKnown = true,
        price = 10_000,
        desc = "Reusable portal orb. Warps you to Enemy World packed with fierce monsters from every region!"
    )

    fun createFarmWorldTeleporter(): ItemInstance = ItemInstance(
        id = newId(), defId = "tp_farm_world", name = "Farm World Teleporter",
        category = ItemCategory.MISC, tier = 6, identified = true, curseKnown = true,
        price = 10_000,
        desc = "Reusable portal orb. Warps you to Farm World overflowing with chests, gold, potions & food!"
    )

    fun createAllySpawner(charges: Int = 10): ItemInstance = ItemInstance(
        id = newId(), defId = "ally_spawner", name = "Ally Spawner",
        category = ItemCategory.MISC, tier = 6, identified = true, curseKnown = true,
        charges = charges, maxCharges = charges, price = 15_000,
        desc = "Summons a powerful allied hero champion beside you to fight your enemies!"
    )

    fun createWorldbreakerBlade(): ItemInstance = ItemInstance(
        id = newId(), defId = "worldbreaker_blade", name = "Worldbreaker Blade",
        category = ItemCategory.WEAPON, tier = 6, level = 12,
        baseMin = 180, baseMax = 420, accMod = 1.35f, reach = 2,
        identified = true, curseKnown = true, weaponEnchant = WeaponEnchant.VAMPIRIC,
        price = 250_000,
        desc = "Forbidden relic blade not found in normal depths. Cleaves across 2 tiles and steals massive life!"
    )

    fun createVoidSovereignScythe(): ItemInstance = ItemInstance(
        id = newId(), defId = "void_sovereign_scythe", name = "Void Sovereign Scythe",
        category = ItemCategory.WEAPON, tier = 6, level = 15,
        baseMin = 240, baseMax = 560, accMod = 1.45f, reach = 3,
        identified = true, curseKnown = true, weaponEnchant = WeaponEnchant.GRIM,
        price = 500_000,
        desc = "Ultimate forbidden scythe sold only on Floor 98. Reaps across 3 tiles with Grim execution power!"
    )

    fun createNoobGodHammer(): ItemInstance = ItemInstance(
        id = newId(), defId = "noob_god_hammer", name = "Noob God Hammer",
        category = ItemCategory.WEAPON, tier = 6, level = 10,
        baseMin = 140, baseMax = 360, accMod = 1.4f, reach = 1,
        identified = true, curseKnown = true, weaponEnchant = WeaponEnchant.SHOCKING,
        price = 150_000,
        desc = "Colossal golden hammer crackling with storm lightning. Exclusive to the Secret Sanctum!"
    )

    fun createForbiddenTitanArmor(): ItemInstance = ItemInstance(
        id = newId(), defId = "forbidden_titan_armor", name = "Forbidden Titan Armor",
        category = ItemCategory.ARMOR, tier = 6, level = 12,
        identified = true, curseKnown = true, armorGlyph = ArmorGlyph.REVENGE,
        price = 300_000,
        desc = "Mythic forbidden plate imbued with Revenge. Reflects every blow right back onto attackers!"
    )

    fun createDeadlyFloor16Weapon(rng: Random): ItemInstance {
        val tmpl = if (rng.nextFloat() < 0.65f) {
            MELEE_WEAPONS.first { it.defId == "unobtainable_scythe" }
        } else {
            MELEE_WEAPONS.first { it.defId == "bloodblade" }
        }
        val enchant = listOf(WeaponEnchant.GRIM, WeaponEnchant.VAMPIRIC, WeaponEnchant.BLAZING, WeaponEnchant.SHOCKING)[rng.nextInt(4)]
        return fromWeaponTemplate(tmpl, level = 2, identified = true, enchant = enchant, curse = null)
    }

    fun generateShopFloors(rng: Random): Set<Int> {
        val floors = mutableSetOf<Int>()
        val first = 6 + rng.nextInt(3) // 6..8 -> gap to Floor 16 is always 8..10
        floors.add(first)
        floors.add(16) // Floor 16 ALWAYS hosts the merchant selling the exclusive Ulast Scythe (500g)!
        val next = 16 + 5 + rng.nextInt(6) // 21..26 -> gap from 16 is 5..10
        if (next <= 24) floors.add(next)
        return floors
    }

    fun createMerchantBeacon(rng: Random): ItemInstance {
        val quota = rng.nextInt(5, 11) // 5..10 sales before expiring
        return ItemInstance(
            id = newId(),
            defId = "merchant_beacon",
            name = "Merchant's Beacon",
            category = ItemCategory.MISC,
            tier = 3,
            identified = true,
            curseKnown = true,
            charges = quota,
            maxCharges = quota,
            price = 120,
            desc = "Portable trading lantern. Opens a sell menu anywhere — only consumed after selling $quota items!"
        )
    }

    fun createRepairTool(qty: Int = 1): ItemInstance = ItemInstance(
        id = newId(),
        defId = "repair_tool",
        name = "Repair Tool",
        category = ItemCategory.MISC,
        tier = 2,
        quantity = qty,
        identified = true,
        curseKnown = true,
        price = 95,
        desc = "Sturdy blacksmith wrench & rivets sold by merchants. Fully restores equipped weapon & armor durability to 100%!"
    )

    fun sellValue(item: ItemInstance): Int {
        if (item.category == ItemCategory.GOLD || item.category == ItemCategory.AMULET) return 0
        val unitBase = when {
            item.price > 0 -> (item.price * 0.55f).toInt()
            item.category == ItemCategory.WEAPON -> 22 * item.tier + item.level.coerceAtLeast(0) * 28
            item.category == ItemCategory.ARMOR -> 20 * item.tier + item.level.coerceAtLeast(0) * 24
            item.category == ItemCategory.RING || item.category == ItemCategory.ARTIFACT -> 65 + item.level.coerceAtLeast(0) * 35
            item.category == ItemCategory.WAND -> 60 + item.level.coerceAtLeast(0) * 40
            item.category == ItemCategory.POTION -> 24
            item.category == ItemCategory.SCROLL -> 28
            item.category == ItemCategory.SEED -> 18
            item.category == ItemCategory.FOOD -> 22
            item.category == ItemCategory.THROWN -> 12 * item.tier
            else -> 25
        }
        val enchantBonus = if (item.weaponEnchant != null || item.armorGlyph != null) 30 else 0
        val limitedBonus = if (item.isLimited) 45 else 0
        val cursePenalty = if (item.cursed && item.curseKnown) 0.5f else 1f
        return ((unitBase + enchantBonus + limitedBonus) * cursePenalty).toInt().coerceAtLeast(10)
    }

    fun generateRandomizedShopStock(depth: Int, isTravelling: Boolean, rng: Random): List<ItemInstance> {
        val stock = mutableListOf<ItemInstance>()
        // Standard randomized essentials
        val potCount = if (isTravelling) 2 else 3
        repeat(potCount) {
            val pk = if (it == 0) PotionKind.HEALING else PotionKind.entries[rng.nextInt(PotionKind.entries.size)]
            val p = createPotion(pk, identified = true)
            stock.add(p.copy(price = (35 + depth * 6 + rng.nextInt(25)).coerceAtLeast(35)))
        }
        val scrollCount = if (isTravelling) 2 else 3
        repeat(scrollCount) {
            val sk = when (it) {
                0 -> ScrollKind.IDENTIFY
                1 -> if (rng.nextBoolean()) ScrollKind.REMOVE_CURSE else ScrollKind.UPGRADE
                else -> ScrollKind.entries[rng.nextInt(ScrollKind.entries.size)]
            }
            val s = createScroll(sk, identified = true)
            stock.add(s.copy(price = (40 + depth * 7 + rng.nextInt(30)).coerceAtLeast(40)))
        }
        // Foods from the full 21-food pantry (all 16 new foods buyable in BOTH trader & market!)
        val buyableFoods = FoodKind.entries.filter { it != FoodKind.MILITARY_MRE && it != FoodKind.BIG_TURKEY }
        val foodCount = if (isTravelling) 3 + rng.nextInt(2) else 4 + rng.nextInt(2)
        buyableFoods.shuffled(rng).take(foodCount).forEach { fk ->
            stock.add(createFoodKind(fk).copy(price = (fk.price + rng.nextInt(15)).coerceAtLeast(25)))
        }
        repeat(1 + rng.nextInt(2)) {
            stock.add(randomSeed(rng).copy(price = 35 + rng.nextInt(30)))
        }
        // Randomized gear scaled to floor depth
        stock.add(randomWeaponForDepth(depth + 1, rng).copy(identified = true))
        stock.add(randomArmorForDepth(depth + 1, rng).copy(identified = true))
        if (rng.nextFloat() < 0.65f) {
            stock.add(randomThrown(depth + 1, rng))
        }
        // Common new buyable accessories + standard accessories
        val commonAccPool = listOf(
            ArtifactKind.VAMPIRE_FANG,
            ArtifactKind.STORM_COMPASS,
            ArtifactKind.IRON_HEART,
            ArtifactKind.SHADOW_LANTERN
        )
        stock.add(createAccessory(commonAccPool[rng.nextInt(commonAccPool.size)]).copy(identified = true))
        if (!isTravelling || rng.nextFloat() < 0.55f) {
            stock.add(randomAccessory(rng).copy(identified = true))
        }
        // Low-chance rare buyable accessories!
        if (rng.nextFloat() < 0.22f) {
            stock.add(createAccessory(ArtifactKind.MIDAS_COIN).copy(identified = true, isLimited = true))
        }
        if (rng.nextFloat() < 0.18f) {
            stock.add(createAccessory(ArtifactKind.PHOENIX_FEATHER).copy(identified = true, isLimited = true))
        }
        if (rng.nextFloat() < 0.14f) {
            stock.add(createAccessory(ArtifactKind.CHRONO_HOURGLASS).copy(identified = true, isLimited = true))
        }
        if (rng.nextFloat() < 0.10f) {
            stock.add(createAccessory(ArtifactKind.CELESTIAL_CROWN).copy(identified = true, isLimited = true))
        }
        // Always stock a wand in regular shops (75% on travelling traders)
        if (!isTravelling || rng.nextFloat() < 0.75f) {
            stock.add(randomWand(depth + 1, rng).copy(identified = true))
        }
        // Merchant's Beacon restock (always on permanent shop, 60% on travelling trader)
        if (!isTravelling || rng.nextFloat() < 0.6f) {
            stock.add(createMerchantBeacon(rng))
        }
        // Always stock Armor & Weapon Repair Tool at every merchant & travelling trader!
        stock.add(createRepairTool())
        // Exclusive Floor 16 Merchant weapon: Ulast Scythe for exactly 500 gold!
        if (depth == 16 && !isTravelling) {
            stock.add(ScytheCatalog.createScythe(ScytheCatalog.ID_ULAST, level = 1, identified = true).copy(price = 500, isLimited = true))
        }

        // 1-2 LIMITED rare offers unique to this merchant!
        val limitedCount = if (isTravelling) 1 else (1 + rng.nextInt(2))
        val limitedCandidates = mutableListOf<() -> ItemInstance>(
            {
                val w = randomWeaponForDepth((depth + 5).coerceAtLeast(8), rng)
                val e = listOf(WeaponEnchant.GRIM, WeaponEnchant.VAMPIRIC, WeaponEnchant.BLAZING, WeaponEnchant.SHOCKING)[rng.nextInt(4)]
                w.copy(
                    identified = true,
                    cursed = false,
                    weaponCurse = null,
                    weaponEnchant = e,
                    level = (w.level + 2).coerceAtLeast(2),
                    price = 220 + depth * 28,
                    isLimited = true
                )
            },
            {
                val a = randomArmorForDepth((depth + 5).coerceAtLeast(8), rng)
                val g = listOf(ArmorGlyph.REVENGE, ArmorGlyph.BRIMSTONE, ArmorGlyph.SWIFTNESS, ArmorGlyph.THORNS)[rng.nextInt(4)]
                a.copy(
                    identified = true,
                    cursed = false,
                    armorCurse = null,
                    armorGlyph = g,
                    level = (a.level + 2).coerceAtLeast(2),
                    price = 200 + depth * 24,
                    isLimited = true
                )
            },
            {
                createPotion(PotionKind.EXPERIENCE, identified = true, qty = 1).copy(
                    price = 180 + rng.nextInt(60),
                    isLimited = true,
                    desc = "Limited stock! Grants a full hero level immediately."
                )
            },
            {
                createScroll(ScrollKind.DEATH, identified = true, qty = 1).copy(
                    price = 240 + rng.nextInt(80),
                    isLimited = true
                )
            },
            {
                createScroll(ScrollKind.ENCHANT, identified = true, qty = 2).copy(
                    price = 190 + rng.nextInt(50),
                    isLimited = true
                )
            },
            {
                createFoodKind(FoodKind.BIG_TURKEY, qty = 1).copy(
                    price = 210 + rng.nextInt(60),
                    isLimited = true
                )
            },
            {
                createFoodKind(FoodKind.MILITARY_MRE, qty = 1).copy(
                    price = 160 + rng.nextInt(50),
                    isLimited = true
                )
            },
            {
                createSeed(SeedKind.UNOBTAINABLE_URAS, qty = 1).copy(
                    price = 175 + rng.nextInt(55),
                    isLimited = true
                )
            },
            {
                createSeed(SeedKind.S15_SILVIA_SEED, qty = 1).copy(
                    price = 165 + rng.nextInt(45),
                    isLimited = true
                )
            },
            {
                val acc = listOf(ArtifactKind.DEAD_ROSE, ArtifactKind.GOD_CROSS, ArtifactKind.CHALICE_OF_BLOOD)[rng.nextInt(3)]
                createAccessory(acc).copy(
                    identified = true,
                    price = 260 + depth * 22,
                    isLimited = true
                )
            },
            {
                createAllySpawner(charges = 3).copy(
                    price = 320 + depth * 18,
                    isLimited = true,
                    desc = "Limited stock! Summons 3 allied champions to fight beside you."
                )
            },
            {
                val wk = WandKind.entries[rng.nextInt(WandKind.entries.size)]
                createWand(wk, level = 2 + (depth / 6), identified = true).copy(
                    price = 210 + depth * 22,
                    isLimited = true
                )
            },
            {
                ScytheCatalog.randomLootScythe(depth, rng).copy(isLimited = true)
            }
        )
        limitedCandidates.shuffle(rng)
        limitedCandidates.take(limitedCount).forEach { stock.add(it()) }

        return stock.shuffled(rng)
    }

    fun createWand(kind: WandKind, level: Int = 0, identified: Boolean = true): ItemInstance {
        val maxCharges = (kind.baseCharges + level.coerceAtLeast(0)).coerceIn(3, 12)
        return ItemInstance(
            id = newId(),
            defId = "wand_${kind.name.lowercase()}",
            name = kind.title,
            category = ItemCategory.WAND,
            tier = (2 + level / 2).coerceIn(2, 6),
            level = level,
            identified = identified,
            curseKnown = identified,
            wandKind = kind,
            charges = maxCharges,
            maxCharges = maxCharges,
            baseMin = 4 + level * 2,
            baseMax = 10 + level * 4,
            price = 110 + level * 55,
            desc = kind.desc
        )
    }

    fun randomWand(depth: Int, rng: Random): ItemInstance {
        val kind = WandKind.entries[rng.nextInt(WandKind.entries.size)]
        val bonus = if (rng.nextFloat() < 0.35f) 1 + (depth / 10) else (depth / 12)
        return createWand(kind, level = bonus, identified = false)
    }

    fun randomWeaponForDepth(depth: Int, rng: Random): ItemInstance {
        val maxTier = if (depth >= 16) 6 else 5
        val targetTier = ((depth + 2) / 4).coerceIn(2, maxTier)
        val pool = MELEE_WEAPONS.filter { it.tier == targetTier }.ifEmpty { MELEE_WEAPONS.filter { it.tier == 5 } }
        val tmpl = pool[rng.nextInt(pool.size)]
        val roll = rng.nextFloat()
        val lvl = when {
            roll < 0.08f -> 2
            roll < 0.28f -> 1
            else -> 0
        }
        val curseRoll = rng.nextFloat()
        val curse = if (curseRoll < 0.14f) WeaponCurse.entries[rng.nextInt(WeaponCurse.entries.size)] else null
        val enchant = if (curse == null && rng.nextFloat() < 0.24f) {
            val r = rng.nextFloat()
            val rarity = when { r < 0.55f -> 1; r < 0.88f -> 2; else -> 3 }
            val ePool = WeaponEnchant.entries.filter { it.rarity == rarity }
            ePool[rng.nextInt(ePool.size)]
        } else null
        return fromWeaponTemplate(tmpl, level = lvl, identified = false, enchant = enchant, curse = curse)
    }

    fun randomArmorForDepth(depth: Int, rng: Random): ItemInstance {
        val maxTier = if (depth >= 16) 6 else 5
        val targetTier = ((depth + 3) / 4).coerceIn(2, maxTier)
        val pool = ARMORS.filter { it.tier == targetTier }.ifEmpty { ARMORS.filter { it.tier == 5 } }
        val tmpl = pool[rng.nextInt(pool.size)]
        val roll = rng.nextFloat()
        val lvl = when {
            roll < 0.08f -> 2
            roll < 0.3f -> 1
            else -> 0
        }
        val curse = if (rng.nextFloat() < 0.14f) ArmorCurse.entries[rng.nextInt(ArmorCurse.entries.size)] else null
        val glyph = if (curse == null && rng.nextFloat() < 0.24f) {
            val r = rng.nextFloat()
            val rarity = when { r < 0.55f -> 1; r < 0.88f -> 2; else -> 3 }
            val gPool = ArmorGlyph.entries.filter { it.rarity == rarity }
            gPool[rng.nextInt(gPool.size)]
        } else null
        return ItemInstance(
            id = newId(), defId = tmpl.defId, name = tmpl.name,
            category = ItemCategory.ARMOR, tier = tmpl.tier, level = lvl,
            identified = false, cursed = curse != null, curseKnown = false,
            armorGlyph = glyph, armorCurse = curse,
            price = 40 * tmpl.tier + lvl * 35,
            desc = tmpl.desc
        )
    }

    fun randomRing(rng: Random): ItemInstance {
        val pool = RingKind.entries.filter { it != RingKind.BALLER }
        val kind = pool[rng.nextInt(pool.size)]
        val lvl = if (rng.nextFloat() < 0.3f) 1 else 0
        val cursed = rng.nextFloat() < 0.15f
        return ItemInstance(
            id = newId(), defId = "ring_${kind.name.lowercase()}", name = kind.title,
            category = ItemCategory.RING, tier = 2, level = if (cursed) -1 else lvl,
            identified = false, cursed = cursed, curseKnown = false,
            ringKind = kind, price = 95, desc = kind.desc
        )
    }

    fun randomAccessory(rng: Random): ItemInstance {
        return if (rng.nextFloat() < 0.55f) {
            randomRing(rng)
        } else {
            val pool = listOf(
                ArtifactKind.DEAD_ROSE,
                ArtifactKind.GOD_CROSS,
                ArtifactKind.CHALICE_OF_BLOOD,
                ArtifactKind.HORN_OF_PLENTY,
                ArtifactKind.SANDALS_OF_NATURE,
                ArtifactKind.TALISMAN,
                ArtifactKind.VAMPIRE_FANG,
                ArtifactKind.STORM_COMPASS,
                ArtifactKind.IRON_HEART,
                ArtifactKind.SHADOW_LANTERN
            )
            createAccessory(pool[rng.nextInt(pool.size)])
        }
    }

    fun randomSeed(rng: Random): ItemInstance =
        createSeed(SeedKind.entries[rng.nextInt(SeedKind.entries.size)])

    fun randomThrown(depth: Int, rng: Random): ItemInstance {
        val tier = ((depth + 3) / 5).coerceIn(1, 5)
        val (defId, name) = when (tier) {
            1 -> "throwing_knife" to "Throwing Knife"
            2 -> "throwing_spear" to "Throwing Spear"
            3 -> "shuriken" to "Shuriken"
            4 -> "javelin" to "Javelin"
            else -> "trident" to "Trident"
        }
        return ItemInstance(
            id = newId(), defId = defId, name = name,
            category = ItemCategory.THROWN, tier = tier,
            quantity = 2 + rng.nextInt(3), identified = true,
            baseMin = 2 * tier, baseMax = 5 * tier + 2,
            price = 12 * tier,
            desc = "Ranged weapon dealing ${2 * tier}-${5 * tier + 2} damage."
        )
    }

    fun randomPotion(rng: Random, identifiedPotions: Set<PotionKind>): ItemInstance {
        val kind = PotionKind.entries[rng.nextInt(PotionKind.entries.size)]
        return createPotion(kind, identified = kind in identifiedPotions)
    }

    fun randomScroll(rng: Random, identifiedScrolls: Set<ScrollKind>): ItemInstance {
        val pool = ScrollKind.entries.filter { it != ScrollKind.UPGRADE }
        val kind = pool[rng.nextInt(pool.size)]
        return createScroll(kind, identified = kind in identifiedScrolls)
    }

    fun mobRotationForDepth(depth: Int): List<Pair<MobKind, Int>> = when (depth) {
        1 -> listOf(MobKind.RAT to 5, MobKind.SNAKE to 2)
        2 -> listOf(MobKind.RAT to 3, MobKind.SNAKE to 2, MobKind.GNOLL to 2)
        3 -> listOf(MobKind.RAT to 1, MobKind.SNAKE to 2, MobKind.GNOLL to 3, MobKind.SWARM to 1, MobKind.CRAB to 1)
        4 -> listOf(MobKind.GNOLL to 2, MobKind.SWARM to 2, MobKind.CRAB to 3, MobKind.SLIME to 3)
        6 -> listOf(MobKind.SKELETON to 4, MobKind.THIEF to 2, MobKind.SWARM to 1)
        7 -> listOf(MobKind.SKELETON to 3, MobKind.THIEF to 2, MobKind.DM100 to 2, MobKind.GUARD to 1)
        8 -> listOf(MobKind.SKELETON to 3, MobKind.THIEF to 1, MobKind.DM100 to 2, MobKind.GUARD to 2, MobKind.NECROMANCER to 1)
        9 -> listOf(MobKind.SKELETON to 2, MobKind.THIEF to 1, MobKind.DM100 to 2, MobKind.GUARD to 3, MobKind.NECROMANCER to 2)
        11 -> listOf(MobKind.BAT to 4, MobKind.BRUTE to 2)
        12 -> listOf(MobKind.BAT to 3, MobKind.BRUTE to 3, MobKind.SHAMAN to 2, MobKind.SPINNER to 1)
        13 -> listOf(MobKind.BAT to 2, MobKind.BRUTE to 3, MobKind.SHAMAN to 2, MobKind.SPINNER to 2, MobKind.DM200 to 1)
        14 -> listOf(MobKind.BAT to 2, MobKind.BRUTE to 2, MobKind.SHAMAN to 3, MobKind.SPINNER to 3, MobKind.DM200 to 2)
        16 -> listOf(MobKind.GHOUL to 4, MobKind.ELEMENTAL_FIRE to 2, MobKind.ELEMENTAL_FROST to 2)
        17 -> listOf(MobKind.GHOUL to 3, MobKind.ELEMENTAL_FIRE to 2, MobKind.ELEMENTAL_FROST to 1, MobKind.WARLOCK to 2, MobKind.MONK to 2)
        18 -> listOf(MobKind.GHOUL to 2, MobKind.ELEMENTAL_FIRE to 2, MobKind.WARLOCK to 3, MobKind.MONK to 2, MobKind.GOLEM to 1)
        19 -> listOf(MobKind.GHOUL to 2, MobKind.ELEMENTAL_FROST to 2, MobKind.WARLOCK to 3, MobKind.MONK to 3, MobKind.GOLEM to 2)
        21 -> listOf(MobKind.RIPPER to 4, MobKind.SUCCUBUS to 2, MobKind.EVIL_EYE to 1)
        22 -> listOf(MobKind.RIPPER to 3, MobKind.SUCCUBUS to 3, MobKind.EVIL_EYE to 2, MobKind.SCORPIO to 1)
        23 -> listOf(MobKind.RIPPER to 2, MobKind.SUCCUBUS to 2, MobKind.EVIL_EYE to 3, MobKind.SCORPIO to 2)
        24 -> listOf(MobKind.RIPPER to 2, MobKind.SUCCUBUS to 2, MobKind.EVIL_EYE to 3, MobKind.SCORPIO to 3)
        else -> listOf(MobKind.RAT to 1)
    }

    fun bossForDepth(depth: Int): MobKind? = when (depth) {
        5 -> MobKind.GOO
        10 -> MobKind.TENGU
        15 -> MobKind.DM300
        20 -> MobKind.DWARF_KING
        25 -> MobKind.YOG
        else -> null
    }

    fun pickMob(depth: Int, rng: Random): MobKind {
        val rot = mobRotationForDepth(depth)
        val total = rot.sumOf { it.second }
        var p = rng.nextInt(total)
        val base = rot.firstOrNull { p -= it.second; p < 0 }?.first ?: rot.first().first
        // Rare variants matching Pixel Dungeon
        if (base == MobKind.RAT && rng.nextFloat() < 0.08f) return MobKind.ALBINO
        if (base == MobKind.THIEF && rng.nextFloat() < 0.08f) return MobKind.BANDIT
        return base
    }
}
