package com.pocketdev.clipboard_manager.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.clipboard_manager.R
import com.pocketdev.clipboard_manager.model.AppLanguage
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.ItemType
import com.pocketdev.clipboard_manager.model.NoteImage
import com.pocketdev.clipboard_manager.ui.i18n.LocalAppStrings
import com.pocketdev.clipboard_manager.util.ClipboardHelper
import com.pocketdev.clipboard_manager.util.DateTimeHelper
import com.pocketdev.clipboard_manager.util.ImageHelper
import com.pocketdev.clipboard_manager.util.UrlDetector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    initialItem: ClipItem?,
    defaultType: ItemType,
    clipFontSizeSp: Float,
    language: AppLanguage,
    hasPinConfigured: Boolean,
    onRequirePinSetup: (onReady: () -> Unit) -> Unit,
    onSave: (ClipItem) -> Unit,
    onCancel: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    var title by remember(initialItem?.id) { mutableStateOf(initialItem?.title ?: "") }
    var content by remember(initialItem?.id) { mutableStateOf(initialItem?.content ?: "") }
    var folder by remember(initialItem?.id) { mutableStateOf(initialItem?.folder ?: "") }
    var type by remember(initialItem?.id) { mutableStateOf(initialItem?.type ?: defaultType) }
    var isLocked by remember(initialItem?.id) { mutableStateOf(initialItem?.isLocked ?: false) }
    var isHidden by remember(initialItem?.id) { mutableStateOf(initialItem?.isHidden ?: false) }
    var isPinned by remember(initialItem?.id) { mutableStateOf(initialItem?.isPinned ?: false) }
    val images = remember(initialItem?.id) {
        mutableStateListOf<NoteImage>().apply {
            addAll(initialItem?.images ?: emptyList())
        }
    }

    var previewImage by remember { mutableStateOf<NoteImage?>(null) }
    var showUnsavedDialog by remember { mutableStateOf(false) }

    val detectedUrls = remember(title, content) {
        UrlDetector.extractUrls(title, content)
    }

    val hasChanges = remember(title, content, folder, type, isLocked, isHidden, isPinned, images.toList()) {
        if (initialItem == null) {
            title.isNotBlank() || content.isNotBlank() || images.isNotEmpty()
        } else {
            title != initialItem.title ||
                content != initialItem.content ||
                folder != initialItem.folder ||
                type != initialItem.type ||
                isLocked != initialItem.isLocked ||
                isHidden != initialItem.isHidden ||
                isPinned != initialItem.isPinned ||
                images.toList() != initialItem.images
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val imported = ImageHelper.importImage(context, uri)
            if (imported != null) {
                images.add(imported)
            }
        }
    }

    fun buildResultItem(): ClipItem {
        val now = System.currentTimeMillis()
        return (initialItem ?: ClipItem(createdAt = now)).copy(
            title = title.trim(),
            content = content,
            type = type,
            folder = folder.trim(),
            detectedUrls = detectedUrls,
            images = images.toList(),
            isLocked = isLocked,
            isHidden = isHidden,
            isDraft = false,
            isPinned = isPinned,
            updatedAt = now
        )
    }

    fun handleBack() {
        if (hasChanges && (content.isNotBlank() || title.isNotBlank() || images.isNotEmpty())) {
            showUnsavedDialog = true
        } else {
            onCancel()
        }
    }

    BackHandler { handleBack() }

    if (showUnsavedDialog) {
        ConfirmActionDialog(
            title = strings.unsavedChangesTitle,
            message = strings.unsavedChangesMsg,
            confirmText = strings.discard,
            onDismiss = { showUnsavedDialog = false },
            onConfirm = {
                showUnsavedDialog = false
                onCancel()
            }
        )
    }

    previewImage?.let { img ->
        ImagePreviewDialog(image = img, onDismiss = { previewImage = null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            initialItem != null -> strings.editorEditItem
                            type == ItemType.NOTE -> strings.editorNewNote
                            else -> strings.editorNewClip
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = ::handleBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    // Paste from clipboard into content
                    IconButton(
                        onClick = {
                            val clipText = ClipboardHelper.readSystemClipboardText(context)
                            if (clipText.isNullOrBlank()) {
                                onShowMessage(strings.clipboardEmpty)
                            } else {
                                content = if (content.isBlank()) clipText else "$content\n$clipText"
                                onShowMessage(strings.pastedFromClipboard)
                            }
                        }
                    ) {
                        Icon(painter = painterResource(R.drawable.ic_paste), contentDescription = strings.paste)
                    }
                    // Copy content
                    IconButton(
                        onClick = {
                            val textToCopy = if (content.isNotBlank()) content else title
                            if (textToCopy.isNotBlank()) {
                                ClipboardHelper.copyToSystemClipboard(context, textToCopy)
                                onShowMessage(strings.copiedToClipboard)
                            }
                        }
                    ) {
                        Icon(painter = painterResource(R.drawable.ic_copy), contentDescription = strings.copy)
                    }
                    // Share
                    IconButton(
                        onClick = {
                            ClipboardHelper.shareItem(context, buildResultItem())
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = strings.share)
                    }
                    // Save final
                    IconButton(
                        enabled = title.isNotBlank() || content.isNotBlank() || images.isNotEmpty(),
                        onClick = { onSave(buildResultItem()) }
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = strings.save)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Type + Quick Attribute Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = type == ItemType.CLIP,
                    onClick = { type = ItemType.CLIP },
                    label = { Text(strings.typeClip) }
                )
                FilterChip(
                    selected = type == ItemType.NOTE,
                    onClick = { type = ItemType.NOTE },
                    label = { Text(strings.typeNote) }
                )
                FilterChip(
                    selected = isLocked,
                    onClick = {
                        if (!isLocked && !hasPinConfigured) {
                            onRequirePinSetup { isLocked = true }
                        } else {
                            isLocked = !isLocked
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (isLocked) strings.unlockClip else strings.lockClip) }
                )
                FilterChip(
                    selected = isHidden,
                    onClick = { isHidden = !isHidden },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(
                                if (isHidden) R.drawable.ic_visibility_off else R.drawable.ic_visibility
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (isHidden) strings.unhideClip else strings.hideClip) }
                )
                FilterChip(
                    selected = isPinned,
                    onClick = { isPinned = !isPinned },
                    label = { Text(if (isPinned) strings.unpin else strings.pinToTop) }
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.titleHint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = folder,
                onValueChange = { folder = it },
                label = { Text(strings.folderLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(strings.contentHint) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = clipFontSizeSp.sp,
                    lineHeight = (clipFontSizeSp * 1.4f).sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp)
            )

            // Auto-detected URLs preview
            if (detectedUrls.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_link),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${strings.detectedLinksTitle} (${detectedUrls.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        detectedUrls.forEach { url ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AssistChip(
                                    onClick = { UrlDetector.openUrl(context, url) },
                                    label = {
                                        Text(
                                            text = url,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        ClipboardHelper.copyToSystemClipboard(context, url)
                                        onShowMessage(strings.copiedToClipboard)
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_copy),
                                        contentDescription = strings.copyLink,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Attached Pictures with Descriptions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.attachedImages} (${images.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = { imagePickerLauncher.launch("image/*") }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_image),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addImage)
                }
            }

            images.forEachIndexed { index, img ->
                val bmp = remember(img.fileName) {
                    ImageHelper.loadBitmap(context, img.fileName, 600)?.asImageBitmap()
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = img.description,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { previewImage = img }
                                )
                            }
                            OutlinedTextField(
                                value = img.description,
                                onValueChange = { desc ->
                                    images[index] = img.copy(description = desc)
                                },
                                label = { Text(strings.imageDescriptionHint) },
                                maxLines = 3,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { images.removeAt(index) }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = strings.removeImage,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Timestamps if editing existing
            if (initialItem != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "${strings.savedAt}: ${DateTimeHelper.formatDateTime(initialItem.createdAt, language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${strings.updatedAt}: ${DateTimeHelper.formatDateTime(initialItem.updatedAt, language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Save Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    enabled = title.isNotBlank() || content.isNotBlank() || images.isNotEmpty(),
                    onClick = { onSave(buildResultItem()) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(strings.save)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
