/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         KycFormScreen.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-17
 * ============================================================================
 * Description:
 *      Stateless Composable screen for Identity Onboarding data collection form.
 *      Enforces real-time inline regex validation for Mexican RFC (13) and CURP (18)
 *      inside a high-legibility RhoGlassCard container.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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

/** Mexican RFC Regex Pattern (13 characters persona física). */
private val RFC_REGEX = Regex("^[A-Z&Ñ]{3,4}\\d{6}[A-Z0-9]{3}$")

/** Mexican CURP Regex Pattern (18 characters). */
private val CURP_REGEX = Regex("^[A-Z]{4}\\d{6}[HM][A-Z]{5}[A-Z0-9]\\d$")

fun isValidRfc(rfc: String): Boolean = rfc.matches(RFC_REGEX)
fun isValidCurp(curp: String): Boolean = curp.matches(CURP_REGEX)

/**
 * Stateful NavHost route wrapper for [KycFormScreen].
 */
@Composable
fun KycFormRouteScreen(
    viewModel: OnboardingViewModel,
    onSubmitKycSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is OnboardingUiState.Success) {
            viewModel.resetState()
            onSubmitKycSuccess()
        }
    }

    KycFormScreen(
        uiState = uiState,
        onSubmitKyc = { name, doc, rfc, curp ->
            viewModel.submitKycData(
                fullName = name,
                documentNumber = doc,
                dateOfBirth = "",
                address = "",
                rfc = rfc,
                curp = curp,
            )
        },
        modifier = modifier,
    )
}

/**
 * Purely Stateless Identity Onboarding Data Collection Form Screen.
 */
@Composable
fun KycFormScreen(
    uiState: OnboardingUiState,
    onSubmitKyc: (fullName: String, doc: String, rfc: String, curp: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var fullName by remember { mutableStateOf("") }
    var documentNumber by remember { mutableStateOf("") }
    var rfc by remember { mutableStateOf("") }
    var curp by remember { mutableStateOf("") }

    val isFormComplete = fullName.isNotBlank() && documentNumber.isNotBlank() && isValidRfc(rfc) && isValidCurp(curp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .rhoGlassBackground()
            .padding(16.dp)
            .testTag("onboarding_form_screen"),
    ) {
        RhoGlassCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp, bottom = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "Verificación de Identidad",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.testTag("onboarding_form_title"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ingrese sus datos oficiales de identificación (RFC y CURP) para activar su cuenta.",
                    fontSize = 14.sp,
                    color = Color(0xFFE0E0E0),
                    lineHeight = 20.sp,
                )
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre Completo") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_form_name"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = colorResource(id = R.color.rho_red),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = documentNumber,
                    onValueChange = { documentNumber = it },
                    label = { Text("Número de Documento / INE") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_form_doc"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = colorResource(id = R.color.rho_red),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = rfc,
                    onValueChange = { if (it.length <= 13) rfc = it.uppercase() },
                    label = { Text("RFC (13 Caracteres)") },
                    isError = rfc.isNotBlank() && !isValidRfc(rfc),
                    supportingText = {
                        if (rfc.isNotBlank() && !isValidRfc(rfc)) {
                            Text("RFC inválido (13 caracteres formato oficial)", color = Color(0xFFFF6B6B))
                        } else {
                            Text("${rfc.length}/13", color = Color.LightGray)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_form_rfc"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = colorResource(id = R.color.rho_red),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                        errorBorderColor = Color(0xFFFF6B6B),
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = curp,
                    onValueChange = { if (it.length <= 18) curp = it.uppercase() },
                    label = { Text("CURP (18 Caracteres)") },
                    isError = curp.isNotBlank() && !isValidCurp(curp),
                    supportingText = {
                        if (curp.isNotBlank() && !isValidCurp(curp)) {
                            Text("CURP inválida (18 caracteres formato oficial)", color = Color(0xFFFF6B6B))
                        } else {
                            Text("${curp.length}/18", color = Color.LightGray)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_form_curp"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color.White,
                        unfocusedLabelColor = Color.LightGray,
                        focusedBorderColor = colorResource(id = R.color.rho_red),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                        errorBorderColor = Color(0xFFFF6B6B),
                    ),
                )
                Spacer(modifier = Modifier.height(24.dp))

                if (uiState is OnboardingUiState.Error) {
                    Text(
                        text = uiState.message,
                        color = Color(0xFFFF6B6B),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                if (uiState is OnboardingUiState.KycSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = colorResource(id = R.color.rho_red),
                    )
                } else {
                    Button(
                        onClick = { onSubmitKyc(fullName, documentNumber, rfc, curp) },
                        enabled = isFormComplete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("onboarding_form_submit_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(id = R.color.rho_red),
                            disabledContainerColor = Color.Gray.copy(alpha = 0.4f),
                        ),
                    ) {
                        Text(
                            text = "Guardar y Continuar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
