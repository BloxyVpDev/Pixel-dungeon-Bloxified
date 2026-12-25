package com.example

import com.example.game.data.GameCatalogs
import com.example.game.engine.CombatAndItems
import com.example.game.engine.GameEngine
import com.example.game.engine.LevelGenerator
import com.example.game.engine.PathfindingAndFov
import com.example.game.model.HeroClass
import com.example.game.model.MobKind
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class PixelDungeonUnitTest {

    @Test
    fun allStandardAndBossLevelsAreConnected() {
        val rng = Random(12345)
        for (depth in 1..25) {
            val level = LevelGenerator.generate(depth, emptySet(), emptySet(), rng)
            val expectedBoss = GameCatalogs.bossForDepth(depth)
            if (expectedBoss != null) {
                assertTrue("Depth $depth should spawn boss $expectedBoss", level.mobs.any { it.kind == expectedBoss })
            }
            level.mobs.clear()
            val path = PathfindingAndFov.findPath(
                level, level.entrance, level.exit,
                allowGoalMob = true, avoidTraps = false, maxVisited = 2000
            )
            assertTrue("Depth $depth should have a valid path from ${level.entrance} to ${level.exit}", path.isNotEmpty())
        }
    }

    @Test
    fun weaponAndArmorFormulasMatchPixelDungeon() {
        val dagger = GameCatalogs.starterWeapon(HeroClass.ROGUE)
        assertEquals(10, dagger.strReq())
        assertEquals(1, dagger.effectiveMin(1))
        assertEquals(8, dagger.effectiveMax(1))

        val upgraded = dagger.copy(level = 1)
        assertEquals(9, upgraded.strReq())
        assertEquals(2, upgraded.effectiveMin(1))
        assertEquals(10, upgraded.effectiveMax(1))

        val engine = GameEngine(Random(7))
        val state = engine.startNewRun(HeroClass.WARRIOR)
        assertNotNull(state.hero)
        assertNotNull(state.level)
        assertEquals(20, state.hero!!.maxHp)
        assertEquals(10, state.hero!!.str)
    }

    @Test
    fun surpriseAttackAlwaysHitsSnake() {
        val engine = GameEngine(Random(99))
        val state = engine.startNewRun(HeroClass.ROGUE)
        val hero = state.hero!!
        val snake = com.example.game.model.MobInstance(
            id = 999L, kind = MobKind.SNAKE, x = hero.x + 1, y = hero.y,
            hp = 4, maxHp = 4, sleeping = true, alerted = false
        )
        val result = CombatAndItems.rollHeroAttack(hero, snake, null, Random(1))
        assertTrue("Surprise attack must bypass Snake's 25 defense", result.hit)
        assertTrue(result.isSurprise)
    }

    @Test
    fun catalogCountsMatchSpec() {
        assertEquals(23, GameCatalogs.MELEE_WEAPONS.size)
        assertEquals(16, GameCatalogs.ARMORS.size)
        assertEquals(15, com.example.game.model.PotionKind.entries.size)
        assertEquals(26, com.example.game.model.ScrollKind.entries.size)
        assertEquals(18, com.example.game.model.SeedKind.entries.size)
        assertEquals(21, com.example.game.model.FoodKind.entries.size)
    }

    @Test
    fun shopFloorsAreSpacedFiveToTenApart() {
        val rng = Random(2026)
        val shops = GameCatalogs.generateShopFloors(rng).sorted()
        assertTrue("Should generate at least 2 shops", shops.size >= 2)
        assertTrue("First shop should be floors 5..8", shops.first() in 5..8)
        for (i in 1 until shops.size) {
            val gap = shops[i] - shops[i - 1]
            assertTrue("Shop gap $gap must be 5..10", gap in 5..10)
        }
    }

    @Test
    fun floor16SpawnsDeadlyRelicAndGodCrossSavesHero() {
        val lvl16 = LevelGenerator.generate(16, emptySet(), emptySet(), Random(123), setOf(16))
        val hasRelic = lvl16.heaps.values.flatMap { it.items }.any {
            it.defId == "unobtainable_scythe" || it.defId == "bloodblade"
        }
        assertTrue("Floor 16 should contain Unobtainable Scythe or Bloodblade", hasRelic)

        val engine = GameEngine(Random(55))
        val state = engine.startNewRun(HeroClass.WARRIOR)
        val hero = state.hero!!
        val rose = GameCatalogs.createAccessory(com.example.game.model.ArtifactKind.DEAD_ROSE)
        val cross = GameCatalogs.createAccessory(com.example.game.model.ArtifactKind.GOD_CROSS)
        hero.backpack.add(rose)
        hero.backpack.add(cross)
        assertEquals(com.example.game.model.BagTab.ACCESSORY_HOLDER, rose.homeBag())

        val afterRose = engine.equipItem(state, rose)
        val afterCross = engine.equipItem(afterRose, cross)
        val equippedHero = checkNotNull(afterCross.hero)
        assertNotNull(equippedHero.accessory1)
        assertNotNull(equippedHero.accessory2)

        CombatAndItems.applyHeroDamage(equippedHero, 999)
        assertTrue("God Cross should cheat death once", equippedHero.hp > 0)
        assertTrue("God Cross should be marked used", equippedHero.godCrossUsed)
    }

    @Test
    fun examineTileAndDirectIdentifyWork() {
        val engine = GameEngine(Random(33))
        val state = engine.startNewRun(HeroClass.WARRIOR)
        val hero = checkNotNull(state.hero)
        val level = checkNotNull(state.level)
        val snake = com.example.game.model.MobInstance(
            id = 555L, kind = MobKind.SNAKE, x = hero.x, y = hero.y,
            hp = 4, maxHp = 4, sleeping = true, alerted = false
        )
        level.mobs.add(snake)

        val examined = engine.examineTile(state, hero.x, hero.y)
        assertEquals(com.example.game.model.ActiveModal.TILE_EXAMINE, examined.activeModal)
        assertEquals(MobKind.SNAKE, examined.examineTarget?.mob?.kind)

        val idScroll = GameCatalogs.createScroll(com.example.game.model.ScrollKind.IDENTIFY, identified = true)
        val mysteryPot = GameCatalogs.createPotion(com.example.game.model.PotionKind.FROST, identified = false)
        hero.backpack.add(idScroll)
        hero.backpack.add(mysteryPot)

        val identified = engine.identifyItemWithScroll(state, mysteryPot)
        assertTrue("Potion should be identified directly", identified.inspectedItem?.identified == true)
        assertTrue(com.example.game.model.PotionKind.FROST in identified.identifiedPotions)
        assertTrue(com.example.game.model.ScrollKind.IDENTIFY in identified.identifiedScrolls)
    }

    @Test
    fun bloxyStarterLoadoutAndMechanicsWork() {
        val engine = GameEngine(Random(42))
        val state = engine.startNewRun(HeroClass.BLOXY)
        val hero = checkNotNull(state.hero)
        val level = checkNotNull(state.level)

        // Equipped starter weapon: The Noob Head (90-320 dmg)
        val head = checkNotNull(hero.weapon)
        assertEquals("noob_head", head.defId)
        assertEquals(90, head.baseMin)
        assertEquals(320, head.baseMax)

        // Equipped starter armor: Noob Shirt with Revenge glyph
        val shirt = checkNotNull(hero.armor)
        assertEquals("noob_shirt", shirt.defId)
        assertEquals(com.example.game.model.ArmorGlyph.REVENGE, shirt.armorGlyph)

        // 3 starting weapons total: Noob Head (equipped), Unobtainable Scythe, Silent Dagger
        val bagWeapons = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.WEAPON }
        val allWeaponIds = (listOf(head) + bagWeapons).map { it.defId }.toSet()
        assertEquals(setOf("noob_head", "unobtainable_scythe", "silent_dagger"), allWeaponIds)

        // 4 accessories total: Baller Ring (acc1), Dead Rose (acc2), God Cross, Chalice of Blood
        val bagAccs = hero.backpack.filter { it.isAccessory() }
        val allAccs = hero.accessories() + bagAccs
        assertEquals(4, allAccs.size)
        assertEquals(com.example.game.model.RingKind.BALLER, hero.accessory1?.ringKind)
        assertEquals(com.example.game.model.ArtifactKind.DEAD_ROSE, hero.accessory2?.artifactKind)
        assertTrue(bagAccs.any { it.artifactKind == com.example.game.model.ArtifactKind.GOD_CROSS })
        assertTrue(bagAccs.any { it.artifactKind == com.example.game.model.ArtifactKind.CHALICE_OF_BLOOD })

        // 10 Baller's Red Balls dealing exact 90 dmg
        val balls = checkNotNull(hero.backpack.firstOrNull { it.defId == "baller_red_ball" })
        assertEquals(10, balls.quantity)
        val targetMob = com.example.game.model.MobInstance(
            id = 777L, kind = MobKind.GOLEM, x = hero.x + 2, y = hero.y,
            hp = 120, maxHp = 120, sleeping = false, alerted = true
        )
        val ballHit = CombatAndItems.rollHeroAttack(hero, targetMob, balls, Random(1))
        assertTrue(ballHit.hit)
        assertEquals(90, ballHit.damage)

        // All 26 scrolls x 6, identified
        val scrolls = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.SCROLL }
        assertEquals(26, scrolls.size)
        assertTrue(scrolls.all { it.quantity == 6 && it.identified })

        // All 15 potions x 7, identified
        val potions = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.POTION }
        assertEquals(15, potions.size)
        assertTrue(potions.all { it.quantity == 7 && it.identified })

        // All 5 foods x 7 (Turkey, Unobtainable Military MRE, Ration, Pie, Big Turkey)
        val foods = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.FOOD }
        assertEquals(5, foods.size)
        assertEquals(
            setOf("ration", "turkey", "military_mre", "pie", "big_turkey"),
            foods.map { it.defId }.toSet()
        )
        assertTrue(foods.all { it.quantity == 7 })

        // All 18 seeds x 7 (including Pumpkin, Orange, Apple, Watermelon, Starfruit, Stardemonite, Unobtainable Uras, S15 Silvia Seed)
        val seeds = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.SEED }
        assertEquals(18, seeds.size)
        assertTrue(seeds.all { it.quantity == 7 })
        val seedKinds = seeds.mapNotNull { it.seedKind }.toSet()
        assertTrue(com.example.game.model.SeedKind.PUMPKIN in seedKinds)
        assertTrue(com.example.game.model.SeedKind.ORANGE in seedKinds)
        assertTrue(com.example.game.model.SeedKind.APPLE in seedKinds)
        assertTrue(com.example.game.model.SeedKind.WATERMELON in seedKinds)
        assertTrue(com.example.game.model.SeedKind.STARFRUIT in seedKinds)
        assertTrue(com.example.game.model.SeedKind.STARDEMONITE in seedKinds)
        assertTrue(com.example.game.model.SeedKind.UNOBTAINABLE_URAS in seedKinds)
        assertTrue(com.example.game.model.SeedKind.S15_SILVIA_SEED in seedKinds)

        // Eating Big Turkey triggers all 15 potion effects (+1 STR, level up, full HP, shield, buffs, nearby debuffs)
        val bigTurkey = checkNotNull(foods.firstOrNull { it.defId == "big_turkey" })
        hero.hp = 10
        val startStr = hero.str
        val startLvl = hero.lvl
        val afterFeast = engine.useItem(state, bigTurkey)
        val feastHero = checkNotNull(afterFeast.hero)
        assertEquals(startStr + 1, feastHero.str)
        assertEquals(startLvl + 1, feastHero.lvl)
        assertEquals(feastHero.maxHp, feastHero.hp)
        assertTrue(feastHero.shield > 0)
        assertTrue(feastHero.buffs.containsKey(com.example.game.model.BuffType.INVISIBLE))
        assertTrue(feastHero.buffs.containsKey(com.example.game.model.BuffType.HASTE))
        assertTrue(feastHero.buffs.containsKey(com.example.game.model.BuffType.MIND_VISION))
        assertTrue(feastHero.buffs.containsKey(com.example.game.model.BuffType.LEVITATION))
        assertTrue(feastHero.buffs.containsKey(com.example.game.model.BuffType.BLESSED))

        // Revenge glyph reflects exact damage back to attacker
        val cb = com.example.game.engine.EngineCallbacks(
            log = { _, _ -> },
            floatText = { _, _, _, _, _ -> },
            spawnVfx = { _, _, _, _, _, _, _ -> },
            sfx = {},
            shake = {},
            unlockBadge = {}
        )
        com.example.game.engine.MobAiAndEffects.triggerArmorGlyph(
            com.example.game.model.ArmorGlyph.REVENGE, hero, targetMob, level, cb, Random(1), dmgTaken = 17
        )
        assertEquals(103, targetMob.hp)
    }

    @Test
    fun descendAndAscendPreservesVisitedFloors() {
        val engine = GameEngine(Random(77))
        val floor1State = engine.startNewRun(HeroClass.BLOXY)
        val floor1 = checkNotNull(floor1State.level)
        val hero1 = checkNotNull(floor1State.hero)
        val markerPos = floor1.exit
        val markerItem = GameCatalogs.createGold(77)
        floor1.heaps[markerPos] = com.example.game.model.Heap(markerPos, listOf(markerItem))
        floor1.mobs.clear()

        // Descend from Floor 1 -> Floor 2
        val floor2State = engine.tryDescend(floor1State)
        assertEquals(2, floor2State.level?.depth)
        val floor2 = checkNotNull(floor2State.level)
        val hero2 = checkNotNull(floor2State.hero)
        assertEquals(floor2.entrance.x, hero2.x)
        assertEquals(floor2.entrance.y, hero2.y)

        // Ascend back from Floor 2 -> Floor 1 (also test tapping self on ENTRANCE stairs)
        val backToFloor1 = engine.stepTowardOrAct(floor2State, hero2.x, hero2.y)
        val restored = checkNotNull(backToFloor1.level)
        val restoredHero = checkNotNull(backToFloor1.hero)
        assertEquals(1, restored.depth)
        assertEquals(markerPos.x, restoredHero.x)
        assertEquals(markerPos.y, restoredHero.y)
        assertEquals(77, restored.heaps[markerPos]?.items?.firstOrNull()?.quantity)

        // Re-descend to Floor 2 and confirm the same floor instance is kept
        val backToFloor2 = engine.tryDescend(backToFloor1)
        assertEquals(2, backToFloor2.level?.depth)
        assertEquals(floor2.entrance, backToFloor2.level?.entrance)
        assertEquals(floor2.exit, backToFloor2.level?.exit)

        // Cannot ascend above Floor 1 without Amulet
        restoredHero.x = restored.entrance.x
        restoredHero.y = restored.entrance.y
        val stayFloor1 = engine.tryAscend(backToFloor1)
        assertEquals(1, stayFloor1.level?.depth)
    }

    @Test
    fun doorAmbushAndJournalDiscoveryWork() {
        val engine = GameEngine(Random(101))
        val state = engine.startNewRun(HeroClass.BLOXY)
        val hero = checkNotNull(state.hero)
        val level = checkNotNull(state.level)

        // Place an alerted Snake on an OPEN_DOOR tile
        val doorX = (hero.x + 1).coerceIn(1, level.width - 2)
        val doorY = hero.y
        level.setTile(doorX, doorY, com.example.game.model.Tile.OPEN_DOOR)
        val snake = com.example.game.model.MobInstance(
            id = 888L, kind = MobKind.SNAKE, x = doorX, y = doorY,
            hp = 4, maxHp = 4, sleeping = false, alerted = true
        )
        val ambushHit = CombatAndItems.rollHeroAttack(hero, snake, null, Random(1), level)
        assertTrue("Attacking alerted Snake on OPEN_DOOR must trigger guaranteed hit", ambushHit.hit)
        assertTrue("Attacking alerted Snake on OPEN_DOOR must count as surprise ambush", ambushHit.isSurprise)

        // Verify Journal discovery tracks all Bloxy starting items
        val discovered = state.discoveredDefIds
        assertTrue("noob_head" in discovered)
        assertTrue("unobtainable_scythe" in discovered)
        assertTrue("silent_dagger" in discovered)
        assertTrue("noob_shirt" in discovered)
        assertTrue("baller_red_ball" in discovered)
        assertTrue("ring_baller" in discovered)
        assertTrue("acc_dead_rose" in discovered)
        assertTrue("acc_god_cross" in discovered)
        assertTrue("acc_chalice_of_blood" in discovered)
        assertTrue(com.example.game.model.ScrollKind.entries.all { "scroll_${it.name.lowercase()}" in discovered })
        assertTrue(com.example.game.model.PotionKind.entries.all { "potion_${it.name.lowercase()}" in discovered })
        assertTrue(com.example.game.model.SeedKind.entries.all { "seed_${it.name.lowercase()}" in discovered })
        assertTrue(listOf("ration", "turkey", "military_mre", "pie", "big_turkey").all { it in discovered })
    }

    @Test
    fun castleRaidAndBossBadgesWork() {
        val unlocked = mutableSetOf<String>()
        val engine = GameEngine(Random(2027))
        engine.bindHandlers(onSfx = {}, onBadge = { unlocked.add(it) })

        val raid = engine.startCastleRaid(HeroClass.WARRIOR)
        val hero = checkNotNull(raid.hero)
        val level = checkNotNull(raid.level)

        // Grand Castle map + region
        assertEquals(99, level.depth)
        assertEquals(com.example.game.model.Region.CASTLE, com.example.game.model.Region.forDepth(level.depth))
        assertTrue("Castle map should be large", level.width >= 32 && level.height >= 32)

        // Twin bosses: Big Baller (7000 HP) and Big Noob (7000 HP)
        val bigBaller = checkNotNull(level.mobs.firstOrNull { it.kind == MobKind.BIG_BALLER })
        val bigNoob = checkNotNull(level.mobs.firstOrNull { it.kind == MobKind.BIG_NOOB })
        assertEquals(7000, bigBaller.maxHp)
        assertEquals(7000, bigBaller.hp)
        assertEquals(7000, bigNoob.maxHp)
        assertEquals(7000, bigNoob.hp)
        assertTrue(bigBaller.kind.isBoss && bigNoob.kind.isBoss)

        // Other hero characters assisting as allies
        val allies = level.mobs.filter { it.allied }
        assertTrue("At least 5 allied characters should help fight the twin bosses", allies.size >= 5)

        // 7 powerful weapons (equipped + backpack)
        val allWeapons = listOfNotNull(hero.weapon) + hero.backpack.filter { it.category == com.example.game.model.ItemCategory.WEAPON }
        assertEquals(7, allWeapons.size)

        // ALL 16 catalog armors + Noob Shirt
        val allArmors = listOfNotNull(hero.armor) + hero.backpack.filter { it.category == com.example.game.model.ItemCategory.ARMOR }
        val armorIds = allArmors.map { it.defId }.toSet()
        assertTrue(GameCatalogs.ARMORS.all { it.defId in armorIds })
        assertTrue("noob_shirt" in armorIds)

        // ALL 15 potions, each with random quantity > 30
        val potions = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.POTION }
        assertEquals(15, potions.size)
        assertTrue("Every potion must have quantity > 30", potions.all { it.quantity > 30 })

        // Eye of Yragre & Forbidden Cthulu equipped
        val eye = checkNotNull(hero.accessory1)
        val cthuluRelic = checkNotNull(hero.accessory2)
        assertEquals(com.example.game.model.ArtifactKind.EYE_OF_YRAGRE, eye.artifactKind)
        assertEquals(com.example.game.model.ArtifactKind.FORBIDDEN_CTHULU, cthuluRelic.artifactKind)

        // Activating Forbidden Cthulu summons Big Cthulu ally
        val afterSummon = engine.useItem(raid, cthuluRelic)
        val summonedCthulu = afterSummon.level?.mobs?.firstOrNull { it.kind == MobKind.CTHULU && it.allied }
        assertNotNull("Forbidden Cthulu must summon allied Big Cthulu", summonedCthulu)

        // Activating Eye of Yragre damages Castle bosses
        val beforeEyeSum = bigBaller.hp + bigNoob.hp
        engine.useItem(afterSummon, eye)
        assertTrue("Eye of Yragre must damage Castle bosses", (bigBaller.hp + bigNoob.hp) < beforeEyeSum)

        // Dropping one twin boss <= 1750 HP merges both into Baller-Noob Titan (14,000 HP, Stage 1/3)
        bigBaller.hp = 1700
        val fusedState = engine.waitTurn(afterSummon)
        val fusedLevel = checkNotNull(fusedState.level)
        assertTrue(fusedLevel.mobs.none { it.kind == MobKind.BIG_BALLER || it.kind == MobKind.BIG_NOOB })
        val fusion = checkNotNull(fusedLevel.mobs.firstOrNull { it.kind == MobKind.BALLER_NOOB_FUSION })
        assertEquals(14000, fusion.maxHp)
        assertEquals(1, fusion.fusionStage)
        assertTrue("boss_big_baller" in unlocked)
        assertTrue("boss_big_noob" in unlocked)

        // Stage 1 -> Stage 2 clamp (9333 HP) even under overkill
        fusion.hp = 0
        val stage2State = engine.waitTurn(fusedState)
        assertEquals(2, fusion.fusionStage)
        assertEquals(9333, fusion.hp)

        // Stage 2 -> Stage 3 clamp (4666 HP) even under overkill
        fusion.hp = 0
        val stage3State = engine.waitTurn(stage2State)
        assertEquals(3, fusion.fusionStage)
        assertEquals(4666, fusion.hp)

        // Defeating Stage 3 grants 50,000,000 gold and unlocks boss_fusion
        fusion.hp = 0
        val winState = engine.waitTurn(stage3State)
        val winHero = checkNotNull(winState.hero)
        assertTrue("Defeating Fusion Titan must grant >= 50,000,000 gold", winHero.gold >= 50_000_000)
        assertTrue("Defeating Fusion Titan must unlock boss_fusion badge", "boss_fusion" in unlocked)

        // Ascend from Floor 99 -> Floor 98 Secret Sanctum
        val floor98State = engine.tryAscend(winState)
        assertEquals(98, checkNotNull(floor98State.level).depth)

        // Secret Shop at Floor 98 stocks 10k teleporters, ally spawner, and forbidden gear
        val shopState = engine.openShop(floor98State, 98)
        val shopById = shopState.shopItems.associateBy { it.defId }
        val tpBoss = checkNotNull(shopById["tp_boss_world"])
        val tpEnemy = checkNotNull(shopById["tp_enemy_world"])
        val tpFarm = checkNotNull(shopById["tp_farm_world"])
        val spawner = checkNotNull(shopById["ally_spawner"])
        assertEquals(10_000, tpBoss.price)
        assertEquals(10_000, tpEnemy.price)
        assertEquals(10_000, tpFarm.price)
        assertTrue("worldbreaker_blade" in shopById)
        assertTrue("void_sovereign_scythe" in shopById)
        assertTrue("noob_god_hammer" in shopById)
        assertTrue("forbidden_titan_armor" in shopById)

        // Buy all teleporters + ally spawner
        var s = engine.buyShopItem(shopState, tpBoss)
        s = engine.buyShopItem(s, tpEnemy)
        s = engine.buyShopItem(s, tpFarm)
        s = engine.buyShopItem(s, spawner)

        // Use Ally Spawner and verify ally count rises & charges drop
        val spawnerItem = checkNotNull(s.hero?.backpack?.firstOrNull { it.defId == "ally_spawner" })
        val alliesBefore = checkNotNull(s.level).mobs.count { it.allied }
        s = engine.useItem(s, spawnerItem)
        val alliesAfter = checkNotNull(s.level).mobs.count { it.allied }
        val spawnerAfter = checkNotNull(s.hero?.backpack?.firstOrNull { it.defId == "ally_spawner" })
        assertEquals(alliesBefore + 1, alliesAfter)
        assertEquals(spawnerItem.charges - 1, spawnerAfter.charges)

        // Teleport to Boss World (101), Enemy World (102), Farm World (103), ascending back to 98
        val bossWorld = engine.useItem(s, checkNotNull(s.hero?.backpack?.firstOrNull { it.defId == "tp_boss_world" }))
        assertEquals(101, checkNotNull(bossWorld.level).depth)
        assertEquals(5, checkNotNull(bossWorld.level).mobs.count { it.kind.isBoss })
        assertEquals(98, checkNotNull(engine.tryAscend(bossWorld).level).depth)

        val enemyWorld = engine.useItem(s, checkNotNull(s.hero?.backpack?.firstOrNull { it.defId == "tp_enemy_world" }))
        assertEquals(102, checkNotNull(enemyWorld.level).depth)
        assertEquals(98, checkNotNull(engine.tryAscend(enemyWorld).level).depth)

        val farmWorld = engine.useItem(s, checkNotNull(s.hero?.backpack?.firstOrNull { it.defId == "tp_farm_world" }))
        assertEquals(103, checkNotNull(farmWorld.level).depth)
        assertEquals(98, checkNotNull(engine.tryAscend(farmWorld).level).depth)

        // Killing Goo unlocks boss_goo badge
        val normalRun = engine.startNewRun(HeroClass.WARRIOR)
        val normalHero = checkNotNull(normalRun.hero)
        val normalLevel = checkNotNull(normalRun.level)
        val goo = com.example.game.model.MobInstance(
            id = 9001L, kind = MobKind.GOO, x = normalHero.x + 1, y = normalHero.y,
            hp = 0, maxHp = 100, sleeping = false, alerted = true
        )
        normalLevel.mobs.add(goo)
        engine.waitTurn(normalRun)
        assertTrue("Defeating Goo must unlock boss_goo badge", "boss_goo" in unlocked)
    }

    @Test
    fun mikuKitMegaUpgradeAllEnchantAndXpWork() {
        val engine = GameEngine(Random(3939))
        val unlocked = mutableSetOf<String>()
        engine.bindHandlers(onSfx = {}, onBadge = { unlocked.add(it) })

        val state = engine.startNewRun(HeroClass.MIKU)
        val hero = checkNotNull(state.hero)

        // Signature equipped loadout: Miku's Microphone, Kaito's Cloak, Miku's Headset
        val mic = checkNotNull(hero.weapon)
        val cloak = checkNotNull(hero.armor)
        val headset = checkNotNull(hero.accessory1)
        assertEquals("miku_microphone", mic.defId)
        assertEquals("miku_kaito_cloak", cloak.defId)
        assertEquals("miku_headset", headset.defId)

        // 6 extra weapons, 4 extra armors, 10 exclusive potions, 10 exclusive seeds, 89 exclusive scrolls
        val bagWeapons = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.WEAPON }
        val bagArmors = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.ARMOR }
        val potions = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.POTION }
        val seeds = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.SEED }
        val scrolls = hero.backpack.filter { it.category == com.example.game.model.ItemCategory.SCROLL }
        assertEquals(6, bagWeapons.size)
        assertEquals(4, bagArmors.size)
        assertEquals(10, potions.size)
        assertEquals(10, seeds.size)
        assertEquals(89, scrolls.size)

        // Experience Potion (+99 levels)
        val startLvl = hero.lvl
        val xpPot = checkNotNull(potions.firstOrNull { it.defId == "miku_pot_mega_xp" })
        val afterXp = engine.useItem(state, xpPot)
        assertEquals(startLvl + 99, checkNotNull(afterXp.hero).lvl)
        assertTrue("veteran" in unlocked)

        // Scroll of Mega Upgrade (+99 level)
        val startMicLvl = mic.level
        val megaScroll = checkNotNull(scrolls.firstOrNull { it.defId == "miku_scroll_mega_upgrade" })
        val afterUpgrade = engine.useItem(afterXp, megaScroll, targetItem = mic)
        val upgradedMic = checkNotNull(checkNotNull(afterUpgrade.hero).weapon)
        assertEquals(startMicLvl + 99, upgradedMic.level)

        // Scroll of All Enchants (99+ enchants on weapon, armor, AND accessory!)
        val allEnchantScroll = checkNotNull(scrolls.firstOrNull { it.defId == "miku_scroll_all_enchant" })
        val afterEnchW = engine.useItem(afterUpgrade, allEnchantScroll, targetItem = upgradedMic)
        assertTrue(checkNotNull(checkNotNull(afterEnchW.hero).weapon).allEnchantStacks >= 99)

        val afterEnchA = engine.useItem(afterEnchW, allEnchantScroll, targetItem = cloak)
        assertTrue(checkNotNull(checkNotNull(afterEnchA.hero).armor).allEnchantStacks >= 99)

        val afterEnchAcc = engine.useItem(afterEnchA, allEnchantScroll, targetItem = headset)
        assertTrue(checkNotNull(checkNotNull(afterEnchAcc.hero).accessory1).allEnchantStacks >= 99)

        // Activating Miku's Headset grants Haste + Blessed + Shield and spends 1 charge
        val headNow = checkNotNull(checkNotNull(afterEnchAcc.hero).accessory1)
        val beforeCharges = headNow.charges
        val afterHeadset = engine.useItem(afterEnchAcc, headNow)
        val headAfter = checkNotNull(checkNotNull(afterHeadset.hero).accessory1)
        assertEquals(beforeCharges - 1, headAfter.charges)
        assertTrue(checkNotNull(afterHeadset.hero).buffs.containsKey(com.example.game.model.BuffType.HASTE))

        // Verify sprite matrices compile cleanly (16x16 rows for Miku)
        val mikuRows = com.example.ui.sprites.PixelArtEntities.heroMatrix(HeroClass.MIKU)
        assertEquals(16, mikuRows.size)
        assertTrue(mikuRows.all { it.length == 16 })
    }

    @Test
    fun merchantsLimitedStockAndBeaconLifecycleWork() {
        val rng = Random(2027)
        val shopFloors = GameCatalogs.generateShopFloors(rng)
        // Every floor 1..25 has a travelling merchant, and shopFloors have permanent shops (even boss floors!)
        for (depth in 1..25) {
            val lvl = LevelGenerator.generate(depth, emptySet(), emptySet(), rng, shopFloors)
            assertNotNull("Floor $depth must have a travelling merchant", lvl.travellingMerchantPos)
            if (depth in shopFloors) {
                assertNotNull("Shop floor $depth must have a permanent merchant", lvl.shopPos)
                assertNotEquals(lvl.shopPos, lvl.travellingMerchantPos)
            }
        }

        // Randomized stock contains LIMITED items & caches per merchant
        val engine = GameEngine(Random(777))
        var state = engine.startNewRun(HeroClass.WARRIOR)
        val hero = checkNotNull(state.hero)
        hero.gold = 5000

        state = engine.openShop(state, depth = 1, isTravelling = true)
        assertTrue(state.shopIsTravelling)
        assertTrue("Travelling merchant should stock at least 1 LIMITED item", state.shopItems.any { it.isLimited })
        val firstStockCount = state.shopItems.size
        val bought = state.shopItems.first()
        state = engine.buyShopItem(state, bought)
        assertEquals(firstStockCount - 1, state.shopItems.size)
        // Reopening same merchant preserves remaining stock (doesn't respawn bought items)
        state = engine.openShop(state, depth = 1, isTravelling = true)
        assertEquals(firstStockCount - 1, state.shopItems.size)
        assertFalse(state.shopItems.any { it.id == bought.id })

        // Different merchant has its own stock
        val otherStock = engine.openShop(state, depth = 2, isTravelling = true).shopItems
        assertTrue(otherStock.any { it.isLimited })

        // Merchant's Beacon: starts with 5..10 sales, opening doesn't consume it, consumed only after final sale
        val beacon = checkNotNull(hero.backpack.firstOrNull { it.defId == "merchant_beacon" })
        val quota = beacon.maxCharges
        assertTrue("Beacon quota $quota must be 5..10", quota in 5..10)
        assertEquals(quota, beacon.charges)

        val opened = engine.useItem(state, beacon)
        assertEquals(com.example.game.model.ActiveModal.SELL_BEACON, opened.activeModal)
        assertEquals(beacon.id, opened.activeBeaconId)
        assertEquals(quota, checkNotNull(checkNotNull(opened.hero).backpack.firstOrNull { it.id == beacon.id }).charges)

        // Add enough junk items to exhaust the beacon
        val h2 = checkNotNull(opened.hero)
        repeat(quota) {
            h2.backpack.add(GameCatalogs.createFood("Food Ration"))
        }
        var cur = opened
        for (i in 1..quota) {
            val hNow = checkNotNull(cur.hero)
            val sellable = hNow.backpack.first { it.defId != "merchant_beacon" && it.category == com.example.game.model.ItemCategory.FOOD }
            val goldBefore = hNow.gold
            cur = engine.sellItemWithBeacon(cur, sellable)
            assertTrue("Selling should award gold", checkNotNull(cur.hero).gold > goldBefore)
            if (i < quota) {
                assertEquals(com.example.game.model.ActiveModal.SELL_BEACON, cur.activeModal)
                val bNow = checkNotNull(checkNotNull(cur.hero).backpack.firstOrNull { it.id == beacon.id })
                assertEquals(quota - i, bNow.charges)
            } else {
                assertEquals(com.example.game.model.ActiveModal.NONE, cur.activeModal)
                assertNull(checkNotNull(cur.hero).backpack.firstOrNull { it.id == beacon.id })
            }
        }
    }

    @Test
    fun wandsAndDirectShopSellingWork() {
        val engine = GameEngine(Random(4242))

        // Every hero class starts with at least one wand
        for (hc in HeroClass.entries) {
            val s = engine.startNewRun(hc)
            val wands = checkNotNull(s.hero).backpack.filter { it.category == com.example.game.model.ItemCategory.WAND }
            assertTrue("${hc.title} must start with at least 1 wand", wands.isNotEmpty())
        }

        // Verify wand sprite matrix is 12x12
        val wandMatrix = com.example.ui.sprites.PixelArtEntities.itemMatrix("wand")
        assertEquals(12, wandMatrix.size)
        assertTrue(wandMatrix.all { it.length == 12 })

        // Bloxy starts with upgraded Fireblast & Disintegration wands
        var state = engine.startNewRun(HeroClass.BLOXY)
        val hero = checkNotNull(state.hero)
        val level = checkNotNull(state.level)
        val wand = checkNotNull(hero.backpack.firstOrNull { it.category == com.example.game.model.ItemCategory.WAND })
        val startCharges = wand.charges
        val startMaxCharges = wand.maxCharges
        assertTrue(startCharges > 0)

        // Using a wand enters aiming mode
        state = engine.useItem(state, wand)
        assertEquals(wand.id, state.aimingItem?.id)

        // Place an enemy in clear line of sight and fire the wand via stepTowardOrAct
        level.setTile(hero.x + 1, hero.y, com.example.game.model.Tile.FLOOR)
        level.setTile(hero.x + 2, hero.y, com.example.game.model.Tile.FLOOR)
        val mob = com.example.game.model.MobInstance(
            id = 9123L, kind = MobKind.RAT, x = hero.x + 2, y = hero.y,
            hp = 200, maxHp = 200, sleeping = false, alerted = true
        )
        level.mobs.add(mob)
        state = engine.stepTowardOrAct(state, mob.x, mob.y)
        assertNull(state.aimingItem)
        val wandAfterZap = checkNotNull(checkNotNull(state.hero).backpack.firstOrNull { it.id == wand.id })
        assertEquals(startCharges - 1, wandAfterZap.charges)
        assertTrue("Wand bolt should deal damage", mob.hp < mob.maxHp)

        // Waiting turns passively recharges the wand
        repeat(18) {
            state = engine.waitTurn(state)
        }
        val wandRecharged = checkNotNull(checkNotNull(state.hero).backpack.firstOrNull { it.id == wand.id })
        assertEquals(startMaxCharges, wandRecharged.charges)

        // Scroll of Upgrade upgrades the wand (+1 level, +1 maxCharges, refills)
        val upgScroll = GameCatalogs.createScroll(com.example.game.model.ScrollKind.UPGRADE, qty = 1, identified = true)
        checkNotNull(state.hero).backpack.add(upgScroll)
        val beforeLvl = wandRecharged.level
        state = engine.useItem(state, upgScroll, targetItem = wandRecharged)
        val wandUpgraded = checkNotNull(checkNotNull(state.hero).backpack.firstOrNull { it.id == wand.id })
        assertEquals(beforeLvl + 1, wandUpgraded.level)
        assertTrue(wandUpgraded.maxCharges >= startMaxCharges + 1)

        // Direct shop selling: SELL 1 vs SELL ALL
        val hSell = checkNotNull(state.hero)
        val rations = GameCatalogs.createFood("Food Ration").copy(quantity = 4)
        hSell.backpack.add(rations)
        state = engine.openShop(state, depth = 1, isTravelling = false)
        assertFalse("Opening shop should default to BUY mode", state.shopModeSell)

        val unitPrice = GameCatalogs.sellValue(rations)
        val goldBeforeOne = hSell.gold
        state = engine.sellItemAtShop(state, rations, sellAll = false)
        assertEquals(goldBeforeOne + unitPrice, checkNotNull(state.hero).gold)
        val remaining = checkNotNull(checkNotNull(state.hero).backpack.firstOrNull { it.id == rations.id })
        assertEquals(3, remaining.quantity)

        val goldBeforeAll = checkNotNull(state.hero).gold
        state = engine.sellItemAtShop(state, remaining, sellAll = true)
        assertEquals(goldBeforeAll + unitPrice * 3, checkNotNull(state.hero).gold)
        assertNull(checkNotNull(state.hero).backpack.firstOrNull { it.id == rations.id })
    }

    @Test
    fun doomedAndSevenScythesWork() {
        val rng = Random(2028)
        val engine = GameEngine(rng)

        // 12 scythes defined (original 7 + 5 new detailed 40x40 scythes); Ulast and Violet excluded from normal random floor drops
        val allIds = com.example.game.data.ScytheCatalog.ALL_SCYTHE_IDS
        assertEquals(12, allIds.size)
        val lootIds = com.example.game.data.ScytheCatalog.LOOTABLE_SCYTHE_IDS
        assertFalse(com.example.game.data.ScytheCatalog.ID_ULAST in lootIds)
        assertFalse(com.example.game.data.ScytheCatalog.ID_VIOLET in lootIds)
        listOf(
            com.example.game.data.ScytheCatalog.ID_SOLARIS,
            com.example.game.data.ScytheCatalog.ID_VENOM,
            com.example.game.data.ScytheCatalog.ID_SERAPHIM,
            com.example.game.data.ScytheCatalog.ID_BLOODMOON,
            com.example.game.data.ScytheCatalog.ID_CHRONO
        ).forEach { id ->
            assertTrue("$id must be in ALL_SCYTHE_IDS", id in allIds)
            assertTrue("$id must be in LOOTABLE_SCYTHE_IDS", id in lootIds)
            val sc = com.example.game.data.ScytheCatalog.createScythe(id, level = 1)
            assertTrue("$id should have reach 2", sc.reach == 2)
        }

        // Doomed starter kit: Harvest Scythe + Plague Doctor Coat + Wand of Corrosion
        val doomedState = engine.startNewRun(HeroClass.DOOMED)
        val hero = checkNotNull(doomedState.hero)
        assertEquals(com.example.game.data.ScytheCatalog.ID_HARVEST, hero.weapon?.defId)
        assertEquals("plague_coat", hero.armor?.defId)
        assertTrue(hero.backpack.any { it.wandKind == com.example.game.model.WandKind.CORROSION })

        // Floor 16 is always guaranteed a permanent merchant who stocks Ulast Scythe for exactly 500g
        val shopFloors = GameCatalogs.generateShopFloors(Random(44))
        assertTrue("Shop floors must include floor 16", 16 in shopFloors)

        val f16Shop = engine.openShop(doomedState, depth = 16, isTravelling = false)
        val ulast = checkNotNull(f16Shop.shopItems.firstOrNull { it.defId == com.example.game.data.ScytheCatalog.ID_ULAST })
        assertEquals(500, ulast.price)
        assertTrue(ulast.isLimited)

        // No other floor or travelling merchant may stock Ulast Scythe
        for (otherDepth in listOf(6, 10, 12, 18, 22)) {
            val stock = engine.openShop(doomedState, depth = otherDepth, isTravelling = false).shopItems
            assertFalse("Floor $otherDepth permanent shop must NOT sell Ulast Scythe", stock.any { it.defId == com.example.game.data.ScytheCatalog.ID_ULAST })
        }
        val travelling16 = engine.openShop(doomedState, depth = 16, isTravelling = true).shopItems
        assertFalse("Travelling merchant on Floor 16 must NOT sell Ulast Scythe", travelling16.any { it.defId == com.example.game.data.ScytheCatalog.ID_ULAST })

        // Defeating DM-300 (Scrap Metal Boss) guarantees a Violet Scythe drop
        val dmLevel = checkNotNull(doomedState.level)
        val dmPos = com.example.game.model.GridPos(hero.x + 1, hero.y)
        dmLevel.setTile(dmPos.x, dmPos.y, com.example.game.model.Tile.FLOOR)
        dmLevel.mobs.add(
            com.example.game.model.MobInstance(
                id = 9555L, kind = MobKind.DM300, x = dmPos.x, y = dmPos.y,
                hp = 0, maxHp = 450, sleeping = false, alerted = true
            )
        )
        engine.waitTurn(doomedState)
        val droppedIds = dmLevel.heaps.values.flatMap { it.items }.map { it.defId }
        assertTrue("DM-300 must drop violet_scythe", com.example.game.data.ScytheCatalog.ID_VIOLET in droppedIds)

        // Attacking with Crimson Reaper triggers SCYTHE_SWING VFX and lifesteal effect
        val testEngine = GameEngine(Random(101))
        val s2 = testEngine.startNewRun(HeroClass.DOOMED)
        val h2 = checkNotNull(s2.hero)
        val l2 = checkNotNull(s2.level)
        h2.weapon = com.example.game.data.ScytheCatalog.createScythe(com.example.game.data.ScytheCatalog.ID_CRIMSON, level = 3)
        h2.hp = 10
        h2.atkSkill = 100
        val targetPos = com.example.game.model.GridPos(h2.x + 1, h2.y)
        l2.setTile(targetPos.x, targetPos.y, com.example.game.model.Tile.FLOOR)
        l2.mobs.clear()
        val targetMob = com.example.game.model.MobInstance(
            id = 9666L, kind = MobKind.GOLEM, x = targetPos.x, y = targetPos.y,
            hp = 200, maxHp = 200, sleeping = true, alerted = false
        ).apply { buffs[com.example.game.model.BuffType.FROZEN] = 2 }
        l2.mobs.add(targetMob)
        val afterSwing = testEngine.stepTowardOrAct(s2, targetPos.x, targetPos.y)
        assertTrue("Scythe attack should emit SCYTHE_SWING VFX", afterSwing.vfx.any { it.kind == com.example.game.model.VfxKind.SCYTHE_SWING })
        assertTrue("Crimson Reaper should siphon HP on hit", checkNotNull(afterSwing.hero).hp > 10)
        assertTrue("Crimson Reaper should inflict Bleeding", (targetMob.buffs[com.example.game.model.BuffType.BLEEDING] ?: 0) > 0)
    }

    @Test
    fun armorWearAndRepairToolWork() {
        val engine = GameEngine(Random(3030))
        var state = engine.startNewRun(HeroClass.WARRIOR)
        val hero = checkNotNull(state.hero)
        // Equip sturdy mail armor so DR is clearly > 0 when intact
        val mail = GameCatalogs.starterArmor(HeroClass.WARRIOR).copy(
            defId = "mail", name = "Mail Armor", tier = 3, level = 2, identified = true
        )
        hero.armor = mail
        hero.hp = hero.maxHp
        val maxDur = mail.maxDurability
        assertEquals(maxDur, mail.durability)

        val intactDr = com.example.game.engine.CombatAndItems.heroArmorDr(hero, Random(1))
        assertTrue("Intact armor should grant positive DR", intactDr > 0)

        // Passive non-combat damage (wearArmor = false) does NOT reduce durability
        com.example.game.engine.CombatAndItems.applyHeroDamage(hero, 15, wearArmor = false)
        assertEquals(maxDur, mail.durability)

        // Combat hit (wearArmor = true) reduces armor durability
        com.example.game.engine.CombatAndItems.applyHeroDamage(hero, 20, wearArmor = true)
        val wornArmor = checkNotNull(hero.armor)
        assertTrue("Combat damage must reduce armor durability", wornArmor.durability < maxDur)
        assertFalse(wornArmor.isArmorBroken())

        // Wearing durability down to 0 marks armor broken and removes armor DR
        hero.armor = wornArmor.copy(durability = 1)
        com.example.game.engine.CombatAndItems.applyHeroDamage(hero, 25, wearArmor = true)
        val brokenArmor = checkNotNull(hero.armor)
        assertEquals(0, brokenArmor.durability)
        assertTrue("Armor at 0 durability must be broken", brokenArmor.isArmorBroken())
        assertEquals(0, com.example.game.engine.CombatAndItems.heroArmorDr(hero, Random(1)))

        // Both permanent shops and travelling merchants stock the Repair Tool
        val permShop = engine.openShop(state, depth = 6, isTravelling = false)
        assertTrue("Permanent shop must stock repair_tool", permShop.shopItems.any { it.defId == "repair_tool" })
        val travShop = engine.openShop(state, depth = 1, isTravelling = true)
        assertTrue("Travelling merchant must stock repair_tool", travShop.shopItems.any { it.defId == "repair_tool" })

        // Weapon (sword) wear: landed hits reduce durability, broken blade deals dull damage
        val sword = checkNotNull(hero.weapon).copy(
            defId = "shortsword", name = "Short Sword", tier = 2, baseMin = 6, baseMax = 12,
            durability = 100, maxDurability = 100, identified = true
        )
        hero.weapon = sword
        val brokeEarly = com.example.game.engine.CombatAndItems.wearHeroWeapon(hero, 20)
        assertFalse(brokeEarly)
        val wornSword = checkNotNull(hero.weapon)
        assertTrue("Melee hit must reduce weapon durability", wornSword.durability < sword.maxDurability)

        hero.weapon = wornSword.copy(durability = 1)
        val justBroke = com.example.game.engine.CombatAndItems.wearHeroWeapon(hero, 20)
        assertTrue("wearHeroWeapon must return true when durability hits 0", justBroke)
        val brokenSword = checkNotNull(hero.weapon)
        assertEquals(0, brokenSword.durability)
        assertTrue(brokenSword.isWeaponBroken())

        val dummy = com.example.game.model.MobInstance(
            id = 9901L, kind = MobKind.RAT, x = hero.x + 1, y = hero.y,
            hp = 100, maxHp = 100, sleeping = true, alerted = false
        )
        val dullHit = com.example.game.engine.CombatAndItems.rollHeroAttack(hero, dummy, null, Random(5), state.level)
        assertTrue("Broken sword should report dull hit note", dullHit.note == "dull!")
        assertFalse("Broken sword should not crit", dullHit.isCrit)

        // Buying & using Repair Tool restores BOTH equipped weapon & armor to maxDurability and consumes 1 tool
        hero.gold = 500
        val toolOffer = travShop.shopItems.first { it.defId == "repair_tool" }
        state = engine.buyShopItem(travShop, toolOffer)
        val boughtTool = checkNotNull(checkNotNull(state.hero).backpack.firstOrNull { it.defId == "repair_tool" })
        state = engine.useItem(state, boughtTool)
        val repairedArmor = checkNotNull(checkNotNull(state.hero).armor)
        val repairedSword = checkNotNull(checkNotNull(state.hero).weapon)
        assertEquals(maxDur, repairedArmor.durability)
        assertEquals(sword.maxDurability, repairedSword.durability)
        assertFalse(repairedArmor.isArmorBroken())
        assertFalse(repairedSword.isWeaponBroken())
        assertNull(checkNotNull(state.hero).backpack.firstOrNull { it.defId == "repair_tool" })
    }

    @Test
    fun expansionWandsBossArmorsFoodsAccessoriesAndBalanceWork() {
        // 8 new wands (10 + 8 = 18), 7 boss armors, 16 new foods (5 + 16 = 21), 8 new accessories (12 + 8 = 20)
        assertEquals(18, com.example.game.model.WandKind.entries.size)
        assertEquals(7, com.example.game.data.BossGearCatalog.ALL_BOSS_ARMOR_IDS.size)
        assertEquals(21, com.example.game.model.FoodKind.entries.size)
        assertEquals(20, com.example.game.model.ArtifactKind.entries.size)

        // All 5 standard dungeon bosses have 3000 HP
        listOf(MobKind.GOO, MobKind.TENGU, MobKind.DM300, MobKind.DWARF_KING, MobKind.YOG).forEach { boss ->
            assertEquals("${boss.displayName} must have 3000 HP", 3000, boss.hp)
        }

        // Boss drops 2 distinct Boss Armors; on Floor 20+ also drops a randomized scythe!
        val engine = GameEngine(Random(9090))
        val state = engine.startNewRun(HeroClass.WARRIOR)
        val hero = checkNotNull(state.hero)
        val lvl22 = com.example.game.engine.LevelGenerator.generate(22, emptySet(), emptySet(), Random(9090))
        val bossPos = com.example.game.model.GridPos(hero.x + 1, hero.y)
        lvl22.setTile(bossPos.x, bossPos.y, com.example.game.model.Tile.FLOOR)
        lvl22.mobs.add(
            com.example.game.model.MobInstance(
                id = 9991L, kind = MobKind.DWARF_KING, x = bossPos.x, y = bossPos.y,
                hp = 0, maxHp = 3000, sleeping = false, alerted = true
            )
        )
        engine.waitTurn(state.copy(level = lvl22))
        val dropped = lvl22.heaps[bossPos]?.items.orEmpty()
        val bossArmorDrops = dropped.filter { com.example.game.data.BossGearCatalog.isBossArmor(it.defId) }
        assertEquals("Boss must drop 2 distinct Boss Armors", 2, bossArmorDrops.map { it.defId }.distinct().size)
        assertTrue("Floor 20+ boss must also drop a scythe", dropped.any { com.example.game.data.ScytheCatalog.isScythe(it.defId) })

        // Shops & travelling traders stock multiple foods from the expanded pool & buyable accessories
        val shopStock = engine.openShop(state, depth = 8, isTravelling = false).shopItems
        assertTrue("Permanent shop should stock >= 4 foods", shopStock.count { it.category == com.example.game.model.ItemCategory.FOOD } >= 4)
        assertTrue("Permanent shop should stock accessories", shopStock.any { it.category == com.example.game.model.ItemCategory.ARTIFACT })

        val traderStock = engine.openShop(state, depth = 8, isTravelling = true).shopItems
        assertTrue("Travelling trader should stock >= 3 foods", traderStock.count { it.category == com.example.game.model.ItemCategory.FOOD } >= 3)

        // Balanced damage check: even +3 Violet Scythe stays well below 200 damage per hit!
        val violet = com.example.game.data.ScytheCatalog.createScythe(com.example.game.data.ScytheCatalog.ID_VIOLET, level = 3)
        hero.weapon = violet
        hero.str = 22
        val target = com.example.game.model.MobInstance(
            id = 9992L, kind = MobKind.GOLEM, x = hero.x + 1, y = hero.y,
            hp = 500, maxHp = 500, sleeping = false, alerted = true
        )
        val maxObserved = (1..20).maxOf {
            com.example.game.engine.CombatAndItems.rollHeroAttack(hero, target, null, Random(it), state.level).damage
        }
        assertTrue("Violet Scythe +3 max base hit ($maxObserved) must be far below 200", maxObserved < 90)
    }

    @Test
    fun backgroundMusicTrackSelectionAndLifecycleWork() {
        assertEquals(
            com.example.game.engine.MusicTrack.MENU,
            com.example.game.engine.BackgroundMusic.selectTrack(com.example.game.model.ScreenState.TITLE, hasBoss = false)
        )
        assertEquals(
            com.example.game.engine.MusicTrack.MENU,
            com.example.game.engine.BackgroundMusic.selectTrack(com.example.game.model.ScreenState.HERO_SELECT, hasBoss = false)
        )
        assertEquals(
            com.example.game.engine.MusicTrack.DUNGEON,
            com.example.game.engine.BackgroundMusic.selectTrack(com.example.game.model.ScreenState.PLAYING, hasBoss = false)
        )
        assertEquals(
            com.example.game.engine.MusicTrack.BOSS,
            com.example.game.engine.BackgroundMusic.selectTrack(com.example.game.model.ScreenState.PLAYING, hasBoss = true)
        )
        assertEquals(
            com.example.game.engine.MusicTrack.MENU,
            com.example.game.engine.BackgroundMusic.selectTrack(com.example.game.model.ScreenState.VICTORY, hasBoss = false)
        )

        val bgm = com.example.game.engine.BackgroundMusic()
        bgm.setEnabled(false)
        bgm.setTrack(com.example.game.engine.MusicTrack.MENU)
        assertEquals(com.example.game.engine.MusicTrack.MENU, bgm.currentTrack)
        bgm.pause()
        bgm.resume()
        bgm.release()
        assertEquals(com.example.game.engine.MusicTrack.NONE, bgm.currentTrack)
    }
}
