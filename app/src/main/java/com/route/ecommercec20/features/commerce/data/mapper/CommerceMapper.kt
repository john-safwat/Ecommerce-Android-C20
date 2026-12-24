package com.route.ecommercec20.features.commerce.data.mapper

import com.route.ecommercec20.features.commerce.data.models.CategoriesResponse
import com.route.ecommercec20.features.commerce.data.models.ProductDetailsResponse
import com.route.ecommercec20.features.commerce.data.models.ProductsResponse
import com.route.ecommercec20.features.commerce.data.models.SubCategoriesResponse
import com.route.ecommercec20.features.commerce.domain.enitites.Category
import com.route.ecommercec20.features.commerce.domain.enitites.PaginatedProducts
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import com.route.ecommercec20.features.commerce.domain.enitites.SubCategory
import java.net.URI

private val WHITESPACE_REGEX = Regex("\\s+")

fun CategoriesResponse.toCategories(): List<Category> {
    return (data ?: listOf()).map { categoryDto ->
        Category(
            categoryDto?.id ?: "",
            categoryDto?.name ?: "",
            categoryDto?.image ?: ""
        )
    }
}

fun SubCategoriesResponse.toSubCategories(): List<SubCategory> {
    return (data ?: emptyList()).mapNotNull { dto ->
        val id = dto?.id?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        SubCategory(
            id = id,
            name = dto.name.orEmpty(),
            categoryId = dto.category.orEmpty(),
            imageUrl = dto.image?.takeIf { it.isNotBlank() },
        )
    }
}

fun ProductsResponse.toProducts(): List<Product> {
    return (data ?: emptyList()).mapNotNull { productDto ->
        val id = productDto?.id?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val cover = sanitizeImageUrl(productDto.imageCover).orEmpty()
        val gallery = buildOrderedImages(cover, productDto.images)
        Product(
            id = id,
            name = productDto.title.orEmpty().trim(),
            image = cover,
            price = productDto.price?.toDouble().safeNonNegative(),
            priceAfterDiscount = productDto.priceAfterDiscount?.toDouble().safeNonNegative(),
            rating = productDto.ratingsAverage.safeRating(),
            description = productDto.description.orEmpty().replace(WHITESPACE_REGEX, " ").trim(),
            images = gallery,
            ratingsQuantity = (productDto.ratingsQuantity ?: 0).coerceAtLeast(0),
            sold = (productDto.sold?.toLong() ?: 0L).coerceAtLeast(0L),
            quantityInStock = (productDto.quantity ?: 0).coerceAtLeast(0),
            categoryName = productDto.category?.name.orEmpty().trim(),
            brandName = productDto.brand?.name.orEmpty().trim(),
        )
    }
}

fun ProductDetailsResponse.toProduct(): Product? {
    val dto = data ?: return null
    val resolvedId = dto.id?.takeIf { it.isNotBlank() }
        ?: dto.mongoId?.takeIf { it.isNotBlank() }
        ?: return null
    val cover = sanitizeImageUrl(dto.imageCover).orEmpty()
    val gallery = buildOrderedImages(cover, dto.images)
    val normalizedDescription = normalizeDescription(dto.description)

    return Product(
        id = resolvedId,
        name = dto.title.orEmpty().trim(),
        image = cover,
        price = dto.price.safeNonNegative(),
        priceAfterDiscount = dto.priceAfterDiscount.safeNonNegative(),
        rating = dto.ratingsAverage.safeRating(),
        description = normalizedDescription,
        images = gallery,
        ratingsQuantity = (dto.ratingsQuantity ?: 0).coerceAtLeast(0),
        sold = (dto.sold ?: 0L).coerceAtLeast(0L),
        quantityInStock = (dto.quantity ?: 0).coerceAtLeast(0),
        categoryName = dto.category?.name.orEmpty().trim(),
        brandName = dto.brand?.name.orEmpty().trim(),
    )
}

fun ProductsResponse.toPaginatedProducts(): PaginatedProducts {
    val currentPage = metadata?.currentPage?.coerceAtLeast(1) ?: 1
    val numberOfPages = metadata?.numberOfPages?.coerceAtLeast(1) ?: currentPage
    return PaginatedProducts(
        products = toProducts(),
        currentPage = currentPage,
        numberOfPages = numberOfPages,
        nextPage = metadata?.nextPage,
    )
}

private fun buildOrderedImages(
    imageCover: String,
    images: List<String?>?,
): List<String> = buildList {
    sanitizeImageUrl(imageCover)?.let(::add)
    images.orEmpty().forEach { url ->
        sanitizeImageUrl(url)?.let(::add)
    }
}.distinct()

private fun sanitizeImageUrl(raw: String?): String? {
    val candidate = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
    val hasValidScheme = uri.scheme.equals("https", ignoreCase = true)
    val hasValidHost = !uri.host.isNullOrBlank()
    return candidate.takeIf { hasValidScheme && hasValidHost }
}

private fun Double?.safeNonNegative(): Double =
    this?.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0

private fun Double?.safeRating(): Double =
    this?.takeIf { it.isFinite() }?.coerceIn(0.0, 5.0) ?: 0.0

private fun normalizeDescription(raw: String?): String = raw
    .orEmpty()
    .replace("\t", ": ")
    .lines()
    .joinToString(separator = "\n") { it.trim() }
    .trim()