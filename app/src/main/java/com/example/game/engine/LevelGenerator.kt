package com.example.game.engine

import com.example.game.data.GameCatalogs
import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

private data class Room(val x: Int, val y: Int, val w: Int, val h: Int) {
    val cx: Int get() = x + w / 2
    val cy: Int get() = y + h / 2
    fun intersects(other: Room, pad: Int = 1): Boolean =
        x - pad < other.x + other.w && x + w + pad > other.x &&
            y - pad < other.y + other.h && y + h + pad > other.y
}

object LevelGenerator {

    fun generate(
        depth: Int,
        identifiedPotions: Set<PotionKind>,
        identifiedScrolls: Set<ScrollKind>,
        rng: Random = Random(System.nanoTime()),
        shopFloors: Set<Int> = setOf(6, 12, 18, 23)
    ): DungeonLevel {
        val bossKind = GameCatalogs.bossForDepth(depth)
        return if (bossKind != null) {
            generateBossLevel(depth, bossKind, identifiedPotions, identifiedScrolls, rng, shopFloors)
        } else {
            generateStandardLevel(depth, identifiedPotions, identifiedScrolls, rng, shopFloors)
        }
    }

    private fun generateBossLevel(
        depth: Int,
        bossKind: MobKind,
        identifiedPotions: Set<PotionKind>,
        identifiedScrolls: Set<ScrollKind>,
        rng: Random,
        shopFloors: Set<Int>
    ): DungeonLevel {
        val w = 22
        val h = 22
        val tiles = Array(w * h) { Tile.WALL }
        val level = DungeonLevel(
            depth = depth,
            width = w,
            height = h,
            tiles = tiles,
            explored = BooleanArray(w * h),
            visible = BooleanArray(w * h),
            entrance = GridPos(11, 18),
            exit = GridPos(11, 3),
            feeling = when (bossKind) {
                MobKind.GOO -> "You hear water dripping and foul bubbling..."
                MobKind.TENGU -> "Silent shadows dart across the prison courtyard."
                MobKind.DM300 -> "The floor rumbles with mechanical thunder!"
                MobKind.DWARF_KING -> "Ancient banners hang over a silent throne room."
                else -> "A suffocating presence awaits in the abyss."
            }
        )
        // Outer arena
        for (y in 2 until h - 2) {
            for (x in 2 until w - 2) {
                level.setTile(x, y, if (y == 3 || y == h - 3) Tile.FLOOR_SPECIAL else Tile.FLOOR)
            }
        }
        // Columns & terrain themed per boss
        when (bossKind) {
            MobKind.GOO -> {
                for (y in 6..15) for (x in 5..16) {
                    if (rng.nextFloat() < 0.35f) level.setTile(x, y, Tile.WATER)
                }
                listOf(GridPos(7, 7), GridPos(14, 7), GridPos(7, 13), GridPos(14, 13)).forEach {
                    level.setTile(it.x, it.y, Tile.WALL)
                }
            }
            MobKind.TENGU -> {
                for (x in 5..16 step 3) {
                    level.setTile(x, 8, Tile.WALL)
                    level.setTile(x, 12, Tile.WALL)
                }
                for (i in 0 until 6) {
                    val tp = GridPos(4 + rng.nextInt(14), 6 + rng.nextInt(10))
                    if (level.tileAt(tp.x, tp.y) == Tile.FLOOR) {
                        level.setTile(tp.x, tp.y, Tile.TRAP_VISIBLE)
                        level.traps[tp] = TrapKind.BURNING
                    }
                }
            }
            MobKind.DM300 -> {
                listOf(GridPos(5, 5), GridPos(16, 5), GridPos(5, 15), GridPos(16, 15)).forEach {
                    level.setTile(it.x, it.y, Tile.PEDESTAL)
                }
                for (y in 8..12) for (x in 9..12) if (rng.nextFloat() < 0.3f) level.setTile(x, y, Tile.EMBERS)
                listOf(GridPos(8, 7), GridPos(13, 7), GridPos(8, 13), GridPos(13, 13)).forEach {
                    level.setTile(it.x, it.y, Tile.WALL)
                }
            }
            MobKind.DWARF_KING -> {
                for (x in 4..17 step 3) {
                    level.setTile(x, 6, Tile.WALL_DECO)
                    level.setTile(x, 14, Tile.WALL_DECO)
                }
                for (y in 7..13) level.setTile(11, y, Tile.FLOOR_SPECIAL)
            }
            else -> {
                for (y in 5..16) for (x in 5..16) {
                    val d = (x - 11) * (x - 11) + (y - 10) * (y - 10)
                    if (d in 40..52 && rng.nextFloat() < 0.35f) level.setTile(x, y, Tile.EMBERS)
                    if (d in 1..4) level.setTile(x, y, Tile.FLOOR_SPECIAL)
                }
            }
        }
        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        // Exit stairs appear unlocked on boss floor only visually or open after boss dies (we guard descent in GameEngine!)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)

        // Boss spawn
        val boss = MobInstance(
            id = GameCatalogs.newId(),
            kind = bossKind,
            x = 11, y = 7,
            hp = bossKind.hp,
            maxHp = bossKind.hp,
            sleeping = false,
            alerted = true
        )
        level.mobs.add(boss)

        // Helpful healing potion + ration in entrance corner
        val p1 = GridPos(9, 17)
        val p2 = GridPos(13, 17)
        level.heaps[p1] = Heap(p1, listOf(GameCatalogs.createPotion(PotionKind.HEALING, PotionKind.HEALING in identifiedPotions)))
        level.heaps[p2] = Heap(p2, listOf(GameCatalogs.createScroll(ScrollKind.UPGRADE, ScrollKind.UPGRADE in identifiedScrolls)))

        // Decorate border walls
        for (i in level.tiles.indices) {
            if (level.tiles[i] == Tile.WALL && rng.nextFloat() < 0.14f) level.tiles[i] = Tile.WALL_DECO
        }
        val finalShopPos = if (depth in shopFloors) GridPos(5, 17) else null
        val travPos = GridPos(16, 17)
        finalShopPos?.let { level.setTile(it.x, it.y, Tile.FLOOR_SPECIAL) }
        level.setTile(travPos.x, travPos.y, Tile.FLOOR_SPECIAL)
        return level.copy(shopPos = finalShopPos, travellingMerchantPos = travPos)
    }

    private fun generateStandardLevel(
        depth: Int,
        identifiedPotions: Set<PotionKind>,
        identifiedScrolls: Set<ScrollKind>,
        rng: Random,
        shopFloors: Set<Int>
    ): DungeonLevel {
        val w = 28
        val h = 28
        val tiles = Array(w * h) { Tile.WALL }
        val rooms = mutableListOf<Room>()
        val targetRooms = 7 + rng.nextInt(4)

        var attempts = 0
        while (rooms.size < targetRooms && attempts < 140) {
            attempts++
            val rw = 4 + rng.nextInt(5)
            val rh = 4 + rng.nextInt(5)
            val rx = 1 + rng.nextInt(w - rw - 2)
            val ry = 1 + rng.nextInt(h - rh - 2)
            val cand = Room(rx, ry, rw, rh)
            if (rooms.none { it.intersects(cand, pad = 1) }) {
                rooms.add(cand)
            }
        }
        if (rooms.size < 3) {
            rooms.clear()
            rooms.add(Room(2, 2, 6, 6))
            rooms.add(Room(11, 2, 6, 6))
            rooms.add(Room(2, 12, 6, 6))
            rooms.add(Room(12, 12, 7, 7))
        }

        // Carve rooms
        rooms.forEachIndexed { idx, r ->
            val special = idx == rooms.lastIndex || (idx >= 2 && rng.nextFloat() < 0.25f)
            for (y in r.y until r.y + r.h) {
                for (x in r.x until r.x + r.w) {
                    tiles[y * w + x] = if (special && (x == r.x || x == r.x + r.w - 1 || y == r.y || y == r.y + r.h - 1)) {
                        Tile.FLOOR_SPECIAL
                    } else Tile.FLOOR
                }
            }
        }

        // Connect rooms sequentially + 2 extra loop corridors
        val level = DungeonLevel(
            depth = depth, width = w, height = h, tiles = tiles,
            explored = BooleanArray(w * h), visible = BooleanArray(w * h),
            entrance = GridPos(rooms.first().cx, rooms.first().cy),
            exit = GridPos(rooms.last().cx, rooms.last().cy)
        )
        for (i in 0 until rooms.size - 1) {
            carveCorridor(level, rooms[i], rooms[i + 1], rng)
        }
        if (rooms.size >= 4) {
            repeat(2) {
                val a = rooms[rng.nextInt(rooms.size)]
                val b = rooms[rng.nextInt(rooms.size)]
                if (a != b) carveCorridor(level, a, b, rng)
            }
        }

        // Place doors where corridors meet room walls
        for (r in rooms) {
            for (x in r.x until r.x + r.w) {
                tryPlaceDoor(level, x, r.y - 1)
                tryPlaceDoor(level, x, r.y + r.h)
            }
            for (y in r.y until r.y + r.h) {
                tryPlaceDoor(level, r.x - 1, y)
                tryPlaceDoor(level, r.x + r.w, y)
            }
        }

        // Terrain dressing: water pools, grass patches, embers, chasm corners
        for (r in rooms.drop(1)) {
            val roll = rng.nextFloat()
            when {
                roll < 0.28f -> { // Water room
                    for (y in r.y until r.y + r.h) for (x in r.x until r.x + r.w) {
                        if (rng.nextFloat() < 0.55f) level.setTile(x, y, Tile.WATER)
                    }
                }
                roll < 0.54f -> { // Overgrown garden / surprise-attack grass
                    for (y in r.y until r.y + r.h) for (x in r.x until r.x + r.w) {
                        if (rng.nextFloat() < 0.62f) {
                            level.setTile(x, y, if (rng.nextFloat() < 0.68f) Tile.HIGH_GRASS else Tile.GRASS)
                        }
                    }
                }
                roll < 0.66f -> {
                    for (y in r.y + 1 until r.y + r.h - 1) for (x in r.x + 1 until r.x + r.w - 1) {
                        if (rng.nextFloat() < 0.5f) level.setTile(x, y, Tile.EMBERS)
                    }
                }
            }
        }

        // Place entrance & exit stairs
        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)

        // Optional Alchemy Pot room
        if (depth % 3 == 0 && rooms.size >= 4) {
            val alchRoom = rooms[2]
            level.setTile(alchRoom.cx, alchRoom.cy, Tile.ALCHEMY)
        }

        // Merchant shop spawns randomly every 5-10 floors (handled below via shopFloors)

        // Traps (mix of hidden & visible)
        val trapCount = 4 + depth / 2 + rng.nextInt(4)
        repeat(trapCount) {
            val pos = randomOpenTile(level, rooms, rng, avoidStairs = true) ?: return@repeat
            if (level.tileAt(pos.x, pos.y) == Tile.FLOOR) {
                val visible = rng.nextFloat() < 0.45f
                level.setTile(pos.x, pos.y, if (visible) Tile.TRAP_VISIBLE else Tile.TRAP_HIDDEN)
                val trapPool = TrapKind.entries
                level.traps[pos] = trapPool[rng.nextInt(trapPool.size)]
            }
        }

        // Loot placement (guarantees Upgrade & Strength pacing like Pixel Dungeon!)
        val itemsToDrop = mutableListOf<Pair<ItemInstance, Boolean>>() // item to isChest
        // Guaranteed 1 Scroll of Upgrade per floor
        itemsToDrop.add(GameCatalogs.createScroll(ScrollKind.UPGRADE, ScrollKind.UPGRADE in identifiedScrolls) to false)
        // Guaranteed 1 Potion of Strength on even/odd region cadence (1,3, 6,8, 11,13, 16,18, 21,23)
        if (depth % 5 in listOf(1, 3)) {
            itemsToDrop.add(GameCatalogs.createPotion(PotionKind.STRENGTH, PotionKind.STRENGTH in identifiedPotions) to false)
        }
        // Guaranteed food ration every floor
        itemsToDrop.add(GameCatalogs.createFood(if (rng.nextFloat() < 0.25f) "Pasty" else "Food Ration") to false)
        // Random potions, scrolls & seeds
        repeat(2) { itemsToDrop.add(GameCatalogs.randomPotion(rng, identifiedPotions) to false) }
        repeat(1 + rng.nextInt(2)) { itemsToDrop.add(GameCatalogs.randomScroll(rng, identifiedScrolls) to false) }
        repeat(1 + rng.nextInt(2)) { itemsToDrop.add(GameCatalogs.randomSeed(rng) to false) }
        // Equipment drop
        itemsToDrop.add(GameCatalogs.randomWeaponForDepth(depth, rng) to (rng.nextFloat() < 0.4f))
        itemsToDrop.add(GameCatalogs.randomArmorForDepth(depth, rng) to (rng.nextFloat() < 0.4f))
        if (rng.nextFloat() < 0.45f) itemsToDrop.add(GameCatalogs.randomThrown(depth, rng) to false)
        if (rng.nextFloat() < 0.32f) itemsToDrop.add(GameCatalogs.randomAccessory(rng) to true)
        if (rng.nextFloat() < 0.55f) itemsToDrop.add(GameCatalogs.randomWand(depth, rng) to (rng.nextFloat() < 0.45f))
        if (rng.nextFloat() < 0.40f) itemsToDrop.add(com.example.game.data.ScytheCatalog.randomLootScythe(depth, rng) to (rng.nextFloat() < 0.35f))
        // Floor 16: guaranteed deadly relic pedestal (Unobtainable Scythe / Bloodblade!)
        if (depth == 16) {
            itemsToDrop.add(GameCatalogs.createDeadlyFloor16Weapon(rng) to true)
        }
        // Gold piles
        repeat(2 + rng.nextInt(3)) {
            itemsToDrop.add(GameCatalogs.createGold(18 + depth * 14 + rng.nextInt(30)) to false)
        }

        var lockedChestCreated = false
        for ((item, chest) in itemsToDrop) {
            val isFloor16Relic = item.defId == "unobtainable_scythe" || item.defId == "bloodblade"
            val pos = if (isFloor16Relic) {
                (0 until 40).firstNotNullOfOrNull {
                    randomOpenTile(level, rooms, rng, avoidStairs = true)?.takeUnless { level.heaps.containsKey(it) }
                } ?: continue
            } else {
                randomOpenTile(level, rooms, rng, avoidStairs = true) ?: continue
            }
            if (level.heaps.containsKey(pos)) continue
            if (chest && !isFloor16Relic && rng.nextFloat() < 0.2f && depth >= 2) {
                // Sneaky Mimic disguised as a chest!
                val mimic = MobInstance(
                    id = GameCatalogs.newId(),
                    kind = MobKind.MIMIC,
                    x = pos.x, y = pos.y,
                    hp = 16 + depth * 5,
                    maxHp = 16 + depth * 5,
                    sleeping = true,
                    stolenItem = item
                )
                level.mobs.add(mimic)
                continue
            }
            val lock = chest && !lockedChestCreated && rng.nextFloat() < 0.5f
            if (lock) {
                lockedChestCreated = true
                // Spawn matching Golden Key elsewhere on floor
                val keyPos = randomOpenTile(level, rooms, rng, avoidStairs = true)
                if (keyPos != null && !level.heaps.containsKey(keyPos)) {
                    level.heaps[keyPos] = Heap(keyPos, listOf(GameCatalogs.createKey(golden = true)))
                }
            }
            level.heaps[pos] = Heap(pos, listOf(item), lockedChest = lock, isChest = chest)
        }

        // Convert 1-2 room doors to secret doors on deeper floors
        if (depth >= 2 && rng.nextFloat() < 0.55f) {
            val doors = mutableListOf<GridPos>()
            for (y in 1 until h - 1) for (x in 1 until w - 1) {
                if (level.tileAt(x, y) == Tile.DOOR) doors.add(GridPos(x, y))
            }
            if (doors.size > 4) {
                val pick = doors[rng.nextInt(doors.size)]
                // Only hide if room still has alternate path (check via BFS after temporary hide)
                level.setTile(pick.x, pick.y, Tile.SECRET_DOOR)
                if (PathfindingAndFov.findPath(level, level.entrance, level.exit, allowGoalMob = true, avoidTraps = false).isEmpty()) {
                    level.setTile(pick.x, pick.y, Tile.DOOR)
                }
            }
        }

        // Spawn monsters based on depth rotation
        val mobCount = (4 + depth / 2 + rng.nextInt(3)).coerceAtMost(13)
        val nonStartRooms = rooms.drop(1)
        repeat(mobCount) {
            val r = nonStartRooms[rng.nextInt(nonStartRooms.size)]
            val mx = r.x + rng.nextInt(r.w)
            val my = r.y + rng.nextInt(r.h)
            if (level.tileAt(mx, my).passable && level.mobAt(mx, my) == null && GridPos(mx, my) != level.entrance) {
                val kind = GameCatalogs.pickMob(depth, rng)
                val mob = MobInstance(
                    id = GameCatalogs.newId(),
                    kind = kind,
                    x = mx, y = my,
                    hp = kind.hp, maxHp = kind.hp,
                    sleeping = rng.nextFloat() < 0.65f
                )
                level.mobs.add(mob)
                // Ghouls spawn in pairs!
                if (kind == MobKind.GHOUL) {
                    val adj = PathfindingAndFov.DIRS_8.firstOrNull {
                        val ax = mx + it.x; val ay = my + it.y
                        level.tileAt(ax, ay).passable && level.mobAt(ax, ay) == null
                    }
                    if (adj != null) {
                        val p2 = MobInstance(
                            id = GameCatalogs.newId(), kind = MobKind.GHOUL,
                            x = mx + adj.x, y = my + adj.y,
                            hp = kind.hp, maxHp = kind.hp, sleeping = true, partnerId = mob.id
                        )
                        mob.partnerId = p2.id
                        level.mobs.add(p2)
                    }
                }
            }
        }

        // Decorate walls
        for (i in level.tiles.indices) {
            if (level.tiles[i] == Tile.WALL && rng.nextFloat() < 0.14f) level.tiles[i] = Tile.WALL_DECO
        }

        val finalShopPos = if (depth in shopFloors && rooms.size >= 3) {
            GridPos(rooms[1].cx, rooms[1].cy)
        } else null

        val travellingMerchantPos = run {
            val preferred = (0 until 60).firstNotNullOfOrNull {
                randomOpenTile(level, rooms, rng, avoidStairs = true)?.takeUnless { p ->
                    p == finalShopPos || level.heaps.containsKey(p) || level.mobAt(p.x, p.y) != null
                }
            }
            preferred ?: (0 until h).firstNotNullOfOrNull { ty ->
                (0 until w).firstNotNullOfOrNull { tx ->
                    val p = GridPos(tx, ty)
                    if (level.tileAt(tx, ty).passable && p != level.entrance && p != level.exit && p != finalShopPos && level.tileAt(tx, ty) != Tile.ALCHEMY) p else null
                }
            }
        }

        val feeling = when {
            depth == 1 -> "Welcome to the Sewers. A travelling merchant trades nearby!"
            depth == 16 -> "A forbidden aura emanates from a deadly relic on this floor..."
            finalShopPos != null -> "You hear the clink of a merchant's shop and a travelling trader nearby."
            else -> ""
        }

        return level.copy(shopPos = finalShopPos, travellingMerchantPos = travellingMerchantPos, feeling = feeling)
    }

    private fun carveCorridor(level: DungeonLevel, a: Room, b: Room, rng: Random) {
        var x = a.cx
        var y = a.cy
        val horizontalFirst = rng.nextBoolean()
        if (horizontalFirst) {
            val stepX = if (b.cx >= x) 1 else -1
            while (x != b.cx) {
                if (level.tileAt(x, y) == Tile.WALL) level.setTile(x, y, Tile.FLOOR)
                x += stepX
            }
            val stepY = if (b.cy >= y) 1 else -1
            while (y != b.cy) {
                if (level.tileAt(x, y) == Tile.WALL) level.setTile(x, y, Tile.FLOOR)
                y += stepY
            }
        } else {
            val stepY = if (b.cy >= y) 1 else -1
            while (y != b.cy) {
                if (level.tileAt(x, y) == Tile.WALL) level.setTile(x, y, Tile.FLOOR)
                y += stepY
            }
            val stepX = if (b.cx >= x) 1 else -1
            while (x != b.cx) {
                if (level.tileAt(x, y) == Tile.WALL) level.setTile(x, y, Tile.FLOOR)
                x += stepX
            }
        }
    }

    private fun tryPlaceDoor(level: DungeonLevel, x: Int, y: Int) {
        if (!level.inBounds(x, y)) return
        if (level.tileAt(x, y) != Tile.FLOOR) return
        val wallN = !level.tileAt(x, y - 1).passable
        val wallS = !level.tileAt(x, y + 1).passable
        val wallW = !level.tileAt(x - 1, y).passable
        val wallE = !level.tileAt(x + 1, y).passable
        if ((wallW && wallE && !wallN && !wallS) || (wallN && wallS && !wallW && !wallE)) {
            level.setTile(x, y, Tile.DOOR)
        }
    }

    private fun randomOpenTile(level: DungeonLevel, rooms: List<Room>, rng: Random, avoidStairs: Boolean): GridPos? {
        repeat(50) {
            val r = rooms[rng.nextInt(rooms.size)]
            val x = r.x + rng.nextInt(max(1, r.w))
            val y = r.y + rng.nextInt(max(1, r.h))
            val p = GridPos(x, y)
            if (!level.tileAt(x, y).passable) return@repeat
            if (avoidStairs && (p == level.entrance || p == level.exit)) return@repeat
            if (level.tileAt(x, y) == Tile.DOOR || level.tileAt(x, y) == Tile.ALCHEMY) return@repeat
            return p
        }
        return null
    }

    fun generateCastleRaid(playerClass: HeroClass): DungeonLevel {
        val w = 36
        val h = 36
        val tiles = Array(w * h) { Tile.FLOOR }
        val level = DungeonLevel(
            depth = 99,
            width = w,
            height = h,
            tiles = tiles,
            explored = BooleanArray(w * h) { true },
            visible = BooleanArray(w * h),
            entrance = GridPos(w / 2, h - 6),
            exit = GridPos(w / 2, 5),
            feeling = "The banners of the Grand Castle tremble before an ancient dread..."
        )

        // Outer battlements
        for (x in 0 until w) {
            level.setTile(x, 0, Tile.WALL)
            level.setTile(x, 1, Tile.WALL)
            level.setTile(x, h - 1, Tile.WALL)
            level.setTile(x, h - 2, Tile.WALL)
        }
        for (y in 0 until h) {
            level.setTile(0, y, Tile.WALL)
            level.setTile(1, y, Tile.WALL)
            level.setTile(w - 1, y, Tile.WALL)
            level.setTile(w - 2, y, Tile.WALL)
        }

        // Corner guard towers with torch walls
        val corners = listOf(Pair(2, 2), Pair(w - 7, 2), Pair(2, h - 7), Pair(w - 7, h - 7))
        for ((cx, cy) in corners) {
            for (dy in 0..4) for (dx in 0..4) {
                val tx = cx + dx; val ty = cy + dy
                val edge = dx == 0 || dx == 4 || dy == 0 || dy == 4
                if (edge && !(dx == 2 || dy == 2)) {
                    level.setTile(tx, ty, Tile.WALL_DECO)
                } else {
                    level.setTile(tx, ty, Tile.FLOOR_SPECIAL)
                }
            }
        }

        // Royal moat/fountain channels flanking the grand courtyard
        for (y in 9..26) {
            if (y !in 16..19) {
                for (x in listOf(4, 5, w - 6, w - 5)) {
                    level.setTile(x, y, Tile.WATER)
                }
            }
        }

        // Royal crimson carpet avenue leading north to the throne room
        for (y in 4 until h - 4) {
            for (x in (w / 2 - 2)..(w / 2 + 2)) {
                level.setTile(x, y, Tile.FLOOR_SPECIAL)
            }
        }
        // Grand throne dais
        for (y in 4..10) {
            for (x in 11 until w - 11) {
                level.setTile(x, y, Tile.FLOOR_SPECIAL)
            }
        }

        // Pillared colonnade with flickering torches
        for (y in listOf(12, 16, 20, 24)) {
            for (x in listOf(10, 14, w - 15, w - 11)) {
                level.setTile(x, y, Tile.WALL_DECO)
            }
        }

        // Torch-lit wall accents along north & side walls
        for (x in 5 until w - 5 step 4) {
            level.setTile(x, 1, Tile.WALL_DECO)
        }
        for (y in 5 until h - 5 step 5) {
            level.setTile(1, y, Tile.WALL_DECO)
            level.setTile(w - 2, y, Tile.WALL_DECO)
        }

        // Side lush courtyard gardens
        for (y in 13..22) {
            for (x in 7..8) level.setTile(x, y, Tile.GRASS)
            for (x in (w - 9)..(w - 8)) level.setTile(x, y, Tile.GRASS)
        }

        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)

        // Reveal the entire castle immediately so the player sees the boss & allies
        for (i in level.explored.indices) level.explored[i] = true

        // Big Baller Boss — 7000 HP!
        level.mobs.add(
            MobInstance(
                id = GameCatalogs.newId(),
                kind = MobKind.BIG_BALLER,
                x = w / 2 - 4,
                y = 9,
                hp = 7000,
                maxHp = 7000,
                sleeping = false,
                alerted = true
            )
        )
        // Big Noob Boss — 7000 HP!
        level.mobs.add(
            MobInstance(
                id = GameCatalogs.newId(),
                kind = MobKind.BIG_NOOB,
                x = w / 2 + 4,
                y = 9,
                hp = 7000,
                maxHp = 7000,
                sleeping = false,
                alerted = true
            )
        )

        // Spawn allied hero squad flanking the player to help defeat Big Baller & Big Noob
        val allAllies = listOf(
            HeroClass.WARRIOR to MobKind.ALLY_WARRIOR,
            HeroClass.MAGE to MobKind.ALLY_MAGE,
            HeroClass.ROGUE to MobKind.ALLY_ROGUE,
            HeroClass.HUNTRESS to MobKind.ALLY_HUNTRESS,
            HeroClass.DUELIST to MobKind.ALLY_DUELIST,
            HeroClass.CLERIC to MobKind.ALLY_CLERIC,
            HeroClass.BLOXY to MobKind.ALLY_BLOXY,
            HeroClass.MIKU to MobKind.ALLY_MIKU
        ).filter { it.first != playerClass }.map { it.second }

        val allySpots = listOf(
            GridPos(w / 2 - 3, h - 8),
            GridPos(w / 2 + 3, h - 8),
            GridPos(w / 2 - 2, h - 10),
            GridPos(w / 2 + 2, h - 10),
            GridPos(w / 2 - 4, h - 11),
            GridPos(w / 2 + 4, h - 11),
            GridPos(w / 2, h - 12)
        )
        allAllies.zip(allySpots).forEach { (kind, p) ->
            level.mobs.add(
                MobInstance(
                    id = GameCatalogs.newId(),
                    kind = kind,
                    x = p.x,
                    y = p.y,
                    hp = kind.hp,
                    maxHp = kind.hp,
                    sleeping = false,
                    alerted = true,
                    allied = true
                )
            )
        }

        // Extra decorative healing fountain loot piles in the side gardens
        level.heaps[GridPos(7, 17)] = Heap(GridPos(7, 17), listOf(GameCatalogs.createPotion(PotionKind.HEALING, identified = true, qty = 5)))
        level.heaps[GridPos(w - 8, 17)] = Heap(GridPos(w - 8, 17), listOf(GameCatalogs.createGold(500)))

        return level
    }

    fun generateFloor98SecretShop(): DungeonLevel {
        val w = 22
        val h = 22
        val tiles = Array(w * h) { Tile.FLOOR }
        val level = DungeonLevel(
            depth = 98,
            width = w,
            height = h,
            tiles = tiles,
            explored = BooleanArray(w * h) { true },
            visible = BooleanArray(w * h),
            entrance = GridPos(w / 2, 4),
            exit = GridPos(w / 2, h - 4),
            shopPos = GridPos(w / 2, h / 2),
            feeling = "Welcome to the Secret Sanctum! Visit the Merchant for teleporters, forbidden weapons & allies."
        )
        for (x in 0 until w) {
            level.setTile(x, 0, Tile.WALL); level.setTile(x, 1, Tile.WALL_DECO)
            level.setTile(x, h - 1, Tile.WALL); level.setTile(x, h - 2, Tile.WALL_DECO)
        }
        for (y in 0 until h) {
            level.setTile(0, y, Tile.WALL); level.setTile(1, y, Tile.WALL_DECO)
            level.setTile(w - 1, y, Tile.WALL); level.setTile(w - 2, y, Tile.WALL_DECO)
        }
        for (y in 3 until h - 3) for (x in (w / 2 - 2)..(w / 2 + 2)) level.setTile(x, y, Tile.FLOOR_SPECIAL)
        for (x in 3 until w - 3) for (y in (h / 2 - 2)..(h / 2 + 2)) level.setTile(x, y, Tile.FLOOR_SPECIAL)
        for (p in listOf(GridPos(5, 5), GridPos(w - 6, 5), GridPos(5, h - 6), GridPos(w - 6, h - 6))) {
            level.setTile(p.x, p.y, Tile.WATER)
        }
        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)
        return level
    }

    fun generateBossWorld(): DungeonLevel {
        val w = 28
        val h = 28
        val tiles = Array(w * h) { Tile.FLOOR }
        val level = DungeonLevel(
            depth = 101,
            width = w,
            height = h,
            tiles = tiles,
            explored = BooleanArray(w * h) { true },
            visible = BooleanArray(w * h),
            entrance = GridPos(w / 2, h - 5),
            exit = GridPos(w / 2, 4),
            feeling = "BOSS WORLD — All 5 ancient dungeon lords awaken together!"
        )
        for (x in 0 until w) { level.setTile(x, 0, Tile.WALL); level.setTile(x, 1, Tile.WALL_DECO); level.setTile(x, h - 1, Tile.WALL) }
        for (y in 0 until h) { level.setTile(0, y, Tile.WALL); level.setTile(w - 1, y, Tile.WALL) }
        for (y in 4 until h - 4) level.setTile(w / 2, y, Tile.FLOOR_SPECIAL)
        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)

        val bosses = listOf(
            MobKind.GOO to GridPos(8, 10),
            MobKind.TENGU to GridPos(20, 10),
            MobKind.DM300 to GridPos(9, 16),
            MobKind.DWARF_KING to GridPos(19, 16),
            MobKind.YOG to GridPos(w / 2, 7)
        )
        bosses.forEach { (kind, p) ->
            level.mobs.add(MobInstance(GameCatalogs.newId(), kind, p.x, p.y, kind.hp, kind.hp, sleeping = false, alerted = true))
        }
        level.heaps[GridPos(w / 2 - 4, h - 6)] = Heap(GridPos(w / 2 - 4, h - 6), listOf(GameCatalogs.createPotion(PotionKind.HEALING, true, 10)))
        level.heaps[GridPos(w / 2 + 4, h - 6)] = Heap(GridPos(w / 2 + 4, h - 6), listOf(GameCatalogs.createGold(100_000)))
        return level
    }

    fun generateEnemyWorld(rng: Random): DungeonLevel {
        val w = 30
        val h = 30
        val tiles = Array(w * h) { Tile.FLOOR }
        val level = DungeonLevel(
            depth = 102,
            width = w,
            height = h,
            tiles = tiles,
            explored = BooleanArray(w * h) { true },
            visible = BooleanArray(w * h),
            entrance = GridPos(w / 2, h - 5),
            exit = GridPos(w / 2, 4),
            feeling = "ENEMY WORLD — An endless swarm of elite monsters rushes toward you!"
        )
        for (x in 0 until w) { level.setTile(x, 0, Tile.WALL); level.setTile(x, 1, Tile.WALL_DECO); level.setTile(x, h - 1, Tile.WALL) }
        for (y in 0 until h) { level.setTile(0, y, Tile.WALL); level.setTile(w - 1, y, Tile.WALL) }
        for (y in 8..22 step 4) for (x in 6..24 step 6) level.setTile(x, y, Tile.WALL_DECO)
        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)

        val elitePool = listOf(
            MobKind.EVIL_EYE, MobKind.SCORPIO, MobKind.SUCCUBUS, MobKind.RIPPER,
            MobKind.GOLEM, MobKind.MONK, MobKind.WARLOCK, MobKind.BRUTE,
            MobKind.DM200, MobKind.GUARD, MobKind.NECROMANCER, MobKind.ELEMENTAL_FIRE
        )
        var spawned = 0
        repeat(80) {
            if (spawned >= 26) return@repeat
            val mx = 2 + rng.nextInt(w - 4)
            val my = 2 + rng.nextInt(h - 9)
            if (level.tileAt(mx, my).passable && level.mobAt(mx, my) == null) {
                val k = elitePool[rng.nextInt(elitePool.size)]
                level.mobs.add(MobInstance(GameCatalogs.newId(), k, mx, my, k.hp, k.hp, sleeping = false, alerted = true))
                spawned++
            }
        }
        return level
    }

    fun generateFarmWorld(rng: Random): DungeonLevel {
        val w = 26
        val h = 26
        val tiles = Array(w * h) { Tile.GRASS }
        val level = DungeonLevel(
            depth = 103,
            width = w,
            height = h,
            tiles = tiles,
            explored = BooleanArray(w * h) { true },
            visible = BooleanArray(w * h),
            entrance = GridPos(w / 2, h - 5),
            exit = GridPos(w / 2, 4),
            feeling = "FARM WORLD — Harvest endless gold, chests, potions, seeds & feasts!"
        )
        for (x in 0 until w) { level.setTile(x, 0, Tile.WALL); level.setTile(x, h - 1, Tile.WALL) }
        for (y in 0 until h) { level.setTile(0, y, Tile.WALL); level.setTile(w - 1, y, Tile.WALL) }
        for (y in 3 until h - 3) for (x in (w / 2 - 1)..(w / 2 + 1)) level.setTile(x, y, Tile.FLOOR_SPECIAL)
        for (y in 6..20 step 5) for (x in 4..21) if (x !in (w / 2 - 2)..(w / 2 + 2)) level.setTile(x, y, Tile.WATER)
        level.setTile(level.entrance.x, level.entrance.y, Tile.ENTRANCE)
        level.setTile(level.exit.x, level.exit.y, Tile.EXIT)

        // Rich harvest piles across the lush garden
        for (y in 4 until h - 4 step 3) {
            for (x in 3 until w - 3 step 4) {
                val p = GridPos(x, y)
                if (!level.tileAt(x, y).passable || p == level.entrance || p == level.exit) continue
                val roll = rng.nextInt(5)
                val items = when (roll) {
                    0 -> listOf(GameCatalogs.createGold(25_000 + rng.nextInt(75_000)))
                    1 -> listOf(GameCatalogs.createPotion(PotionKind.entries[rng.nextInt(PotionKind.entries.size)], identified = true, qty = 5))
                    2 -> listOf(GameCatalogs.createScroll(ScrollKind.entries[rng.nextInt(ScrollKind.entries.size)], identified = true, qty = 3))
                    3 -> listOf(GameCatalogs.createFoodKind(FoodKind.entries[rng.nextInt(FoodKind.entries.size)], qty = 3))
                    else -> listOf(GameCatalogs.createSeed(SeedKind.entries[rng.nextInt(SeedKind.entries.size)], qty = 4))
                }
                level.heaps[p] = Heap(p, items, isChest = roll == 0)
            }
        }
        return level
    }
}


