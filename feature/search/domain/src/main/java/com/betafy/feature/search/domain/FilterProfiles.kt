package com.betafy.feature.search.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SearchFilters(
    val genres: Set<String> = emptySet(),
    val competencies: Set<String> = emptySet(),
    val cooperation: Set<String> = emptySet(),
    val minWords: Int = 0,
    val availableOnly: Boolean = false,
    val language: String? = null,
    val experience: Set<String> = emptySet(),
    val copyrightTypes: Set<String> = emptySet()
)

fun filterProfiles(
    profiles: List<PublicProfile>,
    role: SearchRole,
    query: String,
    filters: SearchFilters,
    sort: SearchSort
): List<PublicProfile> {
    val words = query.searchWords()
    val byName = compareBy<PublicProfile> { it.name.normalized() }.thenBy { it.uid }
    val order = when {
        role == SearchRole.AUTHOR || sort == SearchSort.NAME -> byName
        sort == SearchSort.AVAILABLE_FIRST -> compareByDescending(PublicProfile::available).then(byName)
        else -> compareByDescending(PublicProfile::maxWords).then(byName)
    }
    return profiles.filter { profile ->
        profile.role == role &&
            (filters.language == null || profile.language == filters.language) &&
            (filters.experience.isEmpty() || profile.experience in filters.experience) &&
            (role == SearchRole.AUTHOR || profile.matchesReaderFilters(filters)) &&
            profile.matchesWords(words)
    }.sortedWith(order)
}

private fun PublicProfile.matchesReaderFilters(filters: SearchFilters): Boolean =
    (!filters.availableOnly || available) &&
        maxWords >= filters.minWords &&
        (filters.genres.isEmpty() || genres.keys.any { it in filters.genres }) &&
        (filters.competencies.isEmpty() || competencies.keys.any { it in filters.competencies }) &&
        (filters.cooperation.isEmpty() || cooperation.normalized() in filters.cooperation) &&
        (filters.copyrightTypes.isEmpty() || copyrightTypes.any { saved -> filters.copyrightTypes.any { it.trim().equals(saved.trim(), ignoreCase = true) } })

private fun PublicProfile.matchesWords(words: List<String>): Boolean {
    if (words.isEmpty()) return true
    val fields = (listOf(name, username, bio) + genres.values + competencies.values).map(String::normalized)
    return words.all { word -> matchesWord(word, username, fields) }
}

fun filterBooks(
    books: List<SearchBook>,
    query: String,
    filters: SearchFilters = SearchFilters(),
    sort: SearchSort = SearchSort.NAME,
    today: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
): List<SearchBook> {
    val words = query.searchWords()
    val byTitle = compareBy<SearchBook> { it.title.normalized() }.thenBy { it.id }
    val order = when (sort) {
        SearchSort.NAME -> byTitle
        SearchSort.WORDS_DESC -> compareByDescending(SearchBook::wordCount).then(byTitle)
        SearchSort.AVAILABLE_FIRST -> compareByDescending<SearchBook> {
            it.readingRequests.any { request -> request.isOpen(today) }
        }.then(byTitle)
    }
    return books.filter { book ->
        val fields = (listOf(book.title, book.description, book.author, book.username) + book.genres)
            .map(String::normalized)
        val needsRequest = filters.availableOnly || filters.cooperation.isNotEmpty() || filters.competencies.isNotEmpty()
        (filters.language == null || book.language == filters.language) &&
            book.wordCount >= filters.minWords &&
            (filters.genres.isEmpty() || book.genreIds.any { it in filters.genres }) &&
            (filters.experience.isEmpty() || book.authorExperience in filters.experience) &&
            (filters.copyrightTypes.isEmpty() || book.copyrightTypes.any { saved -> filters.copyrightTypes.any { it.trim().equals(saved.trim(), ignoreCase = true) } }) &&
            (!needsRequest || book.readingRequests.any { request ->
                request.isOpen(today) &&
                    (filters.cooperation.isEmpty() || request.cooperation.normalized() in filters.cooperation) &&
                    (filters.competencies.isEmpty() || request.competencies.any { it in filters.competencies })
            }) &&
            words.all { word -> matchesWord(word, book.username, fields) }
    }.sortedWith(order)
}

private fun String.searchWords(): List<String> =
    trim().normalized().split(Regex("\\s+")).filter { it.isNotEmpty() && it != "@" }

private fun matchesWord(word: String, username: String, fields: List<String>): Boolean =
    if (word.startsWith('@')) word.drop(1) in username.normalized() else fields.any { word in it }

private fun String.normalized(): String = lowercase().replace('ё', 'е')
