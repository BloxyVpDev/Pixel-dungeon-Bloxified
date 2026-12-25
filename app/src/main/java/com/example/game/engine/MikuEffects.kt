package com.example.game.engine

import com.example.game.data.GameCatalogs
import com.example.game.data.MikuCatalog
import com.example.game.model.*
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Runtime handlers for Miku's exclusive unobtainable items:
 * - 10 exclusive potions (incl. Experience Potion +99 levels)
 * - 10 exclusive seeds
 * - 89 exclusive scrolls (incl. Mega Upgrade +99 and All Enchants 99+)
 * - Miku's Headset sonic activation
 */
object MikuEffects {

    fun grantLevels(hero: HeroState, levels: Int, cb: EngineCallbacks) {
        val add = levels.coerceAtLeast(1)
        hero.lvl += add
        hero.exp = 0
        hero.maxHp += add * 6
        hero.hp = hero.maxHp
        hero.atkSkill += add
        hero.defSkill += add
        hero.str += (add / 4).coerceAtLeast(1)
        hero.talentPoints += add
        cb.sfx(Sfx.LEVEL_UP)
        cb.shake(0.9f)
        cb.spawnVfx(VfxKind.LEVEL_UP, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFFEA00, 0.55f)
        cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.5f, "+$add LVL! (${hero.lvl})", 0xFFFFEA00, true)
        cb.log("Incredible surge! Gained +$add levels — now Level ${hero.lvl}!", LogTone.HIGHLIGHT)
        if (hero.lvl >= 10) cb.unlockBadge("veteran")
    }

    fun applyMegaUpgrade(
        target: ItemInstance,
        replaceInHero: (ItemInstance) -> Unit,
        cb: EngineCallbacks
    ) {
        val newLvl = target.level + 99
        val updated = target.copy(
            level = newLvl,
            identified = true,
            cursed = false,
            curseKnown = true,
            weaponCurse = null,
            armorCurse = null,
            maxCharges = if (target.maxCharges in 1..20) target.maxCharges + 99 else target.maxCharges,
            charges = if (target.maxCharges in 1..20) target.charges + 99 else target.charges
        )
        replaceInHero(updated)
        cb.sfx(Sfx.LEVEL_UP)
        cb.shake(0.8f)
        cb.log("MEGA UPGRADE! ${updated.name} surged +99 levels to +$newLvl!", LogTone.HIGHLIGHT)
        cb.unlockBadge("collector")
    }

    fun applyAllEnchants(
        target: ItemInstance,
        replaceInHero: (ItemInstance) -> Unit,
        cb: EngineCallbacks
    ) {
        val newStacks = target.allEnchantStacks + 99
        val updated = target.copy(
            allEnchantStacks = newStacks,
            weaponEnchant = if (target.category == ItemCategory.WEAPON) WeaponEnchant.GRIM else target.weaponEnchant,
            armorGlyph = if (target.category == ItemCategory.ARMOR) ArmorGlyph.REVENGE else target.armorGlyph,
            weaponCurse = null,
            armorCurse = null,
            cursed = false,
            curseKnown = true,
            identified = true
        )
        replaceInHero(updated)
        cb.sfx(Sfx.LEVEL_UP)
        cb.shake(0.85f)
        cb.log("ALL ENCHANTS (99+)! ${updated.name} now radiates ALL enchantments at ${newStacks}+ power!", LogTone.HIGHLIGHT)
    }

    fun usePotion(
        item: ItemInstance,
        hero: HeroState,
        level: DungeonLevel,
        state: GameUiState,
        cb: EngineCallbacks,
        rng: Random,
        onMobDeath: (MobInstance) -> Unit
    ) {
        val visibleMobs = level.mobs.filter { it.hp > 0 && !it.allied && level.visible[level.idx(it.x, it.y)] }
        val allFoes = level.mobs.filter { it.hp > 0 && !it.allied }
        when (item.defId) {
            "miku_pot_mega_xp" -> grantLevels(hero, 99, cb)
            "miku_pot_overdrive" -> {
                hero.hp = hero.maxHp
                hero.shield = (hero.shield + 250).coerceAtMost(hero.maxHp * 3 + 500)
                hero.buffs[BuffType.HASTE] = 30
                hero.buffs[BuffType.BLESSED] = 30
                hero.buffs[BuffType.FOCUS] = 30
                cb.sfx(Sfx.LEVEL_UP)
                cb.spawnVfx(VfxKind.SPARK, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFF00E5FF, 0.5f)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "OVERDRIVE!", 0xFF00E5FF, true)
                cb.log("Sonic Overdrive! Full HP, +250 shield, Haste, Blessed & Focus!", LogTone.HIGHLIGHT)
            }
            "miku_pot_mirage" -> {
                hero.buffs[BuffType.INVISIBLE] = 35
                hero.buffs[BuffType.LEVITATION] = 35
                hero.buffs[BuffType.MIND_VISION] = 35
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "MIRAGE!", 0xFF4CE0E8, true)
                cb.log("Teal Mirage shrouds you with Invisibility, Levitation & Mind Vision!", LogTone.POSITIVE)
            }
            "miku_pot_kaito_frost" -> {
                visibleMobs.forEach { m ->
                    val dmg = rng.nextInt(120, 220) + hero.lvl * 2
                    m.hp -= dmg; m.hitFlash = 1f
                    m.buffs[BuffType.FROZEN] = 8; m.buffs[BuffType.CHILL] = 15
                    cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFF3E7FE0, 0.35f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg ICE", 0xFF80D8FF, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.log("Kaito's Frost sweeps the stage, freezing ${visibleMobs.size} foe(s)!", LogTone.HIGHLIGHT)
            }
            "miku_pot_encore" -> {
                hero.hp = hero.maxHp
                hero.buffs.entries.removeAll { it.key.isNegative }
                hero.buffs[BuffType.REGEN] = 40
                hero.buffs[BuffType.BARKSKIN] = 40
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "ENCORE!", 0xFF69F0AE, true)
                cb.log("Encore Heal! Full HP, purified debuffs, Regen & Barkskin!", LogTone.POSITIVE)
            }
            "miku_pot_idol_str" -> {
                hero.str += 20
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "+20 STR!", 0xFFFFAB40, true)
                cb.log("Idol Strength surges! Strength permanently increased by +20 (${hero.str})!", LogTone.HIGHLIGHT)
            }
            "miku_pot_starlight" -> {
                hero.shield = (hero.shield + 500).coerceAtLeast(500)
                hero.buffs[BuffType.BLESSED] = 25
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "+500 SHD!", 0xFFEA80FC, true)
                cb.log("Starlight Shield wraps you in +500 radiant barrier!", LogTone.HIGHLIGHT)
            }
            "miku_pot_bass_quake" -> {
                cb.shake(1.2f)
                allFoes.forEach { m ->
                    val dmg = rng.nextInt(150, 280) + hero.lvl * 3
                    m.hp -= dmg; m.hitFlash = 1f
                    m.buffs[BuffType.PARALYZED] = 6
                    cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFFF4081, 0.4f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg BASS!", 0xFFFF4081, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.log("BASS QUAKE! Every monster on the floor reels from the drop!", LogTone.HIGHLIGHT)
            }
            "miku_pot_harmony" -> {
                hero.hp = hero.maxHp
                visibleMobs.filter { !it.kind.isBoss }.forEach { m -> m.allied = true; m.sleeping = false }
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "HARMONY!", 0xFFFF80AB, true)
                cb.log("Vocal Harmony turns nearby monsters to your side!", LogTone.HIGHLIGHT)
            }
            "miku_pot_infinity_dew" -> {
                hero.hunger = 450f
                hero.gold += 1000
                state.stats.goldCollected += 1000
                val idx = hero.backpack.indexOfFirst { it.category == ItemCategory.WATERSKIN }
                if (idx >= 0) hero.backpack[idx] = hero.backpack[idx].copy(charges = hero.backpack[idx].maxCharges)
                cb.sfx(Sfx.GOLD)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.4f, "+1000g & DEW!", 0xFFB9F6CA, true)
                cb.log("Infinity Dew refills your Waterskin, hunger, and grants 1,000g!", LogTone.HIGHLIGHT)
            }
        }
    }

    fun useSeed(
        item: ItemInstance,
        hero: HeroState,
        level: DungeonLevel,
        state: GameUiState,
        cb: EngineCallbacks,
        rng: Random,
        onMobDeath: (MobInstance) -> Unit
    ) {
        val visibleMobs = level.mobs.filter { it.hp > 0 && !it.allied && level.visible[level.idx(it.x, it.y)] }
        val nearby = level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 4 }
        when (item.defId) {
            "miku_seed_leek" -> {
                hero.hp = hero.maxHp; hero.hunger = 450f
                hero.buffs[BuffType.HASTE] = 18; hero.buffs[BuffType.BLESSED] = 18
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "LEEK POWER!", 0xFF66BB6A, true)
                cb.log("Leek Sprout Seed restores full HP, hunger, Haste & Blessed!", LogTone.HIGHLIGHT)
            }
            "miku_seed_melody" -> {
                nearby.filter { !it.kind.isBoss }.forEach { m -> m.buffs[BuffType.CHARMED] = 12; m.sleeping = true; m.alerted = false }
                cb.log("Melody Bloom lulls & charms nearby monsters!", LogTone.POSITIVE)
            }
            "miku_seed_neon" -> {
                cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFF4081, 0.45f)
                nearby.forEach { m ->
                    val dmg = rng.nextInt(100, 180) + hero.lvl
                    m.hp -= dmg; m.buffs[BuffType.BLIND] = 10; m.buffs[BuffType.BURNING] = 8; m.hitFlash = 1f
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", 0xFFFF4081, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.log("Neon Prism Seed blasts nearby foes in rainbow fire!", LogTone.HIGHLIGHT)
            }
            "miku_seed_rose" -> {
                spawnAlly(hero, level, MobKind.ALLY_MIKU, cb)
            }
            "miku_seed_glacier" -> {
                hero.shield = (hero.shield + 120).coerceAtLeast(120)
                visibleMobs.forEach { m -> m.buffs[BuffType.FROZEN] = 8; m.buffs[BuffType.CHILL] = 15 }
                cb.log("Kaito Glacier Seed freezes all visible foes and grants +120 shield!", LogTone.HIGHLIGHT)
            }
            "miku_seed_synth" -> {
                visibleMobs.forEach { m ->
                    val dmg = rng.nextInt(110, 210)
                    m.hp -= dmg; m.buffs[BuffType.PARALYZED] = 6; m.hitFlash = 1f
                    cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFD500F9, 0.3f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", 0xFFD500F9, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.log("Synth Pulse Seed zaps & paralyzes visible enemies!", LogTone.HIGHLIGHT)
            }
            "miku_seed_glitch" -> {
                hero.gold += 2500; state.stats.goldCollected += 2500
                nearby.filter { !it.kind.isBoss }.forEach { m -> m.buffs[BuffType.TERROR] = 12; m.buffs[BuffType.BLIND] = 8 }
                cb.sfx(Sfx.GOLD)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+2,500g GLITCH!", 0xFFFFEA00, true)
                cb.log("Glitch Pixel Seed scrambles foes and rains 2,500 gold!", LogTone.HIGHLIGHT)
            }
            "miku_seed_encore" -> {
                hero.buffs[BuffType.HASTE] = 20
                hero.buffs[BuffType.INVISIBLE] = 20
                hero.buffs[BuffType.MIND_VISION] = 25
                hero.buffs[BuffType.LEVITATION] = 25
                hero.buffs[BuffType.REGEN] = 25
                cb.log("Cosmic Encore Seed triggers Haste, Stealth, Mind Vision, Levitation & Regen!", LogTone.HIGHLIGHT)
            }
            "miku_seed_starburst" -> {
                hero.hp = (hero.hp + hero.maxHp / 2).coerceAtMost(hero.maxHp)
                visibleMobs.forEach { m ->
                    val dmg = rng.nextInt(140, 260)
                    m.hp -= dmg; m.hitFlash = 1f
                    cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFFFD54F, 0.35f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", 0xFFFFD54F, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.log("Starburst Chord blasts visible foes and heals 50% HP!", LogTone.HIGHLIGHT)
            }
            "miku_seed_sakura" -> {
                hero.hp = hero.maxHp
                hero.buffs.entries.removeAll { it.key.isNegative }
                hero.buffs[BuffType.BARKSKIN] = 25
                hero.buffs[BuffType.FOCUS] = 25
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "SAKURA!", 0xFFF48FB1, true)
                cb.log("Digital Sakura Seed purifies you, restores full HP, Barkskin & Focus!", LogTone.HIGHLIGHT)
            }
        }
    }

    fun useExtraScroll(
        spec: MikuCatalog.MikuScrollSpec,
        hero: HeroState,
        level: DungeonLevel,
        state: GameUiState,
        cb: EngineCallbacks,
        rng: Random,
        onMobDeath: (MobInstance) -> Unit
    ) {
        val visibleMobs = level.mobs.filter { it.hp > 0 && !it.allied && level.visible[level.idx(it.x, it.y)] }
        val col = spec.colorHex
        when (spec.effect) {
            MikuCatalog.ScrollEffectKind.SONIC_BLAST -> {
                visibleMobs.forEach { m ->
                    val dmg = rng.nextInt(120, 240) + hero.lvl * 2
                    m.hp -= dmg; m.hitFlash = 1f
                    cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), m.x.toFloat(), m.y.toFloat(), col, 0.3f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", col, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.shake(0.5f)
                cb.log("${spec.title} blasts ${visibleMobs.size} visible foe(s)!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.HEAL_SANCTUARY -> {
                hero.hp = hero.maxHp; hero.hunger = 450f; hero.buffs[BuffType.REGEN] = 25
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "FULL HP!", 0xFF4FE37A, true)
                cb.log("${spec.title} restores full HP, hunger & Regeneration!", LogTone.POSITIVE)
            }
            MikuCatalog.ScrollEffectKind.BUFF_CONCERT -> {
                hero.buffs[BuffType.HASTE] = 25; hero.buffs[BuffType.BLESSED] = 25
                hero.buffs[BuffType.FOCUS] = 25; hero.buffs[BuffType.MIND_VISION] = 25
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "CONCERT!", col, true)
                cb.log("${spec.title} buffs Haste, Blessed, Focus & Mind Vision!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.SUMMON_ALLY -> {
                val pool = listOf(MobKind.ALLY_MIKU, MobKind.ALLY_BLOXY, MobKind.ALLY_WARRIOR, MobKind.ALLY_MAGE, MobKind.ALLY_ROGUE)
                spawnAlly(hero, level, pool[rng.nextInt(pool.size)], cb)
            }
            MikuCatalog.ScrollEffectKind.FREEZE_STAGE -> {
                visibleMobs.forEach { m -> m.buffs[BuffType.FROZEN] = 10; m.buffs[BuffType.CHILL] = 18 }
                cb.log("${spec.title} freezes every visible enemy!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.FIRE_ENCORE -> {
                visibleMobs.forEach { m ->
                    val dmg = rng.nextInt(90, 180)
                    m.hp -= dmg; m.buffs[BuffType.BURNING] = 12; m.hitFlash = 1f
                    cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFFF6D00, 0.35f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg BURN", 0xFFFF6D00, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.log("${spec.title} engulfs visible enemies in stage fire!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.GOLD_SHOWER -> {
                val loot = 2500
                hero.gold += loot; state.stats.goldCollected += loot
                cb.sfx(Sfx.GOLD)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+2,500g", 0xFFFFD54F, true)
                cb.log("${spec.title} rains 2,500 gold into your Coin Bag!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.MAP_REVEAL -> {
                for (i in level.explored.indices) {
                    level.explored[i] = true
                    if (level.tiles[i] == Tile.SECRET_DOOR) level.tiles[i] = Tile.DOOR
                    if (level.tiles[i] == Tile.TRAP_HIDDEN) level.tiles[i] = Tile.TRAP_VISIBLE
                }
                cb.log("${spec.title} illuminates the entire floor and secrets!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.SHADOW_CLOAK -> {
                hero.buffs[BuffType.INVISIBLE] = 20; hero.buffs[BuffType.HASTE] = 20
                cb.log("${spec.title} hides you in shadow with Haste!", LogTone.POSITIVE)
            }
            MikuCatalog.ScrollEffectKind.PURIFY_ALL -> {
                hero.buffs.entries.removeAll { it.key.isNegative }
                hero.weapon = hero.weapon?.copy(cursed = false, curseKnown = true, weaponCurse = null)
                hero.armor = hero.armor?.copy(cursed = false, curseKnown = true, armorCurse = null)
                hero.accessory1 = hero.accessory1?.copy(cursed = false, curseKnown = true)
                hero.accessory2 = hero.accessory2?.copy(cursed = false, curseKnown = true)
                cb.log("${spec.title} purifies all afflictions and curses!", LogTone.POSITIVE)
            }
            MikuCatalog.ScrollEffectKind.DOOM_CHORD -> {
                visibleMobs.forEach { m ->
                    val dmg = if (m.kind.isBoss) (m.maxHp * 0.45f).roundToInt().coerceAtLeast(150) else m.hp + 999
                    m.hp -= dmg; m.hitFlash = 1f
                    cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), col, 0.45f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), if (m.kind.isBoss) "-$dmg" else "OBLITERATED!", col, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.shake(0.9f)
                cb.log("${spec.title} obliterates the battlefield!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.MASS_CHARM -> {
                visibleMobs.filter { !it.kind.isBoss }.forEach { m -> m.allied = true; m.sleeping = false }
                cb.log("${spec.title} rallies visible monsters to your banner!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.LEVEL_BOOST -> grantLevels(hero, 3, cb)
            MikuCatalog.ScrollEffectKind.BLINK_STEP -> MobAiAndEffects.teleportHero(hero, level, cb, rng)
            MikuCatalog.ScrollEffectKind.SHIELD_WALL -> {
                hero.shield = (hero.shield + 300).coerceAtLeast(300)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+300 SHD!", col, true)
                cb.log("${spec.title} raises a +300 holographic shield!", LogTone.HIGHLIGHT)
            }
            MikuCatalog.ScrollEffectKind.RECHARGE_ALL -> {
                hero.weapon = hero.weapon?.let { if (it.maxCharges > 0) it.copy(charges = it.maxCharges) else it }
                hero.accessory1 = hero.accessory1?.let { if (it.maxCharges in 1..200) it.copy(charges = it.maxCharges) else it }
                hero.accessory2 = hero.accessory2?.let { if (it.maxCharges in 1..200) it.copy(charges = it.maxCharges) else it }
                cb.log("${spec.title} recharges all weapons & accessories!", LogTone.POSITIVE)
            }
            MikuCatalog.ScrollEffectKind.VENOM_WAVE -> {
                visibleMobs.forEach { m ->
                    m.buffs[BuffType.POISON] = 14; m.buffs[BuffType.OOZE] = 12; m.buffs[BuffType.VULNERABLE] = 12
                }
                cb.log("${spec.title} drenches visible foes in venom & ooze!", LogTone.WARNING)
            }
            MikuCatalog.ScrollEffectKind.METEOR_DROP -> {
                visibleMobs.forEach { m ->
                    val dmg = rng.nextInt(160, 320)
                    m.hp -= dmg; m.hitFlash = 1f
                    cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFFF6D00, 0.45f)
                    cb.floatText(m.x.toFloat(), m.y.toFloat(), "METEOR -$dmg!", 0xFFFFAB40, true)
                    if (m.hp <= 0) onMobDeath(m)
                }
                cb.shake(0.85f)
                cb.log("${spec.title} calls starfire meteors down upon your foes!", LogTone.HIGHLIGHT)
            }
            else -> {}
        }
    }

    fun activateHeadset(
        item: ItemInstance,
        hero: HeroState,
        level: DungeonLevel,
        cb: EngineCallbacks,
        rng: Random,
        onMobDeath: (MobInstance) -> Unit
    ) {
        if (item.charges <= 0) {
            cb.log("Miku's Headset is recharging its sonic core.", LogTone.NORMAL)
            return
        }
        hero.replaceAccessory(item.copy(charges = item.charges - 1))
        hero.buffs[BuffType.HASTE] = 15
        hero.buffs[BuffType.BLESSED] = 15
        hero.shield = (hero.shield + 60 + hero.lvl * 2).coerceAtLeast(60)
        val foes = level.mobs.filter { it.hp > 0 && !it.allied && level.visible[level.idx(it.x, it.y)] }
        foes.forEach { m ->
            val dmg = rng.nextInt(120, 220) + hero.lvl
            m.hp -= dmg; m.hitFlash = 1f; m.buffs[BuffType.PARALYZED] = 3
            cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFF00E5FF, 0.35f)
            cb.floatText(m.x.toFloat(), m.y.toFloat(), "SONIC -$dmg!", 0xFF00E5FF, true)
            if (m.hp <= 0) onMobDeath(m)
        }
        cb.sfx(Sfx.ZAP)
        cb.shake(0.6f)
        cb.log("Miku's Headset unleashes Sonic Resonance across ${foes.size} foe(s)!", LogTone.HIGHLIGHT)
    }

    private fun spawnAlly(hero: HeroState, level: DungeonLevel, kind: MobKind, cb: EngineCallbacks) {
        val spawn = PathfindingAndFov.DIRS_8.firstOrNull {
            val sx = hero.x + it.x; val sy = hero.y + it.y
            level.inBounds(sx, sy) && level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
        }
        if (spawn == null) {
            cb.log("No open tile beside you to summon ${kind.displayName}.", LogTone.WARNING)
            return
        }
        val sx = hero.x + spawn.x; val sy = hero.y + spawn.y
        level.mobs.add(MobInstance(GameCatalogs.newId(), kind, sx, sy, kind.hp, kind.hp, sleeping = false, alerted = true, allied = true))
        cb.sfx(Sfx.LEVEL_UP)
        cb.spawnVfx(VfxKind.SPARK, sx.toFloat(), sy.toFloat(), sx.toFloat(), sy.toFloat(), 0xFF00E5FF, 0.4f)
        cb.log("Summoned ${kind.displayName} to fight beside you!", LogTone.HIGHLIGHT)
    }
}
