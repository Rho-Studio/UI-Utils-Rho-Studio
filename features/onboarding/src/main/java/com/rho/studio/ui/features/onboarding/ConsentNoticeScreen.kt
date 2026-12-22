/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ConsentNoticeScreen.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-22
 * ============================================================================
 * Description:
 *      Stateless Composable screen presenting Privacy Notice details inside a high-contrast
 *      RhoGlassCard container with dynamic LazyColumn legal text rendering,
 *      enforcing express consent under Mexican LFPDPPP Art. 7 & 15,
 *      and displaying a glass skeleton loader during dynamic API notice fetching.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rho.studio.ui.core.ui.R
import com.rho.studio.ui.core.ui.components.RhoGlassCard
import com.rho.studio.ui.core.ui.theme.rhoGlassBackground
import com.rho.studio.ui.features.onboarding.model.OnboardingUiState

/**
 * Stateful NavHost route wrapper for [ConsentNoticeScreen].
 */
@Composable
fun ConsentNoticeRouteScreen(
    viewModel: OnboardingViewModel,
    onConsentGranted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadActivePrivacyNotice()
    }

    LaunchedEffect(uiState) {
        if (uiState is OnboardingUiState.Success) {
            viewModel.resetState()
            onConsentGranted()
        }
    }

    ConsentNoticeScreen(
        uiState = uiState,
        onLoadNotice = { viewModel.loadActivePrivacyNotice() },
        onSubmitConsent = { noticeId, isAccepted -> viewModel.submitConsent(noticeId, isAccepted) },
        modifier = modifier,
    )
}

/**
 * Purely Stateless Consent Notice & Express Consent Screen.
 *
 * Rendered inside a reusable [RhoGlassCard] with high-performance [LazyColumn] text container.
 */
@Composable
fun ConsentNoticeScreen(
    uiState: OnboardingUiState,
    onLoadNotice: () -> Unit,
    onSubmitConsent: (noticeId: String, isAccepted: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isAccepted by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .rhoGlassBackground()
            .padding(16.dp)
            .testTag("consent_notice_screen"),
    ) {
        when (val state = uiState) {
            is OnboardingUiState.Loading -> {
                GlassConsentSkeletonLoader()
            }
            is OnboardingUiState.PrivacyNoticeLoaded -> {
                val notice = state.notice
                RhoGlassCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp, bottom = 16.dp),
                ) {
                    Text(
                        text = notice.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.testTag("consent_notice_title"),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("consent_notice_scroll_list"),
                    ) {
                        item {
                            Text(
                                text = notice.content,
                                fontSize = 15.sp,
                                color = Color(0xFFE0E0E0),
                                lineHeight = 22.sp,
                                modifier = Modifier.testTag("consent_notice_content"),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("consent_checkbox_row"),
                    ) {
                        Checkbox(
                            checked = isAccepted,
                            onCheckedChange = { isAccepted = it },
                            modifier = Modifier.testTag("consent_checkbox"),
                            colors = CheckboxDefaults.colors(
                                checkedColor = colorResource(id = R.color.rho_red),
                                uncheckedColor = Color.White.copy(alpha = 0.7f),
                            ),
                        )
                        Text(
                            text = "Acepto expresamente el Aviso de Privacidad (LFPDPPP)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onSubmitConsent(notice.id, isAccepted) },
                        enabled = isAccepted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("consent_accept_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.rho_red),
                            disabledContainerColor = Color.Gray.copy(alpha = 0.4f),
                        ),
                    ) {
                        Text(
                            text = "Aceptar y Continuar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
            is OnboardingUiState.Error -> {
                RhoGlassCard(
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = state.message,
                            color = Color(0xFFFF6B6B),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onLoadNotice,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(id = R.color.rho_red),
                            ),
                        ) {
                            Text(text = "Reintentar", color = Color.White)
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

/**
 * Shimmer glass skeleton placeholder composable for privacy notice fetching.
 */
@Composable
private fun GlassConsentSkeletonLoader() {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton_alpha",
    )

    RhoGlassCard(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp, bottom = 16.dp)
            .testTag("consent_skeleton_loader"),
    ) {
        // Title Placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = alpha)),
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Body Content Paragraph Placeholders
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.70f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Checkbox Row Placeholder
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .height(24.dp)
                    .fillMaxWidth(0.1f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = alpha)),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Button Placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = alpha)),
        )
    }
}
