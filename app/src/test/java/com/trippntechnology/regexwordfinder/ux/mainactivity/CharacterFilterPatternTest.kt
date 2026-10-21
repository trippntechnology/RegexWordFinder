package com.trippntechnology.regexwordfinder.ux.mainactivity

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterFilterPatternTest {
    @Test
    fun `excluded characters removes words containing any entered character`() {
        val regex = Regex(excludedCharactersPattern("a e"), RegexOption.IGNORE_CASE)

        assertFalse(regex.matches("apple"))
        assertFalse(regex.matches("pear"))
        assertTrue(regex.matches("fig"))
    }

    @Test
    fun `included characters requires every entered character`() {
        val regex = Regex(includedCharactersPattern("a e"), RegexOption.IGNORE_CASE)

        assertTrue(regex.matches("pear"))
        assertFalse(regex.matches("plum"))
        assertFalse(regex.matches("fig"))
    }

    @Test
    fun `character patterns treat regex syntax as literal characters`() {
        val excludedRegex = Regex(excludedCharactersPattern(".*"))
        val includedRegex = Regex(includedCharactersPattern(".*"))

        assertTrue(excludedRegex.matches("word"))
        assertTrue(includedRegex.matches("something.*"))
        assertFalse(includedRegex.matches("something."))
        assertFalse(includedRegex.matches("something"))
    }
}
