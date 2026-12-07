/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         SelectedModuleView.kt (composable UI)
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-19
 * ============================================================================
 * Description:
 *      A container component displaying the signature dark red content area
 *      for the active top navigation tab destination. Renders Fintech feature
 *      options (Loans, Balance breakdown) over the signature Rho Studio card layout.
 * ============================================================================
 */
package com.rho.studio.ui.features.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rho.studio.ui.core.ui.theme.RhoDarkRed
import com.rho.studio.ui.features.home.HomeViewModel
import com.rho.studio.ui.features.home.model.ServiceModule

/**
 * Animated card container displaying active module details.
 * Performs a "layover card" animation when [selectedTabId] changes.
 *
 * @param selectedTabId ID of currently selected navigation tab.
 * @param services Available service modules list.
 * @param viewModel HomeViewModel providing service grid logic.
 * @param onLoanClick Callback triggered when a loan card option is selected.
 * @param onBalanceClick Callback triggered when balance detail breakdown is tapped.
 * @param modifier Layout modifier.
 */
@Composable
fun SelectedModuleView(
    selectedTabId: String,
    services: List<ServiceModule>,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
    onLoanClick: ((String) -> Unit)? = null,
    onBalanceClick: (() -> Unit)? = null,
) {
    AnimatedContent(
        targetState = selectedTabId,
        transitionSpec = {
            (slideInVertically(
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                initialOffsetY = { fullHeight -> (fullHeight * 0.25f).toInt() },
            ) + fadeIn(
                animationSpec = tween(durationMillis = 380),
            ) + scaleIn(
                animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                initialScale = 0.93f,
            )).togetherWith(
                fadeOut(
                    animationSpec = tween(durationMillis = 280),
                ) + scaleOut(
                    animationSpec = tween(durationMillis = 280),
                    targetScale = 0.96f,
                ),
            ).apply {
                targetContentZIndex = 1f
            }
        },
        label = "selectedModuleCardLayover",
        modifier = modifier,
    ) { targetTabId ->
        val activeModule = services.find { it.id == targetTabId } ?: services.firstOrNull()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(RhoDarkRed)
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                activeModule?.let { module ->
                    Text(
                        text = stringResource(id = module.titleRes),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                when (targetTabId) {
                    "loans" -> {
                        FintechOptionCard(
                            title = "Personal Loan #1001",
                            subtitle = "Balance: $25,000.00 • Active",
                            icon = Icons.Default.MonetizationOn,
                            onClick = { onLoanClick?.invoke("LOAN-1001") },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FintechOptionCard(
                            title = "Business Credit Line #2002",
                            subtitle = "Balance: $50,000.00 • Active",
                            icon = Icons.Default.AccountBalance,
                            onClick = { onLoanClick?.invoke("LOAN-2002") },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FintechOptionCard(
                            title = "Auto Finance #3003",
                            subtitle = "Balance: $18,500.00 • Active",
                            icon = Icons.Default.CreditCard,
                            onClick = { onLoanClick?.invoke("LOAN-3003") },
                        )
                    }

                    "balance" -> {
                        FintechOptionCard(
                            title = "View Account Balance Details",
                            subtitle = "Net Liquidity: $173,730.50",
                            icon = Icons.Default.AccountBalance,
                            onClick = { onBalanceClick?.invoke() },
                        )
                    }

                    else -> {
                        ServiceList(
                            viewModel = viewModel,
                            modifier = Modifier.height(360.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FintechOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Color.White.copy(alpha = 0.15f))
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.35f), shape = cardShape)
            .clickable { onClick() }
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(end = 12.dp),
                )

                Column {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open",
                tint = Color.White,
            )
        }
    }
}
