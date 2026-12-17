package com.example.ui

import android.app.Application
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NewYearJagerWidget
import com.example.widget.CountdownCalculator
import com.example.widget.CountdownSnapshot
import com.example.widget.TargetPreset
import com.example.widget.TrackThemePreset
import com.example.widget.WidgetSettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class NewYearUiState(
    val snapshot: CountdownSnapshot,
    val activeWidgetCount: Int = 0,
    val isPinSupported: Boolean = false,
)

class NewYearViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = WidgetSettingsRepository(appContext)
    private val appWidgetManager = AppWidgetManager.getInstance(appContext)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<NewYearUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                recomputeSnapshot()
            }
        }
    }

    private fun buildInitialState(): NewYearUiState {
        val settings = repository.load()
        val snapshot = CountdownCalculator.compute(
            targetPreset = settings.targetPreset,
            trackTheme = settings.trackTheme,
        )
        val count = NewYearJagerWidget.activeWidgetIds(appContext).size
        val pinSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            appWidgetManager.isRequestPinAppWidgetSupported
        return NewYearUiState(
            snapshot = snapshot,
            activeWidgetCount = count,
            isPinSupported = pinSupported,
        )
    }

    private fun recomputeSnapshot() {
        val settings = repository.load()
        val snapshot = CountdownCalculator.compute(
            targetPreset = settings.targetPreset,
            trackTheme = settings.trackTheme,
        )
        val count = NewYearJagerWidget.activeWidgetIds(appContext).size
        _uiState.update {
            it.copy(
                snapshot = snapshot,
                activeWidgetCount = count,
            )
        }
    }

    fun selectTargetPreset(preset: TargetPreset) {
        repository.saveTargetPreset(preset)
        recomputeSnapshot()
        NewYearJagerWidget.updateAllWidgets(appContext)
    }

    fun selectTrackTheme(theme: TrackThemePreset) {
        repository.saveTrackTheme(theme)
        recomputeSnapshot()
        NewYearJagerWidget.updateAllWidgets(appContext)
    }

    fun refreshAllWidgets() {
        NewYearJagerWidget.updateAllWidgets(appContext)
        recomputeSnapshot()
    }

    fun refreshWidgetCount() {
        val count = NewYearJagerWidget.activeWidgetIds(appContext).size
        val pinSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            appWidgetManager.isRequestPinAppWidgetSupported
        _uiState.update {
            it.copy(
                activeWidgetCount = count,
                isPinSupported = pinSupported,
            )
        }
    }

    fun requestPinWidget(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false

        val provider = ComponentName(appContext, NewYearJagerWidget::class.java)
        val callbackIntent = Intent(appContext, NewYearJagerWidget::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
        }
        val successCallback = PendingIntent.getBroadcast(
            appContext,
            101,
            callbackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return appWidgetManager.requestPinAppWidget(provider, null, successCallback)
    }
}
