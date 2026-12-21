package com.route.ecommercec20.features.commerce.presentation.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.RouteBottomNavBar
import com.route.ecommercec20.core.composobles.RouteBrandHeader
import com.route.ecommercec20.core.composobles.TabTemplatePlaceholder
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainShellView(
    homeContent: @Composable (searchQuery: String, onViewAllCategories: () -> Unit) -> Unit,
    categoriesContent: @Composable (searchQuery: String) -> Unit,
    wishlistContent: @Composable (searchQuery: String) -> Unit,
    profileContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    cartItemCount: Int = 0,
    onCartClick: (() -> Unit)? = null,
    onSearchSubmit: ((String) -> Unit)? = null,
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.HOME) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val saveableStateHolder = rememberSaveableStateHolder()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val resources = LocalResources.current
    val cartComingSoonMessage = stringResource(id = R.string.home_cart_coming_soon)
    val navItems = remember { HomeTab.entries.map { it.toRouteNavItem() } }

    BackHandler(enabled = selectedTab != HomeTab.HOME) {
        selectedTab = HomeTab.HOME
    }

    val handleCartClick: () -> Unit = {
        if (onCartClick != null) {
            onCartClick()
        } else {
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message = cartComingSoonMessage)
            }
        }
    }

    val handleSearchSubmit: (String) -> Unit = { query ->
        val trimmed = query.trim()
        if (onSearchSubmit != null) {
            onSearchSubmit(trimmed)
        } else if (trimmed.isNotEmpty()) {
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = resources.getString(R.string.home_search_submitted, trimmed),
                )
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AnimatedVisibility(visible = selectedTab.showsSearchHeader) {
                RouteBrandHeader(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSearchSubmit = handleSearchSubmit,
                    onCartClick = handleCartClick,
                    cartItemCount = cartItemCount,
                )
            }
        },
        bottomBar = {
            RouteBottomNavBar(
                items = navItems,
                selectedIndex = selectedTab.ordinal,
                onItemSelected = { index -> selectedTab = HomeTab.entries[index] },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            saveableStateHolder.SaveableStateProvider(key = selectedTab.name) {
                when (selectedTab) {
                    HomeTab.HOME -> homeContent(searchQuery) { selectedTab = HomeTab.CATEGORIES }
                    HomeTab.CATEGORIES -> categoriesContent(searchQuery)
                    HomeTab.WISHLIST -> wishlistContent(searchQuery)
                    HomeTab.PROFILE -> profileContent()
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MainShellViewPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        MainShellView(
            homeContent = { query, _ ->
                TabTemplatePlaceholder(
                    icon = Icons.Outlined.Home,
                    title = stringResource(id = R.string.tab_home),
                    subtitle = stringResource(id = R.string.tab_home_placeholder_subtitle),
                    searchQuery = query,
                )
            },
            categoriesContent = {},
            wishlistContent = {},
            profileContent = {},
            cartItemCount = 2,
        )
    }
}
