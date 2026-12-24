package com.route.ecommercec20.core.composobles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.route.ecommercec20.R
import com.route.ecommercec20.core.theme.AppTheme
import com.route.ecommercec20.core.theme.AppTypo

@Composable
fun QuantityStepperPill(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrement: Boolean = quantity > 1,
    canIncrement: Boolean = true,
    enabled: Boolean = true,
    testTagPrefix: String? = null,
) {
    val decrementEnabled = enabled && canDecrement
    val incrementEnabled = enabled && canIncrement

    Box(
        modifier = modifier
            .widthIn(min = 122.dp)
            .alpha(if (enabled) 1f else 0.5f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(vertical = 3.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.extraLarge,
                ),
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(48.dp),
        ) {
            IconButton(
                onClick = onDecrement,
                enabled = decrementEnabled,
                modifier = Modifier
                    .size(48.dp)
                    .then(
                        if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_decrement")
                        else Modifier,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.RemoveCircleOutline,
                    contentDescription = stringResource(id = R.string.cd_decrease_quantity),
                    tint = MaterialTheme.colorScheme.onPrimary.copy(
                        alpha = if (decrementEnabled) 1f else 0.45f,
                    ),
                    modifier = Modifier.size(22.dp),
                )
            }

            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(min = 24.dp)
                    .then(
                        if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_value")
                        else Modifier,
                    ),
            )

            IconButton(
                onClick = onIncrement,
                enabled = incrementEnabled,
                modifier = Modifier
                    .size(48.dp)
                    .then(
                        if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_increment")
                        else Modifier,
                    ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddCircleOutline,
                    contentDescription = stringResource(id = R.string.cd_increase_quantity),
                    tint = MaterialTheme.colorScheme.onPrimary.copy(
                        alpha = if (incrementEnabled) 1f else 0.45f,
                    ),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Enabled")
@Composable
private fun QuantityStepperPillPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        QuantityStepperPill(
            quantity = 2,
            onDecrement = {},
            onIncrement = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, name = "Min Bound & Disabled")
@Composable
private fun QuantityStepperPillDisabledPreview() {
    MaterialTheme(
        colorScheme = AppTheme.ColorScheme,
        typography = AppTypo(),
        shapes = AppTheme.shapes,
    ) {
        QuantityStepperPill(
            quantity = 1,
            onDecrement = {},
            onIncrement = {},
            canDecrement = false,
            canIncrement = false,
            enabled = false,
            modifier = Modifier.padding(16.dp),
        )
    }
}
