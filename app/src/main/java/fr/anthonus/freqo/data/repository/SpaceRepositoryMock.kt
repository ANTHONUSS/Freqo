package fr.anthonus.freqo.data.repository

import fr.anthonus.freqo.data.model.Space
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// object, not class: every ViewModel must share the same fake data
object SpaceRepositoryMock : SpaceRepositoryInterface {
    private val _fakeSpaces = MutableStateFlow<List<Space>>(listOf())

    override val spaces: Flow<List<Space>> = _fakeSpaces

    override suspend fun addSpace(space: Space): Result<Unit> {
        return try {
            _fakeSpaces.update { it + space }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}