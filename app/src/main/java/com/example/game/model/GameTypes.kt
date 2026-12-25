package com.example.game.model

import kotlin.math.floor
import kotlin.math.sqrt

enum class ScreenState {
    TITLE,
    HERO_SELECT,
    PLAYING,
    GAME_OVER,
    VICTORY
}

enum class Region(val displayName: String, val depthRange: IntRange) {
    SEWERS("Sewers", 1..5),
    PRISON("Prison", 6..10),
    CAVES("Caves", 11..15),
    CITY("Dwarven City", 16..20),
    HALLS("Demon Halls", 21..25),
    CASTLE("Grand Castle", 99..99);

    companion object {
        fun forDepth(depth: Int): Region = when {
            depth == 98 || depth == 99 -> CASTLE
            depth == 101 -> HALLS
            depth == 102 -> CITY
            depth == 103 -> SEWERS
            depth <= 5 -> SEWERS
            depth <= 10 -> PRISON
            depth <= 15 -> CAVES
            depth <= 20 -> CITY
            else -> HALLS
        }
    }
}

enum class Tile(
    val passable: Boolean,
    val blocksLos: Boolean,
    val flammable: Boolean = false
) {
    EMPTY(false, true),
    WALL(false, true),
    WALL_DECO(false, true),
    FLOOR(true, false),
    FLOOR_SPECIAL(true, false),
    DOOR(true, true, true),
    OPEN_DOOR(true, false, true),
    LOCKED_DOOR(false, true),
    SECRET_DOOR(false, true),
    ENTRANCE(true, false),
    EXIT(true, false),
    WATER(true, false),
    GRASS(true, false, true),
    HIGH_GRASS(true, true, true),
    EMBERS(true, false),
    CHASM(false, false),
    BARRICADE(false, true, true),
    ALCHEMY(true, false),
    PEDESTAL(true, false),
    STATUE(false, false),
    TRAP_HIDDEN(true, false),
    TRAP_VISIBLE(true, false),
    TRAP_TRIGGERED(true, false)
}

enum class TrapKind(val label: String, val desc: String) {
    DART("Dart Trap", "Fires poisoned darts at intruders."),
    BURNING("Blazing Trap", "Engulfs the tile in scorching flames."),
    ALARM("Alarm Trap", "Alerts nearby monsters to your presence."),
    TELEPORT("Warp Trap", "Teleports the victim elsewhere on the floor."),
    POISON("Venom Trap", "Releases a toxic cloud of poison gas."),
    FROST("Chilling Trap", "Freezes and slows anything caught inside."),
    GRIPPING("Gripping Trap", "Causes heavy bleeding and roots the target."),
    ROCKFALL("Rockfall Trap", "Drops ceiling debris on the room."),
    SUMMON("Summoning Trap", "Calls forth dungeon monsters.")
}

enum class HeroClass(
    val title: String,
    val tagline: String,
    val perkSummary: String,
    val baseHp: Int,
    val baseStr: Int,
    val baseAtkSkill: Int,
    val baseDefSkill: Int,
    val subClassA: String,
    val subClassB: String
) {
    WARRIOR(
        title = "Warrior",
        tagline = "Stalwart Frontliner",
        perkSummary = "Broken Seal shields absorb hits. Starts with Worn Shortsword & Throwing Stones.",
        baseHp = 20, baseStr = 10, baseAtkSkill = 10, baseDefSkill = 5,
        subClassA = "Berserker", subClassB = "Gladiator"
    ),
    MAGE(
        title = "Mage",
        tagline = "Arcane Scholar",
        perkSummary = "Staff fires recharging magic bolts. Starts with Magic Missile Staff.",
        baseHp = 20, baseStr = 10, baseAtkSkill = 10, baseDefSkill = 5,
        subClassA = "Battlemage", subClassB = "Warlock"
    ),
    ROGUE(
        title = "Rogue",
        tagline = "Shadow Striker",
        perkSummary = "+75% dagger surprise damage & Cloak of Shadows stealth charges.",
        baseHp = 20, baseStr = 10, baseAtkSkill = 10, baseDefSkill = 5,
        subClassA = "Assassin", subClassB = "Freerunner"
    ),
    HUNTRESS(
        title = "Huntress",
        tagline = "Keen Marksman",
        perkSummary = "Fast Studded Gloves & infinite-ammo Spirit Bow that scales with level.",
        baseHp = 20, baseStr = 10, baseAtkSkill = 10, baseDefSkill = 5,
        subClassA = "Sniper", subClassB = "Warden"
    ),
    DUELIST(
        title = "Duelist",
        tagline = "Blade Virtuoso",
        perkSummary = "Agile Rapier grants +1 DEF & lunging strike. Starts with Throwing Spikes.",
        baseHp = 20, baseStr = 10, baseAtkSkill = 10, baseDefSkill = 5,
        subClassA = "Champion", subClassB = "Monk"
    ),
    CLERIC(
        title = "Cleric",
        tagline = "Radiant Keeper",
        perkSummary = "Accurate Cudgel (+40% ACC) & Holy Tome casting Guiding Light.",
        baseHp = 20, baseStr = 10, baseAtkSkill = 10, baseDefSkill = 5,
        subClassA = "Priest", subClassB = "Paladin"
    ),
    BLOXY(
        title = "Bloxy",
        tagline = "Noob Baller",
        perkSummary = "Starts with Noob Head (90-320 dmg), Revenge Noob Shirt, Baller Ring, 10x Red Balls (90 dmg), 3 weapons, 4 accessories, 6x all scrolls & 7x all potions.",
        baseHp = 40, baseStr = 12, baseAtkSkill = 14, baseDefSkill = 8,
        subClassA = "Baller", subClassB = "Noob King"
    ),
    MIKU(
        title = "Miku",
        tagline = "Cyber Vocaloid",
        perkSummary = "Wears Kaito's Cloak & Headset with her Signature Mic. Starts with 6 extra weapons, 4 extra armors, exclusive potions (incl. 99+ XP), seeds & 89 scrolls (Mega +99 Upgrade & All-Enchant 99+).",
        baseHp = 60, baseStr = 14, baseAtkSkill = 16, baseDefSkill = 10,
        subClassA = "Diva", subClassB = "Synth Star"
    ),
    DOOMED(
        title = "Doomed",
        tagline = "Plague Reaper",
        perkSummary = "All-black 1900s plague doctor wielding the Harvest Scythe. Reaps souls with wide sweeping arcs, heals on kills, and wears the Plague Coat.",
        baseHp = 28, baseStr = 11, baseAtkSkill = 13, baseDefSkill = 7,
        subClassA = "Plaguebearer", subClassB = "Grim Harvest"
    )
}

enum class ItemCategory {
    WEAPON, ARMOR, THROWN, WAND, ARTIFACT, RING, POTION, SCROLL, SEED, FOOD, WATERSKIN, KEY, GOLD, AMULET, BAG, MISC
}

enum class WandKind(val title: String, val colorHex: Long, val baseCharges: Int, val desc: String) {
    MAGIC_MISSILE("Wand of Magic Missile", 0xFF53A8FF, 4, "Fires dependable bolts of pure arcane force that scale with upgrades."),
    LIGHTNING("Wand of Lightning", 0xFF80D8FF, 4, "Hurls crackling arcs that jump to nearby enemies (stronger in water!)."),
    FIREBLAST("Wand of Fireblast", 0xFFFF6D00, 4, "Scorches foes with a fiery cone that ignites targets and tall grass."),
    FROST("Wand of Frost", 0xFF29B6F6, 4, "Blasts icy shards that chill and freeze enemies solid."),
    DISINTEGRATION("Wand of Disintegration", 0xFFFF1744, 4, "Projects a piercing ruby beam that sears straight through foes."),
    PRISMATIC_LIGHT("Wand of Prismatic Light", 0xFFFFF59D, 4, "Dazzles monsters with radiant light, blinding them and revealing traps."),
    CORROSION("Wand of Corrosion", 0xFF7CB342, 4, "Releases a venomous splash that applies corrosive ooze and poison."),
    REGROWTH("Wand of Regrowth", 0xFF4FE37A, 4, "Roots targets in thorny vines and sprouts lush grass around them."),
    BLAST_WAVE("Wand of Blast Wave", 0xFFCFD8DC, 4, "Detonates a concussive shockwave that blasts enemies backward."),
    WARDING("Wand of Warding", 0xFFCE93D8, 4, "Strikes with force while wrapping you in a protective arcane shield."),
    VAMPIRIC("Wand of Blood Drain", 0xFFE53935, 4, "Siphons crimson vitality from foes, healing you for 40% of damage dealt."),
    CHRONO("Wand of Time Freeze", 0xFF40C4FF, 4, "Warps time to chill and paralyze foes while granting you Haste."),
    SOLAR("Wand of Solar Flare", 0xFFFFD54F, 4, "Calls down blazing sunlight that burns nearby foes and blesses you."),
    GRAVITY("Wand of Gravity", 0xFF7C4DFF, 4, "Implodes space to pull nearby enemies inward and leave them Vulnerable."),
    SHADOW("Wand of Shadow Bolt", 0xFF6A1B9A, 4, "Fires cursed twilight bolts inflicting Hex, Blind, and Terror."),
    THUNDER("Wand of Thunderclap", 0xFF00B0FF, 4, "Detonates a deafening thunder shock across a wide area, stunning foes."),
    CRYSTAL("Wand of Crystal Shard", 0xFF00E5FF, 5, "Launches razor quartz shards that slice deep and inflict Bleeding."),
    NECRO("Wand of Soul Call", 0xFF69F0AE, 4, "Sears a foe with necrotic flame and can summon a spectral ally shade.")
}

enum class BagTab(val title: String, val shortLabel: String) {
    MAIN("Backpack", "PACK"),
    SCROLL_HOLDER("Scroll Holder", "SCRL"),
    POTION_HOLDER("Potion Holder", "POTN"),
    SEED_POUCH("Seed Pouch", "SEED"),
    ACCESSORY_HOLDER("Accessory Holder", "ACCS"),
    WEAPON_BAG("Weapon Bag", "WEAP"),
    ARMOR_BAG("Armor Bag", "ARMR"),
    COIN_BAG("Coin Bag", "GOLD")
}

enum class SeedKind(val title: String, val desc: String, val colorHex: Long) {
    SUNGRASS("Sungrass Seed", "Healing herb that restores steady health over time.", 0xFFFFD54F),
    FIREBLOOM("Firebloom Seed", "Ignites nearby tiles and sets foes ablaze.", 0xFFFF6D00),
    ICECAP("Icecap Seed", "Freezes and chills enemies in frosty mist.", 0xFF29B6F6),
    SORROWMOSS("Sorrowmoss Seed", "Inflicts lingering venom on struck targets.", 0xFF7CB342),
    BLINDWEED("Blindweed Seed", "Blinds nearby monsters and breaks their focus.", 0xFFB39DDB),
    STORMVINE("Stormvine Seed", "Infuses air with lightning, dazing enemies.", 0xFF4DD0E1),
    FADELEAF("Fadeleaf Seed", "Teleports you or a foe to a random room.", 0xFFAED581),
    DREAMFOIL("Dreamfoil Seed", "Purifies debuffs or puts enemies to sleep.", 0xFFF48FB1),
    EARTHROOT("Earthroot Seed", "Coats you in stony barkskin armor.", 0xFFBCAAA4),
    SWIFTTHISTLE("Swiftthistle Seed", "Grants a burst of swift haste.", 0xFF80CBC4),
    PUMPKIN("Pumpkin Seed", "Coats you in thick Barkskin and a protective shield.", 0xFFFF8F00),
    ORANGE("Orange Seed", "Zesty citrus burst that heals, feeds, and purifies debuffs.", 0xFFFFA726),
    APPLE("Apple Seed", "Crisp healing fruit that restores health and regeneration.", 0xFFE53935),
    WATERMELON("Watermelon Seed", "Juicy refreshment that heals, feeds, and douses fire and ooze.", 0xFFFF5252),
    STARFRUIT("Starfruit Seed", "Radiant starlight granting Blessed, Mind Vision, and Haste.", 0xFFFFEE58),
    STARDEMONITE("Stardemonite Seed", "Unleashes demonic starfire that blasts and burns nearby foes.", 0xFFD500F9),
    UNOBTAINABLE_URAS("Unobtainable Uras Seed", "Mythic cosmic seed that obliterates nearby non-boss foes and empowers you.", 0xFF00E5FF),
    S15_SILVIA_SEED("S15 Silvia Seed (April Fools)", "April Fools update seed! Confetti chaos turns foes into sleeping charmed fools and showers gold.", 0xFFFF4081)
}

enum class FoodKind(val defId: String, val displayName: String, val hungerRestore: Float, val price: Int, val desc: String) {
    RATION("ration", "Food Ration", 220f, 30, "Nourishing provisions that restore hunger and calm a growling stomach."),
    TURKEY("turkey", "Turkey", 450f, 65, "Golden roasted turkey that completely fills hunger and heals plenty of HP."),
    MILITARY_MRE("military_mre", "Unobtainable Military MRE", 450f, 160, "Legendary tactical ration. Full hunger, full HP, shield barrier, and Blessed."),
    PIE("pie", "Pie", 360f, 55, "Warm sweet dungeon pie granting rich hunger recovery, healing, and Haste."),
    BIG_TURKEY("big_turkey", "Big Turkey", 450f, 400, "Mega feast that fills hunger and triggers ALL 15 potion effects at once!"),
    BREAD("bread", "Crusty Bread", 180f, 25, "Warm baked loaf that eases hunger and restores 4 HP."),
    CHEESE("cheese", "Cave Cheese", 200f, 32, "Aged underground wheel restoring hunger and 6 HP."),
    APPLE("golden_apple", "Golden Apple", 210f, 48, "Crisp enchanted apple restoring 10 HP and granting Blessed."),
    BERRY_CAKE("berry_cake", "Sunberry Cake", 250f, 52, "Sweet glazed tart restoring hunger and granting Regeneration."),
    ROAST_BEEF("roast_beef", "Roast Beef", 340f, 62, "Hearty seared beef filling hunger and restoring 14 HP."),
    STEW("mushroom_stew", "Mushroom Stew", 310f, 58, "Steaming savory bowl that cures Poison and Ooze."),
    HONEY("royal_honey", "Royal Honey", 190f, 46, "Amber nectar jar granting Regeneration and Haste."),
    FISH("grilled_trout", "Grilled Trout", 270f, 42, "Crisp river catch restoring hunger and 8 HP."),
    RAMEN("hero_ramen", "Hero Ramen", 380f, 74, "Spicy dungeon bowl filling hunger with Haste and Blessed."),
    SUSHI("crystal_sushi", "Crystal Sushi", 240f, 64, "Fine glowing rolls granting Mind Vision and brief Invisibility."),
    CHOCOLATE("dark_chocolate", "Dark Chocolate", 160f, 40, "Rich bitter bar granting Haste and sharp Focus."),
    DRAGON_PEPPER("dragon_pepper", "Dragon Pepper", 150f, 50, "Blazing pepper pod granting Focus and Blessed might."),
    SOUP("herb_soup", "Herb Soup", 290f, 48, "Calming green broth purging negative ailments and healing 10 HP."),
    WAFFLE("amber_waffle", "Amber Waffle", 280f, 54, "Fluffy golden treat granting hunger recovery and +12 shield."),
    STEAK("wyrm_steak", "Wyrm Steak", 420f, 88, "Prime subterranean cut restoring 20 HP, +18 shield, and Blessed."),
    NECTAR("starlight_nectar", "Starlight Nectar", 350f, 96, "Luminous drink-feast granting +25% HP, +20 shield, Regen & Haste.")
}

enum class WeaponEnchant(val title: String, val desc: String, val rarity: Int) {
    BLAZING("Blazing", "Ignites foes for bonus fire damage.", 1),
    CHILLING("Chilling", "Slows enemies and lowers their speed.", 1),
    KINETIC("Kinetic", "Conserves overkill damage for the next strike.", 1),
    SHOCKING("Shocking", "Arcs lightning to nearby enemies.", 1),
    BLOCKING("Blocking", "Grants a small protective barrier on hit.", 2),
    BLOOMING("Blooming", "Sprouts tall grass around struck foes.", 2),
    ELASTIC("Elastic", "Knocks targets back across the floor.", 2),
    LUCKY("Lucky", "Boosts gold and item drops on kill.", 2),
    PROJECTING("Projecting", "Extends melee reach by +1 tile.", 2),
    UNSTABLE("Unstable", "Triggers a random enchantment effect.", 2),
    CORRUPTING("Corrupting", "Sometimes turns slain foes into allies.", 3),
    GRIM("Grim", "Rare chance to instantly execute wounded foes.", 3),
    VAMPIRIC("Vampiric", "Drains life energy to heal the wielder.", 3)
}

enum class WeaponCurse(val title: String, val desc: String) {
    ANNOYING("Annoying", "Loudly attracts nearby monsters."),
    DAZZLING("Dazzling", "Occasionally blinds attacker and target."),
    DISPLACING("Displacing", "Randomly blinks struck enemies away."),
    EXPLOSIVE("Explosive", "Builds up volatile energy and detonates."),
    FRIENDLY("Friendly", "Sometimes charms the target and hero."),
    POLARIZED("Polarized", "Deals either devastating hits or nothing."),
    SACRIFICIAL("Sacrificial", "Causes heavy bleeding on the wielder."),
    WAYWARD("Wayward", "Greatly lowers hit accuracy.")
}

enum class ArmorGlyph(val title: String, val desc: String, val rarity: Int) {
    OBFUSCATION("Obfuscation", "Makes you harder for monsters to notice.", 1),
    SWIFTNESS("Swiftness", "Increases movement speed when foes are far.", 1),
    VISCOSITY("Viscosity", "Defers part of incoming damage over time.", 1),
    POTENTIAL("Potential", "Recharges wands and artifacts when hit.", 1),
    BRIMSTONE("Brimstone", "Grants fire immunity and burning heals.", 2),
    STONE("Stone", "Converts evasion into steady damage reduction.", 2),
    ENTANGLEMENT("Entanglement", "Roots you in bark for massive armor.", 2),
    REPULSION("Repulsion", "Blasts melee attackers backward.", 2),
    CAMOUFLAGE("Camouflage", "Grants stealth when stepping into tall grass.", 2),
    FLOW("Flow", "Move rapidly across water tiles.", 2),
    AFFECTION("Affection", "May charm attackers who strike you.", 3),
    ANTIMAGIC("Anti-Magic", "Reduces damage from magical bolts.", 3),
    THORNS("Thorns", "Causes attackers to bleed heavily.", 3),
    REVENGE("Revenge", "Deals the exact damage an attacker gives you right back.", 3)
}

enum class ArmorCurse(val title: String, val desc: String) {
    ANTI_ENTROPY("Anti-Entropy", "Freezes you while setting attackers ablaze."),
    BULK("Bulk", "Adds heavy weight, slowing movement."),
    CORROSION("Corrosion", "Covers attackers and wearer in acid ooze."),
    DISPLACEMENT("Displacement", "Randomly teleports you when struck."),
    METABOLISM("Metabolism", "Drains hunger to mend a few HP."),
    MULTIPLICITY("Multiplicity", "Occasionally spawns mirror illusions or foes."),
    OVERGROWTH("Overgrowth", "Sprouts unpredictable vegetation."),
    STENCH("Stench", "Releases toxic gas when struck.")
}

enum class PotionKind(val title: String, val desc: String, val colorName: String, val colorHex: Long) {
    HEALING("Healing", "Restores full health and cures poison, bleeding, and ooze.", "Crimson", 0xFFE53935),
    STRENGTH("Strength", "Permanently increases your Strength by +1.", "Amber", 0xFFFFB300),
    LIQUID_FLAME("Liquid Flame", "Ignites the target tile and spreads fire.", "Fiery", 0xFFFF6D00),
    FROST("Frost", "Chills and freezes enemies in a cold mist.", "Azure", 0xFF29B6F6),
    MIND_VISION("Mind Vision", "Reveals all monsters on the current floor.", "Emerald", 0xFF66BB6A),
    INVISIBILITY("Invisibility", "Renders you unseen until you attack.", "Silver", 0xFFB0BEC5),
    TOXIC_GAS("Toxic Gas", "Deals choking venom damage to nearby creatures.", "Lime", 0xFF9CCC65),
    PARALYTIC_GAS("Paralytic Gas", "Stuns creatures caught in the fumes.", "Ochre", 0xFFD4AC0D),
    PURITY("Purity", "Cleanses debuffs and shields from gases.", "Ivory", 0xFFF5F5DC),
    HASTE("Haste", "Doubles movement speed for several turns.", "Magenta", 0xFFEC407A),
    EXPERIENCE("Experience", "Instantly grants a full hero level up.", "Gold", 0xFFFFD54F),
    LEVITATION("Levitation", "Lets you float over traps and chasms.", "Cyan", 0xFF26C6DA),
    DRAGONS_BREATH("Dragon's Breath", "Unleashes a roaring cone of searing flame.", "Scarlet", 0xFFFF3D00),
    SHIELDING("Shielding", "Grants a massive protective arcane barrier.", "Sapphire", 0xFF42A5F5),
    BERSERKER_BREW("Berserker Brew", "Heals moderately and blesses your strikes.", "Violet", 0xFFAB47BC)
}

enum class ScrollKind(val title: String, val desc: String, val rune: String) {
    UPGRADE("Upgrade", "Permanently upgrades an item by +1 and weakens curses.", "KAUNAN"),
    IDENTIFY("Identify", "Reveals an item's true enchantment, level, and curse.", "SOWILO"),
    REMOVE_CURSE("Remove Curse", "Cleanses dark magic from your equipped gear.", "ODAL"),
    ENCHANT("Enchant", "Imbues a weapon with an enchantment or armor with a glyph.", "ANSUZ"),
    MAGIC_MAPPING("Magic Mapping", "Reveals the entire floor layout and secrets.", "ALGIZ"),
    TELEPORTATION("Teleportation", "Instantly warps you to a random room.", "RAIDO"),
    RAGE("Rage", "Infuriates nearby monsters and forces them to fight.", "TIWAZ"),
    LULLABY("Lullaby", "Puts visible enemies into a deep healing sleep.", "BERKANAN"),
    MIRROR_IMAGE("Mirror Image", "Summons illusory echoes to shield you.", "DAGAZ"),
    RETRIBUTION("Retribution", "Unleashes a devastating blast hitting all visible foes.", "THURISAZ"),
    TERROR("Terror", "Sends nearby monsters fleeing in panic.", "NAUDIZ"),
    RECHARGING("Recharging", "Fully restores wand, staff, and artifact charges.", "GEBO"),
    TRANSMUTATION("Transmutation", "Reforges an item into a different item of equal tier.", "INGWAZ"),
    DEATH("Death", "Obliterates all visible non-boss foes and severely wounds bosses.", "HAGALAZ"),
    SANCTITY("Sanctity", "Purifies every debuff and restores sacred shield.", "ELHAZ"),
    FORESIGHT("Foresight", "Grants Mind Vision and reveals traps across the floor.", "EIHWAZ"),
    SIRENS("Sirens", "Charms all visible enemies to fight alongside you.", "LAGUZ"),
    DREAD("Dread", "Inflicts terror and weakness on every enemy on the floor.", "ISA"),
    PRISMATIC_IMAGE("Prismatic Image", "Surrounds you in glowing prism armor and haste.", "PERTH"),
    PSIONIC_BLAST("Psionic Blast", "Crushes visible minds for huge unresistable damage.", "THURZ"),
    ANTI_MAGIC("Anti-Magic", "Grants lasting blessing and magical protection.", "MANNAZ"),
    CHALLENGE("Challenge", "Grants Berserk focus and rallies nearby foes.", "OTHALA"),
    MYSTICAL_ENERGY("Mystical Energy", "Overcharges every artifact and staff.", "JERA"),
    GREED("Greed", "Conjures a shower of gleaming dungeon gold.", "FEHU"),
    DECAY("Decay", "Corrodes visible monsters with deadly poison and ooze.", "URUZ"),
    REBIRTH("Rebirth", "Restores full health, hunger, and clears all curses.", "WUNJO")
}

enum class RingKind(val title: String, val desc: String) {
    MIGHT("Ring of Might", "+1 Strength per level and extra max HP."),
    FUROR("Ring of Furor", "Increases weapon attack speed."),
    HASTE("Ring of Haste", "Increases movement speed across the dungeon."),
    EVASION("Ring of Evasion", "Boosts defense skill against incoming attacks."),
    ACCURACY("Ring of Accuracy", "Sharpens precision and hit chance."),
    TENACITY("Ring of Tenacity", "Reduces damage taken when HP runs low."),
    ELEMENTS("Ring of Elements", "Resists magic, fire, frost, and venom."),
    ENERGY("Ring of Energy", "Accelerates wand and artifact recharging."),
    BALLER("Baller Ring", "Automatically throws a red ball at a nearby enemy every turn.")
}

enum class ArtifactKind(val title: String, val desc: String, val maxCharges: Int) {
    CLOAK_OF_SHADOWS("Cloak of Shadows", "Grants invisibility for surprise strikes and escapes.", 4),
    HOLY_TOME("Holy Tome", "Casts Guiding Light to sear and illuminate enemies.", 4),
    MAGE_STAFF("Mage's Staff", "Fires recharging arcane bolts at ranged foes.", 4),
    SPIRIT_BOW("Spirit Bow", "Fires infinite enchanted arrows from a distance.", 999),
    DEAD_ROSE("Dead Rose", "Haunted accessory. Summons a ghostly shade ally to strike foes.", 4),
    GOD_CROSS("God Cross", "Sacred relic. Grants radiant shield, blesses strikes & cheats death once!", 3),
    CHALICE_OF_BLOOD("Chalice of Blood", "Boosts passive HP regeneration across the dungeon.", 0),
    HORN_OF_PLENTY("Horn of Plenty", "Refills hunger slowly and grants feasts on use.", 3),
    SANDALS_OF_NATURE("Sandals of Nature", "Grants barkskin and extra dewdrop harvests.", 3),
    TALISMAN("Talisman of Foresight", "Detects hidden traps & secrets while worn.", 3),
    EYE_OF_YRAGRE("The Eye of Yragre", "An ancient unblinking eye. Sears every visible foe with eldritch radiance and grants true sight.", 5),
    FORBIDDEN_CTHULU("The Forbidden Cthulu", "A whispering obsidian idol. Summons the colossal Cthulu to crush your enemies.", 3),
    VAMPIRE_FANG("Vampire Fang", "Drains crimson vitality from nearby foes, healing 25% HP and granting Regen.", 3),
    PHOENIX_FEATHER("Phoenix Feather", "Rare relic. Scorches visible foes with rebirth fire, purges curses, and blesses you.", 2),
    STORM_COMPASS("Storm Compass", "Unleashes crackling chain lightning across nearby foes and grants Haste.", 4),
    IRON_HEART("Iron Heart", "Raises a sturdy metallic shield and fortifies your skin with Barkskin.", 3),
    SHADOW_LANTERN("Shadow Lantern", "Blinds nearby enemies, reveals hidden secrets, and cloaks you in shadow.", 4),
    MIDAS_COIN("Midas Coin", "Rare lucky relic. Conjures a burst of gold coins and blesses your strikes.", 3),
    CHRONO_HOURGLASS("Chrono Hourglass", "Very rare relic. Freezes nearby enemies in time while granting Haste and Focus.", 2),
    CELESTIAL_CROWN("Celestial Crown", "Ultra-rare royal relic. Restores 50% HP, adds +60 shield, and smites nearby foes.", 2)
}

enum class BuffType(val label: String, val isNegative: Boolean) {
    BURNING("Burning", true),
    POISON("Poison", true),
    OOZE("Ooze", true),
    BLEEDING("Bleeding", true),
    CHILL("Chill", true),
    FROZEN("Frozen", true),
    PARALYZED("Paralyzed", true),
    WEAKNESS("Weak", true),
    VULNERABLE("Vulnerable", true),
    HEX("Hex", true),
    BLIND("Blind", true),
    CRIPPLED("Crippled", true),
    CHARMED("Charmed", true),
    TERROR("Terror", true),
    HUNGRY("Hungry", true),
    STARVING("Starving", true),
    INVISIBLE("Invisible", false),
    HASTE("Haste", false),
    BLESSED("Blessed", false),
    LEVITATION("Levitating", false),
    MIND_VISION("Mind Vision", false),
    REGEN("Regenerating", false),
    SEAL_SHIELD("Seal Shield", false),
    FOCUS("Focused", false),
    BARKSKIN("Barkskin", false)
}

enum class MobKind(
    val displayName: String,
    val region: Region,
    val hp: Int,
    val minDmg: Int,
    val maxDmg: Int,
    val atkSkill: Int,
    val defSkill: Int,
    val dr: Int,
    val exp: Int,
    val maxLvl: Int,
    val speed: Float = 1f,
    val atkDelay: Float = 1f,
    val ranged: Boolean = false,
    val flying: Boolean = false,
    val isBoss: Boolean = false,
    val isRare: Boolean = false,
    val desc: String
) {
    // Sewers (1-5)
    RAT("Marsupial Rat", Region.SEWERS, 8, 1, 4, 8, 2, 1, 1, 5, desc = "Aggressive sewer rodent."),
    ALBINO("Albino Rat", Region.SEWERS, 15, 1, 4, 8, 2, 1, 2, 5, isRare = true, desc = "Bleeds prey with jagged teeth."),
    SNAKE("Sewer Snake", Region.SEWERS, 4, 1, 4, 10, 25, 0, 2, 7, desc = "Nearly impossible to hit head-on. Use doors for surprise attacks!"),
    GNOLL("Gnoll Scout", Region.SEWERS, 12, 1, 6, 10, 4, 2, 2, 8, desc = "Wandering raider armed with a crude spear."),
    SWARM("Swarm of Flies", Region.SEWERS, 50, 1, 4, 10, 5, 0, 3, 9, flying = true, desc = "Splits into smaller swarms when struck."),
    CRAB("Sewer Crab", Region.SEWERS, 15, 1, 7, 12, 5, 4, 4, 9, speed = 2f, desc = "Armored and twice as fast as a hero."),
    SLIME("Acidic Slime", Region.SEWERS, 20, 2, 5, 12, 5, 0, 4, 9, desc = "Elastic body caps maximum damage per hit."),
    GOO("Goo", Region.SEWERS, 3000, 1, 8, 15, 8, 2, 10, 30, isBoss = true, desc = "Boss of the Sewers (3000 HP). Pumps up devastating blasts and heals in water."),

    // Prison (6-10)
    SKELETON("Skeleton", Region.PRISON, 25, 2, 10, 12, 9, 5, 5, 12, desc = "Explodes in bone shards when slain."),
    THIEF("Crazy Thief", Region.PRISON, 20, 1, 10, 12, 12, 3, 5, 12, desc = "Steals gold or items and tries to flee."),
    BANDIT("Crazy Bandit", Region.PRISON, 20, 1, 10, 12, 12, 3, 6, 12, isRare = true, desc = "Venomous cutthroat who cripples and poisons."),
    DM100("DM-100", Region.PRISON, 20, 3, 10, 11, 8, 4, 6, 13, ranged = true, desc = "Fires crackling lightning arcs from afar."),
    GUARD("Prison Guard", Region.PRISON, 40, 4, 12, 12, 10, 7, 7, 14, desc = "Drags distant heroes closer with iron chains."),
    NECROMANCER("Necromancer", Region.PRISON, 40, 4, 10, 14, 14, 5, 7, 14, desc = "Summons and heals skeletal servants."),
    TENGU("Tengu", Region.PRISON, 3000, 6, 12, 18, 18, 5, 20, 30, isBoss = true, ranged = true, desc = "Boss of the Prison (3000 HP). Teleports rapidly and throws shurikens."),

    // Caves (11-15)
    BAT("Vampire Bat", Region.CAVES, 30, 5, 18, 16, 15, 4, 7, 15, speed = 2f, flying = true, desc = "Swift predator that heals from its bites."),
    BRUTE("Gnoll Brute", Region.CAVES, 40, 5, 25, 20, 15, 8, 8, 16, desc = "Enrages into a shielded fury at zero HP."),
    SHAMAN("Gnoll Shaman", Region.CAVES, 35, 5, 15, 18, 15, 6, 8, 16, ranged = true, desc = "Casts weakening, hexing, and vulnerable bolts."),
    SPINNER("Cave Spinner", Region.CAVES, 50, 10, 20, 22, 17, 6, 9, 17, desc = "Injects deadly poison and flees behind webs."),
    DM200("DM-200", Region.CAVES, 80, 10, 25, 20, 12, 8, 9, 17, ranged = true, desc = "Heavy automaton that vents clouds of toxic gas."),
    DM300("DM-300", Region.CAVES, 3000, 15, 25, 22, 18, 10, 30, 30, isBoss = true, desc = "Boss of the Caves (3000 HP). Supercharges and triggers rockfalls!"),

    // Dwarven City (16-20)
    GHOUL("Dwarven Ghoul", Region.CITY, 45, 16, 22, 24, 20, 4, 5, 20, desc = "Revives while its ghoul partner still stands."),
    ELEMENTAL_FIRE("Fire Elemental", Region.CITY, 60, 18, 26, 25, 20, 5, 10, 20, flying = true, desc = "Scorches foes with living flame."),
    ELEMENTAL_FROST("Frost Elemental", Region.CITY, 60, 16, 24, 25, 20, 5, 10, 20, flying = true, desc = "Chills and shatters armor with ice."),
    WARLOCK("Dwarf Warlock", Region.CITY, 70, 12, 18, 25, 18, 8, 11, 21, ranged = true, desc = "Fires dark magic bolts that weaken gear."),
    MONK("Dwarf Monk", Region.CITY, 70, 12, 25, 30, 30, 2, 11, 21, atkDelay = 0.5f, desc = "Strikes twice per turn and parries blows."),
    GOLEM("Dwarven Golem", Region.CITY, 120, 25, 30, 28, 15, 12, 12, 22, desc = "Relentless stone guardian that teleports foes."),
    DWARF_KING("King of Dwarves", Region.CITY, 3000, 15, 25, 26, 22, 10, 40, 30, isBoss = true, desc = "Boss of the City (3000 HP). Commands an army of undead subjects."),

    // Demon Halls (21-25)
    SUCCUBUS("Succubus", Region.HALLS, 80, 25, 30, 40, 25, 10, 12, 25, desc = "Blinks beside you and charms the unwary."),
    EVIL_EYE("Evil Eye", Region.HALLS, 100, 20, 30, 30, 20, 10, 13, 26, flying = true, ranged = true, desc = "Charges a lethal Death Gaze beam while resisting damage."),
    SCORPIO("Scorpio", Region.HALLS, 110, 30, 40, 36, 24, 16, 14, 27, ranged = true, desc = "Keeps distance and fires crippling stingers."),
    RIPPER("Ripper Demon", Region.HALLS, 60, 15, 25, 30, 22, 4, 9, 25, speed = 1.5f, desc = "Leaps directly at prey with bleeding claws."),
    YOG("Yog-Dzewa", Region.HALLS, 3000, 25, 40, 34, 24, 14, 50, 30, isBoss = true, ranged = true, desc = "Ancient Elder God (3000 HP) guarding the Amulet of Yendor."),

    // Special
    MIMIC("Mimic", Region.SEWERS, 24, 3, 10, 14, 10, 3, 5, 30, desc = "A hungry beast disguised as a treasure chest!"),
    BIG_BALLER("Big Baller", Region.CASTLE, 7000, 18, 38, 32, 20, 10, 250, 30, isBoss = true, ranged = true, desc = "Colossal crimson sovereign of the Grand Castle. Hurls blazing spheres and shakes the battlements."),
    BIG_NOOB("Big Noob", Region.CASTLE, 7000, 20, 42, 30, 18, 12, 250, 30, isBoss = true, ranged = true, desc = "Giant brick-built titan of the Grand Castle. Slams the courtyard and hurls golden blocks."),
    BALLER_NOOB_FUSION("Baller-Noob Titan", Region.CASTLE, 14000, 26, 54, 38, 24, 14, 600, 30, isBoss = true, ranged = true, desc = "The terrifying fusion of Big Baller and Big Noob (7000+7000 HP)! Survive all 3 stages to claim 50,000,000 gold!"),
    CTHULU("Big Cthulu", Region.CASTLE, 2500, 140, 240, 44, 24, 16, 0, 30, flying = true, desc = "Awakened elder titan summoned by the Forbidden Cthulu to annihilate your foes."),
    ALLY_WARRIOR("Warrior Ally", Region.CASTLE, 340, 38, 72, 30, 18, 12, 0, 30, desc = "Stalwart vanguard fighting beside you against Big Baller."),
    ALLY_MAGE("Mage Ally", Region.CASTLE, 260, 44, 88, 32, 16, 8, 0, 30, ranged = true, desc = "Arcane ally hurling blistering bolts at Big Baller."),
    ALLY_ROGUE("Rogue Ally", Region.CASTLE, 280, 52, 95, 34, 22, 8, 0, 30, desc = "Shadow striker flanking Big Baller with lethal precision."),
    ALLY_HUNTRESS("Huntress Ally", Region.CASTLE, 270, 42, 80, 34, 20, 8, 0, 30, ranged = true, desc = "Sharpshooter loosing relentless arrows from the courtyard."),
    ALLY_DUELIST("Duelist Ally", Region.CASTLE, 310, 46, 86, 34, 22, 10, 0, 30, desc = "Master fencer trading rapid blows in the throne hall."),
    ALLY_CLERIC("Cleric Ally", Region.CASTLE, 290, 36, 70, 30, 18, 10, 0, 30, ranged = true, desc = "Radiant healer searing dark foes with holy light."),
    ALLY_BLOXY("Bloxy Ally", Region.CASTLE, 420, 65, 130, 36, 20, 14, 0, 30, ranged = true, desc = "Noob champion hurling blazing red balls beside you!"),
    ALLY_MIKU("Miku Ally", Region.CASTLE, 480, 75, 150, 40, 24, 14, 0, 30, ranged = true, desc = "Vocaloid idol wearing Kaito's Cloak, unleashing sonic microphone bursts!")
}

data class GridPos(val x: Int, val y: Int) {
    fun distSq(other: GridPos): Int {
        val dx = x - other.x
        val dy = y - other.y
        return dx * dx + dy * dy
    }
    fun chebyshev(other: GridPos): Int = maxOf(kotlin.math.abs(x - other.x), kotlin.math.abs(y - other.y))
    fun adjacent(other: GridPos): Boolean = chebyshev(other) == 1
}

data class ItemInstance(
    val id: Long,
    val defId: String,
    val name: String,
    val category: ItemCategory,
    val tier: Int = 1,
    val level: Int = 0,
    val quantity: Int = 1,
    val identified: Boolean = false,
    val cursed: Boolean = false,
    val curseKnown: Boolean = false,
    val weaponEnchant: WeaponEnchant? = null,
    val weaponCurse: WeaponCurse? = null,
    val armorGlyph: ArmorGlyph? = null,
    val armorCurse: ArmorCurse? = null,
    val potionKind: PotionKind? = null,
    val scrollKind: ScrollKind? = null,
    val seedKind: SeedKind? = null,
    val ringKind: RingKind? = null,
    val artifactKind: ArtifactKind? = null,
    val wandKind: WandKind? = null,
    val bagKind: BagTab? = null,
    val charges: Int = 0,
    val maxCharges: Int = 0,
    val chargePartial: Float = 0f,
    val kineticBonus: Int = 0,
    val brokenSealAttached: Boolean = false,
    val baseMin: Int = 0,
    val baseMax: Int = 0,
    val accMod: Float = 1f,
    val delayMod: Float = 1f,
    val reach: Int = 1,
    val defBonus: Int = 0,
    val drBonus: Int = 0,
    val surpriseBonus: Float = 0f,
    val price: Int = 0,
    val desc: String = "",
    val allEnchantStacks: Int = 0,
    val isLimited: Boolean = false,
    val durability: Int = 100,
    val maxDurability: Int = 100
) {
    fun strReq(): Int {
        val lvl = level.coerceAtLeast(0)
        val bonus = floor((sqrt((8 * lvl + 1).toDouble()) - 1) / 2.0).toInt()
        val extra = if (defId == "greataxe") 2 else 0
        return (8 + tier * 2 + extra) - bonus
    }

    fun effectiveMin(heroLvl: Int = 1): Int {
        return if (defId == "spirit_bow") {
            1 + heroLvl / 5
        } else {
            val base = if (baseMin > 0) baseMin else tier
            (base + level).coerceAtLeast(1)
        }
    }

    fun effectiveMax(heroLvl: Int = 1): Int {
        return if (defId == "spirit_bow") {
            6 + (heroLvl / 2.5f).toInt()
        } else {
            val step = when {
                defId == "runic_blade" -> 5
                tier >= 6 -> 4
                tier >= 5 -> 3
                else -> (tier.coerceAtLeast(1) + 1).coerceAtMost(3)
            }
            (baseMax + level * step).coerceAtLeast(effectiveMin(heroLvl))
        }
    }

    fun armorDrMin(): Int = level.coerceAtLeast(0)
    fun armorDrMax(): Int = (tier * (2 + level)).coerceAtLeast(0)
    fun isArmorBroken(): Boolean = category == ItemCategory.ARMOR && durability <= 0
    fun isWeaponBroken(): Boolean = category == ItemCategory.WEAPON && durability <= 0
    fun isBroken(): Boolean = isArmorBroken() || isWeaponBroken()

    fun displayName(): String {
        val prefix = buildString {
            if (allEnchantStacks > 0) append("All-Enchant($allEnchantStacks+) ")
            if (weaponEnchant != null && identified) append("${weaponEnchant.title} ")
            if (armorGlyph != null && identified) append("${armorGlyph.title} ")
            if (cursed && curseKnown) append("Cursed ")
        }
        val suffix = buildString {
            if (identified && level != 0 && category in listOf(ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.RING, ItemCategory.ARTIFACT, ItemCategory.WAND)) {
                append(if (level > 0) " +$level" else " $level")
            }
            if (category == ItemCategory.WATERSKIN || category == ItemCategory.WAND) {
                append(" ($charges/$maxCharges)")
            } else if (quantity > 1) {
                append(" x$quantity")
            }
        }
        val coreName = when {
            category == ItemCategory.POTION && !identified && potionKind != null -> "${potionKind.colorName} Potion"
            category == ItemCategory.SCROLL && !identified && scrollKind != null -> "Scroll of ${scrollKind.rune}"
            else -> name
        }
        return "$prefix$coreName$suffix"
    }

    fun isAccessory(): Boolean = category == ItemCategory.RING || category == ItemCategory.ARTIFACT

    fun isStackable(): Boolean =
        category in listOf(ItemCategory.POTION, ItemCategory.SCROLL, ItemCategory.SEED, ItemCategory.FOOD, ItemCategory.THROWN, ItemCategory.KEY, ItemCategory.GOLD)

    fun homeBag(): BagTab = when (category) {
        ItemCategory.SCROLL -> BagTab.SCROLL_HOLDER
        ItemCategory.POTION -> BagTab.POTION_HOLDER
        ItemCategory.SEED -> BagTab.SEED_POUCH
        ItemCategory.RING, ItemCategory.ARTIFACT -> BagTab.ACCESSORY_HOLDER
        ItemCategory.WEAPON, ItemCategory.THROWN, ItemCategory.WAND -> BagTab.WEAPON_BAG
        ItemCategory.ARMOR -> BagTab.ARMOR_BAG
        ItemCategory.GOLD -> BagTab.COIN_BAG
        else -> BagTab.MAIN
    }
}

data class Heap(
    val pos: GridPos,
    val items: List<ItemInstance>,
    val lockedChest: Boolean = false,
    val isChest: Boolean = false,
    val isShopItem: Boolean = false
)

data class MobInstance(
    val id: Long,
    val kind: MobKind,
    var x: Int,
    var y: Int,
    var hp: Int,
    var maxHp: Int,
    var sleeping: Boolean = true,
    var alerted: Boolean = false,
    var lastSeenHero: GridPos? = null,
    val buffs: MutableMap<BuffType, Int> = mutableMapOf(),
    var specialCounter: Int = 0,
    var chargingBeam: Boolean = false,
    var beamTarget: GridPos? = null,
    var hitFlash: Float = 0f,
    var enraged: Boolean = false,
    var shield: Int = 0,
    var stolenItem: ItemInstance? = null,
    var partnerId: Long? = null,
    var allied: Boolean = false,
    var isBossTriggered: Boolean = false,
    var speedCarry: Float = 0f,
    var spriteKey: String = kind.name.lowercase(),
    var visualX: Float = x.toFloat(),
    var visualY: Float = y.toFloat(),
    var lungeX: Float = 0f,
    var lungeY: Float = 0f,
    var lungeAge: Float = 0f,
    var fusionStage: Int = 0,
    var facingLeft: Boolean = false,
    var walkPhase: Float = 0f,
    var moveTimer: Float = 0f
)

data class HeroState(
    val heroClass: HeroClass,
    var subClass: String? = null,
    var x: Int = 0,
    var y: Int = 0,
    var visualX: Float = 0f,
    var visualY: Float = 0f,
    var lungeX: Float = 0f,
    var lungeY: Float = 0f,
    var lungeAge: Float = 0f,
    var hp: Int = 20,
    var maxHp: Int = 20,
    var shield: Int = 0,
    var str: Int = 10,
    var lvl: Int = 1,
    var exp: Int = 0,
    var atkSkill: Int = 10,
    var defSkill: Int = 5,
    var gold: Int = 0,
    var hunger: Float = 450f, // 0..450, <=150 hungry, <=0 starving
    var keysIron: Int = 0,
    var keysGold: Int = 0,
    var weapon: ItemInstance? = null,
    var armor: ItemInstance? = null,
    var accessory1: ItemInstance? = null,
    var accessory2: ItemInstance? = null,
    var godCrossUsed: Boolean = false,
    val ownedBags: MutableSet<BagTab> = mutableSetOf(
        BagTab.MAIN,
        BagTab.SCROLL_HOLDER,
        BagTab.POTION_HOLDER,
        BagTab.SEED_POUCH,
        BagTab.ACCESSORY_HOLDER,
        BagTab.WEAPON_BAG,
        BagTab.ARMOR_BAG,
        BagTab.COIN_BAG
    ),
    val backpack: MutableList<ItemInstance> = mutableListOf(),
    val quickslots: MutableList<Long?> = mutableListOf(null, null, null, null),
    val buffs: MutableMap<BuffType, Int> = mutableMapOf(),
    var kineticStore: Int = 0,
    var deferredDmg: Int = 0,
    var talentPoints: Int = 0,
    var talents: MutableMap<String, Int> = mutableMapOf(),
    var hitFlash: Float = 0f,
    var facingLeft: Boolean = false,
    var walkPhase: Float = 0f,
    var moveTimer: Float = 0f
) {
    // Compatibility accessors over the 2 accessory slots
    val ring: ItemInstance?
        get() = listOfNotNull(accessory1, accessory2).firstOrNull { it.category == ItemCategory.RING }
    val artifact: ItemInstance?
        get() = listOfNotNull(accessory1, accessory2).firstOrNull { it.category == ItemCategory.ARTIFACT }

    fun accessories(): List<ItemInstance> = listOfNotNull(accessory1, accessory2)

    fun hasRing(kind: RingKind): Boolean = accessories().any { it.ringKind == kind }
    fun ringLevel(kind: RingKind): Int = accessories().filter { it.ringKind == kind }.sumOf { it.level.coerceAtLeast(0) + 1 }
    fun hasArtifact(kind: ArtifactKind): Boolean = accessories().any { it.artifactKind == kind }

    fun replaceAccessory(updated: ItemInstance): Boolean {
        if (accessory1?.id == updated.id) { accessory1 = updated; return true }
        if (accessory2?.id == updated.id) { accessory2 = updated; return true }
        return false
    }

    fun maxExp(): Int = 5 + lvl * 5
    fun effectiveStr(): Int {
        val ringBonus = ringLevel(RingKind.MIGHT)
        return str + ringBonus
    }
    fun viewDistance(): Int = when {
        buffs.containsKey(BuffType.BLIND) -> 1
        buffs.containsKey(BuffType.MIND_VISION) -> 8
        else -> 6
    }
}

enum class LogTone { NORMAL, POSITIVE, NEGATIVE, WARNING, HIGHLIGHT }

data class LogEntry(val id: Long, val text: String, val tone: LogTone = LogTone.NORMAL)

data class FloatingText(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val colorHex: Long,
    val age: Float = 0f,
    val isCrit: Boolean = false
)

enum class VfxKind { SLASH, SCYTHE_SWING, PROJECTILE, BLAST, HEAL, SPARK, LEVEL_UP, BEAM }

data class VisualEffect(
    val id: Long,
    val kind: VfxKind,
    val fromX: Float,
    val fromY: Float,
    val toX: Float,
    val toY: Float,
    val colorHex: Long,
    val age: Float = 0f,
    val duration: Float = 0.25f
)

data class DungeonLevel(
    val depth: Int,
    val width: Int,
    val height: Int,
    val tiles: Array<Tile>,
    val explored: BooleanArray,
    val visible: BooleanArray,
    val entrance: GridPos,
    val exit: GridPos,
    val traps: MutableMap<GridPos, TrapKind> = mutableMapOf(),
    val heaps: MutableMap<GridPos, Heap> = mutableMapOf(),
    val mobs: MutableList<MobInstance> = mutableListOf(),
    val fireTurns: MutableMap<GridPos, Int> = mutableMapOf(),
    val gasTurns: MutableMap<GridPos, Pair<BuffType, Int>> = mutableMapOf(),
    val shopPos: GridPos? = null,
    val travellingMerchantPos: GridPos? = null,
    val feeling: String = ""
) {
    fun idx(x: Int, y: Int): Int = y * width + x
    fun inBounds(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height
    fun tileAt(x: Int, y: Int): Tile = if (inBounds(x, y)) tiles[idx(x, y)] else Tile.WALL
    fun setTile(x: Int, y: Int, tile: Tile) {
        if (inBounds(x, y)) tiles[idx(x, y)] = tile
    }
    fun mobAt(x: Int, y: Int): MobInstance? = mobs.firstOrNull { it.x == x && it.y == y && it.hp > 0 }
}

data class RankEntry(
    val id: Long,
    val heroClass: HeroClass,
    val depth: Int,
    val level: Int,
    val gold: Int,
    val turns: Int,
    val kills: Int,
    val score: Int,
    val victory: Boolean,
    val cause: String,
    val timestamp: Long
)

data class RunStats(
    var turns: Int = 0,
    var kills: Int = 0,
    var bossesSlain: Int = 0,
    var maxDepth: Int = 1,
    var goldCollected: Int = 0,
    var itemsUsed: Int = 0,
    var foodEaten: Int = 0,
    var secretsFound: Int = 0,
    var damageDealt: Int = 0,
    var causeOfEnd: String = ""
)

enum class ActiveModal {
    NONE,
    INVENTORY,
    ITEM_INSPECT,
    HERO_INFO,
    LOG_HISTORY,
    MENU,
    SHOP,
    ALCHEMY,
    RANKINGS,
    BADGES,
    SETTINGS,
    PICKER_FOR_SCROLL,
    TILE_EXAMINE,
    JOURNAL,
    SELL_BEACON
}

enum class JournalTab(val label: String) {
    WEAPONS("WEAPONS"),
    WANDS("WANDS"),
    ARMORS("ARMORS"),
    POTIONS("POTIONS"),
    SCROLLS("SCROLLS"),
    SEEDS("SEEDS"),
    ACCESSORIES("ACCESSORIES"),
    FOODS("FOODS")
}

data class ExamineTarget(
    val pos: GridPos,
    val tile: Tile,
    val mob: MobInstance? = null,
    val heap: Heap? = null,
    val trap: TrapKind? = null,
    val isShop: Boolean = false,
    val isTravellingMerchant: Boolean = false,
    val isHero: Boolean = false,
    val explored: Boolean = true,
    val visible: Boolean = true
)

data class GameUiState(
    val screen: ScreenState = ScreenState.TITLE,
    val selectedHeroClass: HeroClass = HeroClass.WARRIOR,
    val hasSavedRun: Boolean = false,
    val hero: HeroState? = null,
    val level: DungeonLevel? = null,
    val logs: List<LogEntry> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val vfx: List<VisualEffect> = emptyList(),
    val stats: RunStats = RunStats(),
    val activeModal: ActiveModal = ActiveModal.NONE,
    val inspectedItem: ItemInstance? = null,
    val inspectedFromEquipped: Boolean = false,
    val pendingScroll: ItemInstance? = null,
    val aimingItem: ItemInstance? = null,
    val examining: Boolean = false,
    val examineTarget: ExamineTarget? = null,
    val movePath: List<GridPos> = emptyList(),
    val showDpad: Boolean = false,
    val soundEnabled: Boolean = true,
    val bossOnFloor: MobInstance? = null,
    val rankings: List<RankEntry> = emptyList(),
    val badges: Set<String> = emptySet(),
    val identifiedPotions: Set<PotionKind> = emptySet(),
    val identifiedScrolls: Set<ScrollKind> = emptySet(),
    val shopItems: List<ItemInstance> = emptyList(),
    val activeShopKey: String? = null,
    val shopIsTravelling: Boolean = false,
    val shopModeSell: Boolean = false,
    val shopStocks: Map<String, List<ItemInstance>> = emptyMap(),
    val activeBeaconId: Long? = null,
    val brightness: Float = 1.0f,
    val landscapeMode: Boolean = false,
    val renderTick: Int = 0,
    val screenShake: Float = 0f,
    val cameraResetToken: Int = 0,
    val activeBagTab: BagTab = BagTab.MAIN,
    val shopFloors: Set<Int> = setOf(6, 12, 18, 23),
    val visitedLevels: Map<Int, DungeonLevel> = emptyMap(),
    val activeJournalTab: JournalTab = JournalTab.WEAPONS,
    val discoveredDefIds: Set<String> = emptySet(),
    val badgeToast: String? = null,
    val showCastleConfirm: Boolean = false
)
