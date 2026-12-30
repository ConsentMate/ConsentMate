package com.example.ui.screens

import com.example.ui.util.localizedUiText
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.PublisherAttestationInfo
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateSecondaryButton
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.HumanLegalReviewBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.WcagTargetBadge
import com.example.ui.theme.LocalConsentMateColors
import com.example.ui.util.PublisherContacts

@Composable
fun AppInfoScreen(
    publisherInfo: PublisherAttestationInfo,
    onNavigateBack: () -> Unit,
    onOpenLegal: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenAccessibilityStatement: () -> Unit
) {
    val ext = LocalConsentMateColors.current
    val context = LocalContext.current
    val mailSubject = stringResource(R.string.publisher_email_subject_privacy)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_info_screen")
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.app_info_title),
            subtitle = stringResource(R.string.app_info_subtitle),
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HumanLegalReviewBanner()

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ext.heroStart,
                border = BorderStroke(1.5.dp, ext.goldAccent.copy(alpha = 0.65f)),
                modifier = Modifier.size(104.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.consentmate_logo),
                    contentDescription = stringResource(R.string.cd_consentmate_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp))
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.goldAccent,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusPill(
                    label = "v${publisherInfo.versionName} (${publisherInfo.versionCode}) · ${publisherInfo.packageId}",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ConsentMateCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.app_info_offline_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = stringResource(R.string.app_info_offline_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            ConsentMateCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.app_info_build_id_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(text = localizedUiText("APK SHA-256: ${publisherInfo.apkSigningCertSha256}\n\n${publisherInfo.attestationNote}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            ConsentMateCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = ext.success
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.app_info_capabilities_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = stringResource(R.string.app_info_capabilities_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }

            PublisherContactCard(
                onPrimaryEmailClick = {
                    PublisherContacts.launchEmailIntent(
                        context = context,
                        emailAddress = PublisherContacts.PRIMARY_EMAIL,
                        subject = mailSubject
                    )
                },
                onSecondaryEmailClick = {
                    PublisherContacts.launchEmailIntent(
                        context = context,
                        emailAddress = PublisherContacts.SECONDARY_EMAIL,
                        subject = mailSubject
                    )
                }
            )

            ConsentMateSecondaryButton(
                text = stringResource(R.string.privacy_policy_title),
                onClick = onOpenPrivacyPolicy,
                icon = Icons.Rounded.Policy,
                testTag = "app_info_privacy_policy_button"
            )

            ConsentMateSecondaryButton(
                text = stringResource(R.string.settings_nav_legal_title),
                onClick = onOpenLegal,
                icon = Icons.Rounded.Balance,
                testTag = "app_info_legal_button"
            )

            WcagTargetBadge(
                onClick = onOpenAccessibilityStatement,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.app_info_copyright),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
