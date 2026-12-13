package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CallWallpaper
import com.example.data.model.DarkModeOption
import com.example.data.model.LiquidThemePalette
import com.example.data.model.UserThemeSettings
import com.example.ui.components.CallWallpaperCarousel
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidSegmentedControl
import com.example.ui.theme.LocalLiquidColors
import com.example.ui.theme.palettePreviewSwatches
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioSheet(
    settings: UserThemeSettings,
    onSelectPalette: (LiquidThemePalette) -> Unit,
    onSelectDarkMode: (DarkModeOption) -> Unit,
    onSelectCallWallpaper: (CallWallpaper) -> Unit,
    onFrostDepthChange: (Float) -> Unit,
    onKeypadTonesToggle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val modes = DarkModeOption.entries

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (liquid.isDark) Color(0xFF0C1826) else Color(0xFFF2F8FD),
        contentColor = liquid.textPrimary,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.theme_studio_title),
                style = MaterialTheme.typography.headlineLarge,
                color = liquid.textPrimary
            )
            Text(
                text = "Customize glass refraction, palette, and dark mode.",
                style = MaterialTheme.typography.bodyMedium,
                color = liquid.textSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Dark Mode / Appearance Segmented Control
            Text(
                text = stringResource(R.string.theme_studio_appearance).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = liquid.textSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
            LiquidSegmentedControl(
                options = modes.map { it.label },
                selectedIndex = modes.indexOf(settings.darkMode).coerceAtLeast(0),
                onSelect = { idx -> onSelectDarkMode(modes[idx]) },
                modifier = Modifier.fillMaxWidth(),
                testTagPrefix = "theme_dark_mode"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 6 Custom Liquid Glass Palettes (2x3 Grid)
            Text(
                text = stringResource(R.string.theme_studio_palette).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = liquid.textSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
            )

            val palettes = LiquidThemePalette.entries
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                palettes.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { palette ->
                            val selected = palette == settings.palette
                            val (c1, c2) = palettePreviewSwatches(palette)
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectPalette(palette) }
                                    .testTag("theme_palette_${palette.name.lowercase()}"),
                                shape = RoundedCornerShape(22.dp),
                                elevated = selected,
                                borderWidth = if (selected) 2.dp else 1.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(c1, c2)))
                                            .border(
                                                width = 1.2.dp,
                                                color = Color.White.copy(alpha = 0.75f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = palette.displayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = liquid.textPrimary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = palette.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = liquid.textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Calling Screen Wallpapers: Default Pure White + 6 Nature, Scape & Ocean
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.theme_studio_call_wallpaper).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = liquid.textSecondary
                )
                Text(
                    text = settings.callWallpaper.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = liquid.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
            CallWallpaperCarousel(
                selectedWallpaper = settings.callWallpaper,
                onSelectWallpaper = onSelectCallWallpaper
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Glass Frost Depth Slider
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.theme_studio_frosted_depth),
                            style = MaterialTheme.typography.titleSmall,
                            color = liquid.textPrimary
                        )
                        Text(
                            text = "${(settings.frostDepth * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = liquid.accent
                        )
                    }
                    Slider(
                        value = settings.frostDepth,
                        onValueChange = onFrostDepthChange,
                        valueRange = 0.30f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = liquid.accent,
                            activeTrackColor = liquid.accent,
                            inactiveTrackColor = liquid.glassBorderTop.copy(alpha = 0.4f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Keypad Tones Switch
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.theme_studio_dtmf_tones),
                            style = MaterialTheme.typography.titleSmall,
                            color = liquid.textPrimary
                        )
                        Text(
                            text = "Play soft acoustic tones while dialing",
                            style = MaterialTheme.typography.bodySmall,
                            color = liquid.textSecondary
                        )
                    }
                    Switch(
                        checked = settings.keypadTonesEnabled,
                        onCheckedChange = onKeypadTonesToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = liquid.accent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
