package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.game.model.*
import com.example.ui.GameViewModel
import com.example.ui.components.PixelBar
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelSpriteImage
import com.example.ui.sprites.SpriteCache
import com.example.ui.theme.*

@Composable
fun GameScreen(
    state: GameUiState,
    vm: GameViewModel
) {
    val hero = state.hero ?: return
    val level = state.level ?: return

    BackHandler {
        when {
            state.examining -> vm.cancelExamine()
            state.aimingItem != null -> vm.cancelAiming()
            state.activeModal != ActiveModal.NONE -> vm.setModal(ActiveModal.NONE)
            state.movePath.isNotEmpty() -> vm.cancelAutoWalk()
            else -> vm.setModal(ActiveModal.MENU)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DungeonVoid)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP STATUS BAR (Edge-to-edge safe status bar padding)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(3f)
                    .background(DungeonSlate.copy(alpha = 0.98f))
                    .statusBarsPadding()
                    .border(1.dp, DungeonBorder)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Hero Portrait Button -> Stats/Talents
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(DungeonPanelElevated)
                            .border(1.5.dp, TorchAmber, RoundedCornerShape(4.dp))
                            .clickable { vm.setModal(ActiveModal.HERO_INFO) }
                            .testTag("hero_status_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        PixelSpriteImage(bitmap = SpriteCache.hero(hero.heroClass), size = 38.dp)
                        Text(
                            text = "${hero.lvl}",
                            style = MaterialTheme.typography.labelSmall.copy(color = XpGold),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .background(DungeonVoid, RoundedCornerShape(2.dp))
                                .padding(horizontal = 3.dp)
                        )
                    }

                    // HP & XP Bars
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "HP ${hero.hp}/${hero.maxHp}" + if (hero.shield > 0) " (+${hero.shield})" else "",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (hero.hp <= hero.maxHp * 0.25f) HealthCritical else ParchmentText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            val goldText = if (hero.gold >= 1_000_000) {
                                "${"%.1f".format(hero.gold / 1_000_000f)}Mg"
                            } else {
                                "%,dg".format(hero.gold)
                            }
                            Text(
                                text = "D${level.depth} • $goldText",
                                style = MaterialTheme.typography.labelSmall.copy(color = XpGold)
                            )
                        }
                        PixelBar(
                            value = hero.hp,
                            maxValue = hero.maxHp,
                            fillColor = if (hero.hp <= hero.maxHp * 0.25f) HealthRed else HealthGreen,
                            shieldValue = hero.shield,
                            height = 10.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        PixelBar(
                            value = hero.exp,
                            maxValue = hero.maxExp(),
                            fillColor = XpGold,
                            height = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        // Armor & Weapon durability / wear blue lines right under XP bar
                        val equippedArmor = hero.armor
                        val armorDur = equippedArmor?.durability ?: 0
                        val armorMaxDur = (equippedArmor?.maxDurability ?: 100).coerceAtLeast(1)
                        val armorBarColor = when {
                            equippedArmor == null -> SubtleText.copy(alpha = 0.35f)
                            armorDur <= 0 -> HealthRed
                            armorDur <= armorMaxDur * 0.25f -> WarningOrange
                            else -> ShieldCyan
                        }
                        val equippedWeapon = hero.weapon
                        val weaponDur = equippedWeapon?.durability ?: 0
                        val weaponMaxDur = (equippedWeapon?.maxDurability ?: 100).coerceAtLeast(1)
                        val weaponBarColor = when {
                            equippedWeapon == null -> SubtleText.copy(alpha = 0.35f)
                            weaponDur <= 0 -> HealthRed
                            weaponDur <= weaponMaxDur * 0.25f -> WarningOrange
                            else -> ArcaneBlue
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PixelBar(
                                value = armorDur,
                                maxValue = armorMaxDur,
                                fillColor = armorBarColor,
                                height = 4.dp,
                                modifier = Modifier.weight(1f).testTag("armor_durability_bar")
                            )
                            PixelBar(
                                value = weaponDur,
                                maxValue = weaponMaxDur,
                                fillColor = weaponBarColor,
                                height = 4.dp,
                                modifier = Modifier.weight(1f).testTag("weapon_durability_bar")
                            )
                        }
                    }

                    // Keys, Journal & Menu
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (hero.keysIron > 0) {
                                Text("🔑${hero.keysIron}", style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText))
                            }
                            if (hero.keysGold > 0) {
                                Text("🗝${hero.keysGold}", style = MaterialTheme.typography.labelSmall.copy(color = XpGold))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { vm.setModal(ActiveModal.JOURNAL) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("journal_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = "Journal",
                                    tint = TorchAmberBright
                                )
                            }
                            IconButton(
                                onClick = { vm.setModal(ActiveModal.MENU) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("game_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = stringResource(R.string.cd_menu),
                                    tint = ParchmentText
                                )
                            }
                        }
                    }
                }

                // Active Buffs Strip
                if (hero.buffs.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        hero.buffs.entries.take(5).forEach { (buff, turns) ->
                            val col = if (buff.isNegative) NegativeRed else PositiveGreen
                            Text(
                                text = if (turns >= 90) buff.label else "${buff.label} $turns",
                                style = MaterialTheme.typography.labelSmall.copy(color = col),
                                modifier = Modifier
                                    .background(DungeonVoid, RoundedCornerShape(3.dp))
                                    .border(1.dp, col.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Boss HP Bars (supports twin Castle bosses, 3-stage fusion, and Boss World)
            val activeBosses = level.mobs.filter { it.kind.isBoss && it.hp > 0 }
            if (activeBosses.isNotEmpty()) {
                val compact = activeBosses.size > 2
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(3f)
                        .background(Color(0xFF2B1115))
                        .padding(horizontal = 12.dp, vertical = if (compact) 3.dp else 5.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp)
                ) {
                    activeBosses.take(5).forEach { boss ->
                        val isFusion = boss.kind == MobKind.BALLER_NOOB_FUSION
                        val stage = boss.fusionStage.coerceIn(1, 3)
                        val barColor = when {
                            isFusion && stage == 3 -> XpGold
                            isFusion && stage == 2 -> WarningOrange
                            else -> HealthRed
                        }
                        val labelColor = when {
                            isFusion && stage == 3 -> XpGold
                            isFusion && stage == 2 -> WarningOrange
                            else -> NegativeRed
                        }
                        val title = if (isFusion) {
                            "${boss.kind.displayName.uppercase()} [STAGE $stage/3]"
                        } else {
                            boss.kind.displayName.uppercase()
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium.copy(color = labelColor),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            PixelBar(
                                value = boss.hp,
                                maxValue = boss.maxHp,
                                fillColor = barColor,
                                height = if (compact) 7.dp else 10.dp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${boss.hp}/${boss.maxHp}",
                                style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText)
                            )
                        }
                    }
                }
            }

            // 2. MAIN INTERACTIVE DUNGEON CANVAS (strictly clipped so terrain never overlaps HUD!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .zIndex(0f)
                    .clipToBounds()
            ) {
                DungeonCanvas(
                    hero = hero,
                    level = level,
                    floatingTexts = state.floatingTexts,
                    vfx = state.vfx,
                    movePath = state.movePath,
                    renderTick = state.renderTick,
                    screenShake = state.screenShake,
                    cameraResetToken = state.cameraResetToken,
                    aimingActive = state.aimingItem != null,
                    examiningActive = state.examining,
                    onTileTap = { tx, ty -> vm.onTileTapped(tx, ty) },
                    onTileLongPress = { tx, ty -> vm.onTileLongPressed(tx, ty) }
                )

                // Aiming Banner
                state.aimingItem?.let { aim ->
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(DungeonPanel.copy(alpha = 0.94f))
                            .border(1.5.dp, TorchAmberBright, RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Tap target for ${aim.name}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TorchAmberBright)
                        )
                        Text(
                            text = "CANCEL",
                            style = MaterialTheme.typography.labelSmall.copy(color = NegativeRed),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { vm.cancelAiming() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("cancel_aim_button")
                        )
                    }
                }

                // Examine / Identify Mode Banner
                if (state.examining) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(DungeonPanel.copy(alpha = 0.95f))
                            .border(1.5.dp, ShieldCyan, RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("examine_mode_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Tap anything to identify",
                            style = MaterialTheme.typography.bodySmall.copy(color = ShieldCyan)
                        )
                        Text(
                            text = "SEARCH",
                            style = MaterialTheme.typography.labelSmall.copy(color = TorchAmberBright),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { vm.searchAround() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("examine_search_button")
                        )
                        Text(
                            text = "CANCEL",
                            style = MaterialTheme.typography.labelSmall.copy(color = NegativeRed),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { vm.cancelExamine() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("examine_cancel_button")
                        )
                    }
                }

                // Badge Unlocked Toast Banner (with boss face or item photo!)
                state.badgeToast?.let { badgeKey ->
                    val info = com.example.game.data.GameCatalogs.BADGE_INFO[badgeKey]
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp, start = 14.dp, end = 14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(DungeonPanel.copy(alpha = 0.96f))
                            .border(2.dp, XpGold, RoundedCornerShape(6.dp))
                            .clickable { vm.dismissBadgeToast() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("badge_unlock_toast"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(DungeonObsidian, RoundedCornerShape(4.dp))
                                .border(1.dp, XpGold.copy(alpha = 0.7f), RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSpriteImage(bitmap = badgeBitmap(badgeKey), size = 32.dp)
                        }
                        Column {
                            Text(
                                text = "BADGE UNLOCKED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = XpGold,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = info?.first ?: badgeKey,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ParchmentText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                // Floating Descend / Ascend buttons when hero stands on stairs
                if (level.tileAt(hero.x, hero.y) == Tile.EXIT) {
                    PixelButton(
                        text = "DESCEND ↓",
                        onClick = { vm.descendStairs() },
                        primary = true,
                        testTag = "descend_stairs_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                } else if (level.tileAt(hero.x, hero.y) == Tile.ENTRANCE && level.depth > 1) {
                    PixelButton(
                        text = "ASCEND ↑",
                        onClick = { vm.ascendStairs() },
                        primary = true,
                        testTag = "ascend_stairs_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                }

                // Recenter Camera button
                IconButton(
                    onClick = { vm.resetCamera() },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 8.dp, bottom = 8.dp)
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(DungeonPanel.copy(alpha = 0.8f))
                        .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                        .testTag("recenter_camera_button")
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = "Center on hero", tint = ParchmentText)
                }

                // Optional Precision D-Pad
                if (state.showDpad) {
                    PrecisionDpad(
                        onMove = { dx, dy -> vm.moveDir(dx, dy) },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 8.dp, bottom = 8.dp)
                    )
                }
            }

            // 3. COMPACT GAME LOG
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(3f)
                    .background(DungeonVoid.copy(alpha = 0.96f))
                    .border(1.dp, DungeonBorder.copy(alpha = 0.5f))
                    .clickable { vm.setModal(ActiveModal.LOG_HISTORY) }
                    .testTag("game_log_bar")
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                state.logs.takeLast(2).forEach { entry ->
                    val col = when (entry.tone) {
                        LogTone.POSITIVE -> PositiveGreen
                        LogTone.NEGATIVE -> NegativeRed
                        LogTone.WARNING -> WarningOrange
                        LogTone.HIGHLIGHT -> HighlightGold
                        LogTone.NORMAL -> ParchmentText.copy(alpha = 0.86f)
                    }
                    Text(
                        text = entry.text,
                        style = MaterialTheme.typography.bodySmall.copy(color = col),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 4. BOTTOM HUD: Quickslots + Core Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(3f)
                    .background(DungeonSlate)
                    .navigationBarsPadding()
                    .border(1.dp, DungeonBorder)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // 4 Quickslots
                for (i in 0 until 4) {
                    val qId = hero.quickslots.getOrNull(i)
                    val qItem = qId?.let { vm.findItemById(hero, it) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (qItem != null) DungeonPanelElevated else DungeonPanel)
                            .border(
                                1.5.dp,
                                if (state.aimingItem != null && state.aimingItem.id == qItem?.id) TorchAmberBright else DungeonBorder,
                                RoundedCornerShape(4.dp)
                            )
                            .clickable(enabled = qItem != null) { vm.onQuickslotTap(i) }
                            .testTag("quickslot_$i"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qItem != null) {
                            PixelSpriteImage(bitmap = SpriteCache.item(qItem), size = 30.dp)
                            val badge = when {
                                qItem.maxCharges in 1..20 -> "${qItem.charges}"
                                qItem.category == ItemCategory.WATERSKIN -> "${qItem.charges}"
                                qItem.quantity > 1 -> "${qItem.quantity}"
                                else -> null
                            }
                            badge?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TorchAmberBright),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                )
                            }
                        } else {
                            Text("${i + 1}", style = MaterialTheme.typography.labelSmall.copy(color = SubtleText))
                        }
                    }
                }

                // Wait, Examine/Search, Backpack
                HudIconBtn(Icons.Filled.HourglassEmpty, stringResource(R.string.cd_wait), "wait_button") { vm.waitTurn() }
                HudIconBtn(
                    icon = Icons.Filled.Search,
                    cd = if (state.examining) "Search secrets" else "Identify or inspect",
                    tag = "search_button",
                    tint = if (state.examining) ShieldCyan else ParchmentText
                ) { vm.toggleExamineMode() }
                val invCd = stringResource(R.string.cd_inventory)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(DungeonPanelElevated)
                        .border(1.5.dp, TorchAmber, RoundedCornerShape(4.dp))
                        .clickable { vm.setModal(ActiveModal.INVENTORY) }
                        .semantics { contentDescription = invCd }
                        .testTag("backpack_button"),
                    contentAlignment = Alignment.Center
                ) {
                    PixelSpriteImage(
                        bitmap = SpriteCache.bagIcon(BagTab.MAIN),
                        size = 30.dp
                    )
                }
            }
        }

        // Modal Overlays (always strictly on top of HUD and terrain!)
        Box(modifier = Modifier.fillMaxSize().zIndex(10f)) {
            GameOverlays(state = state, vm = vm)
        }
    }
}

@Composable
private fun HudIconBtn(
    icon: ImageVector,
    cd: String,
    tag: String,
    tint: Color = ParchmentText,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(DungeonPanelElevated)
            .border(1.5.dp, DungeonBorderLight, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun PrecisionDpad(onMove: (Int, Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HudIconBtn(Icons.Filled.KeyboardArrowUp, "Move up", "dpad_up") { onMove(0, -1) }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            HudIconBtn(Icons.Filled.KeyboardArrowLeft, "Move left", "dpad_left") { onMove(-1, 0) }
            HudIconBtn(Icons.Filled.Stop, "Wait", "dpad_wait") { onMove(0, 0) }
            HudIconBtn(Icons.Filled.KeyboardArrowRight, "Move right", "dpad_right") { onMove(1, 0) }
        }
        HudIconBtn(Icons.Filled.KeyboardArrowDown, "Move down", "dpad_down") { onMove(0, 1) }
    }
}
