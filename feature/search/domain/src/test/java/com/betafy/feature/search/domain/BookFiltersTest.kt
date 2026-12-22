package com.betafy.feature.search.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BookFiltersTest {
    private val today = "2026-12-22"
    private fun request(
        format: String = "бесплатно",
        feedback: Set<String> = setOf("plot"),
        status: String = "Открыт",
        deadline: String = ""
    ) = BookReadingRequest(format, feedback, status, deadline)

    private fun book(
        id: String,
        words: Int = 40_000,
        genres: Set<String> = setOf("fantasy"),
        language: String = "Русский",
        experience: String = "1–3 года",
        requests: List<BookReadingRequest> = emptyList()
    ) = SearchBook(
        id, "writer", id, "Описание", "Автор", "writer", words, language,
        genres.toList(), listOf("Ориджинал"), genres, experience, requests
    )

    private fun ids(books: List<SearchBook>, filters: SearchFilters = SearchFilters(), query: String = "") =
        filterBooks(books, query, filters, today = today).map { it.id }

    @Test fun genresUseIdsAndSelectedGenresAreAlternatives() {
        val books = listOf(book("a"), book("b", genres = setOf("detective")), book("c", genres = emptySet()))
        assertEquals(listOf("a"), ids(books, SearchFilters(genres = setOf("fantasy"))))
        assertEquals(listOf("a", "b"), ids(books, SearchFilters(genres = setOf("fantasy", "detective"))))
    }

    @Test fun volumeLanguageExperienceAndUsernameCombine() {
        val books = listOf(book("a", words = 80_000), book("b"), book("c", language = "English"))
        val filters = SearchFilters(minWords = 50_000, language = "Русский", experience = setOf("1–3 года"))
        assertEquals(listOf("a"), ids(books, filters, "@writer"))
        assertEquals(emptyList<String>(), ids(books, filters, "@unknown"))
    }

    @Test fun openFilterExcludesClosedAndExpiredRequestsButIncludesDeadlineDay() {
        val books = listOf(
            book("a", requests = listOf(request(deadline = today))),
            book("b", requests = listOf(request(status = "Закрыт"))),
            book("c", requests = listOf(request(deadline = "2026-12-21"))),
            book("d"),
            book("e", requests = listOf(request()))
        )
        assertEquals(listOf("a", "e"), ids(books, SearchFilters(availableOnly = true)))
        assertEquals(listOf("a", "b", "c", "d", "e"), ids(books))
    }

    @Test fun cooperationAndFeedbackMustMatchTheSameOpenRequest() {
        val split = book("a", requests = listOf(
            request("бесплатно", setOf("style")),
            request("платно", setOf("plot"))
        ))
        val match = book("b", requests = listOf(request("бесплатно", setOf("plot"))))
        val filters = SearchFilters(cooperation = setOf("бесплатно"), competencies = setOf("plot"))
        assertEquals(listOf("b"), ids(listOf(split, match), filters))
    }

    @Test fun closedRequestsCannotSupplyCooperationOrFeedback() {
        val closed = book("a", requests = listOf(request(status = "Закрыт")))
        val open = book("b", requests = listOf(request("БЕСПЛАТНО", setOf("plot", "style"))))
        assertEquals(listOf("b"), ids(listOf(closed, open), SearchFilters(cooperation = setOf("бесплатно"))))
        assertEquals(listOf("b"), ids(listOf(closed, open), SearchFilters(competencies = setOf("plot", "style"))))
    }

    @Test fun sortingIsDeterministicAndRespectsReadingTimeAndAvailability() {
        val books = listOf(book("b", words = 90_000), book("a", words = 20_000, requests = listOf(request())))
        assertEquals(listOf("b", "a"), filterBooks(books, "", sort = SearchSort.WORDS_DESC, today = today).map { it.id })
        assertEquals(listOf("a", "b"), filterBooks(books, "", sort = SearchSort.AVAILABLE_FIRST, today = today).map { it.id })
    }

    @Test fun resetKeepsLegacyBooksWithoutRequestsOrNewFields() {
        val books = listOf(book("legacy"))
        assertEquals(emptyList<String>(), ids(books, SearchFilters(availableOnly = true)))
        assertEquals(listOf("legacy"), ids(books, SearchFilters()))
    }
}
