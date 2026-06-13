package com.example.weather.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weather.data.CustomPage
import com.example.weather.data.GenericItem
import com.example.weather.data.GenericSortOption // NEUER IMPORT
import com.example.weather.data.SortOrder // NEUER IMPORT
import com.example.weather.network.CustomPageApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Die Enums wurden nach CustomModels.kt verschoben, daher hier löschen!

class GenericItemViewModel : ViewModel() {
    private val api = CustomPageApi.service

    private val _items = MutableStateFlow<List<GenericItem>>(emptyList())
    val items = _items.asStateFlow()

    private val _pageConfig = MutableStateFlow<CustomPage?>(null)
    val pageConfig = _pageConfig.asStateFlow()

    // Default Werte (werden beim Laden überschrieben)
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(GenericSortOption.NAME)
    val sortOption = _sortOption.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.ASC)
    val sortOrder = _sortOrder.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // Die Filter-Logik
    val visibleItems: StateFlow<List<GenericItem>> = combine(
        _items,
        _searchQuery,
        _sortOption,
        _sortOrder
    ) { itemsList, query, sortOpt, sortOrd ->
        var result = if (query.isBlank()) itemsList else itemsList.filter {
            it.name.contains(query, ignoreCase = true)
        }

        result = when(sortOpt) {
            GenericSortOption.NAME -> result.sortedBy { it.name.lowercase() }
            GenericSortOption.QUANTITY -> result.sortedBy { it.quantity }
            // Neue Optionen (falls Value/Date im Item verfügbar)
            GenericSortOption.VALUE -> result.sortedBy { it.name } // Platzhalter
            GenericSortOption.DATE -> result.sortedBy { it.updatedAt }
        }

        if (sortOrd == SortOrder.DESC) result.reversed() else result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadData(pageId: Long?) {
        if (pageId == null || pageId == 0L) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Items laden
                _items.value = api.getItemsForPage(pageId)

                // 2. Config laden
                val allPages = api.getAllPages()
                val page = allPages.find { it.id == pageId }
                _pageConfig.value = page

                // 3. NEU: Sortierung aus der gespeicherten Config anwenden
                if (page != null) {
                    val layout = page.getLayout()
                    _sortOption.value = layout.defaultSortOption
                    _sortOrder.value = layout.defaultSortOrder
                }

            } catch (e: Exception) {
                Log.e("GenericItemVM", "Error loading data", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ... (CRUD Methoden addItem, updateItem, deleteItem bleiben gleich) ...
    fun addItem(item: GenericItem) {
        viewModelScope.launch {
            try {
                api.addItem(item)
                loadData(item.pageId)
            } catch (e: Exception) { Log.e("GenericItemVM", "Error add", e) }
        }
    }

    fun updateItem(item: GenericItem) {
        viewModelScope.launch {
            try {
                api.updateItem(item.id, item)
                loadData(item.pageId)
            } catch (e: Exception) { Log.e("GenericItemVM", "Error update", e) }
        }
    }

    fun deleteItem(item: GenericItem) {
        viewModelScope.launch {
            try {
                api.deleteItem(item.id)
                loadData(item.pageId)
            } catch (e: Exception) { Log.e("GenericItemVM", "Error delete", e) }
        }
    }

    fun updatePageStructure(page: CustomPage) {
        viewModelScope.launch {
            try {
                api.updatePage(page.id, page)
                _pageConfig.value = page

                // Live-Update der Sortierung wenn gespeichert wird
                val layout = page.getLayout()
                _sortOption.value = layout.defaultSortOption
                _sortOrder.value = layout.defaultSortOrder

            } catch (e: Exception) { Log.e("GenericItemVM", "Error update page", e) }
        }
    }

    // Filter Methoden für temporäre Änderungen
    fun updateSearchQuery(q: String) { _searchQuery.value = q }
    fun setSortOption(o: GenericSortOption) { _sortOption.value = o }
    fun setSortOrder(o: SortOrder) { _sortOrder.value = o }

    fun resetFilters() {
        // Reset auf die gespeicherten Defaults, nicht hardcoded!
        val layout = _pageConfig.value?.getLayout()
        _searchQuery.value = ""
        _sortOption.value = layout?.defaultSortOption ?: GenericSortOption.NAME
        _sortOrder.value = layout?.defaultSortOrder ?: SortOrder.ASC
    }
}