package com.mova.wallet.ui.wallet

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.mova.wallet.data.repository.MockDataMode
import com.mova.wallet.data.repository.MockWalletRepository
import com.mova.wallet.data.repository.WalletRepository
import com.mova.wallet.ui.theme.ChildCardColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WalletViewModel(
    private val repository: WalletRepository,
    private val mockRepository: MockWalletRepository?,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow<WalletUiState>(WalletUiState.Loading)
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    private val _demoMode = MutableStateFlow(restoreMode())
    val demoMode: StateFlow<MockDataMode> = _demoMode.asStateFlow()

    private val _childColors = MutableStateFlow(restoreChildColors())
    val childColors: StateFlow<Map<String, ChildCardColor>> = _childColors.asStateFlow()

    init {
        mockRepository?.mode = _demoMode.value
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = WalletUiState.Loading
            repository.getDashboard()
                .onSuccess { data ->
                    _uiState.value = if (data.hasNoActivity) {
                        WalletUiState.Empty(data)
                    } else {
                        WalletUiState.Success(data)
                    }
                }
                .onFailure { e ->
                    _uiState.value = WalletUiState.Error(
                        e.message ?: "Something went wrong"
                    )
                }
        }
    }

    fun retry() = refresh()

    fun setDemoMode(mode: MockDataMode) {
        savedStateHandle[KEY_MODE] = mode.name
        _demoMode.value = mode
        mockRepository?.mode = mode
        refresh()
    }

    fun setChildColor(childId: String, color: ChildCardColor) {
        _childColors.update { current ->
            current + (childId to color)
        }
        saveChildColors(_childColors.value)
    }

    private fun restoreMode(): MockDataMode {
        val saved = savedStateHandle.get<String>(KEY_MODE) ?: return MockDataMode.LOADED
        return runCatching { MockDataMode.valueOf(saved) }.getOrDefault(MockDataMode.LOADED)
    }

    // "id=COLOR,id2=COLOR2"
    private fun restoreChildColors(): Map<String, ChildCardColor> {
        val raw = savedStateHandle.get<String>(KEY_CHILD_COLORS).orEmpty()
        if (raw.isBlank()) return emptyMap()
        return raw.split(",")
            .mapNotNull { part ->
                val bits = part.split("=")
                if (bits.size != 2) return@mapNotNull null
                bits[0] to ChildCardColor.fromName(bits[1])
            }
            .toMap()
    }

    private fun saveChildColors(map: Map<String, ChildCardColor>) {
        savedStateHandle[KEY_CHILD_COLORS] = map.entries.joinToString(",") { "${it.key}=${it.value.name}" }
    }

    companion object {
        private const val KEY_MODE = "demo_mode"
        private const val KEY_CHILD_COLORS = "child_colors"

        fun factory(
            repository: WalletRepository,
            mockRepository: MockWalletRepository?
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                return WalletViewModel(
                    repository,
                    mockRepository,
                    extras.createSavedStateHandle()
                ) as T
            }
        }
    }
}
