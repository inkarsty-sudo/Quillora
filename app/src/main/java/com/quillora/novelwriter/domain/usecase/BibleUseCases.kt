// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/BibleUseCases.kt
// Story Bible use cases for characters and locations.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.repository.BibleRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObserveCharactersUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    operator fun invoke(bookId: String): Flow<List<Character>> = bibleRepository.observeCharacters(bookId)
}

class CreateCharacterUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend operator fun invoke(
        bookId: String,
        name: String,
        role: String,
        aliases: String? = null,
        age: Int? = null,
        appearance: String = "",
        traits: String = "",
        backstory: String = "",
        arc: String = "",
        voiceNotes: String = "",
        imageUri: String? = null,
    ): Character {
        val character = Character(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            name = name,
            aliases = aliases,
            role = role,
            age = age,
            appearance = appearance,
            traits = traits,
            backstory = backstory,
            arc = arc,
            voiceNotes = voiceNotes,
            imageUri = imageUri,
            isAlive = true,
        )
        bibleRepository.createCharacter(character)
        return character
    }
}

class UpdateCharacterUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend operator fun invoke(character: Character) = bibleRepository.updateCharacter(character)
}

class DeleteCharacterUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend operator fun invoke(id: String) = bibleRepository.deleteCharacter(id)
}

class ObserveLocationsUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    operator fun invoke(bookId: String): Flow<List<Location>> = bibleRepository.observeLocations(bookId)
}

class CreateLocationUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend operator fun invoke(
        bookId: String,
        name: String,
        type: String? = null,
        description: String = "",
        climate: String? = null,
        imageUri: String? = null,
    ): Location {
        val location = Location(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            name = name,
            type = type,
            description = description,
            climate = climate,
            imageUri = imageUri,
        )
        bibleRepository.createLocation(location)
        return location
    }
}

class UpdateLocationUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend operator fun invoke(location: Location) = bibleRepository.updateLocation(location)
}

class DeleteLocationUseCase @Inject constructor(
    private val bibleRepository: BibleRepository,
) {
    suspend operator fun invoke(id: String) = bibleRepository.deleteLocation(id)
}
