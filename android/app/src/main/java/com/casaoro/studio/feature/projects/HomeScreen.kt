package com.casaoro.studio.feature.projects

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.ui.components.CasaOroButton
import com.casaoro.studio.ui.components.CasaOroCard
import com.casaoro.studio.ui.components.CasaOroOutlinedButton
import com.casaoro.studio.ui.components.CasaOroSectionHeader
import com.casaoro.studio.ui.components.TrustBadgeRow
import com.casaoro.studio.ui.theme.CasaOroSpacing

private data class ProcessStep(
    val number: String,
    val title: String,
    val description: String,
)

private val CASAORO_STEPS = listOf(
    ProcessStep(
        number = "01",
        title = "Initial Consultation",
        description = "Share your vision, room sizes, and style with Oro or book a designer call.",
    ),
    ProcessStep(
        number = "02",
        title = "Design Planning",
        description = "Select materials, arrange layouts in 2D, and explore 3D renderings.",
    ),
    ProcessStep(
        number = "03",
        title = "Project Execution",
        description = "Precision modular manufacturing in Gurugram and coordinated on-site installation.",
    ),
    ProcessStep(
        number = "04",
        title = "Final Review",
        description = "A thorough walkthrough with you to inspect every detail of your finished space.",
    ),
)

@Composable
fun StudioHomeScreen(
    user: UserProfile?,
    onExploreCatalog: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(CasaOroSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Lg),
    ) {
        val greeting = user?.fullName?.substringBefore(" ")?.let { "Namaste, $it" } ?: "Welcome"
        CasaOroSectionHeader(
            eyebrow = "$greeting · The Casaoro & Orion Furniture",
            title = "Designing your dream spaces",
        )

        TrustBadgeRow()

        CasaOroCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(CasaOroSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
            ) {
                Text(
                    text = "Modular Furniture & Customised Interior Solutions",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Explore Home Furniture, Office setups, and bespoke Interior Services " +
                        "crafted for Delhi NCR homes and commercial spaces.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(CasaOroSpacing.Xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm),
                ) {
                    CasaOroButton(
                        text = "Explore Catalog",
                        onClick = onExploreCatalog,
                        accent = true,
                        modifier = Modifier.weight(1f),
                    )
                    CasaOroOutlinedButton(
                        text = "Showroom Info",
                        onClick = onOpenProfile,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Sm)) {
            Text(
                text = "HOW WE WORK",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
            CASAORO_STEPS.forEach { step ->
                CasaOroCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(CasaOroSpacing.Md),
                        horizontalArrangement = Arrangement.spacedBy(CasaOroSpacing.Md),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = step.number,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
