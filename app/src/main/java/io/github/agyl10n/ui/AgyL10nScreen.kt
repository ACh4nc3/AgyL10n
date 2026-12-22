package io.github.agyl10n.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.agyl10n.BuildConfig
import io.github.agyl10n.R
import io.github.agyl10n.model.LocaleConfig
import io.github.agyl10n.model.ModuleUiState
import io.github.agyl10n.ui.components.AgySurfaceCard
import io.github.agyl10n.ui.components.AgySwitch
import io.github.agyl10n.ui.components.FloatingGlassOrb
import io.github.agyl10n.ui.icons.CheckIcon
import io.github.agyl10n.ui.icons.CodeBranchIcon
import io.github.agyl10n.ui.icons.InfoIcon
import io.github.agyl10n.ui.icons.LogIcon
import io.github.agyl10n.ui.icons.MoonIcon
import io.github.agyl10n.ui.icons.MoreDotsIcon
import io.github.agyl10n.ui.icons.RefreshIcon
import io.github.agyl10n.ui.icons.SunIcon
import io.github.agyl10n.ui.theme.LocalAgyPalette
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

data class PillFeedback(
    val message: String,
    val showRestartAction: Boolean = false,
    val id: Long = System.nanoTime()
)

@Composable
fun AgyL10nScreen(
    state: ModuleUiState,
    isDark: Boolean,
    feedback: PillFeedback?,
    onDismissFeedback: () -> Unit,
    onToggleTheme: (origin: Offset) -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectLanguage: (code: String, displayName: String) -> Unit,
    onToggleSyncSystem: (Boolean) -> Unit,
    onToggleLogMissing: (Boolean) -> Unit,
    onRestartAntigravity: () -> Unit
) {
    val palette = LocalAgyPalette.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var menuExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var themeOrbCenter by remember { mutableStateOf(Offset.Zero) }

    // Parent-hoisted auto-dismiss for floating confirmation pill
    LaunchedEffect(feedback?.id) {
        if (feedback != null) {
            delay(if (feedback.showRestartAction) 3800L else 1800L)
            onDismissFeedback()
        }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topBarHeight = statusBarTop + 62.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        // 1. Full-bleed scrolling content passing seamlessly beneath the liquid glass top bar
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = topBarHeight + 10.dp,
                bottom = navBarBottom + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Compact Module Status Card (Single switch, single source of truth)
            item(key = "status_card") {
                ModuleStatusCard(
                    isActive = state.isModuleActive,
                    enabled = state.enabled,
                    onToggleEnabled = onToggleEnabled
                )
            }

            // Three balanced pure-metric gallery tiles (23sp Bold numbers + 11.5sp labels)
            item(key = "metrics_row") {
                MetricsRow(
                    languageCount = state.locales.size,
                    entryCount = state.entryCount,
                    targetVersion = state.targetVersion
                )
            }

            // Language section header (crisp, quiet)
            item(key = "lang_header") {
                Text(
                    text = stringResource(R.string.section_language),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(start = 14.dp, top = 6.dp)
                )
            }

            // Language selection grouped card
            item(key = "lang_card") {
                LanguagePickerCard(
                    state = state,
                    onSelectLanguage = { code, name ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectLanguage(code, name)
                    }
                )
            }

            // Minimal single-row option card (Sync system components)
            item(key = "sync_card") {
                AgySurfaceCard(cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onToggleSyncSystem(!state.syncSystemLocale) }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.option_sync_system),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal,
                            color = palette.textPrimary
                        )
                        AgySwitch(
                            checked = state.syncSystemLocale,
                            onCheckedChange = onToggleSyncSystem,
                            activeColor = palette.accent
                        )
                    }
                }
            }

            // Centered minimalist version footer (never stuffed into a settings card)
            item(key = "footer") {
                val targetLabel = state.targetVersion?.let { " · Antigravity $it" } ?: ""
                Text(
                    text = "AgyL10n v${BuildConfig.VERSION_NAME}$targetLabel",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 12.dp)
                )
            }
        }

        // 2. 4-stop Bottom Fade Mist (0% -> 58% -> 94% -> 100%)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(navBarBottom + 76.dp)
                .background(
                    Brush.verticalGradient(
                        0.00f to palette.canvas.copy(alpha = 0f),
                        0.38f to palette.canvas.copy(alpha = 0.58f),
                        0.76f to palette.canvas.copy(alpha = 0.94f),
                        1.00f to palette.canvas
                    )
                )
        )

        // 3. Telegram-style Liquid Glass Multi-stop Gradient Top Bar (zero hard cut edge)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(topBarHeight + 18.dp)
                .background(
                    Brush.verticalGradient(
                        0.00f to palette.canvas,
                        0.55f to palette.canvas.copy(alpha = 0.92f),
                        0.82f to palette.canvas.copy(alpha = 0.52f),
                        1.00f to palette.canvas.copy(alpha = 0f)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop + 8.dp, start = 18.dp, end = 18.dp)
                    .height(44.dp)
            ) {
                // Symmetrical left floating glass orb: Day/Night Circular Reveal trigger
                FloatingGlassOrb(
                    onClick = { onToggleTheme(themeOrbCenter) },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            themeOrbCenter = Offset(
                                pos.x + coords.size.width / 2f,
                                pos.y + coords.size.height / 2f
                            )
                        }
                ) {
                    if (isDark) {
                        SunIcon(color = palette.textPrimary)
                    } else {
                        MoonIcon(color = palette.textPrimary)
                    }
                }

                // Centered crisp title (independent overlay layer, never horizontally jumps)
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = palette.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )

                // Symmetrical right floating glass orb: In-place morphing overflow menu
                FloatingGlassOrb(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    MoreDotsIcon(color = palette.textPrimary)
                }
            }
        }

        // 4. In-place Morph Floating Confirmation Pill (replaces Toast)
        AnimatedVisibility(
            visible = feedback != null,
            enter = fadeIn(tween(180)) + slideInVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.78f),
                initialOffsetY = { it / 2 }
            ),
            exit = fadeOut(tween(160)) + slideOutVertically(
                animationSpec = tween(180),
                targetOffsetY = { it / 2 }
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarBottom + 22.dp, start = 20.dp, end = 20.dp)
        ) {
            feedback?.let { pill ->
                Row(
                    modifier = Modifier
                        .shadow(
                            elevation = 16.dp,
                            shape = CircleShape,
                            ambientColor = palette.shadowAmbient,
                            spotColor = palette.shadowSpot
                        )
                        .clip(CircleShape)
                        .background(palette.pillBackground)
                        .padding(
                            start = 18.dp,
                            end = if (pill.showRestartAction) 8.dp else 18.dp,
                            top = 10.dp,
                            bottom = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = pill.message,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Normal,
                        color = palette.pillText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (pill.showRestartAction) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.accent)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDismissFeedback()
                                    onRestartAntigravity()
                                }
                                .padding(horizontal = 13.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.pill_restart),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 5. Restrained Dimming Scrim + In-place Morphing Overflow Menu (TransformOrigin top-right)
        AnimatedVisibility(
            visible = menuExpanded,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.menuScrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { menuExpanded = false }
            )
        }

        AnimatedVisibility(
            visible = menuExpanded,
            enter = fadeIn(tween(160)) + scaleIn(
                initialScale = 0.72f,
                transformOrigin = TransformOrigin(1f, 0f),
                animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.78f)
            ),
            exit = fadeOut(tween(130)) + scaleOut(
                targetScale = 0.78f,
                transformOrigin = TransformOrigin(1f, 0f),
                animationSpec = tween(140)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = statusBarTop + 8.dp, end = 18.dp)
        ) {
            AgySurfaceCard(
                cornerRadius = 20.dp,
                elevation = 18.dp,
                modifier = Modifier.width(232.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    MorphMenuRow(
                        label = stringResource(R.string.menu_restart_agy),
                        icon = { RefreshIcon(palette.textPrimary) },
                        onClick = {
                            menuExpanded = false
                            onRestartAntigravity()
                        }
                    )
                    MenuDivider()
                    MorphMenuRow(
                        label = stringResource(R.string.menu_log_missing),
                        icon = { LogIcon(if (state.logMissingKeys) palette.accent else palette.textPrimary) },
                        trailingCheck = state.logMissingKeys,
                        onClick = {
                            menuExpanded = false
                            onToggleLogMissing(!state.logMissingKeys)
                        }
                    )
                    MenuDivider()
                    MorphMenuRow(
                        label = stringResource(R.string.menu_github),
                        icon = { CodeBranchIcon(palette.textPrimary) },
                        onClick = {
                            menuExpanded = false
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(LocaleConfig.GITHUB_REPO_URL))
                                )
                            } catch (_: Throwable) {
                            }
                        }
                    )
                    MenuDivider()
                    MorphMenuRow(
                        label = stringResource(R.string.menu_about),
                        icon = { InfoIcon(palette.textPrimary) },
                        onClick = {
                            menuExpanded = false
                            showAboutDialog = true
                        }
                    )
                }
            }
        }

        // 6. Clean About Modal Overlay
        AnimatedVisibility(
            visible = showAboutDialog,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (isDark) Color(0x88000000) else Color(0x38000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showAboutDialog = false },
                contentAlignment = Alignment.Center
            ) {
                AgySurfaceCard(
                    cornerRadius = 24.dp,
                    elevation = 20.dp,
                    modifier = Modifier
                        .padding(horizontal = 30.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.about_title),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            color = palette.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.about_body),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .align(Alignment.End)
                                .clip(CircleShape)
                                .background(palette.recessed)
                                .clickable { showAboutDialog = false }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_close),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleStatusCard(
    isActive: Boolean,
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit
) {
    val palette = LocalAgyPalette.current
    val effectiveActive = isActive && enabled
    val dotColor = when {
        !isActive -> palette.warning
        enabled -> palette.positive
        else -> palette.textMuted
    }
    val statusText = when {
        !isActive -> stringResource(R.string.status_inactive)
        enabled -> stringResource(R.string.status_active)
        else -> stringResource(R.string.status_disabled)
    }

    AgySurfaceCard(cornerRadius = 22.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                !isActive -> palette.warningSoft
                                effectiveActive -> palette.positiveSoft
                                else -> palette.recessed
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
                Text(
                    text = statusText,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary
                )
            }
            AgySwitch(
                checked = enabled,
                onCheckedChange = onToggleEnabled,
                activeColor = palette.positive
            )
        }
    }
}

@Composable
private fun MetricsRow(
    languageCount: Int,
    entryCount: Int,
    targetVersion: String?
) {
    val formattedCount = remember(entryCount) {
        NumberFormat.getIntegerInstance(Locale.US).format(entryCount)
    }
    val shortTarget = remember(targetVersion) {
        if (targetVersion == null) null
        else {
            val parts = targetVersion.split(".")
            if (parts.size >= 3) "${parts[1]}.${parts[2]}" else targetVersion
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MetricTile(
            value = languageCount.toString(),
            label = stringResource(R.string.metric_languages),
            modifier = Modifier.weight(1f)
        )
        MetricTile(
            value = formattedCount,
            label = stringResource(R.string.metric_strings),
            modifier = Modifier.weight(1f)
        )
        MetricTile(
            value = shortTarget ?: stringResource(R.string.metric_not_installed),
            label = stringResource(R.string.metric_target),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalAgyPalette.current
    AgySurfaceCard(cornerRadius = 20.dp, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Normal,
                color = palette.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LanguagePickerCard(
    state: ModuleUiState,
    onSelectLanguage: (code: String, displayName: String) -> Unit
) {
    val palette = LocalAgyPalette.current
    val autoResolvedName = state.resolvedAutoLocale?.nativeName ?: "English"
    val autoLabel = stringResource(R.string.lang_auto)
    val autoSub = stringResource(R.string.lang_auto_sub, autoResolvedName)
    val enLabel = stringResource(R.string.lang_original)
    val enSub = stringResource(R.string.lang_original_sub)

    AgySurfaceCard(cornerRadius = 22.dp) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LanguageRow(
                title = autoLabel,
                subtitle = autoSub,
                selected = state.selectedLanguage == LocaleConfig.LANG_AUTO,
                onClick = { onSelectLanguage(LocaleConfig.LANG_AUTO, autoLabel) }
            )
            RowDivider()

            state.locales.forEachIndexed { index, entry ->
                LanguageRow(
                    title = entry.nativeName,
                    subtitle = "${entry.englishName} · ${entry.code}",
                    selected = state.selectedLanguage == entry.code,
                    onClick = { onSelectLanguage(entry.code, entry.nativeName) }
                )
                RowDivider()
            }

            LanguageRow(
                title = enLabel,
                subtitle = enSub,
                selected = state.selectedLanguage == LocaleConfig.LANG_ENGLISH,
                onClick = { onSelectLanguage(LocaleConfig.LANG_ENGLISH, enLabel) }
            )
        }
    }
}

@Composable
private fun LanguageRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalAgyPalette.current
    val checkAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(180),
        label = "checkAlpha"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                color = if (selected) palette.accent else palette.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = palette.textSecondary
            )
        }
        Box(
            modifier = Modifier
                .size(24.dp)
                .alpha(checkAlpha),
            contentAlignment = Alignment.Center
        ) {
            CheckIcon(color = palette.accent, size = 18.dp)
        }
    }
}

@Composable
private fun MorphMenuRow(
    label: String,
    icon: @Composable () -> Unit,
    trailingCheck: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalAgyPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        icon()
        Text(
            text = label,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Normal,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingCheck) {
            CheckIcon(color = palette.accent, size = 16.dp)
        }
    }
}

@Composable
private fun RowDivider() {
    val palette = LocalAgyPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp)
            .height(0.6.dp)
            .background(palette.divider)
    )
}

@Composable
private fun MenuDivider() {
    val palette = LocalAgyPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(0.6.dp)
            .background(palette.divider)
    )
}
