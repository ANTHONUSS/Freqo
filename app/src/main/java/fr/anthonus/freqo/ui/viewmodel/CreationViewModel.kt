package fr.anthonus.freqo.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.anthonus.freqo.data.model.RecurrenceRule
import fr.anthonus.freqo.data.model.Space
import fr.anthonus.freqo.data.model.Task
import fr.anthonus.freqo.data.repository.SpaceRepositoryInterface
import fr.anthonus.freqo.data.repository.SpaceRepositoryMock
import fr.anthonus.freqo.data.repository.TaskRepositoryInterface
import fr.anthonus.freqo.data.repository.TaskRepositoryMock
import fr.anthonus.freqo.domain.recurrence.validate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class CreationViewModel(
    private val taskRepository: TaskRepositoryInterface = TaskRepositoryMock,
    private val spaceRepository: SpaceRepositoryInterface = SpaceRepositoryMock
) : ViewModel() {
    private val _creationUiState = MutableStateFlow(CreationUiState())
    val creationUiState: StateFlow<CreationUiState> = _creationUiState.asStateFlow()

    fun open(type: CreationType) {
        _creationUiState.value = CreationUiState(
            type = type,
            taskDraft = Task(
                rule = RecurrenceRule(
                    startDate = LocalDate.now().toString()
                )
            )
        )
    }

    fun close() {
        _creationUiState.value = CreationUiState()
    }

    fun updateTaskDraft(task: Task) {
        _creationUiState.update {
            it.copy(taskDraft = task, ruleErrors = task.rule.validate())
        }
    }

    fun updateSpaceDraft(space: Space) {
        _creationUiState.update { it.copy(spaceDraft = space) }
    }

    fun save() {
        val state = _creationUiState.value
        viewModelScope.launch {
            val result = when (state.type) {
                CreationType.TASK -> taskRepository.addTask(
                    state.taskDraft.copy(id = UUID.randomUUID().toString())
                )
                CreationType.SPACE -> spaceRepository.addSpace(
                    state.spaceDraft.copy(id = UUID.randomUUID().toString())
                )
                null -> return@launch
            }

            result.fold(
                onSuccess = {
                    _creationUiState.update { it.copy(isSaved = true, errorMessage = null) }
                },
                onFailure = { error ->
                    Log.e("CreationViewModel.save", error.toString())
                    _creationUiState.update { it.copy(errorMessage = "Error while saving data") }
                }
            )
        }
    }
}