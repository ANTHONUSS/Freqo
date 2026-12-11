package fr.anthonus.freqo.data.repository

import fr.anthonus.freqo.data.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// object, not class: every ViewModel must share the same fake data
object TaskRepositoryMock : TaskRepositoryInterface {
    private val _fakeTasks = MutableStateFlow<List<Task>>(listOf())

    override val tasks: Flow<List<Task>> = _fakeTasks

    override suspend fun addTask(task: Task): Result<Unit> {
        return try {
            _fakeTasks.update { it + task }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}