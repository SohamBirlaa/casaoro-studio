package com.casaoro.studio

import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.feature.catalog.CatalogViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialLoadPopulatesCategoriesAndItems() {
        val repo = FakeCatalogRepository()
        val vm = CatalogViewModel(repo)

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals(2, state.categories.size)
        assertEquals(2, state.items.size)
    }

    @Test
    fun groupAndSearchFiltersNarrowResultsAndClearRestoresAll() {
        val repo = FakeCatalogRepository()
        val vm = CatalogViewModel(repo)

        vm.selectGroup("Office")
        assertEquals(1, vm.uiState.value.items.size)
        assertEquals("CO-OF-DT220", vm.uiState.value.items.first().sku)

        vm.onSearchChanged("NonExistent")
        assertTrue(vm.uiState.value.items.isEmpty())

        vm.clearFilters()
        assertEquals(2, vm.uiState.value.items.size)
    }

    @Test
    fun offlineCacheAndErrorStatesArePropagated() {
        val repo = FakeCatalogRepository().apply { offlineMode = true }
        val vm = CatalogViewModel(repo)
        assertTrue(vm.uiState.value.fromOfflineCache)

        repo.failWithError = AppResult.Error("Server unavailable")
        vm.loadItemDetail("item-1")
        assertEquals("Server unavailable", vm.uiState.value.detailError)
    }
}
