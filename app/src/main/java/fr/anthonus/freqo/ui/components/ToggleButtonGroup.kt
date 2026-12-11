package fr.anthonus.freqo.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// Expressive standard button group: the pressed button widens, its neighbors shrink.
// isChecked decides which buttons are on, so it works for one choice or several
@Composable
fun <T> ToggleButtonGroup(
    options: List<T>,
    isChecked: (T) -> Boolean,
    label: (T) -> String,
    onClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    colors: @Composable (T) -> ToggleButtonColors = { ToggleButtonDefaults.colors() }
) {
    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = modifier.fillMaxWidth()
    ) {
        options.forEach { option ->
            customItem(
                buttonGroupContent = {
                    val interactionSource = remember { MutableInteractionSource() }
                    ToggleButton(
                        checked = isChecked(option),
                        onCheckedChange = { onClick(option) },
                        interactionSource = interactionSource,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = colors(option),
                        modifier = Modifier
                            .weight(1f)
                            .animateWidth(interactionSource, compressionLimit = 8.dp)
                    ) {
                        Text(label(option), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text(label(option)) },
                        onClick = {
                            onClick(option)
                            menuState.dismiss()
                        }
                    )
                }
            )
        }
    }
}