package com.studytrack.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studytrack.app.data.remote.RemoteAppStatus
import com.studytrack.app.data.remote.RemoteControlManager
import com.studytrack.app.ui.navigation.StudyTrackNav
import com.studytrack.app.ui.theme.StudyTrackTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as StudyTrackApplication

        setContent {
            val themeMode by app.userPreferences.themeMode.collectAsStateWithLifecycle()
            var remoteStatus by remember { mutableStateOf(RemoteAppStatus()) }
            var noticeDismissed by remember { mutableStateOf(false) }
            var updateDismissed by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                remoteStatus = RemoteControlManager.syncWithAdmin(
                    context = applicationContext,
                    appVersionName = "1.3.0"
                )
            }

            StudyTrackTheme(themeMode = themeMode) {
                if (!remoteStatus.isEnabled || remoteStatus.isBlocked) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = if (remoteStatus.isBlocked) "Access Restricted" else "Maintenance",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (remoteStatus.isBlocked) {
                                        "This device has been restricted by the administrator."
                                    } else {
                                        remoteStatus.maintenanceMessage
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    StudyTrackNav(app = app)

                    if (remoteStatus.latestVersionCode > 4 && !updateDismissed) {
                        AlertDialog(
                            onDismissRequest = {
                                if (!remoteStatus.forceUpdate) updateDismissed = true
                            },
                            title = { Text("Update Available (v${remoteStatus.latestVersionName})") },
                            text = {
                                Text("A newer version of StudyTrack is available. Please update for the latest features.")
                            },
                            confirmButton = {
                                if (remoteStatus.updateUrl.isNotBlank()) {
                                    TextButton(onClick = {
                                        runCatching {
                                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(remoteStatus.updateUrl)))
                                        }
                                    }) {
                                        Text("Update Now")
                                    }
                                }
                            },
                            dismissButton = {
                                if (!remoteStatus.forceUpdate) {
                                    TextButton(onClick = { updateDismissed = true }) {
                                        Text("Later")
                                    }
                                }
                            }
                        )
                    } else if (remoteStatus.noticeEnabled &&
                        remoteStatus.noticeMessage.isNotBlank() &&
                        !noticeDismissed
                    ) {
                        AlertDialog(
                            onDismissRequest = { noticeDismissed = true },
                            title = {
                                Text(remoteStatus.noticeTitle.ifBlank { "Announcement" })
                            },
                            text = { Text(remoteStatus.noticeMessage) },
                            confirmButton = {
                                TextButton(onClick = { noticeDismissed = true }) {
                                    Text("OK")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
