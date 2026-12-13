package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CallWallpaper
import com.example.ui.theme.LocalLiquidColors

@DrawableRes
fun CallWallpaper.drawableResId(): Int? = when (this) {
    CallWallpaper.PURE_WHITE -> null
    CallWallpaper.FOREST_MIST -> R.drawable.img_call_wp_forest_mist_1797130948533
    CallWallpaper.MEADOW_BLOOM -> R.drawable.img_call_wp_meadow_bloom_1797130976220
    CallWallpaper.ALPINE_PEAKS -> R.drawable.img_call_wp_alpine_peaks_1797130951416
    CallWallpaper.DESERT_DUNES -> R.drawable.img_call_wp_desert_dunes_1797130951237
    CallWallpaper.TURQUOISE_TIDE -> R.drawable.img_call_wp_turquoise_tide_1797130951720
    CallWallpaper.TWILIGHT_WAVES -> R.drawable.img_call_wp_twilight_waves_1797130953395
}

/**
 * Full-bleed Calling Screen Wallpaper Backdrop.
 * Defaults to crisp Pure White (#FFFFFF) and transitions smoothly into any of the
 * 6 curated Nature, Scape, and Ocean calling wallpapers with an adaptive contrast scrim.
 */
@Composable
fun CallWallpaperBackdrop(
    wallpaper: CallWallpaper,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = wallpaper,
        animationSpec = tween(durationMillis = 360),
        label = "call_wallpaper_crossfade",
        modifier = modifier.fillMaxSize()
    ) { target ->
        val resId = target.drawableResId()
        if (resId == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = target.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Gentle atmospheric gradient scrim so caller typography & frosted controls pop cleanly
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF040B14).copy(alpha = 0.34f),
                                    Color(0xFF040B14).copy(alpha = 0.16f),
                                    Color(0xFF040B14).copy(alpha = 0.48f)
                                )
                            )
                        )
                )
            }
        }
    }
}

/**
 * Horizontal preview gallery of Pure White (default) + 6 Nature, Scape & Ocean calling wallpapers.
 */
@Composable
fun CallWallpaperCarousel(
    selectedWallpaper: CallWallpaper,
    onSelectWallpaper: (CallWallpaper) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val liquid = LocalLiquidColors.current
    val cardWidth = if (compact) 74.dp else 94.dp
    val cardHeight = if (compact) 104.dp else 134.dp

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(CallWallpaper.entries, key = { it.name }) { item ->
            val selected = item == selectedWallpaper
            val resId = item.drawableResId()

            Box(
                modifier = Modifier
                    .width(cardWidth)
                    .height(cardHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = if (selected) 2.2.dp else 1.dp,
                        color = if (selected) {
                            liquid.accent
                        } else if (resId == null) {
                            Color(0xFFCBD5E1)
                        } else {
                            Color.White.copy(alpha = 0.40f)
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectWallpaper(item) }
                    .testTag("call_wallpaper_${item.name.lowercase()}")
            ) {
                if (resId == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                } else {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = item.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.56f)
                                    )
                                )
                            )
                    )
                }

                // Category chip at top-start
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (resId == null) Color(0xFF0F172A).copy(alpha = 0.08f)
                            else Color.Black.copy(alpha = 0.42f)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.category,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (resId == null) Color(0xFF334155) else Color.White.copy(alpha = 0.92f)
                    )
                }

                // Selected checkmark badge
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(liquid.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                // Title at bottom
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 7.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = if (compact) 10.sp else 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (resId == null) Color(0xFF0A1628) else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
