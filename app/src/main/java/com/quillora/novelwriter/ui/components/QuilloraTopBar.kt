// File: app/src/main/java/com/quillora/novelwriter/ui/components/QuilloraTopBar.kt
// Shared stage page header: bare back arrow, the Quillora wordmark in bright
// cyan, and the Save pill — exactly as the display references show it.

package com.quillora.novelwriter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.core.theme.StageColors
import com.quillora.novelwriter.ui.components.bouncyClick
import com.quillora.novelwriter.ui.components.pressScale
import com.quillora.novelwriter.ui.components.rememberPressScale

@Composable
fun QuilloraTopBar(
    onBack: () -> Unit,
    onSave: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .bouncyClick(rememberPressScale(), onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.editor_back),
                tint = StageColors.CyanBright,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = "Quillora",
            fontFamily = BalooFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = StageColors.CyanBright,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (onSave != null) {
            val press = rememberPressScale()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .pressScale(press)
                    .clip(CircleShape)
                    .background(StageColors.SavePill)
                    .bouncyClick(press, onClick = onSave)
                    .padding(horizontal = 18.dp, vertical = 11.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    tint = StageColors.CyanBright,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.quillora_save),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = StageColors.CyanBright,
                )
            }
        }
    }
}
