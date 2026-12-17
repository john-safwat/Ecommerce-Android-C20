package com.route.ecommercec20.core.composobles

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.R
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo

data class RouteNavItem(
    val id: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    val testTag: String,
)

@Composable
fun RouteBottomNavBar(
    items: List<RouteNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_bottom_nav"),
        color = MaterialTheme.colorScheme.primary,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(60.dp)
                .padding(horizontal = 16.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                RouteBottomNavTab(
                    item = item,
                    isSelected = index == selectedIndex,
                    onClick = { onItemSelected(index) },
                )
            }
        }
    }
}

@Composable
private fun RouteBottomNavTab(
    item: RouteNavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val label = stringResource(id = item.labelRes)
    val indicatorColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Transparent,
        label = "bottom_nav_indicator",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onPrimary
        },
        label = "bottom_nav_icon_tint",
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.Tab,
            )
            .semantics { contentDescription = label }
            .testTag(item.testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(indicatorColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

private val previewNavItems = listOf(
    RouteNavItem("HOME", R.string.tab_home, Icons.Outlined.Home, "tab_home"),
    RouteNavItem("CATEGORIES", R.string.tab_categories, Icons.Outlined.GridView, "tab_categories"),
    RouteNavItem("WISHLIST", R.string.tab_wishlist, Icons.Outlined.FavoriteBorder, "tab_wishlist"),
    RouteNavItem("PROFILE", R.string.tab_profile, Icons.Outlined.Person, "tab_profile"),
)

@Preview(showBackground = true, name = "Home Selected")
@Composable
private fun RouteBottomNavBarHomePreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        RouteBottomNavBar(
            items = previewNavItems,
            selectedIndex = 0,
            onItemSelected = {},
        )
    }
}

@Preview(showBackground = true, name = "Wishlist Selected")
@Composable
private fun RouteBottomNavBarWishlistPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        RouteBottomNavBar(
            items = previewNavItems,
            selectedIndex = 2,
            onItemSelected = {},
        )
    }
}
