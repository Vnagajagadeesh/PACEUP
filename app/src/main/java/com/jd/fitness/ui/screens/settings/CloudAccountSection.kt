package com.jd.fitness.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jd.fitness.data.sync.CloudAccountState
import com.jd.fitness.data.sync.CloudSyncStatus
import com.jd.fitness.ui.components.PaceUpStatusBadge
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.theme.LocalCadenceColors

@Composable
fun CloudAccountSection(
    accountState: CloudAccountState,
    onManualBackup: () -> Unit,
    onRestore: () -> Unit,
    onDeleteAccountConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalCadenceColors.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PaceUpSurface {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cloud Account & Backup", style = MaterialTheme.typography.titleLarge)
                PaceUpStatusBadge(
                    text = if (accountState.isSignedIn) "CONNECTED" else "LOCAL ONLY",
                    color = if (accountState.isSignedIn) extra.success else extra.textSubtle
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (accountState.isSignedIn) {
                    "Signed in as ${accountState.accountEmail ?: "Authenticated User"}"
                } else {
                    "Your data is stored locally in Room. Sign in with Google/Supabase in Cloud Sync to enable encrypted cloud backup."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textMuted
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sync Status: ${accountState.syncStatus.label}", style = MaterialTheme.typography.labelLarge)
                Text("Pending: ${accountState.pendingChangesCount}", style = MaterialTheme.typography.labelLarge)
            }
            if (accountState.lastError != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = accountState.lastError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.error
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onManualBackup,
                    enabled = accountState.syncStatus != CloudSyncStatus.SYNCING,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Backup Now")
                }
                OutlinedButton(
                    onClick = onRestore,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Restore")
                }
            }
        }

        if (accountState.isSignedIn) {
            PaceUpSurface(borderColor = extra.error.copy(alpha = 0.4f)) {
                Text("Account Privacy & Deletion", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Permanently delete your cloud account and all synchronized backups. Local device data is preserved unless uninstalled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = extra.error)
                ) {
                    Text("Request Account Deletion")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Cloud Account?") },
            text = {
                Text("This will permanently delete your cloud account and synchronized backups via the server-side delete-account function. This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.error)
                ) {
                    Text("Delete Account")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
