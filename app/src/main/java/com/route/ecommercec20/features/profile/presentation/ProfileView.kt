package com.route.ecommercec20.features.profile.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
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
fun ProfileView(
    modifier: Modifier = Modifier,
) {
    TabTemplatePlaceholder(
        icon = Icons.Outlined.Person,
        title = stringResource(id = R.string.tab_profile),
        subtitle = stringResource(id = R.string.tab_profile_placeholder_subtitle),
        modifier = modifier.testTag("screen_profile_tab"),
    )
}

@Preview(showBackground = true)
@Composable
private fun ProfileViewPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        ProfileView()
    }
}
