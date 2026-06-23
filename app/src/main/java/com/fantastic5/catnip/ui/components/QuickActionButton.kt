package com.fantastic5.catnip.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun QuickActionButton(
    text: String,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.secondary,
            contentColor = scheme.onSecondary
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(text)
    }
}