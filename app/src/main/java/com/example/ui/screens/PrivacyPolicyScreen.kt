package com.example.ui.screens

import com.example.ui.util.localizedUiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.ui.components.ConsentMateCard
import com.example.ui.components.ConsentMateTopBar
import com.example.ui.components.HumanLegalReviewBanner
import com.example.ui.components.SectionHeading
import com.example.ui.components.focusHighlight
import com.example.ui.util.PublisherContacts

@Composable
fun PrivacyPolicyScreen(
    onNavigateBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("privacy_policy_screen")
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        ConsentMateTopBar(
            title = stringResource(R.string.privacy_policy_title),
            subtitle = stringResource(R.string.privacy_policy_subtitle),
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HumanLegalReviewBanner()

            PolicyClauseCard(
                icon = Icons.Rounded.FolderShared,
                title = stringResource(R.string.privacy_collected_title),
                body = stringResource(R.string.privacy_collected_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.EnhancedEncryption,
                title = stringResource(R.string.privacy_on_device_title),
                body = stringResource(R.string.privacy_on_device_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.BluetoothConnected,
                title = stringResource(R.string.privacy_bluetooth_title),
                body = stringResource(R.string.privacy_bluetooth_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.Description,
                title = stringResource(R.string.privacy_exports_title),
                body = stringResource(R.string.privacy_exports_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.DeleteSweep,
                title = stringResource(R.string.privacy_retention_title),
                body = stringResource(R.string.privacy_retention_body)
            )

            PolicyClauseCard(
                icon = Icons.Rounded.Balance,
                title = stringResource(R.string.privacy_limits_title),
                body = stringResource(R.string.privacy_limits_body)
            )

            ConsentMateCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeading(
                        text = stringResource(R.string.publisher_contact_heading),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(localizedUiText("Independent Cyber Litigation Advisor"), style = MaterialTheme.typography.bodyMedium)
                    Text(localizedUiText("Independent Cyber Security Advisor"), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_name_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_email_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_phone_value), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.contact_website_value), style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
internal fun PolicyClauseCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    ConsentMateCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth().semantics { heading() }
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Justify
                )
            }
        }
    }
}

@Composable
internal fun PublisherContactCard(
    onPrimaryEmailClick: () -> Unit,
    onSecondaryEmailClick: () -> Unit
) {
    ConsentMateCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                SectionHeading(
                    text = stringResource(R.string.publisher_contact_heading),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = PublisherContacts.NAME,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = PublisherContacts.ROLE.replace(" | ", "\n"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = onPrimaryEmailClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .focusHighlight(RoundedCornerShape(14.dp))
                    .testTag("publisher_primary_email_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(PublisherContacts.PRIMARY_EMAIL)
            }

            OutlinedButton(
                onClick = onSecondaryEmailClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .focusHighlight(RoundedCornerShape(14.dp))
                    .testTag("publisher_secondary_email_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(PublisherContacts.SECONDARY_EMAIL)
            }
        }
    }
}
