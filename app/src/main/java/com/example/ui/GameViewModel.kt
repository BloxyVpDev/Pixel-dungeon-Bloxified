package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.engine.AppPrefs
import com.example.game.engine.BackgroundMusic
import com.example.game.engine.GameEngine
import com.example.game.engine.GameSaveManager
import com.example.game.engine.Sfx
import com.example.game.engine.SoundEffects
import com.example.game.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = GameEngine()
    private val saveManager = GameSaveManager(application)
    val sfx = SoundEffects()
    val music = BackgroundMusic()
    private var walkJob: Job? = null
    private var badgeToastJob: Job? = null

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    val titlePreviewLevel: DungeonLevel = engine.createTitlePreviewLevel()

    init {
        engine.bindHandlers(
            onSfx = { sfx.play(it) },
            onBadge = { unlockBadge(it) }
        )
        val prefs = saveManager.loadPrefs()
        sfx.enabled = prefs.soundEnabled
        music.setEnabled(prefs.soundEnabled)
        _state.update {
            it.copy(
                hasSavedRun = saveManager.hasSavedRun(),
                soundEnabled = prefs.soundEnabled,
                showDpad = prefs.showDpad,
                brightness = prefs.brightness,
                landscapeMode = prefs.landscapeMode,
                badges = prefs.badges,
                rankings = prefs.rankings
            )
        }
        startFxLoop()
    }

    private fun startFxLoop() {
        viewModelScope.launch {
            while (true) {
                delay(33L)
                val cur = _state.value
                val hasFloats = cur.floatingTexts.isNotEmpty()
                val hasVfx = cur.vfx.isNotEmpty()
                val hasShake = cur.screenShake > 0.01f

                if (hasFloats || hasVfx || hasShake) {
                    val dt = 0.033f
                    _state.update { s ->
                        s.copy(
                            floatingTexts = s.floatingTexts.mapNotNull {
                                val na = it.age + dt
                                if (na < 0.95f) it.copy(age = na, y = it.y - dt * 1.1f) else null
                            },
                            vfx = s.vfx.mapNotNull {
                                val na = it.age + dt
                                if (na < it.duration) it.copy(age = na) else null
                            },
                            screenShake = (s.screenShake - dt * 3.5f).coerceAtLeast(0f)
                        )
                    }
                }
            }
        }
    }

    fun selectHeroClass(heroClass: HeroClass) {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(selectedHeroClass = heroClass) }
    }

    fun openHeroSelect() {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(screen = ScreenState.HERO_SELECT, activeModal = ActiveModal.NONE) }
    }

    fun backToTitle() {
        cancelAutoWalk()
        sfx.play(Sfx.CLICK)
        saveCurrentRunAsync()
        _state.update {
            it.copy(
                screen = ScreenState.TITLE,
                activeModal = ActiveModal.NONE,
                examining = false,
                movePath = emptyList(),
                hasSavedRun = saveManager.hasSavedRun()
            )
        }
    }

    fun startNewRun(heroClass: HeroClass = _state.value.selectedHeroClass) {
        sfx.play(Sfx.STAIRS)
        val cur = _state.value
        val fresh = engine.startNewRun(heroClass).copy(
            soundEnabled = cur.soundEnabled,
            showDpad = cur.showDpad,
            brightness = cur.brightness,
            landscapeMode = cur.landscapeMode,
            badges = cur.badges,
            rankings = cur.rankings,
            hasSavedRun = true
        )
        _state.value = fresh
        saveCurrentRunAsync()
    }

    fun requestCastleConfirm() {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(showCastleConfirm = true) }
    }

    fun dismissCastleConfirm() {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(showCastleConfirm = false) }
    }

    fun startCastleRaid() {
        cancelAutoWalk()
        sfx.play(Sfx.VICTORY)
        val cur = _state.value
        val raid = engine.startCastleRaid(cur.selectedHeroClass).copy(
            soundEnabled = cur.soundEnabled,
            showDpad = cur.showDpad,
            brightness = cur.brightness,
            landscapeMode = cur.landscapeMode,
            badges = cur.badges,
            rankings = cur.rankings,
            showCastleConfirm = false,
            hasSavedRun = true
        )
        _state.value = raid
        saveCurrentRunAsync()
    }

    fun continueSavedRun() {
        sfx.play(Sfx.CLICK)
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) { saveManager.loadRun() }
            if (saved != null) {
                _state.update { cur ->
                    cur.copy(
                        screen = ScreenState.PLAYING,
                        hero = saved.hero,
                        level = saved.level,
                        stats = saved.stats,
                        identifiedPotions = saved.identifiedPotions,
                        identifiedScrolls = saved.identifiedScrolls,
                        logs = saved.logs,
                        activeModal = ActiveModal.NONE,
                        bossOnFloor = saved.level.mobs.firstOrNull { it.kind.isBoss && it.hp > 0 },
                        cameraResetToken = cur.cameraResetToken + 1,
                        renderTick = cur.renderTick + 1
                    )
                }
            } else {
                _state.update { it.copy(hasSavedRun = false) }
            }
        }
    }

    fun cancelAutoWalk() {
        walkJob?.cancel()
        walkJob = null
        if (_state.value.movePath.isNotEmpty()) {
            _state.update { it.copy(movePath = emptyList()) }
        }
    }

    fun onTileTapped(tx: Int, ty: Int) {
        val prev = _state.value
        if (prev.examining) {
            cancelAutoWalk()
            _state.value = engine.examineTile(prev, tx, ty)
            return
        }
        if (prev.aimingItem != null) {
            cancelAutoWalk()
            val next = engine.stepTowardOrAct(prev, tx, ty)
            applyEngineState(prev, next)
            return
        }

        // Cancel any active walk and recompute path to the new tapped tile
        walkJob?.cancel()
        walkJob = null
        val path = engine.computeWalkPath(prev, tx, ty)
        if (path.size <= 1) {
            val cleared = if (prev.movePath.isNotEmpty()) prev.copy(movePath = emptyList()) else prev
            val next = engine.stepTowardOrAct(cleared, tx, ty)
            applyEngineState(prev, next)
            return
        }

        val startLevel = prev.level ?: return
        val startDepth = startLevel.depth
        val initiallyVisibleHostiles = startLevel.mobs
            .filter { it.hp > 0 && !it.allied && startLevel.visible[startLevel.idx(it.x, it.y)] }
            .map { it.id }
            .toSet()

        _state.update { it.copy(movePath = path) }
        walkJob = viewModelScope.launch {
            val stepDelayMs = 135L
            for (i in path.indices) {
                val cur = _state.value
                if (cur.screen != ScreenState.PLAYING || cur.activeModal != ActiveModal.NONE || cur.examining || cur.aimingItem != null) break
                val lvl = cur.level ?: break
                if (lvl.depth != startDepth) break
                val hero = cur.hero ?: break
                val prevHp = hero.hp
                val prevX = hero.x
                val prevY = hero.y
                val targetStep = path[i]
                val remaining = path.drop(i + 1)

                // Keep remaining route visible on canvas
                val stepRes = engine.stepTowardOrAct(cur.copy(movePath = remaining), targetStep.x, targetStep.y)
                applyEngineState(cur, stepRes)

                val nextHero = stepRes.hero ?: break
                val nextLevel = stepRes.level ?: break

                // Stop conditions matching classic Pixel Dungeon auto-walk feel
                if (stepRes.screen != ScreenState.PLAYING || stepRes.activeModal != ActiveModal.NONE) break
                if (nextLevel.depth != startDepth) break
                if (nextHero.x == prevX && nextHero.y == prevY) break // attacked, blocked, or unlocked door
                if (nextHero.hp < prevHp) break // hurt by trap/poison/ambush
                val newHostile = nextLevel.mobs.any {
                    it.hp > 0 && !it.allied &&
                        it.id !in initiallyVisibleHostiles &&
                        nextLevel.visible[nextLevel.idx(it.x, it.y)]
                }
                if (newHostile) break
                val steppedTile = nextLevel.tileAt(nextHero.x, nextHero.y)
                if (i < path.lastIndex && (steppedTile == Tile.EXIT || (steppedTile == Tile.ENTRANCE && nextLevel.depth > 1) || steppedTile == Tile.ALCHEMY || nextLevel.shopPos == GridPos(nextHero.x, nextHero.y) || nextLevel.travellingMerchantPos == GridPos(nextHero.x, nextHero.y))) break
                if (i < path.lastIndex) {
                    delay(stepDelayMs)
                }
            }
            if (_state.value.movePath.isNotEmpty()) {
                _state.update { it.copy(movePath = emptyList()) }
            }
            walkJob = null
        }
    }

    fun onTileLongPressed(tx: Int, ty: Int) {
        cancelAutoWalk()
        val prev = _state.value
        if (prev.screen != ScreenState.PLAYING) return
        _state.value = engine.examineTile(prev, tx, ty)
    }

    fun toggleExamineMode() {
        cancelAutoWalk()
        val prev = _state.value
        if (prev.examining) {
            // Double-tapping magnifying glass performs radial search for secrets/traps!
            val next = engine.searchAround(prev.copy(examining = false))
            applyEngineState(prev, next)
        } else {
            sfx.play(Sfx.CLICK)
            _state.update { it.copy(examining = true, aimingItem = null) }
        }
    }

    fun cancelExamine() {
        _state.update { it.copy(examining = false) }
    }

    fun identifyItemDirectly(item: ItemInstance) {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.identifyItemWithScroll(prev, item)
        applyEngineState(prev, next)
    }

    fun moveDir(dx: Int, dy: Int) {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.stepDirection(prev, dx, dy)
        applyEngineState(prev, next)
    }

    fun waitTurn() {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.waitTurn(prev)
        applyEngineState(prev, next)
    }

    fun searchAround() {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.searchAround(prev.copy(examining = false))
        applyEngineState(prev, next)
    }

    fun descendStairs() {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.tryDescend(prev)
        applyEngineState(prev, next)
    }

    fun ascendStairs() {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.tryAscend(prev)
        applyEngineState(prev, next)
    }

    fun useItem(item: ItemInstance, targetItem: ItemInstance? = null) {
        cancelAutoWalk()
        val prev = _state.value
        val next = engine.useItem(prev, item, targetItem)
        applyEngineState(prev, next)
    }

    fun onQuickslotTap(slotIdx: Int) {
        val cur = _state.value
        val hero = cur.hero ?: return
        val id = hero.quickslots.getOrNull(slotIdx) ?: return
        val item = findItemById(hero, id) ?: return
        useItem(item)
    }

    fun equipItem(item: ItemInstance) {
        cancelAutoWalk()
        val prev = _state.value
        applyEngineState(prev, engine.equipItem(prev, item))
    }

    fun unequipItem(item: ItemInstance) {
        cancelAutoWalk()
        val prev = _state.value
        applyEngineState(prev, engine.unequipItem(prev, item))
    }

    fun setBagTab(tab: BagTab) {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(activeBagTab = tab) }
    }

    fun setJournalTab(tab: JournalTab) {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(activeJournalTab = tab) }
    }

    fun dropItem(item: ItemInstance) {
        cancelAutoWalk()
        val prev = _state.value
        applyEngineState(prev, engine.dropItem(prev, item))
    }

    fun pinQuickslot(item: ItemInstance, slot: Int) {
        sfx.play(Sfx.CLICK)
        val next = engine.pinQuickslot(_state.value, item, slot)
        _state.value = next
        saveCurrentRunAsync()
    }

    fun brewAlchemy() {
        val prev = _state.value
        applyEngineState(prev, engine.brewAlchemy(prev))
    }

    fun buyShopItem(item: ItemInstance) {
        val prev = _state.value
        applyEngineState(prev, engine.buyShopItem(prev, item))
    }

    fun setShopModeSell(sellMode: Boolean) {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(shopModeSell = sellMode) }
    }

    fun sellAtShop(item: ItemInstance, sellAll: Boolean = false) {
        val prev = _state.value
        applyEngineState(prev, engine.sellItemAtShop(prev, item, sellAll))
    }

    fun sellWithBeacon(item: ItemInstance) {
        val prev = _state.value
        applyEngineState(prev, engine.sellItemWithBeacon(prev, item))
    }

    fun cancelAiming() {
        _state.update { it.copy(aimingItem = null) }
    }

    fun setModal(modal: ActiveModal) {
        cancelAutoWalk()
        sfx.play(Sfx.CLICK)
        _state.update {
            it.copy(
                activeModal = modal,
                examining = false,
                examineTarget = if (modal == ActiveModal.TILE_EXAMINE) it.examineTarget else null,
                inspectedItem = if (modal == ActiveModal.ITEM_INSPECT) it.inspectedItem else null,
                activeBeaconId = if (modal == ActiveModal.SELL_BEACON) it.activeBeaconId else null,
                pendingScroll = null
            )
        }
    }

    fun inspectItem(item: ItemInstance, equipped: Boolean = false) {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(activeModal = ActiveModal.ITEM_INSPECT, inspectedItem = item, inspectedFromEquipped = equipped) }
    }

    fun toggleSound() {
        val next = !_state.value.soundEnabled
        sfx.enabled = next
        music.setEnabled(next)
        _state.update { it.copy(soundEnabled = next) }
        savePrefsAsync()
        if (next) sfx.play(Sfx.CLICK)
    }

    fun syncMusic(screen: ScreenState, hasBoss: Boolean) {
        music.setEnabled(_state.value.soundEnabled)
        music.setTrack(BackgroundMusic.selectTrack(screen, hasBoss))
    }

    fun toggleDpad() {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(showDpad = !it.showDpad) }
        savePrefsAsync()
    }

    fun setBrightness(value: Float) {
        val clamped = value.coerceIn(0.5f, 1.6f)
        _state.update { it.copy(brightness = clamped) }
        savePrefsAsync()
    }

    fun toggleLandscapeMode() {
        sfx.play(Sfx.CLICK)
        _state.update { it.copy(landscapeMode = !it.landscapeMode) }
        savePrefsAsync()
    }

    fun resetCamera() {
        _state.update { it.copy(cameraResetToken = it.cameraResetToken + 1) }
    }

    private fun applyEngineState(prev: GameUiState, next: GameUiState) {
        val current = _state.value
        val mergedBadges = current.badges + next.badges
        _state.value = next.copy(
            badges = mergedBadges,
            badgeToast = current.badgeToast ?: next.badgeToast
        )
        if ((next.screen == ScreenState.GAME_OVER || next.screen == ScreenState.VICTORY) &&
            prev.screen == ScreenState.PLAYING
        ) {
            recordRunEnd(_state.value)
        } else if (next.screen == ScreenState.PLAYING &&
            (next.level?.depth != prev.level?.depth || next.stats.turns % 8 == 0)
        ) {
            saveCurrentRunAsync()
        }
    }

    private fun recordRunEnd(s: GameUiState) {
        val hero = s.hero ?: return
        val depth = s.level?.depth ?: 1
        val victory = s.screen == ScreenState.VICTORY
        val score = engine.calculateScore(hero, s.stats, depth, victory)
        val entry = RankEntry(
            id = System.currentTimeMillis(),
            heroClass = hero.heroClass,
            depth = depth,
            level = hero.lvl,
            gold = hero.gold,
            turns = s.stats.turns,
            kills = s.stats.kills,
            score = score,
            victory = victory,
            cause = s.stats.causeOfEnd,
            timestamp = System.currentTimeMillis()
        )
        val updatedRankings = (s.rankings + entry).sortedByDescending { it.score }.take(20)
        _state.update { it.copy(rankings = updatedRankings, hasSavedRun = false) }
        viewModelScope.launch(Dispatchers.IO) {
            saveManager.deleteSavedRun()
            val cur = _state.value
            saveManager.savePrefs(
                AppPrefs(
                    soundEnabled = cur.soundEnabled,
                    showDpad = cur.showDpad,
                    brightness = cur.brightness,
                    landscapeMode = cur.landscapeMode,
                    badges = cur.badges,
                    rankings = updatedRankings
                )
            )
        }
    }

    private fun unlockBadge(badgeKey: String) {
        val cur = _state.value
        if (badgeKey in cur.badges) return
        val updated = cur.badges + badgeKey
        _state.update { it.copy(badges = updated, badgeToast = badgeKey) }
        savePrefsAsync()
        badgeToastJob?.cancel()
        badgeToastJob = viewModelScope.launch {
            delay(3600L)
            _state.update { if (it.badgeToast == badgeKey) it.copy(badgeToast = null) else it }
        }
    }

    fun dismissBadgeToast() {
        badgeToastJob?.cancel()
        _state.update { it.copy(badgeToast = null) }
    }

    fun saveCurrentRunAsync() {
        val s = _state.value
        if (s.screen != ScreenState.PLAYING) return
        val h = s.hero ?: return
        val l = s.level ?: return
        viewModelScope.launch(Dispatchers.IO) {
            saveManager.saveRun(h, l, s.stats, s.identifiedPotions, s.identifiedScrolls, s.logs)
        }
    }

    private fun savePrefsAsync() {
        val s = _state.value
        viewModelScope.launch(Dispatchers.IO) {
            saveManager.savePrefs(
                AppPrefs(
                    soundEnabled = s.soundEnabled,
                    showDpad = s.showDpad,
                    brightness = s.brightness,
                    landscapeMode = s.landscapeMode,
                    badges = s.badges,
                    rankings = s.rankings
                )
            )
        }
    }

    fun findItemById(hero: HeroState, id: Long): ItemInstance? {
        if (hero.weapon?.id == id) return hero.weapon
        if (hero.armor?.id == id) return hero.armor
        if (hero.accessory1?.id == id) return hero.accessory1
        if (hero.accessory2?.id == id) return hero.accessory2
        return hero.backpack.firstOrNull { it.id == id }
    }

    override fun onCleared() {
        music.release()
        super.onCleared()
    }
}
