package com.example.ui.sprites

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.data.ScytheCatalog
import com.example.game.model.HeroClass
import com.example.game.model.ItemInstance
import com.example.game.model.MobKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Multi-part articulated pixel-art renderer for all heroes, allies, monsters, and bosses.
 * Every actor is animated by independent body part (legs, arms, torso/armor, cape/twin-tails,
 * head/hat/plague mask, wings/claws/pistons, and directly held weapon/scythe with swing arc).
 */
object ArticulatedActorRenderer {

    private val INK = Color(0xFF0A0B10)

    private data class HeroPalette(
        val primary: Color,
        val secondary: Color,
        val trim: Color,
        val skin: Color,
        val hair: Color,
        val boot: Color,
        val cape: Color,
        val eye: Color = Color(0xFF101118)
    )

    private fun heroPalette(hc: HeroClass, armor: ItemInstance?): HeroPalette {
        val base = when (hc) {
            HeroClass.WARRIOR -> HeroPalette(
                primary = Color(0xFF4267A3), secondary = Color(0xFF7D4B26), trim = Color(0xFFDDE4EE),
                skin = Color(0xFFF2C29E), hair = Color(0xFFD96A29), boot = Color(0xFF2D3A4F), cape = Color(0xFF334E7A)
            )
            HeroClass.MAGE -> HeroPalette(
                primary = Color(0xFFB82520), secondary = Color(0xFF7D1614), trim = Color(0xFFFFD54F),
                skin = Color(0xFFF2C8A8), hair = Color(0xFFECEFF4), boot = Color(0xFF4A2E1B), cape = Color(0xFF7D1614)
            )
            HeroClass.ROGUE -> HeroPalette(
                primary = Color(0xFF7D8085), secondary = Color(0xFFB8005C), trim = Color(0xFFFFFFFF),
                skin = Color(0xFFF3C8A8), hair = Color(0xFFD99530), boot = Color(0xFF2D2E33), cape = Color(0xFF53565C)
            )
            HeroClass.HUNTRESS -> HeroPalette(
                primary = Color(0xFF33A398), secondary = Color(0xFF289CB8), trim = Color(0xFF8A592F),
                skin = Color(0xFFF2C9A2), hair = Color(0xFF17667A), boot = Color(0xFF5C3A1D), cape = Color(0xFF1D6666)
            )
            HeroClass.DUELIST -> HeroPalette(
                primary = Color(0xFF7A389E), secondary = Color(0xFFEAECEF), trim = Color(0xFFFFD54F),
                skin = Color(0xFF9C6447), hair = Color(0xFF2B2029), boot = Color(0xFF2F2636), cape = Color(0xFF4C1F66)
            )
            HeroClass.CLERIC -> HeroPalette(
                primary = Color(0xFFF2EFE6), secondary = Color(0xFF2D6FD1), trim = Color(0xFFFFD54F),
                skin = Color(0xFFF5CAA6), hair = Color(0xFFD9C7A3), boot = Color(0xFF5D3A21), cape = Color(0xFF2D6FD1)
            )
            HeroClass.BLOXY -> HeroPalette(
                primary = Color(0xFF2E78E6), secondary = Color(0xFF47B34C), trim = Color(0xFFFFDF38),
                skin = Color(0xFFFFDF38), hair = Color(0xFFFFDF38), boot = Color(0xFF2B7A30), cape = Color(0xFF1D54B0)
            )
            HeroClass.MIKU -> HeroPalette(
                primary = Color(0xFF273142), secondary = Color(0xFF39C5BB), trim = Color(0xFFFF4081),
                skin = Color(0xFFFCE0D2), hair = Color(0xFF39C5BB), boot = Color(0xFF171D29), cape = Color(0xFF1D8C86)
            )
            HeroClass.DOOMED -> HeroPalette(
                primary = Color(0xFF22242D), secondary = Color(0xFF474C5A), trim = Color(0xFFC9A64A),
                skin = Color(0xFF101116), hair = Color(0xFF0E0F14), boot = Color(0xFF0E0F14), cape = Color(0xFF14151C),
                eye = Color(0xFFD9F0FF)
            )
        }
        // Visually reflect equipped armor on the hero's torso!
        val armorOverride = armor?.let { armorTint(it.defId, it.tier) }
        return if (armorOverride != null) base.copy(primary = armorOverride) else base
    }

    private fun armorTint(defId: String, tier: Int): Color? = when (defId) {
        "plague_coat" -> Color(0xFF14151A)
        "cloth" -> Color(0xFF9E917E)
        "noob_shirt" -> Color(0xFF1E88E5)
        "miku_kaito_cloak" -> Color(0xFF1D4ED8)
        "miku_idol_suit" -> Color(0xFF1F2937)
        "miku_rin_coat" -> Color(0xFFFBC02D)
        "boss_ooze_carapace" -> Color(0xFF1B5E20)
        "boss_tengu_shroud" -> Color(0xFF260E14)
        "boss_scrap_exosuit" -> Color(0xFF6D4C41)
        "boss_dwarven_aegis" -> Color(0xFF0D47A1)
        "boss_abyssal_chitin" -> Color(0xFF241616)
        "boss_celestial_regalia" -> Color(0xFFE8F1FA)
        "boss_void_sovereign" -> Color(0xFF191142)
        "miku_luka_mantle" -> Color(0xFFEC407A)
        "miku_diva_plate" -> Color(0xFFAB47BC)
        "forbidden_titan_armor" -> Color(0xFFFFB300)
        "padded_vest" -> Color(0xFF796852)
        "leather" -> Color(0xFF8C5A34)
        "studded_leather" -> Color(0xFF6D4C38)
        "ranger_coat" -> Color(0xFF2E5C34)
        "mail" -> Color(0xFF8D99AE)
        "chain_hauberk" -> Color(0xFF78869B)
        "brigandine" -> Color(0xFF8C2A2E)
        "scale" -> Color(0xFFB08446)
        "lamellar" -> Color(0xFF5D6B7D)
        "obsidian_mail" -> Color(0xFF2C2638)
        "plate" -> Color(0xFFCBD5E1)
        "paladin_plate" -> Color(0xFFE8EAF6)
        "dragonscale" -> Color(0xFF2E7D5E)
        "dread_plate" -> Color(0xFF4A1C2B)
        "void_mantle" -> Color(0xFF2E1A47)
        else -> null
    }

    fun DrawScope.drawHero(
        heroClass: HeroClass,
        topLeftX: Float,
        topLeftY: Float,
        tilePx: Float,
        facingLeft: Boolean,
        walkPhase: Float,
        walkAmt: Float,
        animPhase: Float,
        lungeAge: Float,
        weapon: ItemInstance?,
        armor: ItemInstance?
    ) {
        val pal = heroPalette(heroClass, armor)
        val stride = sin(walkPhase) * walkAmt
        val bounce = abs(sin(walkPhase)) * walkAmt * tilePx * 0.08f
        val breath = sin(animPhase * 2.4f) * (1f - walkAmt * 0.7f) * tilePx * 0.025f
        val swingT = if (lungeAge > 0.01f) (1f - lungeAge).coerceIn(0f, 1f) else 0f
        val isAttacking = lungeAge > 0.01f
        val attackRot = if (isAttacking) {
            // Sweeping overhead windup -> brutal forward slash!
            -115f + (swingT * 185f)
        } else 0f

        val cx = topLeftX + tilePx * 0.5f
        val cy = topLeftY + tilePx * 0.5f
        val u = tilePx / 16f // 1 pixel-art unit in screen pixels

        scale(scaleX = if (facingLeft) -1f else 1f, scaleY = 1f, pivot = Offset(cx, cy)) {
            translate(left = topLeftX, top = topLeftY - bounce) {
                // 1. Trailing cape / coat tail / Miku back twin-tail (matches equipped armor!)
                val capeSway = (sin(animPhase * 3f) * 0.9f + stride * 1.8f) * u
                val armorDefId = armor?.defId
                val armorWearsCape = armorDefId in setOf(
                    "plague_coat", "ranger_coat", "void_mantle", "miku_kaito_cloak",
                    "miku_rin_coat", "miku_luka_mantle", "dread_plate", "paladin_plate", "forbidden_titan_armor",
                    "boss_tengu_shroud", "boss_dwarven_aegis", "boss_celestial_regalia", "boss_void_sovereign"
                )
                if (armorWearsCape || heroClass == HeroClass.DOOMED || heroClass == HeroClass.ROGUE || heroClass == HeroClass.WARRIOR || heroClass == HeroClass.MAGE || heroClass == HeroClass.MIKU) {
                    val capeColor = if (armorWearsCape && armorDefId != null) {
                        armorPauldronColor(armorDefId) ?: pal.cape
                    } else pal.cape
                    val capePath = Path().apply {
                        moveTo(5f * u, 6f * u + breath)
                        lineTo(3.2f * u - capeSway * 0.6f, 13.5f * u + breath * 0.5f)
                        lineTo(9.5f * u - capeSway * 0.25f, 13.2f * u + breath * 0.5f)
                        lineTo(10.5f * u, 6f * u + breath)
                        close()
                    }
                    drawPath(capePath, capeColor)
                    drawPath(capePath, INK, style = Stroke(width = 0.65f * u))
                }
                if (heroClass == HeroClass.MIKU) {
                    // Flowing aqua twin-tails swaying with stride!
                    rotate(degrees = -12f - stride * 14f - sin(animPhase * 2.5f) * 5f, pivot = Offset(4.8f * u, 3.6f * u + breath)) {
                        drawPart(2.2f * u, 3.2f * u + breath, 2.3f * u, 8.8f * u, pal.hair)
                    }
                    rotate(degrees = 12f + stride * 14f + sin(animPhase * 2.5f) * 5f, pivot = Offset(11.2f * u, 3.6f * u + breath)) {
                        drawPart(11.4f * u, 3.2f * u + breath, 2.3f * u, 8.8f * u, pal.hair)
                    }
                }

                // 2. Back leg (swings opposite to front leg)
                rotate(degrees = -stride * 28f, pivot = Offset(6.5f * u, 10.6f * u)) {
                    drawPart(5.3f * u, 10.4f * u, 2.4f * u, 3.6f * u, pal.boot)
                }

                // 3. Back arm + matching armor sleeve/pauldron
                val backPauldron = armorDefId?.let { armorPauldronColor(it) }
                rotate(degrees = stride * 26f - (if (isAttacking) 20f else 0f), pivot = Offset(5.2f * u, 7.2f * u + breath)) {
                    val backSleeve = when {
                        heroClass == HeroClass.BLOXY -> pal.skin
                        backPauldron != null -> backPauldron
                        else -> pal.secondary
                    }
                    drawPart(3.8f * u, 6.8f * u + breath, 2.2f * u, 4.2f * u, backSleeve)
                    if (backPauldron != null) {
                        drawPart(3.3f * u, 6.2f * u + breath, 3.0f * u, 1.8f * u, backPauldron)
                    }
                }

                // 4. Front leg
                rotate(degrees = stride * 28f, pivot = Offset(9.5f * u, 10.6f * u)) {
                    drawPart(8.3f * u, 10.4f * u, 2.4f * u, 3.6f * u, pal.boot)
                }

                // 5. Torso / Distinct Equipped Armor Appearance!
                val torsoY = 6.2f * u + breath
                val torsoW = if (heroClass == HeroClass.BLOXY) 6.6f * u else 5.8f * u
                val torsoX = 8f * u - torsoW / 2f
                val armorDef = armor?.defId
                if (armorDef != null) {
                    drawEquippedArmorVisual(armorDef, torsoX, torsoY, torsoW, 5.0f * u, u, pal)
                } else {
                    drawPart(torsoX, torsoY, torsoW, 5.0f * u, pal.primary)
                    when (heroClass) {
                        HeroClass.DOOMED -> {
                            drawRect(color = pal.secondary, topLeft = Offset(torsoX + 0.8f * u, torsoY + 0.4f * u), size = Size(1.3f * u, 4.1f * u))
                            drawRect(color = pal.trim, topLeft = Offset(torsoX + 0.3f * u, torsoY + 3.0f * u), size = Size(torsoW - 0.6f * u, 0.8f * u))
                            drawRect(color = Color(0xFFFFD54F), topLeft = Offset(7.4f * u, torsoY + 2.9f * u), size = Size(1.2f * u, 1.0f * u))
                        }
                        HeroClass.MIKU -> {
                            drawRect(color = Color(0xFFE0F7FA), topLeft = Offset(torsoX + 1f * u, torsoY + 0.3f * u), size = Size(torsoW - 2f * u, 1.9f * u))
                            drawRect(color = pal.hair, topLeft = Offset(7.5f * u, torsoY + 1.0f * u), size = Size(1.1f * u, 2.8f * u))
                            drawRect(color = pal.trim, topLeft = Offset(torsoX + 0.3f * u, torsoY + 3.6f * u), size = Size(torsoW - 0.6f * u, 0.7f * u))
                        }
                        else -> {
                            drawRect(color = pal.trim, topLeft = Offset(torsoX + 0.4f * u, torsoY + 3.1f * u), size = Size(torsoW - 0.8f * u, 0.8f * u))
                            drawRect(color = pal.secondary, topLeft = Offset(torsoX + 0.5f * u, torsoY + 0.4f * u), size = Size(torsoW - 1.0f * u, 0.9f * u))
                        }
                    }
                }

                // 6. Head + Iconic Headgear (subtle counter-bob!)
                val headY = 1.6f * u + breath * 1.3f
                when (heroClass) {
                    HeroClass.DOOMED -> {
                        drawPart(5.1f * u, headY + 1.2f * u, 5.4f * u, 4.1f * u, Color(0xFF101116))
                        val beak = Path().apply {
                            moveTo(9.8f * u, headY + 2.4f * u)
                            lineTo(14.0f * u, headY + 3.6f * u)
                            lineTo(12.8f * u, headY + 5.0f * u)
                            lineTo(9.5f * u, headY + 4.4f * u)
                            close()
                        }
                        drawPath(beak, Color(0xFF1C1E26))
                        drawPath(beak, INK, style = Stroke(width = 0.6f * u))
                        drawCircle(Color(0xFF454B59), radius = 1.15f * u, center = Offset(8.8f * u, headY + 2.7f * u))
                        drawCircle(pal.eye, radius = 0.72f * u, center = Offset(8.9f * u, headY + 2.65f * u))
                        drawPart(3.0f * u, headY + 0.9f * u, 10.2f * u, 1.3f * u, Color(0xFF0E0F14))
                        drawPart(4.9f * u, headY - 1.3f * u, 6.2f * u, 2.5f * u, Color(0xFF171821))
                        drawRect(color = pal.trim, topLeft = Offset(5.2f * u, headY + 0.3f * u), size = Size(5.6f * u, 0.55f * u))
                    }
                    HeroClass.BLOXY -> {
                        drawPart(4.8f * u, headY, 6.4f * u, 4.9f * u, pal.skin)
                        drawCircle(INK, 0.55f * u, Offset(7.2f * u, headY + 2.0f * u))
                        drawCircle(INK, 0.55f * u, Offset(9.8f * u, headY + 2.0f * u))
                        drawRect(INK, Offset(6.9f * u, headY + 3.4f * u), Size(3.0f * u, 0.6f * u))
                    }
                    HeroClass.MIKU -> {
                        drawPart(5.0f * u, headY + 0.3f * u, 6.0f * u, 4.5f * u, pal.skin)
                        drawPart(4.8f * u, headY - 0.1f * u, 6.4f * u, 2.0f * u, pal.hair)
                        drawRect(pal.hair, Offset(7.1f * u, headY + 2.4f * u), Size(1.0f * u, 1.2f * u))
                        drawRect(pal.hair, Offset(9.3f * u, headY + 2.4f * u), Size(1.0f * u, 1.2f * u))
                        drawPart(4.4f * u, headY + 1.1f * u, 1.6f * u, 2.6f * u, Color(0xFF1F2430))
                        drawCircle(pal.trim, 0.45f * u, Offset(5.2f * u, headY + 2.4f * u))
                    }
                    HeroClass.WARRIOR -> {
                        // Ginger hair + thick full beard + blocky 1x2 dark eyes
                        drawPart(4.5f * u, headY, 7.0f * u, 5.4f * u, pal.skin, radius = 0.6f * u)
                        drawPart(4.2f * u, headY - 0.5f * u, 7.6f * u, 2.2f * u, pal.hair, radius = 0.6f * u)
                        drawRect(pal.hair, Offset(4.3f * u, headY + 1.0f * u), Size(1.1f * u, 2.2f * u))
                        drawRect(Color(0xFFC85D22), Offset(4.8f * u, headY + 3.4f * u), Size(6.4f * u, 2.1f * u))
                        drawRect(INK, Offset(6.9f * u, headY + 2.0f * u), Size(0.85f * u, 1.3f * u))
                        drawRect(INK, Offset(9.5f * u, headY + 2.0f * u), Size(0.85f * u, 1.3f * u))
                    }
                    HeroClass.MAGE -> {
                        // Swept silver-white scholar hair + warm face + tall 1x2 eyes
                        drawPart(4.6f * u, headY + 0.1f * u, 6.8f * u, 5.2f * u, pal.skin, radius = 0.6f * u)
                        drawPart(4.2f * u, headY - 0.6f * u, 7.6f * u, 2.5f * u, pal.hair, radius = 0.7f * u)
                        drawRect(Color(0xFFC4CCD6), Offset(4.3f * u, headY + 1.0f * u), Size(1.2f * u, 1.8f * u))
                        drawRect(INK, Offset(6.9f * u, headY + 2.3f * u), Size(0.85f * u, 1.3f * u))
                        drawRect(INK, Offset(9.5f * u, headY + 2.3f * u), Size(0.85f * u, 1.3f * u))
                    }
                    HeroClass.ROGUE -> {
                        // Iconic Shattered PD Rogue: golden cropped hair + bright magenta face mask!
                        drawPart(4.5f * u, headY, 7.0f * u, 5.4f * u, pal.skin, radius = 0.6f * u)
                        // Tiny left ear pixel
                        drawRect(Color(0xFFCF9770), Offset(3.9f * u, headY + 2.3f * u), Size(0.9f * u, 1.2f * u))
                        // Golden-brown hair top & sideburn
                        drawPart(4.3f * u, headY - 0.6f * u, 7.4f * u, 2.2f * u, pal.hair, radius = 0.6f * u)
                        drawRect(Color(0xFF9C661A), Offset(4.3f * u, headY + 0.9f * u), Size(1.0f * u, 1.6f * u))
                        // Crisp 1x2 dark eyes
                        drawRect(INK, Offset(6.8f * u, headY + 2.0f * u), Size(0.9f * u, 1.35f * u))
                        drawRect(INK, Offset(9.6f * u, headY + 2.0f * u), Size(0.9f * u, 1.35f * u))
                        // Signature bright magenta scarf mask over nose & chin
                        drawPart(4.5f * u, headY + 3.2f * u, 7.0f * u, 2.4f * u, pal.secondary, radius = 0.5f * u)
                        drawRect(Color(0xFF7D003E), Offset(4.6f * u, headY + 4.9f * u), Size(6.8f * u, 0.7f * u))
                    }
                    HeroClass.HUNTRESS -> {
                        // Aqua-teal headscarf hood + warm blocky face
                        drawPart(4.6f * u, headY + 0.1f * u, 6.8f * u, 5.2f * u, pal.skin, radius = 0.6f * u)
                        drawPart(4.1f * u, headY - 0.6f * u, 7.8f * u, 2.6f * u, pal.secondary, radius = 0.7f * u)
                        drawRect(Color(0xFF17667A), Offset(4.2f * u, headY + 1.0f * u), Size(1.1f * u, 2.4f * u))
                        drawRect(INK, Offset(6.9f * u, headY + 2.3f * u), Size(0.85f * u, 1.3f * u))
                        drawRect(INK, Offset(9.5f * u, headY + 2.3f * u), Size(0.85f * u, 1.3f * u))
                    }
                    HeroClass.DUELIST -> {
                        // Warm brown skin + flowing dark plum-black hair + tall 1x2 eyes
                        drawPart(4.5f * u, headY + 0.1f * u, 7.0f * u, 5.2f * u, pal.skin, radius = 0.6f * u)
                        drawPart(4.1f * u, headY - 0.5f * u, 7.8f * u, 2.3f * u, pal.hair, radius = 0.7f * u)
                        drawRect(pal.hair, Offset(4.1f * u, headY + 1.2f * u), Size(1.3f * u, 3.8f * u))
                        drawRect(INK, Offset(6.9f * u, headY + 2.2f * u), Size(0.85f * u, 1.3f * u))
                        drawRect(INK, Offset(9.5f * u, headY + 2.2f * u), Size(0.85f * u, 1.3f * u))
                    }
                    HeroClass.CLERIC -> {
                        // Golden halo hood crown + ivory face rim
                        drawPart(4.6f * u, headY + 0.1f * u, 6.8f * u, 5.2f * u, pal.skin, radius = 0.6f * u)
                        drawPart(4.2f * u, headY - 0.6f * u, 7.6f * u, 2.3f * u, pal.trim, radius = 0.7f * u)
                        drawRect(pal.primary, Offset(4.6f * u, headY + 0.7f * u), Size(6.8f * u, 0.9f * u))
                        drawRect(INK, Offset(6.9f * u, headY + 2.3f * u), Size(0.85f * u, 1.3f * u))
                        drawRect(INK, Offset(9.5f * u, headY + 2.3f * u), Size(0.85f * u, 1.3f * u))
                    }
                }

                // 7. Front arm + Pauldron matching equipped armor + Weapon/Scythe gripped firmly IN the hand!
                val shoulder = Offset(9.8f * u, 7.2f * u + breath)
                val armAngle = if (isAttacking) attackRot else (-stride * 20f + sin(animPhase * 2.2f) * 2.5f)
                val pauldronColor = armorDef?.let { armorPauldronColor(it) }
                rotate(degrees = armAngle, pivot = shoulder) {
                    val sleeveColor = when {
                        heroClass == HeroClass.BLOXY -> pal.skin
                        pauldronColor != null -> pauldronColor
                        else -> pal.secondary
                    }
                    drawPart(9.0f * u, 6.8f * u + breath, 2.3f * u, 4.1f * u, sleeveColor)
                    // Shoulder pauldron cap for armor visibility
                    if (pauldronColor != null) {
                        drawPart(8.5f * u, 6.2f * u + breath, 3.2f * u, 1.9f * u, pauldronColor)
                        armorTrimAccent(armorDef)?.let { acc ->
                            drawRect(acc, Offset(8.8f * u, 7.5f * u + breath), Size(2.6f * u, 0.55f * u))
                        }
                    }

                    val handX = 10.2f * u
                    val handY = 10.4f * u + breath

                    // Draw actual equipped weapon / scythe anchored EXACTLY on its handle inside the fist!
                    if (weapon != null) {
                        val weaponBmp = SpriteCache.item(weapon)
                        val isScythe = ScytheCatalog.isScythe(weapon.defId)
                        val isGloves = weapon.defId == "gloves"
                        val wSize = when {
                            isScythe -> (tilePx * 1.18f).toInt()
                            isGloves -> (tilePx * 0.44f).toInt()
                            else -> (tilePx * 0.78f).toInt()
                        }
                        // Scythe shaft grip is (10,14) in 24x24 -> (0.42, 0.58). Sword/axe/spear grip is (6,17) -> (0.25, 0.71).
                        val anchorX = when {
                            isScythe -> 0.42f
                            isGloves -> 0.50f
                            else -> 0.25f
                        }
                        val anchorY = when {
                            isScythe -> 0.58f
                            isGloves -> 0.50f
                            else -> 0.71f
                        }
                        // Keep scythe upright in the exact reference direction (never upside down!)
                        val wTilt = when {
                            isScythe -> 4f
                            isGloves -> 0f
                            else -> -6f
                        }
                        rotate(degrees = wTilt, pivot = Offset(handX, handY)) {
                            drawImage(
                                image = weaponBmp,
                                dstOffset = IntOffset(
                                    (handX - wSize * anchorX).toInt(),
                                    (handY - wSize * anchorY).toInt()
                                ),
                                dstSize = IntSize(wSize, wSize),
                                filterQuality = FilterQuality.None
                            )
                        }
                    }

                    // Drawn closed fist/gauntlet overlapping the weapon handle so the character clearly HOLDS it!
                    val fistCol = if (armorDef != null && (armorDef.contains("plate") || armorDef == "forbidden_titan_armor")) {
                        pauldronColor ?: pal.skin
                    } else if (heroClass == HeroClass.DOOMED) {
                        Color(0xFF1A1C24)
                    } else pal.skin
                    drawPart(handX - 1.1f * u, handY - 1.0f * u, 2.2f * u, 2.0f * u, fistCol, radius = 0.7f * u)
                }
            }
        }
    }

    private fun armorPauldronColor(defId: String): Color? = when (defId) {
        "plague_coat" -> Color(0xFF1A1B22)
        "cloth" -> Color(0xFF9E917E)
        "padded_vest" -> Color(0xFFA69276)
        "leather" -> Color(0xFF9C6638)
        "studded_leather" -> Color(0xFF7D5438)
        "ranger_coat" -> Color(0xFF2E6B38)
        "mail" -> Color(0xFF9AA5B8)
        "chain_hauberk" -> Color(0xFF7A8BA3)
        "brigandine" -> Color(0xFF9E2828)
        "scale" -> Color(0xFFD4A24B)
        "lamellar" -> Color(0xFF607D8B)
        "obsidian_mail" -> Color(0xFF3E2F54)
        "plate" -> Color(0xFFD6E0EE)
        "paladin_plate" -> Color(0xFFFFFFFF)
        "dragonscale" -> Color(0xFF2E7D32)
        "dread_plate" -> Color(0xFF7A1836)
        "void_mantle" -> Color(0xFF4A148C)
        "noob_shirt" -> Color(0xFFFFEA00)
        "forbidden_titan_armor" -> Color(0xFFFFC107)
        "miku_kaito_cloak" -> Color(0xFF1565C0)
        "miku_idol_suit" -> Color(0xFF263238)
        "miku_rin_coat" -> Color(0xFFFBC02D)
        "miku_luka_mantle" -> Color(0xFFEC407A)
        "miku_diva_plate" -> Color(0xFF9C27B0)
        "boss_ooze_carapace" -> Color(0xFF2E7D32)
        "boss_tengu_shroud" -> Color(0xFFD50000)
        "boss_scrap_exosuit" -> Color(0xFFD49254)
        "boss_dwarven_aegis" -> Color(0xFF1E88E5)
        "boss_abyssal_chitin" -> Color(0xFFBF360C)
        "boss_celestial_regalia" -> Color(0xFFFFFFFF)
        "boss_void_sovereign" -> Color(0xFF7C4DFF)
        else -> null
    }

    private fun armorTrimAccent(defId: String?): Color? = when (defId) {
        "plague_coat", "plate", "miku_rin_coat", "miku_luka_mantle", "chain_hauberk", "boss_dwarven_aegis", "boss_celestial_regalia", "boss_tengu_shroud" -> Color(0xFFFFD54F)
        "paladin_plate", "dragonscale", "miku_diva_plate" -> Color(0xFFFFEA00)
        "obsidian_mail", "lamellar", "boss_abyssal_chitin", "boss_scrap_exosuit" -> Color(0xFFFF6D00)
        "dread_plate", "forbidden_titan_armor" -> Color(0xFFFF1744)
        "void_mantle", "miku_idol_suit", "boss_void_sovereign" -> Color(0xFF00E5FF)
        "boss_ooze_carapace" -> Color(0xFF76FF03)
        "miku_kaito_cloak" -> Color(0xFFECEFF1)
        "studded_leather", "brigandine" -> Color(0xFFCFD8DC)
        else -> null
    }

    /** Renders a unique chest/coat/plate/chain/scale pattern for EVERY armor in the game. */
    private fun DrawScope.drawEquippedArmorVisual(
        defId: String,
        tx: Float,
        ty: Float,
        tw: Float,
        th: Float,
        u: Float,
        pal: HeroPalette
    ) {
        val base = armorTint(defId, 1) ?: pal.primary
        val accent = armorTrimAccent(defId) ?: pal.trim
        drawPart(tx, ty, tw, th, base)
        when (defId) {
            "plague_coat" -> {
                // Double-breasted 1900s trench coat + lapels + brass buckle + buttons + flared skirt
                drawPart(tx - 0.5f * u, ty + 3.6f * u, tw + 1.0f * u, 2.2f * u, Color(0xFF101116))
                drawRect(Color(0xFF2B2E38), Offset(tx + 0.6f * u, ty + 0.3f * u), Size(1.3f * u, 1.8f * u))
                drawRect(Color(0xFF2B2E38), Offset(tx + tw - 1.9f * u, ty + 0.3f * u), Size(1.3f * u, 1.8f * u))
                drawRect(Color(0xFF454B59), Offset(tx + 0.2f * u, ty + 3.1f * u), Size(tw - 0.4f * u, 0.7f * u))
                drawRect(Color(0xFFFFD54F), Offset(tx + tw * 0.42f, ty + 2.9f * u), Size(1.0f * u, 1.0f * u))
                drawCircle(Color(0xFFCFD8DC), 0.28f * u, Offset(tx + tw * 0.36f, ty + 1.8f * u))
                drawCircle(Color(0xFFCFD8DC), 0.28f * u, Offset(tx + tw * 0.64f, ty + 1.8f * u))
            }
            "cloth" -> {
                // Simple woven linen tunic with rope sash
                drawRect(Color(0xFFD6CBB8), Offset(tx + 1.1f * u, ty + 0.3f * u), Size(tw - 2.2f * u, 1.2f * u))
                drawRect(Color(0xFF6D4C41), Offset(tx + 0.3f * u, ty + 3.2f * u), Size(tw - 0.6f * u, 0.7f * u))
            }
            "padded_vest" -> {
                // Diamond-quilted stitching + brown straps
                drawLine(Color(0xFF4A3728), Offset(tx + 0.6f * u, ty + 0.6f * u), Offset(tx + tw - 0.6f * u, ty + 3.8f * u), strokeWidth = 0.55f * u)
                drawLine(Color(0xFF4A3728), Offset(tx + tw - 0.6f * u, ty + 0.6f * u), Offset(tx + 0.6f * u, ty + 3.8f * u), strokeWidth = 0.55f * u)
                drawRect(Color(0xFF5D4037), Offset(tx + 0.3f * u, ty + 3.4f * u), Size(tw - 0.6f * u, 0.65f * u))
            }
            "leather" -> {
                // Diagonal baldric strap + brass belt buckle
                drawLine(Color(0xFFFFD04F), Offset(tx + 0.5f * u, ty + 0.4f * u), Offset(tx + tw - 0.5f * u, ty + 3.4f * u), strokeWidth = 0.7f * u)
                drawRect(Color(0xFF4E342E), Offset(tx + 0.3f * u, ty + 3.2f * u), Size(tw - 0.6f * u, 0.75f * u))
                drawRect(Color(0xFFFFD04F), Offset(tx + tw * 0.42f, ty + 3.1f * u), Size(0.9f * u, 0.9f * u))
            }
            "studded_leather", "brigandine" -> {
                // Distinct rows of gleaming iron studs / rivets
                listOf(1.2f, 2.5f).forEach { ry ->
                    listOf(0.24f, 0.50f, 0.76f).forEach { rx ->
                        drawCircle(Color(0xFFE0E8F2), 0.34f * u, Offset(tx + tw * rx, ty + ry * u))
                    }
                }
                drawRect(Color(0xFF3E2723), Offset(tx + 0.3f * u, ty + 3.4f * u), Size(tw - 0.6f * u, 0.7f * u))
            }
            "ranger_coat" -> {
                // Leaf-green flared mantle + hood scarf + bronze clasp
                drawPart(tx - 0.4f * u, ty + 3.5f * u, tw + 0.8f * u, 2.0f * u, Color(0xFF234A28))
                drawRect(Color(0xFF5D4037), Offset(tx + 0.3f * u, ty + 0.2f * u), Size(tw - 0.6f * u, 1.1f * u))
                drawCircle(Color(0xFFFFB74D), 0.45f * u, Offset(tx + tw * 0.5f, ty + 0.8f * u))
            }
            "mail", "chain_hauberk", "obsidian_mail" -> {
                // Visible interlocking chainmail ring dots + belt
                val ringHi = if (defId == "obsidian_mail") Color(0xFF9C7EC4) else Color(0xFFD5DFED)
                for (r in 0..2) for (c in 0..3) {
                    val ox = if (r % 2 == 0) 0.8f else 1.3f
                    drawCircle(ringHi, 0.26f * u, Offset(tx + (ox + c * 1.2f) * u, ty + (1.0f + r * 1.0f) * u))
                }
                drawRect(accent, Offset(tx + 0.3f * u, ty + 3.4f * u), Size(tw - 0.6f * u, 0.7f * u))
            }
            "scale", "lamellar", "dragonscale" -> {
                // Overlapping horizontal scale plates
                val scaleHi = when (defId) {
                    "dragonscale" -> Color(0xFF76FF03)
                    "lamellar" -> Color(0xFFB0BEC5)
                    else -> Color(0xFFFFE082)
                }
                listOf(1.1f, 2.2f, 3.3f).forEach { ry ->
                    drawLine(INK, Offset(tx + 0.3f * u, ty + ry * u), Offset(tx + tw - 0.3f * u, ty + ry * u), strokeWidth = 0.45f * u)
                    drawLine(scaleHi, Offset(tx + 0.5f * u, ty + (ry - 0.4f) * u), Offset(tx + tw - 0.5f * u, ty + (ry - 0.4f) * u), strokeWidth = 0.38f * u)
                }
                if (defId == "dragonscale") {
                    drawCircle(Color(0xFFFFEA00), 0.55f * u, Offset(tx + tw * 0.5f, ty + 1.8f * u))
                }
            }
            "plate", "paladin_plate", "dread_plate", "miku_diva_plate", "forbidden_titan_armor" -> {
                // Beveled heavy breastplate with bold chest emblem & glowing core gem!
                drawRect(Color.White.copy(alpha = 0.35f), Offset(tx + 0.5f * u, ty + 0.4f * u), Size(tw - 1.0f * u, 0.9f * u))
                drawRect(accent, Offset(tx + tw * 0.43f, ty + 0.7f * u), Size(0.8f * u, 3.6f * u))
                drawRect(accent, Offset(tx + 0.5f * u, ty + 1.7f * u), Size(tw - 1.0f * u, 0.75f * u))
                val gemColor = when (defId) {
                    "dread_plate" -> Color(0xFFFF1744)
                    "miku_diva_plate" -> Color(0xFF00E5FF)
                    "forbidden_titan_armor" -> Color(0xFFFF1744)
                    "paladin_plate" -> Color(0xFFFFEA00)
                    else -> Color(0xFF80D8FF)
                }
                drawCircle(gemColor, 0.58f * u, Offset(tx + tw * 0.5f, ty + 2.0f * u))
            }
            "void_mantle" -> {
                // Cosmic long mantle with glowing cyan rune border
                drawPart(tx - 0.45f * u, ty + 3.4f * u, tw + 0.9f * u, 2.2f * u, Color(0xFF1A0B2E))
                drawRect(Color(0xFF00E5FF), Offset(tx + 0.4f * u, ty + 0.4f * u), Size(tw - 0.8f * u, 0.55f * u))
                drawRect(Color(0xFF00E5FF), Offset(tx + tw * 0.45f, ty + 0.8f * u), Size(0.55f * u, 4.2f * u))
            }
            "noob_shirt" -> {
                // Iconic blue Roblox Noob shirt + yellow collar + green belt base
                drawRect(Color(0xFFFFEA00), Offset(tx + 1.5f * u, ty + 0.2f * u), Size(tw - 3.0f * u, 1.0f * u))
                drawRect(Color(0xFF43A047), Offset(tx + 0.2f * u, ty + 3.7f * u), Size(tw - 0.4f * u, 1.1f * u))
            }
            "miku_kaito_cloak" -> {
                // Long cobalt Kaito cloak + crisp white scarf wrap + glowing cyan edge!
                drawPart(tx - 0.45f * u, ty + 3.4f * u, tw + 0.9f * u, 2.3f * u, Color(0xFF0D47A1))
                drawRect(Color(0xFFECEFF1), Offset(tx + 0.2f * u, ty + 0.2f * u), Size(tw - 0.4f * u, 1.3f * u))
                drawRect(Color(0xFF00E5FF), Offset(tx + tw * 0.46f, ty + 1.4f * u), Size(0.6f * u, 3.6f * u))
            }
            "miku_idol_suit" -> {
                // Charcoal idol vest + white collar + glowing aqua tie + pink hem
                drawRect(Color(0xFFE0F7FA), Offset(tx + 0.9f * u, ty + 0.3f * u), Size(tw - 1.8f * u, 1.6f * u))
                drawRect(Color(0xFF00E5FF), Offset(tx + tw * 0.44f, ty + 0.9f * u), Size(0.8f * u, 2.8f * u))
                drawRect(Color(0xFFFF4081), Offset(tx + 0.3f * u, ty + 3.7f * u), Size(tw - 0.6f * u, 0.7f * u))
            }
            "miku_rin_coat" -> {
                // Yellow idol coat + white sailor collar + dark bow
                drawRect(Color(0xFFFFFFFF), Offset(tx + 0.4f * u, ty + 0.2f * u), Size(tw - 0.8f * u, 1.3f * u))
                drawRect(Color(0xFF263238), Offset(tx + tw * 0.36f, ty + 1.1f * u), Size(1.6f * u, 0.85f * u))
                drawRect(Color(0xFF263238), Offset(tx + 0.3f * u, ty + 3.7f * u), Size(tw - 0.6f * u, 0.7f * u))
            }
            "miku_luka_mantle" -> {
                // Rose-pink asymmetric mantle + gold diagonal sash + gold clasp
                drawLine(Color(0xFFFFD54F), Offset(tx + 0.4f * u, ty + 0.6f * u), Offset(tx + tw - 0.4f * u, ty + 3.9f * u), strokeWidth = 0.75f * u)
                drawCircle(Color(0xFFFFEA00), 0.55f * u, Offset(tx + 1.4f * u, ty + 1.0f * u))
            }
        }
    }

    fun DrawScope.drawMob(
        kind: MobKind,
        topLeftX: Float,
        topLeftY: Float,
        tilePx: Float,
        facingLeft: Boolean,
        walkPhase: Float,
        walkAmt: Float,
        animPhase: Float,
        lungeAge: Float,
        hitFlash: Float,
        id: Long
    ) {
        val phaseOff = (id % 19L) * 0.55f
        val stride = sin(walkPhase) * walkAmt
        val bounce = abs(sin(walkPhase)) * walkAmt * tilePx * 0.08f
        val breath = sin(animPhase * 2.4f + phaseOff) * (1f - walkAmt * 0.6f) * tilePx * 0.03f
        val atk = if (lungeAge > 0.01f) sin(lungeAge * PI).toFloat() else 0f
        val scaleF = if (kind == MobKind.BIG_BALLER || kind == MobKind.BIG_NOOB || kind == MobKind.BALLER_NOOB_FUSION) 1.32f
            else if (kind.isBoss || kind == MobKind.CTHULU) 1.15f else 1f
        val cx = topLeftX + tilePx * 0.5f
        val cy = topLeftY + tilePx * 0.5f
        val u = (tilePx * scaleF) / 16f
        val ox = cx - (8f * u)
        val oy = cy - (8f * u) - bounce

        // Fallback silhouette tint per mob archetype
        val colors = mobColors(kind)
        val bodyCol = if (hitFlash > 0.25f) Color.White else colors.first
        val accCol = if (hitFlash > 0.25f) Color.White else colors.second
        val eyeCol = colors.third

        scale(scaleX = if (facingLeft) -1f else 1f, scaleY = 1f, pivot = Offset(cx, cy)) {
            translate(left = ox, top = oy) {
                when {
                    // --- SLIME / GOO (squash & stretch + bubbling eyes) ---
                    kind == MobKind.SLIME || kind == MobKind.GOO -> {
                        val squash = 1f + sin(animPhase * 4f + phaseOff) * 0.09f + walkAmt * abs(stride) * 0.14f
                        val w = 11.4f * u * squash
                        val h = (8.8f * u) / squash
                        val sx = 8f * u - w / 2f
                        val sy = 14f * u - h
                        drawPart(sx, sy, w, h, bodyCol, radius = 3f * u)
                        drawCircle(accCol, 1.4f * u, Offset(sx + w * 0.3f, sy + h * 0.25f))
                        drawCircle(eyeCol, 0.9f * u, Offset(sx + w * 0.36f, sy + h * 0.45f))
                        drawCircle(eyeCol, 0.9f * u, Offset(sx + w * 0.72f, sy + h * 0.45f))
                    }
                    // --- WINGED / FLYING (articulated flapping wings + bobbing core) ---
                    kind.flying -> {
                        val flap = sin(animPhase * 12f + phaseOff) * 34f
                        val hover = sin(animPhase * 3.5f + phaseOff) * 1.1f * u
                        // Left & Right flapping wings
                        rotate(degrees = -22f + flap, pivot = Offset(5.2f * u, 7.2f * u + hover)) {
                            drawPart(0.8f * u, 4.4f * u + hover, 4.6f * u, 3.6f * u, accCol)
                        }
                        rotate(degrees = 22f - flap, pivot = Offset(10.8f * u, 7.2f * u + hover)) {
                            drawPart(10.6f * u, 4.4f * u + hover, 4.6f * u, 3.6f * u, accCol)
                        }
                        // Floating central core/body
                        drawPart(4.6f * u, 4.6f * u + hover, 6.8f * u, 6.2f * u, bodyCol, radius = 2.4f * u)
                        drawCircle(eyeCol, 1.45f * u, Offset(8.4f * u, 7.6f * u + hover))
                        drawCircle(INK, 0.65f * u, Offset(8.7f * u, 7.6f * u + hover))
                    }
                    // --- CRAB / SPIDER / SCORPIO (scuttling 6 legs + snapping claws) ---
                    kind == MobKind.CRAB || kind == MobKind.SPINNER || kind == MobKind.SCORPIO -> {
                        val legOsc = sin(animPhase * 8f + walkPhase) * 20f * (0.4f + walkAmt * 0.6f)
                        for (i in 0..2) {
                            val lx = (3.4f + i * 2.8f) * u
                            val dir = if (i % 2 == 0) 1f else -1f
                            rotate(degrees = dir * legOsc, pivot = Offset(lx, 10.5f * u)) {
                                drawPart(lx - 0.7f * u, 10.2f * u, 1.4f * u, 3.6f * u, accCol)
                            }
                        }
                        // Armored shell body
                        drawPart(3.2f * u, 5.2f * u + breath, 9.6f * u, 5.8f * u, bodyCol, radius = 2f * u)
                        // Snapping pincers/claws thrusting forward on attack!
                        rotate(degrees = -18f - atk * 45f, pivot = Offset(11.4f * u, 6.8f * u)) {
                            drawPart(11.0f * u, 5.4f * u + breath, 3.4f * u, 2.6f * u, accCol)
                        }
                        drawCircle(eyeCol, 0.75f * u, Offset(7.4f * u, 7.6f * u + breath))
                        drawCircle(eyeCol, 0.75f * u, Offset(10.0f * u, 7.6f * u + breath))
                    }
                    // --- DM-300 (Scrap Metal Boss — massive articulated mech glowing violet!) ---
                    kind == MobKind.DM300 -> {
                        // Heavy stomping mech treads/legs
                        rotate(degrees = -stride * 22f, pivot = Offset(5.5f * u, 10.8f * u)) {
                            drawPart(3.2f * u, 10.4f * u, 4.0f * u, 4.2f * u, Color(0xFF3E4451))
                        }
                        rotate(degrees = stride * 22f, pivot = Offset(10.5f * u, 10.8f * u)) {
                            drawPart(8.8f * u, 10.4f * u, 4.0f * u, 4.2f * u, Color(0xFF3E4451))
                        }
                        // Massive boxy iron chassis with glowing violet core (hints at Violet Scythe!)
                        drawPart(2.6f * u, 3.8f * u + breath, 10.8f * u, 7.2f * u, bodyCol)
                        drawPart(5.6f * u, 5.6f * u + breath, 4.8f * u, 3.2f * u, Color(0xFF9C27B0))
                        drawCircle(Color(0xFFE040FB), 1.3f * u + sin(animPhase * 6f).toFloat() * 0.3f * u, Offset(8f * u, 7.2f * u + breath))
                        // Piston drill arms
                        rotate(degrees = stride * 20f - atk * 55f, pivot = Offset(12.8f * u, 6.4f * u + breath)) {
                            drawPart(12.4f * u, 5.4f * u + breath, 3.2f * u, 4.8f * u, Color(0xFF5D6575))
                            drawPart(13.0f * u, 9.8f * u + breath, 2.0f * u, 2.2f * u, Color(0xFFE040FB))
                        }
                        rotate(degrees = -stride * 20f, pivot = Offset(2.6f * u, 6.4f * u + breath)) {
                            drawPart(0.4f * u, 5.4f * u + breath, 2.6f * u, 4.6f * u, Color(0xFF5D6575))
                        }
                        // Glowing visor eye slit
                        drawRect(Color(0xFFFF5252), Offset(5.2f * u, 4.4f * u + breath), Size(5.6f * u, 0.9f * u))
                    }
                    // --- DEFAULT ARTICULATED HUMANOID / BEAST / BOSS ---
                    else -> {
                        // Back & Front legs swinging oppositely
                        rotate(degrees = -stride * 28f, pivot = Offset(6.2f * u, 10.6f * u)) {
                            drawPart(5.0f * u, 10.4f * u, 2.4f * u, 3.8f * u, accCol)
                        }
                        rotate(degrees = stride * 28f, pivot = Offset(9.8f * u, 10.6f * u)) {
                            drawPart(8.6f * u, 10.4f * u, 2.4f * u, 3.8f * u, accCol)
                        }
                        // Back arm
                        rotate(degrees = stride * 24f, pivot = Offset(4.8f * u, 7.0f * u + breath)) {
                            drawPart(3.2f * u, 6.6f * u + breath, 2.2f * u, 4.0f * u, accCol)
                        }
                        // Breathing torso
                        drawPart(4.9f * u, 5.8f * u + breath, 6.2f * u, 5.1f * u, bodyCol)
                        // Head bobbing subtly
                        drawPart(4.6f * u, 1.8f * u + breath * 1.4f, 6.8f * u, 4.5f * u, if (kind == MobKind.BIG_NOOB || kind == MobKind.ALLY_BLOXY) Color(0xFFFFEA00) else bodyCol)
                        // Boss crown on Dwarf King / Big Baller / Fusion
                        if (kind == MobKind.DWARF_KING || kind == MobKind.BIG_BALLER || kind == MobKind.BALLER_NOOB_FUSION) {
                            drawPart(5.2f * u, 0.4f * u + breath * 1.4f, 5.6f * u, 1.8f * u, Color(0xFFFFD04F))
                        }
                        // Glowing menacing eyes
                        drawCircle(eyeCol, 0.72f * u, Offset(7.2f * u, 3.9f * u + breath * 1.4f))
                        drawCircle(eyeCol, 0.72f * u, Offset(9.8f * u, 3.9f * u + breath * 1.4f))
                        // Front attacking arm
                        rotate(degrees = -stride * 24f - atk * 65f, pivot = Offset(10.8f * u, 7.0f * u + breath)) {
                            drawPart(10.4f * u, 6.6f * u + breath, 2.2f * u, 4.2f * u, accCol)
                            if (kind == MobKind.BIG_BALLER || kind == MobKind.ALLY_BLOXY) {
                                drawCircle(Color(0xFFFF1744), 1.8f * u, Offset(12.2f * u, 10.6f * u + breath))
                            }
                        }
                    }
                }
            }
        }
    }

    private fun DrawScope.drawPart(x: Float, y: Float, w: Float, h: Float, fill: Color, radius: Float = 0.6f) {
        drawRoundRect(
            color = fill,
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = CornerRadius(radius, radius)
        )
        drawRoundRect(
            color = INK,
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = (w.coerceAtMost(h) * 0.12f).coerceAtLeast(1.1f))
        )
    }

    private fun mobColors(kind: MobKind): Triple<Color, Color, Color> = when (kind) {
        MobKind.RAT -> Triple(Color(0xFF9E9E9E), Color(0xFF5D5D5D), Color(0xFFFF5252))
        MobKind.ALBINO -> Triple(Color(0xFFF5F5F5), Color(0xFFCFCFCF), Color(0xFFFF1744))
        MobKind.SNAKE -> Triple(Color(0xFF4CAF50), Color(0xFF1B5E20), Color(0xFFFFEA00))
        MobKind.GNOLL, MobKind.BRUTE, MobKind.SHAMAN -> Triple(Color(0xFF8D5A34), Color(0xFF52311A), Color(0xFFFFB74D))
        MobKind.CRAB -> Triple(Color(0xFFD84315), Color(0xFF7F260C), Color(0xFFFFEB3B))
        MobKind.SLIME -> Triple(Color(0xFF66BB6A), Color(0xFF2E7D32), Color(0xFFE8F5E9))
        MobKind.GOO -> Triple(Color(0xFF263238), Color(0xFF76FF03), Color(0xFFFF1744))
        MobKind.SKELETON -> Triple(Color(0xFFE6DFD3), Color(0xFF8E8577), Color(0xFF15161B))
        MobKind.GHOUL -> Triple(Color(0xFF6B7B6E), Color(0xFF3E4A40), Color(0xFF76FF03))
        MobKind.THIEF, MobKind.BANDIT -> Triple(Color(0xFF455A64), Color(0xFF263238), Color(0xFFFFD54F))
        MobKind.GUARD -> Triple(Color(0xFF607D8B), Color(0xFF37474F), Color(0xFFFF7043))
        MobKind.NECROMANCER, MobKind.WARLOCK -> Triple(Color(0xFF4A148C), Color(0xFF220A40), Color(0xFF64FFDA))
        MobKind.DM100, MobKind.DM200, MobKind.DM300 -> Triple(Color(0xFF6E7785), Color(0xFF3A414D), Color(0xFFE040FB))
        MobKind.BAT, MobKind.SWARM -> Triple(Color(0xFF5D4037), Color(0xFF3E2723), Color(0xFFFF1744))
        MobKind.SPINNER -> Triple(Color(0xFF4E342E), Color(0xFF1B1210), Color(0xFF76FF03))
        MobKind.ELEMENTAL_FIRE -> Triple(Color(0xFFFF6D00), Color(0xFFD50000), Color(0xFFFFFF8D))
        MobKind.ELEMENTAL_FROST -> Triple(Color(0xFF29B6F6), Color(0xFF01579B), Color(0xFFFFFFFF))
        MobKind.MONK -> Triple(Color(0xFFFFB300), Color(0xFF6D4C41), Color(0xFFFFF8E1))
        MobKind.GOLEM -> Triple(Color(0xFF78909C), Color(0xFF37474F), Color(0xFFFFC107))
        MobKind.DWARF_KING -> Triple(Color(0xFF283593), Color(0xFF1A237E), Color(0xFFFFD54F))
        MobKind.TENGU -> Triple(Color(0xFF37474F), Color(0xFFB71C1C), Color(0xFFFFEB3B))
        MobKind.SUCCUBUS -> Triple(Color(0xFFAD1457), Color(0xFF4A0E2A), Color(0xFFFF80AB))
        MobKind.EVIL_EYE -> Triple(Color(0xFF6A1B9A), Color(0xFF38006B), Color(0xFFFF1744))
        MobKind.SCORPIO -> Triple(Color(0xFFBF360C), Color(0xFF4E1404), Color(0xFFFFEA00))
        MobKind.RIPPER -> Triple(Color(0xFFC62828), Color(0xFF520D0D), Color(0xFFFFEA00))
        MobKind.YOG -> Triple(Color(0xFF311B92), Color(0xFFD50000), Color(0xFFFFEA00))
        MobKind.BIG_BALLER -> Triple(Color(0xFFD32F2F), Color(0xFF7F0000), Color(0xFFFFEA00))
        MobKind.BIG_NOOB -> Triple(Color(0xFF1976D2), Color(0xFF2E7D32), Color(0xFF101116))
        MobKind.BALLER_NOOB_FUSION -> Triple(Color(0xFF9C27B0), Color(0xFFFF1744), Color(0xFFFFEA00))
        MobKind.CTHULU -> Triple(Color(0xFF00695C), Color(0xFF00332C), Color(0xFF64FFDA))
        MobKind.ALLY_WARRIOR -> Triple(Color(0xFFC62828), Color(0xFF90A4AE), Color(0xFFFFFFFF))
        MobKind.ALLY_MAGE -> Triple(Color(0xFF1E88E5), Color(0xFF4CE0E8), Color(0xFFFFFFFF))
        MobKind.ALLY_ROGUE -> Triple(Color(0xFF2E7D32), Color(0xFF263238), Color(0xFFFFFFFF))
        MobKind.ALLY_HUNTRESS -> Triple(Color(0xFF388E3C), Color(0xFFB71C1C), Color(0xFFFFFFFF))
        MobKind.ALLY_DUELIST -> Triple(Color(0xFF6A1B9A), Color(0xFFECEFF1), Color(0xFFFFFFFF))
        MobKind.ALLY_CLERIC -> Triple(Color(0xFFF5F5F5), Color(0xFFFFD54F), Color(0xFF42A5F5))
        MobKind.ALLY_BLOXY -> Triple(Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFF101116))
        MobKind.ALLY_MIKU -> Triple(Color(0xFF1E3A8A), Color(0xFF00E5FF), Color(0xFFFF4081))
        MobKind.MIMIC -> Triple(Color(0xFF8D5A34), Color(0xFFFFD04F), Color(0xFFFF1744))
    }
}
