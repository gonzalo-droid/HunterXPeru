package pe.cazadores.data.repository

import kotlinx.coroutines.flow.Flow
import pe.cazadores.data.local.SettingsDataSource
import pe.cazadores.domain.model.ThemeMode
import pe.cazadores.domain.repository.ReviewRepository
import pe.cazadores.domain.repository.ReviewStats
import pe.cazadores.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val source: SettingsDataSource) : SettingsRepository {
    override val onboardingDone: Flow<Boolean> = source.onboardingDoneFlow
    override val themeMode: Flow<ThemeMode> = source.themeModeFlow
    override suspend fun completeOnboarding() = source.setOnboardingDone()
    override suspend fun setThemeMode(mode: ThemeMode) = source.setThemeMode(mode)
}

class ReviewRepositoryImpl(private val source: SettingsDataSource) : ReviewRepository {
    override suspend fun stats(): ReviewStats = source.reviewStats()
    override suspend fun markFirstOpen(nowMillis: Long) = source.markReviewFirstOpen(nowMillis)
    override suspend fun markAsked(nowMillis: Long) = source.markReviewAsked(nowMillis)
}
