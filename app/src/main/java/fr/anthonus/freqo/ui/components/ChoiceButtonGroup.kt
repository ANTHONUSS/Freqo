package fr.anthonus.freqo.ui.components

import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// ToggleButtonGroup with exactly one choice
@Composable
fun <T> ChoiceButtonGroup(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    colors: @Composable (T) -> ToggleButtonColors = { ToggleButtonDefaults.colors() }
) {
    ToggleButtonGroup(
        options = options,
        isChecked = { it == selected },
        label = label,
        onClick = onSelect,
        modifier = modifier,
        colors = colors
    )
}