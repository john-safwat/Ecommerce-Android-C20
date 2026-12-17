package com.route.ecommercec20.features.wishlist.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.TabTemplatePlaceholder
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo

@Composable
fun WishlistView(
    searchQuery: String,
    modifier: Modifier = Modifier,
) {
    TabTemplatePlaceholder(
        icon = Icons.Outlined.FavoriteBorder,
        title = stringResource(id = R.string.tab_wishlist),
        subtitle = stringResource(id = R.string.tab_wishlist_placeholder_subtitle),
        searchQuery = searchQuery,
        modifier = modifier.testTag("screen_wishlist_tab"),
    )
}

@Preview(showBackground = true)
@Composable
private fun WishlistViewPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        WishlistView(searchQuery = "")
    }
}
