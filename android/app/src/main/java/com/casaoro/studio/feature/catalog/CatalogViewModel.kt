package com.casaoro.studio.feature.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.casaoro.studio.domain.model.AppResult
import com.casaoro.studio.domain.model.CatalogItem
import com.casaoro.studio.domain.model.Category
import com.casaoro.studio.domain.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val isLoading: Boolean = true,
    val selectedGroup: String? = null,
    val selectedCategorySlug: String? = null,
    val searchQuery: String = "",
    val categories: List<Category> = emptyList(),
    val items: List<CatalogItem> = emptyList(),
    val fromOfflineCache: Boolean = false,
    val errorMessage: String? = null,
    val selectedItemDetail: CatalogItem? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null,
)

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = catalogRepository.loadCatalog(
                    group = current.selectedGroup,
                    categorySlug = current.selectedCategorySlug,
                    query = current.searchQuery,
                )
            ) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        categories = res.data.categories,
                        items = res.data.items,
                        fromOfflineCache = res.data.fromOfflineCache,
                        errorMessage = null,
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = res.message,
                    )
                }
            }
        }
    }

    fun selectGroup(group: String?) {
        _uiState.update { it.copy(selectedGroup = group, selectedCategorySlug = null) }
        loadCatalog()
    }

    fun selectCategory(slug: String?) {
        _uiState.update {
            it.copy(selectedCategorySlug = if (it.selectedCategorySlug == slug) null else slug)
        }
        loadCatalog()
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadCatalog()
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(selectedGroup = null, selectedCategorySlug = null, searchQuery = "")
        }
        loadCatalog()
    }

    fun loadItemDetail(itemId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(detailLoading = true, detailError = null) }
            when (val res = catalogRepository.getItemDetail(itemId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(detailLoading = false, selectedItemDetail = res.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(detailLoading = false, detailError = res.message)
                }
            }
        }
    }
}
