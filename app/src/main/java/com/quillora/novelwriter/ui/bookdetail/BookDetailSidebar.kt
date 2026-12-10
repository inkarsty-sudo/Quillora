// File: app/src/main/java/com/quillora/novelwriter/ui/bookdetail/BookDetailSidebar.kt
// The book hub drawer: create, view and every book tool — no drop menus.

package com.quillora.novelwriter.ui.bookdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
) {
    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.bookdetail_sidebar_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp, bottom = 8.dp),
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
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    labelRes: Int,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        icon = { Icon(icon, contentDescription = null) },
        label = { Text(stringResource(labelRes)) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
    )
}
