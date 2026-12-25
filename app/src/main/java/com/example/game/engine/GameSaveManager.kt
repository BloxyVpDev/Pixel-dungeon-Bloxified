package com.example.game.engine

import android.content.Context
import com.example.game.data.GameCatalogs
import com.example.game.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class SavedRun(
    val hero: HeroState,
    val level: DungeonLevel,
    val stats: RunStats,
    val identifiedPotions: Set<PotionKind>,
    val identifiedScrolls: Set<ScrollKind>,
    val logs: List<LogEntry>
)

data class AppPrefs(
    val soundEnabled: Boolean = true,
    val showDpad: Boolean = false,
    val brightness: Float = 1.0f,
    val landscapeMode: Boolean = false,
    val badges: Set<String> = emptySet(),
    val rankings: List<RankEntry> = emptyList()
)

class GameSaveManager(private val context: Context) {
    private val runFile get() = File(context.filesDir, "run_save.json")
    private val prefsFile get() = File(context.filesDir, "pd_prefs.json")

    fun hasSavedRun(): Boolean = runFile.exists() && runFile.length() > 10L

    fun deleteSavedRun() {
        runCatching { if (runFile.exists()) runFile.delete() }
    }

    fun savePrefs(prefs: AppPrefs) {
        runCatching {
            val obj = JSONObject()
            obj.put("soundEnabled", prefs.soundEnabled)
            obj.put("showDpad", prefs.showDpad)
            obj.put("brightness", prefs.brightness.toDouble())
            obj.put("landscapeMode", prefs.landscapeMode)
            obj.put("badges", JSONArray(prefs.badges.toList()))
            val arr = JSONArray()
            prefs.rankings.take(20).forEach { r ->
                arr.put(JSONObject().apply {
                    put("id", r.id)
                    put("heroClass", r.heroClass.name)
                    put("depth", r.depth)
                    put("level", r.level)
                    put("gold", r.gold)
                    put("turns", r.turns)
                    put("kills", r.kills)
                    put("score", r.score)
                    put("victory", r.victory)
                    put("cause", r.cause)
                    put("timestamp", r.timestamp)
                })
            }
            obj.put("rankings", arr)
            prefsFile.writeText(obj.toString())
        }
    }

    fun loadPrefs(): AppPrefs {
        return runCatching {
            if (!prefsFile.exists()) return AppPrefs()
            val obj = JSONObject(prefsFile.readText())
            val badges = mutableSetOf<String>()
            obj.optJSONArray("badges")?.let { bArr ->
                for (i in 0 until bArr.length()) badges.add(bArr.getString(i))
            }
            val rankings = mutableListOf<RankEntry>()
            obj.optJSONArray("rankings")?.let { rArr ->
                for (i in 0 until rArr.length()) {
                    val r = rArr.getJSONObject(i)
                    rankings.add(
                        RankEntry(
                            id = r.getLong("id"),
                            heroClass = runCatching { HeroClass.valueOf(r.getString("heroClass")) }.getOrDefault(HeroClass.WARRIOR),
                            depth = r.getInt("depth"),
                            level = r.getInt("level"),
                            gold = r.getInt("gold"),
                            turns = r.getInt("turns"),
                            kills = r.getInt("kills"),
                            score = r.getInt("score"),
                            victory = r.getBoolean("victory"),
                            cause = r.optString("cause", ""),
                            timestamp = r.optLong("timestamp", 0L)
                        )
                    )
                }
            }
            AppPrefs(
                soundEnabled = obj.optBoolean("soundEnabled", true),
                showDpad = obj.optBoolean("showDpad", false),
                brightness = obj.optDouble("brightness", 1.0).toFloat().coerceIn(0.5f, 1.6f),
                landscapeMode = obj.optBoolean("landscapeMode", false),
                badges = badges,
                rankings = rankings.sortedByDescending { it.score }
            )
        }.getOrDefault(AppPrefs())
    }

    fun saveRun(
        hero: HeroState,
        level: DungeonLevel,
        stats: RunStats,
        identifiedPotions: Set<PotionKind>,
        identifiedScrolls: Set<ScrollKind>,
        logs: List<LogEntry>
    ) {
        runCatching {
            val root = JSONObject()
            root.put("hero", heroToJson(hero))
            root.put("level", levelToJson(level))
            root.put("stats", statsToJson(stats))
            root.put("idPotions", JSONArray(identifiedPotions.map { it.name }))
            root.put("idScrolls", JSONArray(identifiedScrolls.map { it.name }))
            val lArr = JSONArray()
            logs.takeLast(25).forEach {
                lArr.put(JSONObject().apply {
                    put("id", it.id); put("text", it.text); put("tone", it.tone.name)
                })
            }
            root.put("logs", lArr)
            runFile.writeText(root.toString())
        }
    }

    fun loadRun(): SavedRun? {
        return runCatching {
            if (!runFile.exists()) return null
            val root = JSONObject(runFile.readText())
            val hero = jsonToHero(root.getJSONObject("hero"))
            val level = jsonToLevel(root.getJSONObject("level"))
            val stats = jsonToStats(root.getJSONObject("stats"))
            val idPot = mutableSetOf<PotionKind>()
            root.optJSONArray("idPotions")?.let {
                for (i in 0 until it.length()) runCatching { idPot.add(PotionKind.valueOf(it.getString(i))) }
            }
            val idScr = mutableSetOf<ScrollKind>()
            root.optJSONArray("idScrolls")?.let {
                for (i in 0 until it.length()) runCatching { idScr.add(ScrollKind.valueOf(it.getString(i))) }
            }
            val logs = mutableListOf<LogEntry>()
            root.optJSONArray("logs")?.let {
                for (i in 0 until it.length()) {
                    val o = it.getJSONObject(i)
                    logs.add(LogEntry(o.getLong("id"), o.getString("text"), LogTone.valueOf(o.getString("tone"))))
                }
            }
            SavedRun(hero, level, stats, idPot, idScr, logs)
        }.getOrNull()
    }

    private fun itemToJson(item: ItemInstance): JSONObject = JSONObject().apply {
        put("id", item.id); put("defId", item.defId); put("name", item.name)
        put("category", item.category.name); put("tier", item.tier); put("level", item.level)
        put("quantity", item.quantity); put("identified", item.identified)
        put("cursed", item.cursed); put("curseKnown", item.curseKnown)
        item.weaponEnchant?.let { put("weaponEnchant", it.name) }
        item.weaponCurse?.let { put("weaponCurse", it.name) }
        item.armorGlyph?.let { put("armorGlyph", it.name) }
        item.armorCurse?.let { put("armorCurse", it.name) }
        item.potionKind?.let { put("potionKind", it.name) }
        item.scrollKind?.let { put("scrollKind", it.name) }
        item.seedKind?.let { put("seedKind", it.name) }
        item.ringKind?.let { put("ringKind", it.name) }
        item.artifactKind?.let { put("artifactKind", it.name) }
        item.wandKind?.let { put("wandKind", it.name) }
        item.bagKind?.let { put("bagKind", it.name) }
        put("charges", item.charges); put("maxCharges", item.maxCharges)
        put("chargePartial", item.chargePartial.toDouble())
        put("brokenSeal", item.brokenSealAttached)
        put("baseMin", item.baseMin); put("baseMax", item.baseMax)
        put("accMod", item.accMod.toDouble()); put("delayMod", item.delayMod.toDouble())
        put("reach", item.reach); put("defBonus", item.defBonus); put("drBonus", item.drBonus)
        put("surpriseBonus", item.surpriseBonus.toDouble()); put("price", item.price); put("desc", item.desc)
        put("allEnchantStacks", item.allEnchantStacks)
        put("isLimited", item.isLimited)
    }

    private fun jsonToItem(o: JSONObject): ItemInstance {
        val id = o.getLong("id")
        GameCatalogs.syncMinId(id)
        return ItemInstance(
            id = id, defId = o.getString("defId"), name = o.getString("name"),
            category = ItemCategory.valueOf(o.getString("category")),
            tier = o.optInt("tier", 1), level = o.optInt("level", 0),
            quantity = o.optInt("quantity", 1), identified = o.optBoolean("identified", false),
            cursed = o.optBoolean("cursed", false), curseKnown = o.optBoolean("curseKnown", false),
            weaponEnchant = o.optString("weaponEnchant").takeIf { it.isNotEmpty() }?.let { WeaponEnchant.valueOf(it) },
            weaponCurse = o.optString("weaponCurse").takeIf { it.isNotEmpty() }?.let { WeaponCurse.valueOf(it) },
            armorGlyph = o.optString("armorGlyph").takeIf { it.isNotEmpty() }?.let { ArmorGlyph.valueOf(it) },
            armorCurse = o.optString("armorCurse").takeIf { it.isNotEmpty() }?.let { ArmorCurse.valueOf(it) },
            potionKind = o.optString("potionKind").takeIf { it.isNotEmpty() }?.let { runCatching { PotionKind.valueOf(it) }.getOrNull() },
            scrollKind = o.optString("scrollKind").takeIf { it.isNotEmpty() }?.let { runCatching { ScrollKind.valueOf(it) }.getOrNull() },
            seedKind = o.optString("seedKind").takeIf { it.isNotEmpty() }?.let { runCatching { SeedKind.valueOf(it) }.getOrNull() },
            ringKind = o.optString("ringKind").takeIf { it.isNotEmpty() }?.let { runCatching { RingKind.valueOf(it) }.getOrNull() },
            artifactKind = o.optString("artifactKind").takeIf { it.isNotEmpty() }?.let { runCatching { ArtifactKind.valueOf(it) }.getOrNull() },
            wandKind = o.optString("wandKind").takeIf { it.isNotEmpty() }?.let { runCatching { WandKind.valueOf(it) }.getOrNull() },
            bagKind = o.optString("bagKind").takeIf { it.isNotEmpty() }?.let { runCatching { BagTab.valueOf(it) }.getOrNull() },
            charges = o.optInt("charges", 0), maxCharges = o.optInt("maxCharges", 0),
            chargePartial = o.optDouble("chargePartial", 0.0).toFloat(),
            brokenSealAttached = o.optBoolean("brokenSeal", false),
            baseMin = o.optInt("baseMin", 0), baseMax = o.optInt("baseMax", 0),
            accMod = o.optDouble("accMod", 1.0).toFloat(), delayMod = o.optDouble("delayMod", 1.0).toFloat(),
            reach = o.optInt("reach", 1), defBonus = o.optInt("defBonus", 0), drBonus = o.optInt("drBonus", 0),
            surpriseBonus = o.optDouble("surpriseBonus", 0.0).toFloat(), price = o.optInt("price", 0),
            desc = o.optString("desc", ""),
            allEnchantStacks = o.optInt("allEnchantStacks", 0),
            isLimited = o.optBoolean("isLimited", false)
        )
    }

    private fun heroToJson(h: HeroState): JSONObject = JSONObject().apply {
        put("heroClass", h.heroClass.name); put("x", h.x); put("y", h.y)
        put("hp", h.hp); put("maxHp", h.maxHp); put("shield", h.shield)
        put("str", h.str); put("lvl", h.lvl); put("exp", h.exp)
        put("atkSkill", h.atkSkill); put("defSkill", h.defSkill)
        put("gold", h.gold); put("hunger", h.hunger.toDouble())
        put("keysIron", h.keysIron); put("keysGold", h.keysGold)
        put("kineticStore", h.kineticStore); put("deferredDmg", h.deferredDmg)
        put("talentPoints", h.talentPoints)
        h.weapon?.let { put("weapon", itemToJson(it)) }
        h.armor?.let { put("armor", itemToJson(it)) }
        h.accessory1?.let { put("accessory1", itemToJson(it)) }
        h.accessory2?.let { put("accessory2", itemToJson(it)) }
        put("godCrossUsed", h.godCrossUsed)
        val bp = JSONArray(); h.backpack.forEach { bp.put(itemToJson(it)) }; put("backpack", bp)
        val qs = JSONArray(); h.quickslots.forEach { qs.put(it ?: -1L) }; put("quickslots", qs)
        val bf = JSONObject(); h.buffs.forEach { (k, v) -> bf.put(k.name, v) }; put("buffs", bf)
        val tl = JSONObject(); h.talents.forEach { (k, v) -> tl.put(k, v) }; put("talents", tl)
    }

    private fun jsonToHero(o: JSONObject): HeroState {
        val hx = o.getInt("x"); val hy = o.getInt("y")
        val h = HeroState(
            heroClass = HeroClass.valueOf(o.getString("heroClass")),
            x = hx, y = hy, visualX = hx.toFloat(), visualY = hy.toFloat(),
            hp = o.getInt("hp"), maxHp = o.getInt("maxHp"), shield = o.optInt("shield", 0),
            str = o.getInt("str"), lvl = o.getInt("lvl"), exp = o.getInt("exp"),
            atkSkill = o.getInt("atkSkill"), defSkill = o.getInt("defSkill"),
            gold = o.getInt("gold"), hunger = o.optDouble("hunger", 450.0).toFloat(),
            keysIron = o.optInt("keysIron", 0), keysGold = o.optInt("keysGold", 0),
            weapon = o.optJSONObject("weapon")?.let { jsonToItem(it) },
            armor = o.optJSONObject("armor")?.let { jsonToItem(it) },
            accessory1 = o.optJSONObject("accessory1")?.let { jsonToItem(it) }
                ?: o.optJSONObject("ring")?.let { jsonToItem(it) },
            accessory2 = o.optJSONObject("accessory2")?.let { jsonToItem(it) }
                ?: o.optJSONObject("artifact")?.let { jsonToItem(it) },
            godCrossUsed = o.optBoolean("godCrossUsed", false),
            kineticStore = o.optInt("kineticStore", 0), deferredDmg = o.optInt("deferredDmg", 0),
            talentPoints = o.optInt("talentPoints", 0)
        )
        o.optJSONArray("backpack")?.let { for (i in 0 until it.length()) h.backpack.add(jsonToItem(it.getJSONObject(i))) }
        o.optJSONArray("quickslots")?.let {
            h.quickslots.clear()
            for (i in 0 until it.length()) { val v = it.getLong(i); h.quickslots.add(if (v >= 0) v else null) }
        }
        while (h.quickslots.size < 4) h.quickslots.add(null)
        o.optJSONObject("buffs")?.let { bf -> bf.keys().forEach { k -> runCatching { h.buffs[BuffType.valueOf(k)] = bf.getInt(k) } } }
        o.optJSONObject("talents")?.let { tl -> tl.keys().forEach { k -> h.talents[k] = tl.getInt(k) } }
        return h
    }

    private fun levelToJson(l: DungeonLevel): JSONObject = JSONObject().apply {
        put("depth", l.depth); put("width", l.width); put("height", l.height)
        put("tiles", JSONArray(l.tiles.map { it.ordinal }))
        put("explored", JSONArray(l.explored.map { if (it) 1 else 0 }))
        put("visible", JSONArray(l.visible.map { if (it) 1 else 0 }))
        put("entX", l.entrance.x); put("entY", l.entrance.y)
        put("exitX", l.exit.x); put("exitY", l.exit.y)
        put("feeling", l.feeling)
        l.shopPos?.let { put("shopX", it.x); put("shopY", it.y) }
        l.travellingMerchantPos?.let { put("travX", it.x); put("travY", it.y) }
        val tr = JSONArray()
        l.traps.forEach { (p, k) -> tr.put(JSONObject().apply { put("x", p.x); put("y", p.y); put("k", k.name) }) }
        put("traps", tr)
        val hp = JSONArray()
        l.heaps.forEach { (p, h) ->
            hp.put(JSONObject().apply {
                put("x", p.x); put("y", p.y); put("lock", h.lockedChest); put("chest", h.isChest)
                val ia = JSONArray(); h.items.forEach { ia.put(itemToJson(it)) }; put("items", ia)
            })
        }
        put("heaps", hp)
        val mb = JSONArray()
        l.mobs.forEach { m ->
            mb.put(JSONObject().apply {
                put("id", m.id); put("kind", m.kind.name); put("x", m.x); put("y", m.y)
                put("hp", m.hp); put("maxHp", m.maxHp); put("sleep", m.sleeping); put("alert", m.alerted)
                put("enraged", m.enraged); put("shield", m.shield); put("allied", m.allied)
                m.stolenItem?.let { put("stolen", itemToJson(it)) }
                val bf = JSONObject(); m.buffs.forEach { (k, v) -> bf.put(k.name, v) }; put("buffs", bf)
            })
        }
        put("mobs", mb)
    }

    private fun jsonToLevel(o: JSONObject): DungeonLevel {
        val w = o.getInt("width"); val h = o.getInt("height")
        val tArr = o.getJSONArray("tiles")
        val tiles = Array(w * h) { Tile.entries[tArr.getInt(it)] }
        val eArr = o.getJSONArray("explored")
        val explored = BooleanArray(w * h) { eArr.getInt(it) == 1 }
        val vArr = o.getJSONArray("visible")
        val visible = BooleanArray(w * h) { vArr.getInt(it) == 1 }
        val shopPos = if (o.has("shopX")) GridPos(o.getInt("shopX"), o.getInt("shopY")) else null
        val travPos = if (o.has("travX")) GridPos(o.getInt("travX"), o.getInt("travY")) else null
        val level = DungeonLevel(
            depth = o.getInt("depth"), width = w, height = h,
            tiles = tiles, explored = explored, visible = visible,
            entrance = GridPos(o.getInt("entX"), o.getInt("entY")),
            exit = GridPos(o.getInt("exitX"), o.getInt("exitY")),
            shopPos = shopPos, travellingMerchantPos = travPos, feeling = o.optString("feeling", "")
        )
        o.optJSONArray("traps")?.let {
            for (i in 0 until it.length()) {
                val t = it.getJSONObject(i)
                level.traps[GridPos(t.getInt("x"), t.getInt("y"))] = TrapKind.valueOf(t.getString("k"))
            }
        }
        o.optJSONArray("heaps")?.let {
            for (i in 0 until it.length()) {
                val hp = it.getJSONObject(i)
                val items = mutableListOf<ItemInstance>()
                hp.optJSONArray("items")?.let { ia -> for (j in 0 until ia.length()) items.add(jsonToItem(ia.getJSONObject(j))) }
                val pos = GridPos(hp.getInt("x"), hp.getInt("y"))
                level.heaps[pos] = Heap(pos, items, lockedChest = hp.optBoolean("lock", false), isChest = hp.optBoolean("chest", false))
            }
        }
        o.optJSONArray("mobs")?.let {
            for (i in 0 until it.length()) {
                val m = it.getJSONObject(i)
                val id = m.getLong("id"); GameCatalogs.syncMinId(id)
                val mob = MobInstance(
                    id = id, kind = MobKind.valueOf(m.getString("kind")),
                    x = m.getInt("x"), y = m.getInt("y"),
                    hp = m.getInt("hp"), maxHp = m.getInt("maxHp"),
                    sleeping = m.optBoolean("sleep", false), alerted = m.optBoolean("alert", false),
                    enraged = m.optBoolean("enraged", false), shield = m.optInt("shield", 0),
                    allied = m.optBoolean("allied", false),
                    stolenItem = m.optJSONObject("stolen")?.let { jsonToItem(it) }
                )
                m.optJSONObject("buffs")?.let { bf -> bf.keys().forEach { k -> runCatching { mob.buffs[BuffType.valueOf(k)] = bf.getInt(k) } } }
                level.mobs.add(mob)
            }
        }
        return level
    }

    private fun statsToJson(s: RunStats): JSONObject = JSONObject().apply {
        put("turns", s.turns); put("kills", s.kills); put("bossesSlain", s.bossesSlain)
        put("maxDepth", s.maxDepth); put("goldCollected", s.goldCollected)
        put("itemsUsed", s.itemsUsed); put("foodEaten", s.foodEaten)
        put("secretsFound", s.secretsFound); put("damageDealt", s.damageDealt)
        put("causeOfEnd", s.causeOfEnd)
    }

    private fun jsonToStats(o: JSONObject): RunStats = RunStats(
        turns = o.optInt("turns", 0), kills = o.optInt("kills", 0),
        bossesSlain = o.optInt("bossesSlain", 0), maxDepth = o.optInt("maxDepth", 1),
        goldCollected = o.optInt("goldCollected", 0), itemsUsed = o.optInt("itemsUsed", 0),
        foodEaten = o.optInt("foodEaten", 0), secretsFound = o.optInt("secretsFound", 0),
        damageDealt = o.optInt("damageDealt", 0), causeOfEnd = o.optString("causeOfEnd", "")
    )
}
