package com.fantastic5.catnip.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fantastic5.catnip.ui.theme.FontColor

@Composable
fun DrawerMenuItem(
    text: String,
    imageRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    customBackground: Color? = null,
    customContent: Color? = null
) {
    // Your colors
    val backgroundColor = customBackground ?: if (isSelected) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)   // highlight
    } else {
        MaterialTheme.colorScheme.primary                           // #c8b6e6
    }

    val contentColor = customContent ?: FontColor // #f9f1ba

    NavigationDrawerItem(
        selected = isSelected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Color.Transparent,
            unselectedContainerColor = Color.Transparent
        ),
        label = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(backgroundColor)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = imageRes),
                    contentDescription = text,
                    modifier = Modifier.size(26.dp),
                    tint = contentColor // 👈 icon matches text
                )

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = text,
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor
                )
            }
        }
    )
}