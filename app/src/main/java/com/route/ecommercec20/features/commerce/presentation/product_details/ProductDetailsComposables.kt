package com.route.ecommercec20.features.commerce.presentation.product_details

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ImageNotSupported
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.FavoriteCircleButton
import com.route.ecommercec20.core.composobles.HorizontalSpacing
import com.route.ecommercec20.core.composobles.QuantityStepperPill
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.utils.PriceFormatter
import com.route.ecommercec20.features.commerce.domain.enitites.Product

private const val DESCRIPTION_COLLAPSED_LINES = 3

@Composable
internal fun ProductImageCarousel(
    productName: String,
    images: List<String>,
    isWishlisted: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val placeholderPainter = ColorPainter(MaterialTheme.colorScheme.surfaceContainer)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
            .testTag("product_details_carousel"),
    ) {
        if (images.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ImageNotSupported,
                    contentDescription = productName,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp),
                )
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { images.size })
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val imageRequest = remember(context, images[page]) {
                    ImageRequest.Builder(context)
                        .data(images[page])
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = imageRequest,
                    contentDescription = stringResource(
                        id = R.string.cd_product_image_slide,
                        productName,
                        page + 1,
                        images.size,
                    ),
                    contentScale = ContentScale.Fit,
                    placeholder = placeholderPainter,
                    error = placeholderPainter,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .testTag("product_details_image_$page"),
                )
            }

            if (images.size > 1) {
                PagerIndicators(
                    pageCount = images.size,
                    currentPage = pagerState.currentPage,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .testTag("product_details_pager_indicators"),
                )
            }
        }

        FavoriteCircleButton(
            isFavorite = isWishlisted,
            onClick = onFavoriteClick,
            testTag = "product_details_favorite_button",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
        )
    }
}

@Composable
private fun PagerIndicators(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 8.dp,
                label = "pager_indicator_width",
            )
            val color by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                label = "pager_indicator_color",
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (isSelected) Modifier
                        else Modifier.border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    ),
            )
        }
    }
}

@Composable
internal fun ProductTitlePriceSection(
    product: Product,
    modifier: Modifier = Modifier,
) {
    val formattedActivePrice = remember(product.effectivePrice) {
        PriceFormatter.formatAmount(product.effectivePrice)
    }
    val formattedOriginalPrice = remember(product.price) {
        PriceFormatter.formatAmount(product.price)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = product.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .testTag("product_details_title"),
        )
        12.HorizontalSpacing()
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = stringResource(id = R.string.product_price_egp, formattedActivePrice),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.testTag("product_details_price"),
            )
            if (product.hasDiscount) {
                2.VerticalSpacing()
                Text(
                    text = stringResource(id = R.string.product_price_egp, formattedOriginalPrice),
                    style = MaterialTheme.typography.labelMedium.copy(
                        textDecoration = TextDecoration.LineThrough,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.testTag("product_details_original_price"),
                )
            }
        }
    }
}

@Composable
internal fun ProductMetricsQuantityRow(
    product: Product,
    quantity: Int,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedSold = remember(product.sold) { PriceFormatter.formatCount(product.sold) }
    val formattedRating = remember(product.rating) { PriceFormatter.formatRating(product.rating) }
    val formattedRatingCount = remember(product.ratingsQuantity) {
        PriceFormatter.formatCount(product.ratingsQuantity.toLong())
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.testTag("product_details_sold_badge"),
        ) {
            Text(
                text = stringResource(id = R.string.product_details_sold_count, formattedSold),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        12.HorizontalSpacing()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.testTag("product_details_rating"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(16.dp),
            )
            4.HorizontalSpacing()
            Text(
                text = stringResource(
                    id = R.string.product_details_rating_summary,
                    formattedRating,
                    formattedRatingCount,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        QuantityStepperPill(
            quantity = quantity,
            canDecrement = canDecrement,
            canIncrement = canIncrement,
            enabled = product.isInStock,
            onDecrement = onDecrement,
            onIncrement = onIncrement,
            testTagPrefix = "product_details_quantity",
        )
    }
}

@Composable
internal fun ProductDescriptionSection(
    description: String,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var hasOverflow by remember(description) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
    ) {
        Text(
            text = stringResource(id = R.string.product_details_description),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        8.VerticalSpacing()
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (isExpanded) Int.MAX_VALUE else DESCRIPTION_COLLAPSED_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { layoutResult ->
                if (!isExpanded) {
                    hasOverflow = layoutResult.hasVisualOverflow
                }
            },
            modifier = Modifier.testTag("product_details_description_body"),
        )
        if (hasOverflow || isExpanded) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(role = Role.Button, onClick = onToggleExpanded)
                    .padding(end = 8.dp)
                    .testTag("product_details_description_toggle"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = stringResource(
                        id = if (isExpanded) {
                            R.string.product_details_read_less
                        } else {
                            R.string.product_details_read_more
                        },
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
