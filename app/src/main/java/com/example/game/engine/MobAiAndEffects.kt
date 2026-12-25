package com.example.game.engine

import com.example.game.data.GameCatalogs
import com.example.game.model.*
import kotlin.math.roundToInt
import kotlin.random.Random

class EngineCallbacks(
    val log: (String, LogTone) -> Unit,
    val floatText: (Float, Float, String, Long, Boolean) -> Unit,
    val spawnVfx: (VfxKind, Float, Float, Float, Float, Long, Float) -> Unit,
    val sfx: (Sfx) -> Unit,
    val shake: (Float) -> Unit,
    val unlockBadge: (String) -> Unit
)

object MobAiAndEffects {

    fun triggerWeaponEnchant(
        enchant: WeaponEnchant,
        hero: HeroState,
        mob: MobInstance,
        level: DungeonLevel,
        dmgDealt: Int,
        cb: EngineCallbacks,
        rng: Random
    ) {
        when (enchant) {
            WeaponEnchant.BLAZING -> if (rng.nextFloat() < 0.35f) {
                mob.buffs[BuffType.BURNING] = 5
                val extra = rng.nextInt(1, 5 + level.depth / 2)
                mob.hp -= extra
                cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.3f, "+$extra", 0xFFFF9800, false)
                cb.spawnVfx(VfxKind.SPARK, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFFFF6D00, 0.25f)
            }
            WeaponEnchant.CHILLING -> if (rng.nextFloat() < 0.35f) {
                mob.buffs[BuffType.CHILL] = 4
                cb.log("${mob.kind.displayName} is chilled!", LogTone.NORMAL)
            }
            WeaponEnchant.KINETIC -> if (mob.hp <= 0) {
                hero.kineticStore = (-mob.hp).coerceAtMost(25)
            }
            WeaponEnchant.SHOCKING -> if (rng.nextFloat() < 0.33f) {
                val extra = rng.nextInt(2, 6 + level.depth / 2)
                cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFF53E5FF, 0.2f)
                level.mobs.filter { it.id != mob.id && it.hp > 0 && GridPos(it.x, it.y).chebyshev(GridPos(mob.x, mob.y)) <= 2 }
                    .forEach { other ->
                        other.hp -= extra
                        cb.floatText(other.x.toFloat(), other.y.toFloat(), "-$extra", 0xFF53E5FF, false)
                        cb.spawnVfx(VfxKind.BEAM, mob.x.toFloat(), mob.y.toFloat(), other.x.toFloat(), other.y.toFloat(), 0xFF53E5FF, 0.2f)
                    }
            }
            WeaponEnchant.BLOCKING -> if (rng.nextFloat() < 0.3f) {
                hero.shield = (hero.shield + 2 + hero.lvl / 2).coerceAtMost(hero.maxHp / 2)
            }
            WeaponEnchant.BLOOMING -> if (rng.nextFloat() < 0.3f) {
                PathfindingAndFov.DIRS_8.shuffled(rng).take(2).forEach { d ->
                    val tx = mob.x + d.x; val ty = mob.y + d.y
                    if (level.tileAt(tx, ty) == Tile.FLOOR) level.setTile(tx, ty, Tile.HIGH_GRASS)
                }
            }
            WeaponEnchant.ELASTIC -> if (rng.nextFloat() < 0.28f) {
                val dx = (mob.x - hero.x).coerceIn(-1, 1)
                val dy = (mob.y - hero.y).coerceIn(-1, 1)
                val nx = mob.x + dx; val ny = mob.y + dy
                if (level.tileAt(nx, ny).passable && level.mobAt(nx, ny) == null) {
                    mob.x = nx; mob.y = ny
                }
            }
            WeaponEnchant.PROJECTING -> {} // handled by reach calculation
            WeaponEnchant.UNSTABLE -> {
                val pool = listOf(WeaponEnchant.BLAZING, WeaponEnchant.CHILLING, WeaponEnchant.SHOCKING, WeaponEnchant.ELASTIC, WeaponEnchant.VAMPIRIC)
                triggerWeaponEnchant(pool[rng.nextInt(pool.size)], hero, mob, level, dmgDealt, cb, rng)
            }
            WeaponEnchant.LUCKY -> {} // handled on kill
            WeaponEnchant.CORRUPTING -> if (mob.hp <= 0 && !mob.kind.isBoss && rng.nextFloat() < 0.25f) {
                mob.hp = mob.maxHp / 2
                mob.allied = true
                cb.log("${mob.kind.displayName} is corrupted to fight for you!", LogTone.POSITIVE)
            }
            WeaponEnchant.GRIM -> if (mob.hp > 0 && !mob.kind.isBoss && mob.hp < mob.maxHp * 0.4f && rng.nextFloat() < 0.14f) {
                mob.hp = 0
                cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "GRIM!", 0xFFB66DFF, true)
                cb.log("The Grim enchantment claims ${mob.kind.displayName}!", LogTone.HIGHLIGHT)
            }
            WeaponEnchant.VAMPIRIC -> if (dmgDealt > 0 && rng.nextFloat() < 0.3f) {
                val heal = (dmgDealt * 0.35f).roundToInt().coerceAtLeast(1)
                hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal", 0xFF4FE37A, false)
            }
        }
    }

    fun triggerArmorGlyph(
        glyph: ArmorGlyph,
        hero: HeroState,
        attacker: MobInstance,
        level: DungeonLevel,
        cb: EngineCallbacks,
        rng: Random,
        dmgTaken: Int = 0
    ) {
        when (glyph) {
            ArmorGlyph.REVENGE -> if (dmgTaken > 0 && attacker.hp > 0) {
                attacker.hp -= dmgTaken
                attacker.hitFlash = 1f
                cb.spawnVfx(VfxKind.SPARK, hero.x.toFloat(), hero.y.toFloat(), attacker.x.toFloat(), attacker.y.toFloat(), 0xFFFF5252, 0.25f)
                cb.floatText(attacker.x.toFloat(), attacker.y.toFloat() - 0.25f, "-$dmgTaken REV", 0xFFFF5252, true)
                cb.log("Revenge reflects $dmgTaken damage back at ${attacker.kind.displayName}!", LogTone.HIGHLIGHT)
            }
            ArmorGlyph.THORNS -> if (rng.nextFloat() < 0.3f) {
                attacker.buffs[BuffType.BLEEDING] = 4
                cb.log("Your thorny armor wounds ${attacker.kind.displayName}!", LogTone.POSITIVE)
            }
            ArmorGlyph.REPULSION -> if (rng.nextFloat() < 0.3f) {
                val dx = (attacker.x - hero.x).coerceIn(-1, 1)
                val dy = (attacker.y - hero.y).coerceIn(-1, 1)
                val nx = attacker.x + dx; val ny = attacker.y + dy
                if (level.tileAt(nx, ny).passable && level.mobAt(nx, ny) == null) {
                    attacker.x = nx; attacker.y = ny
                }
            }
            ArmorGlyph.POTENTIAL -> {
                hero.weapon = hero.weapon?.let { if (it.maxCharges > 0 && it.charges < it.maxCharges) it.copy(charges = it.charges + 1) else it }
                hero.accessory1 = hero.accessory1?.let { if (it.maxCharges in 1..20 && it.charges < it.maxCharges) it.copy(charges = it.charges + 1) else it }
                hero.accessory2 = hero.accessory2?.let { if (it.maxCharges in 1..20 && it.charges < it.maxCharges) it.copy(charges = it.charges + 1) else it }
            }
            ArmorGlyph.AFFECTION -> if (rng.nextFloat() < 0.2f && !attacker.kind.isBoss) {
                attacker.buffs[BuffType.CHARMED] = 4
                cb.log("${attacker.kind.displayName} is charmed!", LogTone.POSITIVE)
            }
            ArmorGlyph.ENTANGLEMENT -> if (rng.nextFloat() < 0.22f) {
                hero.buffs[BuffType.BARKSKIN] = 5
            }
            else -> {}
        }
    }

    fun triggerTrap(
        trap: TrapKind,
        pos: GridPos,
        hero: HeroState,
        level: DungeonLevel,
        cb: EngineCallbacks,
        rng: Random
    ) {
        level.setTile(pos.x, pos.y, Tile.TRAP_TRIGGERED)
        cb.sfx(Sfx.TRAP)
        cb.shake(0.6f)
        cb.log("You triggered a ${trap.label}!", LogTone.WARNING)
        when (trap) {
            TrapKind.DART -> {
                val dmg = rng.nextInt(2, 5 + level.depth)
                CombatAndItems.applyHeroDamage(hero, dmg)
                hero.buffs[BuffType.POISON] = 4
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$dmg", 0xFFFF5B5B, false)
            }
            TrapKind.BURNING -> {
                hero.buffs[BuffType.BURNING] = 5
                level.fireTurns[pos] = 4
                cb.spawnVfx(VfxKind.BLAST, pos.x.toFloat(), pos.y.toFloat(), pos.x.toFloat(), pos.y.toFloat(), 0xFFFF6D00, 0.3f)
            }
            TrapKind.ALARM -> {
                level.mobs.forEach { it.sleeping = false; it.alerted = true; it.lastSeenHero = GridPos(hero.x, hero.y) }
                cb.log("A piercing gong echoes across the dungeon floor!", LogTone.NEGATIVE)
            }
            TrapKind.TELEPORT -> teleportHero(hero, level, cb, rng)
            TrapKind.POISON -> hero.buffs[BuffType.POISON] = 6
            TrapKind.FROST -> hero.buffs[BuffType.CHILL] = 5
            TrapKind.GRIPPING -> {
                hero.buffs[BuffType.BLEEDING] = 4
                hero.buffs[BuffType.CRIPPLED] = 3
            }
            TrapKind.ROCKFALL -> {
                val dmg = rng.nextInt(3, 8 + level.depth)
                CombatAndItems.applyHeroDamage(hero, dmg)
                hero.buffs[BuffType.PARALYZED] = 1
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$dmg", 0xFFFF5B5B, true)
            }
            TrapKind.SUMMON -> {
                val adj = PathfindingAndFov.DIRS_8.shuffled(rng).take(2)
                for (d in adj) {
                    val mx = hero.x + d.x; val my = hero.y + d.y
                    if (level.tileAt(mx, my).passable && level.mobAt(mx, my) == null) {
                        val k = GameCatalogs.pickMob(level.depth, rng)
                        level.mobs.add(MobInstance(GameCatalogs.newId(), k, mx, my, k.hp, k.hp, sleeping = false, alerted = true))
                    }
                }
            }
        }
    }

    fun teleportHero(hero: HeroState, level: DungeonLevel, cb: EngineCallbacks, rng: Random) {
        for (i in 0 until 80) {
            val tx = 1 + rng.nextInt(level.width - 2)
            val ty = 1 + rng.nextInt(level.height - 2)
            if (level.tileAt(tx, ty).passable && level.mobAt(tx, ty) == null && level.tileAt(tx, ty) != Tile.TRAP_VISIBLE) {
                hero.x = tx; hero.y = ty
                cb.spawnVfx(VfxKind.SPARK, tx.toFloat(), ty.toFloat(), tx.toFloat(), ty.toFloat(), 0xFF53A8FF, 0.3f)
                cb.log("You blink to another room!", LogTone.HIGHLIGHT)
                return
            }
        }
    }

    fun actMob(
        mob: MobInstance,
        hero: HeroState,
        level: DungeonLevel,
        cb: EngineCallbacks,
        rng: Random
    ) {
        if (mob.hp <= 0) return

        // Tick mob buffs
        tickMobBuffs(mob, level, cb, rng)
        if (mob.hp <= 0) return
        if (mob.buffs.containsKey(BuffType.PARALYZED) || mob.buffs.containsKey(BuffType.FROZEN)) return

        // Evil Eye Death Gaze beam release!
        if (mob.chargingBeam) {
            mob.chargingBeam = false
            val target = mob.beamTarget ?: GridPos(hero.x, hero.y)
            cb.spawnVfx(VfxKind.BEAM, mob.x.toFloat(), mob.y.toFloat(), target.x.toFloat(), target.y.toFloat(), 0xFFFF3366, 0.35f)
            cb.sfx(Sfx.ZAP)
            if (target == GridPos(hero.x, hero.y) || PathfindingAndFov.traceBallistica(level, mob.x, mob.y, target.x, target.y, stopAtMob = false) == GridPos(hero.x, hero.y)) {
                val dmg = rng.nextInt(28, 46)
                CombatAndItems.applyHeroDamage(hero, dmg)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$dmg!", 0xFFFF3366, true)
                cb.log("Evil Eye's death gaze scorches you for $dmg!", LogTone.NEGATIVE)
                cb.shake(0.9f)
                hero.armor?.armorGlyph?.let { triggerArmorGlyph(it, hero, mob, level, cb, rng, dmg) }
            }
            return
        }

        // Goo water heal
        if (mob.kind == MobKind.GOO && level.tileAt(mob.x, mob.y) == Tile.WATER && mob.hp < mob.maxHp) {
            mob.hp = (mob.hp + 2).coerceAtMost(mob.maxHp)
            cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "+2", 0xFF4FE37A, false)
        }

        // Corrupted / summoned / Castle raid ally attacks nearest enemy
        if (mob.allied) {
            val enemy = level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id }
                .minByOrNull { GridPos(it.x, it.y).distSq(GridPos(mob.x, mob.y)) }
            if (enemy != null) {
                val eDist = GridPos(mob.x, mob.y).chebyshev(GridPos(enemy.x, enemy.y))
                val range = if (mob.kind.ranged) 8 else 1
                if (eDist <= range && (eDist == 1 || PathfindingAndFov.hasLineOfSight(level, mob.x, mob.y, enemy.x, enemy.y))) {
                    val dx = (enemy.x - mob.x).toFloat()
                    val dy = (enemy.y - mob.y).toFloat()
                    val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                    if (dx < -0.1f) mob.facingLeft = true else if (dx > 0.1f) mob.facingLeft = false
                    mob.lungeX = (dx / len) * 0.45f
                    mob.lungeY = (dy / len) * 0.45f
                    mob.lungeAge = 1f
                    val dmg = rng.nextInt(mob.kind.minDmg, mob.kind.maxDmg + 1)
                    enemy.hp -= dmg
                    enemy.hitFlash = 1f
                    enemy.alerted = true
                    enemy.sleeping = false
                    val isCthulu = mob.kind == MobKind.CTHULU
                    val color = when (mob.kind) {
                        MobKind.CTHULU -> 0xFF00E676
                        MobKind.ALLY_BLOXY -> 0xFFFF3333
                        MobKind.ALLY_MIKU -> 0xFF00E5FF
                        MobKind.ALLY_MAGE -> 0xFF53A8FF
                        MobKind.ALLY_CLERIC -> 0xFFFFD54F
                        else -> 0xFF4FE37A
                    }
                    if (isCthulu) {
                        cb.spawnVfx(VfxKind.BLAST, enemy.x.toFloat(), enemy.y.toFloat(), enemy.x.toFloat(), enemy.y.toFloat(), 0xFF00E676, 0.35f)
                        cb.shake(0.55f)
                        cb.floatText(enemy.x.toFloat(), enemy.y.toFloat() - 0.3f, "CTHULU -$dmg!", 0xFF00E676, true)
                        cb.log("Big Cthulu tears into ${enemy.kind.displayName} for $dmg!", LogTone.HIGHLIGHT)
                    } else if (eDist > 1) {
                        cb.spawnVfx(VfxKind.PROJECTILE, mob.x.toFloat(), mob.y.toFloat(), enemy.x.toFloat(), enemy.y.toFloat(), color, 0.22f)
                        cb.floatText(enemy.x.toFloat(), enemy.y.toFloat(), "-$dmg", color, false)
                    } else {
                        cb.spawnVfx(VfxKind.SLASH, mob.x.toFloat(), mob.y.toFloat(), enemy.x.toFloat(), enemy.y.toFloat(), color, 0.16f)
                        cb.floatText(enemy.x.toFloat(), enemy.y.toFloat(), "-$dmg", color, false)
                    }
                } else {
                    val step = PathfindingAndFov.nextStepToward(level, GridPos(mob.x, mob.y), GridPos(enemy.x, enemy.y))
                    if (step != null && step != GridPos(hero.x, hero.y) && level.mobAt(step.x, step.y) == null) {
                        if (step.x < mob.x) mob.facingLeft = true else if (step.x > mob.x) mob.facingLeft = false
                        mob.x = step.x; mob.y = step.y
                    }
                }
            }
            return
        }

        val mobPos = GridPos(mob.x, mob.y)
        val heroPos = GridPos(hero.x, hero.y)
        val dist = mobPos.chebyshev(heroPos)
        val canSeeHero = !hero.buffs.containsKey(BuffType.INVISIBLE) &&
            dist <= 6 && PathfindingAndFov.hasLineOfSight(level, mob.x, mob.y, hero.x, hero.y)

        if (canSeeHero) {
            if (mob.sleeping) {
                val stealthBonus = if (hero.armor?.armorGlyph == ArmorGlyph.OBFUSCATION) 0.4f else 0.7f
                if (rng.nextFloat() < stealthBonus || dist <= 2) {
                    mob.sleeping = false
                    mob.alerted = true
                }
            } else {
                mob.alerted = true
            }
            mob.lastSeenHero = heroPos
        }

        if (mob.sleeping) return

        // Terror or Thief with stolen item flees!
        if (mob.buffs.containsKey(BuffType.TERROR) || (mob.stolenItem != null && (mob.kind == MobKind.THIEF || mob.kind == MobKind.BANDIT))) {
            val flee = PathfindingAndFov.DIRS_8.filter {
                val nx = mob.x + it.x; val ny = mob.y + it.y
                level.tileAt(nx, ny).passable && level.mobAt(nx, ny) == null && GridPos(nx, ny) != heroPos
            }.maxByOrNull { GridPos(mob.x + it.x, mob.y + it.y).distSq(heroPos) }
            if (flee != null) { mob.x += flee.x; mob.y += flee.y }
            return
        }

        if (!canSeeHero && mob.lastSeenHero != null) {
            if (mobPos == mob.lastSeenHero) {
                mob.lastSeenHero = null
            } else {
                val step = PathfindingAndFov.nextStepToward(level, mobPos, mob.lastSeenHero!!)
                if (step != null && step != heroPos && level.mobAt(step.x, step.y) == null) {
                    mob.x = step.x; mob.y = step.y
                }
            }
            return
        }
        if (!canSeeHero) return

        // Grand Castle bosses: Big Baller, Big Noob, and 3-stage Baller-Noob Titan fusion!
        if (mob.kind == MobKind.BIG_BALLER || mob.kind == MobKind.BIG_NOOB || mob.kind == MobKind.BALLER_NOOB_FUSION) {
            mob.specialCounter++
            val stage = mob.fusionStage.coerceAtLeast(1)
            val isFusion = mob.kind == MobKind.BALLER_NOOB_FUSION
            val isNoob = mob.kind == MobKind.BIG_NOOB
            val slamEvery = when {
                isFusion && stage >= 3 -> 2
                isFusion && stage == 2 -> 3
                else -> 4
            }
            val projColor = when {
                isFusion && stage == 3 -> 0xFFFFEA00
                isFusion && stage == 2 -> 0xFFFF6D00
                isNoob -> 0xFFFFD04F
                else -> 0xFFFF1744
            }
            val bonusDmg = if (isFusion) stage * 8 else 0

            val nearestAlly = level.mobs.filter { it.hp > 0 && it.allied }
                .minByOrNull { GridPos(it.x, it.y).distSq(mobPos) }
            val allyDist = nearestAlly?.let { GridPos(it.x, it.y).chebyshev(mobPos) } ?: 999

            // Shockwave Slam
            if (mob.specialCounter % slamEvery == 0) {
                cb.spawnVfx(VfxKind.BLAST, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), projColor, 0.42f)
                cb.shake(if (isFusion) 1.15f else 0.9f)
                cb.sfx(Sfx.HURT)
                val msg = when {
                    isFusion -> "${mob.kind.displayName} [Stage $stage/3] triggers a cataclysmic shockwave!"
                    isNoob -> "Big Noob slams the castle floor with a golden stomp!"
                    else -> "Big Baller unleashes a crimson shockwave!"
                }
                cb.log(msg, LogTone.NEGATIVE)
                val slamRange = if (isFusion) 5 else 4
                if (dist <= slamRange) {
                    val dmg = rng.nextInt(22, 42) + bonusDmg
                    CombatAndItems.applyHeroDamage(hero, dmg)
                    cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$dmg!", projColor, true)
                    hero.armor?.armorGlyph?.let { triggerArmorGlyph(it, hero, mob, level, cb, rng, dmg) }
                }
                level.mobs.filter { it.hp > 0 && it.allied && GridPos(it.x, it.y).chebyshev(mobPos) <= slamRange }.forEach { a ->
                    val aDmg = rng.nextInt(20, 38) + bonusDmg
                    a.hp -= aDmg; a.hitFlash = 1f
                    cb.floatText(a.x.toFloat(), a.y.toFloat(), "-$aDmg", projColor, false)
                }
                return
            }

            // Ranged Barrage against nearest ally or hero
            if (nearestAlly != null && allyDist <= dist && allyDist <= 9) {
                val dmg = rng.nextInt(mob.kind.minDmg, mob.kind.maxDmg + 1) + bonusDmg
                nearestAlly.hp -= dmg
                nearestAlly.hitFlash = 1f
                cb.spawnVfx(VfxKind.PROJECTILE, mob.x.toFloat(), mob.y.toFloat(), nearestAlly.x.toFloat(), nearestAlly.y.toFloat(), projColor, 0.24f)
                cb.floatText(nearestAlly.x.toFloat(), nearestAlly.y.toFloat(), "-$dmg", projColor, false)
                if (allyDist > 2) {
                    val step = PathfindingAndFov.nextStepToward(level, mobPos, GridPos(nearestAlly.x, nearestAlly.y))
                    if (step != null && step != heroPos && level.mobAt(step.x, step.y) == null) { mob.x = step.x; mob.y = step.y }
                }
                return
            } else if (dist in 2..10) {
                val dmg = rng.nextInt(mob.kind.minDmg, mob.kind.maxDmg + 1) + bonusDmg
                CombatAndItems.applyHeroDamage(hero, dmg)
                cb.spawnVfx(VfxKind.PROJECTILE, mob.x.toFloat(), mob.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), projColor, 0.24f)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$dmg", projColor, false)
                cb.log("${mob.kind.displayName} blasts you for $dmg!", LogTone.NEGATIVE)
                cb.sfx(Sfx.HURT)
                hero.armor?.armorGlyph?.let { triggerArmorGlyph(it, hero, mob, level, cb, rng, dmg) }
                if (dist > 2) {
                    val step = PathfindingAndFov.nextStepToward(level, mobPos, heroPos)
                    if (step != null && step != heroPos && level.mobAt(step.x, step.y) == null) { mob.x = step.x; mob.y = step.y }
                }
                return
            }
        }

        // Boss specials
        if (mob.kind == MobKind.GOO && dist <= 1 && mob.specialCounter == 0 && rng.nextFloat() < 0.25f) {
            mob.specialCounter = 1
            cb.log("Goo is pumping itself up! Step back!", LogTone.WARNING)
            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.3f, "!!!", 0xFFFF914D, true)
            return
        } else if (mob.kind == MobKind.GOO && mob.specialCounter == 1) {
            mob.specialCounter = 0
            if (dist <= 2) {
                val dmg = rng.nextInt(10, 22)
                CombatAndItems.applyHeroDamage(hero, dmg)
                hero.buffs[BuffType.OOZE] = 5
                cb.spawnVfx(VfxKind.BLAST, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFF9C27B0, 0.35f)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$dmg!", 0xFFCF66FF, true)
                cb.log("Goo blasts you with caustic ooze for $dmg!", LogTone.NEGATIVE)
                cb.shake(0.8f)
                cb.sfx(Sfx.HURT)
                hero.armor?.armorGlyph?.let { triggerArmorGlyph(it, hero, mob, level, cb, rng, dmg) }
            }
            return
        }

        if (mob.kind == MobKind.TENGU && rng.nextFloat() < 0.22f) {
            // Teleport elsewhere in arena
            for (t in 0 until 20) {
                val tx = 3 + rng.nextInt(level.width - 6)
                val ty = 4 + rng.nextInt(level.height - 8)
                if (level.tileAt(tx, ty).passable && level.mobAt(tx, ty) == null && GridPos(tx, ty).chebyshev(heroPos) >= 3) {
                    mob.x = tx; mob.y = ty
                    cb.spawnVfx(VfxKind.SPARK, tx.toFloat(), ty.toFloat(), tx.toFloat(), ty.toFloat(), 0xFFFF5252, 0.25f)
                    break
                }
            }
        }

        if (mob.kind == MobKind.DWARF_KING && mob.specialCounter % 5 == 0 && level.mobs.count { it.hp > 0 } < 5) {
            mob.specialCounter++
            val adj = PathfindingAndFov.DIRS_8.firstOrNull {
                val sx = mob.x + it.x; val sy = mob.y + it.y
                level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
            }
            if (adj != null) {
                val s = MobInstance(GameCatalogs.newId(), MobKind.GHOUL, mob.x + adj.x, mob.y + adj.y, 28, 28, sleeping = false, alerted = true)
                level.mobs.add(s)
                cb.log("The Dwarf King summons a loyal Ghoul!", LogTone.WARNING)
            }
        } else if (mob.kind == MobKind.DWARF_KING) {
            mob.specialCounter++
        }

        if (mob.kind == MobKind.NECROMANCER && dist in 2..5 && level.mobs.count { it.kind == MobKind.SKELETON && it.hp > 0 } < 2 && rng.nextFloat() < 0.25f) {
            val adj = PathfindingAndFov.DIRS_8.firstOrNull {
                val sx = mob.x + it.x; val sy = mob.y + it.y
                level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
            }
            if (adj != null) {
                level.mobs.add(MobInstance(GameCatalogs.newId(), MobKind.SKELETON, mob.x + adj.x, mob.y + adj.y, 22, 22, sleeping = false, alerted = true))
                cb.log("The Necromancer raises a Skeleton!", LogTone.WARNING)
                return
            }
        }

        if (mob.kind == MobKind.GUARD && dist in 3..5 && mob.specialCounter == 0 && rng.nextFloat() < 0.35f) {
            mob.specialCounter = 1
            val pullPos = PathfindingAndFov.nextStepToward(level, mobPos, heroPos)
            if (pullPos != null && level.mobAt(pullPos.x, pullPos.y) == null) {
                hero.x = pullPos.x; hero.y = pullPos.y
                cb.log("The Prison Guard drags you in with heavy chains!", LogTone.NEGATIVE)
                cb.shake(0.5f)
                return
            }
        }

        if (mob.kind == MobKind.EVIL_EYE && dist in 2..6 && rng.nextFloat() < 0.35f) {
            mob.chargingBeam = true
            mob.beamTarget = heroPos
            cb.log("The Evil Eye is charging a lethal beam! Take cover!", LogTone.NEGATIVE)
            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.3f, "CHARGE", 0xFFFF3366, true)
            return
        }

        // Melee or ranged attack
        val attacksPerTurn = if (mob.kind.atkDelay <= 0.5f) 2 else 1
        if (dist == 1) {
            repeat(attacksPerTurn) {
                if (hero.hp <= 0) return
                performMobAttack(mob, hero, level, isMagic = false, cb, rng)
            }
        } else if (mob.kind.ranged && dist <= 5) {
            performMobAttack(mob, hero, level, isMagic = true, cb, rng)
        } else {
            // Move toward hero (with speed handling for Crabs/Bats)
            mob.speedCarry += mob.kind.speed * (if (mob.buffs.containsKey(BuffType.CHILL)) 0.6f else 1f)
            val steps = mob.speedCarry.toInt().coerceIn(0, 2)
            mob.speedCarry -= steps
            repeat(steps) {
                if (GridPos(mob.x, mob.y).adjacent(heroPos)) {
                    performMobAttack(mob, hero, level, isMagic = false, cb, rng)
                    return
                }
                val step = PathfindingAndFov.nextStepToward(level, GridPos(mob.x, mob.y), heroPos)
                if (step != null && step != heroPos && level.mobAt(step.x, step.y) == null) {
                    mob.x = step.x; mob.y = step.y
                }
            }
        }
    }

    private fun performMobAttack(
        mob: MobInstance,
        hero: HeroState,
        level: DungeonLevel,
        isMagic: Boolean,
        cb: EngineCallbacks,
        rng: Random
    ) {
        if (mob.buffs.containsKey(BuffType.CHARMED)) return
        // Trigger physical lunge animation toward hero!
        val dx = (hero.x - mob.x).toFloat()
        val dy = (hero.y - mob.y).toFloat()
        val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        if (dx < -0.1f) mob.facingLeft = true else if (dx > 0.1f) mob.facingLeft = false
        mob.lungeX = (dx / len) * 0.45f
        mob.lungeY = (dy / len) * 0.45f
        mob.lungeAge = 1f
        if (isMagic) {
            val boltCol = when (mob.kind) {
                MobKind.DM100 -> 0xFF53E5FF
                MobKind.SHAMAN -> 0xFFB66DFF
                MobKind.WARLOCK -> 0xFF9C27B0
                MobKind.TENGU -> 0xFFCFD8DC
                else -> 0xFFFF6D00
            }
            cb.spawnVfx(VfxKind.PROJECTILE, mob.x.toFloat(), mob.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), boltCol, 0.22f)
            cb.sfx(Sfx.ZAP)
        } else {
            cb.spawnVfx(VfxKind.SLASH, mob.x.toFloat(), mob.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFF6B6B, 0.2f)
        }
        val res = CombatAndItems.rollMobAttack(mob, hero, isMagic, rng)
        if (!res.hit) {
            cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.2f, "DODGE", 0xFF9EA6BA, false)
            cb.log("You dodged ${mob.kind.displayName}'s attack.", LogTone.NORMAL)
            return
        }
        val wasBroken = hero.armor?.isArmorBroken() == true
        CombatAndItems.applyHeroDamage(hero, res.damage)
        cb.sfx(Sfx.HURT)
        if (res.damage > 0) cb.shake(0.35f)
        cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.25f, "-${res.damage}", 0xFFFF5B5B, res.damage >= 12)
        cb.log("${mob.kind.displayName} hits you for ${res.damage} damage.", if (res.damage >= 8) LogTone.NEGATIVE else LogTone.NORMAL)
        if (!wasBroken && hero.armor?.isArmorBroken() == true) {
            cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.6f, "ARMOR BROKEN!", 0xFF42A5F5, true)
            cb.log("Your ${hero.armor!!.name} wore out! Buy a Repair Tool from a merchant to fix it.", LogTone.WARNING)
        }

        // Armor glyph reactive procs (All-Enchant triggers every reactive glyph!)
        if ((hero.armor?.allEnchantStacks ?: 0) > 0) {
            ArmorGlyph.entries.forEach { triggerArmorGlyph(it, hero, mob, level, cb, rng, res.damage) }
        } else {
            hero.armor?.armorGlyph?.let { triggerArmorGlyph(it, hero, mob, level, cb, rng, res.damage) }
        }

        // Mob-specific status procs
        when (mob.kind) {
            MobKind.ALBINO -> if (rng.nextFloat() < 0.3f) hero.buffs[BuffType.BLEEDING] = 3
            MobKind.GOO -> if (rng.nextFloat() < 0.35f) hero.buffs[BuffType.OOZE] = 4
            MobKind.BANDIT -> if (rng.nextFloat() < 0.4f) {
                hero.buffs[BuffType.POISON] = 4; hero.buffs[BuffType.CRIPPLED] = 3
            }
            MobKind.THIEF -> if (mob.stolenItem == null && hero.gold >= 10 && rng.nextFloat() < 0.35f) {
                val amt = minOf(hero.gold, 25)
                hero.gold -= amt
                mob.stolenItem = GameCatalogs.createGold(amt)
                cb.log("The Crazy Thief snatched $amt gold and fled!", LogTone.WARNING)
            }
            MobKind.BAT -> if (res.damage > 0) {
                val heal = (res.damage / 2).coerceAtLeast(1)
                mob.hp = (mob.hp + heal).coerceAtMost(mob.maxHp)
                cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "+$heal", 0xFF4FE37A, false)
            }
            MobKind.SHAMAN -> if (isMagic && rng.nextFloat() < 0.5f) {
                val deb = listOf(BuffType.WEAKNESS, BuffType.VULNERABLE, BuffType.HEX)[rng.nextInt(3)]
                hero.buffs[deb] = 5
            }
            MobKind.SPINNER -> if (rng.nextFloat() < 0.45f) hero.buffs[BuffType.POISON] = 5
            MobKind.DM200 -> if (isMagic && rng.nextFloat() < 0.5f) hero.buffs[BuffType.POISON] = 4
            MobKind.ELEMENTAL_FIRE -> if (rng.nextFloat() < 0.4f) hero.buffs[BuffType.BURNING] = 4
            MobKind.ELEMENTAL_FROST -> if (rng.nextFloat() < 0.4f) hero.buffs[BuffType.CHILL] = 4
            MobKind.SUCCUBUS -> if (rng.nextFloat() < 0.3f) hero.buffs[BuffType.CHARMED] = 3
            MobKind.SCORPIO -> if (rng.nextFloat() < 0.4f) hero.buffs[BuffType.CRIPPLED] = 4
            MobKind.RIPPER -> if (rng.nextFloat() < 0.45f) hero.buffs[BuffType.BLEEDING] = 4
            else -> {}
        }
    }

    private fun tickMobBuffs(mob: MobInstance, level: DungeonLevel, cb: EngineCallbacks, rng: Random) {
        val keys = mob.buffs.keys.toList()
        for (k in keys) {
            val left = (mob.buffs[k] ?: 0) - 1
            when (k) {
                BuffType.BURNING -> {
                    val dmg = rng.nextInt(1, 5)
                    mob.hp -= dmg
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg", 0xFFFF9800, false)
                    if (level.tileAt(mob.x, mob.y) == Tile.WATER) { mob.buffs.remove(k); continue }
                }
                BuffType.POISON -> {
                    val dmg = rng.nextInt(1, 4 + level.depth / 4)
                    mob.hp -= dmg
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg", 0xFF7BE048, false)
                }
                BuffType.BLEEDING, BuffType.OOZE -> {
                    val dmg = rng.nextInt(1, 4)
                    mob.hp -= dmg
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg", 0xFFE53935, false)
                }
                else -> {}
            }
            if (left <= 0) mob.buffs.remove(k) else mob.buffs[k] = left
        }
    }
}
