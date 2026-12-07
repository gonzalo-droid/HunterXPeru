package pe.cazadores.domain.usecase

import kotlinx.coroutines.flow.first
import pe.cazadores.domain.repository.FavoritesRepository
import pe.cazadores.domain.repository.ReviewRepository
import pe.cazadores.domain.repository.ReviewStats
import pe.cazadores.domain.repository.TimeProvider

/**
 * Cuándo pedir la reseña de la tienda (D45): al guardar, con 3 carteles guardados, 2 días desde la primera apertura,
 * sin un anuncio bonificado en la sesión y como mucho una vez cada 120 días. La tienda puede no mostrarla igual.
 */
object ReviewPolicy {
    const val MIN_SAVED = 3
    const val MIN_DAYS_SINCE_FIRST_OPEN = 2
    const val COOLDOWN_DAYS = 120
    private const val DAY_MS = 86_400_000L

    fun shouldAsk(savedCount: Int, stats: ReviewStats, adShownThisSession: Boolean, nowMillis: Long): Boolean {
        val firstOpen = stats.firstOpenAt ?: return false
        if (adShownThisSession || savedCount < MIN_SAVED) return false
        if (nowMillis - firstOpen < MIN_DAYS_SINCE_FIRST_OPEN * DAY_MS) return false
        val lastAsked = stats.lastAskedAt ?: return true
        return nowMillis - lastAsked >= COOLDOWN_DAYS * DAY_MS
    }
}

/** Único en la app (Koin `single`): el anuncio de la sesión vive en memoria mientras dure el proceso. */
class ReviewPromptUseCase(
    private val repository: ReviewRepository,
    private val favorites: FavoritesRepository,
    private val time: TimeProvider,
) {
    private var adShownThisSession = false

    suspend fun markFirstOpen() = repository.markFirstOpen(time.nowMillis())

    fun noteAdShown() {
        adShownThisSession = true
    }

    /** Recién guardado un cartel: ¿toca pedir la reseña? No la anota; eso lo hace [markAsked] al pedirla. */
    suspend fun shouldAskAfterSave(): Boolean = ReviewPolicy.shouldAsk(
        savedCount = favorites.observeAll().first().size,
        stats = repository.stats(),
        adShownThisSession = adShownThisSession,
        nowMillis = time.nowMillis(),
    )

    suspend fun markAsked() = repository.markAsked(time.nowMillis())
}
