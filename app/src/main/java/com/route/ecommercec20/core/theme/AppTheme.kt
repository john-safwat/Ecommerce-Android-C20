package com.route.ecommercec20.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.unit.dp

object AppTheme {
    val ColorScheme = lightColorScheme(
        primary = AppColors.MAIN,
        onPrimary = AppColors.WHITE,
        primaryContainer = AppColors.PRIMARY_CONTAINER,
        onPrimaryContainer = AppColors.MAIN,
        inversePrimary = AppColors.INVERSE_PRIMARY,

        secondary = AppColors.TEXT,
        onSecondary = AppColors.WHITE,
        secondaryContainer = AppColors.SECONDARY_CONTAINER,
        onSecondaryContainer = AppColors.TEXT,

        tertiary = AppColors.STAR,
        onTertiary = AppColors.TEXT,
        tertiaryContainer = AppColors.STAR_CONTAINER,
        onTertiaryContainer = AppColors.TEXT,

        background = AppColors.WHITE,
        onBackground = AppColors.TEXT,

        surface = AppColors.WHITE,
        onSurface = AppColors.TEXT,
        surfaceVariant = AppColors.SURFACE_CONTAINER,
        onSurfaceVariant = AppColors.DESCRIPTION,
        surfaceTint = AppColors.MAIN,

        inverseSurface = AppColors.TEXT,
        inverseOnSurface = AppColors.WHITE,

        error = AppColors.ERROR,
        onError = AppColors.WHITE,
        errorContainer = AppColors.ERROR_CONTAINER,
        onErrorContainer = AppColors.ON_ERROR_CONTAINER,

        outline = AppColors.STROK,
        outlineVariant = AppColors.MAIN.copy(alpha = 0.15f),
        scrim = AppColors.BLACK,

        surfaceBright = AppColors.WHITE,
        surfaceDim = AppColors.SURFACE_DIM,
        surfaceContainerLowest = AppColors.WHITE,
        surfaceContainerLow = AppColors.SURFACE_CONTAINER_LOW,
        surfaceContainer = AppColors.SURFACE_CONTAINER,
        surfaceContainerHigh = AppColors.SURFACE_CONTAINER_HIGH,
        surfaceContainerHighest = AppColors.SURFACE_CONTAINER_HIGHEST,
    )
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(size = 4.dp),
        small = RoundedCornerShape(size = 8.dp),
        medium = RoundedCornerShape(size = 12.dp),
        large = RoundedCornerShape(size = 16.dp),
        extraLarge = RoundedCornerShape(size = 24.dp),
    )
}