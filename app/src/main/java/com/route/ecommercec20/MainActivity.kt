package com.route.ecommercec20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.route.ecommercec20.core.routes.HomeRoute
import com.route.ecommercec20.core.routes.LoginRoute
import com.route.ecommercec20.core.routes.ProductDetailsRoute
import com.route.ecommercec20.core.routes.ProductListRoute
import com.route.ecommercec20.core.routes.RegisterRoute
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo
import com.route.ecommercec20.features.auth.presentation.login.LoginView
import com.route.ecommercec20.features.auth.presentation.register.RegisterView
import com.route.ecommercec20.features.commerce.presentation.categories.CategoriesView
import com.route.ecommercec20.features.commerce.presentation.home.HomeView
import com.route.ecommercec20.features.commerce.presentation.main.MainShellView
import com.route.ecommercec20.features.commerce.presentation.product_details.ProductDetailsView
import com.route.ecommercec20.features.commerce.presentation.product_list.ProductListView
import com.route.ecommercec20.features.profile.presentation.ProfileView
import com.route.ecommercec20.features.wishlist.presentation.WishlistView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes
    ) {
        NavHost(
            navController = navController,
            startDestination = LoginRoute
        ) {
            composable<LoginRoute> {
                LoginView(
                    onRegisterNav = { navController.navigate(RegisterRoute) },
                    onHomeNav = {
                        navController.navigate(HomeRoute) {
                            popUpTo<LoginRoute> { inclusive = true }
                        }
                    }
                )
            }
            composable<RegisterRoute> {
                RegisterView(
                    onLoginNav = { navController.popBackStack() }
                )
            }
            composable<HomeRoute> {
                MainShellView(
                    homeContent = { searchQuery, onViewAllCategories ->
                        HomeView(
                            searchQuery = searchQuery,
                            onViewAllCategories = onViewAllCategories,
                            onCategoryClick = { category ->
                                navController.navigate(
                                    ProductListRoute(
                                        categoryId = category.id,
                                        title = category.name,
                                    ),
                                )
                            },
                            onProductClick = { productId ->
                                navController.navigate(ProductDetailsRoute(productId))
                            },
                        )
                    },
                    categoriesContent = { searchQuery ->
                        CategoriesView(
                            searchQuery = searchQuery,
                            onCategoryShopNow = { category ->
                                navController.navigate(
                                    ProductListRoute(
                                        categoryId = category.id,
                                        title = category.name,
                                    ),
                                )
                            },
                            onSubCategoryClick = { subCategory ->
                                navController.navigate(
                                    ProductListRoute(
                                        categoryId = subCategory.categoryId,
                                        subCategoryId = subCategory.id,
                                        title = subCategory.name,
                                    ),
                                )
                            },
                        )
                    },
                    wishlistContent = { searchQuery -> WishlistView(searchQuery = searchQuery) },
                    profileContent = { ProfileView() },
                )
            }
            composable<ProductListRoute> {
                ProductListView(
                    onBackClick = { navController.popBackStack() },
                    onProductClick = { productId ->
                        navController.navigate(ProductDetailsRoute(productId))
                    },
                )
            }
            composable<ProductDetailsRoute> {
                ProductDetailsView(
                    onBackClick = { navController.navigateUp() },
                )
            }
        }
    }
}
