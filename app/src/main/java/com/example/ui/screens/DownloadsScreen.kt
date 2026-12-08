package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CatalogResourceEntity
import com.example.data.local.DownloadRecordEntity
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalDarkTerminalPalette
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DownloadsScreen(
    uiState: MainUiState,
    onOpenMenu: () -> Unit,
    onSelectFilter: (String) -> Unit,
    onStartDownload: (CatalogResourceEntity) -> Unit,
    onCancelDownload: (String) -> Unit,
    onRetryDownload: (DownloadRecordEntity) -> Unit,
    onDeleteDownload: (DownloadRecordEntity) -> Unit,
    onClearAllDownloads: () -> Unit,
    onBuildOpenIntent: (DownloadRecordEntity) -> Intent?,
    onBuildShareIntent: (DownloadRecordEntity) -> Intent?,
    onReadPreviewText: (DownloadRecordEntity) -> String?,
    downloadsFolderPath: String,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current
    val filters = listOf("All", "Tools", "Scripts", "Resources")

    var confirmClearAll by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<DownloadRecordEntity?>(null) }
    var previewRecord by remember { mutableStateOf<DownloadRecordEntity?>(null) }
    var folderLimitationDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Downloads",
            showBackButton = false,
            onLeadingClick = onOpenMenu
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Illustration Card
            item {
                NeonCard(isHighlighted = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(p.neonPrimary.copy(alpha = 0.16f))
                                .border(2.dp, p.neonPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = "Your Downloads",
                                tint = p.neonPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Your Downloads",
                            style = MaterialTheme.typography.headlineMedium,
                            color = p.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Download trusted documentation & study guides via HTTPS into app-scoped storage. Files are never executed automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary
                        )
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { cat ->
                        CategoryChip(
                            label = cat,
                            selected = uiState.downloadCategoryFilter == cat,
                            onClick = { onSelectFilter(cat) },
                            testTag = "download_filter_$cat"
                        )
                    }
                }
            }

            // Action Buttons: Clear All & Open Folder
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlowButton(
                        text = "Clear All",
                        leadingIcon = Icons.Filled.DeleteSweep,
                        outlined = true,
                        enabled = uiState.downloads.isNotEmpty(),
                        onClick = { confirmClearAll = true },
                        modifier = Modifier.weight(1f),
                        testTag = "downloads_clear_all_btn"
                    )
                    GlowButton(
                        text = "Open Folder",
                        leadingIcon = Icons.Filled.FolderOpen,
                        onClick = {
                            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
                            val canResolve = intent.resolveActivity(context.packageManager) != null
                            if (canResolve) {
                                // Show scoped-storage folder info + option to open Files app
                                folderLimitationDialog = true
                            } else {
                                folderLimitationDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "downloads_open_folder_btn"
                    )
                }
            }

            // Downloaded Files Section (Real files only)
            item {
                SectionHeader(
                    title = "Downloaded Files (${uiState.filteredDownloads.size})",
                    icon = Icons.Filled.FileDownloadDone
                )
            }

            if (uiState.filteredDownloads.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.CloudOff,
                        title = "No files downloaded yet",
                        subtitle = "Select a resource below to download it securely to this device."
                    )
                }
            } else {
                items(uiState.filteredDownloads, key = { it.id }) { rec ->
                    DownloadedFileCard(
                        record = rec,
                        onCancel = { onCancelDownload(rec.resourceId) },
                        onRetry = { onRetryDownload(rec) },
                        onOpen = {
                            val intent = onBuildOpenIntent(rec)
                            val openedExternally = intent != null &&
                                intent.resolveActivity(context.packageManager) != null &&
                                runCatching { context.startActivity(intent); true }.getOrDefault(false)
                            if (!openedExternally) {
                                previewRecord = rec
                            }
                        },
                        onPreview = { previewRecord = rec },
                        onShare = {
                            val intent = onBuildShareIntent(rec)
                            if (intent != null) {
                                context.startActivity(Intent.createChooser(intent, "Share ${rec.fileName}"))
                            } else {
                                onShowMessage("File unavailable on storage.")
                            }
                        },
                        onDelete = { deleteTarget = rec }
                    )
                }
            }

            // Available HTTPS Resource Catalog
            item {
                SectionHeader(
                    title = "Available Resource Catalog",
                    icon = Icons.Filled.LibraryBooks
                )
            }

            items(uiState.filteredCatalogResources, key = { it.id }) { res ->
                val activeRecord = uiState.downloads.firstOrNull { it.resourceId == res.id }
                val isDownloading = activeRecord?.status == "DOWNLOADING" || activeRecord?.status == "QUEUED"
                val isCompleted = activeRecord?.status == "COMPLETED"

                NeonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_resource_${res.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(p.neonPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (res.category) {
                                    "Tools" -> Icons.Filled.Build
                                    "Scripts" -> Icons.Filled.Code
                                    else -> Icons.Filled.Description
                                },
                                contentDescription = null,
                                tint = p.neonPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = p.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${res.fileName} • ${res.category} ${if (res.expectedSizeLabel.isNotBlank()) "• ${res.expectedSizeLabel}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.neonPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (res.publisher.isNotBlank()) {
                                Text(
                                    text = "Source: ${res.publisher}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.textMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (isDownloading) onCancelDownload(res.id)
                                else onStartDownload(res)
                            },
                            modifier = Modifier.testTag("download_btn_${res.id}")
                        ) {
                            Icon(
                                imageVector = when {
                                    isDownloading -> Icons.Filled.Close
                                    isCompleted -> Icons.Filled.Refresh
                                    else -> Icons.Filled.Download
                                },
                                contentDescription = if (isDownloading) "Cancel download" else "Download ${res.title}",
                                tint = if (isDownloading) CrimsonError else p.neonPrimary
                            )
                        }
                    }
                    if (res.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = res.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            title = { Text("Clear Managed Downloads?") },
            text = { Text("This deletes all files downloaded by Dark Terminal from app storage. Other device files are untouched.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllDownloads()
                        confirmClearAll = false
                    }
                ) { Text("Clear All", color = CrimsonError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) { Text("Cancel") }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete Download?") },
            text = { Text("Remove ${target.fileName} from device storage?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDownload(target)
                        deleteTarget = null
                    }
                ) { Text("Delete", color = CrimsonError) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }

    previewRecord?.let { rec ->
        val content = remember(rec.id, rec.updatedAt) {
            onReadPreviewText(rec) ?: "Unable to preview binary or missing file."
        }
        AlertDialog(
            onDismissRequest = { previewRecord = null },
            title = { Text(rec.fileName) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    if (rec.sha256.isNotBlank()) {
                        Text(
                            text = "SHA-256: ${rec.sha256.take(24)}...",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = p.neonPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    LazyColumn {
                        item {
                            Text(
                                text = content,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = MonoFontFamily
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewRecord = null }) { Text("Close") }
            }
        )
    }

    if (folderLimitationDialog) {
        AlertDialog(
            onDismissRequest = { folderLimitationDialog = false },
            icon = { Icon(Icons.Filled.Folder, contentDescription = null, tint = p.neonPrimary) },
            title = { Text("App-Scoped Downloads Folder") },
            text = {
                Text(
                    "Android scoped storage isolates app-private downloads inside:\n$downloadsFolderPath\n\nDirect browsing of internal app storage by external file managers is restricted by Android for privacy. Use the Open or Share actions on any downloaded file above."
                )
            },
            confirmButton = {
                TextButton(onClick = { folderLimitationDialog = false }) { Text("Got It") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        folderLimitationDialog = false
                        val docIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(
                                Uri.parse("content://com.android.externalstorage.documents/document/primary%3ADownload"),
                                DocumentsContract.Document.MIME_TYPE_DIR
                            )
                        }
                        runCatching { context.startActivity(docIntent) }
                            .onFailure { onShowMessage("No system file browser available for direct folder view.") }
                    }
                ) { Text("Open System Downloads") }
            }
        )
    }
}

@Composable
private fun DownloadedFileCard(
    record: DownloadRecordEntity,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit,
    onPreview: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    val sizeStr = remember(record.downloadedBytes, record.totalBytes) {
        val bytes = if (record.totalBytes > 0) record.totalBytes else record.downloadedBytes
        when {
            bytes >= 1_048_576 -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576f)
            bytes >= 1024 -> "${bytes / 1024} KB"
            bytes > 0 -> "$bytes B"
            else -> "Pending"
        }
    }

    NeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("downloaded_item_${record.id}"),
        isHighlighted = record.status == "COMPLETED"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (record.status) {
                    "COMPLETED" -> Icons.Filled.CheckCircle
                    "FAILED" -> Icons.Filled.Error
                    "CANCELLED" -> Icons.Filled.Cancel
                    else -> Icons.Filled.Downloading
                },
                contentDescription = record.status,
                tint = when (record.status) {
                    "COMPLETED" -> p.neonPrimary
                    "FAILED" -> CrimsonError
                    "CANCELLED" -> AmberGold
                    else -> p.cyanAccent
                },
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.fileName,
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$sizeStr • ${record.status} • ${dateFmt.format(Date(record.updatedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textSecondary
                )
                if (record.errorMessage.isNotBlank() && record.status == "FAILED") {
                    Text(
                        text = record.errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonError
                    )
                }
            }
        }

        if (record.status == "DOWNLOADING" || record.status == "QUEUED") {
            Spacer(modifier = Modifier.height(8.dp))
            if (record.totalBytes > 0) {
                LinearProgressIndicator(
                    progress = { (record.downloadedBytes.toFloat() / record.totalBytes.toFloat()).coerceIn(0f, 1f) },
                    color = p.neonPrimary,
                    trackColor = p.borderMuted,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LinearProgressIndicator(color = p.neonPrimary, modifier = Modifier.fillMaxWidth())
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (record.status == "DOWNLOADING" || record.status == "QUEUED") {
                TextButton(onClick = onCancel) { Text("Cancel", color = CrimsonError) }
            } else if (record.status == "FAILED" || record.status == "CANCELLED") {
                TextButton(onClick = onRetry) { Text("Retry", color = p.neonPrimary) }
                TextButton(onClick = onDelete) { Text("Remove", color = CrimsonError) }
            } else {
                TextButton(onClick = onPreview) { Text("Read", color = p.cyanAccent) }
                TextButton(onClick = onOpen) { Text("Open", color = p.neonPrimary) }
                IconButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = "Share file", tint = p.neonPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete file", tint = CrimsonError, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
