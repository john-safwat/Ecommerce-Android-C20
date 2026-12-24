package com.route.ecommercec20.features.commerce.presentation.product_details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.R
import com.route.ecommercec20.core.composobles.HorizontalSpacing
import com.route.ecommercec20.core.composobles.VerticalSpacing
import com.route.ecommercec20.core.composobles.shimmer.shimmerEffect

@Composable
internal fun ProductDetailsLoadingShimmer(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("product_details_loading_shimmer"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(MaterialTheme.shapes.large)
                .shimmerEffect(),
        )
        20.VerticalSpacing()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(22.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .shimmerEffect(),
            )
            24.HorizontalSpacing()
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(22.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .shimmerEffect(),
            )
        }
        16.VerticalSpacing()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(36.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .shimmerEffect(),
            )
            12.HorizontalSpacing()
            Box(
                modifier = Modifier
                    .width(84.dp)
                    .height(20.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .shimmerEffect(),
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(122.dp)
                    .height(42.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .shimmerEffect(),
            )
        }
        24.VerticalSpacing()
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(20.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .shimmerEffect(),
        )
        12.VerticalSpacing()
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (index == 2) 0.72f else 1f)
                    .height(14.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .shimmerEffect(),
            )
            8.VerticalSpacing()
        }
    }
}

@Composable
internal fun ProductDetailsErrorView(
    message: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("product_details_error_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
        )
        12.VerticalSpacing()
        Text(
            text = stringResource(id = R.string.product_details_error_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (!message.isNullOrBlank()) {
            6.VerticalSpacing()
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        16.VerticalSpacing()
        Button(
            onClick = onRetry,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("product_details_retry_button"),
        ) {
            Text(text = stringResource(id = R.string.common_retry))
        }
    }
}
