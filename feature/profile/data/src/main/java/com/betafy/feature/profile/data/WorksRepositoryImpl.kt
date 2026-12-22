package com.betafy.feature.profile.data

import com.betafy.feature.profile.data.ProfileNodes as N
import com.betafy.feature.profile.domain.BetaReadingDraft
import com.betafy.feature.profile.domain.model.NewWork
import com.betafy.feature.profile.domain.repository.WorksRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/**
 * Пишет в те же узлы и поля, которые читает MyProfileRepositoryImpl:
 *   works/{workId}               — writer_id, title, description, word_count, language, status, created_at
 *   work_genres/{workId}/{genreId} = true
 * Поэтому добавленная книга сразу появляется в профиле писателя.
 */
@Singleton
class WorksRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) : WorksRepository {

    override suspend fun addWork(work: NewWork): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Нужно войти в аккаунт"))
        return try {
            val root = database.reference
            val workId = root.child(N.WORKS).push().key
                ?: return Result.failure(IllegalStateException("Не удалось создать книгу"))

            val updates = HashMap<String, Any?>()
            updates["${N.WORKS}/$workId"] = mapOf(
                N.WRITER_ID to uid,
                N.TITLE to work.title,
                N.DESCRIPTION to work.description,
                N.WORD_COUNT to work.wordCount,
                N.LANGUAGE to work.language,
                N.STATUS to work.status,
                "copyright_types" to work.copyrightTypes,
                CREATED_AT to ServerValue.TIMESTAMP
            )
            work.genreIds.forEach { genreId ->
                updates["${N.WORK_GENRES}/$workId/$genreId"] = true
            }

            // Одна атомарная запись: книга и её жанры сохраняются вместе
            withTimeout(TIMEOUT_MS) { root.updateChildren(updates).await() }
            Result.success(workId)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Нет связи с базой. Проверьте интернет"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val text = e.message.orEmpty()
            val message = if (text.contains("permission", ignoreCase = true)) {
                "Нет доступа к сохранению книг, правила базы для works ещё не открыты"
            } else {
                "Не удалось сохранить книгу"
            }
            Result.failure(IllegalStateException(message))
        }
    }

    override suspend fun openBetaReading(draft: BetaReadingDraft): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Нужно войти в аккаунт"))
        draft.problem()?.let { return Result.failure(IllegalArgumentException(it)) }
        return try {
            val id = withTimeout(TIMEOUT_MS) {
                val root = database.reference
                val work = root.child(N.WORKS).child(draft.workId).get().await()
                check(work.child(N.WRITER_ID).value == uid) { "Открыть бета-чтение может только автор книги" }
                val existing = root.child(N.BETA_REQUESTS)
                    .orderByChild(N.WORK_ID).equalTo(draft.workId).get().await()
                val open = existing.children.firstOrNull {
                    it.child(N.STATUS).value?.toString()?.equals("Открыт", ignoreCase = true) == true &&
                        it.child(N.DEADLINE).value?.toString().orEmpty().let { day ->
                            day.isBlank() || day.take(10) >= java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                        }
                }
                if (open != null) return@withTimeout open.key.orEmpty()
                val usedKeys = existing.children.mapNotNull { it.key }.toSet()
                val prefix = "work_" + draft.workId
                var requestKey = prefix
                var sequence = 0
                while (requestKey in usedKeys) {
                    sequence += 1
                    requestKey = "${prefix}_$sequence"
                }
                val ref = root.child(N.BETA_REQUESTS).child(requestKey)
                ref.setValue(
                    mapOf(
                        N.WORK_ID to draft.workId,
                        N.WRITER_ID to uid,
                        N.DESCRIPTION to draft.description,
                        N.COOPERATION_TYPE to draft.cooperationType,
                        "feedback_type_ids" to draft.feedbackTypeIds.toList(),
                        N.STATUS to "Открыт",
                        N.DEADLINE to "",
                        CREATED_AT to ServerValue.TIMESTAMP
                    )
                ).await()
                ref.key ?: error("Не удалось создать запрос")
            }
            Result.success(id)
        } catch (error: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Нет связи с базой. Проверьте интернет"))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val message = if (error.message.orEmpty().contains("permission", ignoreCase = true)) {
                "Не удалось открыть бета-чтение: проверьте доступ к заявкам"
            } else error.message ?: "Не удалось открыть бета-чтение"
            Result.failure(IllegalStateException(message))
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000L
        const val CREATED_AT = "created_at"
    }
}
