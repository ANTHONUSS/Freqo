package fr.anthonus.freqo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.anthonus.freqo.data.model.Frequency
import fr.anthonus.freqo.data.model.Priority
import fr.anthonus.freqo.data.model.RecurrenceRule
import fr.anthonus.freqo.data.model.Task
import fr.anthonus.freqo.domain.recurrence.RuleError
import fr.anthonus.freqo.ui.theme.PriorityHighDark
import fr.anthonus.freqo.ui.theme.PriorityHighLight
import fr.anthonus.freqo.ui.theme.PriorityLowDark
import fr.anthonus.freqo.ui.theme.PriorityLowLight
import fr.anthonus.freqo.ui.theme.PriorityMediumDark
import fr.anthonus.freqo.ui.theme.PriorityMediumLight

private val weekDays = listOf(
    "MO" to "L",
    "TU" to "M",
    "WE" to "M",
    "TH" to "J",
    "FR" to "V",
    "SA" to "S",
    "SU" to "D"
)

@Composable
fun TaskForm(
    task: Task,
    ruleErrors: List<RuleError>,
    onTaskChange: (Task) -> Unit,
    onSave: () -> Unit
) {
    var isRecurrenceStep by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isRecurrenceStep) "Récurrence" else "Nouvelle tâche",
            style = MaterialTheme.typography.headlineSmall
        )

        AnimatedContent(
            targetState = isRecurrenceStep,
            // Makes the sheet grow or shrink with an expressive spring
            modifier = Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
        ) { showRecurrence ->
            if (showRecurrence) {
                RecurrenceStep(
                    rule = task.rule,
                    ruleErrors = ruleErrors,
                    onRuleChange = { onTaskChange(task.copy(rule = it)) }
                )
            } else {
                InfoStep(task = task, onTaskChange = onTaskChange)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (isRecurrenceStep) {
                TextButton(onClick = { isRecurrenceStep = false }) { Text("Retour") }
                Button(onClick = onSave, enabled = ruleErrors.isEmpty()) { Text("Créer") }
            } else {
                Row {}
                Button(
                    onClick = { isRecurrenceStep = true },
                    enabled = task.title.isNotBlank()
                ) {
                    Text("Suivant")
                }
            }
        }
    }
}

@Composable
private fun InfoStep(
    task: Task,
    onTaskChange: (Task) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = task.title,
            onValueChange = { onTaskChange(task.copy(title = it)) },
            label = { Text("Titre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Priorité", style = MaterialTheme.typography.labelLarge)
        PrioritySelector(
            selected = task.priority,
            onSelect = { onTaskChange(task.copy(priority = it)) }
        )

        OutlinedTextField(
            value = task.description ?: "",
            onValueChange = { onTaskChange(task.copy(description = it.ifBlank { null })) },
            label = { Text("Description (optionnelle)") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PrioritySelector(
    selected: Priority,
    onSelect: (Priority) -> Unit
) {
    // Expressive standard button group: the pressed button widens, its neighbors shrink
    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Priority.entries.forEach { priority ->
            val label = when (priority) {
                Priority.NONE -> "Aucune"
                Priority.LOW -> "Basse"
                Priority.MEDIUM -> "Moyenne"
                Priority.HIGH -> "Haute"
            }

            customItem(
                buttonGroupContent = {
                    val interactionSource = remember { MutableInteractionSource() }
                    val isDark = isSystemInDarkTheme()
                    val checkedColor = when (priority) {
                        Priority.NONE -> null
                        Priority.LOW -> if (isDark) PriorityLowDark else PriorityLowLight
                        Priority.MEDIUM -> if (isDark) PriorityMediumDark else PriorityMediumLight
                        Priority.HIGH -> if (isDark) PriorityHighDark else PriorityHighLight
                    }
                    ToggleButton(
                        checked = priority == selected,
                        onCheckedChange = { onSelect(priority) },
                        interactionSource = interactionSource,
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = checkedColor?.let {
                            ToggleButtonDefaults.colors(
                                containerColor = it.copy(alpha = 0.16f),
                                contentColor = it,
                                checkedContainerColor = it,
                                checkedContentColor = if (isDark) Color.Black else Color.White
                            )
                        } ?: ToggleButtonDefaults.colors(),
                        modifier = Modifier
                            .weight(1f)
                            .animateWidth(interactionSource, compressionLimit = 8.dp)
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onSelect(priority)
                            menuState.dismiss()
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun RecurrenceStep(
    rule: RecurrenceRule,
    ruleErrors: List<RuleError>,
    onRuleChange: (RecurrenceRule) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ConnectedChoiceRow(
            options = Frequency.entries,
            selected = rule.frequency,
            label = { frequency ->
                when (frequency) {
                    Frequency.HOURLY -> "Heure"
                    Frequency.DAILY -> "Jour"
                    Frequency.WEEKLY -> "Sem."
                    Frequency.MONTHLY -> "Mois"
                    Frequency.YEARLY -> "An"
                }
            },
            // Reset the fields of the previous frequency, or the rule becomes invalid
            onSelect = {
                onRuleChange(rule.copy(frequency = it, byDays = listOf(), byMonthDay = null, byMonth = null))
            }
        )

        NumberField(
            value = rule.interval,
            label = "Tous les combien",
            onValueChange = { onRuleChange(rule.copy(interval = it ?: 1)) }
        )

        when (rule.frequency) {
            Frequency.WEEKLY -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                weekDays.forEach { (code, label) ->
                    val isSelected = code in rule.byDays
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val days = if (isSelected) rule.byDays - code else rule.byDays + code
                            onRuleChange(rule.copy(byDays = days))
                        },
                        label = { Text(label) }
                    )
                }
            }

            Frequency.MONTHLY -> NumberField(
                value = rule.byMonthDay,
                label = "Jour du mois (-1 = dernier)",
                onValueChange = { onRuleChange(rule.copy(byMonthDay = it)) }
            )

            Frequency.YEARLY -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(
                    value = rule.byMonthDay,
                    label = "Jour",
                    onValueChange = { onRuleChange(rule.copy(byMonthDay = it)) },
                    modifier = Modifier.weight(1f)
                )
                NumberField(
                    value = rule.byMonth,
                    label = "Mois",
                    onValueChange = { onRuleChange(rule.copy(byMonth = it)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Frequency.HOURLY, Frequency.DAILY -> {}
        }

        if (ruleErrors.isNotEmpty()) {
            Text(
                text = "Cette récurrence n'est pas valide",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// Expressive connected button group: one choice among several
@Composable
private fun <T> ConnectedChoiceRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        options.forEachIndexed { index, option ->
            ToggleButton(
                checked = option == selected,
                onCheckedChange = { onSelect(option) },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.RadioButton }
            ) {
                Text(label(option), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// Keeps its own text so the user can clear the field before typing a new number
@Composable
private fun NumberField(
    value: Int?,
    label: String,
    onValueChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by rememberSaveable { mutableStateOf(value?.toString() ?: "") }

    OutlinedTextField(
        value = text,
        onValueChange = { newText ->
            if (newText.isEmpty() || newText == "-" || newText.toIntOrNull() != null) {
                text = newText
                onValueChange(newText.toIntOrNull())
            }
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth()
    )
}