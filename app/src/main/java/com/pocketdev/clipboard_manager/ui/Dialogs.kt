package com.pocketdev.clipboard_manager.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pocketdev.clipboard_manager.R
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.NoteImage
import com.pocketdev.clipboard_manager.ui.i18n.LocalAppStrings
import com.pocketdev.clipboard_manager.util.ImageHelper
import com.pocketdev.clipboard_manager.util.PdfExportHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinEntryDialog(
    title: String,
    isSetupMode: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (pin: String, confirmPin: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text(if (isSetupMode) strings.newPinLabel else strings.pinLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isSetupMode) {
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { confirmPin = it },
                        label = { Text(strings.confirmPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(pin, confirmPin) }) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagePinDialog(
    hasPin: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSetOrChangePin: (oldPin: String, newPin: String, confirmPin: String) -> Unit,
    onRemovePin: (currentPin: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var removeMode by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (hasPin) strings.changePinTitle else strings.setPinTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hasPin) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { oldPin = it },
                        label = { Text(strings.enterPinTitle) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!removeMode) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it },
                        label = { Text(strings.newPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { confirmPin = it },
                        label = { Text(strings.confirmPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (hasPin) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { removeMode = !removeMode }
                    ) {
                        Checkbox(checked = removeMode, onCheckedChange = { removeMode = it })
                        Text(strings.removePinTitle, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (removeMode) onRemovePin(oldPin)
                    else onSetOrChangePin(oldPin, newPin, confirmPin)
                }
            ) {
                Text(if (removeMode) strings.removePinTitle else strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

private enum class MergeSepOption { NEW_LINE, DOUBLE_LINE, SPACE, COMMA, DASH, CUSTOM }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MergeClipsDialog(
    selectedItems: List<ClipItem>,
    onDismiss: () -> Unit,
    onMerge: (title: String, separator: String, deleteOriginals: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var sepOption by remember { mutableStateOf(MergeSepOption.NEW_LINE) }
    var customSep by remember { mutableStateOf(" | ") }
    var title by remember { mutableStateOf("") }
    var deleteOriginals by remember { mutableStateOf(false) }

    val separator = when (sepOption) {
        MergeSepOption.NEW_LINE -> "\n"
        MergeSepOption.DOUBLE_LINE -> "\n\n"
        MergeSepOption.SPACE -> " "
        MergeSepOption.COMMA -> ", "
        MergeSepOption.DASH -> "\n---\n"
        MergeSepOption.CUSTOM -> customSep
    }

    val preview = remember(selectedItems, separator) {
        selectedItems.mapNotNull { it.content.takeIf { c -> c.isNotBlank() } }.joinToString(separator)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.mergeClips} (${selectedItems.size})") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.titleHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = strings.mergeSeparator,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                val options = listOf(
                    MergeSepOption.NEW_LINE to strings.sepNewLine,
                    MergeSepOption.DOUBLE_LINE to strings.sepDoubleLine,
                    MergeSepOption.SPACE to strings.sepSpace,
                    MergeSepOption.COMMA to strings.sepComma,
                    MergeSepOption.DASH to strings.sepDash,
                    MergeSepOption.CUSTOM to strings.sepCustom
                )
                options.forEach { (opt, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { sepOption = opt }
                    ) {
                        RadioButton(selected = sepOption == opt, onClick = { sepOption = opt })
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (sepOption == MergeSepOption.CUSTOM) {
                    OutlinedTextField(
                        value = customSep,
                        onValueChange = { customSep = it },
                        label = { Text(strings.customSeparatorHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { deleteOriginals = !deleteOriginals }
                ) {
                    Checkbox(checked = deleteOriginals, onCheckedChange = { deleteOriginals = it })
                    Text(strings.deleteOriginalsAfter, style = MaterialTheme.typography.bodySmall)
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = preview.take(500),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onMerge(title, separator, deleteOriginals) }) {
                Text(strings.mergeSelected)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

private enum class SplitMode { LINES, PARAGRAPHS, SENTENCES, CUSTOM }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitClipDialog(
    item: ClipItem,
    onDismiss: () -> Unit,
    onSplit: (parts: List<String>, deleteOriginal: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var mode by remember { mutableStateOf(SplitMode.LINES) }
    var customDelim by remember { mutableStateOf(",") }
    var deleteOriginal by remember { mutableStateOf(false) }

    val parts = remember(item.content, mode, customDelim) {
        val raw = when (mode) {
            SplitMode.LINES -> item.content.split(Regex("\\r?\\n"))
            SplitMode.PARAGRAPHS -> item.content.split(Regex("\\r?\\n\\s*\\r?\\n"))
            SplitMode.SENTENCES -> item.content.split(Regex("(?<=[.!?।۔])\\s+"))
            SplitMode.CUSTOM -> if (customDelim.isEmpty()) listOf(item.content) else item.content.split(customDelim)
        }
        raw.map { it.trim() }.filter { it.isNotBlank() }
    }

    val excludedIndices = remember(parts) { mutableStateListOf<Int>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.splitClip) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    SplitMode.LINES to strings.splitByLines,
                    SplitMode.PARAGRAPHS to strings.splitByParagraphs,
                    SplitMode.SENTENCES to strings.splitBySentences,
                    SplitMode.CUSTOM to strings.splitByCustom
                )
                modes.forEach { (m, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mode = m }
                    ) {
                        RadioButton(selected = mode == m, onClick = { mode = m })
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (mode == SplitMode.CUSTOM) {
                    OutlinedTextField(
                        value = customDelim,
                        onValueChange = { customDelim = it },
                        label = { Text(strings.customSeparatorHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { deleteOriginal = !deleteOriginal }
                ) {
                    Checkbox(checked = deleteOriginal, onCheckedChange = { deleteOriginal = it })
                    Text(strings.deleteOriginalsAfter, style = MaterialTheme.typography.bodySmall)
                }

                Text(
                    text = "${strings.splitPreview} (${parts.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )

                if (parts.size <= 1) {
                    Text(
                        text = strings.nothingToSplit,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    parts.forEachIndexed { idx, part ->
                        val checked = !excludedIndices.contains(idx)
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) excludedIndices.add(idx) else excludedIndices.remove(idx)
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        if (!isChecked) excludedIndices.add(idx) else excludedIndices.remove(idx)
                                    }
                                )
                                Text(
                                    text = part,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val selectedParts = parts.filterIndexed { idx, _ -> !excludedIndices.contains(idx) }
            Button(
                enabled = selectedParts.size >= 2,
                onClick = { onSplit(selectedParts, deleteOriginal) }
            ) {
                Text("${strings.splitClip} (${selectedParts.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun ImagePreviewDialog(
    image: NoteImage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bitmap = remember(image.fileName) {
        ImageHelper.loadBitmap(context, image.fileName, 1400)?.asImageBitmap()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = null)
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = image.description,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 420.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
                if (image.description.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = image.description,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RestoreModeDialog(
    onDismiss: () -> Unit,
    onConfirm: (replaceAll: Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.restoreModeTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onConfirm(false) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.restoreMerge)
                }
                Button(
                    onClick = { onConfirm(true) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.restoreReplace)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

/**
 * Lets the user choose what to embed in the exported PDF, then either save it
 * through the system file picker or share it directly.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfExportOptionsDialog(
    itemCount: Int,
    onDismiss: () -> Unit,
    onSave: (PdfExportHelper.PdfOptions) -> Unit,
    onShare: (PdfExportHelper.PdfOptions) -> Unit
) {
    val strings = LocalAppStrings.current
    var includeContent by remember { mutableStateOf(true) }
    var includeImages by remember { mutableStateOf(true) }
    var includeLinks by remember { mutableStateOf(true) }
    var includeTimestamps by remember { mutableStateOf(true) }

    val options = PdfExportHelper.PdfOptions(
        includeContent = includeContent,
        includeImages = includeImages,
        includeImageCaptions = includeImages,
        includeLinks = includeLinks,
        includeTimestamps = includeTimestamps
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.pdfExportTitle) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_pdf),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = String.format(strings.pdfExportSummary, itemCount),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                PdfToggleRow(strings.pdfIncludeContent, includeContent) { includeContent = it }
                PdfToggleRow(strings.pdfIncludeImages, includeImages) { includeImages = it }
                PdfToggleRow(strings.pdfIncludeLinks, includeLinks) { includeLinks = it }
                PdfToggleRow(strings.pdfIncludeTimestamps, includeTimestamps) { includeTimestamps = it }

                Spacer(Modifier.height(6.dp))

                OutlinedButton(
                    onClick = { onShare(options) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pdf),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(strings.pdfShare)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(options) }) {
                Text(strings.pdfSave)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun PdfToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onConfirm) { Text(confirmText) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
