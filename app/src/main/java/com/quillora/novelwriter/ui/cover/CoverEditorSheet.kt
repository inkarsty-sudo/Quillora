// File: app/src/main/java/com/quillora/novelwriter/ui/cover/CoverEditorSheet.kt
// The rich cover editor: photo, colour or shape — with a live preview that
// follows the stage accents.

package com.quillora.novelwriter.ui.cover

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.core.theme.BookCoverColors
import com.quillora.novelwriter.core.theme.StageColors
import com.quillora.novelwriter.ui.components.ShapeCover
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import kotlinx.coroutines.launch

data class CoverChoice(
    val color: Int,
    val image: String?,
    val pattern: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverEditorSheet(
    title: String,
    seed: Int,
    initial: CoverChoice,
    onDismiss: () -> Unit,
    onApply: (CoverChoice) -> Unit,
    viewModel: CoverEditorViewModel = hiltViewModel(),
) {
    var color by remember { mutableStateOf(initial.color) }
    var image by remember { mutableStateOf(initial.image) }
    var pattern by remember { mutableIntStateOf(initial.pattern) }
    var mode by remember {
        mutableIntStateOf(
            when {
                initial.image != null -> 0
                initial.color != 0 -> 1
                else -> 2
            },
        )
    }
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                image = viewModel.saveCover(uri)
                color = 0
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StageColors.Row,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.cover_editor_title),
                fontFamily = BalooFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = StageColors.Ink,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                CoverPreview(
                    title = title,
                    seed = seed,
                    color = color,
                    image = image,
                    pattern = pattern,
                    modifier = Modifier.size(width = 96.dp, height = 132.dp),
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModeChip(
                        label = stringResource(R.string.cover_mode_photo),
                        selected = mode == 0,
                        onClick = {
                            mode = 0
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    )
                    ModeChip(
                        label = stringResource(R.string.cover_mode_color),
                        selected = mode == 1,
                        onClick = { mode = 1 },
                    )
                    ModeChip(
                        label = stringResource(R.string.cover_mode_shape),
                        selected = mode == 2,
                        onClick = {
                            mode = 2
                            color = 0
                        },
                    )
                }
            }

            when (mode) {
                0 -> {
                    val press = rememberPressScale()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .pressScale(press)
                            .clip(RoundedCornerShape(16.dp))
                            .background(StageColors.Chip)
                            .bouncyClick(
                                press,
                                onClick = {
                                    picker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly,
                                        ),
                                    )
                                },
                            )
                            .padding(16.dp),
                    ) {
                        Text(
                            text = stringResource(
                                if (image == null) R.string.cover_pick_photo else R.string.cover_replace_photo,
                            ),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = StageColors.Cyan,
                        )
                    }
                }
                1 -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(6),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(120.dp),
                    ) {
                        items(BookCoverColors.All.map { it.value }) { value ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(value))
                                    .clickable {
                                        color = value
                                        image = null
                                    },
                            ) {
                                if (color == value && image == null) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(StageColors.OnCyan),
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PatternChip(
                            label = stringResource(R.string.cover_pattern_auto),
                            seed = seed,
                            forced = -1,
                            selected = pattern == -1,
                            onClick = { pattern = -1; color = 0; image = null },
                        )
                        PatternChip(
                            label = stringResource(R.string.cover_pattern_horizon),
                            seed = seed,
                            forced = 0,
                            selected = pattern == 0,
                            onClick = { pattern = 0; color = 0; image = null },
                        )
                        PatternChip(
                            label = stringResource(R.string.cover_pattern_arch),
                            seed = seed,
                            forced = 1,
                            selected = pattern == 1,
                            onClick = { pattern = 1; color = 0; image = null },
                        )
                        PatternChip(
                            label = stringResource(R.string.cover_pattern_ribbon),
                            seed = seed,
                            forced = 2,
                            selected = pattern == 2,
                            onClick = { pattern = 2; color = 0; image = null },
                        )
                    }
                }
            }

            val apply = rememberPressScale()
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .pressScale(apply)
                    .clip(RoundedCornerShape(24.dp))
                    .background(StageColors.CyanBright)
                    .bouncyClick(
                        apply,
                        onClick = { onApply(CoverChoice(color, image, pattern)) },
                    )
                    .padding(vertical = 15.dp),
            ) {
                Text(
                    text = stringResource(R.string.cover_apply),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = StageColors.OnCyan,
                )
            }
        }
    }
}

@Composable
private fun CoverPreview(
    title: String,
    seed: Int,
    color: Int,
    image: String?,
    pattern: Int,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    if (image != null) {
        AsyncImage(
            model = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(shape),
        )
        return
    }
    if (color != 0) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(Color(color)),
        ) {
            Text(
                text = title.trim().firstOrNull()?.uppercase() ?: "Q",
                fontFamily = BalooFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                color = if (Color(color).red > 0.6f) Color(0xFF1A1510) else Color(0xFFF7F2E9),
                modifier = Modifier.padding(start = 10.dp, top = 6.dp),
            )
        }
        return
    }
    ShapeCover(
        seed = if (pattern >= 0) pattern * 7 + 1 else seed,
        pattern = pattern,
        modifier = modifier.clip(shape),
    )
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val press = rememberPressScale()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) StageColors.Highlight else StageColors.Chip)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (selected) StageColors.Cyan else StageColors.Body,
        )
    }
}

@Composable
private fun PatternChip(
    label: String,
    seed: Int,
    forced: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val press = rememberPressScale()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .pressScale(press)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) StageColors.Highlight else StageColors.Chip)
            .bouncyClick(press, onClick = onClick)
            .padding(8.dp),
    ) {
        ShapeCover(
            seed = if (forced >= 0) forced * 7 + 1 else seed,
            pattern = forced,
            modifier = Modifier
                .size(width = 52.dp, height = 68.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = BalooFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = if (selected) StageColors.Cyan else StageColors.Body,
        )
    }
}
