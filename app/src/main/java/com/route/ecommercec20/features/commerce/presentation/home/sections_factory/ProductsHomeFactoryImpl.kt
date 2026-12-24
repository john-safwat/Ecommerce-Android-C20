package com.route.ecommercec20.features.commerce.presentation.home.sections_factory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.core.composobles.ProductCard
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.composobles.shimmer.shimmerEffect
import com.route.ecommercec20.features.commerce.domain.enitites.HomeSection
import com.route.ecommercec20.features.commerce.domain.enitites.Product

class ProductsHomeFactoryImpl(
    private val favoriteProductIds: Set<String> = emptySet(),
    private val cartQuantities: Map<String, Int> = emptyMap(),
    private val onProductClick: (Product) -> Unit = {},
    private val onFavoriteClick: (Product) -> Unit = {},
    private val onAddToCartClick: (Product) -> Unit = {},
    private val onIncrementCartClick: (Product) -> Unit = onAddToCartClick,
    private val onDecrementCartClick: (Product) -> Unit = {},
    private val onRemoveFromCartClick: (Product) -> Unit = {},
    private val onRetryClick: () -> Unit = {},
) : HomeSectionsFactory<HomeSection.ProductsSection> {
    override val sectionClass = HomeSection.ProductsSection::class.java

    @Composable
    override fun BuildSuccess(section: HomeSection.ProductsSection?) {
        val products = section?.data.orEmpty()
        if (products.isEmpty()) return

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = section?.title.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            12.VerticalSpacing()

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(
                    items = products,
                    key = { it.id },
                ) { product ->
                    ProductCard(
                        title = product.name,
                        imageUrl = product.image,
                        price = product.price,
                        priceAfterDiscount = product.priceAfterDiscount
                            .takeIf { it > 0.0 && it < product.price },
                        rating = product.rating,
                        isFavorite = product.id in favoriteProductIds,
                        cartQuantity = cartQuantities[product.id] ?: 0,
                        onClick = { onProductClick(product) },
                        onFavoriteClick = { onFavoriteClick(product) },
                        onAddToCartClick = { onAddToCartClick(product) },
                        onIncrementCartClick = { onIncrementCartClick(product) },
                        onDecrementCartClick = { onDecrementCartClick(product) },
                        onRemoveFromCartClick = { onRemoveFromCartClick(product) },
                        testTag = "home_product_${product.id}",
                        modifier = Modifier.width(176.dp),
                    )
                }
            }
        }
    }

    @Composable
    override fun BuildError(section: HomeSection.ProductsSection?) {
        HomeSectionErrorCard(
            onRetryClick = onRetryClick,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }

    @Composable
    override fun BuildLoading(section: HomeSection.ProductsSection?) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(140.dp)
                    .height(22.dp)
                    .clip(MaterialTheme.shapes.small)
                    .shimmerEffect(),
            )

            12.VerticalSpacing()

            LazyRow(
                userScrollEnabled = false,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(count = 3) {
                    Box(
                        modifier = Modifier
                            .width(176.dp)
                            .height(228.dp)
                            .clip(MaterialTheme.shapes.large)
                            .shimmerEffect(),
                    )
                }
            }
        }
    }
}
