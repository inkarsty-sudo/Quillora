// File: app/src/main/java/com/quillora/novelwriter/ui/relationships/RelationshipsScreen.kt
// Character relationship map: labeled directed links between book characters.

package com.quillora.novelwriter.ui.relationships

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.RelationshipsRoute
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.CharacterRelationship
import com.quillora.novelwriter.domain.usecase.AddRelationshipUseCase
import com.quillora.novelwriter.domain.usecase.DeleteRelationshipUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveRelationshipsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RelationshipsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCharactersUseCase: ObserveCharactersUseCase,
    observeRelationshipsUseCase: ObserveRelationshipsUseCase,
    private val addRelationshipUseCase: AddRelationshipUseCase,
    private val deleteRelationshipUseCase: DeleteRelationshipUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<RelationshipsRoute>().bookId

    data class Link(
        val relationship: CharacterRelationship,
        val fromName: String,
        val toName: String,
    )

    data class UiState(
        val characters: List<Character>,
        val links: List<Link>,
    )

    val uiState: StateFlow<UiState> = combine(
        observeCharactersUseCase(bookId),
        observeRelationshipsUseCase(bookId),
    ) { characters, relationships ->
        val names = characters.associate { it.id to it.name }
        UiState(
            characters = characters,
            links = relationships.map { rel ->
                Link(
                    relationship = rel,
                    fromName = names[rel.fromCharacterId] ?: "?",
                    toName = names[rel.toCharacterId] ?: "?",
                )
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState(emptyList(), emptyList()),
    )

    fun add(fromId: String, toId: String, label: String) {
        viewModelScope.launch {
            addRelationshipUseCase(bookId, fromId, toId, label)
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            deleteRelationshipUseCase(id)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RelationshipsScreen(
    onBack: () -> Unit,
    viewModel: RelationshipsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var dialogOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.relationships_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            if (state.characters.size >= 2) {
                FloatingActionButton(onClick = { dialogOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.relationships_add),
                    )
                }
            }
        },
    ) { inner ->
        if (state.links.isEmpty()) {
            Text(
                text = stringResource(R.string.relationships_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(inner)
                    .padding(16.dp),
            )
        } else {
            LazyColumn(
                contentPadding = inner,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.links, key = { it.relationship.id }) { link ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = link.fromName + "  →  " + link.toName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = link.relationship.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(
                                onClick = { viewModel.delete(link.relationship.id) },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.delete),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (dialogOpen) {
        var fromId by remember { mutableStateOf(state.characters.firstOrNull()?.id ?: "") }
        var toId by remember {
            mutableStateOf(state.characters.getOrNull(1)?.id ?: "")
        }
        var label by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { dialogOpen = false },
            title = { Text(stringResource(R.string.relationships_add)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CharacterPicker(
                        label = stringResource(R.string.relationships_pick_characters),
                        characters = state.characters,
                        selectedId = fromId,
                        onSelect = { fromId = it },
                    )
                    CharacterPicker(
                        label = stringResource(R.string.relationships_pick_characters),
                        characters = state.characters,
                        selectedId = toId,
                        onSelect = { toId = it },
                    )
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(stringResource(R.string.relationships_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.add(fromId, toId, label.trim())
                        dialogOpen = false
                    },
                    enabled = fromId.isNotBlank() &&
                        toId.isNotBlank() &&
                        fromId != toId &&
                        label.isNotBlank(),
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogOpen = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterPicker(
    label: String,
    characters: List<Character>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = characters.firstOrNull { it.id == selectedId }?.name ?: ""
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            characters.forEach { character ->
                DropdownMenuItem(
                    text = { Text(character.name) },
                    onClick = {
                        onSelect(character.id)
                        expanded = false
                    },
                )
            }
        }
    }
}
