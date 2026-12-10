package com.route.ecommercec20.core.composobles

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun Int.VerticalSpacing() = Spacer(Modifier.height(this.dp))

@Composable
fun Int.HorizontalSpacing() = Spacer(Modifier.width(this.dp))

@Composable
fun Int.Spacing() = Spacer(Modifier.width(this.dp).height(this.dp))