package com.deepwork.app.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.text.input.KeyboardCapitalization

@Composable
fun TypedPhraseField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalTextToolbar provides NoPasteTextToolbar) {
        CompactTextField(
            value = value,
            onValueChange = { updatedValue ->
                if (updatedValue.length <= value.length + MAX_TYPED_CHARACTER_DELTA) {
                    onValueChange(updatedValue)
                }
            },
            modifier = modifier,
            placeholder = "CONFIRMATION PHRASE",
            capitalization = KeyboardCapitalization.Characters,
        )
    }
}

private const val MAX_TYPED_CHARACTER_DELTA = 1
