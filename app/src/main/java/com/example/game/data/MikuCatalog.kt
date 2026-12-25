package com.example.game.data

import com.example.game.model.*

/**
 * Exclusive "unexisting" (non-dungeon-pool) items for HeroClass.MIKU:
 * - Signature Microphone, Headset accessory, Kaito's Cloak armor
 * - 6 extra weapons, 4 extra armors
 * - 10 exclusive potions (including 99+ Level Experience Potion)
 * - 10 exclusive seeds
 * - 89 exclusive scrolls (including Mega Upgrade +99 and All Enchants 99+)
 */
object MikuCatalog {

    data class MikuScrollSpec(
        val defId: String,
        val title: String,
        val desc: String,
        val effect: ScrollEffectKind,
        val colorHex: Long
    )

    enum class ScrollEffectKind {
        MEGA_UPGRADE,
        ALL_ENCHANT,
        SONIC_BLAST,
        HEAL_SANCTUARY,
        BUFF_CONCERT,
        SUMMON_ALLY,
        FREEZE_STAGE,
        FIRE_ENCORE,
        GOLD_SHOWER,
        MAP_REVEAL,
        SHADOW_CLOAK,
        PURIFY_ALL,
        DOOM_CHORD,
        MASS_CHARM,
        LEVEL_BOOST,
        BLINK_STEP,
        SHIELD_WALL,
        RECHARGE_ALL,
        VENOM_WAVE,
        METEOR_DROP
    }

    data class MikuPotionSpec(
        val defId: String,
        val name: String,
        val desc: String,
        val colorHex: Long
    )

    data class MikuSeedSpec(
        val defId: String,
        val name: String,
        val desc: String,
        val colorHex: Long
    )

    // --- Signature Starter Gear ---

    fun createMicrophone(): ItemInstance = ItemInstance(
        id = GameCatalogs.newId(),
        defId = "miku_microphone",
        name = "Miku's Microphone",
        category = ItemCategory.WEAPON,
        tier = 6,
        level = 3,
        identified = true,
        curseKnown = true,
        weaponEnchant = WeaponEnchant.SHOCKING,
        baseMin = 120,
        baseMax = 280,
        accMod = 1.4f,
        reach = 2,
        price = 1200,
        desc = "Miku's signature wireless stage microphone. Amplifies vocal shockwaves across 2 tiles!"
    )

    fun createKaitosCloak(): ItemInstance = ItemInstance(
        id = GameCatalogs.newId(),
        defId = "miku_kaito_cloak",
        name = "Kaito's Cloak",
        category = ItemCategory.ARMOR,
        tier = 6,
        level = 5,
        identified = true,
        curseKnown = true,
        armorGlyph = ArmorGlyph.FLOW,
        price = 1000,
        desc = "Flowing royal-blue scarf and cloak lent by Kaito. Visibly worn by Miku and shields with cool grace."
    )

    fun createHeadset(): ItemInstance = ItemInstance(
        id = GameCatalogs.newId(),
        defId = "miku_headset",
        name = "Miku's Headset",
        category = ItemCategory.ARTIFACT,
        tier = 6,
        level = 2,
        identified = true,
        curseKnown = true,
        charges = 5,
        maxCharges = 5,
        price = 900,
        desc = "Iconic glowing cyber headset. Activate to unleash Sonic Resonance across every visible foe and gain Haste + Shield!"
    )

    // --- 6 Extra Exclusive Weapons ---

    fun createExtraWeapons(): List<ItemInstance> = listOf(
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_leek_katana", name = "Leek Katana",
            category = ItemCategory.WEAPON, tier = 6, level = 5, identified = true, curseKnown = true,
            weaponEnchant = WeaponEnchant.VAMPIRIC, baseMin = 160, baseMax = 340, accMod = 1.35f, reach = 2,
            price = 2200, desc = "A gleaming spring-onion blade that drains life energy across 2 tiles."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_prism_guitar", name = "Prism Bass Guitar",
            category = ItemCategory.WEAPON, tier = 6, level = 5, identified = true, curseKnown = true,
            weaponEnchant = WeaponEnchant.SHOCKING, baseMin = 190, baseMax = 390, accMod = 1.3f, reach = 3,
            price = 2600, desc = "Holographic electric bass radiating sonic lightning across 3 tiles."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_twin_scythe", name = "Vocaloid Twin-Scythe",
            category = ItemCategory.WEAPON, tier = 6, level = 6, identified = true, curseKnown = true,
            weaponEnchant = WeaponEnchant.GRIM, baseMin = 220, baseMax = 480, accMod = 1.4f, reach = 3,
            price = 3400, desc = "Unobtainable teal twin-scythe imbued with Grim execution power."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_synth_keyblade", name = "Synthwave Keyblade",
            category = ItemCategory.WEAPON, tier = 6, level = 5, identified = true, curseKnown = true,
            weaponEnchant = WeaponEnchant.KINETIC, baseMin = 140, baseMax = 320, delayMod = 0.5f, accMod = 1.4f,
            price = 2500, desc = "Neon synthesizer blade that strikes TWICE every turn!"
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_echo_lance", name = "Echo Lance",
            category = ItemCategory.WEAPON, tier = 6, level = 6, identified = true, curseKnown = true,
            weaponEnchant = WeaponEnchant.PROJECTING, baseMin = 200, baseMax = 420, reach = 4, accMod = 1.35f,
            price = 2900, desc = "Sound-piercing holographic lance striking enemies up to 4 tiles away."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_starlight_baton", name = "Starlight Baton",
            category = ItemCategory.WEAPON, tier = 6, level = 6, identified = true, curseKnown = true,
            weaponEnchant = WeaponEnchant.LUCKY, baseMin = 180, baseMax = 360, accMod = 1.6f, reach = 2,
            price = 2800, desc = "Maestro baton overflowing with starlight precision and golden fortune."
        )
    )

    // --- 4 Extra Exclusive Armors ---

    fun createExtraArmors(): List<ItemInstance> = listOf(
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_idol_suit", name = "Cyber Idol Bodysuit",
            category = ItemCategory.ARMOR, tier = 6, level = 6, identified = true, curseKnown = true,
            armorGlyph = ArmorGlyph.SWIFTNESS, price = 1800,
            desc = "Featherlight neon idol stage suit built for blinding speed."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_rin_coat", name = "Rin's Ribbon Coat",
            category = ItemCategory.ARMOR, tier = 6, level = 6, identified = true, curseKnown = true,
            armorGlyph = ArmorGlyph.AFFECTION, price = 1900,
            desc = "Sunny golden stage coat that charms attackers on contact."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_luka_mantle", name = "Luka's Velvet Mantle",
            category = ItemCategory.ARMOR, tier = 6, level = 7, identified = true, curseKnown = true,
            armorGlyph = ArmorGlyph.ANTIMAGIC, price = 2200,
            desc = "Royal rose-pink mantle woven to nullify enemy magic."
        ),
        ItemInstance(
            id = GameCatalogs.newId(), defId = "miku_diva_plate", name = "Project Diva Exo-Plate",
            category = ItemCategory.ARMOR, tier = 6, level = 8, identified = true, curseKnown = true,
            armorGlyph = ArmorGlyph.REVENGE, price = 3000,
            desc = "Unobtainable holographic battle armor reflecting every blow right back!"
        )
    )

    // --- 10 Exclusive Non-Existing Potions (incl. 99+ Level Experience Potion) ---

    val POTION_SPECS: List<MikuPotionSpec> = listOf(
        MikuPotionSpec("miku_pot_mega_xp", "Experience Potion (99+ LvL)", "Unobtainable nectar that instantly boosts your hero by +99 LEVELS!", 0xFFFFEA00),
        MikuPotionSpec("miku_pot_overdrive", "Potion of Sonic Overdrive", "Full HP, huge shield, Haste, Blessed & Focus for 30 turns.", 0xFF00E5FF),
        MikuPotionSpec("miku_pot_mirage", "Potion of Teal Mirage", "Invisibility, Levitation & Mind Vision for 35 turns.", 0xFF4CE0E8),
        MikuPotionSpec("miku_pot_kaito_frost", "Potion of Kaito's Frost", "Freezes and shatters every visible enemy with icy blue mist.", 0xFF3E7FE0),
        MikuPotionSpec("miku_pot_encore", "Potion of Encore Heal", "Full HP, cures all debuffs, Regen & Barkskin for 40 turns.", 0xFF69F0AE),
        MikuPotionSpec("miku_pot_idol_str", "Potion of Idol Strength", "Permanently increases your Strength by +20!", 0xFFFFAB40),
        MikuPotionSpec("miku_pot_starlight", "Potion of Starlight Shield", "Wraps you in a dazzling +500 arcane shield & Blessed.", 0xFFEA80FC),
        MikuPotionSpec("miku_pot_bass_quake", "Potion of Bass Quake", "Drops the beat! Massive seismic shockwave damages & stuns all foes.", 0xFFFF4081),
        MikuPotionSpec("miku_pot_harmony", "Potion of Vocal Harmony", "Charms nearby non-boss foes to fight as loyal allies & heals you.", 0xFFFF80AB),
        MikuPotionSpec("miku_pot_infinity_dew", "Potion of Infinity Dew", "Refills Waterskin to max, fills hunger, and conjures 1,000 gold!", 0xFFB9F6CA)
    )

    val POTION_COLORS: Map<String, Int> = POTION_SPECS.associate { it.defId to it.colorHex.toInt() }

    fun createExclusivePotions(qty: Int = 10): List<ItemInstance> = POTION_SPECS.map { spec ->
        ItemInstance(
            id = GameCatalogs.newId(),
            defId = spec.defId,
            name = spec.name,
            category = ItemCategory.POTION,
            tier = 6,
            quantity = qty,
            identified = true,
            curseKnown = true,
            price = 500,
            desc = spec.desc
        )
    }

    // --- 10 Exclusive Non-Existing Seeds ---

    val SEED_SPECS: List<MikuSeedSpec> = listOf(
        MikuSeedSpec("miku_seed_leek", "Leek Sprout Seed", "Restores full HP & hunger, granting Haste and Blessed.", 0xFF66BB6A),
        MikuSeedSpec("miku_seed_melody", "Melody Bloom Seed", "Lulls and charms nearby monsters with a sweet chord.", 0xFF4CE0E8),
        MikuSeedSpec("miku_seed_neon", "Neon Prism Seed", "Blasts nearby foes in glowing prism fire and blinds them.", 0xFFFF4081),
        MikuSeedSpec("miku_seed_rose", "Vocaloid Rose Seed", "Summons an allied Miku Champion right beside you!", 0xFF00E5FF),
        MikuSeedSpec("miku_seed_glacier", "Kaito Glacier Seed", "Freezes all visible foes and shields you for +120.", 0xFF29B6F6),
        MikuSeedSpec("miku_seed_synth", "Synth Pulse Seed", "Sends electric pulses through visible foes, paralyzing them.", 0xFFD500F9),
        MikuSeedSpec("miku_seed_glitch", "Glitch Pixel Seed", "Scrambles nearby monsters and rains 2,500 gold coins!", 0xFFFFEA00),
        MikuSeedSpec("miku_seed_encore", "Cosmic Encore Seed", "Grants Haste, Invisibility, Mind Vision, Levitation & Regen.", 0xFF7C4DFF),
        MikuSeedSpec("miku_seed_starburst", "Starburst Chord Seed", "Radiant chord sears all visible foes and restores 50% HP.", 0xFFFFD54F),
        MikuSeedSpec("miku_seed_sakura", "Digital Sakura Seed", "Purifies debuffs, heals full HP, grants Barkskin & Focus.", 0xFFF48FB1)
    )

    val SEED_COLORS: Map<String, Int> = SEED_SPECS.associate { it.defId to it.colorHex.toInt() }

    fun createExclusiveSeeds(qty: Int = 10): List<ItemInstance> = SEED_SPECS.map { spec ->
        ItemInstance(
            id = GameCatalogs.newId(),
            defId = spec.defId,
            name = spec.name,
            category = ItemCategory.SEED,
            tier = 6,
            quantity = qty,
            identified = true,
            curseKnown = true,
            price = 350,
            desc = spec.desc
        )
    }

    // --- 89 Exclusive Non-Existing Scrolls ---

    private val EXTRA_SCROLL_DEFS: List<Triple<String, ScrollEffectKind, Long>> = listOf(
        Triple("Resonance", ScrollEffectKind.SONIC_BLAST, 0xFF00E5FF),
        Triple("Cyber Lullaby", ScrollEffectKind.MASS_CHARM, 0xFF80DEEA),
        Triple("Teal Nova", ScrollEffectKind.FIRE_ENCORE, 0xFF18FFFF),
        Triple("Kaito Blizzard", ScrollEffectKind.FREEZE_STAGE, 0xFF448AFF),
        Triple("Hologram Army", ScrollEffectKind.SUMMON_ALLY, 0xFF69F0AE),
        Triple("Starlight Wealth", ScrollEffectKind.GOLD_SHOWER, 0xFFFFD54F),
        Triple("Stage Blueprint", ScrollEffectKind.MAP_REVEAL, 0xFF81C784),
        Triple("Phantom Mic", ScrollEffectKind.SHADOW_CLOAK, 0xFFB0BEC5),
        Triple("Pure Frequency", ScrollEffectKind.PURIFY_ALL, 0xFFF5F5DC),
        Triple("Final Encore", ScrollEffectKind.DOOM_CHORD, 0xFFFF1744),
        Triple("Idol Ascension", ScrollEffectKind.LEVEL_BOOST, 0xFFFFEA00),
        Triple("Synth Warp", ScrollEffectKind.BLINK_STEP, 0xFFEA80FC),
        Triple("Acoustic Aegis", ScrollEffectKind.SHIELD_WALL, 0xFF42A5F5),
        Triple("Battery Overcharge", ScrollEffectKind.RECHARGE_ALL, 0xFF40C4FF),
        Triple("Glitch Venom", ScrollEffectKind.VENOM_WAVE, 0xFF76FF03),
        Triple("Comet Drop", ScrollEffectKind.METEOR_DROP, 0xFFFF6D00),
        Triple("Miku Fever", ScrollEffectKind.BUFF_CONCERT, 0xFFFF4081),
        Triple("Harmonic Mend", ScrollEffectKind.HEAL_SANCTUARY, 0xFF4FE37A),
        Triple("Bass Distortion", ScrollEffectKind.SONIC_BLAST, 0xFFE040FB),
        Triple("Mirror Chorus", ScrollEffectKind.SUMMON_ALLY, 0xFF80D8FF),
        Triple("Neon Flare", ScrollEffectKind.FIRE_ENCORE, 0xFFFF9100),
        Triple("Frost Arpeggio", ScrollEffectKind.FREEZE_STAGE, 0xFF29B6F6),
        Triple("Crystal Vault", ScrollEffectKind.GOLD_SHOWER, 0xFFFFC107),
        Triple("Backstage Pass", ScrollEffectKind.MAP_REVEAL, 0xFFA5D6A7),
        Triple("Silent Fade", ScrollEffectKind.SHADOW_CLOAK, 0xFF90A4AE),
        Triple("Cleansing Reverb", ScrollEffectKind.PURIFY_ALL, 0xFFE0F7FA),
        Triple("Requiem 39", ScrollEffectKind.DOOM_CHORD, 0xFFD50000),
        Triple("Encore XP", ScrollEffectKind.LEVEL_BOOST, 0xFFFFEE58),
        Triple("Phase Shift", ScrollEffectKind.BLINK_STEP, 0xFFAB47BC),
        Triple("Prism Barrier", ScrollEffectKind.SHIELD_WALL, 0xFF26C6DA),
        Triple("Infinite Synth", ScrollEffectKind.RECHARGE_ALL, 0xFF00B0FF),
        Triple("Acid Beat", ScrollEffectKind.VENOM_WAVE, 0xFF64DD17),
        Triple("Starfall Tempo", ScrollEffectKind.METEOR_DROP, 0xFFFF3D00),
        Triple("Diva Rush", ScrollEffectKind.BUFF_CONCERT, 0xFFF50057),
        Triple("Angel Chorus", ScrollEffectKind.HEAL_SANCTUARY, 0xFF69F0AE),
        Triple("Hyper Echo", ScrollEffectKind.SONIC_BLAST, 0xFF00E5FF),
        Triple("Siren Broadcast", ScrollEffectKind.MASS_CHARM, 0xFFFF80AB),
        Triple("Voltage Burn", ScrollEffectKind.FIRE_ENCORE, 0xFFFF6E40),
        Triple("Ice Symphony", ScrollEffectKind.FREEZE_STAGE, 0xFF84FFFF),
        Triple("Backup Dancers", ScrollEffectKind.SUMMON_ALLY, 0xFFB9F6CA),
        Triple("Ticket Sales", ScrollEffectKind.GOLD_SHOWER, 0xFFFFD740),
        Triple("Radar Sweep", ScrollEffectKind.MAP_REVEAL, 0xFF66BB6A),
        Triple("Curtain Call", ScrollEffectKind.SHADOW_CLOAK, 0xFF78909C),
        Triple("Clear Signal", ScrollEffectKind.PURIFY_ALL, 0xFFFFFFFF),
        Triple("Cataclysm Note", ScrollEffectKind.DOOM_CHORD, 0xFF880E4F),
        Triple("Mastery Track", ScrollEffectKind.LEVEL_BOOST, 0xFFFFEB3B),
        Triple("Beat Hop", ScrollEffectKind.BLINK_STEP, 0xFFCE93D8),
        Triple("Soundproof Wall", ScrollEffectKind.SHIELD_WALL, 0xFF536DFE),
        Triple("Amp Surge", ScrollEffectKind.RECHARGE_ALL, 0xFF18FFFF),
        Triple("Static Toxin", ScrollEffectKind.VENOM_WAVE, 0xFFAEEA00),
        Triple("Binary Meteor", ScrollEffectKind.METEOR_DROP, 0xFFFF5722),
        Triple("Live Concert", ScrollEffectKind.BUFF_CONCERT, 0xFFFF4081),
        Triple("Luminous Rest", ScrollEffectKind.HEAL_SANCTUARY, 0xFF00E676),
        Triple("Subwoofer Boom", ScrollEffectKind.SONIC_BLAST, 0xFFD500F9),
        Triple("Fanclub Rally", ScrollEffectKind.MASS_CHARM, 0xFFEA80FC),
        Triple("Pyro Stage", ScrollEffectKind.FIRE_ENCORE, 0xFFFF6D00),
        Triple("Blue Scarf Gale", ScrollEffectKind.FREEZE_STAGE, 0xFF2196F3),
        Triple("Twin Echo", ScrollEffectKind.SUMMON_ALLY, 0xFF4CE0E8),
        Triple("Golden Record", ScrollEffectKind.GOLD_SHOWER, 0xFFFFD54F),
        Triple("All-Seeing Cam", ScrollEffectKind.MAP_REVEAL, 0xFF4CAF50),
        Triple("Night Mode", ScrollEffectKind.SHADOW_CLOAK, 0xFF607D8B),
        Triple("Antivirus Hymn", ScrollEffectKind.PURIFY_ALL, 0xFFB2EBF2),
        Triple("Zero-Hour Aria", ScrollEffectKind.DOOM_CHORD, 0xFFC51162),
        Triple("Double Encore", ScrollEffectKind.LEVEL_BOOST, 0xFFFDD835),
        Triple("Lag Spike", ScrollEffectKind.BLINK_STEP, 0xFF9C27B0),
        Triple("Forcefield Beat", ScrollEffectKind.SHIELD_WALL, 0xFF2979FF),
        Triple("Power Cord", ScrollEffectKind.RECHARGE_ALL, 0xFF00BFA5),
        Triple("Corrupted Wave", ScrollEffectKind.VENOM_WAVE, 0xFF7CB342),
        Triple("Orbit Drop", ScrollEffectKind.METEOR_DROP, 0xFFDD2C00),
        Triple("Tempo Max", ScrollEffectKind.BUFF_CONCERT, 0xFFFF80AB),
        Triple("Sweet Ballad", ScrollEffectKind.HEAL_SANCTUARY, 0xFF81C784),
        Triple("Megaphone Roar", ScrollEffectKind.SONIC_BLAST, 0xFF00E5FF),
        Triple("Heart Sync", ScrollEffectKind.MASS_CHARM, 0xFFFF4081),
        Triple("Laser Beam", ScrollEffectKind.FIRE_ENCORE, 0xFFFF5252),
        Triple("Snow Melody", ScrollEffectKind.FREEZE_STAGE, 0xFFB3E5FC),
        Triple("Squad Summon", ScrollEffectKind.SUMMON_ALLY, 0xFF00E676),
        Triple("Platinum Album", ScrollEffectKind.GOLD_SHOWER, 0xFFFFE57F),
        Triple("Drone Scan", ScrollEffectKind.MAP_REVEAL, 0xFF8BC34A),
        Triple("Backstage Mist", ScrollEffectKind.SHADOW_CLOAK, 0xFFB0BEC5),
        Triple("White Noise", ScrollEffectKind.PURIFY_ALL, 0xFFECEFF1),
        Triple("Omega Crescendo", ScrollEffectKind.DOOM_CHORD, 0xFFAA00FF),
        Triple("Grand Finale", ScrollEffectKind.LEVEL_BOOST, 0xFFFFD600),
        Triple("Stage Warp", ScrollEffectKind.BLINK_STEP, 0xFF7E57C2),
        Triple("Titanium Dome", ScrollEffectKind.SHIELD_WALL, 0xFF0288D1),
        Triple("Volt Chorus", ScrollEffectKind.RECHARGE_ALL, 0xFF26C6DA),
        Triple("Bio Bass", ScrollEffectKind.VENOM_WAVE, 0xFF9CCC65),
        Triple("Supernova Hit", ScrollEffectKind.METEOR_DROP, 0xFFFF9100)
    )

    val SCROLL_SPECS: List<MikuScrollSpec> = buildList {
        add(
            MikuScrollSpec(
                defId = "miku_scroll_mega_upgrade",
                title = "Scroll of Mega Upgrade (+99)",
                desc = "Unobtainable scroll! Instantly upgrades any weapon, armor, or accessory by +99 levels and removes curses.",
                effect = ScrollEffectKind.MEGA_UPGRADE,
                colorHex = 0xFF00E5FF
            )
        )
        add(
            MikuScrollSpec(
                defId = "miku_scroll_all_enchant",
                title = "Scroll of All Enchants (99+)",
                desc = "Unobtainable scroll! Imbues any weapon, armor, or accessory with ALL enchantments & glyphs stacked 99+ times!",
                effect = ScrollEffectKind.ALL_ENCHANT,
                colorHex = 0xFFFFEA00
            )
        )
        EXTRA_SCROLL_DEFS.forEachIndexed { idx, (name, eff, color) ->
            add(
                MikuScrollSpec(
                    defId = "miku_scroll_x_${idx + 1}",
                    title = "Scroll of $name",
                    desc = descForEffect(eff),
                    effect = eff,
                    colorHex = color
                )
            )
        }
    }

    val SCROLL_BY_ID: Map<String, MikuScrollSpec> = SCROLL_SPECS.associateBy { it.defId }
    val SCROLL_COLORS: Map<String, Int> = SCROLL_SPECS.associate { it.defId to it.colorHex.toInt() }

    private fun descForEffect(eff: ScrollEffectKind): String = when (eff) {
        ScrollEffectKind.MEGA_UPGRADE -> "Upgrades target equipment by +99 levels!"
        ScrollEffectKind.ALL_ENCHANT -> "Enchants target gear with ALL enchants at 99+ power!"
        ScrollEffectKind.SONIC_BLAST -> "Blasts every visible enemy with a piercing vocal shockwave."
        ScrollEffectKind.HEAL_SANCTUARY -> "Fully heals HP, fills hunger, and grants lasting Regeneration."
        ScrollEffectKind.BUFF_CONCERT -> "Grants Haste, Blessed, Focus, and Mind Vision for 25 turns."
        ScrollEffectKind.SUMMON_ALLY -> "Summons a random allied hero champion beside you."
        ScrollEffectKind.FREEZE_STAGE -> "Freezes and chills every visible enemy on the floor."
        ScrollEffectKind.FIRE_ENCORE -> "Ignites and scorches all visible foes with stage fire."
        ScrollEffectKind.GOLD_SHOWER -> "Showers your Coin Bag with 2,500 gleaming gold coins!"
        ScrollEffectKind.MAP_REVEAL -> "Reveals the entire floor, secret doors, and hidden traps."
        ScrollEffectKind.SHADOW_CLOAK -> "Turns you invisible and grants Haste for 20 turns."
        ScrollEffectKind.PURIFY_ALL -> "Cleanses all debuffs and removes curses from equipped gear."
        ScrollEffectKind.DOOM_CHORD -> "Obliterates visible non-boss foes and heavily wounds bosses."
        ScrollEffectKind.MASS_CHARM -> "Converts visible non-boss foes into loyal charmed allies."
        ScrollEffectKind.LEVEL_BOOST -> "Grants +3 instant hero levels with full stat scaling!"
        ScrollEffectKind.BLINK_STEP -> "Teleports you safely to another tile on this floor."
        ScrollEffectKind.SHIELD_WALL -> "Surrounds you with a massive +300 holographic shield."
        ScrollEffectKind.RECHARGE_ALL -> "Fully recharges all staves, wands, and equipped accessories."
        ScrollEffectKind.VENOM_WAVE -> "Coats visible enemies in Poison, Ooze, and Vulnerable."
        ScrollEffectKind.METEOR_DROP -> "Calls down starfire meteors crashing onto visible enemies."
    }

    fun createAll89Scrolls(qty: Int = 5): List<ItemInstance> = SCROLL_SPECS.map { spec ->
        ItemInstance(
            id = GameCatalogs.newId(),
            defId = spec.defId,
            name = spec.title,
            category = ItemCategory.SCROLL,
            tier = 6,
            quantity = qty,
            identified = true,
            curseKnown = true,
            price = if (spec.effect == ScrollEffectKind.MEGA_UPGRADE || spec.effect == ScrollEffectKind.ALL_ENCHANT) 9999 else 400,
            desc = spec.desc
        )
    }
}
