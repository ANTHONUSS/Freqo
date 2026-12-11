package fr.anthonus.freqo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.anthonus.freqo.data.model.Frequency
import fr.anthonus.freqo.data.model.Priority
import fr.anthonus.freqo.data.model.RecurrenceRule
import fr.anthonus.freqo.data.model.Task
import fr.anthonus.freqo.domain.recurrence.RuleError
import fr.anthonus.freqo.domain.recurrence.parseDate
import fr.anthonus.freqo.ui.theme.PriorityHighDark
import fr.anthonus.freqo.ui.theme.PriorityHighLight
import fr.anthonus.freqo.ui.theme.PriorityLowDark
import fr.anthonus.freqo.ui.theme.PriorityLowLight
import fr.anthonus.freqo.ui.theme.PriorityMediumDark
import fr.anthonus.freqo.ui.theme.PriorityMediumLight
import java.time.LocalDate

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
    ChoiceButtonGroup(
        options = Priority.entries,
        selected = selected,
        label = { priority ->
            when (priority) {
                Priority.NONE -> "Aucune"
                Priority.LOW -> "Basse"
                Priority.MEDIUM -> "Moyenne"
                Priority.HIGH -> "Haute"
            }
        },
        onSelect = onSelect,
        colors = { priority ->
            val isDark = isSystemInDarkTheme()
            val checkedColor = when (priority) {
                Priority.NONE -> null
                Priority.LOW -> if (isDark) PriorityLowDark else PriorityLowLight
                Priority.MEDIUM -> if (isDark) PriorityMediumDark else PriorityMediumLight
                Priority.HIGH -> if (isDark) PriorityHighDark else PriorityHighLight
            }
            checkedColor?.let {
                ToggleButtonDefaults.colors(
                    containerColor = it.copy(alpha = 0.16f),
                    contentColor = it,
                    checkedContainerColor = it,
                    checkedContentColor = if (isDark) Color.Black else Color.White
                )
            } ?: ToggleButtonDefaults.colors()
        }
    )
}

@Composable
private fun RecurrenceStep(
    rule: RecurrenceRule,
    ruleErrors: List<RuleError>,
    onRuleChange: (RecurrenceRule) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())
        ) {
            Text(
                text = describeRecurrence(rule),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        ChoiceButtonGroup(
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
            onSelect = {
                val start = parseDate(rule.startDate)?.toLocalDate() ?: LocalDate.now()
                val cleared = rule.copy(frequency = it, byDays = listOf(), byMonthDay = null, byMonth = null)
                onRuleChange(
                    when (it) {
                        Frequency.MONTHLY -> cleared.copy(byMonthDay = start.dayOfMonth)
                        Frequency.YEARLY -> cleared.copy(byMonth = start.monthValue, byMonthDay = start.dayOfMonth)
                        else -> cleared
                    }
                )
            }
        )

        NumberField(
            value = rule.interval,
            label = "Tous les combien",
            onValueChange = { onRuleChange(rule.copy(interval = it ?: 1)) }
        )

        // Grows and shrinks smoothly, so the fields below move with the sheet
        Box(modifier = Modifier.animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())) {
            when (rule.frequency) {
                Frequency.WEEKLY -> ToggleButtonGroup(
                    options = weekDays,
                    isChecked = { (code, _) -> code in rule.byDays },
                    label = { (_, letter) -> letter },
                    onClick = { (code, _) ->
                        val days =
                            if (code in rule.byDays) rule.byDays - code else rule.byDays + code
                        onRuleChange(rule.copy(byDays = days))
                    }
                )

                Frequency.MONTHLY -> MonthDayFields(rule = rule, onRuleChange = onRuleChange)

                Frequency.YEARLY -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownSelector(
                        options = (1..12).toList(),
                        selected = rule.byMonth ?: 1,
                        label = { "En ${monthName(it)}" },
                        onSelect = { onRuleChange(rule.copy(byMonth = it)) }
                    )
                    MonthDayFields(rule = rule, onRuleChange = onRuleChange)
                }

                Frequency.HOURLY, Frequency.DAILY -> {}
            }
        }

        if (ruleErrors.isNotEmpty()) {
            Text(
                text = "Cette récurrence n'est pas valide",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// "Le 11" (byMonthDay) or "Le 2e jeudi" (byDays with ordinal), for MONTHLY and YEARLY
@Composable
private fun MonthDayFields(
    rule: RecurrenceRule,
    onRuleChange: (RecurrenceRule) -> Unit
) {
    val isWeekdayMode = rule.byDays.isNotEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DropdownSelector(
            options = listOf(false, true),
            selected = isWeekdayMode,
            label = { weekdayMode -> if (weekdayMode) "Un jour de la semaine" else "Un jour du mois" },
            onSelect = { weekdayMode ->
                onRuleChange(
                    if (weekdayMode) rule.copy(byMonthDay = null, byDays = listOf("1MO"))
                    else rule.copy(byMonthDay = 1, byDays = listOf())
                )
            }
        )

        if (isWeekdayMode) {
            // Single position, e.g. "2TH" = 2nd Thursday
            val ordinal = rule.byDays.first().dropLast(2).toInt()
            val weekday = rule.byDays.first().takeLast(2)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownSelector(
                    options = listOf(1, 2, 3, 4, -1),
                    selected = ordinal,
                    label = {
                        when (it) {
                            -1 -> "Dernier"
                            1 -> "1er"
                            else -> "${it}e"
                        }
                    },
                    onSelect = { onRuleChange(rule.copy(byDays = listOf("$it$weekday"))) },
                    modifier = Modifier.weight(1f)
                )
                DropdownSelector(
                    options = weekDays.map { it.first },
                    selected = weekday,
                    label = { weekdayName(it) },
                    onSelect = { onRuleChange(rule.copy(byDays = listOf("$ordinal$it"))) },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            DropdownSelector(
                options = (1..31).toList() + -1,
                selected = rule.byMonthDay ?: 1,
                label = { if (it == -1) "Le dernier jour" else "Le $it" },
                onSelect = { onRuleChange(rule.copy(byMonthDay = it)) }
            )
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