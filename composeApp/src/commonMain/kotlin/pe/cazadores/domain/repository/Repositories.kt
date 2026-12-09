package pe.cazadores.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import pe.cazadores.core.result.AppResult
import pe.cazadores.domain.model.Catalogs
import pe.cazadores.domain.model.Criminal
import pe.cazadores.domain.model.HomeStats
import pe.cazadores.domain.model.RewardPosition
import pe.cazadores.domain.model.SearchFilters
import pe.cazadores.domain.model.SearchPage
import pe.cazadores.domain.model.ThemeMode

interface CriminalRepository {
    /** [page] es 1-indexed. Sin red, la página 1 sale de la caché de esos mismos filtros. */
    suspend fun search(filters: SearchFilters, page: Int): AppResult<SearchPage>
    /** Los [limit] de mayor recompensa (la API solo entrega 5). */
    suspend fun topWanted(limit: Int): AppResult<List<Criminal>>
    suspend fun detail(hash: String): AppResult<Criminal>
    suspend fun homeStats(): AppResult<HomeStats>
    /** Lugar de su recompensa en el país. Solo con el padrón local; `null` si no se puede saber. */
    suspend fun rewardPosition(hash: String): RewardPosition?
}

/** Imágenes del padrón por su ruta en Storage (miniaturas y fotos de ficha). `null` si no se pudo obtener. */
interface PhotoRepository {
    suspend fun image(key: String): ByteArray?

    /** La imagen guardada en el teléfono; vuelve a emitir cuando se guarda (`null` mientras falte). */
    fun observeImage(key: String): Flow<ByteArray?>

    /** `true` mientras se bajan las miniaturas: una que falta todavía puede llegar. */
    val imagesSyncing: StateFlow<Boolean>
}

interface FavoritesRepository {
    fun observeAll(): Flow<List<Criminal>>
    fun observeIsFavorite(hash: String): Flow<Boolean>
    suspend fun save(criminal: Criminal)
    suspend fun remove(hash: String)
}

interface CatalogRepository {
    suspend fun catalogs(): Catalogs
}

interface SettingsRepository {
    val onboardingDone: Flow<Boolean>
    val themeMode: Flow<ThemeMode>
    suspend fun completeOnboarding()
    suspend fun setThemeMode(mode: ThemeMode)
}

/** Lo que se guarda para decidir cuándo pedir una reseña (D45). Fechas en epoch millis. */
data class ReviewStats(val firstOpenAt: Long?, val lastAskedAt: Long?)

interface ReviewRepository {
    suspend fun stats(): ReviewStats

    /** Solo anota la primera apertura: si ya hay fecha, no la pisa. */
    suspend fun markFirstOpen(nowMillis: Long)
    suspend fun markAsked(nowMillis: Long)
}

/** Estado de la conexión (expect/actual por plataforma). */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}

/** Reloj inyectable para probar TTLs. */
fun interface TimeProvider {
    fun nowMillis(): Long
}
