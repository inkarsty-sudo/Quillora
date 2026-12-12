// File: app/src/main/java/com/quillora/novelwriter/data/mapper/Mappers.kt
// Entity <-> domain model mapping for all nine tables.

package com.quillora.novelwriter.data.mapper

import com.quillora.novelwriter.data.local.entity.BookEntity
import com.quillora.novelwriter.data.local.entity.ChapterEntity
import com.quillora.novelwriter.data.local.entity.CharacterEntity
import com.quillora.novelwriter.data.local.entity.LocationEntity
import com.quillora.novelwriter.data.local.entity.PartEntity
import com.quillora.novelwriter.data.local.entity.ResearchItemEntity
import com.quillora.novelwriter.data.local.entity.SceneEntity
import com.quillora.novelwriter.data.local.entity.SnapshotEntity
import com.quillora.novelwriter.data.local.entity.WritingLogEntity
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.ResearchItem
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.Snapshot
import com.quillora.novelwriter.domain.model.WritingLog

fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    author = author,
    genre = genre,
    description = description,
    coverColor = coverColor,
    coverImage = coverImage,
    coverPattern = coverPattern,
    targetWordCount = targetWordCount,
    dailyGoal = dailyGoal,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deadlineAt = deadlineAt,
)

fun Book.toEntity(): BookEntity = BookEntity(
    id = id,
    title = title,
    author = author,
    genre = genre,
    description = description,
    coverColor = coverColor,
    coverImage = coverImage,
    coverPattern = coverPattern,
    targetWordCount = targetWordCount,
    dailyGoal = dailyGoal,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deadlineAt = deadlineAt,
)

fun PartEntity.toDomain(): Part = Part(
    id = id,
    bookId = bookId,
    title = title,
    orderIndex = orderIndex,
)

fun Part.toEntity(): PartEntity = PartEntity(
    id = id,
    bookId = bookId,
    title = title,
    orderIndex = orderIndex,
)

fun ChapterEntity.toDomain(): Chapter = Chapter(
    id = id,
    bookId = bookId,
    partId = partId,
    title = title,
    orderIndex = orderIndex,
    status = status,
    beatType = beatType,
)

fun Chapter.toEntity(): ChapterEntity = ChapterEntity(
    id = id,
    bookId = bookId,
    partId = partId,
    title = title,
    orderIndex = orderIndex,
    status = status,
    beatType = beatType,
)

fun SceneEntity.toDomain(): Scene = Scene(
    id = id,
    chapterId = chapterId,
    title = title,
    content = content,
    orderIndex = orderIndex,
    wordCount = wordCount,
    notes = notes,
    updatedAt = updatedAt,
    povCharacterId = povCharacterId,
    locationId = locationId,
    storyDate = storyDate,
    storyTime = storyTime,
    sceneStatus = sceneStatus,
    goal = goal,
    conflict = conflict,
    outcome = outcome,
    boneyard = boneyard,
    participatingCharacterIds = participatingCharacterIds
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() },
)

fun Scene.toEntity(): SceneEntity = SceneEntity(
    id = id,
    chapterId = chapterId,
    title = title,
    content = content,
    orderIndex = orderIndex,
    wordCount = wordCount,
    notes = notes,
    updatedAt = updatedAt,
    povCharacterId = povCharacterId,
    locationId = locationId,
    storyDate = storyDate,
    storyTime = storyTime,
    sceneStatus = sceneStatus,
    goal = goal,
    conflict = conflict,
    outcome = outcome,
    boneyard = boneyard,
    participatingCharacterIds = participatingCharacterIds.joinToString(","),
)

fun CharacterEntity.toDomain(): Character = Character(
    id = id,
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
    isAlive = isAlive,
)

fun Character.toEntity(): CharacterEntity = CharacterEntity(
    id = id,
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
    isAlive = isAlive,
)

fun LocationEntity.toDomain(): Location = Location(
    id = id,
    bookId = bookId,
    name = name,
    type = type,
    description = description,
    climate = climate,
    imageUri = imageUri,
)

fun Location.toEntity(): LocationEntity = LocationEntity(
    id = id,
    bookId = bookId,
    name = name,
    type = type,
    description = description,
    climate = climate,
    imageUri = imageUri,
)

fun ResearchItemEntity.toDomain(): ResearchItem = ResearchItem(
    id = id,
    bookId = bookId,
    sceneId = sceneId,
    type = type,
    title = title,
    content = content,
    uri = uri,
    createdAt = createdAt,
)

fun ResearchItem.toEntity(): ResearchItemEntity = ResearchItemEntity(
    id = id,
    bookId = bookId,
    sceneId = sceneId,
    type = type,
    title = title,
    content = content,
    uri = uri,
    createdAt = createdAt,
)

fun SnapshotEntity.toDomain(): Snapshot = Snapshot(
    id = id,
    sceneId = sceneId,
    title = title,
    content = content,
    createdAt = createdAt,
)

fun Snapshot.toEntity(): SnapshotEntity = SnapshotEntity(
    id = id,
    sceneId = sceneId,
    title = title,
    content = content,
    createdAt = createdAt,
)

fun WritingLogEntity.toDomain(): WritingLog = WritingLog(
    id = id,
    date = date,
    wordCount = wordCount,
    durationMs = durationMs,
    sceneId = sceneId,
)

fun WritingLog.toEntity(): WritingLogEntity = WritingLogEntity(
    id = id,
    date = date,
    wordCount = wordCount,
    durationMs = durationMs,
    sceneId = sceneId,
)
