package com.betafy.feature.search.domain

enum class SearchRole { READER, AUTHOR }
enum class SearchSort { AVAILABLE_FIRST, NAME, WORDS_DESC }

data class PublicProfile(
    val uid: String,
    val role: SearchRole,
    val name: String,
    val username: String,
    val bio: String,
    val language: String,
    val experience: String,
    val genres: Map<String, String> = emptyMap(),
    val competencies: Map<String, String> = emptyMap(),
    val maxWords: Int = 0,
    val available: Boolean = false,
    val cooperation: String = "",
    val price: Double = 0.0,
    val copyrightTypes: List<String> = emptyList()
)

data class BookReadingRequest(
    val cooperation: String,
    val competencies: Set<String> = emptySet(),
    val status: String,
    val deadline: String = ""
) {
    fun isOpen(today: String): Boolean {
        val day = deadline.trim().take(10)
        val hasDate = day.length == 10 && day[4] == '-' && day[7] == '-'
        return status.trim().equals("Открыт", ignoreCase = true) && (!hasDate || day >= today)
    }
}

data class SearchBook(
    val id: String,
    val writerId: String,
    val title: String,
    val description: String,
    val author: String,
    val username: String,
    val wordCount: Int,
    val language: String,
    val genres: List<String>,
    val copyrightTypes: List<String> = emptyList(),
    val genreIds: Set<String> = emptySet(),
    val authorExperience: String = "",
    val readingRequests: List<BookReadingRequest> = emptyList()
)

data class SearchCatalog(
    val profiles: List<PublicProfile>,
    val genres: Map<String, String>,
    val competencies: Map<String, String>,
    val books: List<SearchBook> = emptyList()
)

interface SearchRepository {
    suspend fun loadCatalog(): Result<SearchCatalog>
    suspend fun loadProfile(role: SearchRole, uid: String): Result<PublicProfile?>
}
