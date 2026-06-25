package com.volmapper.app.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.volmapper.app.models.ButtonConfig
import com.volmapper.app.models.ButtonKey
import com.volmapper.app.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)

    val buttonConfigs: StateFlow<Map<ButtonKey, ButtonConfig>> =
        repository.getButtonConfigs()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun updateButtonConfig(config: ButtonConfig) {
        viewModelScope.launch {
            repository.saveButtonConfig(config)
        }
    }
}
