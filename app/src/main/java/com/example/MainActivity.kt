package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.model.ActiveModal
import com.example.game.model.ScreenState
import com.example.ui.GameViewModel
import com.example.ui.screens.*
import com.example.ui.theme.PixelDungeonTheme

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PixelDungeonTheme {
                val state by gameViewModel.state.collectAsStateWithLifecycle()

                LaunchedEffect(state.landscapeMode) {
                    requestedOrientation = if (state.landscapeMode) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }

                LaunchedEffect(state.brightness) {
                    val lp = window.attributes
                    lp.screenBrightness = state.brightness.coerceIn(0.15f, 1.0f)
                    window.attributes = lp
                }

                LaunchedEffect(state.screen, state.bossOnFloor != null, state.soundEnabled) {
                    gameViewModel.syncMusic(state.screen, state.bossOnFloor != null)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (state.screen) {
                        ScreenState.TITLE -> {
                            TitleScreen(
                                previewLevel = gameViewModel.titlePreviewLevel,
                                hasSavedRun = state.hasSavedRun,
                                soundEnabled = state.soundEnabled,
                                onNewRun = { gameViewModel.openHeroSelect() },
                                onContinueRun = { gameViewModel.continueSavedRun() },
                                onRankings = { gameViewModel.setModal(ActiveModal.RANKINGS) },
                                onBadges = { gameViewModel.setModal(ActiveModal.BADGES) },
                                onToggleSound = { gameViewModel.toggleSound() },
                                onSettings = { gameViewModel.setModal(ActiveModal.SETTINGS) },
                                showCastleConfirm = state.showCastleConfirm,
                                onTitleTap = { gameViewModel.requestCastleConfirm() },
                                onCastleConfirm = { gameViewModel.startCastleRaid() },
                                onCastleDismiss = { gameViewModel.dismissCastleConfirm() }
                            )
                            GameOverlays(state = state, vm = gameViewModel)
                        }
                        ScreenState.HERO_SELECT -> {
                            HeroSelectScreen(
                                selectedClass = state.selectedHeroClass,
                                onSelect = { gameViewModel.selectHeroClass(it) },
                                onStart = { gameViewModel.startNewRun() },
                                onBack = { gameViewModel.backToTitle() }
                            )
                        }
                        ScreenState.PLAYING -> {
                            GameScreen(state = state, vm = gameViewModel)
                        }
                        ScreenState.GAME_OVER, ScreenState.VICTORY -> {
                            state.hero?.let { hero ->
                                RunEndScreen(
                                    victory = state.screen == ScreenState.VICTORY,
                                    hero = hero,
                                    depth = state.level?.depth ?: 1,
                                    stats = state.stats,
                                    onPlayAgain = { gameViewModel.openHeroSelect() },
                                    onTitle = { gameViewModel.backToTitle() }
                                )
                            }
                        }
                    }

                    // Non-blocking screen brightness veil so High Brightness (>100%) visibly lifts even on emulators
                    val veilColor = when {
                        state.brightness > 1.01f -> Color.White.copy(
                            alpha = ((state.brightness - 1.0f) * 0.28f).coerceIn(0f, 0.22f)
                        )
                        state.brightness < 0.99f -> Color.Black.copy(
                            alpha = ((1.0f - state.brightness) * 0.65f).coerceIn(0f, 0.45f)
                        )
                        else -> Color.Transparent
                    }
                    if (veilColor.alpha > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(veilColor)
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.music.resume()
    }

    override fun onPause() {
        gameViewModel.music.pause()
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
        gameViewModel.music.pause()
        gameViewModel.saveCurrentRunAsync()
    }
}
