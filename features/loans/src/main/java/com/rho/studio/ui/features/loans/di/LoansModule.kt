/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         LoansModule.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-07
 * ============================================================================
 * Description:
 *      Dagger module responsible for defining dependency injections for the
 *      independent Loans feature. Binds LoanDetailViewModel into Dagger multibinding.
 * ============================================================================
 */
package com.rho.studio.ui.features.loans.di

import androidx.lifecycle.ViewModel
import com.rho.studio.ui.core.ui.di.ViewModelKey
import com.rho.studio.ui.features.loans.LoanDetailViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
abstract class LoansModule {

    @Binds
    @IntoMap
    @ViewModelKey(LoanDetailViewModel::class)
    abstract fun bindLoanDetailViewModel(viewModel: LoanDetailViewModel): ViewModel
}
