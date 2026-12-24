package com.route.ecommercec20.features.commerce.domain.repo

import com.route.ecommercec20.core.network.Results
import com.route.ecommercec20.features.commerce.domain.enitites.Product

interface CommerceRepo {

    suspend fun getProductDetails(productId: String): Results<Product>
}
