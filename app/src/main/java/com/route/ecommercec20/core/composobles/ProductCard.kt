package com.route.ecommercec20.core.composobles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.route.ecommercec20.R
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.core.utils.PriceFormatter

@Composable
fun ProductCard(
    title: String,
    imageUrl: String,
    price: Double,
    rating: Double,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    priceAfterDiscount: Double? = null,
    isFavorite: Boolean = false,
    isAddingToCart: Boolean = false,
    cartQuantity: Int = 0,
    onIncrementCartClick: () -> Unit = onAddToCartClick,
    onDecrementCartClick: () -> Unit = {},
    onRemoveFromCartClick: () -> Unit = {},
    testTag: String? = null,
) {
    val hasDiscount = priceAfterDiscount != null && priceAfterDiscount > 0.0 && priceAfterDiscount < price
    val activePrice = if (hasDiscount) priceAfterDiscount else price
    val formattedActivePrice = remember(activePrice) { PriceFormatter.formatAmount(activePrice) }
    val formattedOriginalPrice = remember(price) { PriceFormatter.formatAmount(price) }
    val formattedRating = remember(rating) { PriceFormatter.formatRating(rating) }
    val placeholderPainter = ColorPainter(MaterialTheme.colorScheme.surfaceContainer)
    val context = LocalContext.current
    val imageRequest = remember(context, imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build()
    }

    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp),
            ) {
                AsyncImage(
                    model = imageRequest,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    placeholder = placeholderPainter,
                    error = placeholderPainter,
                    modifier = Modifier.fillMaxSize(),
                )
                FavoriteCircleButton(
                    isFavorite = isFavorite,
                    onClick = onFavoriteClick,
                    testTag = testTag?.let { "${it}_favorite" },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!subtitle.isNullOrBlank()) {
                    2.VerticalSpacing()
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                4.VerticalSpacing()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.product_price_egp, formattedActivePrice),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    if (hasDiscount) {
                        Text(
                            text = stringResource(R.string.product_price_egp, formattedOriginalPrice),
                            style = MaterialTheme.typography.labelMedium.copy(
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                2.VerticalSpacing()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.product_review_rating, formattedRating),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    if (cartQuantity <= 0) {
                        AddToCartCircleButton(
                            isLoading = isAddingToCart,
                            onClick = onAddToCartClick,
                            testTag = testTag?.let { "${it}_add_to_cart" },
                        )
                    } else {
                        InlineCartStepper(
                            quantity = cartQuantity,
                            onDecrementClick = onDecrementCartClick,
                            onIncrementClick = onIncrementCartClick,
                            onRemoveClick = onRemoveFromCartClick,
                            testTag = testTag,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddToCartCircleButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    testTag: String?,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(enabled = !isLoading, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_to_cart),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun InlineCartStepper(
    quantity: Int,
    onDecrementClick: () -> Unit,
    onIncrementClick: () -> Unit,
    onRemoveClick: () -> Unit,
    testTag: String?,
) {
    val isSingleItem = quantity <= 1
    val leadingIcon = if (isSingleItem) Icons.Outlined.DeleteOutline else Icons.Rounded.Remove
    val leadingCd = stringResource(
        if (isSingleItem) R.string.cd_remove_from_cart else R.string.cd_decrease_quantity,
    )
    val onLeadingClick = if (isSingleItem) onRemoveClick else onDecrementClick

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Row(
            modifier = Modifier.height(32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .then(if (testTag != null) Modifier.testTag("${testTag}_decrement") else Modifier)
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onLeadingClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = leadingCd,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }

            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1,
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .then(if (testTag != null) Modifier.testTag("${testTag}_quantity") else Modifier),
            )

            Box(
                modifier = Modifier
                    .then(if (testTag != null) Modifier.testTag("${testTag}_increment") else Modifier)
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onIncrementClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_increase_quantity),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductCard(
            title = "Nike Air Jordan Classic",
            imageUrl = "",
            price = 1500.0,
            rating = 4.8,
            onClick = {},
            onFavoriteClick = {},
            onAddToCartClick = {},
            modifier = Modifier
                .padding(16.dp)
                .width(176.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardInCartSinglePreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductCard(
            title = "Nike Air Jordan Classic",
            imageUrl = "",
            price = 1500.0,
            rating = 4.8,
            cartQuantity = 1,
            onClick = {},
            onFavoriteClick = {},
            onAddToCartClick = {},
            modifier = Modifier
                .padding(16.dp)
                .width(176.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardInCartMultiplePreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductCard(
            title = "Nike Air Jordan Classic",
            imageUrl = "",
            price = 1500.0,
            priceAfterDiscount = 1200.0,
            rating = 4.6,
            isFavorite = true,
            cartQuantity = 3,
            onClick = {},
            onFavoriteClick = {},
            onAddToCartClick = {},
            modifier = Modifier
                .padding(16.dp)
                .width(176.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardDiscountedFavoritePreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProductCard(
            title = "Nike Air Jordan Limited Edition",
            subtitle = "Nike shoes flexible for workouts and daily wear",
            imageUrl = "",
            price = 2000.0,
            priceAfterDiscount = 1200.0,
            rating = 4.6,
            isFavorite = true,
            onClick = {},
            onFavoriteClick = {},
            onAddToCartClick = {},
            modifier = Modifier
                .padding(16.dp)
                .width(176.dp),
        )
    }
}
