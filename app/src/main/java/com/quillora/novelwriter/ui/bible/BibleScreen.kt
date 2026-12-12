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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import androidx.compose.foundation.horizontalScroll
import com.quillora.novelwriter.core.utils.ContinuityChecker
import com.quillora.novelwriter.R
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
    var characterDialog by remember { mutableStateOf<Character?>(null) }
    var characterCreateOpen by remember { mutableStateOf(false) }
    var locationDialog by remember { mutableStateOf<Location?>(null) }
    var locationCreateOpen by remember { mutableStateOf(false) }
    var deleteCharacter by remember { mutableStateOf<Character?>(null) }
    var deleteLocation by remember { mutableStateOf<Location?>(null) }
    val state = uiState

    val panelTexts by viewModel.panelTexts.collectAsStateWithLifecycle()
    val pinnedNotes by viewModel.pinnedNotes.collectAsStateWithLifecycle()
    val pinnedIds by viewModel.pinnedIds.collectAsStateWithLifecycle()
    var panelDrafts by remember { mutableStateOf(mapOf<String, String>()) }
    var expanded by remember { mutableStateOf(setOf<String>()) }
    val saveAll = {
        panelDrafts.forEach { (key, value) -> viewModel.savePanel(key, value) }
        panelDrafts = emptyMap()
    }
    fun panelText(key: String): String = panelDrafts[key] ?: panelTexts[key] ?: ""
    val allKeys = listOf("world", "chars", "plot", "themes", "elements")

    Scaffold(
        topBar = {
            com.quillora.novelwriter.ui.components.QuilloraTopBar(
                onBack = onBack,
                onSave = saveAll,
            )
        },
        containerColor = com.quillora.novelwriter.core.theme.StageColors.Canvas,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.illus_bible_hero),
                    contentDescription = null,
                    modifier = Modifier.size(132.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.bible_title),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        color = com.quillora.novelwriter.core.theme.StageColors.Ink,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.bible_hero_sub),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = com.quillora.novelwriter.core.theme.StageColors.Body,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .height(2.dp)
                    .background(com.quillora.novelwriter.core.theme.StageColors.Chip),
            )

            BibleAccordionRow(
                iconRes = R.drawable.ic_globe,
                titleRes = R.string.bible_row_world_title,
                subRes = R.string.bible_row_world_sub,
                expanded = "world" in expanded,
                onToggle = {
                    expanded = if ("world" in expanded) expanded - "world" else expanded + "world"
                },
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)) {
                    when (state) {
                        is BibleViewModel.UiState.Success -> {
                            if (state.locations.isEmpty()) {
                                EmptyBox(stringResource(R.string.bible_no_locations))
                            } else {
                                state.locations.forEach { location ->
                                    LocationCard(
                                        location = location,
                                        onEdit = { locationDialog = location },
                                        onDelete = { deleteLocation = location },
                                    )
                                }
                            }
                        }
                        else -> {}
                    }
                    PanelAddRow(
                        label = stringResource(R.string.bible_add_location),
                        onClick = { locationCreateOpen = true },
                    )
                }
            }

            BibleAccordionRow(
                iconRes = R.drawable.ic_people,
                titleRes = R.string.bible_tab_characters,
                subRes = R.string.bible_row_characters_sub,
                expanded = "chars" in expanded,
                onToggle = {
                    expanded = if ("chars" in expanded) expanded - "chars" else expanded + "chars"
                },
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)) {
                    when (state) {
                        is BibleViewModel.UiState.Success -> {
                            if (state.characters.isEmpty()) {
                                EmptyBox(stringResource(R.string.bible_no_characters))
                            } else {
                                state.characters.forEach { character ->
                                    CharacterCard(
                                        character = character,
                                        onEdit = { characterDialog = character },
                                        onDelete = { deleteCharacter = character },
                                    )
                                }
                            }
                        }
                        else -> {}
                    }
                    PanelAddRow(
                        label = stringResource(R.string.bible_add_character),
                        onClick = { characterCreateOpen = true },
                    )
                }
            }

            BibleAccordionRow(
                iconRes = R.drawable.ic_map_folded,
                titleRes = R.string.bible_row_plot_title,
                subRes = R.string.bible_row_plot_sub,
                expanded = "plot" in expanded,
                onToggle = {
                    expanded = if ("plot" in expanded) expanded - "plot" else expanded + "plot"
                },
            ) {
                BiblePanelField(
                    text = panelText("Plot Overview"),
                    onChange = { panelDrafts = panelDrafts + ("Plot Overview" to it) },
                    counter = null,
                )
            }

            BibleAccordionRow(
                iconRes = R.drawable.ic_star,
                titleRes = R.string.bible_row_themes_title,
                subRes = R.string.bible_row_themes_sub,
                expanded = "themes" in expanded,
                onToggle = {
                    expanded = if ("themes" in expanded) expanded - "themes" else expanded + "themes"
                },
            ) {
                BiblePanelField(
                    text = panelText("Themes & Motifs"),
                    onChange = { panelDrafts = panelDrafts + ("Themes & Motifs" to it) },
                    counter = null,
                )
            }

            BibleAccordionRow(
                iconRes = R.drawable.ic_gem,
                titleRes = R.string.bible_row_elements_title,
                subRes = R.string.bible_row_elements_sub,
                expanded = "elements" in expanded,
                onToggle = {
                    expanded = if ("elements" in expanded) expanded - "elements" else expanded + "elements"
                },
            ) {
                BiblePanelField(
                    text = panelText("Important Elements"),
                    onChange = { panelDrafts = panelDrafts + ("Important Elements" to it) },
                    counter = null,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(com.quillora.novelwriter.core.theme.StageColors.Row)
                    .padding(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_notebook),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.bible_notes_title),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = com.quillora.novelwriter.core.theme.StageColors.CyanBright,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (pinnedNotes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.bible_pinned_label),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = com.quillora.novelwriter.core.theme.StageColors.Dim,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        pinnedNotes.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .width(230.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(com.quillora.novelwriter.core.theme.StageColors.Chip)
                                    .padding(12.dp),
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.title,
                                            fontFamily = BalooFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = com.quillora.novelwriter.core.theme.StageColors.Ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        val pressPin = rememberPressScale()
                                        Image(
                                            painter = painterResource(R.drawable.ic_pin),
                                            contentDescription = stringResource(R.string.bible_unpin),
                                            modifier = Modifier
                                                .pressScale(pressPin)
                                                .clip(RoundedCornerShape(10.dp))
                                                .bouncyClick(
                                                    pressPin,
                                                    onClick = { viewModel.setResearchPinned(item.id, false) },
                                                )
                                                .padding(6.dp)
                                                .size(16.dp),
                                        )
                                    }
                                    if (!item.content.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.content ?: "",
                                            fontFamily = BalooFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = com.quillora.novelwriter.core.theme.StageColors.Body,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                BiblePanelField(
                    text = panelText("Notes"),
                    onChange = { panelDrafts = panelDrafts + ("Notes" to it.take(1000)) },
                    counter = stringResource(
                        R.string.bible_notes_counter,
                        panelText("Notes").length,
                    ),
                    hint = stringResource(R.string.bible_notes_hint),
                )
                val noteDraft = panelText("Notes")
                val refNames = remember(noteDraft) {
                    Regex("\\[\\[([^\\]]{1,60})\\]\\]").findAll(noteDraft)
                        .map { it.groupValues[1].trim() }
                        .filter { it.isNotBlank() }
                        .distinct()
                        .toList()
                }
                if (refNames.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        refNames.forEach { ref ->
                            val isCharacter = state is BibleViewModel.UiState.Success &&
                                state.characters.any { it.name.equals(ref, ignoreCase = true) }
                            val isLocation = state is BibleViewModel.UiState.Success &&
                                state.locations.any { it.name.equals(ref, ignoreCase = true) }
                            val pressRef = rememberPressScale()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .pressScale(pressRef)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(com.quillora.novelwriter.core.theme.StageColors.Chip)
                                    .bouncyClick(
                                        pressRef,
                                        onClick = {
                                            expanded = when {
                                                isCharacter -> expanded + "Characters"
                                                isLocation -> expanded + "Worldbuilding"
                                                else -> expanded
                                            }
                                        },
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Image(
                                    painter = painterResource(
                                        when {
                                            isCharacter -> R.drawable.ic_people
                                            isLocation -> R.drawable.ic_map_folded
                                            else -> R.drawable.ic_notebook
                                        },
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = ref,
                                    fontFamily = BalooFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = com.quillora.novelwriter.core.theme.StageColors.Cyan,
                                )
                            }
                        }
                    }
                }
                if (state is BibleViewModel.UiState.Success) {
                    val kindCharacter = stringResource(R.string.bible_kind_character)
                    val kindLocation = stringResource(R.string.bible_kind_location)
                    val canonNames = remember(state.characters, state.locations, kindCharacter, kindLocation) {
                        state.characters.map { it.name to kindCharacter } +
                            state.locations.map { it.name to kindLocation }
                    }
                    val driftWarnings = remember(noteDraft, canonNames) {
                        ContinuityChecker.analyze(noteDraft).names
                            .flatMap { (name, _) ->
                                ContinuityChecker.closeMatches(name, canonNames).map { hit -> name to hit }
                            }
                            .distinct()
                    }
                    driftWarnings.forEach { (name, hit) ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.bible_canon_warning, name, hit.first, hit.second),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = com.quillora.novelwriter.core.theme.StageColors.Warning,
                        )
                    }
                }
            }

            val allExpanded = allKeys.all { it in expanded }
            val press = rememberPressScale()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .pressScale(press)
                    .clip(CircleShape)
                    .background(com.quillora.novelwriter.core.theme.StageColors.CyanBright)
                    .bouncyClick(
                        press,
                        onClick = {
                            expanded = if (allExpanded) emptySet() else allKeys.toSet()
                        },
                    )
                    .padding(vertical = 16.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_open_book),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.bible_view_cta),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = com.quillora.novelwriter.core.theme.StageColors.OnCyan,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = com.quillora.novelwriter.core.theme.StageColors.OnCyan,
                    modifier = Modifier.size(20.dp),
                )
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
private fun BibleAccordionRow(
    iconRes: Int,
    titleRes: Int,
    subRes: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        val press = rememberPressScale()
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(press)
                .clip(RoundedCornerShape(20.dp))
                .background(com.quillora.novelwriter.core.theme.StageColors.Row)
                .bouncyClick(press, onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(titleRes),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = com.quillora.novelwriter.core.theme.StageColors.Ink,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(subRes),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = com.quillora.novelwriter.core.theme.StageColors.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = com.quillora.novelwriter.core.theme.StageColors.CyanBright,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(if (expanded) 180f else 0f),
            )
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = expanded,
            enter = com.quillora.novelwriter.ui.components.panelEnter(),
            exit = com.quillora.novelwriter.ui.components.panelExit(),
        ) {
            Column {
                Spacer(modifier = Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun BiblePanelField(
    text: String,
    onChange: (String) -> Unit,
    counter: String?,
    hint: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0B1D2C))
                .padding(14.dp),
        ) {
            if (text.isEmpty() && hint != null) {
                Text(
                    text = hint,
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = com.quillora.novelwriter.core.theme.StageColors.Dim,
                )
            }
            BasicTextField(
                value = text,
                onValueChange = onChange,
                textStyle = TextStyle(
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = com.quillora.novelwriter.core.theme.StageColors.Ink,
                ),
                cursorBrush = SolidColor(com.quillora.novelwriter.core.theme.StageColors.CyanBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp),
            )
        }
        if (counter != null) {
            Text(
                text = counter,
                fontFamily = BalooFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = com.quillora.novelwriter.core.theme.StageColors.Body,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 4.dp),
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun PanelAddRow(label: String, onClick: () -> Unit) {
    val press = rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(16.dp))
            .background(com.quillora.novelwriter.core.theme.StageColors.Pill)
            .bouncyClick(press, onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = com.quillora.novelwriter.core.theme.StageColors.CyanBright,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = com.quillora.novelwriter.core.theme.StageColors.CyanBright,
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
