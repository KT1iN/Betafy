package com.betafy.feature.search.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BookCopyrightFilterTest {
    private fun book(id: String, vararg kinds: String) = SearchBook(
        id = id,
        writerId = "author",
        title = id,
        description = "Описание",
        author = "Автор",
        username = "writer",
        wordCount = 1000,
        language = "Русский",
        genres = emptyList(),
        copyrightTypes = kinds.toList()
    )

    private val books = listOf(
        book("a", "ориджинал"),
        book("b", "фанфик"),
        book("c", "ориджинал", "фанфик"),
        book("legacy")
    )

    @Test
    fun blankFilterKeepsLegacyBooksAndSelectedTypesUseOr() {
        assertEquals(listOf("a", "b", "c", "legacy"), filterBooks(books, "").map { it.id })
        assertEquals(
            listOf("a", "c"),
            filterBooks(books, "", SearchFilters(copyrightTypes = setOf("Ориджинал"))).map { it.id }
        )
        assertEquals(
            listOf("a", "b", "c"),
            filterBooks(books, "", SearchFilters(copyrightTypes = setOf("Ориджинал", "Фанфик"))).map { it.id }
        )
    }

    @Test
    fun copyrightWorksTogetherWithUsernameAndLanguageFilters() {
        assertEquals(
            listOf("b", "c"),
            filterBooks(books, "@writer", SearchFilters(copyrightTypes = setOf("Фанфик"))).map { it.id }
        )
        assertEquals(
            emptyList<String>(),
            filterBooks(books, "", SearchFilters(language = "English", copyrightTypes = setOf("Фанфик"))).map { it.id }
        )
    }
}
