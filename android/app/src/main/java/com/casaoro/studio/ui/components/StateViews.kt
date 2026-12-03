package com.casaoro.studio.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.casaoro.studio.R
import com.casaoro.studio.ui.motion.LocalReducedMotion
import com.casaoro.studio.ui.theme.CasaOroSpacing
import com.casaoro.studio.ui.theme.LocalCasaOroExtendedColors

@Composable
fun CasaOroLoadingSkeleton(
    modifier: Modifier = Modifier,
    cardCount: Int = 4,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(CasaOroSpacing.Md),
        verticalArrangement = Arrangement.spacedBy(CasaOroSpacing.Md),
    ) {
        repeat(cardCount) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        }
    }
}

@Composable
fun CasaOroEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val reducedMotion = LocalReducedMotion.current
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.lottie_empty_blueprint),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(CasaOroSpacing.Lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LottieAnimation(
            composition = composition,
            isPlaying = !reducedMotion,
            iterations = if (reducedMotion) 1 else LottieConstants.IterateForever,
            modifier = Modifier.size(120.dp),
        )
        Spacer(modifier = Modifier.height(CasaOroSpacing.Md))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(CasaOroSpacing.Sm))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(CasaOroSpacing.Lg))
            CasaOroButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun CasaOroErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryHint: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(CasaOroSpacing.Lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(CasaOroSpacing.Md))
        Text(
            text = "Something went wrong",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(CasaOroSpacing.Sm))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (secondaryHint != null) {
            Spacer(modifier = Modifier.height(CasaOroSpacing.Sm))
            Text(
                text = secondaryHint,
                style = MaterialTheme.typography.labelMedium,
                color = LocalCasaOroExtendedColors.current.accentText,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(CasaOroSpacing.Lg))
        CasaOroButton(text = "Try Again", onClick = onRetry)
    }
}

@Composable
fun CasaOroOfflineBanner(
    message: String = "Offline mode — showing saved local data",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CasaOroSpacing.Md, vertical = CasaOroSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(CasaOroSpacing.Sm))
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
