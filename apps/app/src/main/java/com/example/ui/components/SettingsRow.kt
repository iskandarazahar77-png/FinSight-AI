package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Danger
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Typography

@Composable
fun SettingsRow(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)? = null,
    isDestructive: Boolean = false,
    valueText: String? = null,
    showChevron: Boolean = true,
    enabled: Boolean = true,
    showDivider: Boolean = true
) {
    val contentColor = if (isDestructive) Danger else if (enabled) Color.White else Neutral400

    ColumnWrapper(showDivider = showDivider) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable(enabled = enabled && onClick != null, onClick = { onClick?.invoke() })
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDestructive) Danger else Neutral400,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = label,
                    style = Typography.bodyLarge.copy(
                        fontWeight = if (isDestructive) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor
                    )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (valueText != null) {
                    Text(
                        text = valueText,
                        style = Typography.bodyMedium.copy(color = Neutral400)
                    )
                }
                
                if (showChevron && onClick != null && enabled) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Neutral400,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnWrapper(showDivider: Boolean, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Column {
        content()
        if (showDivider) {
            HorizontalDivider(color = Neutral800, thickness = 1.dp, modifier = Modifier.padding(start = 56.dp))
        }
    }
}
