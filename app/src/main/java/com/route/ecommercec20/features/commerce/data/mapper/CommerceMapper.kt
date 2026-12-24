package com.route.ecommercec20.features.commerce.data.mapper

import com.route.ecommercec20.features.commerce.data.models.ProductDetailsResponse
import com.route.ecommercec20.features.commerce.domain.enitites.Product
import java.net.URI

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
