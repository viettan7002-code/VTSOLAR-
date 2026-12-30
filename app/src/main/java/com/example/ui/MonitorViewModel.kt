package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SolarPreferencesRepository
import com.example.util.AppUpdateChecker
import com.example.util.DownloadedApk
import com.example.util.UpdateCheckResult
import com.example.util.UpdateDownloadState
import com.example.util.UpdateInfo
import com.example.webview.SolarPortalConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MonitorUiState(
    val currentUrl: String = SolarPortalConfig.HOME_URL,
    val pageTitle: String = "VTSOLAR",
    val isInitialLoad: Boolean = true,
    val isRefreshing: Boolean = false,
    val loadingProgress: Int = 0,
    val canGoBack: Boolean = false,
    val errorMessage: String? = null,
    val isMenuExpanded: Boolean = false,
    val showExitDialog: Boolean = false,
    val isCapturingShare: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val availableUpdate: UpdateInfo? = null,
    val updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    val keepScreenOn: Boolean = false,
    val orangeGrayThemeEnabled: Boolean = true,
    val fabVerticalFraction: Float = 0.04f,
    val fabAnchoredRight: Boolean = true,
    val statusBannerMessage: String? = null,
)

class MonitorViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val preferencesRepository = SolarPreferencesRepository(application)

    private val _uiState = MutableStateFlow(MonitorUiState())
    val uiState: StateFlow<MonitorUiState> = _uiState.asStateFlow()

    private var downloadJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        keepScreenOn = prefs.keepScreenOn,
                        orangeGrayThemeEnabled = prefs.orangeGrayThemeEnabled,
                        fabVerticalFraction = prefs.fabVerticalFraction,
                        fabAnchoredRight = prefs.fabAnchoredRight,
                    )
                }
            }
        }
    }

    fun onPageStarted(url: String, canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                canGoBack = canGoBack,
                errorMessage = null,
                loadingProgress = it.loadingProgress.coerceAtLeast(12),
            )
        }
    }

    fun onProgressChanged(progress: Int) {
        _uiState.update {
            it.copy(
                loadingProgress = progress.coerceIn(0, 100),
                isInitialLoad = if (progress >= 85) false else it.isInitialLoad,
            )
        }
    }

    fun onPageFinished(url: String, title: String?, canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                pageTitle = title?.takeIf { t -> t.isNotBlank() } ?: "VTSOLAR",
                canGoBack = canGoBack,
                isInitialLoad = false,
                isRefreshing = false,
                loadingProgress = 100,
            )
        }
    }

    fun onMainFrameError(description: String) {
        _uiState.update {
            it.copy(
                isInitialLoad = false,
                isRefreshing = false,
                loadingProgress = 0,
                errorMessage = description.ifBlank { "Lỗi kết nối mạng" },
            )
        }
    }

    fun onRefreshStarted(message: String? = null) {
        _uiState.update {
            it.copy(
                isRefreshing = true,
                errorMessage = null,
                loadingProgress = 18,
                statusBannerMessage = message ?: it.statusBannerMessage,
            )
        }
    }

    fun toggleMenu() {
        _uiState.update { it.copy(isMenuExpanded = !it.isMenuExpanded) }
    }

    fun closeMenu() {
        _uiState.update { it.copy(isMenuExpanded = false) }
    }

    fun toggleKeepScreenOn(
        activeMsg: String,
        inactiveMsg: String,
    ) {
        val nextValue = !_uiState.value.keepScreenOn
        _uiState.update {
            it.copy(
                keepScreenOn = nextValue,
                statusBannerMessage = if (nextValue) activeMsg else inactiveMsg,
            )
        }
        viewModelScope.launch {
            preferencesRepository.setKeepScreenOn(nextValue)
        }
    }

    fun toggleOrangeGrayTheme(
        enabledMsg: String,
        disabledMsg: String,
    ) {
        val nextValue = !_uiState.value.orangeGrayThemeEnabled
        _uiState.update {
            it.copy(
                orangeGrayThemeEnabled = nextValue,
                statusBannerMessage = if (nextValue) enabledMsg else disabledMsg,
            )
        }
        viewModelScope.launch {
            preferencesRepository.setOrangeGrayThemeEnabled(nextValue)
        }
    }

    fun checkForUpdates(
        upToDateMsg: String,
        notFoundMsg: String,
        networkErrorMsg: String,
    ) {
        if (_uiState.value.isCheckingUpdate) return
        _uiState.update { it.copy(isCheckingUpdate = true) }

        viewModelScope.launch {
            when (val result = AppUpdateChecker.checkLatestRelease()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            isMenuExpanded = false,
                            availableUpdate = result.info,
                            updateDownloadState = UpdateDownloadState.Idle,
                        )
                    }
                }
                is UpdateCheckResult.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            isMenuExpanded = false,
                            statusBannerMessage = upToDateMsg,
                        )
                    }
                }
                UpdateCheckResult.NotFound -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            statusBannerMessage = notFoundMsg,
                        )
                    }
                }
                UpdateCheckResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            statusBannerMessage = networkErrorMsg,
                        )
                    }
                }
            }
        }
    }

    fun startInAppApkDownload(
        noApkErrorMsg: String,
        downloadFailedMsg: String,
        onApkReadyToInstall: (DownloadedApk) -> Unit,
    ) {
        val update = _uiState.value.availableUpdate ?: return
        val apkUrl = update.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            _uiState.update {
                it.copy(updateDownloadState = UpdateDownloadState.Failed(noApkErrorMsg))
            }
            return
        }

        downloadJob?.cancel()
        _uiState.update {
            it.copy(
                updateDownloadState = UpdateDownloadState.Downloading(
                    progressPercent = 0,
                    downloadedBytes = 0L,
                    totalBytes = -1L,
                ),
            )
        }

        downloadJob = viewModelScope.launch {
            try {
                val downloadedApk = AppUpdateChecker.downloadApkInApp(
                    context = getApplication(),
                    apkUrl = apkUrl,
                    onProgress = { percent, downloaded, total ->
                        _uiState.update { state ->
                            if (state.updateDownloadState is UpdateDownloadState.Downloading) {
                                state.copy(
                                    updateDownloadState = UpdateDownloadState.Downloading(
                                        progressPercent = percent,
                                        downloadedBytes = downloaded,
                                        totalBytes = total,
                                    ),
                                )
                            } else {
                                state
                            }
                        }
                    },
                )

                if (downloadedApk != null) {
                    _uiState.update {
                        it.copy(updateDownloadState = UpdateDownloadState.ReadyToInstall(downloadedApk))
                    }
                    onApkReadyToInstall(downloadedApk)
                } else {
                    _uiState.update {
                        it.copy(updateDownloadState = UpdateDownloadState.Failed(downloadFailedMsg))
                    }
                }
            } catch (_: CancellationException) {
                _uiState.update {
                    it.copy(updateDownloadState = UpdateDownloadState.Idle)
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(updateDownloadState = UpdateDownloadState.Failed(downloadFailedMsg))
                }
            }
        }
    }

    fun cancelApkDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.update {
            it.copy(updateDownloadState = UpdateDownloadState.Idle)
        }
    }

    fun dismissUpdateDialog() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.update {
            it.copy(
                availableUpdate = null,
                updateDownloadState = UpdateDownloadState.Idle,
            )
        }
    }

    fun updateFabPosition(
        verticalFraction: Float,
        anchoredRight: Boolean,
    ) {
        val clamped = verticalFraction.coerceIn(0.02f, 0.88f)
        _uiState.update {
            it.copy(
                fabVerticalFraction = clamped,
                fabAnchoredRight = anchoredRight,
            )
        }
        viewModelScope.launch {
            preferencesRepository.saveFabPosition(clamped, anchoredRight)
        }
    }

    fun setCapturingShare(capturing: Boolean) {
        _uiState.update {
            it.copy(
                isCapturingShare = capturing,
                isMenuExpanded = if (capturing) false else it.isMenuExpanded,
            )
        }
    }

    fun showExitConfirmation() {
        _uiState.update { it.copy(showExitDialog = true, isMenuExpanded = false) }
    }

    fun dismissExitConfirmation() {
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        downloadJob?.cancel()
    }
}
