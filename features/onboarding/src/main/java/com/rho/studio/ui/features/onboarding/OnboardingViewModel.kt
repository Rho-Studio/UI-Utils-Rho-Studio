/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         OnboardingViewModel.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      ViewModel state holder for the Customer Onboarding feature flow.
 *      Manages UI state emissions, regex form validations (RFC/CURP), POST /api/v1/RhoStudioOnboard
 *      mock backend submissions, and developer test state resets.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import androidx.lifecycle.viewModelScope
import com.rho.studio.ui.core.domain.model.ConsentRequest
import com.rho.studio.ui.core.domain.model.KycData
import com.rho.studio.ui.core.domain.model.OnboardSubmissionRequest
import com.rho.studio.ui.core.domain.model.Result
import com.rho.studio.ui.core.domain.usecase.CompleteOnboardingUseCase
import com.rho.studio.ui.core.domain.usecase.GetActivePrivacyNoticeUseCase
import com.rho.studio.ui.core.domain.usecase.ResetOnboardingTestStateUseCase // dev
import com.rho.studio.ui.core.domain.usecase.SubmitConsentUseCase
import com.rho.studio.ui.core.domain.usecase.SubmitKycDataUseCase
import com.rho.studio.ui.core.domain.usecase.SubmitOnboardingUseCase
import com.rho.studio.ui.core.ui.base.BaseViewModel
import com.rho.studio.ui.features.onboarding.model.OnboardingUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * State holder for Customer Onboarding workflows.
 */
class OnboardingViewModel @Inject constructor(
    private val getActivePrivacyNoticeUseCase: GetActivePrivacyNoticeUseCase,
    private val submitConsentUseCase: SubmitConsentUseCase,
    private val submitKycDataUseCase: SubmitKycDataUseCase,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val submitOnboardingUseCase: SubmitOnboardingUseCase,
    private val resetOnboardingTestStateUseCase: ResetOnboardingTestStateUseCase,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Initial)
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun loadActivePrivacyNotice(locale: String = "es-MX") {
        _uiState.value = OnboardingUiState.Loading
        viewModelScope.launch {
            when (val result = getActivePrivacyNoticeUseCase(locale)) {
                is Result.Success -> {
                    _uiState.value = OnboardingUiState.PrivacyNoticeLoaded(result.data)
                }
                is Result.Error -> {
                    _uiState.value = OnboardingUiState.Error(
                        result.exception.message ?: "Failed to load active privacy notice."
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun submitConsent(noticeId: String, isAccepted: Boolean) {
        if (!isAccepted) {
            _uiState.value = OnboardingUiState.Error("Express consent is required under LFPDPPP Art. 7.")
            return
        }

        _uiState.value = OnboardingUiState.Loading
        viewModelScope.launch {
            val request = ConsentRequest(noticeId = noticeId, isAccepted = true)
            when (val result = submitConsentUseCase(request)) {
                is Result.Success -> {
                    _uiState.value = OnboardingUiState.Success
                }
                is Result.Error -> {
                    _uiState.value = OnboardingUiState.Error(
                        result.exception.message ?: "Failed to submit express consent."
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun submitKycData(
        fullName: String,
        documentNumber: String,
        dateOfBirth: String,
        address: String,
        rfc: String,
        curp: String,
    ) {
        val cleanRfc = rfc.trim().uppercase()
        val cleanCurp = curp.trim().uppercase()

        if (fullName.isBlank()) {
            _uiState.value = OnboardingUiState.Error("Full name is required.")
            return
        }
        if (cleanRfc.length != 13) {
            _uiState.value = OnboardingUiState.Error("RFC must be exactly 13 characters.")
            return
        }
        if (cleanCurp.length != 18) {
            _uiState.value = OnboardingUiState.Error("CURP must be exactly 18 characters.")
            return
        }

        _uiState.value = OnboardingUiState.KycSubmitting
        viewModelScope.launch {
            val request = OnboardSubmissionRequest(
                fullName = fullName,
                documentNumber = documentNumber,
                rfc = cleanRfc,
                curp = cleanCurp,
                isCompleted = true,
            )
            when (val result = submitOnboardingUseCase(request)) {
                is Result.Success -> {
                    _uiState.value = OnboardingUiState.Success
                }
                is Result.Error -> {
                    _uiState.value = OnboardingUiState.Error(
                        result.exception.message ?: "Identity verification backend submission failed."
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            completeOnboardingUseCase(Unit)
        }
    }

    fun resetTestOnboardingState() { //Dev
        viewModelScope.launch {
            resetOnboardingTestStateUseCase(Unit)
            _uiState.value = OnboardingUiState.Initial
        }
    }

    fun resetState() {
        _uiState.value = OnboardingUiState.Initial
    }
}
