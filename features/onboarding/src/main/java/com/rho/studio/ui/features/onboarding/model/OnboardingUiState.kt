/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         OnboardingUiState.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Sealed UI state hierarchy for the Customer Onboarding & KYC feature flow.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding.model

import com.rho.studio.ui.core.domain.model.PrivacyNotice

/**
 * UI state contract representing screen states throughout onboarding.
 */
sealed interface OnboardingUiState {
    data object Initial : OnboardingUiState
    data object Loading : OnboardingUiState
    data class PrivacyNoticeLoaded(val notice: PrivacyNotice) : OnboardingUiState
    data object KycSubmitting : OnboardingUiState
    data object Success : OnboardingUiState
    data class Error(val message: String) : OnboardingUiState
}
