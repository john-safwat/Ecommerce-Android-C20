package com.route.ecommercec20.features.commerce.presentation.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory

internal val CategoryRailShape = RoundedCornerShape(topStart = 12.dp)

@Composable
internal fun CategoryRail(
    categories: List<Category>,
    selectedCategoryId: String?,
    onSelectCategory: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .widthIn(min = 120.dp, max = 137.dp)
            .fillMaxHeight()
            .clip(CategoryRailShape)
            .background(MaterialTheme.colorScheme.surfaceContainer, CategoryRailShape)
            .border(1.dp, MaterialTheme.colorScheme.outline, CategoryRailShape)
            .testTag("categories_rail"),
    ) {
        items(items = categories, key = { it.id }) { category ->
            CategoryRailItem(
                category = category,
                isSelected = category.id == selectedCategoryId,
                onClick = { onSelectCategory(category) },
            )
        }
    }
}

@Composable
internal fun CategoryRailItem(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.surface
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .testTag("categories_rail_item_${category.id}"),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 4.dp)
                    .width(7.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        Text(
            text = category.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        )
    }
}

@Composable
internal fun CategoryPromoBanner(
    category: Category,
    onShopNowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainer)
    val imageRequest = remember(context, category.image) {
        ImageRequest.Builder(context)
            .data(category.image)
            .crossfade(true)
            .build()
    }
    val scrimColor = MaterialTheme.colorScheme.scrim

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(MaterialTheme.shapes.medium)
            .testTag("categories_promo_banner"),
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = stringResource(id = R.string.cd_category_banner, category.name),
            contentScale = ContentScale.Crop,
            placeholder = placeholder,
            error = placeholder,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            scrimColor.copy(alpha = 0.62f),
                            scrimColor.copy(alpha = 0.18f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Button(
                onClick = onShopNowClick,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(34.dp)
                    .testTag("categories_shop_now_button"),
            ) {
                Text(
                    text = stringResource(id = R.string.categories_shop_now),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun SubcategoryGridTile(
    subCategory: SubCategory,
    fallbackImageUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resolvedUrl = subCategory.imageUrl?.takeIf { it.isNotBlank() } ?: fallbackImageUrl
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainer)
    val imageRequest = remember(context, resolvedUrl) {
        ImageRequest.Builder(context)
            .data(resolvedUrl)
            .crossfade(true)
            .build()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("categories_subcategory_tile_${subCategory.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = stringResource(id = R.string.cd_subcategory_item, subCategory.name),
            contentScale = ContentScale.Crop,
            placeholder = placeholder,
            error = placeholder,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.small)
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small),
        )
        6.VerticalSpacing()
        Text(
            text = subCategory.name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
