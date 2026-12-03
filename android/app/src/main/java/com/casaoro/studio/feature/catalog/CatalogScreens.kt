package com.casaoro.studio.feature.catalog

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.ui.components.CasaOroButton
import com.casaoro.studio.ui.components.CasaOroCard
import com.casaoro.studio.ui.components.CasaOroEmptyState
import com.casaoro.studio.ui.components.CasaOroErrorState
import com.casaoro.studio.ui.components.CasaOroLoadingSkeleton
import com.casaoro.studio.ui.components.CasaOroOfflineBanner
import com.casaoro.studio.ui.components.FinishSwatchDot
import com.casaoro.studio.ui.theme.CasaOroSpacing
import com.casaoro.studio.ui.theme.LocalCasaOroExtendedColors
import java.text.NumberFormat
import java.util.Locale

private val GROUPS = listOf<String?>(null, "Home Furniture", "Office", "Interior Services")

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CatalogBrowseScreen(
    state: CatalogUiState,
    onSelectGroup: (String?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSearchChanged: (String) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (state.fromOfflineCache) {
            CasaOroOfflineBanner("Offline — showing cached CasaOro catalog")
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CasaOroSpacing.Md, vertical = CasaOroSpacing.Sm),
            verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChanged,
                placeholder = { Text("Search kitchens, wardrobes, sofas, chairs...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChanged("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
            ) {
                GROUPS.forEach { group ->
                    FilterChip(
                        selected = state.selectedGroup == group,
                        onClick = { onSelectGroup(group) },
                        label = { Text(group ?: "All") },
                    )
                }
            }

            val visibleCategories = state.categories.filter {
                state.selectedGroup == null || it.parentGroup.equals(state.selectedGroup, ignoreCase = true)
            }
            if (visibleCategories.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(CasaOroSpacing.Xs),
                ) {
                    visibleCategories.forEach { cat ->
                        FilterChip(
                            selected = state.selectedCategorySlug == cat.slug,
                            onClick = { onSelectCategory(cat.slug) },
                            label = { Text(cat.name) },
                        )
                    }
                }
            }
        }

        when {
            state.isLoading -> CasaOroLoadingSkeleton()
            state.errorMessage != null && state.items.isEmpty() -> CasaOroErrorState(
                message = state.errorMessage,
                onRetry = onRetry,
            )
            state.items.isEmpty() -> CasaOroEmptyState(
                title = "No matching pieces found",
                subtitle = "Try clearing your search or switching Home, Office, or Interior categories.",
                actionLabel = "Clear Filters",
                onAction = onClearFilters,
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(CasaOroSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Md),
            ) {
                items(state.items, key = { it.id }) { item ->
                    CatalogItemCard(
                        item = item,
                        onClick = { onItemClick(item.id) },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CatalogItemCard(
    item: CatalogItem,
    onClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
) {
    val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = "catalog_title_${item.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }

    CasaOroCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {},
    ) {
        Column(
            modifier = Modifier.padding(CasaOroSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "${item.widthCm}×${item.depthCm}×${item.heightCm} cm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = titleModifier,
            )

            Text(
                text = item.materialSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item.finishes.take(4).forEach { finish ->
                        FinishSwatchDot(hexColor = finish.swatchHex)
                    }
                    if (item.finishes.size > 4) {
                        Text(
                            text = "+${item.finishes.size - 4}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "Indicative ${formatInrRange(item.priceMinInr, item.priceMaxInr)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalCasaOroExtendedColors.current.accentText,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun CatalogItemDetailScreen(
    itemId: String,
    state: CatalogUiState,
    onLoadItem: (String) -> Unit,
    onBack: () -> Unit,
    onAddToPlanNotice: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    LaunchedEffect(itemId) {
        onLoadItem(itemId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Item Specifications") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        when {
            state.detailLoading -> CasaOroLoadingSkeleton(
                modifier = Modifier.padding(innerPadding),
                cardCount = 2,
            )
            state.detailError != null && state.selectedItemDetail == null -> CasaOroErrorState(
                message = state.detailError,
                onRetry = { onLoadItem(itemId) },
                modifier = Modifier.padding(innerPadding),
            )
            state.selectedItemDetail != null -> {
                val item = state.selectedItemDetail
                val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                    with(sharedTransitionScope) {
                        Modifier.sharedElement(
                            rememberSharedContentState(key = "catalog_title_${item.id}"),
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }
                } else {
                    Modifier
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(CasaOroSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Md),
                ) {
                    Text(
                        text = "${item.parentGroup} · ${item.categoryName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = titleModifier,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    CasaOroCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(CasaOroSpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
                        ) {
                            Text("Dimensions & Craft", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Width ${item.widthCm} cm × Depth ${item.depthCm} cm × " +
                                    "Height ${item.heightCm} cm",
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Text(
                                text = "Materials: ${item.materialSummary}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = "Indicative range: ${formatInrRange(item.priceMinInr, item.priceMaxInr)} " +
                                    "(confirm final specifications with a CasaOro designer)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LocalCasaOroExtendedColors.current.accentText,
                            )
                        }
                    }

                    CasaOroCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(CasaOroSpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
                        ) {
                            Text("Available Finishes", style = MaterialTheme.typography.titleMedium)
                            item.finishes.forEach { fin ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
                                ) {
                                    FinishSwatchDot(hexColor = fin.swatchHex, sizeDp = 18)
                                    Text(
                                        text = fin.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = if (fin.priceDeltaInr == 0) {
                                            "Included"
                                        } else {
                                            "+₹${fin.priceDeltaInr}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(CasaOroSpacing.Sm))
                    CasaOroButton(
                        text = "Save for 2D Room Planner",
                        onClick = { onAddToPlanNotice(item.name) },
                        accent = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private fun formatInrRange(minInr: Int, maxInr: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(minInr)} – ₹${formatter.format(maxInr)}"
}
