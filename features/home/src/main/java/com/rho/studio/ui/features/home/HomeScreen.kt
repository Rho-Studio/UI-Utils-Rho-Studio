/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         HomeScreen.kt (composable UI)
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      The primary landing screen of the application, serving as the main
 *      Rho Studio Home screen. It establishes the primary entry point and
 *      experience for user interactions. It orchestrates the display of
 *      the top navigation bar, header with theme drawer and profile actions,
 *      selected module container, theme settings side panel, and footer over
 *      the signature Rho Studio frosted glass background.
 *
 *      Key Features:
 *          • Profile & Theme Actions: Triggers for Profile screen navigation
 *            and ThemeSidePanel drawer for theme mode switching (Dark, Light, System).
 *          • Frosted Glass Background: Uses rhoGlassBackground() to preserve the
 *            brand vertical gradient with ambient frosted glass specularity.
 *          • Top Navigation Integration: Renders the branded TopNavigationBar
 *            with capsule tabs corresponding to available feature modules.
 *          • Multi-ViewModel Architecture: Coordinates state between
 *            HeaderViewModel (navigation/profile) and HomeViewModel (content).
 *          • Responsive Layout: Uses weighted components to ensure the active
 *            module container occupies available vertical space effectively.
 * ============================================================================
 */

package com.rho.studio.ui.features.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rho.studio.ui.core.data.manager.ThemeManager
import com.rho.studio.ui.core.domain.model.ThemeMode
import com.rho.studio.ui.core.ui.footers.PageFooter
import com.rho.studio.ui.core.ui.headers.HeaderViewModel
import com.rho.studio.ui.core.ui.headers.PageHeader
import com.rho.studio.ui.core.ui.navigation.TopNavigationBar
import com.rho.studio.ui.core.ui.navigation.TopNavItem
import com.rho.studio.ui.core.ui.panels.ThemeSidePanel
import com.rho.studio.ui.core.ui.theme.rhoGlassBackground
import com.rho.studio.ui.features.home.components.SelectedModuleView

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    modifier: Modifier = Modifier,
    headerViewModel: HeaderViewModel = viewModel(),
    themeManager: ThemeManager? = null,
    onProfileClick: (() -> Unit)? = null,
    onLoanClick: ((String) -> Unit)? = null,
    onBalanceClick: (() -> Unit)? = null,
) {
    val services by homeViewModel.services.collectAsState()
    val selectedTabId by homeViewModel.selectedTabId.collectAsState()
    var isThemePanelOpen by remember { mutableStateOf(false) }
    val currentThemeMode = themeManager?.themeMode?.collectAsState()?.value ?: ThemeMode.DARK

    val navItems = services.map { service ->
        TopNavItem(
            id = service.id,
            title = stringResource(id = service.titleRes),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .rhoGlassBackground(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            PageHeader(
                viewModel = headerViewModel,
                onOpenThemePanel = { isThemePanelOpen = true },
                onProfileClick = onProfileClick,
                modifier = Modifier.fillMaxWidth(),
            )

            TopNavigationBar(
                items = navItems,
                selectedItemId = selectedTabId,
                onTabSelected = { homeViewModel.selectTab(it) },
                modifier = Modifier.fillMaxWidth(),
            )

            SelectedModuleView(
                selectedTabId = selectedTabId,
                services = services,
                viewModel = homeViewModel,
                onLoanClick = onLoanClick,
                onBalanceClick = onBalanceClick,
                modifier = Modifier.weight(1f),
            )

            PageFooter(
                onLogoutClick = { homeViewModel.logout() },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        ThemeSidePanel(
            isOpen = isThemePanelOpen,
            currentThemeMode = currentThemeMode,
            onThemeModeSelected = { mode ->
                themeManager?.setThemeMode(mode)
            },
            onClose = { isThemePanelOpen = false },
        )
    }
}
