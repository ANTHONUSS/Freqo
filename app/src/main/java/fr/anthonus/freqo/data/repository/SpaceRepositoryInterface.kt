package fr.anthonus.freqo.data.repository

import fr.anthonus.freqo.data.model.Space
import kotlinx.coroutines.flow.Flow

interface SpaceRepositoryInterface {
    val spaces: Flow<List<Space>>
    suspend fun addSpace(space: Space): Result<Unit>
}