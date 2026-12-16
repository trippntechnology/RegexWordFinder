package com.trippntechnology.regexwordfinder.ux.mainactivity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trippntechnology.regexwordfinder.ui.icons.Die
import com.trippntechnology.regexwordfinder.ui.theme.AppTheme
import com.trippntechnology.regexwordfinder.ui.widget.FilterTextField
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun MainActivityScreen(viewModel: MainActivityViewModel = koinViewModel()) {
    MainActivityContent(viewModel.uiState)
}

@Composable
private fun MainActivityContent(uiState: MainActivityUiState) {
    val excludedCharacters by uiState.excludedCharactersFlow.collectAsStateWithLifecycle()
    val includedCharacters by uiState.includedCharactersFlow.collectAsStateWithLifecycle()
    val regex by uiState.regexFlow.collectAsStateWithLifecycle()
    val results by uiState.resultsFlow.collectAsStateWithLifecycle()
    val isChecked by uiState.checkboxCheckedFlow.collectAsStateWithLifecycle()
    val randomWord by uiState.randomWordFlow.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    var regexFieldFocused by remember { mutableStateOf(false) }

    // For scrolling to a word
    val listState = remember { LazyListState() }
    val coroutineScope = rememberCoroutineScope()
    // Scroll when requested
    LaunchedEffect(uiState.randomWordFlow, results) {
        uiState.randomWordFlow.collectLatest { word ->
            if (word != null) {
                val index = results.indexOf(word)
                if (index >= 0) {
                    coroutineScope.launch {
                        listState.animateScrollToItem(index / 2)
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("Regex Word Finder") },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Popular", fontSize = 12.sp)
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = uiState.onCheckboxChanged
                        )
                    }
                    IconButton(onClick = uiState.onChooseRandomWord) {
                        Icon(
                            imageVector = Icons.Outlined.Die,
                            contentDescription = "Random word"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (regexFieldFocused) {
                FloatingActionButton(
                    onClick = {
                        uiState.onRegexChanged(insertNegatedCharacterClass(regex))
                        focusRequester.requestFocus()
                    }
                ) {
                    Text("[^]")
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Column {
                QueryFields(
                    excludedCharacters = excludedCharacters,
                    includedCharacters = includedCharacters,
                    regex = regex,
                    uiState = uiState,
                    focusRequester = focusRequester,
                    onRegexFocusChanged = { regexFieldFocused = it },
                )
                ResultsInfo(
                    count = results.size,
                    randomWord = randomWord,
                )
            }
            ResultsList(results = results, randomWord = randomWord, listState = listState)
        }
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}

@Composable
private fun QueryFields(
    excludedCharacters: TextFieldValue,
    includedCharacters: TextFieldValue,
    regex: TextFieldValue,
    uiState: MainActivityUiState,
    focusRequester: FocusRequester,
    onRegexFocusChanged: (Boolean) -> Unit,
) {
    FilterTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        query = excludedCharacters,
        label = "Excluded characters",
        placeholder = "Spaces ignored",
        onQueryChange = uiState.onExcludedCharactersChanged,
        onSearch = uiState.onSearch,
        onClear = uiState.onClearExcludedCharacters,
    )
    FilterTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        query = includedCharacters,
        label = "Included characters",
        placeholder = "Spaces ignored",
        onQueryChange = uiState.onIncludedCharactersChanged,
        onSearch = uiState.onSearch,
        onClear = uiState.onClearIncludedCharacters,
    )
    FilterTextField(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { onRegexFocusChanged(it.isFocused) },
        query = regex,
        label = "Regex",
        placeholder = "Regex",
        onQueryChange = uiState.onRegexChanged,
        onSearch = uiState.onSearch,
        onClear = uiState.onClearRegex,
    )
}

private fun insertNegatedCharacterClass(regex: TextFieldValue): TextFieldValue {
    val start = regex.selection.min
    val end = regex.selection.max
    val text = regex.text.replaceRange(start, end, "[^]")
    return TextFieldValue(
        text = text,
        selection = TextRange(start + 2),
    )
}

@Composable
private fun ResultsInfo(count: Int, randomWord: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (randomWord != null) {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = Icons.Outlined.Die,
                contentDescription = "Random word",
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                modifier = Modifier.padding(start = 4.dp),
                text = randomWord,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = "Count: $count",
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ResultsList(
    results: List<String>,
    randomWord: String?,
    listState: LazyListState
) {
    LazyColumn(state = listState) {
        items(results.chunked(2)) { result ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                result.forEach { word ->
                    val isRandomWord = word == randomWord
                    Text(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .background(if (isRandomWord) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                            .padding(horizontal = 4.dp),
                        text = word,
                        color = if (isRandomWord) MaterialTheme.colorScheme.onPrimaryContainer else Color.Unspecified,
                        fontWeight = if (isRandomWord) FontWeight.Bold else null,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun Preview() {
    val wordsList = listOf(
        "apple", "banana", "cherry", "date", "fig",
        "grape", "kiwi", "lemon", "mango", "orange",
        "peach", "pear", "plum", "quince", "raspberry",
        "strawberry", "tangerine", "watermelon", "apricot", "blueberry"
    )
    val uiState = MainActivityUiState(
        resultsFlow = MutableStateFlow(wordsList),
        randomWordFlow = MutableStateFlow("cherry"),
    )
    AppTheme { MainActivityContent(uiState) }
}
