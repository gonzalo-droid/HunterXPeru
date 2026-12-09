package pe.cazadores.ui.screens

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import pe.cazadores.core.result.AppResult
import pe.cazadores.core.result.DataError
import pe.cazadores.domain.model.Catalogs
import pe.cazadores.domain.model.SortOrder
import pe.cazadores.domain.repository.TimeProvider
import pe.cazadores.domain.usecase.GetCatalogsUseCase
import pe.cazadores.domain.usecase.GetCriminalDetailUseCase
import pe.cazadores.domain.usecase.GetRewardPositionUseCase
import pe.cazadores.domain.usecase.GetHomeStatsUseCase
import pe.cazadores.domain.usecase.GetTopWantedUseCase
import pe.cazadores.domain.usecase.IsFavoriteUseCase
import pe.cazadores.domain.usecase.ObserveFavoritesUseCase
import pe.cazadores.domain.usecase.ObservePadronVersionUseCase
import pe.cazadores.domain.usecase.SearchCriminalsUseCase
import pe.cazadores.domain.usecase.ToggleFavoriteUseCase
import pe.cazadores.testing.FakeCatalogRepository
import pe.cazadores.testing.FakeCriminalRepository
import pe.cazadores.testing.FakeFavoritesRepository
import pe.cazadores.testing.criminal
import pe.cazadores.ui.screens.detail.DetailContent
import pe.cazadores.ui.screens.detail.DetailViewModel
import pe.cazadores.domain.usecase.ReviewPromptUseCase
import pe.cazadores.testing.FakeReviewRepository
import pe.cazadores.ui.screens.home.HomeViewModel
import pe.cazadores.ui.screens.saved.SavedViewModel
import pe.cazadores.ui.screens.search.SearchViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    private val dispatcher = StandardTestDispatcher()
    private val criminals = FakeCriminalRepository()
    private val favorites = FakeFavoritesRepository()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.toggle() = ToggleFavoriteUseCase(favorites, criminals, backgroundScope)

    @Test fun savedRemoveThenUndoRestoresItem() = runTest(dispatcher) {
        val person = criminal("A", "TORRES, RODRIGO")
        favorites.save(person)
        val vm = SavedViewModel(ObserveFavoritesUseCase(favorites), toggle())
        vm.state.test {
            assertEquals(listOf("A"), awaitItem().let { if (it.isLoading) awaitItem() else it }.items.map { it.hash })
            vm.onRemove(person)
            assertTrue(awaitItem().items.isEmpty())
            vm.onUndoRemove(person)
            assertEquals("TORRES, RODRIGO", awaitItem().items.single().displayName)
        }
    }

    @Test fun searchDebouncesQueryAndPaginatesWithoutDuplicates() = runTest(dispatcher) {
        val vm = SearchViewModel(SearchCriminalsUseCase(criminals), GetCatalogsUseCase(FakeCatalogRepository()))
        advanceUntilIdle()
        assertEquals(20, vm.state.value.items.size)
        assertEquals(1, criminals.searchCalls.size)

        vm.onQueryChange("a")
        vm.onQueryChange("at")
        vm.onQueryChange("atachi")
        advanceTimeBy(SearchViewModel.QUERY_DEBOUNCE_MS - 1)
        assertEquals(1, criminals.searchCalls.size, "No busca mientras se escribe")
        advanceUntilIdle()
        assertEquals("atachi" to 1, criminals.searchCalls.last().first.query to criminals.searchCalls.last().second)

        vm.onLoadMore()
        advanceUntilIdle()
        assertEquals(2, criminals.searchCalls.last().second)
        assertEquals(40, vm.state.value.items.map { it.hash }.toSet().size)
    }

    @Test fun searchErrorThenRetryRecovers() = runTest(dispatcher) {
        criminals.searchResponder = { _, _ -> AppResult.Failure(DataError.Network) }
        val vm = SearchViewModel(SearchCriminalsUseCase(criminals), GetCatalogsUseCase(FakeCatalogRepository()))
        advanceUntilIdle()
        assertEquals(DataError.Network, vm.state.value.error)

        criminals.searchResponder = { _, page -> AppResult.Success(pe.cazadores.domain.model.SearchPage(listOf(criminal("x")), page, 1, 1, true)) }
        vm.onRetry()
        advanceUntilIdle()
        assertEquals(null, vm.state.value.error)
        assertTrue(vm.state.value.endReached)
    }

    @Test fun sortChangeReloadsFromFirstPage() = runTest(dispatcher) {
        val vm = SearchViewModel(SearchCriminalsUseCase(criminals), GetCatalogsUseCase(FakeCatalogRepository()))
        advanceUntilIdle()
        assertEquals(SortOrder.REWARD, criminals.searchCalls.first().first.sort, "Orden inicial: mayor recompensa")
        vm.onSortChange(SortOrder.NAME)
        advanceUntilIdle()
        assertEquals(SortOrder.NAME to 1, criminals.searchCalls.last().first.sort to criminals.searchCalls.last().second)
        vm.onSortChange(SortOrder.REWARD_ASC)
        advanceUntilIdle()
        assertEquals(SortOrder.REWARD_ASC to 1, criminals.searchCalls.last().first.sort to criminals.searchCalls.last().second)
    }

    @Test fun detailNotFoundAndFavoriteToggle() = runTest(dispatcher) {
        criminals.detailResult = AppResult.Failure(DataError.NotFound)
        val notFound = DetailViewModel("X", GetCriminalDetailUseCase(criminals, favorites), IsFavoriteUseCase(favorites), toggle(), TimeProvider { 0 }, GetRewardPositionUseCase(criminals), ReviewPromptUseCase(FakeReviewRepository(), favorites, TimeProvider { 0 }))
        notFound.state.test {
            skipItems(1)
            advanceUntilIdle()
            assertEquals(DetailContent.Error(DataError.NotFound), expectMostRecentItem().content)
        }

        criminals.detailResult = AppResult.Success(criminal("D", crimes = listOf("SICARIATO")), dataAtMillis = 42)
        criminals.positionResult = pe.cazadores.domain.model.RewardPosition(rank = 3, tiedWith = 1, total = 649)
        val vm = DetailViewModel("D", GetCriminalDetailUseCase(criminals, favorites), IsFavoriteUseCase(favorites), toggle(), TimeProvider { 0 }, GetRewardPositionUseCase(criminals), ReviewPromptUseCase(FakeReviewRepository(), favorites, TimeProvider { 0 }))
        vm.state.test {
            advanceUntilIdle()
            val loaded = expectMostRecentItem()
            assertIs<DetailContent.Loaded>(loaded.content)
            assertEquals(pe.cazadores.domain.model.DangerLevel.EXTREMO, (loaded.content as DetailContent.Loaded).danger.level)
            assertEquals(3, (loaded.content as DetailContent.Loaded).position?.rank)
            assertEquals(42L, (loaded.content as DetailContent.Loaded).dataAtMillis)
            vm.onToggleFavorite()
            advanceUntilIdle()
            assertTrue(expectMostRecentItem().isFavorite)
        }
    }

    @Test fun detailAsksReviewOnlyWhenSaving() = runTest(dispatcher) {
        listOf("A", "B").forEach { favorites.save(criminal(it)) }
        criminals.detailResult = AppResult.Success(criminal("D"), dataAtMillis = 0)
        val review = FakeReviewRepository(pe.cazadores.domain.repository.ReviewStats(firstOpenAt = 0, lastAskedAt = null))
        val day = 86_400_000L
        val vm = DetailViewModel("D", GetCriminalDetailUseCase(criminals, favorites), IsFavoriteUseCase(favorites), toggle(), TimeProvider { 0 }, GetRewardPositionUseCase(criminals), ReviewPromptUseCase(review, favorites, TimeProvider { 3 * day }))
        vm.eventFlow.test {
            advanceUntilIdle()
            vm.onToggleFavorite()
            advanceUntilIdle()
            assertEquals(pe.cazadores.ui.screens.detail.DetailEvent.FavoriteChanged(saved = true, askReview = true), awaitItem())
            assertEquals(null, review.stats.lastAskedAt, "Se anota al pedirla, no al decidir")
            vm.onToggleFavorite()
            advanceUntilIdle()
            assertEquals(pe.cazadores.ui.screens.detail.DetailEvent.FavoriteChanged(saved = false, askReview = false), awaitItem())
            vm.onReviewRequested()
            advanceUntilIdle()
            assertEquals(3 * day, review.stats.lastAskedAt)
        }
    }

    @Test fun homeKeepsTopWhenStatsFail() = runTest(dispatcher) {
        criminals.statsResult = AppResult.Failure(DataError.Timeout)
        val vm = homeVm(TimeProvider { 42 })
        advanceUntilIdle()
        with(vm.state.value) {
            assertEquals(2, top.size)
            assertEquals(null, stats)
            assertEquals(null, error)
            assertEquals(42L, updatedAtMillis)
        }
    }

    private fun homeVm(time: TimeProvider = TimeProvider { 42 }, padron: Flow<Int> = emptyFlow()) =
        HomeViewModel(GetTopWantedUseCase(criminals), GetHomeStatsUseCase(criminals), time, ObservePadronVersionUseCase(padron))

    @Test fun homeReloadsWhenANewPadronArrives() = runTest(dispatcher) {
        val padron = MutableStateFlow(1)
        val vm = homeVm(padron = padron)
        advanceUntilIdle()
        assertEquals(1, criminals.topLimits.size, "La versión que ya había no recarga")
        criminals.topResult = AppResult.Success(listOf(criminal("NUEVO")))
        padron.value = 2
        advanceUntilIdle()
        assertEquals(2, criminals.topLimits.size)
        assertEquals(listOf("NUEVO"), vm.state.value.top.map { it.hash })
    }

    @Test fun homeCapsMostWantedToSix() = runTest(dispatcher) {
        criminals.topResult = AppResult.Success(List(10) { criminal("T$it") })
        val vm = homeVm()
        advanceUntilIdle()
        assertEquals(listOf(GetTopWantedUseCase.LIMIT), criminals.topLimits)
        assertEquals(List(6) { "T$it" }, vm.state.value.top.map { it.hash })
        assertTrue(criminals.searchCalls.isEmpty(), "Inicio ya no busca por departamento")
    }
}
