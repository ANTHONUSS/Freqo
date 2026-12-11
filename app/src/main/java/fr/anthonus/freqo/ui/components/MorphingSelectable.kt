package fr.anthonus.freqo.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// A circle that morphs into a squircle when selected
@Composable
fun MorphingSelectable(
    selected: Boolean,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) size * 0.3f else size / 2,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 4.dp else 1.5.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(color)
            .border(borderWidth.coerceAtLeast(0.dp), MaterialTheme.colorScheme.onSurface, shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        contentAlignment = Alignment.Center,
        content = content
    )
}