package fr.anthonus.freqo.ui.viewmodel

import fr.anthonus.freqo.data.model.Space
import fr.anthonus.freqo.data.model.Task
import fr.anthonus.freqo.domain.recurrence.RuleError

enum class CreationType { TASK, SPACE }

data class CreationUiState(
    val type: CreationType? = null,
    val taskDraft: Task = Task(),
    val spaceDraft: Space = Space(),
    val ruleErrors: List<RuleError> = listOf(),
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)