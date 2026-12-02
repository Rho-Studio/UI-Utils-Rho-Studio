/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         PageHeader.kt (composable UI)
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-08-06
 * ============================================================================
 * Description:
 *      A standardized header component that serves as the primary entry point
 *      for user orientation within the application's layout.
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.headers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rho.studio.ui.core.ui.R

@Composable
fun PageHeader(
    viewModel: HeaderViewModel,
    modifier: Modifier = Modifier,
    onOpenThemePanel: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val title by viewModel.title.collectAsState()

    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onProfileClick != null) Modifier.clickable { onProfileClick() }
                    else Modifier
                ),
        ) {
            Text(
                text = stringResource(id = R.string.welcome_user, currentUser?.name ?: "User"),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.silver_gray),
            )
            Text(
                text = title,
                fontSize = 16.sp,
                color = colorResource(id = R.color.silver_gray),
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            onProfileClick?.let { onProfile ->
                IconButton(
                    onClick = onProfile,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorResource(id = R.color.rho_strong_gray).copy(alpha = 0.75f)),
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Open Profile",
                        tint = Color.White,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            onOpenThemePanel?.let { onOpen ->
                IconButton(
                    onClick = onOpen,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colorResource(id = R.color.rho_red).copy(alpha = 0.65f)),
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Open Theme Settings",
                        tint = Color.White,
                    )
                }
            }
        }
    }
}
