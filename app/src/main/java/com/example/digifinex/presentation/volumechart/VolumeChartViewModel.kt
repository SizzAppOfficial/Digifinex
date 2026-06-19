package com.example.digifinex.presentation.volumechart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.digifinex.domain.usecase.GetVolumeDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VolumeChartViewModel @Inject constructor(
    private val getVolumeDataUseCase: GetVolumeDataUseCase
) : ViewModel() {

    // Loaded once; never mutated after load.
    private var allDataSets: List<List<Int>> = emptyList()

    private val _uiState = MutableStateFlow<VolumeChartUiState>(VolumeChartUiState.Loading)
    val uiState: StateFlow<VolumeChartUiState> = _uiState.asStateFlow()

    private var autoRefreshJob: Job? = null

    init {
        loadData()
    }

    fun processIntent(intent: VolumeChartIntent) {
        when (intent) {
            VolumeChartIntent.LoadData -> loadData()
            VolumeChartIntent.StartAutoRefresh -> startAutoRefresh()
            VolumeChartIntent.StopAutoRefresh -> stopAutoRefresh()
            VolumeChartIntent.NextDataSet -> nextDataSet()
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = VolumeChartUiState.Loading
            try {
                val dataSets = getVolumeDataUseCase()
                if (dataSets.isEmpty()) {
                    _uiState.value = VolumeChartUiState.Error("No data available")
                    return@launch
                }
                allDataSets = dataSets.map { it.values }
                _uiState.value = VolumeChartUiState.Success(
                    currentIndex = 0,
                    animationTrigger = 0
                )
                startAutoRefresh()
            } catch (e: CancellationException) {
                throw e  // must not swallow — propagate structured concurrency cancellation
            } catch (e: Exception) {
                _uiState.value = VolumeChartUiState.Error(e.message ?: "Failed to load data")
            }
        }
    }

    private fun startAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(AUTO_REFRESH_INTERVAL_MS)
                nextDataSet()
            }
        }
    }

    private fun stopAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = null
    }

    private fun nextDataSet() {
        val current = _uiState.value as? VolumeChartUiState.Success ?: return
        val nextIndex = (current.currentIndex + 1) % allDataSets.size
        _uiState.value = current.copy(
            currentIndex = nextIndex,
            animationTrigger = current.animationTrigger + 1
        )
    }

    fun currentDataSet(): List<Int> =
        allDataSets.getOrElse(_uiState.value.currentIndexOrZero()) { emptyList() }

    override fun onCleared() {
        super.onCleared()
        stopAutoRefresh()
    }

    companion object {
        private const val AUTO_REFRESH_INTERVAL_MS = 5_000L
    }
}

private fun VolumeChartUiState.currentIndexOrZero() =
    (this as? VolumeChartUiState.Success)?.currentIndex ?: 0
