package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.KabinThemeStyle
import com.example.model.SmartTileSlotId
import com.example.model.SmartTileUiModel
import com.example.ui.theme.LocalKabinThemeStyle
import com.example.ui.theme.tonalCardPaletteForCategory

@Composable
fun SmartTilesSection(
    tiles: List<SmartTileUiModel>,
    onTileClick: (SmartTileSlotId) -> Unit,
    onTileLongClick: (SmartTileSlotId) -> Unit,
    fillHeight: Boolean = false,
    compactHeight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val heroTile = tiles.firstOrNull { it.slotId.isHeroWide }
    val gridTiles = tiles.filterNot { it.slotId.isHeroWide }
    val firstRow = gridTiles.take(3)
    val secondRow = gridTiles.drop(3).take(3)
    val spacing = if (compactHeight) 8.dp else 12.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        if (heroTile != null) {
            HeroNavigationTile(
                tile = heroTile,
                fillHeight = fillHeight,
                compactHeight = compactHeight,
                onClick = { onTileClick(heroTile.slotId) },
                onLongClick = { onTileLongClick(heroTile.slotId) },
                modifier = if (fillHeight) Modifier.weight(0.84f) else Modifier
            )
        }

        if (firstRow.isNotEmpty()) {
            val rowMod = if (fillHeight) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            } else {
                Modifier.fillMaxWidth()
            }
            Row(
                modifier = rowMod,
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                firstRow.forEach { tile ->
                    SmartFunctionTile(
                        tile = tile,
                        fillHeight = fillHeight,
                        compactHeight = compactHeight,
                        onClick = { onTileClick(tile.slotId) },
                        onLongClick = { onTileLongClick(tile.slotId) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (secondRow.isNotEmpty()) {
            val rowMod = if (fillHeight) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
            } else {
                Modifier.fillMaxWidth()
            }
            Row(
                modifier = rowMod,
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                secondRow.forEach { tile ->
                    SmartFunctionTile(
                        tile = tile,
                        fillHeight = fillHeight,
                        compactHeight = compactHeight,
                        onClick = { onTileClick(tile.slotId) },
                        onLongClick = { onTileLongClick(tile.slotId) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroNavigationTile(
    tile: SmartTileUiModel,
    fillHeight: Boolean,
    compactHeight: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val themeStyle = LocalKabinThemeStyle.current
    val useTonal = themeStyle == KabinThemeStyle.TONAL_CARDS
    val tonal = tonalCardPaletteForCategory(tile.slotId.category)

    val containerColor = when {
        useTonal -> tonal.container
        tile.isInstalled -> colorScheme.primaryContainer.copy(alpha = 0.55f)
        else -> colorScheme.surfaceContainer
    }
    val borderColor = when {
        useTonal -> tonal.border
        tile.isInstalled -> colorScheme.primary.copy(alpha = 0.35f)
        else -> colorScheme.outlineVariant
    }
    val accentTint = if (useTonal) tonal.content else colorScheme.primary
    val cardRadius = if (compactHeight) 18.dp else 24.dp
    val boxSize = if (compactHeight) 40.dp else 50.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cardRadius))
            .alpha(if (tile.isInstalled) 1f else 0.58f)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("smart_tile_${tile.slotId.key}"),
        color = containerColor,
        shape = RoundedCornerShape(cardRadius),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = (if (fillHeight) Modifier.fillMaxWidth().fillMaxHeight() else Modifier.fillMaxWidth())
                .padding(
                    horizontal = if (compactHeight) 14.dp else 18.dp,
                    vertical = if (compactHeight) 10.dp else 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(boxSize)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = tile.resolvedApp?.icon
                    if (icon != null) {
                        Image(
                            bitmap = icon,
                            contentDescription = tile.displayLabel,
                            modifier = Modifier
                                .size(if (compactHeight) 28.dp else 34.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Icon(
                            imageVector = iconForCategory(tile.slotId.category),
                            contentDescription = tile.displayLabel,
                            tint = accentTint,
                            modifier = Modifier.size(if (compactHeight) 22.dp else 26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tile.displayLabel,
                        style = if (compactHeight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (tile.isInstalled) {
                            stringResource(R.string.tiles_long_press_tip)
                        } else {
                            stringResource(R.string.tile_not_installed)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = if (tile.isInstalled) {
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight
                } else {
                    Icons.Rounded.Add
                },
                contentDescription = null,
                tint = accentTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SmartFunctionTile(
    tile: SmartTileUiModel,
    fillHeight: Boolean,
    compactHeight: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val themeStyle = LocalKabinThemeStyle.current
    val useTonal = themeStyle == KabinThemeStyle.TONAL_CARDS
    val tonal = tonalCardPaletteForCategory(tile.slotId.category)

    val containerColor = when {
        useTonal -> tonal.container
        else -> colorScheme.surfaceContainer
    }
    val borderColor = when {
        useTonal -> tonal.border
        else -> colorScheme.outlineVariant
    }
    val iconTint = if (useTonal) tonal.content else colorScheme.primary
    val cardRadius = if (compactHeight) 18.dp else 22.dp
    val sizeMod = if (fillHeight) modifier.fillMaxHeight() else modifier.height(98.dp)
    val iconBoxSize = if (compactHeight) 38.dp else 48.dp

    Surface(
        modifier = sizeMod
            .clip(RoundedCornerShape(cardRadius))
            .alpha(if (tile.isInstalled) 1f else 0.52f)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("smart_tile_${tile.slotId.key}"),
        color = containerColor,
        tonalElevation = if (tile.isInstalled) 2.dp else 0.dp,
        shape = RoundedCornerShape(cardRadius),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = (if (fillHeight) Modifier.fillMaxWidth().fillMaxHeight() else Modifier.fillMaxWidth())
                .padding(
                    horizontal = 8.dp,
                    vertical = if (compactHeight) 6.dp else 10.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(iconBoxSize)
                    .clip(RoundedCornerShape(if (compactHeight) 10.dp else 13.dp))
                    .background(
                        if (useTonal) {
                            colorScheme.surfaceContainerLowest.copy(alpha = 0.45f)
                        } else {
                            colorScheme.surfaceContainerHigh
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                val icon = tile.resolvedApp?.icon
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = tile.displayLabel,
                        modifier = Modifier
                            .size(if (compactHeight) 26.dp else 34.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Icon(
                        imageVector = iconForCategory(tile.slotId.category),
                        contentDescription = tile.displayLabel,
                        tint = if (tile.isInstalled) iconTint else colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (compactHeight) 21.dp else 26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 4.dp else 7.dp))

            Text(
                text = tile.displayLabel,
                style = if (compactHeight) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            if (!tile.isInstalled && !compactHeight) {
                Text(
                    text = stringResource(R.string.tile_dimmed_short),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
