package com.styropyr0.prismaltest

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.components.PrismalGlassMenu
import com.styropyr0.prismal.components.PrismalGlassMenuDivider
import com.styropyr0.prismal.components.PrismalGlassMenuItem
import com.styropyr0.prismal.components.prismalMenuAnchor

@Composable
fun IosGlassDropdownRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    screenBackdrop: PrismalBackdrop,
    params: GlassPlaygroundParams,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }

    Box(modifier.fillMaxWidth()) {
        IosListRow(
            title = title,
            showChevron = true,
            onClick = { expanded = true },
            modifier = Modifier.prismalMenuAnchor { anchorBounds = it },
        )

        PrismalGlassMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            anchorBounds = anchorBounds,
            backdrop = screenBackdrop,
            cornerRadius = params.cornerRadiusDp.dp,
            specular = params.specularProvider(),
        ) {
            options.forEachIndexed { index, label ->
                if (index > 0) PrismalGlassMenuDivider()
                PrismalGlassMenuItem(
                    text = label,
                    textStyle = IosTheme.menuItem,
                    selected = index == selectedIndex,
                    onClick = {
                        onSelected(index)
                        expanded = false
                    },
                )
            }
        }
    }
}
