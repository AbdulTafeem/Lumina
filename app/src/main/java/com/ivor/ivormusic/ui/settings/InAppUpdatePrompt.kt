package com.ivor.ivormusic.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.ivor.ivormusic.BuildConfig
import com.ivor.ivormusic.data.UpdateRepository
import com.ivor.ivormusic.data.UpdateResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

@Composable
fun InAppUpdatePrompt(localOnlyMode: Boolean) {
    if (localOnlyMode) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { UpdateRepository() }

    var availableUpdate by remember { mutableStateOf<UpdateResult.UpdateAvailable?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val result = repository.checkForUpdate(
            repoPath = BuildConfig.GITHUB_REPO,
            currentVersion = BuildConfig.VERSION_NAME
        )
        if (result is UpdateResult.UpdateAvailable) {
            availableUpdate = result
        }
    }

    val update = availableUpdate
    if (update != null && !dismissed) {
        AlertDialog(
            onDismissRequest = { if (!isDownloading) dismissed = true },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(32.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Veyraq v${update.latestVersion} Available",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = update.releaseNotes.ifBlank {
                            "A new version of Veyraq with performance improvements and new features is ready."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isDownloading) {
                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Downloading update... ${(downloadProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    errorText?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDownloading,
                    onClick = {
                        val apkUrl = update.apkDownloadUrl
                        if (apkUrl.isNullOrBlank()) {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.htmlUrl)))
                            return@Button
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                            !context.packageManager.canRequestPackageInstalls()
                        ) {
                            val settingsIntent = Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:${context.packageName}")
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(settingsIntent)
                            return@Button
                        }

                        isDownloading = true
                        errorText = null
                        scope.launch {
                            try {
                                val apkFile = withContext(Dispatchers.IO) {
                                    val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                                    dir.listFiles()?.forEach { it.delete() }; val target = File(dir, "veyraq-v${update.latestVersion}.apk")
                                    val req = Request.Builder().url(apkUrl).build()
                                    OkHttpClient().newCall(req).execute().use { resp ->
                                        if (!resp.isSuccessful) throw Exception("Download failed (${resp.code})")
                                        val body = resp.body ?: throw Exception("Empty update file")
                                        val total = body.contentLength()
                                        body.byteStream().use { input ->
                                            FileOutputStream(target).use { output ->
                                                val buf = ByteArray(8192)
                                                var read: Int
                                                var downloaded = 0L
                                                while (input.read(buf).also { read = it } != -1) {
                                                    output.write(buf, 0, read)
                                                    downloaded += read
                                                    if (total > 0) {
                                                        downloadProgress = (downloaded.toFloat() / total).coerceIn(0f, 1f)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    target
                                }
                                isDownloading = false
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    apkFile
                                )
                                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/vnd.android.package-archive")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(installIntent)
                            } catch (e: Exception) {
                                isDownloading = false
                                errorText = e.message ?: "Update download failed"
                            }
                        }
                    }
                ) {
                    Text(if (isDownloading) "Downloading..." else "Update Now")
                }
            },
            dismissButton = {
                if (!isDownloading) {
                    TextButton(onClick = { dismissed = true }) {
                        Text("Later")
                    }
                }
            }
        )
    }
}