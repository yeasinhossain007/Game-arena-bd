package com.example.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NeonCyan

/**
 * Clean, modern shopping-cart icon with bold outlines and rounded edges
 * styled for GameArena BD's premium esports theme.
 */
@Composable
fun ModernCartIcon(
    modifier: Modifier = Modifier,
    tint: Color = NeonCyan,
    size: Dp = 20.dp,
    contentDescription: String? = "GameArena Shop"
) {
    Icon(
        painter = painterResource(id = R.drawable.ic_shopping_cart_modern),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}
