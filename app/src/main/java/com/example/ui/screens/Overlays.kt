package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material3.*
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.data.GameCatalogs
import com.example.game.data.ScytheCatalog
import com.example.game.model.*
import com.example.ui.GameViewModel
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteImage
import com.example.ui.sprites.SpriteCache
import com.example.ui.theme.*

@Composable
fun GameOverlays(state: GameUiState, vm: GameViewModel) {
    when (state.activeModal) {
        ActiveModal.NONE -> return
        ActiveModal.INVENTORY -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            InventorySheet(state = state, vm = vm)
        }
        ActiveModal.ITEM_INSPECT -> state.inspectedItem?.let { item ->
            ModalScrim(onDismiss = { vm.setModal(ActiveModal.INVENTORY) }) {
                ItemInspectSheet(item = item, equipped = state.inspectedFromEquipped, hero = state.hero, vm = vm)
            }
        }
        ActiveModal.PICKER_FOR_SCROLL -> state.pendingScroll?.let { scroll ->
            ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
                ScrollTargetPicker(scroll = scroll, state = state, vm = vm)
            }
        }
        ActiveModal.HERO_INFO -> state.hero?.let { hero ->
            ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
                HeroInfoSheet(hero = hero, stats = state.stats, onClose = { vm.setModal(ActiveModal.NONE) })
            }
        }
        ActiveModal.LOG_HISTORY -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            LogHistorySheet(logs = state.logs, onClose = { vm.setModal(ActiveModal.NONE) })
        }
        ActiveModal.MENU -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            MenuSheet(state = state, vm = vm)
        }
        ActiveModal.SHOP -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            ShopSheet(state = state, vm = vm)
        }
        ActiveModal.ALCHEMY -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            AlchemySheet(state = state, vm = vm)
        }
        ActiveModal.RANKINGS -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            RankingsSheet(rankings = state.rankings, onClose = { vm.setModal(ActiveModal.NONE) })
        }
        ActiveModal.BADGES -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            BadgesSheet(unlocked = state.badges, onClose = { vm.setModal(ActiveModal.NONE) })
        }
        ActiveModal.SETTINGS -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            MenuSheet(state = state, vm = vm)
        }
        ActiveModal.TILE_EXAMINE -> state.examineTarget?.let { target ->
            ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
                TileExamineSheet(target = target, state = state, onClose = { vm.setModal(ActiveModal.NONE) })
            }
        }
        ActiveModal.JOURNAL -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            JournalSheet(state = state, vm = vm)
        }
        ActiveModal.SELL_BEACON -> ModalScrim(onDismiss = { vm.setModal(ActiveModal.NONE) }) {
            SellBeaconSheet(state = state, vm = vm)
        }
    }
}

@Composable
fun ModalScrim(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            content()
        }
    }
}

@Composable
private fun ModalHeader(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge.copy(color = TorchAmberBright))
        IconButton(onClick = onClose, modifier = Modifier.size(48.dp).testTag("modal_close_button")) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = ParchmentText)
        }
    }
}

@Composable
private fun InventorySheet(state: GameUiState, vm: GameViewModel) {
    val hero = state.hero ?: return
    val activeTab = state.activeBagTab
    val tabItems = when (activeTab) {
        BagTab.MAIN -> hero.backpack.filter { it.homeBag() == BagTab.MAIN }
        BagTab.COIN_BAG -> emptyList()
        else -> hero.backpack.filter { it.homeBag() == activeTab }
    }

    // Classic Pixel Dungeon olive-slate beveled Backpack window
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 390.dp)
            .background(PackFrameOuter)
            .padding(2.dp)
            .background(PackFrameInner)
            .padding(2.dp)
            .background(PackHeaderBg)
            .testTag("backpack_grid_window")
    ) {
        // Header bar: centered bright yellow title + close button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(PackHeaderBg)
                .padding(horizontal = 4.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelSpriteImage(bitmap = SpriteCache.bagIcon(activeTab), size = 24.dp)
                Text(
                    text = activeTab.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PackTitleYellow,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
            }
            IconButton(
                onClick = { vm.setModal(ActiveModal.NONE) },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .testTag("modal_close_button")
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = ParchmentText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Top 4-slot Equipment Row: Weapon | Armor | Accessory 1 | Accessory 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PackGridDivider)
                .padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            BackpackCell(
                item = hero.weapon,
                hero = hero,
                isEquipSlot = true,
                placeholderKind = "weapon",
                testTag = "equip_slot_weapon",
                onClick = { hero.weapon?.let { vm.inspectItem(it, true) } },
                modifier = Modifier.weight(1f)
            )
            BackpackCell(
                item = hero.armor,
                hero = hero,
                isEquipSlot = true,
                placeholderKind = "armor",
                testTag = "equip_slot_armor",
                onClick = { hero.armor?.let { vm.inspectItem(it, true) } },
                modifier = Modifier.weight(1f)
            )
            BackpackCell(
                item = hero.accessory1,
                hero = hero,
                isEquipSlot = true,
                placeholderKind = "ring",
                testTag = "equip_slot_accessory_1",
                onClick = { hero.accessory1?.let { vm.inspectItem(it, true) } },
                modifier = Modifier.weight(1f)
            )
            BackpackCell(
                item = hero.accessory2,
                hero = hero,
                isEquipSlot = true,
                placeholderKind = "relic",
                testTag = "equip_slot_accessory_2",
                onClick = { hero.accessory2?.let { vm.inspectItem(it, true) } },
                modifier = Modifier.weight(1f)
            )
        }

        // Main 4x5 Grid (20 square slots)
        if (activeTab == BagTab.COIN_BAG) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PackSlotBg)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelSpriteImage(SpriteCache.bagIcon(BagTab.COIN_BAG), size = 56.dp)
                Text(
                    text = "${hero.gold} GOLD",
                    style = MaterialTheme.typography.headlineSmall.copy(color = PackTitleYellow, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Collected: ${state.stats.goldCollected}g  •  Iron Keys: ${hero.keysIron}  •  Gold Keys: ${hero.keysGold}",
                    style = MaterialTheme.typography.labelSmall.copy(color = ParchmentText),
                    textAlign = TextAlign.Center
                )
                val nextShop = state.shopFloors.firstOrNull { it >= (state.level?.depth ?: 1) }
                Text(
                    text = if (nextShop != null) "Next roaming merchant near Floor $nextShop" else "All merchants visited this run",
                    style = MaterialTheme.typography.labelSmall.copy(color = ShieldCyan),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val cols = 4
            val rows = maxOf(5, (tabItems.size + cols - 1) / cols)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
                    .background(PackGridDivider)
                    .padding(horizontal = 2.dp)
                    .padding(bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (c in 0 until cols) {
                            val idx = r * cols + c
                            val isCoinCell = (activeTab == BagTab.MAIN && idx == 19)
                            val slotItem = if (isCoinCell) null else tabItems.getOrNull(idx)
                            if (isCoinCell) {
                                CoinBagCell(
                                    gold = hero.gold,
                                    onClick = { vm.setBagTab(BagTab.COIN_BAG) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                BackpackCell(
                                    item = slotItem,
                                    hero = hero,
                                    isEquipSlot = false,
                                    placeholderKind = null,
                                    testTag = if (slotItem != null) "bag_slot_${slotItem.id}" else "bag_empty_$idx",
                                    onClick = { slotItem?.let { vm.inspectItem(it, false) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Auto-collecting Bag Holder Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PackHeaderBg)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            BagTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val count = when (tab) {
                    BagTab.MAIN -> hero.backpack.count { it.homeBag() == BagTab.MAIN }
                    BagTab.COIN_BAG -> hero.gold
                    else -> hero.backpack.count { it.homeBag() == tab }
                }
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .widthIn(min = 50.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (selected) PackEquipSlot else PackSlotBg)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) PackTitleYellow else PackFrameInner,
                            shape = RoundedCornerShape(3.dp)
                        )
                        .clickable { vm.setBagTab(tab) }
                        .padding(horizontal = 4.dp, vertical = 3.dp)
                        .testTag("bag_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    PixelSpriteImage(SpriteCache.bagIcon(tab), size = 24.dp)
                    Text(
                        text = tab.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (selected) PackTitleYellow else ParchmentText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = if (tab == BagTab.COIN_BAG) "${count}g" else "$count",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (count > 0) PositiveGreen else SubtleText,
                            fontSize = 8.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BackpackCell(
    item: ItemInstance?,
    hero: HeroState,
    isEquipSlot: Boolean,
    placeholderKind: String?,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCursed = item != null && (item.cursed && (item.curseKnown || isEquipSlot || !item.identified && item.cursed))
    val bg = when {
        isCursed -> PackSlotCurse
        isEquipSlot -> PackEquipSlot
        else -> PackSlotBg
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(bg)
            .border(1.dp, PackGridDivider)
            .clickable(enabled = item != null, onClick = onClick)
            .padding(3.dp)
            .testTag(testTag)
    ) {
        if (item != null) {
            PixelSpriteImage(
                bitmap = SpriteCache.item(item),
                size = 42.dp,
                modifier = Modifier.align(Alignment.Center)
            )

            // Top-left: quantity or charges (?/max or charges/max)
            val topLeft = when {
                item.category == ItemCategory.WATERSKIN -> "${item.charges}"
                item.maxCharges in 1..20 -> if (!item.identified) "?/${item.maxCharges}" else "${item.charges}/${item.maxCharges}"
                item.quantity > 1 -> "${item.quantity}"
                else -> null
            }
            topLeft?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 2.dp)
                )
            }

            // Top-right: [STR] requirement or STR? if unidentified
            if (item.category == ItemCategory.WEAPON || item.category == ItemCategory.ARMOR || item.category == ItemCategory.THROWN) {
                val req = item.strReq()
                val tooHeavy = hero.effectiveStr() < req
                val strText = if (!item.identified && item.category != ItemCategory.THROWN) "${req}?" else "[$req]"
                val strCol = when {
                    !item.identified && item.category != ItemCategory.THROWN -> PackStrWarnAmber
                    tooHeavy -> PackStrTooHeavyRed
                    else -> Color(0xFFD6D6CC)
                }
                Text(
                    text = strText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = strCol,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }

            // Bottom-right: green +level upgrade badge
            if (item.identified && item.level != 0 && (item.category == ItemCategory.WEAPON || item.category == ItemCategory.ARMOR || item.category == ItemCategory.RING)) {
                Text(
                    text = if (item.level > 0) "+${item.level}" else "${item.level}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (item.level > 0) PackUpgradeGreen else NegativeRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 2.dp)
                )
            }
            // Thin blue durability/wear line along bottom edge of armor & weapon slots
            if (item.category == ItemCategory.ARMOR || item.category == ItemCategory.WEAPON) {
                val maxD = item.maxDurability.coerceAtLeast(1)
                val ratio = (item.durability.toFloat() / maxD).coerceIn(0f, 1f)
                val barCol = when {
                    item.durability <= 0 -> HealthRed
                    ratio <= 0.25f -> WarningOrange
                    item.category == ItemCategory.WEAPON -> ArcaneBlue
                    else -> ShieldCyan
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.Black.copy(alpha = 0.7f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(ratio)
                            .background(barCol)
                    )
                }
            }
            // Active relic tag on God Cross if already triggered once
            if (item.artifactKind == ArtifactKind.GOD_CROSS) {
                Text(
                    text = if (hero.godCrossUsed) "✗" else "✝",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (hero.godCrossUsed) SubtleText else PackTitleYellow,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        } else if (placeholderKind != null) {
            val icon = when (placeholderKind) {
                "armor" -> Icons.Outlined.Checkroom
                "ring" -> Icons.Outlined.Circle
                "relic" -> Icons.Outlined.Workspaces
                else -> Icons.Outlined.Shield
            }
            Icon(
                imageVector = icon,
                contentDescription = placeholderKind,
                tint = PackPlaceholderInk,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
            )
        }
    }
}

@Composable
private fun CoinBagCell(gold: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(PackSlotBg)
            .border(1.dp, PackGridDivider)
            .clickable(onClick = onClick)
            .padding(3.dp)
            .testTag("bag_coin_cell")
    ) {
        Text(
            text = "$gold",
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.align(Alignment.TopStart)
        )
        PixelSpriteImage(
            bitmap = SpriteCache.bagIcon(BagTab.COIN_BAG),
            size = 36.dp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)
        )
    }
}

@Composable
private fun ItemInspectSheet(item: ItemInstance, equipped: Boolean, hero: HeroState?, vm: GameViewModel) {
    PixelPanel(modifier = Modifier.fillMaxWidth(), borderColor = TorchAmberBright) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ModalHeader(item.displayName()) { vm.setModal(ActiveModal.INVENTORY) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                PixelSpriteImage(SpriteCache.item(item), size = 48.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(item.desc, style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
                    Text(
                        text = "Holder: ${item.homeBag().title}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TorchAmber)
                    )
                    if (item.category == ItemCategory.WEAPON && hero != null) {
                        val broken = item.isWeaponBroken()
                        Text(
                            if (broken) "Damage: DULL (35% — Repair at Merchant!) | STR Req: ${item.strReq()}"
                            else "Damage: ${item.effectiveMin(hero.lvl)}–${item.effectiveMax(hero.lvl)} | STR Req: ${item.strReq()} (You: ${hero.effectiveStr()})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (broken || hero.effectiveStr() < item.strReq()) NegativeRed else PositiveGreen
                            )
                        )
                        Text(
                            "Durability: ${item.durability}/${item.maxDurability}" + if (broken) " (BROKEN)" else "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = when {
                                    broken -> HealthRed
                                    item.durability <= item.maxDurability * 0.25f -> WarningOrange
                                    else -> ArcaneBlue
                                },
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (item.category == ItemCategory.ARMOR && hero != null) {
                        val broken = item.isArmorBroken()
                        Text(
                            if (broken) "Block: 0 (BROKEN — Repair at Merchant!) | STR Req: ${item.strReq()}"
                            else "Block: ${item.armorDrMin()}–${item.armorDrMax()} | STR Req: ${item.strReq()} (You: ${hero.effectiveStr()})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (broken || hero.effectiveStr() < item.strReq()) NegativeRed else PositiveGreen
                            )
                        )
                        Text(
                            "Durability: ${item.durability}/${item.maxDurability}" + if (broken) " (BROKEN)" else "",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = when {
                                    broken -> HealthRed
                                    item.durability <= item.maxDurability * 0.25f -> WarningOrange
                                    else -> ShieldCyan
                                },
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (item.artifactKind == ArtifactKind.GOD_CROSS && hero != null) {
                        Text(
                            if (hero.godCrossUsed) "Cheat-death blessing: Used" else "Cheat-death blessing: READY",
                            style = MaterialTheme.typography.labelSmall.copy(color = if (hero.godCrossUsed) SubtleText else PackTitleYellow)
                        )
                    }
                    if (item.defId == "ally_spawner" || item.defId == "miku_headset" || item.category == ItemCategory.WAND) {
                        Text(
                            "Charges: ${item.charges}/${item.maxCharges}",
                            style = MaterialTheme.typography.labelSmall.copy(color = ShieldCyan)
                        )
                    }
                    if (item.defId == "merchant_beacon") {
                        Text(
                            "Sales left: ${item.charges}/${item.maxCharges} (only consumed when all sales are used!)",
                            style = MaterialTheme.typography.labelSmall.copy(color = ShieldCyan, fontWeight = FontWeight.Bold)
                        )
                    }
                    if (item.allEnchantStacks > 0) {
                        Text(
                            "ALL ENCHANTS ACTIVE: ${item.allEnchantStacks}+ power (every weapon enchant & armor glyph stacked!)",
                            style = MaterialTheme.typography.labelSmall.copy(color = XpGold, fontWeight = FontWeight.Bold)
                        )
                    }
                    item.weaponEnchant?.takeIf { item.identified }?.let {
                        Text("Enchant: ${it.title} — ${it.desc}", style = MaterialTheme.typography.labelSmall.copy(color = ArcaneBlue))
                    }
                    item.armorGlyph?.takeIf { item.identified }?.let {
                        Text("Glyph: ${it.title} — ${it.desc}", style = MaterialTheme.typography.labelSmall.copy(color = ArcaneBlue))
                    }
                    if (item.cursed && item.curseKnown) {
                        Text("CURSED: Cannot be unequipped without cleansing.", style = MaterialTheme.typography.labelSmall.copy(color = CursePurple))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                when (item.category) {
                    ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.RING -> {
                        if (!equipped) {
                            PixelButton("EQUIP", { vm.equipItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_equip_button")
                        } else {
                            PixelButton("UNEQUIP", { vm.unequipItem(item) }, enabled = !item.cursed, modifier = Modifier.weight(1f), testTag = "item_unequip_button")
                        }
                        if (item.artifactKind == ArtifactKind.MAGE_STAFF && item.charges > 0) {
                            PixelButton("ZAP", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_zap_button")
                        }
                    }
                    ItemCategory.ARTIFACT -> {
                        if (!equipped) {
                            PixelButton("EQUIP", { vm.equipItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_equip_button")
                        } else {
                            PixelButton("ACTIVATE", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_use_button")
                            PixelButton("UNEQUIP", { vm.unequipItem(item) }, enabled = !item.cursed, modifier = Modifier.weight(1f), testTag = "item_unequip_button")
                        }
                    }
                    ItemCategory.WAND -> PixelButton(
                        text = if (item.charges > 0) "ZAP (${item.charges})" else "EMPTY",
                        onClick = { vm.useItem(item) },
                        primary = item.charges > 0,
                        enabled = item.charges > 0,
                        modifier = Modifier.weight(1f),
                        testTag = "item_zap_wand_button"
                    )
                    ItemCategory.POTION -> PixelButton("DRINK", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_drink_button")
                    ItemCategory.SCROLL -> PixelButton("READ", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_read_button")
                    ItemCategory.SEED -> PixelButton("USE SEED", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_seed_button")
                    ItemCategory.FOOD -> PixelButton("EAT", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_eat_button")
                    ItemCategory.WATERSKIN -> PixelButton("SIP", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_sip_button")
                    ItemCategory.AMULET -> PixelButton("ASCEND", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_ascend_button")
                    ItemCategory.MISC -> when {
                        item.defId.startsWith("tp_") -> PixelButton("TELEPORT", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_teleport_button")
                        item.defId == "ally_spawner" -> PixelButton("SPAWN (${item.charges})", { vm.useItem(item) }, primary = true, enabled = item.charges > 0, modifier = Modifier.weight(1f), testTag = "item_spawn_ally_button")
                        item.defId == "merchant_beacon" -> PixelButton("OPEN BEACON", { vm.useItem(item) }, primary = true, enabled = item.charges > 0, modifier = Modifier.weight(1f), testTag = "item_open_beacon_button")
                        item.defId == "repair_tool" -> PixelButton("REPAIR", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_repair_button")
                        else -> PixelButton("USE", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_use_button")
                    }
                    else -> PixelButton("USE", { vm.useItem(item) }, primary = true, modifier = Modifier.weight(1f), testTag = "item_use_button")
                }
                if (!equipped) {
                    PixelButton("DROP", { vm.dropItem(item) }, danger = true, modifier = Modifier.weight(1f), testTag = "item_drop_button")
                }
            }

            // One-click Identify button (matches real Pixel Dungeon) when item is unidentified
            if (!item.identified && hero != null && item.category in listOf(
                    ItemCategory.POTION, ItemCategory.SCROLL, ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.RING
                )
            ) {
                val idScrollCount = hero.backpack.filter { it.scrollKind == ScrollKind.IDENTIFY }.sumOf { it.quantity }
                if (idScrollCount > 0) {
                    PixelButton(
                        text = "IDENTIFY ($idScrollCount)",
                        onClick = { vm.identifyItemDirectly(item) },
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "item_identify_direct_button"
                    )
                } else {
                    Text(
                        text = "Unidentified — use a Scroll of Identify or test it to reveal true properties.",
                        style = MaterialTheme.typography.labelSmall.copy(color = WarningOrange)
                    )
                }
            }

            // Pin to Quickslot row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("PIN:", style = MaterialTheme.typography.labelSmall.copy(color = MutedStoneText))
                for (slot in 0..3) {
                    PixelButton("Q${slot + 1}", { vm.pinQuickslot(item, slot) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ScrollTargetPicker(scroll: ItemInstance, state: GameUiState, vm: GameViewModel) {
    val hero = state.hero ?: return
    val allEquipped = listOfNotNull(hero.weapon, hero.armor) + hero.accessories()
    val candidates = when {
        scroll.defId == "miku_scroll_mega_upgrade" || scroll.defId == "miku_scroll_all_enchant" -> {
            (allEquipped + hero.backpack).filter {
                it.category in listOf(
                    ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.RING, ItemCategory.ARTIFACT, ItemCategory.WAND
                )
            }.distinctBy { it.id }
        }
        scroll.scrollKind == ScrollKind.ENCHANT -> {
            (listOfNotNull(hero.weapon, hero.armor) + hero.backpack)
                .filter { it.category == ItemCategory.WEAPON || it.category == ItemCategory.ARMOR }
        }
        else -> {
            allEquipped + hero.backpack.filter {
                it.category in listOf(
                    ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.RING,
                    ItemCategory.ARTIFACT, ItemCategory.WAND, ItemCategory.POTION, ItemCategory.SCROLL
                )
            }
        }
    }
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp), borderColor = ArcaneBlue) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ModalHeader("SELECT TARGET FOR ${scroll.name.uppercase()}") { vm.setModal(ActiveModal.NONE) }
            if (candidates.isEmpty()) {
                Text("No eligible items found.", style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(candidates, key = { it.id }) { target ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(DungeonObsidian)
                                .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                                .clickable { vm.useItem(scroll, targetItem = target) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelSpriteImage(SpriteCache.item(target), size = 26.dp)
                            Text(target.displayName(), style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroInfoSheet(hero: HeroState, stats: RunStats, onClose: () -> Unit) {
    PixelPanel(modifier = Modifier.fillMaxWidth(), borderColor = TorchAmber) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ModalHeader("${hero.heroClass.title.uppercase()} • LVL ${hero.lvl}", onClose)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                PixelSpriteImage(SpriteCache.hero(hero.heroClass), size = 56.dp)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("HP: ${hero.hp} / ${hero.maxHp}  (Shield: ${hero.shield})", style = MaterialTheme.typography.bodySmall.copy(color = HealthGreen))
                    Text("Strength: ${hero.effectiveStr()}   Gold: ${hero.gold}", style = MaterialTheme.typography.bodySmall.copy(color = XpGold))
                    Text("Attack Skill: ${hero.atkSkill}   Defense Skill: ${hero.defSkill}", style = MaterialTheme.typography.bodySmall.copy(color = ArcaneBlue))
                    Text("Hunger: ${hero.hunger.toInt()}/450", style = MaterialTheme.typography.bodySmall.copy(color = HungerBrown))
                }
            }
            HorizontalDivider(color = DungeonBorder)
            Text("RUN STATS", style = MaterialTheme.typography.labelMedium.copy(color = MutedStoneText))
            Text("Turns: ${stats.turns}  •  Monsters Slain: ${stats.kills}  •  Bosses: ${stats.bossesSlain}", style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
            Text("Damage Dealt: ${stats.damageDealt}  •  Secrets Found: ${stats.secretsFound}", style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
            Text(hero.heroClass.perkSummary, style = MaterialTheme.typography.bodySmall.copy(color = ShieldCyan))
        }
    }
}

@Composable
private fun LogHistorySheet(logs: List<LogEntry>, onClose: () -> Unit) {
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
        Column {
            ModalHeader("ADVENTURE LOG", onClose)
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(logs.reversed(), key = { it.id }) { e ->
                    val col = when (e.tone) {
                        LogTone.POSITIVE -> PositiveGreen
                        LogTone.NEGATIVE -> NegativeRed
                        LogTone.WARNING -> WarningOrange
                        LogTone.HIGHLIGHT -> HighlightGold
                        LogTone.NORMAL -> ParchmentText
                    }
                    Text(e.text, style = MaterialTheme.typography.bodySmall.copy(color = col))
                }
            }
        }
    }
}

@Composable
private fun MenuSheet(state: GameUiState, vm: GameViewModel) {
    val isSettingsOnly = state.activeModal == ActiveModal.SETTINGS
    val pct = (state.brightness * 100f).toInt()
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 580.dp)) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModalHeader(if (isSettingsOnly) "SETTINGS" else "GAME MENU") { vm.setModal(ActiveModal.NONE) }
            if (!isSettingsOnly) {
                PixelButton("RESUME", { vm.setModal(ActiveModal.NONE) }, primary = true, modifier = Modifier.fillMaxWidth())
            }

            // Brightness control (can boost up to 160% with luminous veil!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(DungeonObsidian)
                    .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BRIGHTNESS: $pct%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (state.brightness > 1.15f) TorchAmberBright else ParchmentText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PixelButton(
                            text = "NORM",
                            onClick = { vm.setBrightness(1.0f) },
                            primary = kotlin.math.abs(state.brightness - 1.0f) < 0.05f,
                            testTag = "brightness_norm_button"
                        )
                        PixelButton(
                            text = "HIGH",
                            onClick = { vm.setBrightness(1.5f) },
                            primary = state.brightness >= 1.4f,
                            testTag = "brightness_high_button"
                        )
                    }
                }
                Slider(
                    value = state.brightness,
                    onValueChange = { vm.setBrightness(it) },
                    valueRange = 0.5f..1.6f,
                    colors = SliderDefaults.colors(
                        thumbColor = TorchAmberBright,
                        activeTrackColor = TorchAmber,
                        inactiveTrackColor = DungeonBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("brightness_slider")
                )
            }

            PixelButton(
                text = "ORIENTATION: ${if (state.landscapeMode) "LANDSCAPE" else "PORTRAIT"}",
                onClick = { vm.toggleLandscapeMode() },
                primary = state.landscapeMode,
                modifier = Modifier.fillMaxWidth(),
                testTag = "menu_landscape_toggle"
            )
            PixelButton(
                text = "SOUND: ${if (state.soundEnabled) "ON" else "OFF"}",
                onClick = { vm.toggleSound() },
                modifier = Modifier.fillMaxWidth(),
                testTag = "menu_sound_toggle"
            )
            if (!isSettingsOnly) {
                PixelButton(
                    text = "D-PAD: ${if (state.showDpad) "VISIBLE" else "HIDDEN"}",
                    onClick = { vm.toggleDpad() },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "menu_dpad_toggle"
                )
                PixelButton("JOURNAL", { vm.setModal(ActiveModal.JOURNAL) }, modifier = Modifier.fillMaxWidth(), testTag = "menu_journal_button")
                PixelButton("RANKINGS", { vm.setModal(ActiveModal.RANKINGS) }, modifier = Modifier.fillMaxWidth())
                PixelButton("BADGES", { vm.setModal(ActiveModal.BADGES) }, modifier = Modifier.fillMaxWidth())
                PixelButton("SAVE & EXIT TO TITLE", { vm.backToTitle() }, danger = true, modifier = Modifier.fillMaxWidth(), testTag = "save_exit_button")
            } else {
                PixelButton("DONE", { vm.setModal(ActiveModal.NONE) }, primary = true, modifier = Modifier.fillMaxWidth(), testTag = "settings_done_button")
            }
        }
    }
}

@Composable
private fun ShopSheet(state: GameUiState, vm: GameViewModel) {
    val hero = state.hero ?: return
    val isSecretShop = state.level?.depth == 98 && !state.shopIsTravelling
    val headerTitle = when {
        isSecretShop -> "SECRET SHOP (${"%,d".format(hero.gold)}g)"
        state.shopIsTravelling -> "TRAVELLING TRADER (${"%,d".format(hero.gold)}g)"
        else -> "MERCHANT (${"%,d".format(hero.gold)}g)"
    }
    val borderColor = if (state.shopIsTravelling) ShieldCyan else XpGold
    val sellables = hero.backpack.filter {
        it.category !in listOf(ItemCategory.GOLD, ItemCategory.AMULET, ItemCategory.WATERSKIN)
    }
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 540.dp), borderColor = borderColor) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedNpcPortrait(
                    kind = if (state.shopIsTravelling) "travelling_merchant" else "merchant",
                    modifier = Modifier.size(width = 40.dp, height = 44.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    ModalHeader(headerTitle) { vm.setModal(ActiveModal.NONE) }
                }
            }

            // BUY / SELL mode tabs (classic Pixel Dungeon shop selling!)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PixelButton(
                    text = "BUY (${state.shopItems.size})",
                    onClick = { vm.setShopModeSell(false) },
                    primary = !state.shopModeSell,
                    modifier = Modifier.weight(1f),
                    testTag = "shop_tab_buy"
                )
                PixelButton(
                    text = "SELL (${sellables.size})",
                    onClick = { vm.setShopModeSell(true) },
                    primary = state.shopModeSell,
                    modifier = Modifier.weight(1f),
                    testTag = "shop_tab_sell"
                )
            }

            if (!state.shopModeSell) {
                Text(
                    if (state.shopIsTravelling) {
                        "Roaming trader with randomized wares & rare limited finds!"
                    } else {
                        "Randomized shop stock including rare limited items."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = MutedStoneText)
                )
                if (state.shopItems.isEmpty()) {
                    Text(
                        "All wares sold out! Switch to SELL or visit another merchant.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.shopItems, key = { it.id }) { item ->
                            val cost = item.price.coerceAtLeast(35)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (item.isLimited) Color(0xFF281B36) else DungeonObsidian)
                                    .border(1.dp, if (item.isLimited) XpGold else DungeonBorder, RoundedCornerShape(4.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PixelSpriteImage(SpriteCache.item(item), size = 28.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (item.isLimited) {
                                            Text(
                                                text = "LIMITED",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = DungeonVoid,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp
                                                ),
                                                modifier = Modifier
                                                    .background(XpGold, RoundedCornerShape(3.dp))
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                        Text(
                                            item.displayName(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (item.isLimited) TorchAmberBright else ParchmentText,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                    Text(
                                        item.desc,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MutedStoneText),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "%,dg".format(cost),
                                        style = MaterialTheme.typography.labelSmall.copy(color = XpGold, fontWeight = FontWeight.Bold)
                                    )
                                }
                                PixelButton("BUY", { vm.buyShopItem(item) }, primary = hero.gold >= cost, enabled = hero.gold >= cost)
                            }
                        }
                    }
                }
            } else {
                Text(
                    "Sell unwanted gear, potions, scrolls, seeds, or wands for gold!",
                    style = MaterialTheme.typography.labelSmall.copy(color = MutedStoneText)
                )
                if (sellables.isEmpty()) {
                    Text(
                        "No sellable items in your backpack.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(sellables, key = { it.id }) { item ->
                            val eachPayout = GameCatalogs.sellValue(item)
                            val totalPayout = eachPayout * item.quantity
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(DungeonObsidian)
                                    .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PixelSpriteImage(SpriteCache.item(item), size = 28.dp)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        item.displayName(),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = ParchmentText,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (item.quantity > 1) {
                                            "x${item.quantity} • +${eachPayout}g ea (All: +${totalPayout}g)"
                                        } else {
                                            "Payout: +${eachPayout}g"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(color = XpGold, fontWeight = FontWeight.Bold)
                                    )
                                }
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    PixelButton(
                                        text = if (item.quantity > 1) "SELL 1" else "SELL",
                                        onClick = { vm.sellAtShop(item, sellAll = false) },
                                        primary = true,
                                        testTag = "shop_sell_one_${item.defId}"
                                    )
                                    if (item.quantity > 1) {
                                        PixelButton(
                                            text = "ALL +${totalPayout}g",
                                            onClick = { vm.sellAtShop(item, sellAll = true) },
                                            testTag = "shop_sell_all_${item.defId}"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellBeaconSheet(state: GameUiState, vm: GameViewModel) {
    val hero = state.hero ?: return
    val beacon = hero.backpack.firstOrNull { it.id == state.activeBeaconId && it.defId == "merchant_beacon" }
    val sellables = hero.backpack.filter {
        it.id != state.activeBeaconId &&
            it.category !in listOf(ItemCategory.GOLD, ItemCategory.AMULET, ItemCategory.WATERSKIN)
    }
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp), borderColor = ShieldCyan) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ModalHeader("MERCHANT'S BEACON (${"%,d".format(hero.gold)}g)") { vm.setModal(ActiveModal.NONE) }
            if (beacon != null) {
                Text(
                    "SALES LEFT: ${beacon.charges} / ${beacon.maxCharges}  •  Closing does NOT consume it!",
                    style = MaterialTheme.typography.labelSmall.copy(color = ShieldCyan, fontWeight = FontWeight.Bold)
                )
            }
            if (sellables.isEmpty()) {
                Text(
                    "No sellable items in your backpack right now.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(sellables, key = { it.id }) { item ->
                        val payout = GameCatalogs.sellValue(item)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(DungeonObsidian)
                                .border(1.dp, DungeonBorder, RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelSpriteImage(SpriteCache.item(item), size = 28.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    item.displayName(),
                                    style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    if (item.quantity > 1) "Sells 1 for +${payout}g" else "Sells for +${payout}g",
                                    style = MaterialTheme.typography.labelSmall.copy(color = XpGold)
                                )
                            }
                            PixelButton(
                                text = "SELL +${payout}g",
                                onClick = { vm.sellWithBeacon(item) },
                                primary = true,
                                testTag = "beacon_sell_item_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlchemySheet(state: GameUiState, vm: GameViewModel) {
    val skin = state.hero?.backpack?.firstOrNull { it.category == ItemCategory.WATERSKIN }
    PixelPanel(modifier = Modifier.fillMaxWidth(), borderColor = ShieldCyan) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ModalHeader("ALCHEMY POT") { vm.setModal(ActiveModal.NONE) }
            Text(
                "Distill 5 dewdrops from your Waterskin (${skin?.charges ?: 0}/20) into a guaranteed Potion of Healing.",
                style = MaterialTheme.typography.bodyMedium.copy(color = ParchmentText)
            )
            PixelButton(
                text = "BREW HEALING POTION",
                onClick = { vm.brewAlchemy() },
                primary = (skin?.charges ?: 0) >= 5,
                enabled = (skin?.charges ?: 0) >= 5,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RankingsSheet(rankings: List<RankEntry>, onClose: () -> Unit) {
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp), borderColor = XpGold) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ModalHeader("RANKINGS", onClose)
            if (rankings.isEmpty()) {
                Text(
                    "No completed runs yet.\nBrave the dungeon to carve your legend!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedStoneText),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(rankings, key = { it.id }) { r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DungeonObsidian, RoundedCornerShape(4.dp))
                                .border(1.dp, if (r.victory) XpGold else DungeonBorder, RoundedCornerShape(4.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PixelSpriteImage(SpriteCache.hero(r.heroClass), size = 32.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${r.heroClass.title} • Score ${r.score}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (r.victory) XpGold else ParchmentText,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    "Depth ${r.depth} • Lvl ${r.level} • ${r.kills} kills • ${if (r.victory) "VICTORY" else "Slain"}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedStoneText)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun badgeBitmap(key: String): androidx.compose.ui.graphics.ImageBitmap = when (key) {
    "first_blood" -> SpriteCache.mob(MobKind.RAT)
    "boss_goo" -> SpriteCache.mob(MobKind.GOO)
    "boss_tengu" -> SpriteCache.mob(MobKind.TENGU)
    "boss_dm300" -> SpriteCache.mob(MobKind.DM300)
    "boss_king" -> SpriteCache.mob(MobKind.DWARF_KING)
    "boss_yog" -> SpriteCache.mob(MobKind.YOG)
    "boss_big_baller" -> SpriteCache.mob(MobKind.BIG_BALLER)
    "boss_big_noob" -> SpriteCache.mob(MobKind.BIG_NOOB)
    "boss_fusion" -> SpriteCache.mob(MobKind.BALLER_NOOB_FUSION)
    "depth_10" -> SpriteCache.tile(Region.PRISON, Tile.EXIT)
    "depth_20" -> SpriteCache.tile(Region.CITY, Tile.EXIT)
    "rich_500" -> SpriteCache.item(GameCatalogs.createGold(500))
    "collector" -> SpriteCache.item(
        GameCatalogs.fromWeaponTemplate(
            GameCatalogs.MELEE_WEAPONS.first { it.defId == "greatsword" },
            level = 3, identified = true
        )
    )
    "veteran" -> SpriteCache.hero(HeroClass.WARRIOR)
    "victory" -> SpriteCache.item(GameCatalogs.createAmulet())
    else -> SpriteCache.item(GameCatalogs.createGold(1))
}

@Composable
private fun BadgesSheet(unlocked: Set<String>, onClose: () -> Unit) {
    PixelPanel(modifier = Modifier.fillMaxWidth().heightIn(max = 540.dp), borderColor = ShieldCyan) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ModalHeader("BADGES (${unlocked.size}/${GameCatalogs.BADGE_INFO.size})", onClose)
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GameCatalogs.BADGE_INFO.entries.toList(), key = { it.key }) { (key, pair) ->
                    val earned = key in unlocked
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (earned) DungeonPanelElevated else DungeonObsidian, RoundedCornerShape(4.dp))
                            .border(1.dp, if (earned) XpGold else DungeonBorder, RoundedCornerShape(4.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (earned) DungeonVoid else DungeonPanel.copy(alpha = 0.6f))
                                .border(1.5.dp, if (earned) XpGold else DungeonBorder, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PixelSpriteImage(
                                bitmap = badgeBitmap(key),
                                size = 38.dp,
                                modifier = Modifier.alpha(if (earned) 1f else 0.32f)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                pair.first,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (earned) XpGold else SubtleText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                pair.second,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (earned) ParchmentText else SubtleText
                                )
                            )
                        }
                        Text(
                            text = if (earned) "OWNED" else "LOCKED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (earned) PositiveGreen else SubtleText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            modifier = Modifier
                                .background(DungeonVoid, RoundedCornerShape(2.dp))
                                .border(
                                    1.dp,
                                    if (earned) PositiveGreen.copy(alpha = 0.7f) else DungeonBorder,
                                    RoundedCornerShape(2.dp)
                                )
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RunEndScreen(
    victory: Boolean,
    hero: HeroState,
    depth: Int,
    stats: RunStats,
    onPlayAgain: () -> Unit,
    onTitle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DungeonVoid)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            borderColor = if (victory) XpGold else NegativeRed
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PixelSpriteImage(
                    bitmap = if (victory) SpriteCache.item(GameCatalogs.createAmulet()) else SpriteCache.hero(hero.heroClass),
                    size = 72.dp
                )
                Text(
                    text = if (victory) "VICTORY!" else "YOU PERISHED",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = if (victory) XpGold else NegativeRed
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stats.causeOfEnd.ifEmpty { if (victory) "Claimed the Amulet of Yendor!" else "Fallen on Depth $depth" },
                    style = MaterialTheme.typography.bodyMedium.copy(color = ParchmentText),
                    textAlign = TextAlign.Center
                )
                HorizontalDivider(color = DungeonBorder)
                Text(
                    text = "${hero.heroClass.title} • Level ${hero.lvl} • Depth $depth",
                    style = MaterialTheme.typography.bodySmall.copy(color = ShieldCyan)
                )
                Text(
                    text = "Gold: ${hero.gold}   Kills: ${stats.kills}   Bosses: ${stats.bossesSlain}   Turns: ${stats.turns}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                PixelButton("PLAY AGAIN", onPlayAgain, primary = true, modifier = Modifier.fillMaxWidth(), testTag = "play_again_button")
                PixelButton("MAIN MENU", onTitle, modifier = Modifier.fillMaxWidth(), testTag = "end_title_button")
            }
        }
    }
}

@Composable
private fun TileExamineSheet(target: ExamineTarget, state: GameUiState, onClose: () -> Unit) {
    val region = Region.forDepth(state.level?.depth ?: 1)
    val mob = target.mob
    val heap = target.heap
    val trap = target.trap
    val borderColor = when {
        mob != null && mob.kind.isBoss -> NegativeRed
        mob != null && mob.allied -> PositiveGreen
        mob != null -> WarningOrange
        target.isShop -> XpGold
        target.isTravellingMerchant -> ShieldCyan
        trap != null -> NegativeRed
        heap != null -> TorchAmberBright
        else -> ShieldCyan
    }

    PixelPanel(
        modifier = Modifier.fillMaxWidth().testTag("tile_examine_modal"),
        borderColor = borderColor
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when {
                !target.explored -> {
                    ModalHeader("UNEXPLORED", onClose)
                    Text(
                        "Thick shadows veil this part of the dungeon. Move closer to reveal what lies here.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedStoneText)
                    )
                }
                mob != null -> {
                    val label = if (mob.allied) "${mob.kind.displayName} (Ally)" else mob.kind.displayName
                    ModalHeader(label, onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        PixelSpriteImage(SpriteCache.mob(mob.kind), size = 56.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "HP: ${mob.hp} / ${mob.maxHp}" + if (mob.shield > 0) " (+${mob.shield})" else "",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (mob.allied) HealthGreen else NegativeRed,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "ATK ${mob.kind.minDmg}–${mob.kind.maxDmg} • DR ${mob.kind.dr} • XP ${mob.kind.exp}",
                                style = MaterialTheme.typography.labelSmall.copy(color = XpGold)
                            )
                            val tags = buildList {
                                if (mob.kind.isBoss) add("BOSS")
                                if (mob.kind.ranged) add("RANGED")
                                if (mob.kind.flying) add("FLYING")
                                if (mob.kind.speed > 1f) add("FAST")
                                if (mob.sleeping) add("SLEEPING")
                            }
                            if (tags.isNotEmpty()) {
                                Text(tags.joinToString(" • "), style = MaterialTheme.typography.labelSmall.copy(color = ShieldCyan))
                            }
                        }
                    }
                    Text(mob.kind.desc, style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
                    if (mob.buffs.isNotEmpty()) {
                        Text(
                            text = "Status: " + mob.buffs.entries.joinToString(", ") { "${it.key.label} (${it.value})" },
                            style = MaterialTheme.typography.labelSmall.copy(color = WarningOrange)
                        )
                    }
                }
                target.isShop -> {
                    ModalHeader("MERCHANT", onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AnimatedNpcPortrait("merchant", modifier = Modifier.size(width = 44.dp, height = 49.dp))
                        Text(
                            "A permanent shopkeeper carrying randomized potions, scrolls, gear, Merchant's Beacons & rare limited items. Tap nearby to browse!",
                            style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                target.isTravellingMerchant -> {
                    ModalHeader("TRAVELLING MERCHANT", onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AnimatedNpcPortrait("travelling_merchant", modifier = Modifier.size(width = 44.dp, height = 49.dp))
                        Text(
                            "A roaming trader found on every floor with randomized supplies and a limited rare item. Walk beside them to trade!",
                            style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                heap != null && heap.items.isNotEmpty() -> {
                    val title = when {
                        heap.lockedChest -> "Locked Golden Chest"
                        heap.isChest -> "Treasure Chest"
                        else -> heap.items.first().displayName()
                    }
                    ModalHeader(title, onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        val bmp = when {
                            heap.lockedChest -> SpriteCache.overlayProp("chest_locked")
                            heap.isChest -> SpriteCache.overlayProp("chest")
                            else -> SpriteCache.item(heap.items.first())
                        }
                        PixelSpriteImage(bmp, size = 48.dp)
                        val body = when {
                            heap.lockedChest -> "Requires a Golden Key from this floor to unlock the treasure inside."
                            heap.isChest -> "Step onto it to open and claim whatever rests inside. Beware of sneaky Mimics!"
                            else -> heap.items.first().desc + if (heap.items.size > 1) "\n(+${heap.items.size - 1} more item(s) beneath.)" else ""
                        }
                        Text(body, style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText), modifier = Modifier.weight(1f))
                    }
                }
                target.isHero && state.hero != null -> {
                    val h = state.hero
                    ModalHeader("${h.heroClass.title} (You)", onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        PixelSpriteImage(SpriteCache.hero(h.heroClass), size = 52.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("HP ${h.hp}/${h.maxHp} • STR ${h.effectiveStr()} • LVL ${h.lvl}", style = MaterialTheme.typography.bodySmall.copy(color = HealthGreen))
                            Text(h.heroClass.perkSummary, style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText))
                        }
                    }
                }
                trap != null -> {
                    ModalHeader(trap.label, onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        PixelSpriteImage(SpriteCache.tile(region, Tile.TRAP_VISIBLE), size = 48.dp)
                        Text(trap.desc + "\nFloat with Levitation or step carefully around it.", style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText), modifier = Modifier.weight(1f))
                    }
                }
                else -> {
                    val (tName, tDesc) = when (target.tile) {
                        Tile.WALL, Tile.WALL_DECO -> "Stone Wall" to "Solid dungeon masonry blocking sight and movement. Search nearby for secret doors."
                        Tile.DOOR -> "Closed Door" to "Enemies passing through open doors are caught off guard — guaranteeing a surprise hit!"
                        Tile.OPEN_DOOR -> "Open Doorway" to "A doorway linking rooms. Great spot for tactical choke points."
                        Tile.LOCKED_DOOR -> "Locked Door" to "Sealed tight. Find an Iron Key on this floor to unlock it."
                        Tile.ENTRANCE -> "Stairs Up" to "Leads back to the upper level where you arrived."
                        Tile.EXIT -> "Stairs Down" to "Descends deeper into the dungeon. Defeat the floor boss if sealed."
                        Tile.WATER -> "Shallow Water" to "Extinguishes burning flames and washes away corrosive ooze."
                        Tile.GRASS -> "Trampled Grass" to "Low foliage swept underfoot."
                        Tile.HIGH_GRASS -> "Tall Grass" to "Blocks line of sight for surprise attacks and often hides dewdrops."
                        Tile.EMBERS -> "Embers" to "Ash left behind by scorching flames."
                        Tile.CHASM -> "Bottomless Chasm" to "A deadly drop into the darkness below."
                        Tile.ALCHEMY -> "Alchemy Pot" to "Distill 5 dewdrops from your Waterskin into a Potion of Healing."
                        else -> "Stone Floor" to "Cold flagstones of the ${region.displayName}. Tap any tile to walk smoothly."
                    }
                    ModalHeader(tName, onClose)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        PixelSpriteImage(SpriteCache.tile(region, target.tile), size = 48.dp)
                        Text(tDesc, style = MaterialTheme.typography.bodySmall.copy(color = ParchmentText), modifier = Modifier.weight(1f))
                    }
                }
            }
            PixelButton("CLOSE", onClose, modifier = Modifier.fillMaxWidth())
        }
    }
}

private data class JournalEntry(
    val defId: String,
    val title: String,
    val stats: String,
    val desc: String,
    val preview: ItemInstance,
    val discovered: Boolean
)

@Composable
private fun JournalSheet(state: GameUiState, vm: GameViewModel) {
    val discovered = state.discoveredDefIds
    val activeTab = state.activeJournalTab

    fun isFound(defId: String, extra: Boolean = false): Boolean = extra || defId in discovered

    val weapons = buildList {
        GameCatalogs.MELEE_WEAPONS.forEach { t ->
            val p = GameCatalogs.fromWeaponTemplate(t, identified = true)
            val perks = buildList {
                if (t.reach > 1) add("Reach ${t.reach}")
                if (t.accMod != 1f) add("${(t.accMod * 100).toInt()}% ACC")
                if (t.delayMod != 1f) add("${t.delayMod}x SPD")
                if (t.surpriseBonus > 0f) add("+${(t.surpriseBonus * 100).toInt()}% Surprise")
                if (t.defBonus > 0) add("+${t.defBonus} DEF")
            }
            val meta = "T${t.tier} • ${t.minDmg}–${t.maxDmg} DMG • STR ${8 + t.tier * 2}" +
                if (perks.isNotEmpty()) " • ${perks.joinToString(", ")}" else ""
            add(JournalEntry(t.defId, t.name, meta, t.desc, p, isFound(t.defId)))
        }
        val staff = ItemInstance(
            id = 1L, defId = "mage_staff", name = "Mage's Staff",
            category = ItemCategory.WEAPON, tier = 1, baseMin = 1, baseMax = 6,
            artifactKind = ArtifactKind.MAGE_STAFF, identified = true,
            desc = "Arcane staff that zaps enemies with Magic Missiles."
        )
        add(JournalEntry(staff.defId, staff.name, "T1 • 1–6 DMG • STR 10 • Arcane Zap", staff.desc, staff, isFound(staff.defId)))
        val noobHead = GameCatalogs.createNoobHead()
        add(JournalEntry(noobHead.defId, noobHead.name, "T6 • ${noobHead.baseMin}–${noobHead.baseMax} DMG • STR 10 • Mythic", noobHead.desc, noobHead, isFound(noobHead.defId)))
        val silent = GameCatalogs.createSilentDagger()
        add(JournalEntry(silent.defId, silent.name, "T4 • ${silent.baseMin}–${silent.baseMax} DMG • +120% Surprise", silent.desc, silent, isFound(silent.defId)))
        val ballerBall = GameCatalogs.createBallerBalls(1)
        add(JournalEntry(ballerBall.defId, ballerBall.name, "Thrown • 90 Exact DMG", ballerBall.desc, ballerBall, isFound(ballerBall.defId)))
        ScytheCatalog.ALL_SCYTHE_IDS.forEach { scytheId ->
            val sc = ScytheCatalog.createScythe(scytheId, identified = true)
            val sourceTag = when (scytheId) {
                ScytheCatalog.ID_HARVEST -> "Doomed Starter"
                ScytheCatalog.ID_ULAST -> "Floor 16 Shop (500g)"
                ScytheCatalog.ID_VIOLET -> "DM-300 Boss Drop"
                else -> "Dungeon Loot"
            }
            val meta = "T${sc.tier} • ${sc.baseMin}–${sc.baseMax} DMG • Reach ${sc.reach} • $sourceTag"
            add(JournalEntry(sc.defId, sc.name, meta, sc.desc, sc, isFound(sc.defId)))
        }
    }

    val armors = buildList {
        GameCatalogs.ARMORS.forEach { t ->
            val p = ItemInstance(
                id = 2L, defId = t.defId, name = t.name,
                category = ItemCategory.ARMOR, tier = t.tier, identified = true, desc = t.desc
            )
            add(JournalEntry(t.defId, t.name, "T${t.tier} • 0–${t.tier * 2} DR • STR ${8 + t.tier * 2}", t.desc, p, isFound(t.defId)))
        }
        val plagueCoat = ScytheCatalog.createPlagueCoat()
        add(JournalEntry(plagueCoat.defId, plagueCoat.name, "T2 • Doomed Starter • STR 12", plagueCoat.desc, plagueCoat, isFound(plagueCoat.defId)))
        val noobShirt = GameCatalogs.createNoobShirt()
        add(JournalEntry(noobShirt.defId, noobShirt.name, "T5 • Revenge Glyph • STR 10", noobShirt.desc, noobShirt, isFound(noobShirt.defId)))
        com.example.game.data.BossGearCatalog.ALL_BOSS_ARMOR_IDS.forEach { armorId ->
            val ba = com.example.game.data.BossGearCatalog.createBossArmor(armorId, level = 1, identified = true)
            add(JournalEntry(ba.defId, ba.name, "T${ba.tier} • Boss Drop • STR ${ba.strReq()}", ba.desc, ba, isFound(ba.defId)))
        }
    }

    val potions = PotionKind.entries.map { kind ->
        val found = isFound("potion_${kind.name.lowercase()}", kind in state.identifiedPotions)
        val preview = GameCatalogs.createPotion(kind, identified = found)
        JournalEntry(
            defId = preview.defId,
            title = if (found) "Potion of ${kind.title}" else "${kind.colorName} Potion",
            stats = if (found) "${kind.colorName} Flask • Identified" else "${kind.colorName} Flask • Unidentified",
            desc = if (found) kind.desc else "Drink or identify this flask to reveal its effect.",
            preview = preview,
            discovered = found
        )
    }

    val scrolls = ScrollKind.entries.map { kind ->
        val found = isFound("scroll_${kind.name.lowercase()}", kind in state.identifiedScrolls)
        val preview = GameCatalogs.createScroll(kind, identified = found)
        JournalEntry(
            defId = preview.defId,
            title = if (found) "Scroll of ${kind.title}" else "Scroll \"${kind.rune}\"",
            stats = if (found) "Rune: ${kind.rune} • Identified" else "Rune: ${kind.rune} • Unidentified",
            desc = if (found) kind.desc else "Read or identify this scroll to learn its incantation.",
            preview = preview,
            discovered = found
        )
    }

    val seeds = SeedKind.entries.map { kind ->
        val preview = GameCatalogs.createSeed(kind)
        JournalEntry(
            defId = preview.defId,
            title = kind.title,
            stats = "Plantable Seed • Alchemy Ready",
            desc = kind.desc,
            preview = preview,
            discovered = isFound(preview.defId)
        )
    }

    val accessories = buildList {
        RingKind.entries.forEach { kind ->
            val p = ItemInstance(
                id = 3L, defId = "ring_${kind.name.lowercase()}", name = kind.title,
                category = ItemCategory.RING, tier = 2, ringKind = kind, identified = true, desc = kind.desc
            )
            add(JournalEntry(p.defId, kind.title, "Ring • Accessory Slot", kind.desc, p, isFound(p.defId)))
        }
        ArtifactKind.entries.forEach { kind ->
            val defId = when (kind) {
                ArtifactKind.CLOAK_OF_SHADOWS -> "cloak_of_shadows"
                ArtifactKind.SPIRIT_BOW -> "spirit_bow"
                ArtifactKind.HOLY_TOME -> "holy_tome"
                ArtifactKind.MAGE_STAFF -> "mage_staff"
                ArtifactKind.EYE_OF_YRAGRE -> "eye_of_yragre"
                ArtifactKind.FORBIDDEN_CTHULU -> "forbidden_cthulu"
                else -> "acc_${kind.name.lowercase()}"
            }
            val p = ItemInstance(
                id = 4L, defId = defId, name = kind.title,
                category = ItemCategory.ARTIFACT, tier = 2, artifactKind = kind, identified = true, desc = kind.desc
            )
            val chargeText = if (kind.maxCharges > 0) "Max ${kind.maxCharges} charges" else "Passive Relic"
            add(JournalEntry(defId, kind.title, "Artifact • $chargeText", kind.desc, p, isFound(defId)))
        }
    }

    val foods = FoodKind.entries.map { kind ->
        val preview = GameCatalogs.createFoodKind(kind)
        JournalEntry(
            defId = kind.defId,
            title = kind.displayName,
            stats = "Restores +${kind.hungerRestore.toInt()} Hunger • ${kind.price}g",
            desc = kind.desc,
            preview = preview,
            discovered = isFound(kind.defId)
        )
    }

    val wands = WandKind.entries.map { kind ->
        val preview = GameCatalogs.createWand(kind, level = 0, identified = true)
        JournalEntry(
            defId = preview.defId,
            title = kind.title,
            stats = "Charges: ${kind.baseCharges} (auto-recharges) • ${preview.price}g",
            desc = kind.desc,
            preview = preview,
            discovered = isFound(preview.defId)
        )
    }

    val allEntries = weapons + armors + wands + potions + scrolls + seeds + accessories + foods
    val totalFound = allEntries.count { it.discovered }
    val activeEntries = when (activeTab) {
        JournalTab.WEAPONS -> weapons
        JournalTab.ARMORS -> armors
        JournalTab.WANDS -> wands
        JournalTab.POTIONS -> potions
        JournalTab.SCROLLS -> scrolls
        JournalTab.SEEDS -> seeds
        JournalTab.ACCESSORIES -> accessories
        JournalTab.FOODS -> foods
    }
    val tabFound = activeEntries.count { it.discovered }

    PixelPanel(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 580.dp)
            .testTag("journal_sheet"),
        borderColor = TorchAmberBright
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ModalHeader("JOURNAL ($totalFound/${allEntries.size})") { vm.setModal(ActiveModal.NONE) }

            // Horizontally scrollable category tabs (minimum 48.dp touch target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                JournalTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val bg = if (selected) TorchAmberBright else DungeonObsidian
                    val fg = if (selected) DungeonVoid else ParchmentText
                    val border = if (selected) XpGold else DungeonBorder
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(4.dp))
                            .clickable { vm.setJournalTab(tab) }
                            .padding(horizontal = 10.dp)
                            .testTag("journal_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = fg,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = "${activeTab.label}: $tabFound / ${activeEntries.size} discovered",
                style = MaterialTheme.typography.labelSmall.copy(color = ShieldCyan)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(activeEntries, key = { "${activeTab.name}_${it.defId}" }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (entry.discovered) DungeonPanelElevated else DungeonObsidian)
                            .border(
                                1.dp,
                                if (entry.discovered) DungeonBorderLight else DungeonBorder,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelSpriteImage(
                            bitmap = SpriteCache.item(entry.preview),
                            size = 34.dp,
                            modifier = Modifier.alpha(if (entry.discovered) 1f else 0.45f)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (entry.discovered) ParchmentText else MutedStoneText,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (entry.discovered) "FOUND" else "UNSEEN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (entry.discovered) PositiveGreen else SubtleText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier
                                        .padding(start = 6.dp)
                                        .background(DungeonVoid, RoundedCornerShape(2.dp))
                                        .border(
                                            1.dp,
                                            if (entry.discovered) PositiveGreen.copy(alpha = 0.6f) else DungeonBorder,
                                            RoundedCornerShape(2.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = entry.stats,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (entry.discovered) XpGold else SubtleText
                                )
                            )
                            Text(
                                text = entry.desc,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (entry.discovered) ParchmentText.copy(alpha = 0.85f) else SubtleText
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            PixelButton(
                text = "CLOSE",
                onClick = { vm.setModal(ActiveModal.NONE) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "journal_close_button"
            )
        }
    }
}

@Composable
private fun AnimatedNpcPortrait(
    kind: String,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "npc_idle_$kind")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "npc_idle_phase"
    )
    val frame = com.example.ui.sprites.TraderSpriteArt.idleFrameIndex(phase, speed = 1.0f)
    val bmp = SpriteCache.npcFrame(kind, frame)
    Canvas(modifier = modifier) {
        drawImage(
            image = bmp,
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            filterQuality = FilterQuality.None
        )
    }
}
