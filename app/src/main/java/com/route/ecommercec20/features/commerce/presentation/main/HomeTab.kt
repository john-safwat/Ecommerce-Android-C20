package com.route.ecommercec20.features.commerce.presentation.main

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.RouteNavItem

enum class HomeTab(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
    val showsSearchHeader: Boolean = true,
) {
    HOME(
        labelRes = R.string.tab_home,
        icon = Icons.Outlined.Home,
        testTag = "tab_home",
    ),
    CATEGORIES(
        labelRes = R.string.tab_categories,
        icon = Icons.Outlined.GridView,
        testTag = "tab_categories",
    ),
    WISHLIST(
        labelRes = R.string.tab_wishlist,
        icon = Icons.Outlined.FavoriteBorder,
        testTag = "tab_wishlist",
    ),
    PROFILE(
        labelRes = R.string.tab_profile,
        icon = Icons.Outlined.Person,
        testTag = "tab_profile",
        showsSearchHeader = false,
    );

    fun toRouteNavItem(): RouteNavItem = RouteNavItem(
        id = name,
        labelRes = labelRes,
        icon = icon,
        testTag = testTag,
    )
}
