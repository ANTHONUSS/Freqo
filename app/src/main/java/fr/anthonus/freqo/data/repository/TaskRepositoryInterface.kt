package fr.anthonus.freqo.data.repository

import fr.anthonus.freqo.data.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepositoryInterface {
    val tasks: Flow<List<Task>>
    suspend fun addTask(task: Task): Result<Unit>
}