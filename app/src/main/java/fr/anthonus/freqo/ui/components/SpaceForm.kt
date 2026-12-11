package fr.anthonus.freqo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import fr.anthonus.freqo.data.model.Space

private val spaceColors = listOf("#3B82F6", "#10B981", "#F59E0B", "#EF4444", "#8B5CF6", "#EC4899")

@Composable
fun SpaceForm(
    space: Space,
    onSpaceChange: (Space) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Nouvel espace",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = space.name,
            onValueChange = { onSpaceChange(space.copy(name = it)) },
            label = { Text("Nom") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            spaceColors.forEach { hex ->
                val isSelected = space.colorHex == hex
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(hex.toColorInt()), CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape
                        )
                        .clickable { onSpaceChange(space.copy(colorHex = hex)) }
                )
            }
        }

        Button(
            onClick = onSave,
            enabled = space.name.isNotBlank(),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Créer")
        }
    }
}