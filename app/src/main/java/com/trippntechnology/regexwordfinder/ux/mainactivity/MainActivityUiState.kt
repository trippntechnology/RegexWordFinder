package com.trippntechnology.regexwordfinder.ux.mainactivity

import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class MainActivityUiState(
    val checkboxCheckedFlow: StateFlow<Boolean> = MutableStateFlow(false),
    val excludedCharactersFlow: StateFlow<TextFieldValue> = MutableStateFlow(TextFieldValue("")),
    val includedCharactersFlow: StateFlow<TextFieldValue> = MutableStateFlow(TextFieldValue("")),
    val regexFlow: StateFlow<TextFieldValue> = MutableStateFlow(TextFieldValue("")),
    val resultsFlow: StateFlow<List<String>> = MutableStateFlow(emptyList()),
    /** The word picked by the random word button, highlighted until the next search. */
    val randomWordFlow: StateFlow<String?> = MutableStateFlow(null),

    val onCheckboxChanged: (Boolean) -> Unit = {},
    val onChooseRandomWord: () -> Unit = {},
    val onExcludedCharactersChanged: (TextFieldValue) -> Unit = {},
    val onIncludedCharactersChanged: (TextFieldValue) -> Unit = {},
    val onRegexChanged: (TextFieldValue) -> Unit = {},
    val onClearExcludedCharacters: () -> Unit = {},
    val onClearIncludedCharacters: () -> Unit = {},
    val onClearRegex: () -> Unit = {},
    val onSearch: () -> Unit = {},
)