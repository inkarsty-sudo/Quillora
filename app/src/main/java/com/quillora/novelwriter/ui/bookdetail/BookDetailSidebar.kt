// File: app/src/main/java/com/quillora/novelwriter/ui/bookdetail/BookDetailSidebar.kt
// The book hub drawer: create, view and every book tool — no drop menus.

package com.quillora.novelwriter.ui.bookdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.SectionLabel

/**
 * Book hub drawer: create and view controls on top, every book tool below.
 */
@Composable
fun BookDetailSidebar(
    corkboardMode: Boolean,
    onAddPart: () -> Unit,
    onAddChapter: () -> Unit,
    onToggleView: () -> Unit,
    onSearch: () -> Unit,
    onEditBook: () -> Unit,
    onBible: () -> Unit,
    onResearch: () -> Unit,
    onTimeline: () -> Unit,
    onPlotGrid: () -> Unit,
    onRelationships: () -> Unit,
    onNames: () -> Unit,
    onReview: () -> Unit,
    onStats: () -> Unit,
    onExport: () -> Unit,
    treeContent: @Composable (() -> Unit)? = null,
) {
    ModalDrawerSheet(
        drawerContainerColor = com.quillora.novelwriter.core.theme.StageColors.Canvas,
        drawerContentColor = com.quillora.novelwriter.core.theme.StageColors.Ink,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.bookdetail_sidebar_title),
                fontFamily = com.quillora.novelwriter.core.theme.BalooFamily,
                fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineSmall,
                color = com.quillora.novelwriter.core.theme.StageColors.Ink,
                modifier = Modifier.padding(start = 24.dp, end = 28.dp, top = 24.dp, bottom = 10.dp),
            )
            SectionLabel(
                text = stringResource(R.string.bookdetail_sidebar_create),
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
            )
            ToolRow(Icons.Default.Add, R.string.bookdetail_new_part, onAddPart)
            ToolRow(Icons.Default.List, R.string.bookdetail_new_chapter, onAddChapter)
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
            SectionLabel(
                text = stringResource(R.string.bookdetail_sidebar_view),
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
            )
            ToolRow(
                icon = if (corkboardMode) Icons.Default.List else Icons.Default.GridView,
                labelRes = if (corkboardMode) {
                    R.string.bookdetail_view_outline
                } else {
                    R.string.bookdetail_view_corkboard
                },
                onClick = onToggleView,
            )
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
            SectionLabel(
                text = stringResource(R.string.bookdetail_sidebar_tools),
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp),
            )
            ToolRow(Icons.Default.Search, R.string.search_title, onSearch)
            ToolRow(Icons.Default.Create, R.string.settings_edit_book, onEditBook)
            ToolRow(Icons.AutoMirrored.Filled.MenuBook, R.string.bible_title, onBible)
            ToolRow(Icons.Default.Folder, R.string.research_title, onResearch)
            ToolRow(Icons.Default.DateRange, R.string.timeline_title, onTimeline)
            ToolRow(Icons.Default.GridView, R.string.plot_grid_title, onPlotGrid)
            ToolRow(Icons.Default.Person, R.string.relationships_title, onRelationships)
            ToolRow(Icons.Default.Face, R.string.names_title, onNames)
            ToolRow(Icons.Default.CheckCircle, R.string.review_title, onReview)
            ToolRow(Icons.Default.Info, R.string.stats_title, onStats)
            ToolRow(Icons.Default.Share, R.string.export_title, onExport)
        }
        if (treeContent != null) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                color = com.quillora.novelwriter.core.theme.StageColors.Chip,
            )
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                treeContent()
            }
        }
        }
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    labelRes: Int,
    onClick: () -> Unit,
) {
    val press = com.quillora.novelwriter.ui.components.rememberPressScale()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .pressScale(press)
            .clip(RoundedCornerShape(20.dp))
            .background(com.quillora.novelwriter.core.theme.StageColors.Row)
            .bouncyClick(press, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        com.quillora.novelwriter.ui.settings.SettingsIconTile(icon = icon, size = 32.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            color = com.quillora.novelwriter.core.theme.StageColors.Ink,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}
