package com.route.ecommercec20.features.order.data.mapper

import com.google.gson.JsonElement
import com.route.ecommercec20.features.order.data.models.CartResponse
import com.route.ecommercec20.features.order.domain.entity.CartItem

fun CartResponse.toCartItems(): List<CartItem> {
    return (data?.products ?: emptyList()).mapNotNull { productDto ->
        if (productDto == null) return@mapNotNull null
        val productId = extractProductId(
            product = productDto.product,
            fallbackId = productDto.id,
        ) ?: return@mapNotNull null
        CartItem(
            id = productId,
            count = (productDto.count ?: 0).coerceAtLeast(0),
            price = (productDto.price?.toDouble() ?: 0.0).coerceAtLeast(0.0),
        )
    }
}

private fun extractProductId(
    product: JsonElement?,
    fallbackId: String?,
): String? {
    val extracted = when {
        product == null || product.isJsonNull -> null
        product.isJsonPrimitive && product.asJsonPrimitive.isString -> {
            product.asString.takeIf { it.isNotBlank() }
        }
        product.isJsonObject -> {
            val obj = product.asJsonObject
            val mongoId = obj.get("_id")
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString
                ?.takeIf { it.isNotBlank() }
            val plainId = obj.get("id")
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString
                ?.takeIf { it.isNotBlank() }
            mongoId ?: plainId
        }
        else -> null
    }
    return extracted ?: fallbackId?.takeIf { it.isNotBlank() }
}
