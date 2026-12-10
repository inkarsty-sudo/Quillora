// File: app/src/main/java/com/quillora/novelwriter/ui/bible/BibleScreen.kt
// Story Bible screen: character and location profiles with avatars, editing dialogs and deletion.

package com.quillora.novelwriter.ui.bible

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.core.theme.WaveLoader
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    onBack: () -> Unit,
    viewModel: BibleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var characterDialog by remember { mutableStateOf<Character?>(null) }
    var characterCreateOpen by remember { mutableStateOf(false) }
    var locationDialog by remember { mutableStateOf<Location?>(null) }
    var locationCreateOpen by remember { mutableStateOf(false) }
    var deleteCharacter by remember { mutableStateOf<Character?>(null) }
    var deleteLocation by remember { mutableStateOf<Location?>(null) }
    val state = uiState

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.bible_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) characterCreateOpen = true else locationCreateOpen = true
                },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        if (selectedTab == 0) R.string.bible_add_character else R.string.bible_add_location
                    ),
                )
            }
        },
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.bible_tab_characters)) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.bible_tab_locations)) },
                )
            }
            when (state) {
                BibleViewModel.UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        WaveLoader()
                    }
                }
                is BibleViewModel.UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(state.messageRes),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                is BibleViewModel.UiState.Success -> {
                    if (selectedTab == 0) {
                        if (state.characters.isEmpty()) {
                            EmptyBox(stringResource(R.string.bible_no_characters))
                        } else {
                            LazyColumn(
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(items = state.characters, key = { it.id }) { character ->
                                    CharacterCard(
                                        character = character,
                                        onEdit = { characterDialog = character },
                                        onDelete = { deleteCharacter = character },
                                    )
                                }
                            }
                        }
                    } else {
                        if (state.locations.isEmpty()) {
                            EmptyBox(stringResource(R.string.bible_no_locations))
                        } else {
                            LazyColumn(
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(items = state.locations, key = { it.id }) { location ->
                                    LocationCard(
                                        location = location,
                                        onEdit = { locationDialog = location },
                                        onDelete = { deleteLocation = location },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (characterCreateOpen) {
        CharacterEditDialog(
            initial = null,
            viewModel = viewModel,
            onDismiss = { characterCreateOpen = false },
            onConfirm = {
                viewModel.createCharacter(it)
                characterCreateOpen = false
            },
        )
    }
    characterDialog?.let { character ->
        CharacterEditDialog(
            initial = character,
            viewModel = viewModel,
            onDismiss = { characterDialog = null },
            onConfirm = {
                viewModel.updateCharacter(it)
                characterDialog = null
            },
        )
    }
    if (locationCreateOpen) {
        LocationEditDialog(
            initial = null,
            viewModel = viewModel,
            onDismiss = { locationCreateOpen = false },
            onConfirm = {
                viewModel.createLocation(it)
                locationCreateOpen = false
            },
        )
    }
    locationDialog?.let { location ->
        LocationEditDialog(
            initial = location,
            viewModel = viewModel,
            onDismiss = { locationDialog = null },
            onConfirm = {
                viewModel.updateLocation(it)
                locationDialog = null
            },
        )
    }
    deleteCharacter?.let { character ->
        AlertDialog(
            onDismissRequest = { deleteCharacter = null },
            title = { Text(stringResource(R.string.bible_delete_character_title)) },
            text = { Text(stringResource(R.string.bible_delete_character_body, character.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCharacter(character.id)
                        deleteCharacter = null
                    },
                ) {
                    Text(stringResource(R.string.dialog_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCharacter = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
    deleteLocation?.let { location ->
        AlertDialog(
            onDismissRequest = { deleteLocation = null },
            title = { Text(stringResource(R.string.bible_delete_location_title)) },
            text = { Text(stringResource(R.string.bible_delete_location_body, location.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteLocation(location.id)
                        deleteLocation = null
                    },
                ) {
                    Text(stringResource(R.string.dialog_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteLocation = null }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            },
        )
    }
}

@Composable
private fun EmptyBox(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CharacterCard(
    character: Character,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarImage(imagePath = character.imageUri, name = character.name)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = character.role,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        if (character.isAlive) R.string.bible_alive else R.string.bible_deceased
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.bookshelf_book_options),
                )
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.bookdetail_edit)) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dialog_delete)) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

@Composable
private fun LocationCard(
    location: Location,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarImage(imagePath = location.imageUri, name = location.name)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = location.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(location.type, location.climate).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.bookshelf_book_options),
                )
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.bookdetail_edit)) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dialog_delete)) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

@Composable
private fun AvatarImage(imagePath: String?, name: String) {
    if (imagePath.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name.trim().take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    } else {
        AsyncImage(
            model = File(imagePath),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
        )
    }
}

@Composable
private fun CharacterEditDialog(
    initial: Character?,
    viewModel: BibleViewModel,
    onDismiss: () -> Unit,
    onConfirm: (Character) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: "") }
    var aliases by remember { mutableStateOf(initial?.aliases ?: "") }
    var ageText by remember { mutableStateOf(initial?.age?.toString() ?: "") }
    var appearance by remember { mutableStateOf(initial?.appearance ?: "") }
    var traits by remember { mutableStateOf(initial?.traits ?: "") }
    var backstory by remember { mutableStateOf(initial?.backstory ?: "") }
    var arc by remember { mutableStateOf(initial?.arc ?: "") }
    var voiceNotes by remember { mutableStateOf(initial?.voiceNotes ?: "") }
    var isAlive by remember { mutableStateOf(initial?.isAlive ?: true) }
    var imageUri by remember { mutableStateOf(initial?.imageUri) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.copyAvatar(uri) { path -> imageUri = path }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.bible_add_character else R.string.bible_edit_character
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarImage(imagePath = imageUri, name = name.ifBlank { "?" })
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        TextButton(
                            onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        ) {
                            Text(stringResource(R.string.bible_pick_image))
                        }
                        if (imageUri != null) {
                            TextButton(onClick = { imageUri = null }) {
                                Text(stringResource(R.string.bible_remove_image))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.bible_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text(stringResource(R.string.bible_role)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = aliases,
                    onValueChange = { aliases = it },
                    label = { Text(stringResource(R.string.bible_aliases)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { char -> char.isDigit() } },
                    label = { Text(stringResource(R.string.bible_age)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = appearance,
                    onValueChange = { appearance = it },
                    label = { Text(stringResource(R.string.bible_appearance)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = traits,
                    onValueChange = { traits = it },
                    label = { Text(stringResource(R.string.bible_traits)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = backstory,
                    onValueChange = { backstory = it },
                    label = { Text(stringResource(R.string.bible_backstory)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = arc,
                    onValueChange = { arc = it },
                    label = { Text(stringResource(R.string.bible_arc)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = voiceNotes,
                    onValueChange = { voiceNotes = it },
                    label = { Text(stringResource(R.string.bible_voice_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.bible_alive),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = isAlive, onCheckedChange = { isAlive = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && role.isNotBlank(),
                onClick = {
                    onConfirm(
                        Character(
                            id = initial?.id ?: "",
                            bookId = initial?.bookId ?: viewModel.bookId,
                            name = name.trim(),
                            aliases = aliases.trim().ifBlank { null },
                            role = role.trim(),
                            age = ageText.toIntOrNull(),
                            appearance = appearance,
                            traits = traits,
                            backstory = backstory,
                            arc = arc,
                            voiceNotes = voiceNotes,
                            imageUri = imageUri,
                            isAlive = isAlive,
                        ),
                    )
                },
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

@Composable
private fun LocationEditDialog(
    initial: Location?,
    viewModel: BibleViewModel,
    onDismiss: () -> Unit,
    onConfirm: (Location) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "") }
    var climate by remember { mutableStateOf(initial?.climate ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var imageUri by remember { mutableStateOf(initial?.imageUri) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.copyAvatar(uri) { path -> imageUri = path }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.bible_add_location else R.string.bible_edit_location
                ),
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarImage(imagePath = imageUri, name = name.ifBlank { "?" })
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        TextButton(
                            onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        ) {
                            Text(stringResource(R.string.bible_pick_image))
                        }
                        if (imageUri != null) {
                            TextButton(onClick = { imageUri = null }) {
                                Text(stringResource(R.string.bible_remove_image))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.bible_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text(stringResource(R.string.bible_location_type)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = climate,
                    onValueChange = { climate = it },
                    label = { Text(stringResource(R.string.bible_location_climate)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.bible_location_description)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onConfirm(
                        Location(
                            id = initial?.id ?: "",
                            bookId = initial?.bookId ?: viewModel.bookId,
                            name = name.trim(),
                            type = type.trim().ifBlank { null },
                            description = description,
                            climate = climate.trim().ifBlank { null },
                            imageUri = imageUri,
                        ),
                    )
                },
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}
