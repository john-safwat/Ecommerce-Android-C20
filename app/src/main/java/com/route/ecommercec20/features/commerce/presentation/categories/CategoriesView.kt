package com.route.ecommercec20.features.commerce.presentation.categories

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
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
fun CategoriesView(
    searchQuery: String,
    modifier: Modifier = Modifier,
) {
    TabTemplatePlaceholder(
        icon = Icons.Outlined.GridView,
        title = stringResource(id = R.string.tab_categories),
        subtitle = stringResource(id = R.string.tab_categories_placeholder_subtitle),
        searchQuery = searchQuery,
        modifier = modifier.testTag("screen_categories_tab"),
    )
}

@Preview(showBackground = true)
@Composable
private fun CategoriesViewPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        CategoriesView(searchQuery = "")
    }
}
