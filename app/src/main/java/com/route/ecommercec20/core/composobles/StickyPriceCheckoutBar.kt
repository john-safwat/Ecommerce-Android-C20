package com.route.ecommercec20.core.composobles

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo

@Composable
fun StickyPriceCheckoutBar(
    totalLabel: String,
    formattedTotalPrice: String,
    ctaLabel: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    priceTestTag: String? = null,
    ctaTestTag: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = totalLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                2.VerticalSpacing()
                Text(
                    text = formattedTotalPrice,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (priceTestTag != null) Modifier.testTag(priceTestTag) else Modifier,
                )
            }

            24.HorizontalSpacing()

            Button(
                onClick = onCtaClick,
                enabled = enabled && !isLoading,
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.outline,
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .then(if (ctaTestTag != null) Modifier.testTag(ctaTestTag) else Modifier),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        12.HorizontalSpacing()
                    }
                    Text(
                        text = ctaLabel,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Active")
@Composable
private fun StickyPriceCheckoutBarPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        StickyPriceCheckoutBar(
            totalLabel = "Total price",
            formattedTotalPrice = "EGP 3,500",
            ctaLabel = "Add to cart",
            onCtaClick = {},
            leadingIcon = Icons.Outlined.AddShoppingCart,
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun StickyPriceCheckoutBarLoadingPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        StickyPriceCheckoutBar(
            totalLabel = "Total price",
            formattedTotalPrice = "EGP 3,500",
            ctaLabel = "Add to cart",
            onCtaClick = {},
            isLoading = true,
        )
    }
}

@Preview(showBackground = true, name = "Out Of Stock")
@Composable
private fun StickyPriceCheckoutBarDisabledPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        StickyPriceCheckoutBar(
            totalLabel = "Total price",
            formattedTotalPrice = "EGP 3,500",
            ctaLabel = "Out of stock",
            onCtaClick = {},
            enabled = false,
        )
    }
}
