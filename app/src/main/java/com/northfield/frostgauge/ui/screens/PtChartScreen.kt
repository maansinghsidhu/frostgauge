package com.northfield.frostgauge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.frostgauge.R
import com.northfield.frostgauge.domain.PtRow
import com.northfield.frostgauge.domain.RefrigerantCatalog
import com.northfield.frostgauge.domain.RefrigerantCategory
import com.northfield.frostgauge.domain.RefrigerantSpec
import com.northfield.frostgauge.domain.UnitSystem
import com.northfield.frostgauge.ui.FrostGaugeUiState
import com.northfield.frostgauge.ui.UnitFormatter
import com.northfield.frostgauge.ui.theme.CautionAmber
import com.northfield.frostgauge.ui.theme.tabular
import java.util.Locale

private enum class PtFilter {
    ALL,
    A2L,
    HFC,
    NATURAL,
    FAVORITES,
}

@Composable
fun PtChartScreen(
    state: FrostGaugeUiState,
    onSelectRefrigerant: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onPinWidget: (String) -> Unit,
    onLoadInManifold: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(PtFilter.ALL) }

    val filteredSpecs =
        remember(query, filter, state.settings.favoriteRefrigerantIds) {
            filterRefrigerants(query, filter, state.settings.favoriteRefrigerantIds)
        }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = {
                Text(
                    text = stringResource(R.string.pt_search_hint),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_pt_search"),
        )

        PtFilterRow(selected = filter, onSelect = { filter = it })

        if (filteredSpecs.isEmpty()) {
            PtEmptyStateCard(
                onReset = {
                    query = ""
                    filter = PtFilter.ALL
                },
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(filteredSpecs, key = { it.id }) { spec ->
                    RefrigerantCardChip(
                        spec = spec,
                        isSelected = spec.id == state.activeRefrigerant.id,
                        isFavorite = spec.id in state.settings.favoriteRefrigerantIds,
                        onSelect = { onSelectRefrigerant(spec.id) },
                        onToggleFavorite = { onToggleFavorite(spec.id) },
                    )
                }
            }
        }

        SelectedRefrigerantHeader(
            spec = state.activeRefrigerant,
            elevationFt = state.settings.elevationFt,
            isWidgetPinned = state.settings.pinnedWidgetRefrigerantId == state.activeRefrigerant.id,
            onPinWidget = { onPinWidget(state.activeRefrigerant.id) },
            onLoadInManifold = onLoadInManifold,
        )

        PtTableHeader()

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(state.ptRows, key = { it.tempF.toInt() }) { row ->
                PtTableRowItem(row = row, unitSystem = state.settings.unitSystem)
            }
        }
    }
}

private fun filterRefrigerants(
    query: String,
    filter: PtFilter,
    favoriteIds: Set<String>,
): List<RefrigerantSpec> =
    RefrigerantCatalog.all.filter { spec ->
        val matchesQuery =
            query.isBlank() ||
                spec.code.contains(query, ignoreCase = true) ||
                spec.name.contains(query, ignoreCase = true) ||
                spec.chemicalSummary.contains(query, ignoreCase = true)
        val matchesFilter =
            when (filter) {
                PtFilter.ALL -> true
                PtFilter.A2L -> spec.category == RefrigerantCategory.A2L_HFO
                PtFilter.HFC ->
                    spec.category == RefrigerantCategory.HFC ||
                        spec.category == RefrigerantCategory.HCFC_RETROFIT
                PtFilter.NATURAL -> spec.category == RefrigerantCategory.NATURAL
                PtFilter.FAVORITES -> spec.id in favoriteIds
            }
        matchesQuery && matchesFilter
    }

@Composable
private fun PtEmptyStateCard(onReset: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.pt_empty_favorites),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onReset) {
                Text(stringResource(R.string.pt_reset_filter))
            }
        }
    }
}

@Composable
private fun PtFilterRow(
    selected: PtFilter,
    onSelect: (PtFilter) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == PtFilter.ALL,
            onClick = { onSelect(PtFilter.ALL) },
            label = { Text(stringResource(R.string.pt_filter_all)) },
            modifier = Modifier.testTag("chip_filter_all"),
        )
        FilterChip(
            selected = selected == PtFilter.A2L,
            onClick = { onSelect(PtFilter.A2L) },
            label = { Text(stringResource(R.string.pt_filter_a2l)) },
            modifier = Modifier.testTag("chip_filter_a2l"),
        )
        FilterChip(
            selected = selected == PtFilter.HFC,
            onClick = { onSelect(PtFilter.HFC) },
            label = { Text(stringResource(R.string.pt_filter_hfc)) },
            modifier = Modifier.testTag("chip_filter_hfc"),
        )
        FilterChip(
            selected = selected == PtFilter.NATURAL,
            onClick = { onSelect(PtFilter.NATURAL) },
            label = { Text(stringResource(R.string.pt_filter_natural)) },
            modifier = Modifier.testTag("chip_filter_natural"),
        )
        FilterChip(
            selected = selected == PtFilter.FAVORITES,
            onClick = { onSelect(PtFilter.FAVORITES) },
            label = { Text(stringResource(R.string.pt_filter_favorites)) },
            modifier = Modifier.testTag("chip_filter_favorites"),
        )
    }
}

@Composable
private fun RefrigerantCardChip(
    spec: RefrigerantSpec,
    isSelected: Boolean,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color =
            if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        modifier =
            Modifier
                .clickable(onClick = onSelect)
                .testTag("pt_card_${spec.id}"),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Column {
                Text(
                    text = spec.code,
                    style = MaterialTheme.typography.titleSmall.tabular(),
                    fontWeight = FontWeight.Bold,
                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                )
                Text(
                    text = "${spec.safetyClass.label} · GWP ${spec.gwp}",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
            val starTint =
                when {
                    !isFavorite -> MaterialTheme.colorScheme.onSurfaceVariant
                    isSystemInDarkTheme() -> CautionAmber
                    else -> Color(0xFF8C5000)
                }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(48.dp).testTag("btn_fav_${spec.id}"),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = spec.code,
                    tint = starTint,
                )
            }
        }
    }
}

@Composable
private fun SelectedRefrigerantHeader(
    spec: RefrigerantSpec,
    elevationFt: Int,
    isWidgetPinned: Boolean,
    onPinWidget: () -> Unit,
    onLoadInManifold: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${spec.code} — ${spec.name}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${spec.chemicalSummary} · ${stringResource(R.string.pt_elevation_note, elevationFt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onLoadInManifold,
                    modifier = Modifier.weight(1f).testTag("btn_load_refrigerant"),
                ) {
                    Text(
                        text = stringResource(R.string.pt_load_into_manifold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onPinWidget,
                    modifier = Modifier.weight(1f).testTag("btn_pin_widget"),
                ) {
                    Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text =
                            stringResource(
                                if (isWidgetPinned) R.string.pt_pinned_widget else R.string.pt_pin_widget,
                            ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PtTableHeader() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.pt_col_temp),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.pt_col_bubble),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.pt_col_dew),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.pt_col_glide),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(0.8f),
        )
    }
}

@Composable
private fun PtTableRowItem(
    row: PtRow,
    unitSystem: UnitSystem,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = UnitFormatter.temp(row.tempF, unitSystem),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text =
                    if (unitSystem == UnitSystem.METRIC) {
                        String.format(Locale.US, "%.2f bar", row.bubbleBar)
                    } else {
                        String.format(Locale.US, "%.1f", row.bubblePsig)
                    },
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text =
                    if (unitSystem == UnitSystem.METRIC) {
                        String.format(Locale.US, "%.2f bar", row.dewBar)
                    } else {
                        String.format(Locale.US, "%.1f", row.dewPsig)
                    },
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = UnitFormatter.deltaTemp(row.glideF, unitSystem),
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.8f),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    }
}
