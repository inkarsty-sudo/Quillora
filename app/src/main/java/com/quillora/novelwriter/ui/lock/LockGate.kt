// File: app/src/main/java/com/quillora/novelwriter/ui/lock/LockGate.kt
// Full-screen PIN gate shown above the app while the lock is engaged.

package com.quillora.novelwriter.ui.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R

@Composable
fun LockGate(
    content: @Composable () -> Unit,
    viewModel: LockViewModel = hiltViewModel(),
) {
    val pinLockEnabled by viewModel.pinLockEnabled.collectAsStateWithLifecycle()
    val locked by viewModel.locked.collectAsStateWithLifecycle()

    if (!pinLockEnabled || !locked) {
        content()
        return
    }

    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = stringResource(R.string.lock_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.lock_enter_pin),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )
        OutlinedTextField(
            value = pin,
            onValueChange = {
                pin = it.filter { char -> char.isDigit() }.take(8)
                error = false
            },
            singleLine = true,
            isError = error,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            label = { Text(stringResource(R.string.lock_pin)) },
            modifier = Modifier.width(220.dp),
        )
        if (error) {
            Text(
                text = stringResource(R.string.lock_wrong_pin),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Button(
            onClick = {
                if (!viewModel.unlock(pin)) {
                    error = true
                    pin = ""
                }
            },
            enabled = pin.isNotEmpty(),
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text(stringResource(R.string.lock_unlock))
        }
    }
}
