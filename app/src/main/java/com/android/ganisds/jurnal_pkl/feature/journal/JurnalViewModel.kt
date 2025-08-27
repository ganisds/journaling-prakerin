package com.android.ganisds.jurnal_pkl.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.android.ganisds.jurnal_pkl.data.database.JurnalDatabase
import com.android.ganisds.jurnal_pkl.data.repository.JurnalRepository
import com.android.ganisds.jurnal_pkl.model.Jurnal
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class JurnalUiState(
    val jurnalList: List<Jurnal> = emptyList(),
    val kategoriList: List<String> = emptyList(),
    val selectedKategori: String = "Semua",
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val showImportantOnly: Boolean = false,
    val selectedMood: String = "😐"
)

class JurnalViewModel(private val repository: JurnalRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(JurnalUiState())
    val uiState: StateFlow<JurnalUiState> = _uiState.asStateFlow()

    private var currentCollectionJob: Job? = null

    init {
        loadKategori()
        loadJurnal()
    }

    private fun loadJurnal() {
        currentCollectionJob?.cancel()

        currentCollectionJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val flow = when {
                    _uiState.value.showImportantOnly -> repository.getImportantJurnal()
                    _uiState.value.searchQuery.isNotBlank() -> repository.searchJurnal(_uiState.value.searchQuery)
                    _uiState.value.selectedKategori != "Semua" -> repository.getJurnalByKategori(_uiState.value.selectedKategori)
                    else -> repository.getAllJurnal()
                }

                flow.collect { jurnalList ->
                    _uiState.value = _uiState.value.copy(
                        jurnalList = jurnalList,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    jurnalList = emptyList()
                )
            }
        }
    }

    private fun loadKategori() {
        viewModelScope.launch {
            try {
                repository.getAllKategori().collect { kategoriList ->
                    _uiState.value = _uiState.value.copy(
                        kategoriList = listOf("Semua") + kategoriList
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    kategoriList = listOf("Semua")
                )
            }
        }
    }

    fun insertJurnal(jurnal: Jurnal) {
        viewModelScope.launch {
            try {
                repository.insertJurnal(jurnal)
                // loadJurnal()
            } catch (e: Exception) {
            }
        }
    }

    fun updateJurnal(jurnal: Jurnal) {
        viewModelScope.launch {
            try {
                repository.updateJurnal(jurnal)
                // loadJurnal()
            } catch (e: Exception) {
            }
        }
    }

    fun deleteJurnal(jurnal: Jurnal) {
        viewModelScope.launch {
            try {
                repository.deleteJurnal(jurnal)
                // loadJurnal()
            } catch (e: Exception) {
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadJurnal()
    }

    fun selectKategori(kategori: String) {
        _uiState.value = _uiState.value.copy(selectedKategori = kategori)
        loadJurnal()
    }

    fun toggleImportantFilter() {
        _uiState.value = _uiState.value.copy(
            showImportantOnly = !_uiState.value.showImportantOnly
        )
        loadJurnal()
    }

    fun updateSelectedMood(mood: String) {
        _uiState.value = _uiState.value.copy(selectedMood = mood)
    }

    fun getWeeklyStats(): Flow<Map<String, Int>> {
        return repository.getAllJurnal().map { jurnalList ->
            val weekStats = mutableMapOf<String, Int>()
            val calendar = Calendar.getInstance()
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            for (i in 6 downTo 0) {
                val tempCalendar = Calendar.getInstance()
                tempCalendar.add(Calendar.DAY_OF_YEAR, -i)
                val dateStr = dateFormat.format(tempCalendar.time)
                weekStats[dateStr] = jurnalList.count { it.tanggal == dateStr }
            }

            weekStats
        }
    }

    override fun onCleared() {
        super.onCleared()
        currentCollectionJob?.cancel()
    }
}

class JurnalViewModelFactory(private val repository: JurnalRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JurnalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JurnalViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel Class")
    }
}