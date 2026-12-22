package io.github.agyl10n

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import io.github.agyl10n.data.PrefsRepository
import io.github.agyl10n.model.ModuleUiState
import io.github.agyl10n.model.ThemePreference
import io.github.agyl10n.ui.AgyL10nScreen
import io.github.agyl10n.ui.PillFeedback
import io.github.agyl10n.ui.theme.AgyTheme
import kotlinx.coroutines.launch
import kotlin.math.hypot

class MainActivity : ComponentActivity() {

    private val repo by lazy { PrefsRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AgyL10nRoot(
                repo = repo,
                onSyncSystemBars = { dark ->
                    enableEdgeToEdge(
                        statusBarStyle = if (dark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT
                            )
                        },
                        navigationBarStyle = if (dark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT
                            )
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun AgyL10nRoot(
    repo: PrefsRepository,
    onSyncSystemBars: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val rootView = LocalView.current
    val scope = rememberCoroutineScope()
    val systemDark = isSystemInDarkTheme()

    var state by remember { mutableStateOf(ModuleUiState()) }
    var feedback by remember { mutableStateOf<PillFeedback?>(null) }

    // One-shot Circular Reveal state (zero persistent offscreen GraphicsLayer)
    var frozenOldFrame by remember { mutableStateOf<Bitmap?>(null) }
    var revealOrigin by remember { mutableStateOf(Offset.Zero) }
    val revealRadius = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        state = repo.loadState()
    }

    val isDark = when (state.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    SideEffect {
        onSyncSystemBars(isDark)
    }

    fun triggerThemeToggle(origin: Offset) {
        // Capture single snapshot of the previous frame right before switching
        val w = rootView.width
        val h = rootView.height
        val snapshot = if (w > 0 && h > 0) {
            try {
                Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bmp ->
                    val canvas = Canvas(bmp)
                    rootView.draw(canvas)
                }
            } catch (_: Throwable) {
                null
            }
        } else null

        val nextPref = if (isDark) ThemePreference.LIGHT else ThemePreference.DARK
        repo.setThemePreference(nextPref)
        state = state.copy(themePreference = nextPref)

        if (snapshot != null) {
            frozenOldFrame?.recycle()
            frozenOldFrame = snapshot
            revealOrigin = origin
            val maxR = hypot(
                maxOf(origin.x, w - origin.x),
                maxOf(origin.y, h - origin.y)
            )
            scope.launch {
                revealRadius.snapTo(0f)
                revealRadius.animateTo(
                    targetValue = maxR,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
                val old = frozenOldFrame
                frozenOldFrame = null
                old?.recycle()
            }
        }
    }

    AgyTheme(darkTheme = isDark) {
        Box(modifier = Modifier.fillMaxSize()) {
            AgyL10nScreen(
                state = state,
                isDark = isDark,
                feedback = feedback,
                onDismissFeedback = { feedback = null },
                onToggleTheme = { origin -> triggerThemeToggle(origin) },
                onToggleEnabled = { enabled ->
                    repo.setEnabled(enabled)
                    state = state.copy(enabled = enabled)
                    feedback = PillFeedback(
                        message = context.getString(
                            if (enabled) R.string.status_active else R.string.status_disabled
                        ),
                        showRestartAction = state.isModuleActive
                    )
                },
                onSelectLanguage = { code, displayName ->
                    if (state.selectedLanguage != code) {
                        repo.setLanguage(code)
                        state = state.copy(selectedLanguage = code)
                        feedback = PillFeedback(
                            message = context.getString(R.string.pill_switched, displayName),
                            showRestartAction = state.isModuleActive
                        )
                    }
                },
                onToggleSyncSystem = { sync ->
                    repo.setSyncSystemLocale(sync)
                    state = state.copy(syncSystemLocale = sync)
                },
                onToggleLogMissing = { log ->
                    repo.setLogMissingKeys(log)
                    state = state.copy(logMissingKeys = log)
                    feedback = PillFeedback(
                        message = context.getString(
                            if (log) R.string.pill_log_on else R.string.pill_log_off
                        )
                    )
                },
                onRestartAntigravity = {
                    scope.launch {
                        val ok = repo.restartAntigravity()
                        feedback = PillFeedback(
                            message = context.getString(
                                if (ok) R.string.pill_restarted else R.string.pill_restart_failed
                            )
                        )
                    }
                }
            )

            // Circular Reveal overlay: clips out an expanding hole in the frozen old frame,
            // revealing the new live theme underneath at 120fps, then releases bitmap immediately.
            val oldBmp = frozenOldFrame
            if (oldBmp != null && !oldBmp.isRecycled) {
                val img = remember(oldBmp) { oldBmp.asImageBitmap() }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = revealRadius.value
                    val hole = Path().apply {
                        addOval(
                            Rect(
                                left = revealOrigin.x - r,
                                top = revealOrigin.y - r,
                                right = revealOrigin.x + r,
                                bottom = revealOrigin.y + r
                            )
                        )
                    }
                    clipPath(hole, clipOp = ClipOp.Difference) {
                        drawImage(img)
                    }
                }
            }
        }
    }
}
