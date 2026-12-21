package com.route.ecommercec20.features.commerce.presentation.home.sections_factory

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.composobles.shimmer.shimmerEffect
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection

class CategoriesHomeFactoryImpl(
    private val onViewAllClick: () -> Unit = {},
    private val onCategoryClick: (Category) -> Unit = {},
    private val onRetryClick: () -> Unit = {},
) : HomeSectionsFactory<HomeSection.CategoriesSection> {
    override val sectionClass = HomeSection.CategoriesSection::class.java

    @Composable
    override fun BuildSuccess(section: HomeSection.CategoriesSection?) {
        val categories = section?.data.orEmpty()
        if (categories.isEmpty()) return

        Column(modifier = Modifier.fillMaxWidth()) {
            CategoriesSectionHeader(onViewAllClick = onViewAllClick)

            4.VerticalSpacing()

            LazyHorizontalGrid(
                rows = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = categories,
                    key = { it.id },
                ) { category ->
                    CategoryGridItem(
                        category = category,
                        onClick = { onCategoryClick(category) },
                    )
                }
            }
        }
    }

    @Composable
    override fun BuildError(section: HomeSection.CategoriesSection?) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CategoriesSectionHeader(onViewAllClick = onViewAllClick)
            8.VerticalSpacing()
            HomeSectionErrorCard(
                onRetryClick = onRetryClick,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }

    @Composable
    override fun BuildLoading(section: HomeSection.CategoriesSection?) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(22.dp)
                        .clip(MaterialTheme.shapes.small)
                        .shimmerEffect(),
                )
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(16.dp)
                        .clip(MaterialTheme.shapes.small)
                        .shimmerEffect(),
                )
            }

            8.VerticalSpacing()

            LazyHorizontalGrid(
                rows = GridCells.Fixed(2),
                userScrollEnabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(count = 8) {
                    Column(
                        modifier = Modifier.width(80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .shimmerEffect(),
                        )
                        8.VerticalSpacing()
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(12.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .shimmerEffect(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesSectionHeader(onViewAllClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(id = R.string.home_categories_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(onClick = onViewAllClick)
                .padding(horizontal = 8.dp)
                .testTag("home_categories_view_all"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(id = R.string.home_view_all),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun CategoryGridItem(
    category: Category,
    onClick: () -> Unit,
) {
    val placeholderPainter = ColorPainter(MaterialTheme.colorScheme.surfaceContainer)
    val context = LocalContext.current
    val imageRequest = remember(context, category.image) {
        ImageRequest.Builder(context)
            .data(category.image)
            .crossfade(true)
            .build()
    }

    Column(
        modifier = Modifier
            .width(80.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("home_category_${category.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = category.name,
            contentScale = ContentScale.Crop,
            placeholder = placeholderPainter,
            error = placeholderPainter,
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        )
        6.VerticalSpacing()
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
