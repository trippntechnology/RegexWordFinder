package com.trippntechnology.regexwordfinder.ux.mainactivity

import android.app.Application
import android.widget.Toast
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trippntechnology.regexwordfinder.ext.stateInDefault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath
import okio.assetfilesystem.asFileSystem
import java.time.LocalDateTime
import kotlin.random.Random

class MainActivityViewModel(
    private val application: Application,
) : ViewModel() {

    private val random = Random(LocalDateTime.now().nano)
    private val excludedCharactersFlow = MutableStateFlow(TextFieldValue(""))
    private val includedCharactersFlow = MutableStateFlow(TextFieldValue(""))
    private val regexFlow = MutableStateFlow(TextFieldValue(""))
    private val checkboxCheckedFlow = MutableStateFlow(false)
    private val completeWords: List<String>
    private val popularWords: List<String>

    private val resultsFlow = MutableStateFlow<List<String>>(emptyList())
    private val scrollToWordFlow = MutableStateFlow<String?>(null)

    val uiState = MainActivityUiState(
        checkboxCheckedFlow = checkboxCheckedFlow.stateInDefault(viewModelScope, false),
        excludedCharactersFlow = excludedCharactersFlow.stateInDefault(viewModelScope, TextFieldValue("")),
        includedCharactersFlow = includedCharactersFlow.stateInDefault(viewModelScope, TextFieldValue("")),
        regexFlow = regexFlow.stateInDefault(viewModelScope, TextFieldValue("")),
        resultsFlow = resultsFlow.stateInDefault(viewModelScope, emptyList()),
        scrollToWordFlow = scrollToWordFlow,

        onCheckboxChanged = ::onCheckboxChanged,
        onChooseRandomWord = ::onChooseRandomWord,
        onExcludedCharactersChanged = { excludedCharactersFlow.value = it },
        onIncludedCharactersChanged = { includedCharactersFlow.value = it },
        onRegexChanged = { regexFlow.value = it },
        onClearExcludedCharacters = { clearField(excludedCharactersFlow) },
        onClearIncludedCharacters = { clearField(includedCharactersFlow) },
        onClearRegex = { clearField(regexFlow) },
        onSearch = ::onSearch,
    )

    init {
        val assetFileSystem = application.assets.asFileSystem()
        val completeWordsPath = "words_dictionary.json".toPath()
        val popularWordsPath = "popular_dictionary.json".toPath()

        val completeWordsContents = assetFileSystem.read(completeWordsPath) { readUtf8() }
        completeWords = Json.decodeFromString<Map<String, Int>>(completeWordsContents).filter { it.value > 0 }.map { it.key }

        val popularWordsContents = assetFileSystem.read(popularWordsPath) { readUtf8() }
        popularWords = Json.decodeFromString<Map<String, Int>>(popularWordsContents).filter { it.value > 0 }.map { it.key }

        resultsFlow.value = completeWords
    }

    private fun clearField(field: MutableStateFlow<TextFieldValue>) {
        field.value = TextFieldValue("")
        onSearch()
    }

    private fun onChooseRandomWord() {
        val currentResults = resultsFlow.value
        if (currentResults.isNotEmpty()) {
            var randomWord: String? = null
            repeat(MAX_UNIQUE_WORD_ATTEMPTS) {
                val candidate = currentResults[random.nextInt(currentResults.size)]
                if (candidate.hasAllUniqueCharacters()) {
                    randomWord = candidate
                    return@repeat
                }
            }
            if (randomWord == null) {
                randomWord = currentResults[random.nextInt(currentResults.size)]
            }
            scrollToWordFlow.value = randomWord
            Toast.makeText(application, randomWord, Toast.LENGTH_SHORT).show()
        }
    }

    private fun String.hasAllUniqueCharacters(): Boolean = toSet().size == length

    private fun onCheckboxChanged(checked: Boolean) {
        checkboxCheckedFlow.value = checked
        onSearch()
    }

    private fun onSearch() {
        resultsFlow.value = if (checkboxCheckedFlow.value) popularWords else completeWords
        val patterns = listOf(
            excludedCharactersPattern(excludedCharactersFlow.value.text),
            includedCharactersPattern(includedCharactersFlow.value.text),
            regexFlow.value.text,
        )
        patterns.forEach { pattern ->
            resultsFlow.value = if (pattern.isNotBlank()) {
                try {
                    val regex = Regex(pattern = pattern, option = RegexOption.IGNORE_CASE)
                    resultsFlow.value.mapNotNull { word -> if (regex.matches(word)) word else null }
                } catch (ignore: Exception) {
                    resultsFlow.value
                }
            } else resultsFlow.value
        }
    }

    private companion object {
        const val MAX_UNIQUE_WORD_ATTEMPTS = 3
    }
}

internal fun excludedCharactersPattern(characters: String): String =
    characters.filterNot(Char::isWhitespace)
        .toList()
        .distinct()
        .joinToString(separator = "") { "(?!.*${Regex.escape(it.toString())})" } + ".*"

internal fun includedCharactersPattern(characters: String): String =
    characters.filterNot(Char::isWhitespace)
        .toList()
        .distinct()
        .joinToString(separator = "") { "(?=.*${Regex.escape(it.toString())})" } + ".*"
