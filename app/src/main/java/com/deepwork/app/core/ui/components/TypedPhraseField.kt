package com.deepwork.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.White

@Composable
fun TypedPhraseField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalTextToolbar provides NoPasteTextToolbar) {
        OutlinedTextField(
            value = value,
            onValueChange = { updatedValue ->
                if (updatedValue.length <= value.length + MAX_TYPED_CHARACTER_DELTA) {
                    onValueChange(updatedValue)
                }
            },
            modifier = modifier.fillMaxWidth(),
            label = { Text("CONFIRMATION PHRASE") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = White,
                    unfocusedBorderColor = Graphite,
                    focusedLabelColor = White,
                ),
        )
    }
}

private const val MAX_TYPED_CHARACTER_DELTA = 1
