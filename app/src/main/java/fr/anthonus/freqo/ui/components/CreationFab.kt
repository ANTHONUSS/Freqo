package fr.anthonus.freqo.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import fr.anthonus.freqo.R
import fr.anthonus.freqo.ui.viewmodel.CreationType

@Composable
fun CreationFab(
    onCreate: (CreationType) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    // Back gesture closes the menu instead of leaving the screen
    BackHandler(enabled = expanded) { expanded = false }

    FloatingActionButtonMenu(
        expanded = expanded,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = { expanded = it }
            ) {
                Icon(
                    painter = painterResource(R.drawable.add),
                    contentDescription = "Créer",
                    modifier = Modifier
                        .animateIcon({ checkedProgress })
                        // "+" turns into "×" while the menu opens
                        .graphicsLayer { rotationZ = checkedProgress * 45f }
                )
            }
        }
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                expanded = false
                onCreate(CreationType.TASK)
            },
            text = { Text("Tâche") },
            icon = { Icon(painterResource(R.drawable.task_outlined), contentDescription = null) }
        )
        FloatingActionButtonMenuItem(
            onClick = {
                expanded = false
                onCreate(CreationType.SPACE)
            },
            text = { Text("Espace") },
            icon = { Icon(painterResource(R.drawable.space_outlined), contentDescription = null) }
        )
    }
}