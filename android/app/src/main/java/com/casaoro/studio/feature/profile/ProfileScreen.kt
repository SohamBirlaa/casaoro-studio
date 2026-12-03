package com.casaoro.studio.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.ui.components.CasaOroCard
import com.casaoro.studio.ui.components.CasaOroOutlinedButton
import com.casaoro.studio.ui.components.CasaOroSectionHeader
import com.casaoro.studio.ui.theme.CasaOroSpacing

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSignOut: () -> Unit,
    onSignedOutNav: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(state.signedOut) {
        if (state.signedOut) {
            onSignedOutNav()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(CasaOroSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Md),
    ) {
        CasaOroSectionHeader(
            eyebrow = "STUDIO ACCOUNT",
            title = state.user?.fullName ?: "Guest Profile",
        )

        state.user?.let { user ->
            CasaOroCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(CasaOroSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(user.email, style = MaterialTheme.typography.titleMedium)
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = user.role.wireValue.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (!user.phone.isNullOrBlank()) {
                        Text(
                            text = user.phone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        CasaOroCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(CasaOroSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm)) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            label = {
                                Text(
                                    mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                )
                            },
                        )
                    }
                }
            }
        }

        CasaOroCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(CasaOroSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Xs),
            ) {
                Text(
                    text = "The Casaoro & Orion Furniture",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "Phone & WhatsApp: +91-9990984545",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Showroom: 69/6A, First Floor, Rama Road Industrial Area, " +
                        "New Delhi - 110015 (Near Kirti Nagar Metro Station)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Factory: Plot No - 52, Bajghera, Sector-112, Gurugram - 122017",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(CasaOroSpacing.Sm))

        CasaOroOutlinedButton(
            text = "Sign Out",
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
