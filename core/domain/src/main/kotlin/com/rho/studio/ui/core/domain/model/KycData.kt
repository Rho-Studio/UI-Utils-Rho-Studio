/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         KycData.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Domain entity representing customer identity verification payload
 *      including RFC and CURP identification numbers.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.model

/**
 * Domain entity representing customer KYC identity verification data.
 *
 * @property fullName Full legal name of the applicant.
 * @property documentNumber Government issued document/ID number.
 * @property dateOfBirth Date of birth string (YYYY-MM-DD format).
 * @property address Primary residential address.
 * @property rfc Mexican Registro Federal de Contribuyentes (13 characters).
 * @property curp Mexican Clave Única de Registro de Población (18 characters).
 */
data class KycData(
    val fullName: String,
    val documentNumber: String,
    val dateOfBirth: String,
    val address: String,
    val rfc: String = "",
    val curp: String = "",
)
