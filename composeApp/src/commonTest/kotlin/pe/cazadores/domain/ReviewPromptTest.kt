package pe.cazadores.domain

import kotlinx.coroutines.test.runTest
import pe.cazadores.domain.repository.ReviewStats
import pe.cazadores.domain.repository.TimeProvider
import pe.cazadores.domain.usecase.ReviewPolicy
import pe.cazadores.domain.usecase.ReviewPromptUseCase
import pe.cazadores.testing.FakeFavoritesRepository
import pe.cazadores.testing.FakeReviewRepository
import pe.cazadores.testing.criminal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReviewPromptTest {
    private val day = 86_400_000L
    private val fresh = ReviewStats(firstOpenAt = 0, lastAskedAt = null)

    @Test fun asksWithThreeSavedAfterTwoDays() {
        assertTrue(ReviewPolicy.shouldAsk(3, fresh, adShownThisSession = false, nowMillis = 2 * day))
    }

    @Test fun waitsForSavedDaysAndFirstOpen() {
        assertFalse(ReviewPolicy.shouldAsk(2, fresh, false, 10 * day), "Menos de 3 guardados")
        assertFalse(ReviewPolicy.shouldAsk(3, fresh, false, 2 * day - 1), "Menos de 2 días")
        assertFalse(ReviewPolicy.shouldAsk(3, fresh.copy(firstOpenAt = null), false, 10 * day), "Sin primera apertura")
    }

    @Test fun skipsAfterRewardedAdInSession() {
        assertFalse(ReviewPolicy.shouldAsk(3, fresh, adShownThisSession = true, nowMillis = 10 * day))
    }

    @Test fun waits120DaysBetweenAsks() {
        val asked = fresh.copy(lastAskedAt = 5 * day)
        assertFalse(ReviewPolicy.shouldAsk(3, asked, false, 125 * day - 1))
        assertTrue(ReviewPolicy.shouldAsk(3, asked, false, 125 * day))
    }

    @Test fun countsDistinctSavedPostersNotTaps() = runTest {
        val favorites = FakeFavoritesRepository()
        val prompt = ReviewPromptUseCase(FakeReviewRepository(fresh), favorites, TimeProvider { 10 * day })
        repeat(3) {
            favorites.save(criminal("A"))
            assertFalse(prompt.shouldAskAfterSave(), "Guardar, quitar y volver a guardar el mismo no suma")
            favorites.remove("A")
        }
        favorites.save(criminal("A"))
        favorites.save(criminal("B"))
        favorites.save(criminal("C"))
        assertTrue(prompt.shouldAskAfterSave())
    }

    @Test fun onlyMarkAskedRecordsTheAsk() = runTest {
        var now = 0L
        val repo = FakeReviewRepository()
        val favorites = FakeFavoritesRepository().apply { listOf("A", "B", "C").forEach { save(criminal(it)) } }
        val prompt = ReviewPromptUseCase(repo, favorites, TimeProvider { now })
        prompt.markFirstOpen()
        now = 3 * day
        prompt.markFirstOpen()
        assertEquals(0L, repo.stats.firstOpenAt, "La primera apertura no se pisa")

        assertTrue(prompt.shouldAskAfterSave())
        assertNull(repo.stats.lastAskedAt, "Decidir no cuenta como pedida")
        prompt.markAsked()
        assertEquals(3 * day, repo.stats.lastAskedAt)
        assertFalse(prompt.shouldAskAfterSave(), "Recién pedida: espera 120 días")
    }

    @Test fun adInSessionBlocksTheAsk() = runTest {
        val favorites = FakeFavoritesRepository().apply { listOf("A", "B", "C").forEach { save(criminal(it)) } }
        val prompt = ReviewPromptUseCase(FakeReviewRepository(fresh), favorites, TimeProvider { 10 * day })
        prompt.noteAdShown()
        assertFalse(prompt.shouldAskAfterSave())
    }
}
