package com.example.game.engine

import com.example.game.data.GameCatalogs
import com.example.game.data.MikuCatalog
import com.example.game.data.ScytheCatalog
import com.example.game.model.*
import kotlin.math.roundToInt
import kotlin.random.Random

class GameEngine(
    private val rng: Random = Random(System.nanoTime())
) {
    private var logCounter = 0L
    private var fxCounter = 0L
    private var soundHandler: ((Sfx) -> Unit)? = null
    private var badgeHandler: ((String) -> Unit)? = null

    fun bindHandlers(onSfx: (Sfx) -> Unit, onBadge: (String) -> Unit) {
        soundHandler = onSfx
        badgeHandler = onBadge
    }

    private fun makeCallbacks(
        logs: MutableList<LogEntry>,
        floats: MutableList<FloatingText>,
        vfx: MutableList<VisualEffect>,
        onShake: (Float) -> Unit
    ) = EngineCallbacks(
        log = { msg, tone -> logs.add(LogEntry(++logCounter, msg, tone)) },
        floatText = { x, y, txt, col, crit -> floats.add(FloatingText(++fxCounter, x, y, txt, col, isCrit = crit)) },
        spawnVfx = { kind, fx, fy, tx, ty, col, dur -> vfx.add(VisualEffect(++fxCounter, kind, fx, fy, tx, ty, col, duration = dur)) },
        sfx = { soundHandler?.invoke(it) },
        shake = onShake,
        unlockBadge = { badgeHandler?.invoke(it) }
    )

    fun createTitlePreviewLevel(): DungeonLevel {
        val lvl = LevelGenerator.generate(1, emptySet(), emptySet(), Random(42))
        lvl.explored.fill(true)
        PathfindingAndFov.computeFov(lvl, lvl.entrance.x, lvl.entrance.y, 12)
        return lvl
    }

    fun startNewRun(heroClass: HeroClass): GameUiState {
        val weapon = GameCatalogs.starterWeapon(heroClass)
        val armor = GameCatalogs.starterArmor(heroClass)
        val artifact = GameCatalogs.starterArtifact(heroClass)
        val thrown = GameCatalogs.starterThrown(heroClass)
        val waterskin = GameCatalogs.createWaterskin()
        val ration = GameCatalogs.createFood("Food Ration")
        val healPot = GameCatalogs.createPotion(PotionKind.HEALING, identified = true)

        val shopFloors = GameCatalogs.generateShopFloors(rng)

        val hero: HeroState
        val idPotions: Set<PotionKind>
        val idScrolls: Set<ScrollKind>

        if (heroClass == HeroClass.BLOXY) {
            val ballerRing = GameCatalogs.createBallerRing()
            val deadRose = GameCatalogs.createAccessory(ArtifactKind.DEAD_ROSE)
            val godCross = GameCatalogs.createAccessory(ArtifactKind.GOD_CROSS)
            val chalice = GameCatalogs.createAccessory(ArtifactKind.CHALICE_OF_BLOOD)
            val scythe = GameCatalogs.fromWeaponTemplate(
                GameCatalogs.MELEE_WEAPONS.first { it.defId == "unobtainable_scythe" },
                identified = true
            )
            val silentDagger = GameCatalogs.createSilentDagger()
            val redBalls = GameCatalogs.createBallerBalls(10)

            hero = HeroState(
                heroClass = heroClass,
                hp = heroClass.baseHp,
                maxHp = heroClass.baseHp,
                shield = 0,
                str = heroClass.baseStr,
                atkSkill = heroClass.baseAtkSkill,
                defSkill = heroClass.baseDefSkill,
                weapon = weapon, // The Noob Head (90-320 dmg)
                armor = armor,   // Noob Shirt (Revenge)
                accessory1 = ballerRing,
                accessory2 = deadRose
            )
            hero.backpack.add(waterskin)
            hero.backpack.add(redBalls)
            hero.backpack.add(scythe)
            hero.backpack.add(silentDagger)
            hero.backpack.add(godCross)
            hero.backpack.add(chalice)
            hero.backpack.add(GameCatalogs.createMerchantBeacon(rng))
            hero.backpack.add(GameCatalogs.createWand(WandKind.FIREBLAST, level = 2))
            hero.backpack.add(GameCatalogs.createWand(WandKind.DISINTEGRATION, level = 2))

            listOf(FoodKind.RATION, FoodKind.TURKEY, FoodKind.MILITARY_MRE, FoodKind.PIE, FoodKind.BIG_TURKEY).forEach { fk ->
                hero.backpack.add(GameCatalogs.createFoodKind(fk, qty = 7))
            }
            SeedKind.entries.forEach { sk ->
                hero.backpack.add(GameCatalogs.createSeed(sk, qty = 7))
            }

            var healPotId: Long? = null
            PotionKind.entries.forEach { pk ->
                val p = GameCatalogs.createPotion(pk, identified = true, qty = 7)
                if (pk == PotionKind.HEALING) healPotId = p.id
                hero.backpack.add(p)
            }
            var deathScrollId: Long? = null
            ScrollKind.entries.forEach { sk ->
                val s = GameCatalogs.createScroll(sk, identified = true, qty = 6)
                if (sk == ScrollKind.DEATH) deathScrollId = s.id
                hero.backpack.add(s)
            }

            hero.quickslots[0] = redBalls.id
            hero.quickslots[1] = deadRose.id
            hero.quickslots[2] = healPotId
            hero.quickslots[3] = deathScrollId

            idPotions = PotionKind.entries.toSet()
            idScrolls = ScrollKind.entries.toSet()
        } else if (heroClass == HeroClass.MIKU) {
            val mic = MikuCatalog.createMicrophone()
            val cloak = MikuCatalog.createKaitosCloak()
            val headset = MikuCatalog.createHeadset()
            val extraWeapons = MikuCatalog.createExtraWeapons()
            val extraArmors = MikuCatalog.createExtraArmors()
            val exclusivePotions = MikuCatalog.createExclusivePotions(qty = 10)
            val exclusiveSeeds = MikuCatalog.createExclusiveSeeds(qty = 10)
            val all89Scrolls = MikuCatalog.createAll89Scrolls(qty = 5)

            hero = HeroState(
                heroClass = heroClass,
                hp = heroClass.baseHp,
                maxHp = heroClass.baseHp,
                shield = 30,
                str = heroClass.baseStr,
                atkSkill = heroClass.baseAtkSkill,
                defSkill = heroClass.baseDefSkill,
                weapon = mic,
                armor = cloak,
                accessory1 = headset
            )
            hero.backpack.add(waterskin.copy(charges = 20))
            hero.backpack.add(GameCatalogs.createMerchantBeacon(rng))
            hero.backpack.add(GameCatalogs.createWand(WandKind.PRISMATIC_LIGHT, level = 3))
            hero.backpack.add(GameCatalogs.createWand(WandKind.LIGHTNING, level = 3))
            hero.backpack.addAll(extraWeapons)
            hero.backpack.addAll(extraArmors)
            hero.backpack.addAll(exclusivePotions)
            hero.backpack.addAll(exclusiveSeeds)
            hero.backpack.addAll(all89Scrolls)
            listOf(FoodKind.RATION, FoodKind.TURKEY, FoodKind.MILITARY_MRE, FoodKind.PIE, FoodKind.BIG_TURKEY).forEach { fk ->
                hero.backpack.add(GameCatalogs.createFoodKind(fk, qty = 5))
            }

            hero.quickslots[0] = headset.id
            hero.quickslots[1] = exclusivePotions.firstOrNull { it.defId == "miku_pot_mega_xp" }?.id
            hero.quickslots[2] = all89Scrolls.firstOrNull { it.defId == "miku_scroll_mega_upgrade" }?.id
            hero.quickslots[3] = all89Scrolls.firstOrNull { it.defId == "miku_scroll_all_enchant" }?.id

            idPotions = PotionKind.entries.toSet()
            idScrolls = ScrollKind.entries.toSet()
        } else {
            val starterSeed = GameCatalogs.createSeed(SeedKind.SUNGRASS)
            hero = HeroState(
                heroClass = heroClass,
                hp = heroClass.baseHp,
                maxHp = heroClass.baseHp,
                shield = if (heroClass == HeroClass.WARRIOR) 3 else 0,
                str = heroClass.baseStr,
                atkSkill = heroClass.baseAtkSkill,
                defSkill = heroClass.baseDefSkill,
                weapon = weapon,
                armor = armor,
                accessory1 = artifact
            )
            hero.backpack.add(waterskin)
            hero.backpack.add(ration)
            hero.backpack.add(healPot)
            hero.backpack.add(starterSeed)
            hero.backpack.add(GameCatalogs.createMerchantBeacon(rng))
            val starterWandKind = when (heroClass) {
                HeroClass.MAGE -> WandKind.LIGHTNING
                HeroClass.ROGUE -> WandKind.PRISMATIC_LIGHT
                HeroClass.HUNTRESS -> WandKind.REGROWTH
                HeroClass.CLERIC -> WandKind.WARDING
                HeroClass.DUELIST -> WandKind.BLAST_WAVE
                HeroClass.DOOMED -> WandKind.CORROSION
                else -> WandKind.MAGIC_MISSILE
            }
            hero.backpack.add(GameCatalogs.createWand(starterWandKind, level = if (heroClass == HeroClass.MAGE || heroClass == HeroClass.DOOMED) 1 else 0))
            if (heroClass == HeroClass.MAGE) {
                hero.backpack.add(GameCatalogs.createWand(WandKind.FIREBLAST, level = 0))
            }
            if (heroClass == HeroClass.DOOMED) {
                hero.backpack.add(GameCatalogs.createPotion(PotionKind.TOXIC_GAS, qty = 2, identified = true))
                hero.backpack.add(GameCatalogs.createScroll(ScrollKind.UPGRADE, qty = 1, identified = true))
            }
            thrown?.let { hero.backpack.add(it) }

            // Smart default quickslots
            hero.quickslots[0] = artifact?.id ?: if (heroClass == HeroClass.MAGE) weapon.id else thrown?.id
            hero.quickslots[1] = healPot.id
            hero.quickslots[2] = waterskin.id
            hero.quickslots[3] = thrown?.takeIf { artifact != null }?.id ?: starterSeed.id

            idPotions = setOf(PotionKind.HEALING)
            idScrolls = emptySet()
        }

        val level = LevelGenerator.generate(1, idPotions, idScrolls, rng, shopFloors)
        hero.x = level.entrance.x
        hero.y = level.entrance.y
        hero.visualX = hero.x.toFloat()
        hero.visualY = hero.y.toFloat()
        PathfindingAndFov.computeFov(level, hero.x, hero.y, hero.viewDistance())

        val firstShop = shopFloors.minOrNull()
        val logs = mutableListOf(
            LogEntry(++logCounter, "You descend into the Sewers as a ${heroClass.title}.", LogTone.HIGHLIGHT),
            LogEntry(++logCounter, "Auto-holders sort scrolls, potions, seeds & gear. First merchant near Depth ${firstShop ?: 6}.", LogTone.NORMAL)
        )

        return GameUiState(
            screen = ScreenState.PLAYING,
            selectedHeroClass = heroClass,
            hero = hero,
            level = level,
            logs = logs,
            stats = RunStats(maxDepth = 1),
            identifiedPotions = idPotions,
            identifiedScrolls = idScrolls,
            bossOnFloor = level.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 },
            cameraResetToken = 1,
            shopFloors = shopFloors,
            discoveredDefIds = discoverItems(emptySet(), hero)
        )
    }

    fun startCastleRaid(heroClass: HeroClass): GameUiState {
        val level = LevelGenerator.generateCastleRaid(heroClass)
        val idPotions = PotionKind.entries.toSet()
        val idScrolls = ScrollKind.entries.toSet()

        // 7 ultra-powerful weapons (Unobtainable Scythe equipped + 6 in Weapon Bag)
        val wScythe = GameCatalogs.fromWeaponTemplate(
            GameCatalogs.MELEE_WEAPONS.first { it.defId == "unobtainable_scythe" },
            level = 7, identified = true, enchant = WeaponEnchant.VAMPIRIC, curse = null
        )
        val wBlood = GameCatalogs.fromWeaponTemplate(
            GameCatalogs.MELEE_WEAPONS.first { it.defId == "bloodblade" },
            level = 7, identified = true, enchant = WeaponEnchant.GRIM, curse = null
        )
        val wNoobHead = GameCatalogs.createNoobHead().copy(level = 6, weaponEnchant = WeaponEnchant.SHOCKING)
        val wHammer = GameCatalogs.fromWeaponTemplate(
            GameCatalogs.MELEE_WEAPONS.first { it.defId == "war_hammer" },
            level = 8, identified = true, enchant = WeaponEnchant.BLAZING, curse = null
        )
        val wGreatsword = GameCatalogs.fromWeaponTemplate(
            GameCatalogs.MELEE_WEAPONS.first { it.defId == "greatsword" },
            level = 8, identified = true, enchant = WeaponEnchant.PROJECTING, curse = null
        )
        val wGreataxe = GameCatalogs.fromWeaponTemplate(
            GameCatalogs.MELEE_WEAPONS.first { it.defId == "greataxe" },
            level = 8, identified = true, enchant = WeaponEnchant.UNSTABLE, curse = null
        )
        val wSilent = GameCatalogs.createSilentDagger().copy(level = 7, weaponEnchant = WeaponEnchant.LUCKY)

        // ALL armors in the game (all 16 from catalog + Noob Shirt)
        val allArmors = GameCatalogs.ARMORS.mapIndexed { idx, tmpl ->
            ItemInstance(
                id = GameCatalogs.newId(),
                defId = tmpl.defId,
                name = tmpl.name,
                category = ItemCategory.ARMOR,
                tier = tmpl.tier,
                level = (4 + idx % 5).coerceAtMost(8),
                identified = true,
                curseKnown = true,
                armorGlyph = ArmorGlyph.entries[idx % ArmorGlyph.entries.size],
                price = 60 * tmpl.tier,
                desc = tmpl.desc
            )
        }
        val equippedArmor = allArmors.last() // Void Mantle +8
        val bagArmors = allArmors.dropLast(1) + GameCatalogs.createNoobShirt().copy(level = 6)

        val eyeOfYragre = GameCatalogs.createEyeOfYragre()
        val forbiddenCthulu = GameCatalogs.createForbiddenCthulu()
        val balls = GameCatalogs.createBallerBalls(30)
        val waterskin = GameCatalogs.createWaterskin().copy(charges = 20)

        // ALL 15 potions, each with random quantity strictly > 30 (31..60)
        val allPotions = PotionKind.entries.map { kind ->
            GameCatalogs.createPotion(kind, identified = true, qty = rng.nextInt(31, 61))
        }
        val healingPot = allPotions.first { it.potionKind == PotionKind.HEALING }

        val hero = HeroState(
            heroClass = heroClass,
            x = level.entrance.x,
            y = level.entrance.y,
            visualX = level.entrance.x.toFloat(),
            visualY = level.entrance.y.toFloat(),
            hp = 450,
            maxHp = 450,
            shield = 80,
            str = 22,
            lvl = 20,
            atkSkill = 34,
            defSkill = 26,
            gold = 5000,
            weapon = wScythe,
            armor = equippedArmor,
            accessory1 = eyeOfYragre,
            accessory2 = forbiddenCthulu
        )
        hero.buffs[BuffType.MIND_VISION] = 99
        hero.backpack.add(waterskin)
        hero.backpack.add(balls)
        hero.backpack.addAll(listOf(wBlood, wNoobHead, wHammer, wGreatsword, wGreataxe, wSilent))
        hero.backpack.addAll(bagArmors)
        hero.backpack.addAll(allPotions)
        hero.backpack.add(GameCatalogs.createFoodKind(FoodKind.BIG_TURKEY, 5))

        hero.quickslots[0] = eyeOfYragre.id
        hero.quickslots[1] = forbiddenCthulu.id
        hero.quickslots[2] = balls.id
        hero.quickslots[3] = healingPot.id

        PathfindingAndFov.computeFov(level, hero.x, hero.y, hero.viewDistance() + 6)

        val logs = mutableListOf(
            LogEntry(++logCounter, "You step beyond the gate into the Grand Castle.", LogTone.HIGHLIGHT),
            LogEntry(++logCounter, "Defeat Big Baller & Big Noob (7000 HP each)! Your allies rally beside you!", LogTone.WARNING)
        )

        return GameUiState(
            screen = ScreenState.PLAYING,
            selectedHeroClass = heroClass,
            hero = hero,
            level = level,
            logs = logs,
            stats = RunStats(maxDepth = 99),
            identifiedPotions = idPotions,
            identifiedScrolls = idScrolls,
            bossOnFloor = level.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 },
            cameraResetToken = 1,
            shopFloors = emptySet(),
            discoveredDefIds = discoverItems(emptySet(), hero)
        )
    }

    fun stepTowardOrAct(state: GameUiState, targetX: Int, targetY: Int): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        if (state.screen != ScreenState.PLAYING || !level.inBounds(targetX, targetY)) return state

        val logs = state.logs.toMutableList()
        val floats = state.floatingTexts.toMutableList()
        val vfx = state.vfx.toMutableList()
        var shake = 0f
        val cb = makeCallbacks(logs, floats, vfx) { shake = maxOf(shake, it) }

        // Aiming ranged item / spell / staff / spirit bow!
        state.aimingItem?.let { aimItem ->
            return fireRangedItem(state, aimItem, GridPos(targetX, targetY), logs, floats, vfx, cb)
        }

        // Tapping self -> wait or interact with tile under feet
        if (targetX == hero.x && targetY == hero.y) {
            val pos = GridPos(hero.x, hero.y)
            val heap = level.heaps[pos]
            if (heap != null) {
                pickupHeap(hero, level, pos, state, cb)
                return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = true, cb = cb)
            }
            if (level.tileAt(hero.x, hero.y) == Tile.EXIT) {
                return tryDescend(state, hero, level, logs, floats, vfx, cb)
            }
            if (level.tileAt(hero.x, hero.y) == Tile.ENTRANCE && level.depth > 1) {
                return tryAscend(state, hero, level, logs, floats, vfx, cb)
            }
            if (level.tileAt(hero.x, hero.y) == Tile.ALCHEMY) {
                return state.copy(activeModal = ActiveModal.ALCHEMY, renderTick = state.renderTick + 1)
            }
            if (level.shopPos == pos) {
                return openShop(state, level.depth, isTravelling = false)
            }
            if (level.travellingMerchantPos == pos) {
                return openShop(state, level.depth, isTravelling = true)
            }
            return waitTurn(state)
        }

        // Tapping adjacent tile directly or shop / travelling merchant NPC
        val clickedPos = GridPos(targetX, targetY)
        if (level.shopPos == clickedPos && GridPos(hero.x, hero.y).chebyshev(clickedPos) <= 2) {
            return openShop(state, level.depth, isTravelling = false)
        }
        if (level.travellingMerchantPos == clickedPos && GridPos(hero.x, hero.y).chebyshev(clickedPos) <= 2) {
            return openShop(state, level.depth, isTravelling = true)
        }

        // Check melee attack (including reach weapons like Spear/Whip/Projecting!)
        val targetMob = level.mobAt(targetX, targetY)
        val weaponReach = (hero.weapon?.reach ?: 1) + if (hero.weapon?.weaponEnchant == WeaponEnchant.PROJECTING) 1 else 0
        if (targetMob != null && !targetMob.allied && GridPos(hero.x, hero.y).chebyshev(clickedPos) <= weaponReach &&
            PathfindingAndFov.hasLineOfSight(level, hero.x, hero.y, targetX, targetY)
        ) {
            performHeroAttack(hero, targetMob, level, state.stats, cb)
            return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = true, cb = cb)
        }

        // Check pathfinding to move one step toward destination (fall back to ignoring mobs if a corridor is blocked)
        val path = PathfindingAndFov.findPath(level, GridPos(hero.x, hero.y), clickedPos, allowGoalMob = true, avoidTraps = true)
            .ifEmpty {
                PathfindingAndFov.findPath(level, GridPos(hero.x, hero.y), clickedPos, allowGoalMob = true, avoidTraps = false)
            }
        if (path.isEmpty()) {
            val mobStep = PathfindingAndFov.nextStepToward(level, GridPos(hero.x, hero.y), clickedPos, ignoreMobs = true)
            if (mobStep != null) {
                return moveHeroOneStep(state, mobStep, logs, floats, vfx, shake, cb)
            }
            cb.log("Can't reach that spot.", LogTone.NORMAL)
            return state.copy(logs = logs.takeLast(40), renderTick = state.renderTick + 1)
        }
        val next = path.first()
        return moveHeroOneStep(state, next, logs, floats, vfx, shake, cb)
    }

    fun computeWalkPath(state: GameUiState, targetX: Int, targetY: Int): List<GridPos> {
        val hero = state.hero ?: return emptyList()
        val level = state.level ?: return emptyList()
        if (state.screen != ScreenState.PLAYING || !level.inBounds(targetX, targetY)) return emptyList()
        val clickedPos = GridPos(targetX, targetY)
        if (targetX == hero.x && targetY == hero.y) return emptyList()
        if (!level.explored[level.idx(targetX, targetY)]) return emptyList()

        val targetMob = level.mobAt(targetX, targetY)
        val weaponReach = (hero.weapon?.reach ?: 1) + if (hero.weapon?.weaponEnchant == WeaponEnchant.PROJECTING) 1 else 0
        if (targetMob != null && !targetMob.allied && GridPos(hero.x, hero.y).chebyshev(clickedPos) <= weaponReach &&
            PathfindingAndFov.hasLineOfSight(level, hero.x, hero.y, targetX, targetY)
        ) {
            return emptyList()
        }
        val path = PathfindingAndFov.findPath(level, GridPos(hero.x, hero.y), clickedPos, allowGoalMob = true, avoidTraps = true)
            .ifEmpty {
                PathfindingAndFov.findPath(level, GridPos(hero.x, hero.y), clickedPos, allowGoalMob = true, avoidTraps = false)
            }
        return path
    }

    fun examineTile(state: GameUiState, tx: Int, ty: Int): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        if (!level.inBounds(tx, ty)) return state.copy(examining = false)
        val pos = GridPos(tx, ty)
        val idx = level.idx(tx, ty)
        val explored = level.explored[idx]
        val visible = level.visible[idx] || hero.buffs.containsKey(BuffType.MIND_VISION)
        val mob = if (visible) level.mobAt(tx, ty) else null
        val heap = if (explored) level.heaps[pos] else null
        val rawTile = level.tileAt(tx, ty)
        val shownTile = when {
            !explored -> Tile.EMPTY
            rawTile == Tile.SECRET_DOOR -> Tile.WALL
            rawTile == Tile.TRAP_HIDDEN -> Tile.FLOOR
            else -> rawTile
        }
        val trap = if (explored && rawTile == Tile.TRAP_VISIBLE) level.traps[pos] else null
        val target = ExamineTarget(
            pos = pos,
            tile = shownTile,
            mob = mob,
            heap = heap,
            trap = trap,
            isShop = explored && level.shopPos == pos,
            isTravellingMerchant = explored && level.travellingMerchantPos == pos,
            isHero = tx == hero.x && ty == hero.y,
            explored = explored,
            visible = visible
        )
        soundHandler?.invoke(Sfx.CLICK)
        return state.copy(
            examining = false,
            examineTarget = target,
            activeModal = ActiveModal.TILE_EXAMINE,
            renderTick = state.renderTick + 1
        )
    }

    fun identifyItemWithScroll(state: GameUiState, target: ItemInstance): GameUiState {
        val hero = state.hero ?: return state
        val scroll = hero.backpack.firstOrNull { it.scrollKind == ScrollKind.IDENTIFY } ?: return state
        val logs = state.logs.toMutableList()
        val floats = state.floatingTexts.toMutableList()
        val vfx = state.vfx.toMutableList()
        val cb = makeCallbacks(logs, floats, vfx) {}

        consumeBackpackItem(hero, scroll)
        markAllIdentified(hero, scroll = ScrollKind.IDENTIFY)
        state.stats.itemsUsed++
        cb.sfx(Sfx.READ)

        var idPots = state.identifiedPotions
        var idScrs = state.identifiedScrolls
        if (target.potionKind != null) {
            idPots = idPots + target.potionKind
            markAllIdentified(hero, potion = target.potionKind)
        }
        if (target.scrollKind != null) {
            idScrs = idScrs + target.scrollKind
            markAllIdentified(hero, scroll = target.scrollKind)
        }
        val updated = target.copy(identified = true, curseKnown = true)
        replaceItemInHero(hero, updated)
        cb.log("Identified: ${updated.displayName()}.", LogTone.POSITIVE)

        val next = state.copy(
            hero = hero,
            identifiedPotions = idPots,
            identifiedScrolls = idScrs + ScrollKind.IDENTIFY,
            inspectedItem = updated,
            discoveredDefIds = discoverItems(state.discoveredDefIds + updated.defId, hero),
            logs = logs.takeLast(40),
            renderTick = state.renderTick + 1
        )
        return finalizeTurn(next, hero, state.level ?: return next, logs, floats, vfx, 0f, advanceWorld = true, cb = cb)
            .copy(activeModal = ActiveModal.ITEM_INSPECT, inspectedItem = updated)
    }

    fun stepDirection(state: GameUiState, dx: Int, dy: Int): GameUiState {
        val hero = state.hero ?: return state
        return stepTowardOrAct(state, hero.x + dx, hero.y + dy)
    }

    private fun moveHeroOneStep(
        state: GameUiState,
        next: GridPos,
        logs: MutableList<LogEntry>,
        floats: MutableList<FloatingText>,
        vfx: MutableList<VisualEffect>,
        initialShake: Float,
        cb: EngineCallbacks
    ): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        var shake = initialShake

        if (next.x < hero.x) hero.facingLeft = true else if (next.x > hero.x) hero.facingLeft = false

        val mob = level.mobAt(next.x, next.y)
        if (mob != null && !mob.allied) {
            performHeroAttack(hero, mob, level, state.stats, cb)
            return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = true, cb = cb)
        }

        val tile = level.tileAt(next.x, next.y)
        if (tile == Tile.LOCKED_DOOR) {
            if (hero.keysIron > 0) {
                hero.keysIron--
                level.setTile(next.x, next.y, Tile.OPEN_DOOR)
                cb.sfx(Sfx.DOOR)
                cb.log("You unlock the door with an Iron Key.", LogTone.POSITIVE)
                return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = true, cb = cb)
            } else {
                cb.log("This door is locked. Find an Iron Key on this floor.", LogTone.WARNING)
                return state.copy(logs = logs.takeLast(40), renderTick = state.renderTick + 1)
            }
        }
        if (!tile.passable) return state

        hero.x = next.x
        hero.y = next.y
        cb.sfx(Sfx.STEP)

        // Doors open
        if (tile == Tile.DOOR) {
            level.setTile(next.x, next.y, Tile.OPEN_DOOR)
            cb.sfx(Sfx.DOOR)
        }
        // High grass tramples for dewdrops / seeds!
        if (tile == Tile.HIGH_GRASS) {
            level.setTile(next.x, next.y, Tile.GRASS)
            if (hero.armor?.armorGlyph == ArmorGlyph.CAMOUFLAGE) {
                hero.buffs[BuffType.INVISIBLE] = 3
                cb.log("Your armor melts into the foliage.", LogTone.POSITIVE)
            }
            if (rng.nextFloat() < 0.35f) {
                val skin = hero.backpack.firstOrNull { it.category == ItemCategory.WATERSKIN }
                if (skin != null && skin.charges < skin.maxCharges) {
                    val idx = hero.backpack.indexOf(skin)
                    hero.backpack[idx] = skin.copy(charges = skin.charges + 1)
                    cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+1 DEW", 0xFF5CE1E6, false)
                    cb.sfx(Sfx.ITEM)
                }
            }
        }
        // Water extinguishes burning & clears ooze!
        if (tile == Tile.WATER) {
            if (hero.buffs.remove(BuffType.BURNING) != null) cb.log("The water douses the flames!", LogTone.POSITIVE)
            if (hero.buffs.remove(BuffType.OOZE) != null) cb.log("You wash off the corrosive ooze.", LogTone.POSITIVE)
        }
        // Traps!
        val trap = level.traps[next]
        if (trap != null && !hero.buffs.containsKey(BuffType.LEVITATION) &&
            (tile == Tile.TRAP_HIDDEN || tile == Tile.TRAP_VISIBLE)
        ) {
            MobAiAndEffects.triggerTrap(trap, next, hero, level, cb, rng)
            shake = maxOf(shake, 0.6f)
        }
        // Auto pickup gold & keys & open unlocked chests on step
        val heap = level.heaps[next]
        if (heap != null) {
            pickupHeap(hero, level, next, state, cb)
        }
        // Auto prompt on stairs
        if (tile == Tile.EXIT) {
            cb.log("Stairs descend deeper. Tap again or use the stairs button to descend.", LogTone.HIGHLIGHT)
        } else if (tile == Tile.ENTRANCE && level.depth > 1) {
            cb.log("Stairs ascend to Depth ${level.depth - 1}. Tap again or use the stairs button to climb up.", LogTone.HIGHLIGHT)
        }
        if (tile == Tile.ALCHEMY) {
            return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = true, cb = cb)
                .copy(activeModal = ActiveModal.ALCHEMY)
        }
        if (level.shopPos == next) {
            return openShop(finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = false, cb = cb), level.depth, isTravelling = false)
        }
        if (level.travellingMerchantPos == next) {
            return openShop(finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = false, cb = cb), level.depth, isTravelling = true)
        }

        // Haste skips enemy turn every other step!
        val advance = !(hero.buffs.containsKey(BuffType.HASTE) && state.stats.turns % 2 == 0)
        return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = advance, cb = cb)
    }

    fun waitTurn(state: GameUiState): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        val logs = state.logs.toMutableList()
        val floats = state.floatingTexts.toMutableList()
        val vfx = state.vfx.toMutableList()
        var shake = 0f
        val cb = makeCallbacks(logs, floats, vfx) { shake = maxOf(shake, it) }
        // Natural passive rest heal if no enemies nearby
        val enemyNear = level.mobs.any { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 5 }
        if (!enemyNear && hero.hp < hero.maxHp && !hero.buffs.containsKey(BuffType.STARVING)) {
            hero.hp = (hero.hp + 1).coerceAtMost(hero.maxHp)
        }
        return finalizeTurn(state, hero, level, logs, floats, vfx, shake, advanceWorld = true, cb = cb)
    }

    fun searchAround(state: GameUiState): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        val logs = state.logs.toMutableList()
        val floats = state.floatingTexts.toMutableList()
        val vfx = state.vfx.toMutableList()
        val cb = makeCallbacks(logs, floats, vfx) {}

        var found = 0
        for (dy in -2..2) for (dx in -2..2) {
            val tx = hero.x + dx; val ty = hero.y + dy
            if (!level.inBounds(tx, ty)) continue
            when (level.tileAt(tx, ty)) {
                Tile.SECRET_DOOR -> {
                    level.setTile(tx, ty, Tile.DOOR)
                    found++
                    cb.spawnVfx(VfxKind.SPARK, tx.toFloat(), ty.toFloat(), tx.toFloat(), ty.toFloat(), 0xFFFFD54F, 0.35f)
                }
                Tile.TRAP_HIDDEN -> {
                    level.setTile(tx, ty, Tile.TRAP_VISIBLE)
                    found++
                    cb.spawnVfx(VfxKind.SPARK, tx.toFloat(), ty.toFloat(), tx.toFloat(), ty.toFloat(), 0xFFFF914D, 0.35f)
                }
                else -> {}
            }
        }
        cb.spawnVfx(VfxKind.SPARK, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFF5CE1E6, 0.3f)
        if (found > 0) {
            state.stats.secretsFound += found
            cb.sfx(Sfx.SECRET)
            cb.log("You discovered $found hidden ${if (found == 1) "secret" else "secrets"}!", LogTone.POSITIVE)
        } else {
            cb.log("You search the shadows, finding nothing unusual.", LogTone.NORMAL)
        }
        return finalizeTurn(state, hero, level, logs, floats, vfx, 0f, advanceWorld = true, cb = cb)
    }

    private fun performHeroAttack(
        hero: HeroState,
        mob: MobInstance,
        level: DungeonLevel,
        stats: RunStats,
        cb: EngineCallbacks
    ) {
        if (mob.x < hero.x) hero.facingLeft = true else if (mob.x > hero.x) hero.facingLeft = false
        hero.buffs.remove(BuffType.INVISIBLE) // breaks invisibility
        val dx = (mob.x - hero.x).toFloat()
        val dy = (mob.y - hero.y).toFloat()
        val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        hero.lungeX = (dx / dist) * 0.42f
        hero.lungeY = (dy / dist) * 0.42f
        hero.lungeAge = 1f

        val attacks = if ((hero.weapon?.delayMod ?: 1f) <= 0.5f) 2 else 1
        val equippedScythe = hero.weapon?.takeIf { ScytheCatalog.isScythe(it.defId) }
        repeat(attacks) {
            if (mob.hp <= 0) return
            val res = CombatAndItems.rollHeroAttack(hero, mob, null, rng, level)
            if (equippedScythe != null) {
                cb.spawnVfx(
                    VfxKind.SCYTHE_SWING,
                    hero.x.toFloat(), hero.y.toFloat(),
                    mob.x.toFloat(), mob.y.toFloat(),
                    ScytheCatalog.swingColorFor(equippedScythe.defId),
                    0.30f
                )
            } else {
                cb.spawnVfx(VfxKind.SLASH, hero.x.toFloat(), hero.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), if (res.isCrit) 0xFFFFD75E else 0xFFF2F5FA, 0.18f)
            }
            if (!res.hit) {
                cb.sfx(Sfx.MISS)
                cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.25f, res.note.uppercase(), 0xFF9EA6BA, false)
                cb.log("Your attack ${res.note} ${mob.kind.displayName}.", LogTone.NORMAL)
                return@repeat
            }
            mob.hp -= res.damage
            mob.hitFlash = 1f
            mob.sleeping = false
            mob.alerted = true
            stats.damageDealt += res.damage

            cb.sfx(if (res.isCrit) Sfx.CRIT else Sfx.HIT)
            val txt = if (res.isSurprise) "${res.damage}!" else "${res.damage}"
            val col = if (res.isSurprise) 0xFFFFD75E else if (res.isCrit) 0xFFFF914D else 0xFFFFFFFF
            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.28f, txt, col, res.isCrit)
            cb.log(
                if (res.isSurprise) "Surprise hit! You deal ${res.damage} to ${mob.kind.displayName}."
                else "You hit ${mob.kind.displayName} for ${res.damage}.",
                if (res.isSurprise) LogTone.HIGHLIGHT else LogTone.NORMAL
            )
            if (CombatAndItems.wearHeroWeapon(hero, res.damage)) {
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.55f, "WEAPON BROKEN!", 0xFFFF5252, true)
                cb.log("Your ${hero.weapon?.name ?: "weapon"} broke! Repair it with a Repair Tool from a merchant.", LogTone.WARNING)
            }

            // Weapon enchantment proc (All-Enchant 99+ triggers EVERY enchantment!)
            val activeWeapon = hero.weapon
            if ((activeWeapon?.allEnchantStacks ?: 0) > 0) {
                WeaponEnchant.entries.forEach {
                    MobAiAndEffects.triggerWeaponEnchant(it, hero, mob, level, res.damage, cb, rng)
                }
            } else {
                activeWeapon?.weaponEnchant?.let {
                    MobAiAndEffects.triggerWeaponEnchant(it, hero, mob, level, res.damage, cb, rng)
                }
            }
            // Unique Scythe Effects (all 12 scythes have balanced, distinct combat effects — no 200+ spikes!)
            if (equippedScythe != null) {
                when (equippedScythe.defId) {
                    ScytheCatalog.ID_HARVEST -> {
                        if (rng.nextFloat() < 0.25f) {
                            mob.buffs[BuffType.BLEEDING] = (mob.buffs[BuffType.BLEEDING] ?: 0) + 3
                            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.55f, "REAP", 0xFFECEFF1, false)
                        }
                    }
                    ScytheCatalog.ID_CRIMSON -> {
                        val steal = (res.damage * 0.22f).toInt().coerceIn(2, 10)
                        hero.hp = (hero.hp + steal).coerceAtMost(hero.maxHp)
                        mob.buffs[BuffType.BLEEDING] = (mob.buffs[BuffType.BLEEDING] ?: 0) + 4
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.5f, "+$steal", 0xFFFF5252, false)
                    }
                    ScytheCatalog.ID_FROST -> {
                        val frostBonus = (2 + equippedScythe.level.coerceAtMost(4))
                        mob.hp -= frostBonus
                        mob.buffs[BuffType.CHILL] = (mob.buffs[BuffType.CHILL] ?: 0) + 5
                        if (rng.nextFloat() < 0.25f) {
                            mob.buffs[BuffType.FROZEN] = 3
                            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.55f, "FROZEN!", 0xFF80D8FF, true)
                        } else {
                            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.55f, "CHILL +$frostBonus", 0xFF26C6DA, false)
                        }
                    }
                    ScytheCatalog.ID_TEMPEST -> {
                        val waterMult = if (level.tileAt(mob.x, mob.y) == Tile.WATER) 1.35f else 1f
                        val arcDmg = ((res.damage * 0.28f + 2) * waterMult).toInt().coerceAtMost(18)
                        level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id && GridPos(it.x, it.y).chebyshev(GridPos(mob.x, mob.y)) <= 2 }
                            .take(2).forEach { nearby ->
                                nearby.hp -= arcDmg; nearby.hitFlash = 1f; nearby.alerted = true
                                cb.spawnVfx(VfxKind.BEAM, mob.x.toFloat(), mob.y.toFloat(), nearby.x.toFloat(), nearby.y.toFloat(), 0xFF00E5FF, 0.22f)
                                cb.floatText(nearby.x.toFloat(), nearby.y.toFloat() - 0.4f, "ZAP $arcDmg", 0xFF80D8FF, false)
                                if (nearby.hp <= 0) handleMobDeath(hero, nearby, level, stats, cb)
                            }
                    }
                    ScytheCatalog.ID_ASHEN -> {
                        val cleave = (res.damage * 0.30f).toInt().coerceIn(2, 16)
                        level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 2 }
                            .take(2).forEach { nearby ->
                                nearby.hp -= cleave; nearby.hitFlash = 1f; nearby.alerted = true
                                cb.floatText(nearby.x.toFloat(), nearby.y.toFloat() - 0.4f, "CLEAVE $cleave", 0xFFB0BEC5, false)
                                if (nearby.hp <= 0) handleMobDeath(hero, nearby, level, stats, cb)
                            }
                    }
                    ScytheCatalog.ID_ULAST -> {
                        val voidBonus = (res.damage * 0.20f + 3).toInt().coerceAtMost(14)
                        mob.hp -= voidBonus
                        mob.buffs[BuffType.HEX] = 6
                        mob.buffs[BuffType.BLEEDING] = (mob.buffs[BuffType.BLEEDING] ?: 0) + 4
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.6f, "VOID +$voidBonus", 0xFFEA00FF, true)
                        val cleave = (res.damage * 0.28f).toInt().coerceIn(3, 16)
                        level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 2 }
                            .forEach { nearby ->
                                nearby.hp -= cleave; nearby.hitFlash = 1f; nearby.alerted = true
                                nearby.buffs[BuffType.HEX] = 4
                                cb.floatText(nearby.x.toFloat(), nearby.y.toFloat() - 0.4f, "REND $cleave", 0xFFEA00FF, false)
                                if (nearby.hp <= 0) handleMobDeath(hero, nearby, level, stats, cb)
                            }
                    }
                    ScytheCatalog.ID_VIOLET -> {
                        val overload = (res.damage * 0.25f + 4).toInt().coerceAtMost(18)
                        mob.hp -= overload
                        mob.buffs[BuffType.PARALYZED] = 2
                        mob.buffs[BuffType.VULNERABLE] = 4
                        cb.shake(0.45f)
                        cb.spawnVfx(VfxKind.BLAST, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFFB347FF, 0.28f)
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.62f, "OVERLOAD +$overload", 0xFFE040FB, true)
                        val arcDmg = (res.damage * 0.28f + 3).toInt().coerceAtMost(18)
                        level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 3 }
                            .forEach { nearby ->
                                nearby.hp -= arcDmg; nearby.hitFlash = 1f; nearby.alerted = true
                                nearby.buffs[BuffType.PARALYZED] = 2
                                cb.spawnVfx(VfxKind.BEAM, mob.x.toFloat(), mob.y.toFloat(), nearby.x.toFloat(), nearby.y.toFloat(), 0xFFB347FF, 0.25f)
                                cb.floatText(nearby.x.toFloat(), nearby.y.toFloat() - 0.4f, "STORM $arcDmg", 0xFFE040FB, false)
                                if (nearby.hp <= 0) handleMobDeath(hero, nearby, level, stats, cb)
                            }
                    }
                    ScytheCatalog.ID_SOLARIS -> {
                        val flare = (res.damage * 0.18f + 3).toInt().coerceAtMost(12)
                        mob.hp -= flare
                        mob.buffs[BuffType.BURNING] = (mob.buffs[BuffType.BURNING] ?: 0) + 5
                        cb.spawnVfx(VfxKind.BLAST, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFFFFB300, 0.24f)
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.58f, "SOLAR +$flare", 0xFFFFD54F, true)
                        if (res.isCrit || mob.hp <= 0) hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 2)
                        val splash = (res.damage * 0.22f + 2).toInt().coerceAtMost(12)
                        level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id && GridPos(it.x, it.y).chebyshev(GridPos(mob.x, mob.y)) <= 1 }
                            .forEach { nearby ->
                                nearby.hp -= splash; nearby.hitFlash = 1f; nearby.alerted = true
                                nearby.buffs[BuffType.BURNING] = (nearby.buffs[BuffType.BURNING] ?: 0) + 3
                                cb.floatText(nearby.x.toFloat(), nearby.y.toFloat() - 0.4f, "BURN $splash", 0xFFFF9100, false)
                                if (nearby.hp <= 0) handleMobDeath(hero, nearby, level, stats, cb)
                            }
                    }
                    ScytheCatalog.ID_VENOM -> {
                        mob.buffs[BuffType.POISON] = (mob.buffs[BuffType.POISON] ?: 0) + 6
                        mob.buffs[BuffType.OOZE] = (mob.buffs[BuffType.OOZE] ?: 0) + 4
                        mob.buffs[BuffType.VULNERABLE] = maxOf(mob.buffs[BuffType.VULNERABLE] ?: 0, 3)
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.58f, "BLIGHT!", 0xFF76FF03, false)
                    }
                    ScytheCatalog.ID_SERAPHIM -> {
                        val isDark = mob.kind in setOf(
                            MobKind.SKELETON, MobKind.NECROMANCER, MobKind.GHOUL, MobKind.WARLOCK,
                            MobKind.BAT, MobKind.SUCCUBUS, MobKind.EVIL_EYE, MobKind.SCORPIO,
                            MobKind.RIPPER, MobKind.DWARF_KING, MobKind.YOG
                        )
                        val smite = if (isDark) (res.damage * 0.25f + 4).toInt().coerceAtMost(16) else (2 + equippedScythe.level.coerceAtMost(4))
                        mob.hp -= smite
                        hero.hp = (hero.hp + 3).coerceAtMost(hero.maxHp)
                        hero.buffs.remove(BuffType.HEX)
                        hero.buffs.remove(BuffType.WEAKNESS)
                        cb.spawnVfx(VfxKind.HEAL, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFF81D4FA, 0.25f)
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.58f, if (isDark) "SMITE +$smite" else "LIGHT +$smite", 0xFF81D4FA, isDark)
                    }
                    ScytheCatalog.ID_BLOODMOON -> {
                        val steal = (res.damage * 0.25f).toInt().coerceIn(2, 12)
                        hero.hp = (hero.hp + steal).coerceAtMost(hero.maxHp)
                        mob.buffs[BuffType.BLEEDING] = (mob.buffs[BuffType.BLEEDING] ?: 0) + 5
                        mob.buffs[BuffType.TERROR] = maxOf(mob.buffs[BuffType.TERROR] ?: 0, 3)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.55f, "+$steal", 0xFFFF1744, true)
                        val cleave = (res.damage * 0.28f).toInt().coerceIn(3, 16)
                        level.mobs.filter { it.hp > 0 && !it.allied && it.id != mob.id && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 2 }
                            .take(3).forEach { nearby ->
                                nearby.hp -= cleave; nearby.hitFlash = 1f; nearby.alerted = true
                                nearby.buffs[BuffType.BLEEDING] = (nearby.buffs[BuffType.BLEEDING] ?: 0) + 3
                                cb.floatText(nearby.x.toFloat(), nearby.y.toFloat() - 0.4f, "REAP $cleave", 0xFFFF5252, false)
                                if (nearby.hp <= 0) handleMobDeath(hero, nearby, level, stats, cb)
                            }
                    }
                    ScytheCatalog.ID_CHRONO -> {
                        val echo = (res.damage * 0.20f + 3).toInt().coerceAtMost(14)
                        mob.hp -= echo
                        mob.buffs[BuffType.CHILL] = (mob.buffs[BuffType.CHILL] ?: 0) + 5
                        if (rng.nextFloat() < 0.25f) {
                            mob.buffs[BuffType.PARALYZED] = maxOf(mob.buffs[BuffType.PARALYZED] ?: 0, 2)
                            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.6f, "TIME STOP!", 0xFF40C4FF, true)
                        } else {
                            cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.58f, "ECHO +$echo", 0xFF80D8FF, false)
                        }
                        hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 2)
                        cb.spawnVfx(VfxKind.SPARK, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFF40C4FF, 0.25f)
                    }
                }
            }
            // Swarm splits on non-lethal hit
            if (mob.kind == MobKind.SWARM && mob.hp > 6 && level.mobs.count { it.kind == MobKind.SWARM && it.hp > 0 } < 5) {
                val adj = PathfindingAndFov.DIRS_8.firstOrNull {
                    val sx = mob.x + it.x; val sy = mob.y + it.y
                    level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
                }
                if (adj != null) {
                    val half = mob.hp / 2
                    mob.hp = half
                    level.mobs.add(MobInstance(GameCatalogs.newId(), MobKind.SWARM, mob.x + adj.x, mob.y + adj.y, half, half, sleeping = false, alerted = true))
                    cb.log("The swarm splits in two!", LogTone.WARNING)
                }
            }
            // Brute enrages instead of dying immediately
            if (mob.kind == MobKind.BRUTE && mob.hp <= 0 && !mob.enraged) {
                mob.hp = 12
                mob.enraged = true
                cb.log("The Gnoll Brute enters a berserk fury!", LogTone.NEGATIVE)
            }
            if (mob.hp <= 0) {
                if (hero.weapon?.defId == ScytheCatalog.ID_HARVEST) {
                    hero.hp = (hero.hp + 4).coerceAtMost(hero.maxHp)
                    cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.5f, "+4 HP", 0xFF66BB6A, false)
                }
                handleMobDeath(hero, mob, level, stats, cb)
            }
        }
    }

    private fun handleMobDeath(
        hero: HeroState,
        mob: MobInstance,
        level: DungeonLevel,
        stats: RunStats,
        cb: EngineCallbacks
    ) {
        stats.kills++
        cb.unlockBadge("first_blood")
        cb.log("${mob.kind.displayName} is defeated!", LogTone.POSITIVE)

        // Ghoul revives if partner still alive
        if (mob.kind == MobKind.GHOUL && mob.partnerId != null) {
            val partner = level.mobs.firstOrNull { it.id == mob.partnerId && it.hp > 0 }
            if (partner != null) {
                mob.hp = 18
                cb.log("The Ghoul rises again beside its fallen kin!", LogTone.WARNING)
                return
            }
        }
        // Skeleton bone explosion
        if (mob.kind == MobKind.SKELETON && GridPos(mob.x, mob.y).adjacent(GridPos(hero.x, hero.y))) {
            val boneDmg = (rng.nextInt(4, 11) - CombatAndItems.heroArmorDr(hero, rng)).coerceAtLeast(1)
            CombatAndItems.applyHeroDamage(hero, boneDmg)
            cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "-$boneDmg", 0xFFD9CEBA, false)
            cb.log("Exploding bones strike you for $boneDmg!", LogTone.WARNING)
        }

        // XP gain & level up
        if (hero.lvl <= mob.kind.maxLvl + 2) {
            hero.exp += mob.kind.exp
            while (hero.exp >= hero.maxExp() && hero.lvl < 30) {
                hero.exp -= hero.maxExp()
                hero.lvl++
                hero.maxHp += 5
                hero.hp = (hero.hp + 5).coerceAtMost(hero.maxHp)
                hero.atkSkill++
                hero.defSkill++
                hero.talentPoints++
                cb.sfx(Sfx.LEVEL_UP)
                cb.spawnVfx(VfxKind.LEVEL_UP, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFFD54F, 0.5f)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.5f, "LVL ${hero.lvl}!", 0xFFFFD54F, true)
                cb.log("Welcome to level ${hero.lvl}! +5 Max HP, +1 ATK, +1 DEF.", LogTone.HIGHLIGHT)
                if (hero.lvl >= 10) cb.unlockBadge("veteran")
            }
        }

        // Drops
        val pos = GridPos(mob.x, mob.y)
        val luckBoost = if (hero.weapon?.weaponEnchant == WeaponEnchant.LUCKY) 0.25f else 0f
        mob.stolenItem?.let { drop ->
            level.heaps[pos] = Heap(pos, listOf(drop))
        }
        if (mob.kind.isBoss) {
            // Prevent skipping Castle Fusion or Stage 1/2/3 transitions on lethal overkill!
            if (mob.kind == MobKind.BIG_BALLER || mob.kind == MobKind.BIG_NOOB) {
                val alreadyFused = level.mobs.any { it.kind == MobKind.BALLER_NOOB_FUSION && it.hp > 0 }
                if (!alreadyFused && level.mobs.any { (it.kind == MobKind.BIG_BALLER || it.kind == MobKind.BIG_NOOB) && it.id != mob.id }) {
                    triggerCastleFusion(hero, level, cb)
                    return
                }
            }
            if (mob.kind == MobKind.BALLER_NOOB_FUSION) {
                if (mob.fusionStage < 2) {
                    mob.fusionStage = 2
                    mob.hp = 9333
                    cb.sfx(Sfx.BOSS)
                    cb.shake(1.25f)
                    cb.spawnVfx(VfxKind.BLAST, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFFFF6D00, 0.55f)
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.5f, "STAGE 2/3!", 0xFFFF6D00, true)
                    cb.log("Baller-Noob Titan erupts into STAGE 2/3!", LogTone.WARNING)
                    return
                }
                if (mob.fusionStage < 3) {
                    mob.fusionStage = 3
                    mob.hp = 4666
                    cb.sfx(Sfx.BOSS)
                    cb.shake(1.4f)
                    cb.spawnVfx(VfxKind.BLAST, mob.x.toFloat(), mob.y.toFloat(), mob.x.toFloat(), mob.y.toFloat(), 0xFFFFEA00, 0.6f)
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.5f, "STAGE 3/3 FINAL!", 0xFFFFEA00, true)
                    cb.log("Baller-Noob Titan enters STAGE 3/3 — FINAL FORM!", LogTone.NEGATIVE)
                    return
                }
                // Stage 3 defeated completely -> 50,000,000 gold & Floor 98 Secret Shop unlocked!
                stats.bossesSlain++
                hero.gold = (hero.gold + 50_000_000).coerceAtLeast(50_000_000)
                cb.unlockBadge("boss_big_baller")
                cb.unlockBadge("boss_big_noob")
                cb.unlockBadge("boss_fusion")
                cb.unlockBadge("rich_500")
                cb.sfx(Sfx.VICTORY)
                cb.shake(1.3f)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.6f, "+50,000,000g!", 0xFFFFD54F, true)
                level.heaps[pos] = Heap(pos, listOf(GameCatalogs.createAmulet()))
                cb.log("TITAN VANQUISHED! You receive 50,000,000 GOLD! Ascend the stairs to Floor 98 for the Secret Shop!", LogTone.HIGHLIGHT)
                return
            }

            stats.bossesSlain++
            cb.sfx(Sfx.VICTORY)
            val bossArmors = com.example.game.data.BossGearCatalog.randomTwoBossArmors(level.depth, rng)
            val floor20Scythe = if (level.depth >= 20) ScytheCatalog.randomLootScythe(level.depth, rng) else null
            when (mob.kind) {
                MobKind.GOO -> cb.unlockBadge("boss_goo")
                MobKind.TENGU -> cb.unlockBadge("boss_tengu")
                MobKind.DM300 -> {
                    cb.unlockBadge("boss_dm300")
                    val violet = ScytheCatalog.createScythe(ScytheCatalog.ID_VIOLET, level = 2, identified = true)
                    val drops = buildList {
                        add(violet)
                        addAll(bossArmors)
                        if (floor20Scythe != null) add(floor20Scythe)
                        add(GameCatalogs.createGold(320))
                        add(GameCatalogs.createPotion(PotionKind.HEALING, true))
                    }
                    level.heaps[pos] = Heap(pos, drops)
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat() - 0.55f, "VIOLET SCYTHE!", 0xFFE040FB, true)
                    cb.log("DM-300 shatters! Violet Scythe & 2 Boss Armors drop: ${bossArmors.joinToString { it.name }}!", LogTone.HIGHLIGHT)
                    return
                }
                MobKind.DWARF_KING -> cb.unlockBadge("boss_king")
                MobKind.BIG_BALLER -> {
                    cb.unlockBadge("boss_big_baller")
                    level.heaps[pos] = Heap(pos, listOf(GameCatalogs.createAmulet(), GameCatalogs.createGold(1000)) + bossArmors)
                    cb.log("BIG BALLER FALLS! Claim the Amulet & 2 Boss Armors!", LogTone.HIGHLIGHT)
                    return
                }
                MobKind.BIG_NOOB -> {
                    cb.unlockBadge("boss_big_noob")
                    level.heaps[pos] = Heap(pos, listOf(GameCatalogs.createGold(1000)) + bossArmors)
                    cb.log("BIG NOOB FALLS! 2 Boss Armors dropped!", LogTone.HIGHLIGHT)
                    return
                }
                MobKind.YOG -> {
                    cb.unlockBadge("boss_yog")
                    val drops = buildList {
                        add(GameCatalogs.createAmulet())
                        addAll(bossArmors)
                        if (floor20Scythe != null) add(floor20Scythe)
                    }
                    level.heaps[pos] = Heap(pos, drops)
                    cb.log("Yog-Dzewa falls! Amulet, 2 Boss Armors${if (floor20Scythe != null) " & ${floor20Scythe.name}" else ""} dropped!", LogTone.HIGHLIGHT)
                    return
                }
                else -> {}
            }
            val bossDrops = buildList {
                addAll(bossArmors)
                if (floor20Scythe != null) add(floor20Scythe)
                add(GameCatalogs.createGold(120 + level.depth * 20))
                add(GameCatalogs.createPotion(PotionKind.HEALING, true))
            }
            level.heaps[pos] = Heap(pos, bossDrops)
            val bonusTxt = if (floor20Scythe != null) " + ${floor20Scythe.name}!" else "!"
            cb.log("${mob.kind.displayName} falls! Dropped 2 Boss Armors (${bossArmors.joinToString { it.name }})$bonusTxt", LogTone.HIGHLIGHT)
        } else if (rng.nextFloat() < 0.35f + luckBoost && !level.heaps.containsKey(pos)) {
            val drop = when {
                rng.nextFloat() < 0.55f -> GameCatalogs.createGold(12 + level.depth * 8 + rng.nextInt(15))
                rng.nextFloat() < 0.7f -> GameCatalogs.createPotion(PotionKind.HEALING, identified = true)
                else -> GameCatalogs.createFood("Mystery Meat")
            }
            level.heaps[pos] = Heap(pos, listOf(drop))
        }
    }

    private fun pickupHeap(hero: HeroState, level: DungeonLevel, pos: GridPos, state: GameUiState, cb: EngineCallbacks) {
        val heap = level.heaps[pos] ?: return
        if (heap.lockedChest) {
            if (hero.keysGold > 0) {
                hero.keysGold--
                level.heaps[pos] = heap.copy(lockedChest = false, isChest = false)
                cb.sfx(Sfx.DOOR)
                cb.log("You unlock the golden chest!", LogTone.POSITIVE)
                return
            } else {
                cb.log("This chest is locked. Find a Golden Key on this floor.", LogTone.WARNING)
                return
            }
        }
        val remaining = mutableListOf<ItemInstance>()
        for (item in heap.items) {
            when (item.category) {
                ItemCategory.GOLD -> {
                    hero.gold += item.quantity
                    state.stats.goldCollected += item.quantity
                    cb.sfx(Sfx.GOLD)
                    cb.floatText(pos.x.toFloat(), pos.y.toFloat(), "+${item.quantity}g", 0xFFFFD54F, false)
                    cb.log("Picked up ${item.quantity} gold.", LogTone.NORMAL)
                    if (hero.gold >= 500) cb.unlockBadge("rich_500")
                }
                ItemCategory.KEY -> {
                    if (item.defId == "golden_key") hero.keysGold += item.quantity else hero.keysIron += item.quantity
                    cb.sfx(Sfx.ITEM)
                    cb.log("Picked up ${item.name}.", LogTone.POSITIVE)
                }
                ItemCategory.AMULET -> {
                    addToBackpack(hero, item)
                    cb.sfx(Sfx.VICTORY)
                    cb.unlockBadge("victory")
                    cb.log("You claim the AMULET OF YENDOR!", LogTone.HIGHLIGHT)
                }
                else -> {
                    if (addToBackpack(hero, item)) {
                        cb.sfx(Sfx.ITEM)
                        val bag = item.homeBag()
                        val msg = if (bag != BagTab.MAIN) {
                            "Stored ${item.displayName()} in ${bag.title}."
                        } else {
                            "Picked up ${item.displayName()}."
                        }
                        cb.log(msg, LogTone.NORMAL)
                    } else {
                        remaining.add(item)
                        cb.log("Your bags are full!", LogTone.WARNING)
                    }
                }
            }
        }
        if (remaining.isEmpty()) level.heaps.remove(pos) else level.heaps[pos] = heap.copy(items = remaining, isChest = false)
    }

    private fun addToBackpack(hero: HeroState, item: ItemInstance): Boolean {
        if (item.isStackable()) {
            val existingIdx = hero.backpack.indexOfFirst { it.defId == item.defId && it.identified == item.identified }
            if (existingIdx >= 0) {
                val ex = hero.backpack[existingIdx]
                hero.backpack[existingIdx] = ex.copy(quantity = ex.quantity + item.quantity)
                return true
            }
        }
        val bag = item.homeBag()
        val bagCount = hero.backpack.count { it.homeBag() == bag }
        if (bagCount >= 40 || hero.backpack.size >= 120) return false
        hero.backpack.add(item)
        return true
    }

    fun tryDescend(
        state: GameUiState,
        hero: HeroState? = state.hero,
        level: DungeonLevel? = state.level,
        logsArg: MutableList<LogEntry>? = null,
        floatsArg: MutableList<FloatingText>? = null,
        vfxArg: MutableList<VisualEffect>? = null,
        cbArg: EngineCallbacks? = null
    ): GameUiState {
        val h = hero ?: return state
        val l = level ?: return state
        val logs = logsArg ?: state.logs.toMutableList()
        val floats = floatsArg ?: state.floatingTexts.toMutableList()
        val vfx = vfxArg ?: state.vfx.toMutableList()
        val cb = cbArg ?: makeCallbacks(logs, floats, vfx) {}

        if (l.mobs.any { it.kind.isBoss && it.hp > 0 }) {
            cb.log("A dark seal bars the stairs until the floor boss is defeated!", LogTone.WARNING)
            return state.copy(logs = logs.takeLast(40), renderTick = state.renderTick + 1)
        }
        if (l.depth == 25 || (l.depth >= 99 && l.depth != 98)) {
            cb.log("You have reached the deepest floor of this realm! Ascend the stairs to return.", LogTone.HIGHLIGHT)
            return state.copy(logs = logs.takeLast(40), renderTick = state.renderTick + 1)
        }

        val nextDepth = l.depth + 1
        val updatedVisited = state.visitedLevels + (l.depth to l)
        val existingNext = updatedVisited[nextDepth]
        val nextLevel = existingNext ?: LevelGenerator.generate(nextDepth, state.identifiedPotions, state.identifiedScrolls, rng, state.shopFloors)
        h.x = nextLevel.entrance.x
        h.y = nextLevel.entrance.y
        h.visualX = h.x.toFloat()
        h.visualY = h.y.toFloat()
        h.lungeAge = 0f
        PathfindingAndFov.computeFov(nextLevel, h.x, h.y, h.viewDistance())
        state.stats.maxDepth = maxOf(state.stats.maxDepth, nextDepth)
        if (nextDepth >= 10) cb.unlockBadge("depth_10")
        if (nextDepth >= 20) cb.unlockBadge("depth_20")
        cb.sfx(Sfx.STAIRS)
        val boss = nextLevel.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 }
        if (boss != null) {
            cb.sfx(Sfx.BOSS)
            cb.log("BOSS FLOOR $nextDepth: ${boss.kind.displayName} awaits!", LogTone.NEGATIVE)
        } else if (existingNext != null) {
            cb.log("Returned to Depth $nextDepth — ${Region.forDepth(nextDepth).displayName}.", LogTone.HIGHLIGHT)
        } else {
            cb.log("Depth $nextDepth — ${Region.forDepth(nextDepth).displayName}.", LogTone.HIGHLIGHT)
        }
        if (existingNext == null && nextLevel.feeling.isNotEmpty()) cb.log(nextLevel.feeling, LogTone.WARNING)

        return state.copy(
            hero = h, level = nextLevel, logs = logs.takeLast(40),
            floatingTexts = emptyList(), vfx = emptyList(),
            movePath = emptyList(),
            bossOnFloor = boss, aimingItem = null,
            visitedLevels = updatedVisited + (nextDepth to nextLevel),
            cameraResetToken = state.cameraResetToken + 1,
            renderTick = state.renderTick + 1
        )
    }

    fun tryAscend(
        state: GameUiState,
        hero: HeroState? = state.hero,
        level: DungeonLevel? = state.level,
        logsArg: MutableList<LogEntry>? = null,
        floatsArg: MutableList<FloatingText>? = null,
        vfxArg: MutableList<VisualEffect>? = null,
        cbArg: EngineCallbacks? = null
    ): GameUiState {
        val h = hero ?: return state
        val l = level ?: return state
        val logs = logsArg ?: state.logs.toMutableList()
        val floats = floatsArg ?: state.floatingTexts.toMutableList()
        val vfx = vfxArg ?: state.vfx.toMutableList()
        val cb = cbArg ?: makeCallbacks(logs, floats, vfx) {}

        if (l.depth <= 1) {
            if (h.backpack.any { it.category == ItemCategory.AMULET }) {
                state.stats.causeOfEnd = "Ascended with the Amulet of Yendor!"
                cb.sfx(Sfx.VICTORY)
                cb.unlockBadge("victory")
                return state.copy(screen = ScreenState.VICTORY, activeModal = ActiveModal.NONE, logs = logs.takeLast(40))
            }
            cb.log("These stairs lead out of the dungeon. Claim the Amulet before leaving!", LogTone.WARNING)
            return state.copy(logs = logs.takeLast(40), renderTick = state.renderTick + 1)
        }

        if (l.depth == 98) {
            cb.log("You are at the Secret Sanctum! Visit the Merchant or descend to the Grand Castle.", LogTone.HIGHLIGHT)
            return state.copy(logs = logs.takeLast(40), renderTick = state.renderTick + 1)
        }
        val prevDepth = when (l.depth) {
            101, 102, 103 -> 98
            else -> l.depth - 1
        }
        val updatedVisited = state.visitedLevels + (l.depth to l)
        val prevLevel = updatedVisited[prevDepth] ?: when (prevDepth) {
            98 -> LevelGenerator.generateFloor98SecretShop()
            else -> LevelGenerator.generate(prevDepth, state.identifiedPotions, state.identifiedScrolls, rng, state.shopFloors)
        }
        h.x = if (prevDepth == 98) prevLevel.shopPos?.x ?: prevLevel.exit.x else prevLevel.exit.x
        h.y = if (prevDepth == 98) (prevLevel.shopPos?.y ?: prevLevel.exit.y) + 2 else prevLevel.exit.y
        h.visualX = h.x.toFloat()
        h.visualY = h.y.toFloat()
        h.lungeAge = 0f
        PathfindingAndFov.computeFov(prevLevel, h.x, h.y, h.viewDistance() + if (prevDepth == 98) 6 else 0)
        cb.sfx(Sfx.STAIRS)
        val boss = prevLevel.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 }
        if (prevDepth == 98) {
            cb.log("Entered Floor 98 — Secret Sanctum! Approach the Merchant for exclusive wares.", LogTone.HIGHLIGHT)
        } else {
            cb.log("Ascended back to Depth $prevDepth — ${Region.forDepth(prevDepth).displayName}.", LogTone.HIGHLIGHT)
        }

        return state.copy(
            hero = h, level = prevLevel, logs = logs.takeLast(40),
            floatingTexts = emptyList(), vfx = emptyList(),
            movePath = emptyList(),
            bossOnFloor = boss, aimingItem = null,
            visitedLevels = updatedVisited + (prevDepth to prevLevel),
            cameraResetToken = state.cameraResetToken + 1,
            renderTick = state.renderTick + 1
        )
    }

    fun useItem(state: GameUiState, item: ItemInstance, targetItem: ItemInstance? = null): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        val logs = state.logs.toMutableList()
        val floats = state.floatingTexts.toMutableList()
        val vfx = state.vfx.toMutableList()
        var shakeAmt = 0f
        val cb = makeCallbacks(logs, floats, vfx) { if (it > shakeAmt) shakeAmt = it }
        var idPots = state.identifiedPotions
        var idScrs = state.identifiedScrolls

        when (item.category) {
            ItemCategory.AMULET -> {
                state.stats.causeOfEnd = "Ascended with the Amulet of Yendor!"
                return state.copy(screen = ScreenState.VICTORY, activeModal = ActiveModal.NONE, logs = logs.takeLast(40))
            }
            ItemCategory.FOOD -> {
                consumeBackpackItem(hero, item)
                state.stats.foodEaten++
                cb.sfx(Sfx.ITEM)
                when (item.defId) {
                    "big_turkey" -> {
                        hero.hunger = 450f
                        hero.buffs.remove(BuffType.HUNGRY)
                        hero.buffs.remove(BuffType.STARVING)
                        // Healing + Purity
                        hero.hp = hero.maxHp
                        hero.buffs.entries.removeAll { it.key.isNegative }
                        // Strength
                        hero.str++
                        // Experience
                        hero.exp = hero.maxExp()
                        handleMobDeathLevelOnly(hero, cb)
                        // Invisibility, Haste, Mind Vision, Levitation, Berserker Brew
                        hero.buffs[BuffType.INVISIBLE] = 16
                        hero.buffs[BuffType.HASTE] = 16
                        hero.buffs[BuffType.MIND_VISION] = 18
                        hero.buffs[BuffType.LEVITATION] = 18
                        hero.buffs[BuffType.BLESSED] = 12
                        hero.buffs[BuffType.FOCUS] = 10
                        hero.buffs[BuffType.REGEN] = 10
                        // Shielding
                        val shieldGain = 14 + hero.lvl * 3
                        hero.shield = (hero.shield + shieldGain).coerceAtMost(hero.maxHp * 2)
                        // Dragon's Breath + Liquid Flame + Frost + Toxic Gas + Paralytic Gas on nearby foes
                        cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFFD54F, 0.5f)
                        level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 3 }.forEach { m ->
                            val dmg = rng.nextInt(12 + hero.lvl, 22 + hero.lvl * 2)
                            m.hp -= dmg
                            m.buffs[BuffType.BURNING] = 8
                            m.buffs[BuffType.FROZEN] = 4
                            m.buffs[BuffType.CHILL] = 6
                            m.buffs[BuffType.POISON] = 7
                            m.buffs[BuffType.PARALYZED] = 4
                            m.hitFlash = 1f
                            m.alerted = true
                            m.sleeping = false
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", 0xFFFF6D00, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.sfx(Sfx.LEVEL_UP)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "ALL POTIONS!", 0xFFFFD54F, true)
                        cb.log("You devour the Big Turkey! ALL 15 potion effects surge through you (+1 STR, LVL UP, shield & blast)!", LogTone.HIGHLIGHT)
                    }
                    "military_mre" -> {
                        hero.hunger = 450f
                        hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = hero.maxHp
                        val shieldGain = 12 + hero.lvl * 2
                        hero.shield = (hero.shield + shieldGain).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.BLESSED] = 12
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "FULL +$shieldGain", 0xFF4FE37A, true)
                        cb.log("You eat the Unobtainable Military MRE! Full HP, hunger, +$shieldGain shield & Blessed.", LogTone.HIGHLIGHT)
                    }
                    "turkey" -> {
                        hero.hunger = 450f
                        hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        val heal = (hero.maxHp * 0.5f).roundToInt().coerceAtLeast(15)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal HP", 0xFF4FE37A, false)
                        cb.log("You feast on the golden Turkey! Hunger full and +$heal HP.", LogTone.POSITIVE)
                    }
                    "pie" -> {
                        hero.hunger = (hero.hunger + 360f).coerceAtMost(450f)
                        hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        val heal = (hero.maxHp * 0.35f).roundToInt().coerceAtLeast(10)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.buffs[BuffType.HASTE] = 8
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal HASTE", 0xFFFFD54F, false)
                        cb.log("You enjoy a delicious Pie! +$heal HP and a burst of Haste.", LogTone.POSITIVE)
                    }
                    "bread" -> {
                        hero.hunger = (hero.hunger + 180f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 4).coerceAtMost(hero.maxHp); cb.log("You eat warm Crusty Bread (+4 HP).", LogTone.POSITIVE)
                    }
                    "cheese" -> {
                        hero.hunger = (hero.hunger + 200f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 6).coerceAtMost(hero.maxHp); cb.log("You savor aged Cave Cheese (+6 HP).", LogTone.POSITIVE)
                    }
                    "golden_apple" -> {
                        hero.hunger = (hero.hunger + 210f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 10).coerceAtMost(hero.maxHp); hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 8)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+10 BLESSED", 0xFFFFD54F, true)
                        cb.log("The Golden Apple glows! +10 HP & Blessed.", LogTone.HIGHLIGHT)
                    }
                    "berry_cake" -> {
                        hero.hunger = (hero.hunger + 250f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs[BuffType.REGEN] = maxOf(hero.buffs[BuffType.REGEN] ?: 0, 10)
                        cb.log("Sweet Sunberry Cake grants Regeneration!", LogTone.POSITIVE)
                    }
                    "roast_beef" -> {
                        hero.hunger = (hero.hunger + 340f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 14).coerceAtMost(hero.maxHp); cb.log("Hearty Roast Beef restores 14 HP!", LogTone.POSITIVE)
                    }
                    "mushroom_stew" -> {
                        hero.hunger = (hero.hunger + 310f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs.remove(BuffType.POISON); hero.buffs.remove(BuffType.OOZE)
                        cb.log("Mushroom Stew cures Poison & Ooze!", LogTone.POSITIVE)
                    }
                    "royal_honey" -> {
                        hero.hunger = (hero.hunger + 190f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs[BuffType.REGEN] = maxOf(hero.buffs[BuffType.REGEN] ?: 0, 8)
                        hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 6)
                        cb.log("Golden Royal Honey grants Regen & Haste!", LogTone.POSITIVE)
                    }
                    "grilled_trout" -> {
                        hero.hunger = (hero.hunger + 270f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 8).coerceAtMost(hero.maxHp); cb.log("Crisp Grilled Trout restores 8 HP.", LogTone.POSITIVE)
                    }
                    "hero_ramen" -> {
                        hero.hunger = (hero.hunger + 380f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 10)
                        hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 8)
                        cb.log("Spicy Hero Ramen surges with Haste & Blessed!", LogTone.HIGHLIGHT)
                    }
                    "crystal_sushi" -> {
                        hero.hunger = (hero.hunger + 240f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs[BuffType.MIND_VISION] = maxOf(hero.buffs[BuffType.MIND_VISION] ?: 0, 14)
                        hero.buffs[BuffType.INVISIBLE] = maxOf(hero.buffs[BuffType.INVISIBLE] ?: 0, 6)
                        cb.log("Crystal Sushi grants Mind Vision & brief Invisibility!", LogTone.HIGHLIGHT)
                    }
                    "dark_chocolate" -> {
                        hero.hunger = (hero.hunger + 160f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 8)
                        hero.buffs[BuffType.FOCUS] = maxOf(hero.buffs[BuffType.FOCUS] ?: 0, 6)
                        cb.log("Dark Chocolate sharpens Focus & boosts speed!", LogTone.POSITIVE)
                    }
                    "dragon_pepper" -> {
                        hero.hunger = (hero.hunger + 150f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs[BuffType.FOCUS] = maxOf(hero.buffs[BuffType.FOCUS] ?: 0, 10)
                        hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 10)
                        cb.log("Fiery Dragon Pepper ignites Focus & Blessed!", LogTone.HIGHLIGHT)
                    }
                    "herb_soup" -> {
                        hero.hunger = (hero.hunger + 290f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.buffs.entries.removeAll { it.key.isNegative }
                        hero.hp = (hero.hp + 10).coerceAtMost(hero.maxHp); cb.log("Soothing Herb Soup clears ailments & heals 10 HP!", LogTone.POSITIVE)
                    }
                    "amber_waffle" -> {
                        hero.hunger = (hero.hunger + 280f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.shield = (hero.shield + 12).coerceAtMost(hero.maxHp * 2)
                        cb.log("Amber Waffle restores hunger & adds +12 shield!", LogTone.POSITIVE)
                    }
                    "wyrm_steak" -> {
                        hero.hunger = (hero.hunger + 420f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 20).coerceAtMost(hero.maxHp)
                        hero.shield = (hero.shield + 18).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 8)
                        cb.log("Prime Wyrm Steak! +20 HP, +18 shield & Blessed!", LogTone.HIGHLIGHT)
                    }
                    "starlight_nectar" -> {
                        hero.hunger = (hero.hunger + 350f).coerceAtMost(450f); hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        val heal = (hero.maxHp * 0.25f).roundToInt().coerceAtLeast(12)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.shield = (hero.shield + 20).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.REGEN] = maxOf(hero.buffs[BuffType.REGEN] ?: 0, 12)
                        hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 10)
                        cb.log("Starlight Nectar surges! +$heal HP, +20 shield, Regen & Haste!", LogTone.HIGHLIGHT)
                    }
                    else -> {
                        val restore = if (item.defId == "pasty") 300f else 220f
                        hero.hunger = (hero.hunger + restore).coerceAtMost(450f)
                        hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING)
                        hero.hp = (hero.hp + 4).coerceAtMost(hero.maxHp)
                        cb.log("You eat the ${item.name}. That tasted hearty!", LogTone.POSITIVE)
                    }
                }
            }
            ItemCategory.WATERSKIN -> {
                if (item.charges <= 0) {
                    cb.log("Your waterskin is empty. Walk through tall grass to gather dew.", LogTone.NORMAL)
                    return state.copy(logs = logs.takeLast(40), activeModal = ActiveModal.NONE, renderTick = state.renderTick + 1)
                }
                val used = minOf(item.charges, ((hero.maxHp - hero.hp) / 3).coerceAtLeast(1))
                val heal = (used * 3).coerceAtMost(hero.maxHp - hero.hp).coerceAtLeast(3)
                hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                val idx = hero.backpack.indexOfFirst { it.id == item.id }
                if (idx >= 0) hero.backpack[idx] = item.copy(charges = (item.charges - used).coerceAtLeast(0))
                cb.sfx(Sfx.DRINK)
                cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal", 0xFF5CE1E6, false)
                cb.log("Refreshing dew restores $heal HP.", LogTone.POSITIVE)
            }
            ItemCategory.POTION -> {
                if (item.defId.startsWith("miku_pot_")) {
                    consumeBackpackItem(hero, item)
                    state.stats.itemsUsed++
                    cb.sfx(Sfx.DRINK)
                    MikuEffects.usePotion(item, hero, level, state, cb, rng) { m ->
                        handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    return finalizeTurn(state.copy(identifiedPotions = idPots, identifiedScrolls = idScrs, activeModal = ActiveModal.NONE), hero, level, logs, floats, vfx, shakeAmt, advanceWorld = true, cb = cb)
                }
                val p = item.potionKind ?: return state
                idPots = idPots + p
                consumeBackpackItem(hero, item)
                markAllIdentified(hero, potion = p)
                state.stats.itemsUsed++
                cb.sfx(Sfx.DRINK)
                when (p) {
                    PotionKind.HEALING -> {
                        hero.hp = hero.maxHp
                        listOf(BuffType.POISON, BuffType.BLEEDING, BuffType.OOZE, BuffType.CRIPPLED).forEach { hero.buffs.remove(it) }
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "FULL HP", 0xFF4FE37A, true)
                        cb.log("Your wounds heal completely!", LogTone.POSITIVE)
                    }
                    PotionKind.STRENGTH -> {
                        hero.str++
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+1 STR", 0xFFFFD54F, true)
                        cb.log("Newfound strength surges! Strength is now ${hero.str}.", LogTone.HIGHLIGHT)
                    }
                    PotionKind.EXPERIENCE -> {
                        hero.exp = hero.maxExp()
                        cb.log("Ancient wisdom pours through your mind!", LogTone.HIGHLIGHT)
                        // Trigger level up via mock zero-dmg check
                        handleMobDeathLevelOnly(hero, cb)
                    }
                    PotionKind.INVISIBILITY -> {
                        hero.buffs[BuffType.INVISIBLE] = 16
                        cb.log("You fade from sight!", LogTone.POSITIVE)
                    }
                    PotionKind.HASTE -> {
                        hero.buffs[BuffType.HASTE] = 16
                        cb.log("Time slows around your swift boots!", LogTone.POSITIVE)
                    }
                    PotionKind.MIND_VISION -> {
                        hero.buffs[BuffType.MIND_VISION] = 18
                        cb.log("You sense every creature lurking on this floor.", LogTone.POSITIVE)
                    }
                    PotionKind.PURITY -> {
                        listOf(BuffType.POISON, BuffType.OOZE, BuffType.WEAKNESS, BuffType.VULNERABLE, BuffType.HEX, BuffType.BLIND, BuffType.CHILL).forEach { hero.buffs.remove(it) }
                        cb.log("Pure air sweeps away every affliction.", LogTone.POSITIVE)
                    }
                    PotionKind.LEVITATION -> {
                        hero.buffs[BuffType.LEVITATION] = 18
                        cb.log("You float gently above traps and floor hazards.", LogTone.POSITIVE)
                    }
                    PotionKind.DRAGONS_BREATH -> {
                        cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFF3D00, 0.45f)
                        level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 3 }.forEach { m ->
                            val dmg = rng.nextInt(12 + hero.lvl, 22 + hero.lvl * 2)
                            m.hp -= dmg; m.buffs[BuffType.BURNING] = 8; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", 0xFFFF6D00, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.log("You exhale a roaring torrent of dragonfire!", LogTone.HIGHLIGHT)
                    }
                    PotionKind.SHIELDING -> {
                        val gain = 14 + hero.lvl * 3
                        hero.shield = (hero.shield + gain).coerceAtMost(hero.maxHp * 2)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$gain SHD", 0xFF42A5F5, true)
                        cb.log("A sapphire barrier wraps around you (+$gain shield)!", LogTone.POSITIVE)
                    }
                    PotionKind.BERSERKER_BREW -> {
                        val heal = (hero.maxHp * 0.4f).roundToInt().coerceAtLeast(8)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.buffs[BuffType.BLESSED] = 12
                        hero.buffs[BuffType.FOCUS] = 10
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal BLESS", 0xFFAB47BC, true)
                        cb.log("Fierce vigor floods your veins!", LogTone.HIGHLIGHT)
                    }
                    else -> {
                        // Offensive potions target nearest visible mob or throw
                        return state.copy(
                            identifiedPotions = idPots,
                            aimingItem = item,
                            activeModal = ActiveModal.NONE,
                            logs = (logs + LogEntry(++logCounter, "Tap a target tile to throw ${item.name}.", LogTone.HIGHLIGHT)).takeLast(40)
                        )
                    }
                }
            }
            ItemCategory.SEED -> {
                if (item.defId.startsWith("miku_seed_")) {
                    consumeBackpackItem(hero, item)
                    state.stats.itemsUsed++
                    cb.sfx(Sfx.ITEM)
                    MikuEffects.useSeed(item, hero, level, state, cb, rng) { m ->
                        handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    return finalizeTurn(state.copy(identifiedPotions = idPots, identifiedScrolls = idScrs, activeModal = ActiveModal.NONE), hero, level, logs, floats, vfx, shakeAmt, advanceWorld = true, cb = cb)
                }
                val seed = item.seedKind ?: return state
                consumeBackpackItem(hero, item)
                state.stats.itemsUsed++
                cb.sfx(Sfx.ITEM)
                val nearby = level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 3 }
                when (seed) {
                    SeedKind.SUNGRASS -> {
                        val heal = (hero.maxHp * 0.55f).roundToInt().coerceAtLeast(10)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.buffs[BuffType.REGEN] = 6
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal", 0xFFFFD54F, true)
                        cb.log("Sungrass petals bloom, restoring $heal HP.", LogTone.POSITIVE)
                    }
                    SeedKind.FIREBLOOM -> {
                        cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFF6D00, 0.35f)
                        nearby.forEach { m -> m.buffs[BuffType.BURNING] = 6; m.hp -= rng.nextInt(5, 11); if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb) }
                        cb.log("A fiery blossom scorches nearby foes!", LogTone.HIGHLIGHT)
                    }
                    SeedKind.ICECAP -> {
                        nearby.forEach { m -> m.buffs[BuffType.FROZEN] = 4; m.buffs[BuffType.CHILL] = 7 }
                        cb.log("Frosty spores encase nearby monsters in ice!", LogTone.POSITIVE)
                    }
                    SeedKind.SORROWMOSS -> {
                        nearby.forEach { m -> m.buffs[BuffType.POISON] = 8 }
                        cb.log("Venomous moss coats nearby enemies in poison.", LogTone.POSITIVE)
                    }
                    SeedKind.BLINDWEED -> {
                        nearby.forEach { m -> m.buffs[BuffType.BLIND] = 7; m.alerted = false }
                        cb.log("Dazzling pollen blinds nearby foes!", LogTone.POSITIVE)
                    }
                    SeedKind.STORMVINE -> {
                        nearby.forEach { m -> m.buffs[BuffType.PARALYZED] = 3; m.hp -= rng.nextInt(4, 9); if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb) }
                        cb.log("Crackling stormvine zaps nearby creatures!", LogTone.POSITIVE)
                    }
                    SeedKind.FADELEAF -> MobAiAndEffects.teleportHero(hero, level, cb, rng)
                    SeedKind.DREAMFOIL -> {
                        listOf(BuffType.POISON, BuffType.OOZE, BuffType.BLEEDING, BuffType.WEAKNESS, BuffType.VULNERABLE, BuffType.BLIND).forEach { hero.buffs.remove(it) }
                        nearby.forEach { m -> m.sleeping = true; m.alerted = false }
                        cb.log("Dreamfoil purifies you and lulls nearby foes to sleep.", LogTone.POSITIVE)
                    }
                    SeedKind.EARTHROOT -> {
                        hero.shield = (hero.shield + 8 + hero.lvl).coerceAtMost(hero.maxHp)
                        hero.buffs[BuffType.BARKSKIN] = 10
                        cb.log("Thick stony roots encase you in Barkskin armor!", LogTone.POSITIVE)
                    }
                    SeedKind.SWIFTTHISTLE -> {
                        hero.buffs[BuffType.HASTE] = 8
                        cb.log("Time slows around you in a burst of swift energy!", LogTone.POSITIVE)
                    }
                    SeedKind.PUMPKIN -> {
                        val gain = 10 + hero.lvl * 2
                        hero.shield = (hero.shield + gain).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.BARKSKIN] = 12
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$gain SHD", 0xFFFF8F00, true)
                        cb.log("A sturdy pumpkin gourd shields you (+$gain shield & Barkskin)!", LogTone.POSITIVE)
                    }
                    SeedKind.ORANGE -> {
                        val heal = (hero.maxHp * 0.4f).roundToInt().coerceAtLeast(10)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.hunger = (hero.hunger + 120f).coerceAtMost(450f)
                        hero.buffs.entries.removeAll { it.key.isNegative }
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal ZEST", 0xFFFFA726, true)
                        cb.log("Citrus freshness heals $heal HP and clears debuffs!", LogTone.POSITIVE)
                    }
                    SeedKind.APPLE -> {
                        val heal = (hero.maxHp * 0.45f).roundToInt().coerceAtLeast(12)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.buffs[BuffType.REGEN] = 10
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal HP", 0xFFE53935, true)
                        cb.log("A crisp apple restores $heal HP and steady regeneration.", LogTone.POSITIVE)
                    }
                    SeedKind.WATERMELON -> {
                        val heal = (hero.maxHp * 0.55f).roundToInt().coerceAtLeast(14)
                        hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                        hero.hunger = (hero.hunger + 220f).coerceAtMost(450f)
                        hero.buffs.remove(BuffType.BURNING)
                        hero.buffs.remove(BuffType.OOZE)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$heal JUICY", 0xFFFF5252, true)
                        cb.log("Sweet watermelon restores $heal HP, hunger, and cools flames!", LogTone.POSITIVE)
                    }
                    SeedKind.STARFRUIT -> {
                        hero.buffs[BuffType.BLESSED] = 15
                        hero.buffs[BuffType.MIND_VISION] = 20
                        hero.buffs[BuffType.HASTE] = 12
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "STARLIGHT!", 0xFFFFEE58, true)
                        cb.log("Starfruit radiance grants Blessed, Mind Vision, and Haste!", LogTone.HIGHLIGHT)
                    }
                    SeedKind.STARDEMONITE -> {
                        cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFD500F9, 0.45f)
                        nearby.forEach { m ->
                            val dmg = rng.nextInt(30 + hero.lvl, 60 + hero.lvl * 2)
                            m.hp -= dmg
                            m.buffs[BuffType.BURNING] = 10
                            m.hitFlash = 1f
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", 0xFFD500F9, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.log("Stardemonite erupts in violet starfire, scorching nearby foes!", LogTone.HIGHLIGHT)
                    }
                    SeedKind.UNOBTAINABLE_URAS -> {
                        cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFF00E5FF, 0.5f)
                        hero.shield = (hero.shield + 20 + hero.lvl * 2).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.BLESSED] = 15
                        hero.buffs[BuffType.FOCUS] = 15
                        nearby.forEach { m ->
                            val dmg = if (m.kind.isBoss) (m.maxHp * 0.35f).roundToInt().coerceAtLeast(40) else m.hp + 99
                            m.hp -= dmg
                            m.hitFlash = 1f
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), if (m.kind.isBoss) "-$dmg" else "URAS!", 0xFF00E5FF, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.log("Unobtainable Uras warps reality, crushing nearby foes!", LogTone.HIGHLIGHT)
                    }
                    SeedKind.S15_SILVIA_SEED -> {
                        cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFF4081, 0.5f)
                        hero.hp = hero.maxHp
                        hero.buffs[BuffType.HASTE] = 14
                        hero.buffs[BuffType.INVISIBLE] = 8
                        val loot = 123
                        hero.gold += loot
                        state.stats.goldCollected += loot
                        nearby.forEach { m ->
                            if (!m.kind.isBoss) {
                                m.buffs[BuffType.CHARMED] = 10
                                m.sleeping = true
                                m.alerted = false
                                cb.floatText(m.x.toFloat(), m.y.toFloat(), "FOOLED!", 0xFFFF4081, true)
                            }
                        }
                        cb.sfx(Sfx.LEVEL_UP)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "APRIL FOOLS!", 0xFFFF4081, true)
                        cb.log("S15 Silvia Seed (April Fools)! Confetti charms foes, heals you, +${loot}g & Haste!", LogTone.HIGHLIGHT)
                    }
                }
            }
            ItemCategory.SCROLL -> {
                if (item.defId.startsWith("miku_scroll_")) {
                    val spec = MikuCatalog.SCROLL_BY_ID[item.defId] ?: return state
                    if ((spec.effect == MikuCatalog.ScrollEffectKind.MEGA_UPGRADE || spec.effect == MikuCatalog.ScrollEffectKind.ALL_ENCHANT) && targetItem == null) {
                        return state.copy(activeModal = ActiveModal.PICKER_FOR_SCROLL, pendingScroll = item)
                    }
                    consumeBackpackItem(hero, item)
                    state.stats.itemsUsed++
                    cb.sfx(Sfx.READ)
                    when (spec.effect) {
                        MikuCatalog.ScrollEffectKind.MEGA_UPGRADE -> targetItem?.let {
                            MikuEffects.applyMegaUpgrade(it, { up -> replaceItemInHero(hero, up) }, cb)
                        }
                        MikuCatalog.ScrollEffectKind.ALL_ENCHANT -> targetItem?.let {
                            MikuEffects.applyAllEnchants(it, { up -> replaceItemInHero(hero, up) }, cb)
                        }
                        else -> MikuEffects.useExtraScroll(spec, hero, level, state, cb, rng) { m ->
                            handleMobDeath(hero, m, level, state.stats, cb)
                        }
                    }
                    return finalizeTurn(state.copy(identifiedPotions = idPots, identifiedScrolls = idScrs, activeModal = ActiveModal.NONE), hero, level, logs, floats, vfx, shakeAmt, advanceWorld = true, cb = cb)
                }
                val s = item.scrollKind ?: return state
                if (s in listOf(ScrollKind.UPGRADE, ScrollKind.IDENTIFY, ScrollKind.TRANSMUTATION, ScrollKind.ENCHANT) && targetItem == null) {
                    return state.copy(activeModal = ActiveModal.PICKER_FOR_SCROLL, pendingScroll = item)
                }
                idScrs = idScrs + s
                consumeBackpackItem(hero, item)
                markAllIdentified(hero, scroll = s)
                state.stats.itemsUsed++
                cb.sfx(Sfx.READ)
                val visibleMobs = level.mobs.filter { it.hp > 0 && !it.allied && level.visible[level.idx(it.x, it.y)] }
                when (s) {
                    ScrollKind.UPGRADE -> targetItem?.let { applyUpgrade(hero, it, cb) }
                    ScrollKind.IDENTIFY -> targetItem?.let { applyIdentify(hero, it, cb) }
                    ScrollKind.ENCHANT -> targetItem?.let { applyEnchant(hero, it, cb) }
                    ScrollKind.TRANSMUTATION -> targetItem?.let { applyTransmute(hero, it, cb) }
                    ScrollKind.REMOVE_CURSE -> {
                        hero.weapon = hero.weapon?.copy(cursed = false, curseKnown = true, weaponCurse = null)
                        hero.armor = hero.armor?.copy(cursed = false, curseKnown = true, armorCurse = null)
                        hero.accessory1 = hero.accessory1?.copy(cursed = false, curseKnown = true)
                        hero.accessory2 = hero.accessory2?.copy(cursed = false, curseKnown = true)
                        cb.log("A cleansing flash lifts dark curses from your equipped gear!", LogTone.POSITIVE)
                    }
                    ScrollKind.TELEPORTATION -> MobAiAndEffects.teleportHero(hero, level, cb, rng)
                    ScrollKind.MAGIC_MAPPING -> {
                        for (i in level.explored.indices) {
                            level.explored[i] = true
                            if (level.tiles[i] == Tile.SECRET_DOOR) level.tiles[i] = Tile.DOOR
                            if (level.tiles[i] == Tile.TRAP_HIDDEN) level.tiles[i] = Tile.TRAP_VISIBLE
                        }
                        cb.log("The layout of the entire floor reveals itself!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.RECHARGING, ScrollKind.MYSTICAL_ENERGY -> {
                        hero.weapon = hero.weapon?.let { if (it.maxCharges > 0) it.copy(charges = it.maxCharges) else it }
                        hero.accessory1 = hero.accessory1?.let { if (it.maxCharges in 1..20) it.copy(charges = it.maxCharges) else it }
                        hero.accessory2 = hero.accessory2?.let { if (it.maxCharges in 1..20) it.copy(charges = it.maxCharges) else it }
                        cb.log("Arcane energy surges into your staves and accessories!", LogTone.POSITIVE)
                    }
                    ScrollKind.RETRIBUTION -> {
                        visibleMobs.forEach { m ->
                            val d = (m.maxHp * 0.45f).roundToInt().coerceAtLeast(10)
                            m.hp -= d
                            cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFFFD54F, 0.35f)
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$d", 0xFFFFD54F, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.log("Blinding light blasts every visible foe!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.DEATH -> {
                        visibleMobs.forEach { m ->
                            val d = if (m.kind.isBoss) (m.maxHp * 0.35f).roundToInt().coerceAtLeast(25) else m.hp + 99
                            m.hp -= d
                            cb.spawnVfx(VfxKind.BLAST, m.x.toFloat(), m.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFF9C27B0, 0.45f)
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), if (m.kind.isBoss) "-$d" else "SLAY!", 0xFFFF5252, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.log("A chilling toll of the Scroll of Death sweeps the chamber!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.PSIONIC_BLAST -> {
                        visibleMobs.forEach { m ->
                            val d = (m.maxHp * 0.65f).roundToInt().coerceAtLeast(16)
                            m.hp -= d; m.buffs[BuffType.BLIND] = 5
                            cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFE040FB, 0.3f)
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$d", 0xFFE040FB, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                        cb.log("A psychic shockwave shatters nearby minds!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.TERROR -> {
                        visibleMobs.forEach { it.buffs[BuffType.TERROR] = 8 }
                        cb.log("A wave of dread sends nearby monsters fleeing!", LogTone.POSITIVE)
                    }
                    ScrollKind.DREAD -> {
                        level.mobs.filter { it.hp > 0 && !it.allied }.forEach {
                            it.buffs[BuffType.TERROR] = 12
                            it.buffs[BuffType.WEAKNESS] = 10
                        }
                        cb.log("Overwhelming dread grips every monster on this floor!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.LULLABY -> {
                        visibleMobs.forEach { it.sleeping = true; it.alerted = false }
                        hero.hp = (hero.hp + hero.maxHp / 4).coerceAtMost(hero.maxHp)
                        cb.log("A soothing melody lulls nearby foes to sleep.", LogTone.POSITIVE)
                    }
                    ScrollKind.RAGE -> {
                        visibleMobs.filter { !it.kind.isBoss }.forEach { it.allied = true }
                        cb.log("Visible enemies turn in fury against each other!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.SIRENS -> {
                        visibleMobs.filter { !it.kind.isBoss }.forEach { it.allied = true; it.sleeping = false }
                        cb.log("An enchanting song binds visible foes to your side!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.MIRROR_IMAGE -> {
                        hero.shield = (hero.shield + 8 + hero.lvl * 2).coerceAtMost(hero.maxHp)
                        cb.log("Shimmering illusions surround you, absorbing hits!", LogTone.POSITIVE)
                    }
                    ScrollKind.PRISMATIC_IMAGE -> {
                        hero.shield = (hero.shield + 14 + hero.lvl * 2).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.HASTE] = 8
                        cb.log("A prismatic sentinel shields you and speeds your steps!", LogTone.POSITIVE)
                    }
                    ScrollKind.SANCTITY -> {
                        hero.buffs.entries.removeAll { it.key.isNegative }
                        hero.shield = (hero.shield + 12 + hero.lvl * 2).coerceAtMost(hero.maxHp * 2)
                        hero.buffs[BuffType.BLESSED] = 10
                        cb.log("Sacred radiance purifies every affliction!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.FORESIGHT -> {
                        hero.buffs[BuffType.MIND_VISION] = 20
                        for (i in level.tiles.indices) {
                            if (level.tiles[i] == Tile.TRAP_HIDDEN) level.tiles[i] = Tile.TRAP_VISIBLE
                        }
                        cb.log("Your sight pierces walls and uncovers hidden traps!", LogTone.POSITIVE)
                    }
                    ScrollKind.ANTI_MAGIC -> {
                        hero.buffs[BuffType.BLESSED] = 18
                        hero.shield = (hero.shield + 10).coerceAtMost(hero.maxHp * 2)
                        cb.log("An anti-magic aura shields you from hostile spells!", LogTone.POSITIVE)
                    }
                    ScrollKind.CHALLENGE -> {
                        hero.buffs[BuffType.FOCUS] = 12
                        hero.buffs[BuffType.BLESSED] = 10
                        level.mobs.filter { it.hp > 0 && !it.allied }.forEach { it.alerted = true; it.sleeping = false }
                        cb.log("You sound a war cry! Focus sharpened as foes converge.", LogTone.WARNING)
                    }
                    ScrollKind.GREED -> {
                        val loot = 85 + level.depth * 25
                        hero.gold += loot
                        state.stats.goldCollected += loot
                        cb.sfx(Sfx.GOLD)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+${loot}g", 0xFFFFD54F, true)
                        cb.log("A shower of $loot gleaming gold coins fills your Coin Bag!", LogTone.HIGHLIGHT)
                    }
                    ScrollKind.DECAY -> {
                        visibleMobs.forEach { m ->
                            m.buffs[BuffType.POISON] = 10
                            m.buffs[BuffType.OOZE] = 8
                            m.buffs[BuffType.VULNERABLE] = 8
                        }
                        cb.log("Withering rot consumes every visible enemy!", LogTone.WARNING)
                    }
                    ScrollKind.REBIRTH -> {
                        hero.hp = hero.maxHp
                        hero.hunger = 450f
                        hero.buffs.entries.removeAll { it.key.isNegative }
                        hero.weapon = hero.weapon?.copy(cursed = false, curseKnown = true, weaponCurse = null)
                        hero.armor = hero.armor?.copy(cursed = false, curseKnown = true, armorCurse = null)
                        hero.accessory1 = hero.accessory1?.copy(cursed = false, curseKnown = true)
                        hero.accessory2 = hero.accessory2?.copy(cursed = false, curseKnown = true)
                        hero.godCrossUsed = false
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "REBORN!", 0xFF4FE37A, true)
                        cb.log("Warm golden fire restores your body, spirit, and gear!", LogTone.HIGHLIGHT)
                    }
                }
            }
            ItemCategory.ARTIFACT -> {
                if (item.id != hero.accessory1?.id && item.id != hero.accessory2?.id) {
                    return equipItem(state, item)
                }
                if (item.defId == "miku_headset") {
                    MikuEffects.activateHeadset(item, hero, level, cb, rng) { m ->
                        handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    return finalizeTurn(state.copy(identifiedPotions = idPots, identifiedScrolls = idScrs, activeModal = ActiveModal.NONE), hero, level, logs, floats, vfx, shakeAmt, advanceWorld = true, cb = cb)
                }
                when (item.artifactKind) {
                    ArtifactKind.CLOAK_OF_SHADOWS -> {
                        if (item.charges <= 0) {
                            cb.log("Your Cloak of Shadows is still recharging.", LogTone.NORMAL)
                        } else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs[BuffType.INVISIBLE] = 6
                            cb.sfx(Sfx.READ)
                            cb.log("You vanish into the shadows!", LogTone.POSITIVE)
                        }
                    }
                    ArtifactKind.DEAD_ROSE -> {
                        if (item.charges <= 0) {
                            cb.log("The Dead Rose needs more turns to gather souls.", LogTone.NORMAL)
                        } else {
                            val spawn = PathfindingAndFov.DIRS_8.firstOrNull {
                                val sx = hero.x + it.x; val sy = hero.y + it.y
                                level.inBounds(sx, sy) && level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
                            }
                            if (spawn == null) {
                                cb.log("No open tile beside you to summon a shade.", LogTone.WARNING)
                            } else {
                                hero.replaceAccessory(item.copy(charges = item.charges - 1))
                                val hp = 24 + hero.lvl * 4
                                level.mobs.add(
                                    MobInstance(
                                        GameCatalogs.newId(), MobKind.GHOUL,
                                        hero.x + spawn.x, hero.y + spawn.y,
                                        hp, hp, sleeping = false, alerted = true, allied = true
                                    )
                                )
                                cb.sfx(Sfx.READ)
                                cb.spawnVfx(VfxKind.SPARK, (hero.x + spawn.x).toFloat(), (hero.y + spawn.y).toFloat(), (hero.x + spawn.x).toFloat(), (hero.y + spawn.y).toFloat(), 0xFFB39DDB, 0.45f)
                                cb.log("The Dead Rose petals swirl! A ghostly shade rises to fight for you.", LogTone.HIGHLIGHT)
                            }
                        }
                    }
                    ArtifactKind.GOD_CROSS -> {
                        if (item.charges <= 0) {
                            cb.log("The God Cross is recharging its sacred light.", LogTone.NORMAL)
                        } else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            val shieldGain = 10 + hero.lvl * 2
                            hero.shield = (hero.shield + shieldGain).coerceAtMost(hero.maxHp * 2)
                            hero.buffs[BuffType.BLESSED] = 8
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 2 }.forEach { m ->
                                val smite = 6 + hero.lvl
                                m.hp -= smite; m.hitFlash = 1f
                                cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$smite", 0xFFFFD54F, true)
                                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                            }
                            cb.sfx(Sfx.LEVEL_UP)
                            cb.spawnVfx(VfxKind.SPARK, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFFD54F, 0.4f)
                            cb.log("The God Cross blazes! +$shieldGain shield & nearby foes are smitten.", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.HORN_OF_PLENTY -> {
                        if (item.charges <= 0) {
                            cb.log("The Horn of Plenty is still refilling.", LogTone.NORMAL)
                        } else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.hunger = (hero.hunger + 160f).coerceAtMost(450f)
                            hero.hp = (hero.hp + 6).coerceAtMost(hero.maxHp)
                            cb.sfx(Sfx.ITEM)
                            cb.log("You feast from the Horn of Plenty!", LogTone.POSITIVE)
                        }
                    }
                    ArtifactKind.SANDALS_OF_NATURE -> {
                        if (item.charges <= 0) {
                            cb.log("Your Sandals of Nature are still gathering roots.", LogTone.NORMAL)
                        } else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs[BuffType.BARKSKIN] = 10
                            hero.shield = (hero.shield + 6 + hero.lvl).coerceAtMost(hero.maxHp)
                            cb.sfx(Sfx.ITEM)
                            cb.log("Sturdy vines armor your stride with Barkskin!", LogTone.POSITIVE)
                        }
                    }
                    ArtifactKind.TALISMAN -> {
                        if (item.charges <= 0) {
                            cb.log("The Talisman of Foresight is still recharging.", LogTone.NORMAL)
                        } else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            var revealed = 0
                            for (dy in -4..4) for (dx in -4..4) {
                                val tx = hero.x + dx; val ty = hero.y + dy
                                if (level.inBounds(tx, ty)) {
                                    if (level.tileAt(tx, ty) == Tile.TRAP_HIDDEN) { level.setTile(tx, ty, Tile.TRAP_VISIBLE); revealed++ }
                                    if (level.tileAt(tx, ty) == Tile.SECRET_DOOR) { level.setTile(tx, ty, Tile.DOOR); revealed++ }
                                }
                            }
                            cb.sfx(Sfx.SECRET)
                            cb.log("Talisman reveals $revealed hidden secrets nearby.", LogTone.POSITIVE)
                        }
                    }
                    ArtifactKind.EYE_OF_YRAGRE -> {
                        if (item.charges <= 0) {
                            cb.log("The Eye of Yragre is still gathering its gaze.", LogTone.NORMAL)
                        } else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs[BuffType.MIND_VISION] = 30
                            hero.buffs[BuffType.BLESSED] = 15
                            hero.shield = (hero.shield + 45).coerceAtMost(hero.maxHp * 2)
                            cb.sfx(Sfx.ZAP)
                            cb.shake(0.8f)
                            val foes = level.mobs.filter { it.hp > 0 && !it.allied }
                            foes.forEach { m ->
                                val dmg = rng.nextInt(140, 260)
                                m.hp -= dmg
                                m.hitFlash = 1f
                                m.buffs[BuffType.BLIND] = 5
                                m.buffs[BuffType.VULNERABLE] = 8
                                cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFFFFB300, 0.42f)
                                cb.floatText(m.x.toFloat(), m.y.toFloat() - 0.3f, "YRAGRE -$dmg!", 0xFFFFD54F, true)
                                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                            }
                            cb.log("The Eye of Yragre pierces the castle, searing ${foes.size} foe(s)!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.FORBIDDEN_CTHULU -> {
                        if (item.charges <= 0) {
                            cb.log("The Forbidden Cthulu slumbers beneath the deep...", LogTone.NORMAL)
                        } else {
                            val spawn = PathfindingAndFov.DIRS_8.firstOrNull {
                                val sx = hero.x + it.x; val sy = hero.y + it.y
                                level.inBounds(sx, sy) && level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
                            } ?: PathfindingAndFov.DIRS_8.flatMap { d1 ->
                                PathfindingAndFov.DIRS_8.map { d2 -> GridPos(d1.x + d2.x, d1.y + d2.y) }
                            }.firstOrNull {
                                val sx = hero.x + it.x; val sy = hero.y + it.y
                                level.inBounds(sx, sy) && level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
                            }
                            if (spawn == null) {
                                cb.log("No space nearby to summon Big Cthulu.", LogTone.WARNING)
                            } else {
                                hero.replaceAccessory(item.copy(charges = item.charges - 1))
                                val cx = hero.x + spawn.x
                                val cy = hero.y + spawn.y
                                level.mobs.add(
                                    MobInstance(
                                        GameCatalogs.newId(), MobKind.CTHULU,
                                        cx, cy,
                                        MobKind.CTHULU.hp, MobKind.CTHULU.hp,
                                        sleeping = false, alerted = true, allied = true
                                    )
                                )
                                cb.sfx(Sfx.VICTORY)
                                cb.shake(1.1f)
                                cb.spawnVfx(VfxKind.BLAST, cx.toFloat(), cy.toFloat(), cx.toFloat(), cy.toFloat(), 0xFF00E676, 0.55f)
                                cb.floatText(cx.toFloat(), cy.toFloat() - 0.5f, "CTHULU RISES!", 0xFF00E676, true)
                                cb.log("The Forbidden Cthulu shatters the stones — BIG CTHULU answers your call!", LogTone.HIGHLIGHT)
                            }
                        }
                    }
                    ArtifactKind.VAMPIRE_FANG -> {
                        if (item.charges <= 0) cb.log("Vampire Fang is still recharging.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            val heal = (hero.maxHp * 0.25f).roundToInt().coerceAtLeast(10)
                            hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                            hero.buffs[BuffType.REGEN] = maxOf(hero.buffs[BuffType.REGEN] ?: 0, 8)
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 2 }.forEach { m ->
                                val d = 8 + hero.lvl
                                m.hp -= d; m.hitFlash = 1f; m.buffs[BuffType.BLEEDING] = 4
                                cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$d", 0xFFE53935, false)
                                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                            }
                            cb.sfx(Sfx.HIT); cb.log("Vampire Fang siphons life! +$heal HP & Regen.", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.PHOENIX_FEATHER -> {
                        if (item.charges <= 0) cb.log("Phoenix Feather cools before igniting again.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs.entries.removeAll { it.key.isNegative }
                            hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 12)
                            hero.shield = (hero.shield + 20 + hero.lvl).coerceAtMost(hero.maxHp * 2)
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 4 }.forEach { m ->
                                val d = 14 + hero.lvl * 2
                                m.hp -= d; m.hitFlash = 1f; m.buffs[BuffType.BURNING] = 6
                                cb.floatText(m.x.toFloat(), m.y.toFloat(), "FIRE -$d", 0xFFFF9100, true)
                                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                            }
                            cb.sfx(Sfx.LEVEL_UP); cb.spawnVfx(VfxKind.BLAST, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFFFF6D00, 0.45f)
                            cb.log("Phoenix Feather erupts in rebirth flames!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.STORM_COMPASS -> {
                        if (item.charges <= 0) cb.log("Storm Compass is still gathering charge.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 6)
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 3 }.take(4).forEach { m ->
                                val d = 10 + hero.lvl
                                m.hp -= d; m.hitFlash = 1f
                                cb.spawnVfx(VfxKind.BEAM, hero.x.toFloat(), hero.y.toFloat(), m.x.toFloat(), m.y.toFloat(), 0xFF00E5FF, 0.25f)
                                cb.floatText(m.x.toFloat(), m.y.toFloat(), "ZAP -$d", 0xFF80D8FF, false)
                                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                            }
                            cb.sfx(Sfx.ZAP); cb.log("Storm Compass calls crackling lightning & Haste!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.IRON_HEART -> {
                        if (item.charges <= 0) cb.log("Iron Heart is recharging.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            val sh = 25 + hero.lvl * 4
                            hero.shield = (hero.shield + sh).coerceAtMost(hero.maxHp * 2)
                            hero.buffs[BuffType.BARKSKIN] = maxOf(hero.buffs[BuffType.BARKSKIN] ?: 0, 12)
                            cb.sfx(Sfx.LEVEL_UP); cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$sh SHD", 0xFF5CE1E6, true)
                            cb.log("Iron Heart clangs shut! +$sh shield & Barkskin.", LogTone.POSITIVE)
                        }
                    }
                    ArtifactKind.SHADOW_LANTERN -> {
                        if (item.charges <= 0) cb.log("Shadow Lantern wick is dim.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs[BuffType.INVISIBLE] = maxOf(hero.buffs[BuffType.INVISIBLE] ?: 0, 7)
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 3 }.forEach { m ->
                                m.buffs[BuffType.BLIND] = 5
                            }
                            cb.sfx(Sfx.READ); cb.log("Shadow Lantern blinds nearby foes & conceals you!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.MIDAS_COIN -> {
                        if (item.charges <= 0) cb.log("Midas Coin awaits another fortune.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            val bonus = rng.nextInt(180, 361)
                            hero.gold += bonus
                            hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 10)
                            cb.sfx(Sfx.GOLD); cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+${bonus}g!", 0xFFFFD54F, true)
                            cb.log("Midas Coin glimmers! +$bonus gold & Blessed!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.CHRONO_HOURGLASS -> {
                        if (item.charges <= 0) cb.log("Chrono Hourglass sands are still falling.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 8)
                            hero.buffs[BuffType.FOCUS] = maxOf(hero.buffs[BuffType.FOCUS] ?: 0, 6)
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 4 }.forEach { m ->
                                m.buffs[BuffType.PARALYZED] = maxOf(m.buffs[BuffType.PARALYZED] ?: 0, 4)
                                m.buffs[BuffType.CHILL] = 6
                            }
                            cb.sfx(Sfx.SECRET); cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "TIME FREEZE!", 0xFF40C4FF, true)
                            cb.log("Chrono Hourglass halts nearby foes in time!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.CELESTIAL_CROWN -> {
                        if (item.charges <= 0) cb.log("Celestial Crown is still absorbing starlight.", LogTone.NORMAL)
                        else {
                            hero.replaceAccessory(item.copy(charges = item.charges - 1))
                            val heal = (hero.maxHp * 0.5f).roundToInt().coerceAtLeast(20)
                            hero.hp = (hero.hp + heal).coerceAtMost(hero.maxHp)
                            hero.shield = (hero.shield + 60).coerceAtMost(hero.maxHp * 2)
                            hero.buffs[BuffType.BLESSED] = 14
                            hero.buffs[BuffType.MIND_VISION] = 16
                            level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(GridPos(hero.x, hero.y)) <= 4 }.forEach { m ->
                                val d = 18 + hero.lvl * 2
                                m.hp -= d; m.hitFlash = 1f
                                cb.floatText(m.x.toFloat(), m.y.toFloat(), "CROWN -$d", 0xFFFFEA00, true)
                                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                            }
                            cb.sfx(Sfx.VICTORY); cb.shake(0.6f)
                            cb.log("Celestial Crown blazes! +$heal HP, +60 shield & radiant smite!", LogTone.HIGHLIGHT)
                        }
                    }
                    ArtifactKind.SPIRIT_BOW, ArtifactKind.HOLY_TOME -> {
                        if (item.artifactKind == ArtifactKind.HOLY_TOME && item.charges <= 0) {
                            cb.log("Your Holy Tome needs more turns to recharge.", LogTone.NORMAL)
                        } else {
                            return state.copy(
                                aimingItem = item,
                                activeModal = ActiveModal.NONE,
                                logs = (logs + LogEntry(++logCounter, "Tap an enemy to fire ${item.name}.", LogTone.HIGHLIGHT)).takeLast(40)
                            )
                        }
                    }
                    else -> cb.log("${item.name} grants its passive blessing while worn.", LogTone.NORMAL)
                }
            }
            ItemCategory.THROWN -> {
                return state.copy(
                    aimingItem = item,
                    activeModal = ActiveModal.NONE,
                    logs = (logs + LogEntry(++logCounter, "Tap an enemy to throw ${item.name}.", LogTone.HIGHLIGHT)).takeLast(40)
                )
            }
            ItemCategory.WAND -> {
                if (item.charges <= 0) {
                    cb.log("${item.name} is drained of charges. Wait for it to recharge!", LogTone.WARNING)
                } else {
                    return state.copy(
                        aimingItem = item,
                        activeModal = ActiveModal.NONE,
                        logs = (logs + LogEntry(++logCounter, "Tap an enemy or tile to zap ${item.name}.", LogTone.HIGHLIGHT)).takeLast(40)
                    )
                }
            }
            ItemCategory.MISC -> {
                when (item.defId) {
                    "tp_boss_world", "tp_enemy_world", "tp_farm_world" -> {
                        val destDepth = when (item.defId) {
                            "tp_boss_world" -> 101
                            "tp_enemy_world" -> 102
                            else -> 103
                        }
                        val updatedVisited = state.visitedLevels + (level.depth to level)
                        val destLevel = updatedVisited[destDepth] ?: when (destDepth) {
                            101 -> LevelGenerator.generateBossWorld()
                            102 -> LevelGenerator.generateEnemyWorld(rng)
                            else -> LevelGenerator.generateFarmWorld(rng)
                        }
                        hero.x = destLevel.entrance.x
                        hero.y = destLevel.entrance.y
                        hero.visualX = hero.x.toFloat()
                        hero.visualY = hero.y.toFloat()
                        hero.lungeAge = 0f
                        PathfindingAndFov.computeFov(destLevel, hero.x, hero.y, hero.viewDistance() + 6)
                        cb.sfx(Sfx.STAIRS)
                        val worldName = when (destDepth) {
                            101 -> "Boss World"
                            102 -> "Enemy World"
                            else -> "Farm World"
                        }
                        cb.log("Teleported to $worldName! Use the stairs up anytime to return to Floor 98.", LogTone.HIGHLIGHT)
                        return state.copy(
                            hero = hero, level = destLevel,
                            activeModal = ActiveModal.NONE,
                            floatingTexts = emptyList(), vfx = emptyList(), movePath = emptyList(),
                            bossOnFloor = destLevel.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 },
                            visitedLevels = updatedVisited + (destDepth to destLevel),
                            logs = logs.takeLast(40),
                            cameraResetToken = state.cameraResetToken + 1,
                            renderTick = state.renderTick + 1
                        )
                    }
                    "ally_spawner" -> {
                        if (item.charges <= 0) {
                            cb.log("Ally Spawner is out of charges!", LogTone.WARNING)
                        } else {
                            val spawn = PathfindingAndFov.DIRS_8.firstOrNull {
                                val sx = hero.x + it.x; val sy = hero.y + it.y
                                level.inBounds(sx, sy) && level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
                            }
                            if (spawn == null) {
                                cb.log("No open tile beside you to spawn an ally.", LogTone.WARNING)
                            } else {
                                val allyPool = listOf(
                                    MobKind.ALLY_WARRIOR, MobKind.ALLY_MAGE, MobKind.ALLY_ROGUE,
                                    MobKind.ALLY_HUNTRESS, MobKind.ALLY_DUELIST, MobKind.ALLY_CLERIC,
                                    MobKind.ALLY_BLOXY, MobKind.ALLY_MIKU
                                )
                                val kind = allyPool[rng.nextInt(allyPool.size)]
                                val idx = hero.backpack.indexOfFirst { it.id == item.id }
                                if (idx >= 0) hero.backpack[idx] = item.copy(charges = item.charges - 1)
                                level.mobs.add(
                                    MobInstance(
                                        GameCatalogs.newId(), kind,
                                        hero.x + spawn.x, hero.y + spawn.y,
                                        kind.hp, kind.hp, sleeping = false, alerted = true, allied = true
                                    )
                                )
                                cb.sfx(Sfx.LEVEL_UP)
                                cb.spawnVfx(VfxKind.SPARK, (hero.x + spawn.x).toFloat(), (hero.y + spawn.y).toFloat(), (hero.x + spawn.x).toFloat(), (hero.y + spawn.y).toFloat(), 0xFF4FE37A, 0.4f)
                                cb.log("Spawned ${kind.displayName} to fight beside you!", LogTone.POSITIVE)
                            }
                        }
                    }
                    "merchant_beacon" -> {
                        if (item.charges <= 0) {
                            cb.log("This Merchant's Beacon has no sales left.", LogTone.WARNING)
                        } else {
                            cb.sfx(Sfx.CLICK)
                            return state.copy(
                                activeModal = ActiveModal.SELL_BEACON,
                                activeBeaconId = item.id,
                                logs = (logs + LogEntry(++logCounter, "Merchant's Beacon opened (${item.charges}/${item.maxCharges} sales remaining).", LogTone.HIGHLIGHT)).takeLast(40),
                                renderTick = state.renderTick + 1
                            )
                        }
                    }
                    "repair_tool" -> {
                        val arm = hero.armor
                        val wep = hero.weapon
                        val armorNeedsRepair = arm != null && arm.durability < arm.maxDurability
                        val weaponNeedsRepair = wep != null && wep.durability < wep.maxDurability
                        when {
                            arm == null && wep == null -> cb.log("You have no weapon or armor equipped to repair.", LogTone.WARNING)
                            !armorNeedsRepair && !weaponNeedsRepair -> cb.log("Your equipped gear is already at full durability!", LogTone.NORMAL)
                            else -> {
                                val repairedNames = mutableListOf<String>()
                                if (weaponNeedsRepair && wep != null) {
                                    hero.weapon = wep.copy(durability = wep.maxDurability)
                                    repairedNames.add(wep.name)
                                }
                                if (armorNeedsRepair && arm != null) {
                                    hero.armor = arm.copy(durability = arm.maxDurability)
                                    repairedNames.add(arm.name)
                                }
                                consumeBackpackItem(hero, item)
                                cb.sfx(Sfx.LEVEL_UP)
                                cb.spawnVfx(VfxKind.HEAL, hero.x.toFloat(), hero.y.toFloat(), hero.x.toFloat(), hero.y.toFloat(), 0xFF29B6F6, 0.45f)
                                cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.35f, "REPAIRED!", 0xFF29B6F6, true)
                                cb.log("You repaired your ${repairedNames.joinToString(" & ")} to 100% durability!", LogTone.POSITIVE)
                            }
                        }
                    }
                    else -> cb.log("Nothing happens.", LogTone.NORMAL)
                }
            }
            else -> {
                // Mage staff fires zap if used from quickslot!
                if (item.artifactKind == ArtifactKind.MAGE_STAFF && item.charges > 0) {
                    return state.copy(
                        aimingItem = item,
                        activeModal = ActiveModal.NONE,
                        logs = (logs + LogEntry(++logCounter, "Tap a target to fire Magic Missile.", LogTone.HIGHLIGHT)).takeLast(40)
                    )
                }
                return equipItem(state, item)
            }
        }

        val updated = state.copy(
            identifiedPotions = idPots,
            identifiedScrolls = idScrs,
            pendingScroll = null,
            activeModal = ActiveModal.NONE
        )
        return finalizeTurn(updated, hero, level, logs, floats, vfx, 0f, advanceWorld = true, cb = cb)
    }

    private fun fireRangedItem(
        state: GameUiState,
        aimItem: ItemInstance,
        target: GridPos,
        logs: MutableList<LogEntry>,
        floats: MutableList<FloatingText>,
        vfx: MutableList<VisualEffect>,
        cb: EngineCallbacks
    ): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        val impact = PathfindingAndFov.traceBallistica(level, hero.x, hero.y, target.x, target.y, stopAtMob = true)
        val mob = level.mobAt(impact.x, impact.y)

        val projColor = when {
            aimItem.category == ItemCategory.WAND -> aimItem.wandKind?.colorHex ?: 0xFF53A8FF
            aimItem.defId == "baller_red_ball" -> 0xFFFF2222
            aimItem.artifactKind == ArtifactKind.MAGE_STAFF -> 0xFF53A8FF
            aimItem.artifactKind == ArtifactKind.HOLY_TOME -> 0xFFFFD54F
            aimItem.artifactKind == ArtifactKind.SPIRIT_BOW -> 0xFF4FE37A
            aimItem.potionKind == PotionKind.LIQUID_FLAME -> 0xFFFF6D00
            aimItem.potionKind == PotionKind.FROST -> 0xFF29B6F6
            else -> 0xFFD9CEBA
        }
        val fxKind = when {
            aimItem.wandKind == WandKind.DISINTEGRATION || aimItem.wandKind == WandKind.LIGHTNING || aimItem.wandKind == WandKind.PRISMATIC_LIGHT -> VfxKind.BEAM
            else -> VfxKind.PROJECTILE
        }
        cb.spawnVfx(fxKind, hero.x.toFloat(), hero.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.25f)
        cb.sfx(Sfx.ZAP)

        if (aimItem.category == ItemCategory.WAND) {
            val wk = aimItem.wandKind ?: WandKind.MAGIC_MISSILE
            val idx = hero.backpack.indexOfFirst { it.id == aimItem.id }
            val updatedWand = aimItem.copy(charges = (aimItem.charges - 1).coerceAtLeast(0), identified = true, curseKnown = true)
            if (idx >= 0) hero.backpack[idx] = updatedWand
            val lvl = updatedWand.level.coerceAtLeast(0)
            val baseDmg = rng.nextInt(4 + lvl * 2 + hero.lvl / 2, 11 + lvl * 4 + hero.lvl)
            when (wk) {
                WandKind.MAGIC_MISSILE -> {
                    if (mob != null && !mob.allied) {
                        mob.hp -= baseDmg; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$baseDmg", projColor, true)
                        cb.log("${wk.title} blasts ${mob.kind.displayName} for $baseDmg!", LogTone.POSITIVE)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                }
                WandKind.LIGHTNING -> {
                    val waterBonus = if (level.tileAt(impact.x, impact.y) == Tile.WATER) 1.5f else 1f
                    val dmg = (baseDmg * waterBonus).roundToInt()
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.3f)
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 2 }.take(3).forEach { m ->
                        val hit = if (m.id == mob?.id) dmg else (dmg * 0.7f).roundToInt().coerceAtLeast(1)
                        m.hp -= hit; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$hit", projColor, true)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    cb.log("Arcs of lightning crackle through your foes!", LogTone.HIGHLIGHT)
                }
                WandKind.FIREBLAST -> {
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
                    for (dy in -1..1) for (dx in -1..1) {
                        val tx = impact.x + dx; val ty = impact.y + dy
                        if (level.inBounds(tx, ty) && level.tileAt(tx, ty) == Tile.HIGH_GRASS) level.setTile(tx, ty, Tile.EMBERS)
                    }
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 1 }.forEach { m ->
                        m.hp -= baseDmg; m.buffs[BuffType.BURNING] = 5; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$baseDmg", projColor, true)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    cb.log("A roaring fireblast erupts!", LogTone.HIGHLIGHT)
                }
                WandKind.FROST -> {
                    val dmg = if (level.tileAt(impact.x, impact.y) == Tile.WATER) (baseDmg * 1.4f).roundToInt() else baseDmg
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.3f)
                    if (mob != null && !mob.allied) {
                        mob.hp -= dmg; mob.buffs[BuffType.FROZEN] = 3; mob.buffs[BuffType.CHILL] = 6; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg ❄", projColor, true)
                        cb.log("${wk.title} chills ${mob.kind.displayName} for $dmg!", LogTone.POSITIVE)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                }
                WandKind.DISINTEGRATION -> {
                    val dmg = (baseDmg * 1.35f).roundToInt()
                    val stepX = (impact.x - hero.x).coerceIn(-1, 1)
                    val stepY = (impact.y - hero.y).coerceIn(-1, 1)
                    var cx = hero.x; var cy = hero.y
                    var hitAny = false
                    repeat(7) {
                        if (stepX == 0 && stepY == 0) return@repeat
                        cx += stepX; cy += stepY
                        if (!level.inBounds(cx, cy)) return@repeat
                        val m = level.mobAt(cx, cy)
                        if (m != null && !m.allied && m.hp > 0) {
                            hitAny = true
                            m.hp -= dmg; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                            cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$dmg", projColor, true)
                            if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                        }
                    }
                    if (!hitAny && mob != null && !mob.allied) {
                        mob.hp -= dmg; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.log("A piercing crimson beam tears across the hall!", LogTone.HIGHLIGHT)
                }
                WandKind.PRISMATIC_LIGHT -> {
                    for (dy in -2..2) for (dx in -2..2) {
                        val tx = impact.x + dx; val ty = impact.y + dy
                        if (level.inBounds(tx, ty)) {
                            if (level.tileAt(tx, ty) == Tile.TRAP_HIDDEN) level.setTile(tx, ty, Tile.TRAP_VISIBLE)
                            if (level.tileAt(tx, ty) == Tile.SECRET_DOOR) level.setTile(tx, ty, Tile.DOOR)
                        }
                    }
                    if (mob != null && !mob.allied) {
                        mob.hp -= baseDmg; mob.buffs[BuffType.BLIND] = 5; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$baseDmg", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.log("Radiant prismatic light blinds foes and reveals secrets!", LogTone.POSITIVE)
                }
                WandKind.CORROSION -> {
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 1 }.forEach { m ->
                        val hit = (baseDmg * 0.8f).roundToInt().coerceAtLeast(3)
                        m.hp -= hit; m.buffs[BuffType.OOZE] = 6; m.buffs[BuffType.POISON] = 6; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$hit", projColor, false)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    cb.log("Caustic acid coats nearby enemies!", LogTone.POSITIVE)
                }
                WandKind.REGROWTH -> {
                    for (dy in -1..1) for (dx in -1..1) {
                        val tx = impact.x + dx; val ty = impact.y + dy
                        if (level.inBounds(tx, ty) && level.tileAt(tx, ty) == Tile.FLOOR) level.setTile(tx, ty, Tile.HIGH_GRASS)
                    }
                    if (mob != null && !mob.allied) {
                        mob.buffs[BuffType.CRIPPLED] = 5; mob.hp -= (baseDmg / 2).coerceAtLeast(2); mob.hitFlash = 1f; mob.alerted = true
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "ROOTED", projColor, false)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.log("Lush tall grass erupts and tangles foes in vines!", LogTone.POSITIVE)
                }
                WandKind.BLAST_WAVE -> {
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 1 }.forEach { m ->
                        m.hp -= baseDmg; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        val dx = (m.x - hero.x).coerceIn(-1, 1)
                        val dy = (m.y - hero.y).coerceIn(-1, 1)
                        val nx = m.x + dx; val ny = m.y + dy
                        if (level.inBounds(nx, ny) && level.tileAt(nx, ny).passable && level.mobAt(nx, ny) == null) {
                            m.x = nx; m.y = ny
                        }
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$baseDmg", projColor, true)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    cb.log("A concussive shockwave blasts enemies away!", LogTone.HIGHLIGHT)
                }
                WandKind.WARDING -> {
                    val shieldGain = 6 + lvl * 3
                    hero.shield += shieldGain
                    if (mob != null && !mob.allied) {
                        mob.hp -= baseDmg; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$baseDmg", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "+$shieldGain SHD", 0xFF5CE1E6, false)
                    cb.log("Arcane ward strikes and grants +$shieldGain shield!", LogTone.POSITIVE)
                }
                WandKind.VAMPIRIC -> {
                    if (mob != null && !mob.allied) {
                        val steal = (baseDmg * 0.4f).roundToInt().coerceAtLeast(3)
                        mob.hp -= baseDmg; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        hero.hp = (hero.hp + steal).coerceAtMost(hero.maxHp)
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$baseDmg", projColor, true)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.3f, "+$steal HP", 0xFF4FE37A, false)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.log("Crimson energy drains vitality into you!", LogTone.POSITIVE)
                }
                WandKind.CHRONO -> {
                    if (mob != null && !mob.allied) {
                        mob.hp -= baseDmg; mob.buffs[BuffType.CHILL] = 6; mob.buffs[BuffType.PARALYZED] = 3
                        mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "FREEZE -$baseDmg", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    hero.buffs[BuffType.HASTE] = maxOf(hero.buffs[BuffType.HASTE] ?: 0, 4)
                    cb.log("Time twists around the target, halting it while hastening you!", LogTone.HIGHLIGHT)
                }
                WandKind.SOLAR -> {
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 1 }.forEach { m ->
                        val hit = (baseDmg * 1.1f).roundToInt()
                        m.hp -= hit; m.buffs[BuffType.BURNING] = 5; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$hit", projColor, true)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    hero.buffs[BuffType.BLESSED] = maxOf(hero.buffs[BuffType.BLESSED] ?: 0, 5)
                    cb.log("Blazing solar radiance scorches foes & blesses you!", LogTone.HIGHLIGHT)
                }
                WandKind.GRAVITY -> {
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 2 }.forEach { m ->
                        m.hp -= baseDmg; m.buffs[BuffType.VULNERABLE] = 5; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        val px = m.x + (impact.x - m.x).coerceIn(-1, 1)
                        val py = m.y + (impact.y - m.y).coerceIn(-1, 1)
                        if (level.inBounds(px, py) && level.tileAt(px, py).passable && level.mobAt(px, py) == null) { m.x = px; m.y = py }
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$baseDmg", projColor, true)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    cb.log("A gravity well drags enemies inward!", LogTone.HIGHLIGHT)
                }
                WandKind.SHADOW -> {
                    if (mob != null && !mob.allied) {
                        mob.hp -= baseDmg; mob.buffs[BuffType.HEX] = 6; mob.buffs[BuffType.BLIND] = 5; mob.buffs[BuffType.TERROR] = 3
                        mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "CURSE -$baseDmg", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.log("Shadow bolts shroud the target in darkness and fear!", LogTone.POSITIVE)
                }
                WandKind.THUNDER -> {
                    cb.shake(0.35f)
                    cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
                    level.mobs.filter { it.hp > 0 && !it.allied && GridPos(it.x, it.y).chebyshev(impact) <= 2 }.forEach { m ->
                        val hit = (baseDmg * 0.9f).roundToInt().coerceAtLeast(3)
                        m.hp -= hit; m.buffs[BuffType.PARALYZED] = 2; m.hitFlash = 1f; m.alerted = true; m.sleeping = false
                        cb.floatText(m.x.toFloat(), m.y.toFloat(), "-$hit", projColor, true)
                        if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
                    }
                    cb.log("A booming thunderclap rocks the dungeon!", LogTone.HIGHLIGHT)
                }
                WandKind.CRYSTAL -> {
                    if (mob != null && !mob.allied) {
                        val hit = (baseDmg * 1.15f).roundToInt()
                        mob.hp -= hit; mob.buffs[BuffType.BLEEDING] = 6; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$hit", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    cb.log("Razor quartz crystals slice deep!", LogTone.POSITIVE)
                }
                WandKind.NECRO -> {
                    if (mob != null && !mob.allied) {
                        mob.hp -= baseDmg; mob.buffs[BuffType.HEX] = 4; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                        cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$baseDmg", projColor, true)
                        if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                    }
                    if (rng.nextFloat() < 0.55f) {
                        val spawn = PathfindingAndFov.DIRS_8.firstOrNull {
                            val sx = impact.x + it.x; val sy = impact.y + it.y
                            level.inBounds(sx, sy) && level.tileAt(sx, sy).passable && level.mobAt(sx, sy) == null
                        }
                        if (spawn != null) {
                            val hp = 26 + hero.lvl * 4
                            level.mobs.add(MobInstance(GameCatalogs.newId(), MobKind.GHOUL, impact.x + spawn.x, impact.y + spawn.y, hp, hp, sleeping = false, alerted = true, allied = true))
                            cb.log("A spectral shade rises to fight for you!", LogTone.HIGHLIGHT)
                        }
                    }
                }
            }
        } else if (aimItem.artifactKind == ArtifactKind.MAGE_STAFF) {
            hero.weapon = hero.weapon?.let { it.copy(charges = (it.charges - 1).coerceAtLeast(0)) }
            if (mob != null) {
                val dmg = rng.nextInt(4 + hero.lvl, 9 + hero.lvl * 2 + (hero.weapon?.level ?: 0) * 3)
                mob.hp -= dmg; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg", 0xFF53A8FF, true)
                cb.log("Magic Missile strikes ${mob.kind.displayName} for $dmg!", LogTone.POSITIVE)
                if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
            }
        } else if (aimItem.artifactKind == ArtifactKind.HOLY_TOME) {
            hero.replaceAccessory(aimItem.copy(charges = (aimItem.charges - 1).coerceAtLeast(0)))
            if (mob != null) {
                val dmg = rng.nextInt(5 + hero.lvl, 11 + hero.lvl)
                mob.hp -= dmg; mob.buffs[BuffType.VULNERABLE] = 5; mob.alerted = true; mob.sleeping = false
                cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "-$dmg", 0xFFFFD54F, true)
                cb.log("Guiding Light sears ${mob.kind.displayName} for $dmg!", LogTone.HIGHLIGHT)
                if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
            }
        } else if (aimItem.category == ItemCategory.POTION) {
            consumeBackpackItem(hero, aimItem)
            cb.spawnVfx(VfxKind.BLAST, impact.x.toFloat(), impact.y.toFloat(), impact.x.toFloat(), impact.y.toFloat(), projColor, 0.35f)
            level.mobs.filter { it.hp > 0 && GridPos(it.x, it.y).chebyshev(impact) <= 1 }.forEach { m ->
                when (aimItem.potionKind) {
                    PotionKind.LIQUID_FLAME -> { m.buffs[BuffType.BURNING] = 6; m.hp -= rng.nextInt(6, 14) }
                    PotionKind.FROST -> { m.buffs[BuffType.FROZEN] = 4; m.buffs[BuffType.CHILL] = 6 }
                    PotionKind.TOXIC_GAS -> m.buffs[BuffType.POISON] = 7
                    PotionKind.PARALYTIC_GAS -> m.buffs[BuffType.PARALYZED] = 4
                    else -> {}
                }
                if (m.hp <= 0) handleMobDeath(hero, m, level, state.stats, cb)
            }
            cb.log("The ${aimItem.name} shatters on impact!", LogTone.HIGHLIGHT)
        } else {
            // Spirit Bow or Thrown weapon
            if (aimItem.category == ItemCategory.THROWN) consumeBackpackItem(hero, aimItem)
            if (mob != null) {
                val res = CombatAndItems.rollHeroAttack(hero, mob, aimItem, rng, level)
                if (res.hit) {
                    mob.hp -= res.damage; mob.hitFlash = 1f; mob.alerted = true; mob.sleeping = false
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "${res.damage}", projColor, res.isCrit)
                    cb.log("${aimItem.name} hits ${mob.kind.displayName} for ${res.damage}!", LogTone.POSITIVE)
                    if (mob.hp <= 0) handleMobDeath(hero, mob, level, state.stats, cb)
                } else {
                    cb.floatText(mob.x.toFloat(), mob.y.toFloat(), "MISS", 0xFF9EA6BA, false)
                }
            }
        }
        return finalizeTurn(state.copy(aimingItem = null), hero, level, logs, floats, vfx, 0f, advanceWorld = true, cb = cb)
    }

    fun equipItem(state: GameUiState, item: ItemInstance): GameUiState {
        val hero = state.hero ?: return state
        val logs = state.logs.toMutableList()
        if (hero.weapon?.cursed == true && item.category == ItemCategory.WEAPON) {
            logs.add(LogEntry(++logCounter, "Your cursed weapon is bound to your hand!", LogTone.NEGATIVE))
            return state.copy(logs = logs.takeLast(40), activeModal = ActiveModal.NONE)
        }
        if (hero.armor?.cursed == true && item.category == ItemCategory.ARMOR) {
            logs.add(LogEntry(++logCounter, "Your cursed armor cannot be removed!", LogTone.NEGATIVE))
            return state.copy(logs = logs.takeLast(40), activeModal = ActiveModal.NONE)
        }

        val identifiedItem = item.copy(curseKnown = true)
        when (item.category) {
            ItemCategory.WEAPON -> {
                hero.backpack.removeAll { it.id == item.id }
                hero.weapon?.let { hero.backpack.add(it) }
                hero.weapon = identifiedItem
                logs.add(LogEntry(++logCounter, "Equipped ${identifiedItem.displayName()}.", if (identifiedItem.cursed) LogTone.NEGATIVE else LogTone.POSITIVE))
            }
            ItemCategory.ARMOR -> {
                hero.backpack.removeAll { it.id == item.id }
                val keepSeal = hero.armor?.brokenSealAttached == true
                hero.armor?.let { hero.backpack.add(it.copy(brokenSealAttached = false)) }
                hero.armor = identifiedItem.copy(brokenSealAttached = keepSeal || identifiedItem.brokenSealAttached)
                logs.add(LogEntry(++logCounter, "Equipped ${identifiedItem.displayName()}.", if (identifiedItem.cursed) LogTone.NEGATIVE else LogTone.POSITIVE))
            }
            ItemCategory.RING, ItemCategory.ARTIFACT -> {
                hero.backpack.removeAll { it.id == item.id }
                when {
                    hero.accessory1 == null -> hero.accessory1 = identifiedItem
                    hero.accessory2 == null -> hero.accessory2 = identifiedItem
                    hero.accessory1?.cursed != true -> {
                        hero.accessory1?.let { hero.backpack.add(it) }
                        hero.accessory1 = identifiedItem
                    }
                    hero.accessory2?.cursed != true -> {
                        hero.accessory2?.let { hero.backpack.add(it) }
                        hero.accessory2 = identifiedItem
                    }
                    else -> {
                        hero.backpack.add(item)
                        logs.add(LogEntry(++logCounter, "Both accessory slots are bound by curses!", LogTone.NEGATIVE))
                        return state.copy(logs = logs.takeLast(40), activeModal = ActiveModal.NONE)
                    }
                }
                logs.add(LogEntry(++logCounter, "Equipped ${identifiedItem.displayName()}.", if (identifiedItem.cursed) LogTone.NEGATIVE else LogTone.POSITIVE))
            }
            else -> {}
        }
        soundHandler?.invoke(Sfx.ITEM)
        return state.copy(
            hero = hero,
            logs = logs.takeLast(40),
            activeModal = ActiveModal.NONE,
            discoveredDefIds = discoverItems(state.discoveredDefIds + identifiedItem.defId, hero),
            renderTick = state.renderTick + 1
        )
    }

    fun unequipItem(state: GameUiState, item: ItemInstance): GameUiState {
        val hero = state.hero ?: return state
        val logs = state.logs.toMutableList()
        if (item.cursed) {
            logs.add(LogEntry(++logCounter, "${item.name} is cursed and cannot be removed!", LogTone.NEGATIVE))
            return state.copy(logs = logs.takeLast(40), activeModal = ActiveModal.NONE, renderTick = state.renderTick + 1)
        }
        when {
            hero.weapon?.id == item.id -> { hero.weapon = null; hero.backpack.add(item) }
            hero.armor?.id == item.id -> { hero.armor = null; hero.backpack.add(item) }
            hero.accessory1?.id == item.id -> { hero.accessory1 = null; hero.backpack.add(item) }
            hero.accessory2?.id == item.id -> { hero.accessory2 = null; hero.backpack.add(item) }
        }
        logs.add(LogEntry(++logCounter, "Unequipped ${item.displayName()}.", LogTone.NORMAL))
        soundHandler?.invoke(Sfx.ITEM)
        return state.copy(hero = hero, logs = logs.takeLast(40), activeModal = ActiveModal.INVENTORY, renderTick = state.renderTick + 1)
    }

    fun dropItem(state: GameUiState, item: ItemInstance): GameUiState {
        val hero = state.hero ?: return state
        val level = state.level ?: return state
        hero.backpack.removeAll { it.id == item.id }
        val pos = GridPos(hero.x, hero.y)
        val existing = level.heaps[pos]
        val list = (existing?.items ?: emptyList()) + item
        level.heaps[pos] = Heap(pos, list)
        val logs = state.logs + LogEntry(++logCounter, "Dropped ${item.displayName()}.", LogTone.NORMAL)
        return state.copy(hero = hero, level = level, logs = logs.takeLast(40), activeModal = ActiveModal.NONE, renderTick = state.renderTick + 1)
    }

    fun pinQuickslot(state: GameUiState, item: ItemInstance, slot: Int): GameUiState {
        val hero = state.hero ?: return state
        if (slot !in 0..3) return state
        hero.quickslots[slot] = item.id
        return state.copy(hero = hero, activeModal = ActiveModal.NONE, renderTick = state.renderTick + 1)
    }

    fun brewAlchemy(state: GameUiState): GameUiState {
        val hero = state.hero ?: return state
        val skin = hero.backpack.firstOrNull { it.category == ItemCategory.WATERSKIN }
        if (skin != null && skin.charges >= 5) {
            val idx = hero.backpack.indexOf(skin)
            hero.backpack[idx] = skin.copy(charges = skin.charges - 5)
            val heal = GameCatalogs.createPotion(PotionKind.HEALING, identified = true)
            addToBackpack(hero, heal)
            soundHandler?.invoke(Sfx.LEVEL_UP)
            return state.copy(
                hero = hero,
                activeModal = ActiveModal.NONE,
                logs = (state.logs + LogEntry(++logCounter, "Brewed a Potion of Healing from 5 dewdrops!", LogTone.POSITIVE)).takeLast(40),
                renderTick = state.renderTick + 1
            )
        }
        return state.copy(
            logs = (state.logs + LogEntry(++logCounter, "Need 5 dewdrops in your waterskin to brew Healing.", LogTone.WARNING)).takeLast(40),
            renderTick = state.renderTick + 1
        )
    }

    fun openShop(state: GameUiState, depth: Int, isTravelling: Boolean = false): GameUiState {
        val shopKey = "${depth}_${if (isTravelling) "trav" else "perm"}"
        val existing = state.shopStocks[shopKey]
        val stock = existing ?: if (depth == 98 && !isTravelling) {
            listOf(
                GameCatalogs.createBossWorldTeleporter(),
                GameCatalogs.createEnemyWorldTeleporter(),
                GameCatalogs.createFarmWorldTeleporter(),
                GameCatalogs.createAllySpawner(10),
                GameCatalogs.createWorldbreakerBlade(),
                GameCatalogs.createVoidSovereignScythe(),
                GameCatalogs.createNoobGodHammer(),
                GameCatalogs.createForbiddenTitanArmor(),
                GameCatalogs.createEyeOfYragre(),
                GameCatalogs.createForbiddenCthulu(),
                GameCatalogs.createPotion(PotionKind.HEALING, identified = true, qty = 25).copy(price = 25_000)
            )
        } else {
            GameCatalogs.generateRandomizedShopStock(depth, isTravelling, rng)
        }
        return state.copy(
            shopItems = stock,
            activeShopKey = shopKey,
            shopIsTravelling = isTravelling,
            shopModeSell = false,
            shopStocks = state.shopStocks + (shopKey to stock),
            activeModal = ActiveModal.SHOP,
            renderTick = state.renderTick + 1
        )
    }

    fun buyShopItem(state: GameUiState, item: ItemInstance): GameUiState {
        val hero = state.hero ?: return state
        val cost = item.price.coerceAtLeast(35)
        if (hero.gold < cost) {
            return state.copy(logs = (state.logs + LogEntry(++logCounter, "Not enough gold ($cost needed).", LogTone.WARNING)).takeLast(40))
        }
        if (!addToBackpack(hero, item)) {
            return state.copy(logs = (state.logs + LogEntry(++logCounter, "Backpack is full!", LogTone.WARNING)).takeLast(40))
        }
        hero.gold -= cost
        soundHandler?.invoke(Sfx.GOLD)
        val remaining = state.shopItems.filterNot { it.id == item.id }
        val updatedStocks = if (state.activeShopKey != null) {
            state.shopStocks + (state.activeShopKey to remaining)
        } else state.shopStocks
        return state.copy(
            hero = hero,
            shopItems = remaining,
            shopStocks = updatedStocks,
            discoveredDefIds = discoverItems(state.discoveredDefIds + item.defId, hero),
            logs = (state.logs + LogEntry(++logCounter, "Bought ${item.displayName()} for ${cost}g.", LogTone.POSITIVE)).takeLast(40),
            renderTick = state.renderTick + 1
        )
    }

    fun sellItemWithBeacon(state: GameUiState, item: ItemInstance): GameUiState {
        val hero = state.hero ?: return state
        val beaconId = state.activeBeaconId ?: return state
        val beaconIdx = hero.backpack.indexOfFirst { it.id == beaconId && it.defId == "merchant_beacon" }
        if (beaconIdx < 0) {
            return state.copy(activeModal = ActiveModal.NONE, activeBeaconId = null)
        }
        if (item.id == beaconId) {
            return state.copy(logs = (state.logs + LogEntry(++logCounter, "Cannot sell the active Merchant's Beacon.", LogTone.WARNING)).takeLast(40))
        }
        if (item.category in listOf(ItemCategory.GOLD, ItemCategory.AMULET, ItemCategory.WATERSKIN)) {
            return state.copy(logs = (state.logs + LogEntry(++logCounter, "Cannot sell ${item.displayName()}.", LogTone.WARNING)).takeLast(40))
        }
        val itemIdx = hero.backpack.indexOfFirst { it.id == item.id }
        if (itemIdx < 0) return state

        val curItem = hero.backpack[itemIdx]
        val payout = GameCatalogs.sellValue(curItem)
        if (curItem.quantity > 1) {
            hero.backpack[itemIdx] = curItem.copy(quantity = curItem.quantity - 1)
        } else {
            hero.backpack.removeAt(itemIdx)
        }
        hero.gold += payout
        state.stats.goldCollected += payout
        val newBadges = if (hero.gold >= 500 && "rich_500" !in state.badges) {
            badgeHandler?.invoke("rich_500")
            state.badges + "rich_500"
        } else state.badges

        val updatedBeaconIdx = hero.backpack.indexOfFirst { it.id == beaconId && it.defId == "merchant_beacon" }
        val newLogs = state.logs.toMutableList()
        newLogs.add(LogEntry(++logCounter, "Sold ${curItem.name} via Beacon for +${payout}g.", LogTone.POSITIVE))
        soundHandler?.invoke(Sfx.GOLD)

        var nextModal = ActiveModal.SELL_BEACON
        var nextBeaconId: Long? = beaconId
        if (updatedBeaconIdx >= 0) {
            val beacon = hero.backpack[updatedBeaconIdx]
            val remainingCharges = beacon.charges - 1
            if (remainingCharges <= 0) {
                hero.backpack.removeAt(updatedBeaconIdx)
                for (i in hero.quickslots.indices) {
                    if (hero.quickslots[i] == beaconId) hero.quickslots[i] = null
                }
                newLogs.add(LogEntry(++logCounter, "Your Merchant's Beacon fades away after ${beacon.maxCharges} sales!", LogTone.HIGHLIGHT))
                nextModal = ActiveModal.NONE
                nextBeaconId = null
            } else {
                hero.backpack[updatedBeaconIdx] = beacon.copy(charges = remainingCharges)
            }
        }
        return state.copy(
            hero = hero,
            badges = newBadges,
            activeModal = nextModal,
            activeBeaconId = nextBeaconId,
            logs = newLogs.takeLast(40),
            renderTick = state.renderTick + 1
        )
    }

    fun sellItemAtShop(state: GameUiState, item: ItemInstance, sellAll: Boolean = false): GameUiState {
        val hero = state.hero ?: return state
        if (item.category in listOf(ItemCategory.GOLD, ItemCategory.AMULET, ItemCategory.WATERSKIN)) {
            return state.copy(logs = (state.logs + LogEntry(++logCounter, "Cannot sell ${item.displayName()}.", LogTone.WARNING)).takeLast(40))
        }
        val idx = hero.backpack.indexOfFirst { it.id == item.id }
        if (idx < 0) return state
        val cur = hero.backpack[idx]
        val qtySold = if (sellAll) cur.quantity else 1
        val unitVal = GameCatalogs.sellValue(cur)
        val payout = unitVal * qtySold
        if (cur.quantity > qtySold) {
            hero.backpack[idx] = cur.copy(quantity = cur.quantity - qtySold)
        } else {
            hero.backpack.removeAt(idx)
            for (i in hero.quickslots.indices) {
                if (hero.quickslots[i] == cur.id) hero.quickslots[i] = null
            }
        }
        hero.gold += payout
        state.stats.goldCollected += payout
        val newBadges = if (hero.gold >= 500 && "rich_500" !in state.badges) {
            badgeHandler?.invoke("rich_500")
            state.badges + "rich_500"
        } else state.badges
        soundHandler?.invoke(Sfx.GOLD)
        val label = if (qtySold > 1) "${qtySold}x ${cur.name}" else cur.name
        return state.copy(
            hero = hero,
            badges = newBadges,
            logs = (state.logs + LogEntry(++logCounter, "Sold $label for +${payout}g.", LogTone.POSITIVE)).takeLast(40),
            renderTick = state.renderTick + 1
        )
    }

    private fun applyUpgrade(hero: HeroState, target: ItemInstance, cb: EngineCallbacks) {
        val newLvl = target.level + 1
        val isChargeGear = target.artifactKind == ArtifactKind.MAGE_STAFF || target.category == ItemCategory.WAND
        val maxCap = if (target.category == ItemCategory.WAND) 12 else 10
        val newMax = if (isChargeGear) (target.maxCharges + 1).coerceAtMost(maxCap) else target.maxCharges
        val newCharges = if (isChargeGear) {
            if (target.category == ItemCategory.WAND) newMax else (target.charges + 2).coerceAtMost(newMax)
        } else target.charges
        val updated = target.copy(
            level = newLvl, identified = true,
            cursed = if (target.cursed && rng.nextFloat() < 0.6f) false else target.cursed,
            maxCharges = newMax,
            charges = newCharges
        )
        replaceItemInHero(hero, updated)
        cb.sfx(Sfx.LEVEL_UP)
        cb.log("${updated.name} gleams! Upgraded to +$newLvl.", LogTone.HIGHLIGHT)
        if (newLvl >= 3) cb.unlockBadge("collector")
    }

    private fun applyIdentify(hero: HeroState, target: ItemInstance, cb: EngineCallbacks) {
        val updated = target.copy(identified = true, curseKnown = true)
        replaceItemInHero(hero, updated)
        cb.log("Identified: ${updated.displayName()}.", LogTone.POSITIVE)
    }

    private fun applyEnchant(hero: HeroState, target: ItemInstance, cb: EngineCallbacks) {
        val updated = when (target.category) {
            ItemCategory.WEAPON -> {
                val e = WeaponEnchant.entries[rng.nextInt(WeaponEnchant.entries.size)]
                target.copy(weaponEnchant = e, weaponCurse = null, cursed = false, identified = true, curseKnown = true)
            }
            ItemCategory.ARMOR -> {
                val g = ArmorGlyph.entries[rng.nextInt(ArmorGlyph.entries.size)]
                target.copy(armorGlyph = g, armorCurse = null, cursed = false, identified = true, curseKnown = true)
            }
            else -> target.copy(level = target.level + 1, identified = true)
        }
        replaceItemInHero(hero, updated)
        cb.sfx(Sfx.LEVEL_UP)
        cb.log("Enchanted ${updated.displayName()}!", LogTone.HIGHLIGHT)
    }

    private fun applyTransmute(hero: HeroState, target: ItemInstance, cb: EngineCallbacks) {
        val replacement = when (target.category) {
            ItemCategory.WEAPON -> GameCatalogs.randomWeaponForDepth((target.tier * 4).coerceAtLeast(2), rng).copy(level = target.level, identified = true)
            ItemCategory.ARMOR -> GameCatalogs.randomArmorForDepth((target.tier * 4).coerceAtLeast(2), rng).copy(level = target.level, identified = true)
            ItemCategory.RING, ItemCategory.ARTIFACT -> GameCatalogs.randomAccessory(rng).copy(level = target.level, identified = true)
            else -> GameCatalogs.createPotion(PotionKind.HEALING, identified = true)
        }
        replaceItemInHero(hero, replacement.copy(id = target.id))
        cb.log("Reforged into ${replacement.displayName()}!", LogTone.HIGHLIGHT)
    }

    private fun replaceItemInHero(hero: HeroState, updated: ItemInstance) {
        when {
            hero.weapon?.id == updated.id -> hero.weapon = updated
            hero.armor?.id == updated.id -> hero.armor = updated
            hero.replaceAccessory(updated) -> Unit
            else -> {
                val idx = hero.backpack.indexOfFirst { it.id == updated.id }
                if (idx >= 0) hero.backpack[idx] = updated
            }
        }
    }

    private fun consumeBackpackItem(hero: HeroState, item: ItemInstance) {
        val idx = hero.backpack.indexOfFirst { it.id == item.id }
        if (idx >= 0) {
            val cur = hero.backpack[idx]
            if (cur.quantity > 1) hero.backpack[idx] = cur.copy(quantity = cur.quantity - 1)
            else hero.backpack.removeAt(idx)
        }
    }

    private fun markAllIdentified(hero: HeroState, potion: PotionKind? = null, scroll: ScrollKind? = null) {
        for (i in hero.backpack.indices) {
            val it = hero.backpack[i]
            if (potion != null && it.potionKind == potion) hero.backpack[i] = it.copy(identified = true)
            if (scroll != null && it.scrollKind == scroll) hero.backpack[i] = it.copy(identified = true)
        }
    }

    private fun handleMobDeathLevelOnly(hero: HeroState, cb: EngineCallbacks) {
        if (hero.exp >= hero.maxExp() && hero.lvl < 30) {
            hero.exp = 0
            hero.lvl++
            hero.maxHp += 5
            hero.hp = (hero.hp + 5).coerceAtMost(hero.maxHp)
            hero.atkSkill++; hero.defSkill++; hero.talentPoints++
            cb.sfx(Sfx.LEVEL_UP)
            cb.floatText(hero.x.toFloat(), hero.y.toFloat() - 0.5f, "LVL ${hero.lvl}!", 0xFFFFD54F, true)
            cb.log("Welcome to level ${hero.lvl}!", LogTone.HIGHLIGHT)
        }
    }

    private fun finalizeTurn(
        state: GameUiState,
        hero: HeroState,
        level: DungeonLevel,
        logs: MutableList<LogEntry>,
        floats: MutableList<FloatingText>,
        vfx: MutableList<VisualEffect>,
        shake: Float,
        advanceWorld: Boolean,
        cb: EngineCallbacks
    ): GameUiState {
        if (advanceWorld) {
            state.stats.turns++
            // Recharge staff / accessories
            val energyBoost = if (hero.hasRing(RingKind.ENERGY)) 1.4f else 1f
            hero.weapon?.let { w ->
                if (w.artifactKind == ArtifactKind.MAGE_STAFF && w.charges < w.maxCharges) {
                    val np = w.chargePartial + 0.08f * energyBoost
                    hero.weapon = if (np >= 1f) w.copy(charges = w.charges + 1, chargePartial = 0f) else w.copy(chargePartial = np)
                }
            }
            hero.accessory1?.let { a ->
                if (a.maxCharges in 1..20 && a.charges < a.maxCharges) {
                    val np = a.chargePartial + 0.07f * energyBoost
                    hero.accessory1 = if (np >= 1f) a.copy(charges = a.charges + 1, chargePartial = 0f) else a.copy(chargePartial = np)
                }
            }
            hero.accessory2?.let { a ->
                if (a.maxCharges in 1..20 && a.charges < a.maxCharges) {
                    val np = a.chargePartial + 0.07f * energyBoost
                    hero.accessory2 = if (np >= 1f) a.copy(charges = a.charges + 1, chargePartial = 0f) else a.copy(chargePartial = np)
                }
            }
            // Passively recharge wands carried in the hero's bags!
            for (i in hero.backpack.indices) {
                val it = hero.backpack[i]
                if (it.category == ItemCategory.WAND && it.charges < it.maxCharges) {
                    val np = it.chargePartial + (0.09f + it.level.coerceAtLeast(0) * 0.015f) * energyBoost
                    hero.backpack[i] = if (np >= 1f) it.copy(charges = it.charges + 1, chargePartial = 0f) else it.copy(chargePartial = np)
                }
            }
            // Passive accessory effects
            if (hero.hasArtifact(ArtifactKind.CHALICE_OF_BLOOD) && state.stats.turns % 6 == 0 && hero.hp < hero.maxHp) {
                hero.hp = (hero.hp + 1).coerceAtMost(hero.maxHp)
            }
            if (hero.hasArtifact(ArtifactKind.HORN_OF_PLENTY) && state.stats.turns % 4 == 0) {
                hero.hunger = (hero.hunger + 1.5f).coerceAtMost(450f)
            }
            if (hero.hasArtifact(ArtifactKind.TALISMAN)) {
                for (d in PathfindingAndFov.DIRS_8) {
                    val tx = hero.x + d.x; val ty = hero.y + d.y
                    if (level.inBounds(tx, ty) && level.tileAt(tx, ty) == Tile.TRAP_HIDDEN) {
                        level.setTile(tx, ty, Tile.TRAP_VISIBLE)
                    }
                }
            }
            // Warrior Broken Seal regenerating shield
            if (hero.armor?.brokenSealAttached == true && state.stats.turns % 8 == 0 && hero.shield < 4 + hero.lvl / 2) {
                hero.shield++
            }
            // Hunger progression
            hero.hunger = (hero.hunger - 1f).coerceAtLeast(0f)
            when {
                hero.hunger <= 0f -> {
                    hero.buffs[BuffType.STARVING] = 99
                    hero.buffs.remove(BuffType.HUNGRY)
                    if (state.stats.turns % 5 == 0) {
                        CombatAndItems.applyHeroDamage(hero, 1, wearArmor = false)
                        cb.log("You are starving! Eat food soon.", LogTone.NEGATIVE)
                    }
                }
                hero.hunger <= 150f -> hero.buffs[BuffType.HUNGRY] = 99
                else -> { hero.buffs.remove(BuffType.HUNGRY); hero.buffs.remove(BuffType.STARVING) }
            }
            // Passive hero buffs tick
            tickHeroBuffs(hero, cb)
            // Baller Ring auto-throws a red ball at a nearby visible enemy every turn
            if (hero.hasRing(RingKind.BALLER) && hero.hp > 0) {
                val target = level.mobs
                    .filter { it.hp > 0 && !it.allied && level.visible[level.idx(it.x, it.y)] }
                    .minByOrNull { GridPos(it.x, it.y).distSq(GridPos(hero.x, hero.y)) }
                if (target != null && GridPos(target.x, target.y).chebyshev(GridPos(hero.x, hero.y)) <= 6) {
                    val ballDmg = 25 + hero.ringLevel(RingKind.BALLER) * 10 + hero.lvl * 2
                    target.hp -= ballDmg
                    target.hitFlash = 1f
                    target.alerted = true
                    target.sleeping = false
                    state.stats.damageDealt += ballDmg
                    cb.spawnVfx(VfxKind.PROJECTILE, hero.x.toFloat(), hero.y.toFloat(), target.x.toFloat(), target.y.toFloat(), 0xFFFF2222, 0.22f)
                    cb.floatText(target.x.toFloat(), target.y.toFloat() - 0.25f, "BALLER -$ballDmg", 0xFFFF3333, true)
                    cb.log("Baller Ring hurls a red ball at ${target.kind.displayName} for $ballDmg!", LogTone.HIGHLIGHT)
                    if (target.hp <= 0) handleMobDeath(hero, target, level, state.stats, cb)
                }
            }
            // Keep passive Eye of Yragre Mind Vision active while worn
            if (hero.hasArtifact(ArtifactKind.EYE_OF_YRAGRE)) {
                hero.buffs[BuffType.MIND_VISION] = maxOf(hero.buffs[BuffType.MIND_VISION] ?: 0, 10)
            }
            // Enemies & allies act; track every handled death so ally kills ALSO trigger boss badges & drops!
            val handledDeaths = mutableSetOf<Long>()
            level.mobs.toList().forEach { m ->
                if (m.hp > 0 && hero.hp > 0) {
                    MobAiAndEffects.actMob(m, hero, level, cb, rng)
                    if (m.hp <= 0 && handledDeaths.add(m.id)) {
                        handleMobDeath(hero, m, level, state.stats, cb)
                    }
                }
            }
            level.mobs.toList().forEach { m ->
                if (m.hp <= 0 && handledDeaths.add(m.id)) {
                    handleMobDeath(hero, m, level, state.stats, cb)
                }
            }
            checkCastleBossFusionAndStages(hero, level, cb)
            level.mobs.removeAll { it.hp <= 0 }
        } else {
            checkCastleBossFusionAndStages(hero, level, cb)
        }

        // Update FOV
        PathfindingAndFov.computeFov(level, hero.x, hero.y, hero.viewDistance())
        // Natural regeneration when well-fed
        if (advanceWorld && hero.hp > 0 && hero.hp < hero.maxHp && !hero.buffs.containsKey(BuffType.STARVING) && state.stats.turns % 10 == 0) {
            hero.hp = (hero.hp + 1).coerceAtMost(hero.maxHp)
        }

        val screen = if (hero.hp <= 0) {
            cb.sfx(Sfx.DEATH)
            state.stats.causeOfEnd = "Slain on Depth ${level.depth}"
            ScreenState.GAME_OVER
        } else state.screen

        return state.copy(
            screen = screen,
            hero = hero,
            level = level,
            logs = logs.takeLast(40),
            floatingTexts = floats.takeLast(14),
            vfx = vfx.takeLast(12),
            bossOnFloor = level.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 },
            screenShake = shake,
            discoveredDefIds = discoverItems(state.discoveredDefIds, hero),
            renderTick = state.renderTick + 1
        )
    }

    private fun triggerCastleFusion(hero: HeroState, level: DungeonLevel, cb: EngineCallbacks) {
        if (level.mobs.any { it.kind == MobKind.BALLER_NOOB_FUSION }) return
        val baller = level.mobs.firstOrNull { it.kind == MobKind.BIG_BALLER }
        val noob = level.mobs.firstOrNull { it.kind == MobKind.BIG_NOOB }
        val cx = when {
            baller != null && noob != null -> (baller.x + noob.x) / 2
            baller != null -> baller.x
            noob != null -> noob.x
            else -> level.width / 2
        }.coerceIn(3, level.width - 4)
        val cy = when {
            baller != null && noob != null -> (baller.y + noob.y) / 2
            baller != null -> baller.y
            noob != null -> noob.y
            else -> 10
        }.coerceIn(3, level.height - 4)

        level.mobs.removeAll { it.kind == MobKind.BIG_BALLER || it.kind == MobKind.BIG_NOOB }
        val fusion = MobInstance(
            id = GameCatalogs.newId(),
            kind = MobKind.BALLER_NOOB_FUSION,
            x = cx, y = cy,
            hp = 14000, maxHp = 14000,
            sleeping = false, alerted = true,
            fusionStage = 1
        )
        level.mobs.add(fusion)
        cb.unlockBadge("boss_big_baller")
        cb.unlockBadge("boss_big_noob")
        cb.sfx(Sfx.BOSS)
        cb.shake(1.5f)
        cb.spawnVfx(VfxKind.BLAST, cx.toFloat(), cy.toFloat(), cx.toFloat(), cy.toFloat(), 0xFFFF1744, 0.7f)
        cb.floatText(cx.toFloat(), cy.toFloat() - 0.6f, "FUSION! 14,000 HP", 0xFFFFD54F, true)
        cb.log("Big Baller and Big Noob MERGE into the 14,000 HP BALLER-NOOB TITAN! [STAGE 1/3]", LogTone.NEGATIVE)
    }

    private fun checkCastleBossFusionAndStages(hero: HeroState, level: DungeonLevel, cb: EngineCallbacks) {
        val fusion = level.mobs.firstOrNull { it.kind == MobKind.BALLER_NOOB_FUSION && it.hp > 0 }
        if (fusion == null) {
            val baller = level.mobs.firstOrNull { it.kind == MobKind.BIG_BALLER }
            val noob = level.mobs.firstOrNull { it.kind == MobKind.BIG_NOOB }
            if (baller != null && noob != null && (baller.hp <= 1750 || noob.hp <= 1750)) {
                triggerCastleFusion(hero, level, cb)
            }
            return
        }
        if (fusion.fusionStage == 1 && fusion.hp <= 9333) {
            fusion.fusionStage = 2
            fusion.hp = 9333
            cb.sfx(Sfx.BOSS)
            cb.shake(1.25f)
            cb.spawnVfx(VfxKind.BLAST, fusion.x.toFloat(), fusion.y.toFloat(), fusion.x.toFloat(), fusion.y.toFloat(), 0xFFFF6D00, 0.55f)
            cb.floatText(fusion.x.toFloat(), fusion.y.toFloat() - 0.5f, "STAGE 2/3!", 0xFFFF6D00, true)
            cb.log("Baller-Noob Titan erupts into STAGE 2/3!", LogTone.WARNING)
        } else if (fusion.fusionStage == 2 && fusion.hp <= 4666) {
            fusion.fusionStage = 3
            fusion.hp = 4666
            cb.sfx(Sfx.BOSS)
            cb.shake(1.4f)
            cb.spawnVfx(VfxKind.BLAST, fusion.x.toFloat(), fusion.y.toFloat(), fusion.x.toFloat(), fusion.y.toFloat(), 0xFFFFEA00, 0.6f)
            cb.floatText(fusion.x.toFloat(), fusion.y.toFloat() - 0.5f, "STAGE 3/3 FINAL!", 0xFFFFEA00, true)
            cb.log("Baller-Noob Titan enters STAGE 3/3 — FINAL FORM!", LogTone.NEGATIVE)
        }
    }

    private fun discoverItems(base: Set<String>, hero: HeroState): Set<String> {
        val next = base.toMutableSet()
        hero.weapon?.let { next.add(it.defId) }
        hero.armor?.let { next.add(it.defId) }
        hero.accessory1?.let { next.add(it.defId) }
        hero.accessory2?.let { next.add(it.defId) }
        hero.backpack.forEach { next.add(it.defId) }
        return next
    }

    private fun tickHeroBuffs(hero: HeroState, cb: EngineCallbacks) {
        if (hero.deferredDmg > 0) {
            val take = (hero.deferredDmg / 3).coerceAtLeast(1)
            hero.deferredDmg -= take
            hero.hp = (hero.hp - take).coerceAtLeast(0)
        }
        val keys = hero.buffs.keys.toList()
        for (k in keys) {
            if (k == BuffType.HUNGRY || k == BuffType.STARVING) continue
            val left = (hero.buffs[k] ?: 0) - 1
            when (k) {
                BuffType.BURNING -> {
                    if (hero.armor?.armorGlyph == ArmorGlyph.BRIMSTONE) {
                        hero.hp = (hero.hp + 1).coerceAtMost(hero.maxHp)
                    } else {
                        CombatAndItems.applyHeroDamage(hero, rng.nextInt(1, 5), wearArmor = false)
                        cb.floatText(hero.x.toFloat(), hero.y.toFloat(), "BURN", 0xFFFF6D00, false)
                    }
                }
                BuffType.POISON -> CombatAndItems.applyHeroDamage(hero, rng.nextInt(1, 3), wearArmor = false)
                BuffType.BLEEDING, BuffType.OOZE -> CombatAndItems.applyHeroDamage(hero, rng.nextInt(1, 3), wearArmor = false)
                else -> {}
            }
            if (left <= 0) hero.buffs.remove(k) else hero.buffs[k] = left
        }
    }

    fun calculateScore(hero: HeroState, stats: RunStats, depth: Int, victory: Boolean): Int {
        val base = hero.gold + depth * 120 + stats.kills * 25 + stats.bossesSlain * 400 + hero.lvl * 80
        return if (victory) base * 2 else base
    }
}
