package com.learn.imajireborn.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.learn.imajireborn.ui.theme.VividOrange

@Composable
fun ImajiSectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = VividOrange,
        style = MaterialTheme.typography.titleLarge
    )
}