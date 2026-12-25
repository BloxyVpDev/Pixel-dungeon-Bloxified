package com.example.game.engine

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

object CombatAndItems {

    data class HitResult(
        val hit: Boolean,
        val damage: Int,
        val isSurprise: Boolean,
        val isCrit: Boolean,
        val note: String = ""
    )

    fun heroAttackSkill(hero: HeroState, isRanged: Boolean = false): Float {
        var skill = hero.atkSkill.toFloat()
        val weapon = hero.weapon
        if (!isRanged && weapon != null) {
            skill *= weapon.accMod
            val enc = (weapon.strReq() - hero.effectiveStr()).coerceAtLeast(0)
            if (enc > 0) skill /= 1.5f.pow(enc)
            if (weapon.weaponCurse == WeaponCurse.WAYWARD && weapon.cursed) skill *= 0.55f
        }
        if (hero.hasRing(RingKind.ACCURACY)) {
            skill *= 1.2f.pow(hero.ringLevel(RingKind.ACCURACY).coerceAtLeast(1))
        }
        if (hero.hasArtifact(ArtifactKind.GOD_CROSS)) skill *= 1.15f
        val accEnchantBonus = (hero.accessory1?.allEnchantStacks ?: 0) + (hero.accessory2?.allEnchantStacks ?: 0)
        if (accEnchantBonus > 0) skill += accEnchantBonus * 0.5f
        if ((weapon?.allEnchantStacks ?: 0) > 0) skill += (weapon?.allEnchantStacks ?: 0) * 0.4f
        if (hero.buffs.containsKey(BuffType.BLESSED)) skill *= 1.25f
        if (hero.buffs.containsKey(BuffType.HEX)) skill *= 0.8f
        if (hero.buffs.containsKey(BuffType.BLIND)) skill *= 0.5f
        return skill
    }

    fun heroDefenseSkill(hero: HeroState): Float {
        var skill = hero.defSkill.toFloat()
        val weapon = hero.weapon
        if (weapon != null) skill += weapon.defBonus
        if (hero.hasRing(RingKind.EVASION)) {
            skill *= 1.2f.pow(hero.ringLevel(RingKind.EVASION).coerceAtLeast(1))
        }
        val accDefBonus = (hero.accessory1?.allEnchantStacks ?: 0) + (hero.accessory2?.allEnchantStacks ?: 0)
        if (accDefBonus > 0) skill += accDefBonus * 0.5f
        if ((hero.armor?.allEnchantStacks ?: 0) > 0) skill += (hero.armor?.allEnchantStacks ?: 0) * 0.4f
        if (hero.buffs.containsKey(BuffType.BLESSED)) skill *= 1.25f
        if (hero.buffs.containsKey(BuffType.HEX)) skill *= 0.8f
        if (hero.buffs.containsKey(BuffType.FROZEN) || hero.buffs.containsKey(BuffType.PARALYZED)) return 0f
        return skill
    }

    fun heroArmorDr(hero: HeroState, rng: Random): Int {
        var minDr = 0
        var maxDr = 0
        val armor = hero.armor
        if (armor != null && !armor.isArmorBroken()) {
            minDr += armor.armorDrMin()
            maxDr += armor.armorDrMax()
            if (armor.armorGlyph == ArmorGlyph.STONE) {
                minDr += (hero.defSkill / 4)
                maxDr += (hero.defSkill / 2)
            }
            if (armor.allEnchantStacks > 0) {
                minDr += armor.allEnchantStacks / 2
                maxDr += armor.allEnchantStacks
            }
        }
        val weapon = hero.weapon
        if (weapon != null && weapon.drBonus > 0) {
            maxDr += weapon.drBonus + weapon.level.coerceAtLeast(0)
        }
        if (hero.buffs.containsKey(BuffType.BARKSKIN)) {
            maxDr += 4 + hero.lvl / 2
        }
        return if (maxDr <= minDr) minDr else rng.nextInt(minDr, maxDr + 1)
    }

    fun isSurpriseAttack(hero: HeroState, mob: MobInstance, level: DungeonLevel? = null): Boolean {
        if (mob.sleeping) return true
        if (hero.buffs.containsKey(BuffType.INVISIBLE)) return true
        if (mob.buffs.containsKey(BuffType.PARALYZED) || mob.buffs.containsKey(BuffType.FROZEN) || mob.buffs.containsKey(BuffType.TERROR)) return true
        if (!mob.alerted) return true
        if (level != null && level.tileAt(mob.x, mob.y) == Tile.OPEN_DOOR) return true
        return false
    }

    fun rollHeroAttack(
        hero: HeroState,
        mob: MobInstance,
        weaponOverride: ItemInstance? = null,
        rng: Random,
        level: DungeonLevel? = null
    ): HitResult {
        val weapon = weaponOverride ?: hero.weapon
        val surprise = isSurpriseAttack(hero, mob, level)
        if (weapon?.defId == "baller_red_ball") {
            return HitResult(true, 90, surprise, true, "BALLER!")
        }
        val hit = if (surprise) {
            true
        } else {
            val acu = rng.nextFloat() * heroAttackSkill(hero, weaponOverride != null)
            val def = rng.nextFloat() * mob.kind.defSkill.toFloat()
            acu >= def
        }
        if (!hit) return HitResult(false, 0, false, false, "missed")

        var dmg = if (weapon != null) {
            val minD = weapon.effectiveMin(hero.lvl)
            val maxD = weapon.effectiveMax(hero.lvl)
            var base = if (maxD > minD) rng.nextInt(minD, maxD + 1) else minD
            // Surprise bonus for Dagger, Dirk, Assassin's Blade, Throwing Knife
            if (surprise && weapon.surpriseBonus > 0f) {
                val bonusMin = minD + ((maxD - minD) * weapon.surpriseBonus).roundToInt()
                base = if (maxD > bonusMin) rng.nextInt(bonusMin, maxD + 1) else maxD
            }
            // Excess strength bonus (capped to prevent runaway scaling)
            val excessStr = (hero.effectiveStr() - weapon.strReq()).coerceIn(0, 8)
            if (excessStr > 0 && weapon.defId != "spirit_bow") {
                base += rng.nextInt(0, excessStr + 1)
            }
            base
        } else {
            rng.nextInt(1, max(2, hero.effectiveStr() - 4))
        }

        // Rogue talent / subclass natural flair
        if (hero.heroClass == HeroClass.ROGUE && surprise) {
            dmg = (dmg * 1.15f).roundToInt()
        }
        // Kinetic enchantment stored damage
        if (hero.kineticStore > 0 && weapon?.weaponEnchant == WeaponEnchant.KINETIC) {
            dmg += hero.kineticStore.coerceAtMost(24)
            hero.kineticStore = 0
        }
        // All-Enchant resonance bonus (capped cleanly so enchanted blades stay balanced!)
        val wStacks = weapon?.allEnchantStacks ?: 0
        val aStacks = (hero.accessory1?.allEnchantStacks ?: 0) + (hero.accessory2?.allEnchantStacks ?: 0)
        if (wStacks > 0 || aStacks > 0) {
            dmg += (wStacks / 4).coerceAtMost(28) + (aStacks / 6).coerceAtMost(16)
        }
        // Polarized curse
        if (weapon?.weaponCurse == WeaponCurse.POLARIZED && weapon.cursed) {
            dmg = if (rng.nextBoolean()) (dmg * 1.6f).roundToInt() else 0
        }
        // Status modifiers
        if (hero.buffs.containsKey(BuffType.WEAKNESS)) dmg = (dmg * 0.67f).roundToInt()
        if (mob.buffs.containsKey(BuffType.VULNERABLE)) dmg = (dmg * 1.33f).roundToInt()
        // Evil Eye charging resists 75%
        if (mob.chargingBeam) dmg = (dmg * 0.25f).roundToInt()
        // Monk focus parry
        if (mob.kind == MobKind.MONK && mob.buffs.containsKey(BuffType.FOCUS)) {
            mob.buffs.remove(BuffType.FOCUS)
            return HitResult(false, 0, false, false, "parried")
        }

        // Enemy DR
        val dr = if (mob.kind.dr > 0) rng.nextInt(0, mob.kind.dr + 1) else 0
        dmg = (dmg - dr).coerceAtLeast(0)

        // Slime damage cap (matching Pixel Dungeon)
        if (mob.kind == MobKind.SLIME && dmg > 5) {
            dmg = max(5, (dmg * 0.6f).roundToInt())
        }

        // Broken/dull melee weapon deals heavily reduced damage and loses surprise/crit power
        val brokenWeapon = weaponOverride == null && weapon?.isWeaponBroken() == true
        if (brokenWeapon) {
            dmg = (dmg * 0.35f).roundToInt().coerceAtLeast(1)
        }

        val isCrit = !brokenWeapon && (surprise || (weapon != null && dmg >= weapon.effectiveMax(hero.lvl) * 0.9f))
        val note = when {
            brokenWeapon -> "dull!"
            surprise -> "surprise!"
            else -> ""
        }
        return HitResult(true, dmg, surprise && !brokenWeapon, isCrit, note)
    }

    fun rollMobAttack(mob: MobInstance, hero: HeroState, isMagic: Boolean, rng: Random): HitResult {
        val defSkill = if (isMagic) heroDefenseSkill(hero) * 0.5f else heroDefenseSkill(hero)
        val acu = rng.nextFloat() * mob.kind.atkSkill.toFloat() * (if (mob.buffs.containsKey(BuffType.HEX)) 0.8f else 1f)
        val def = rng.nextFloat() * defSkill
        if (acu < def) return HitResult(false, 0, false, false, "dodged")

        var dmg = rng.nextInt(mob.kind.minDmg, mob.kind.maxDmg + 1)
        if (mob.enraged) dmg = (dmg * 1.45f).roundToInt()
        if (mob.buffs.containsKey(BuffType.WEAKNESS)) dmg = (dmg * 0.67f).roundToInt()
        if (hero.buffs.containsKey(BuffType.VULNERABLE)) dmg = (dmg * 1.33f).roundToInt()

        // Tenacity ring
        if (hero.hasRing(RingKind.TENACITY)) {
            val missing = 1f - (hero.hp.toFloat() / hero.maxHp.toFloat())
            val mult = (1f - missing * 0.15f * hero.ringLevel(RingKind.TENACITY)).coerceAtLeast(0.42f)
            dmg = (dmg * mult).roundToInt()
        }
        // Anti-Magic / Elements ring / God Cross
        if (isMagic) {
            var magicResist = 1f
            if (hero.armor?.armorGlyph == ArmorGlyph.ANTIMAGIC) magicResist *= 0.65f
            if (hero.hasRing(RingKind.ELEMENTS)) magicResist *= 0.72f
            if (hero.hasArtifact(ArtifactKind.GOD_CROSS)) magicResist *= 0.82f
            dmg = (dmg * magicResist).roundToInt()
        } else {
            dmg = (dmg - heroArmorDr(hero, rng)).coerceAtLeast(0)
        }
        return HitResult(true, dmg, false, false)
    }

    fun applyHeroDamage(hero: HeroState, rawDmg: Int, wearArmor: Boolean = true): Int {
        var dmg = rawDmg
        if (dmg <= 0) return 0
        // Armor wear & tear from physical/combat hits
        if (wearArmor) {
            hero.armor?.let { arm ->
                if (arm.durability > 0) {
                    val wear = (rawDmg / 5).coerceIn(1, 5)
                    hero.armor = arm.copy(durability = (arm.durability - wear).coerceAtLeast(0))
                }
            }
        }
        // Viscosity glyph defers 30%
        if (hero.armor?.armorGlyph == ArmorGlyph.VISCOSITY && dmg >= 4) {
            val defer = (dmg * 0.3f).roundToInt()
            dmg -= defer
            hero.deferredDmg += defer
        }
        if (hero.shield > 0) {
            val absorbed = minOf(hero.shield, dmg)
            hero.shield -= absorbed
            dmg -= absorbed
        }
        hero.hp = (hero.hp - dmg).coerceAtLeast(0)
        // God Cross cheats death once with radiant shield!
        if (hero.hp <= 0 && hero.hasArtifact(ArtifactKind.GOD_CROSS) && !hero.godCrossUsed) {
            hero.godCrossUsed = true
            hero.hp = (hero.maxHp * 0.45f).roundToInt().coerceAtLeast(8)
            hero.shield = (hero.maxHp * 0.3f).roundToInt().coerceAtLeast(6)
            hero.buffs[BuffType.BLESSED] = 10
        }
        hero.hitFlash = 1f
        return rawDmg
    }

    /** Wears out the hero's equipped melee weapon on a landed hit. Returns true if it just broke. */
    fun wearHeroWeapon(hero: HeroState, rawDmg: Int): Boolean {
        val weapon = hero.weapon ?: return false
        if (weapon.category != ItemCategory.WEAPON || weapon.durability <= 0) return false
        val wear = (rawDmg / 10).coerceIn(1, 3)
        val nextDur = (weapon.durability - wear).coerceAtLeast(0)
        hero.weapon = weapon.copy(durability = nextDur)
        return nextDur == 0
    }
}
