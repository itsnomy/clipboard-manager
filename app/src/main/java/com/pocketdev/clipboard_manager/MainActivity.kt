package com.pocketdev.clipboard_manager

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.pocketdev.clipboard_manager.data.AppPreferences
import com.pocketdev.clipboard_manager.data.ClipboardDatabase
import com.pocketdev.clipboard_manager.model.AppLanguage
import com.pocketdev.clipboard_manager.model.AppSection
import com.pocketdev.clipboard_manager.model.AppTheme
import com.pocketdev.clipboard_manager.model.BuiltInFont
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.ItemType
import com.pocketdev.clipboard_manager.model.NoteImage
import com.pocketdev.clipboard_manager.model.SortOrder
import com.pocketdev.clipboard_manager.model.ThemeMode
import com.pocketdev.clipboard_manager.ui.ConfirmActionDialog
import com.pocketdev.clipboard_manager.ui.EditorScreen
import com.pocketdev.clipboard_manager.ui.HomeScaffoldScreen
import com.pocketdev.clipboard_manager.ui.LanguageOnboardingScreen
import com.pocketdev.clipboard_manager.ui.ManagePinDialog
import com.pocketdev.clipboard_manager.ui.MergeClipsDialog
import com.pocketdev.clipboard_manager.ui.PdfExportOptionsDialog
import com.pocketdev.clipboard_manager.ui.PinEntryDialog
import com.pocketdev.clipboard_manager.ui.RestoreModeDialog
import com.pocketdev.clipboard_manager.ui.SplitClipDialog
import com.pocketdev.clipboard_manager.ui.i18n.AppStrings
import com.pocketdev.clipboard_manager.ui.i18n.LocalAppStrings
import com.pocketdev.clipboard_manager.ui.i18n.stringsFor
import com.pocketdev.clipboard_manager.ui.theme.ClipboardManagerTheme
import com.pocketdev.clipboard_manager.util.BackupHelper
import com.pocketdev.clipboard_manager.util.ClipboardHelper
import com.pocketdev.clipboard_manager.util.FontHelper
import com.pocketdev.clipboard_manager.util.ImageHelper
import com.pocketdev.clipboard_manager.util.PdfExportHelper
import com.pocketdev.clipboard_manager.util.SecurityHelper
import com.pocketdev.clipboard_manager.util.UrlDetector
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private sealed class PinPromptState {
    data class SetupPin(val onSuccess: () -> Unit) : PinPromptState()
    data class VerifyPin(val onSuccess: () -> Unit) : PinPromptState()
}

private data class EditorTarget(
    val item: ClipItem?,
    val defaultType: ItemType
)

/** Localized labels used inside generated PDF documents. */
private fun pdfLabels(strings: AppStrings): PdfExportHelper.PdfLabels =
    PdfExportHelper.PdfLabels(
        documentTitle = strings.appName,
        clipLabel = strings.typeClip,
        noteLabel = strings.typeNote,
        savedAtLabel = strings.savedAt,
        linksLabel = strings.detectedLinksTitle
    )

class MainActivity : ComponentActivity() {

    private lateinit var prefs: AppPreferences
    private lateinit var db: ClipboardDatabase

    private var itemsState by mutableStateOf<List<ClipItem>>(emptyList())
    private var settingsState by mutableStateOf<com.pocketdev.clipboard_manager.model.AppSettings?>(null)
    private var pendingIncomingEditor by mutableStateOf<EditorTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = AppPreferences(this)
        db = ClipboardDatabase(this)

        reloadItems()
        settingsState = prefs.loadSettings()
        handleIncomingIntent(intent)

        setContent {
            val settings = settingsState ?: prefs.loadSettings()
            val strings = stringsFor(settings.language)
            val layoutDir = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val fontFamily = remember(settings.fontOption, settings.customFontFileName) {
                FontHelper.resolveFontFamily(this, settings.fontOption, settings.customFontFileName)
            }

            var customFonts by remember { mutableStateOf(FontHelper.listCustomFonts(this)) }
            var currentSection by remember { mutableStateOf(AppSection.ALL) }
            var searchQuery by remember { mutableStateOf("") }
            val unlockedIds = remember { mutableStateListOf<String>() }

            var editorTarget by remember { mutableStateOf<EditorTarget?>(null) }
            if (pendingIncomingEditor != null) {
                editorTarget = pendingIncomingEditor
                pendingIncomingEditor = null
            }

            var selectionMode by remember { mutableStateOf(false) }
            val selectedIds = remember { mutableStateListOf<String>() }

            var pinPrompt by remember { mutableStateOf<PinPromptState?>(null) }
            var pinError by remember { mutableStateOf<String?>(null) }
            var showManagePinDialog by remember { mutableStateOf(false) }
            var managePinError by remember { mutableStateOf<String?>(null) }

            var showMergeDialog by remember { mutableStateOf(false) }
            var showDeleteSelectedDialog by remember { mutableStateOf(false) }
            var splitTarget by remember { mutableStateOf<ClipItem?>(null) }
            var showEmptyBinDialog by remember { mutableStateOf(false) }
            var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }

            // PDF export state
            var pdfTargets by remember { mutableStateOf<List<ClipItem>?>(null) }
            var pendingPdfItems by remember { mutableStateOf<List<ClipItem>?>(null) }
            var pendingPdfOptions by remember { mutableStateOf<PdfExportHelper.PdfOptions?>(null) }

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            fun showMsg(msg: String) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(msg)
                }
            }

            fun refreshSettings() {
                settingsState = prefs.loadSettings()
            }

            fun saveItemAndRefresh(item: ClipItem) {
                val withUrls = item.copy(
                    detectedUrls = UrlDetector.extractUrls(item.title, item.content)
                )
                db.upsertItem(withUrls)
                reloadItems()
            }

            fun runWithUnlock(item: ClipItem, action: () -> Unit) {
                if (!item.isLocked || unlockedIds.contains(item.id)) {
                    action()
                } else if (!settings.hasPinConfigured) {
                    unlockedIds.add(item.id)
                    action()
                } else {
                    pinError = null
                    pinPrompt = PinPromptState.VerifyPin {
                        if (!unlockedIds.contains(item.id)) unlockedIds.add(item.id)
                        action()
                    }
                }
            }

            // System file picker used when saving an exported PDF
            val pdfSaveLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument(PdfExportHelper.MIME_TYPE)
            ) { uri ->
                val items = pendingPdfItems
                val options = pendingPdfOptions
                pendingPdfItems = null
                pendingPdfOptions = null
                if (uri == null || items == null || options == null) return@rememberLauncherForActivityResult
                val ok = PdfExportHelper.exportToUri(
                    context = this,
                    uri = uri,
                    items = items,
                    options = options,
                    labels = pdfLabels(strings),
                    language = settings.language
                )
                showMsg(
                    if (ok) String.format(strings.pdfSuccess, items.size) else strings.pdfFailed
                )
            }

            fun startPdfSave(items: List<ClipItem>, options: PdfExportHelper.PdfOptions) {
                pendingPdfItems = items
                pendingPdfOptions = options
                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                pdfSaveLauncher.launch("clipboard_export_$stamp.pdf")
            }

            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalLayoutDirection provides layoutDir
            ) {
                ClipboardManagerTheme(
                    appTheme = settings.theme,
                    themeMode = settings.themeMode,
                    fontFamily = fontFamily
                ) {
                    // Dialogs
                    pinPrompt?.let { prompt ->
                        when (prompt) {
                            is PinPromptState.SetupPin -> {
                                PinEntryDialog(
                                    title = strings.setPinTitle,
                                    isSetupMode = true,
                                    errorMessage = pinError,
                                    onDismiss = {
                                        pinPrompt = null
                                        pinError = null
                                    },
                                    onSubmit = { pin, confirm ->
                                        when {
                                            pin.length < 4 -> pinError = strings.pinTooShort
                                            pin != confirm -> pinError = strings.pinMismatch
                                            else -> {
                                                val salt = SecurityHelper.generateSalt()
                                                prefs.savePin(SecurityHelper.hashPin(pin, salt), salt)
                                                refreshSettings()
                                                pinPrompt = null
                                                pinError = null
                                                showMsg(strings.pinSaved)
                                                prompt.onSuccess()
                                            }
                                        }
                                    }
                                )
                            }

                            is PinPromptState.VerifyPin -> {
                                PinEntryDialog(
                                    title = strings.enterPinTitle,
                                    isSetupMode = false,
                                    errorMessage = pinError,
                                    onDismiss = {
                                        pinPrompt = null
                                        pinError = null
                                    },
                                    onSubmit = { pin, _ ->
                                        val ok = SecurityHelper.verifyPin(
                                            pin,
                                            prefs.getPinHash(),
                                            prefs.getPinSalt()
                                        )
                                        if (ok) {
                                            pinPrompt = null
                                            pinError = null
                                            prompt.onSuccess()
                                        } else {
                                            pinError = strings.wrongPin
                                        }
                                    }
                                )
                            }
                        }
                    }

                    if (showManagePinDialog) {
                        ManagePinDialog(
                            hasPin = settings.hasPinConfigured,
                            errorMessage = managePinError,
                            onDismiss = {
                                showManagePinDialog = false
                                managePinError = null
                            },
                            onSetOrChangePin = { oldPin, newPin, confirmPin ->
                                val oldValid = !settings.hasPinConfigured || SecurityHelper.verifyPin(
                                    oldPin,
                                    prefs.getPinHash(),
                                    prefs.getPinSalt()
                                )
                                when {
                                    !oldValid -> managePinError = strings.wrongPin
                                    newPin.length < 4 -> managePinError = strings.pinTooShort
                                    newPin != confirmPin -> managePinError = strings.pinMismatch
                                    else -> {
                                        val salt = SecurityHelper.generateSalt()
                                        prefs.savePin(SecurityHelper.hashPin(newPin, salt), salt)
                                        refreshSettings()
                                        showManagePinDialog = false
                                        managePinError = null
                                        showMsg(strings.pinSaved)
                                    }
                                }
                            },
                            onRemovePin = { currentPin ->
                                val valid = SecurityHelper.verifyPin(
                                    currentPin,
                                    prefs.getPinHash(),
                                    prefs.getPinSalt()
                                )
                                if (!valid) {
                                    managePinError = strings.wrongPin
                                } else {
                                    prefs.clearPin()
                                    refreshSettings()
                                    showManagePinDialog = false
                                    managePinError = null
                                    showMsg(strings.pinRemoved)
                                }
                            }
                        )
                    }

                    if (showMergeDialog) {
                        val selectedItems = itemsState.filter { selectedIds.contains(it.id) }
                        MergeClipsDialog(
                            selectedItems = selectedItems,
                            onDismiss = { showMergeDialog = false },
                            onMerge = { title, separator, deleteOriginals ->
                                val now = System.currentTimeMillis()
                                val mergedContent = selectedItems
                                    .mapNotNull { it.content.takeIf { c -> c.isNotBlank() } }
                                    .joinToString(separator)
                                val mergedImages = selectedItems.flatMap { it.images }
                                val merged = ClipItem(
                                    id = UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    content = mergedContent,
                                    type = ItemType.NOTE,
                                    detectedUrls = UrlDetector.extractUrls(title, mergedContent),
                                    images = mergedImages,
                                    createdAt = now,
                                    updatedAt = now
                                )
                                db.upsertItem(merged)
                                if (deleteOriginals) {
                                    selectedItems.forEach { orig ->
                                        db.upsertItem(orig.copy(isDeleted = true, deletedAt = now))
                                    }
                                }
                                reloadItems()
                                showMergeDialog = false
                                selectionMode = false
                                selectedIds.clear()
                                showMsg(strings.mergeSuccess)
                            }
                        )
                    }

                    splitTarget?.let { target ->
                        SplitClipDialog(
                            item = target,
                            onDismiss = { splitTarget = null },
                            onSplit = { parts, deleteOriginal ->
                                val now = System.currentTimeMillis()
                                parts.forEachIndexed { idx, part ->
                                    val partTitle = if (target.title.isNotBlank()) "${target.title} (${idx + 1})" else ""
                                    val newItem = ClipItem(
                                        id = UUID.randomUUID().toString(),
                                        title = partTitle,
                                        content = part,
                                        type = target.type,
                                        folder = target.folder,
                                        detectedUrls = UrlDetector.extractUrls(partTitle, part),
                                        createdAt = now + idx,
                                        updatedAt = now + idx
                                    )
                                    db.upsertItem(newItem)
                                }
                                if (deleteOriginal) {
                                    db.upsertItem(target.copy(isDeleted = true, deletedAt = now))
                                }
                                reloadItems()
                                splitTarget = null
                                showMsg(String.format(strings.splitSuccess, parts.size))
                            }
                        )
                    }

                    if (showEmptyBinDialog) {
                        ConfirmActionDialog(
                            title = strings.emptyRecycleBin,
                            message = strings.emptyRecycleBinConfirm,
                            confirmText = strings.deleteForever,
                            onDismiss = { showEmptyBinDialog = false },
                            onConfirm = {
                                val trashItems = itemsState.filter { it.isDeleted }
                                trashItems.forEach { trash ->
                                    trash.images.forEach { ImageHelper.deleteImageFile(this, it.fileName) }
                                }
                                db.emptyRecycleBin()
                                reloadItems()
                                showEmptyBinDialog = false
                                showMsg(strings.binEmptied)
                            }
                        )
                    }

                    if (showDeleteSelectedDialog) {
                        val selectedItems = itemsState.filter { selectedIds.contains(it.id) }
                        val inRecycleBin = currentSection == AppSection.RECYCLE_BIN
                        ConfirmActionDialog(
                            title = if (inRecycleBin) strings.deleteForever else strings.delete,
                            message = String.format(
                                if (inRecycleBin) strings.deleteSelectedPermanentConfirm else strings.deleteSelectedConfirm,
                                selectedItems.size
                            ),
                            confirmText = if (inRecycleBin) strings.deleteForever else strings.delete,
                            onDismiss = { showDeleteSelectedDialog = false },
                            onConfirm = {
                                val count = selectedItems.size
                                if (inRecycleBin) {
                                    selectedItems.forEach { item ->
                                        item.images.forEach { ImageHelper.deleteImageFile(this, it.fileName) }
                                        db.deletePermanently(item.id)
                                    }
                                    reloadItems()
                                    showDeleteSelectedDialog = false
                                    selectionMode = false
                                    selectedIds.clear()
                                    showMsg(String.format(strings.deletedMultiplePermanently, count))
                                } else {
                                    val now = System.currentTimeMillis()
                                    db.upsertAll(
                                        selectedItems.map { it.copy(isDeleted = true, deletedAt = now) }
                                    )
                                    reloadItems()
                                    showDeleteSelectedDialog = false
                                    selectionMode = false
                                    selectedIds.clear()
                                    showMsg(String.format(strings.movedMultipleToBin, count))
                                }
                            }
                        )
                    }

                    pendingRestoreUri?.let { uri ->
                        RestoreModeDialog(
                            onDismiss = { pendingRestoreUri = null },
                            onConfirm = { replaceAll ->
                                val res = BackupHelper.restoreBackupFromUri(
                                    context = this,
                                    uri = uri,
                                    db = db,
                                    prefs = prefs,
                                    replaceExisting = replaceAll
                                )
                                pendingRestoreUri = null
                                if (res != null) {
                                    reloadItems()
                                    refreshSettings()
                                    customFonts = FontHelper.listCustomFonts(this)
                                    showMsg(String.format(strings.restoreSuccess, res.restoredItemsCount))
                                } else {
                                    showMsg(strings.restoreFailed)
                                }
                            }
                        )
                    }

                    pdfTargets?.let { targets ->
                        PdfExportOptionsDialog(
                            itemCount = targets.size,
                            onDismiss = { pdfTargets = null },
                            onSave = { options ->
                                pdfTargets = null
                                startPdfSave(targets, options)
                            },
                            onShare = { options ->
                                pdfTargets = null
                                val file = PdfExportHelper.createShareFile(
                                    context = this,
                                    items = targets,
                                    options = options,
                                    labels = pdfLabels(strings),
                                    language = settings.language
                                )
                                if (file != null) {
                                    ClipboardHelper.shareFile(this, file, PdfExportHelper.MIME_TYPE)
                                } else {
                                    showMsg(strings.pdfFailed)
                                }
                            }
                        )
                    }

                    // Screen Routing
                    if (!settings.hasSelectedLanguage) {
                        LanguageOnboardingScreen(
                            selectedLanguage = settings.language,
                            onSelectLanguage = { lang ->
                                prefs.setLanguage(lang, markSelected = false)
                                refreshSettings()
                            },
                            onContinue = {
                                prefs.setLanguage(settings.language, markSelected = true)
                                refreshSettings()
                            }
                        )
                    } else if (editorTarget != null) {
                        val activeTarget = editorTarget!!
                        EditorScreen(
                            initialItem = activeTarget.item,
                            defaultType = activeTarget.defaultType,
                            clipFontSizeSp = settings.clipFontSizeSp,
                            language = settings.language,
                            hasPinConfigured = settings.hasPinConfigured,
                            onRequirePinSetup = { onReady ->
                                pinError = null
                                pinPrompt = PinPromptState.SetupPin(onReady)
                            },
                            onSave = { saved ->
                                saveItemAndRefresh(saved)
                                editorTarget = null
                            },
                            onCancel = { editorTarget = null },
                            onShowMessage = { showMsg(it) }
                        )
                    } else {
                        HomeScaffoldScreen(
                            allItems = itemsState,
                            currentSection = currentSection,
                            searchQuery = searchQuery,
                            settings = settings,
                            customFonts = customFonts,
                            unlockedItemIds = unlockedIds.toSet(),
                            selectionMode = selectionMode,
                            selectedIds = selectedIds.toSet(),
                            snackbarHostState = snackbarHostState,
                            onSelectSection = { currentSection = it },
                            onSearchQueryChange = { searchQuery = it },
                            onSortOrderChange = { order ->
                                prefs.setSortOrder(order)
                                refreshSettings()
                            },
                            onCaptureClipboard = {
                                val text = ClipboardHelper.readSystemClipboardText(this)
                                if (text.isNullOrBlank()) {
                                    showMsg(strings.clipboardEmpty)
                                } else {
                                    saveClipboardText(text, forceSave = true)
                                    showMsg(strings.clipboardCaptured)
                                }
                            },
                            onCreateNewNote = {
                                editorTarget = EditorTarget(
                                    item = null,
                                    defaultType = ItemType.NOTE
                                )
                            },
                            onCreateNewClip = {
                                editorTarget = EditorTarget(
                                    item = null,
                                    defaultType = ItemType.CLIP
                                )
                            },
                            onOpenEditor = { item ->
                                runWithUnlock(item) {
                                    editorTarget = EditorTarget(
                                        item = item,
                                        defaultType = item.type
                                    )
                                }
                            },
                            onCopyItem = { item ->
                                runWithUnlock(item) {
                                    val text = if (item.content.isNotBlank()) item.content else item.title
                                    if (text.isNotBlank()) {
                                        ClipboardHelper.copyToSystemClipboard(this, text)
                                        prefs.setLastCapturedClipboardHash(SecurityHelper.sha256(text))
                                        showMsg(strings.copiedToClipboard)
                                    }
                                }
                            },
                            onShareItem = { item ->
                                runWithUnlock(item) {
                                    ClipboardHelper.shareItem(this, item)
                                }
                            },
                            onToggleLock = { item ->
                                if (item.isLocked) {
                                    runWithUnlock(item) {
                                        saveItemAndRefresh(item.copy(isLocked = false, updatedAt = System.currentTimeMillis()))
                                        unlockedIds.remove(item.id)
                                    }
                                } else {
                                    if (!settings.hasPinConfigured) {
                                        pinError = null
                                        pinPrompt = PinPromptState.SetupPin {
                                            saveItemAndRefresh(item.copy(isLocked = true, updatedAt = System.currentTimeMillis()))
                                        }
                                    } else {
                                        saveItemAndRefresh(item.copy(isLocked = true, updatedAt = System.currentTimeMillis()))
                                        unlockedIds.remove(item.id)
                                    }
                                }
                            },
                            onToggleHide = { item ->
                                runWithUnlock(item) {
                                    saveItemAndRefresh(item.copy(isHidden = !item.isHidden, updatedAt = System.currentTimeMillis()))
                                }
                            },
                            onTogglePin = { item ->
                                saveItemAndRefresh(item.copy(isPinned = !item.isPinned, updatedAt = System.currentTimeMillis()))
                            },
                            onDeleteItem = { item ->
                                runWithUnlock(item) {
                                    val now = System.currentTimeMillis()
                                    saveItemAndRefresh(item.copy(isDeleted = true, deletedAt = now))
                                    showMsg(strings.movedToBin)
                                }
                            },
                            onRestoreItem = { item ->
                                saveItemAndRefresh(item.copy(isDeleted = false, deletedAt = null))
                                showMsg(strings.restoredItem)
                            },
                            onDeleteForever = { item ->
                                item.images.forEach { ImageHelper.deleteImageFile(this, it.fileName) }
                                db.deletePermanently(item.id)
                                reloadItems()
                                showMsg(strings.deletedPermanently)
                            },
                            onEmptyRecycleBin = { showEmptyBinDialog = true },
                            onRequestUnlock = { item ->
                                runWithUnlock(item) { /* unlocked into unlockedIds */ }
                            },
                            onEnterSelectionMode = { initialId ->
                                selectionMode = true
                                selectedIds.clear()
                                if (initialId != null) selectedIds.add(initialId)
                            },
                            onToggleSelection = { id ->
                                if (selectedIds.contains(id)) selectedIds.remove(id)
                                else selectedIds.add(id)
                            },
                            onExitSelectionMode = {
                                selectionMode = false
                                selectedIds.clear()
                            },
                            onOpenMergeDialog = {
                                val selected = itemsState.filter { selectedIds.contains(it.id) }
                                val hasLocked = selected.any { it.isLocked && !unlockedIds.contains(it.id) }
                                when {
                                    selected.size < 2 -> showMsg(strings.needTwoToMerge)
                                    hasLocked -> showMsg(strings.lockedItemsNeedUnlock)
                                    else -> showMergeDialog = true
                                }
                            },
                            onDeleteSelected = {
                                val selected = itemsState.filter { selectedIds.contains(it.id) }
                                if (selected.isEmpty()) {
                                    showMsg(strings.selectAtLeastOne)
                                } else {
                                    val lockedToUnlock = selected.filter {
                                        it.isLocked && !unlockedIds.contains(it.id)
                                    }
                                    if (lockedToUnlock.isNotEmpty() && settings.hasPinConfigured) {
                                        pinError = null
                                        pinPrompt = PinPromptState.VerifyPin {
                                            lockedToUnlock.forEach { item ->
                                                if (!unlockedIds.contains(item.id)) unlockedIds.add(item.id)
                                            }
                                            showDeleteSelectedDialog = true
                                        }
                                    } else {
                                        showDeleteSelectedDialog = true
                                    }
                                }
                            },
                            onRestoreSelected = {
                                val selected = itemsState.filter { selectedIds.contains(it.id) }
                                if (selected.isEmpty()) {
                                    showMsg(strings.selectAtLeastOne)
                                } else {
                                    db.upsertAll(
                                        selected.map { it.copy(isDeleted = false, deletedAt = null) }
                                    )
                                    reloadItems()
                                    selectionMode = false
                                    selectedIds.clear()
                                    showMsg(String.format(strings.restoredMultipleItems, selected.size))
                                }
                            },
                            onOpenSplitDialog = { item ->
                                runWithUnlock(item) {
                                    splitTarget = item
                                }
                            },
                            onExportPdfSelected = {
                                val selected = itemsState.filter {
                                    selectedIds.contains(it.id) && !it.isDeleted
                                }
                                val hasLocked = selected.any {
                                    it.isLocked && !unlockedIds.contains(it.id)
                                }
                                when {
                                    selected.isEmpty() -> showMsg(strings.pdfNothingToExport)
                                    hasLocked -> showMsg(strings.pdfLockedNeedUnlock)
                                    else -> pdfTargets = selected
                                }
                            },
                            onExportPdfItem = { item ->
                                runWithUnlock(item) {
                                    if (!item.isDeleted) pdfTargets = listOf(item)
                                }
                            },
                            onLanguageChange = { lang ->
                                prefs.setLanguage(lang, markSelected = true)
                                refreshSettings()
                            },
                            onThemeChange = { theme ->
                                prefs.setTheme(theme)
                                refreshSettings()
                            },
                            onThemeModeChange = { mode ->
                                prefs.setThemeMode(mode)
                                refreshSettings()
                            },
                            onClipFontSizeChange = { size ->
                                prefs.setClipFontSize(size)
                                refreshSettings()
                            },
                            onFontChange = { option, fileName ->
                                prefs.setFont(option, fileName)
                                refreshSettings()
                            },
                            onImportCustomFont = { uri ->
                                val imported = FontHelper.importFont(this, uri)
                                if (imported != null) {
                                    customFonts = FontHelper.listCustomFonts(this)
                                    prefs.setFont(BuiltInFont.CUSTOM, imported.fileName)
                                    refreshSettings()
                                    showMsg(strings.fontImported)
                                } else {
                                    showMsg(strings.fontImportFailed)
                                }
                            },
                            onDeleteCustomFont = { fileName ->
                                FontHelper.deleteCustomFont(this, fileName)
                                customFonts = FontHelper.listCustomFonts(this)
                                if (settings.customFontFileName == fileName) {
                                    prefs.setFont(BuiltInFont.SYSTEM, null)
                                    refreshSettings()
                                }
                            },
                            onAutoCaptureChange = { enabled ->
                                prefs.setAutoCapture(enabled)
                                refreshSettings()
                            },
                            onOpenPinManager = {
                                managePinError = null
                                showManagePinDialog = true
                            },
                            onExportBackup = { uri ->
                                val ok = BackupHelper.exportBackupToUri(
                                    context = this,
                                    uri = uri,
                                    items = itemsState.toList(),
                                    prefs = prefs
                                )
                                showMsg(if (ok) strings.backupSuccess else strings.backupFailed)
                            },
                            onRestoreBackupRequest = { uri ->
                                pendingRestoreUri = uri
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && ::prefs.isInitialized) {
            val s = prefs.loadSettings()
            if (s.autoCaptureClipboard && s.hasSelectedLanguage) {
                val clipText = ClipboardHelper.readSystemClipboardText(this)
                if (!clipText.isNullOrBlank()) {
                    saveClipboardText(clipText, forceSave = false)
                }
            }
        }
    }

    private fun reloadItems() {
        itemsState = db.getAllItems()
    }

    private fun saveClipboardText(text: String, forceSave: Boolean) {
        val hash = SecurityHelper.sha256(text)
        if (!forceSave && hash == prefs.getLastCapturedClipboardHash()) return
        if (!forceSave && itemsState.any { !it.isDeleted && it.content == text }) {
            prefs.setLastCapturedClipboardHash(hash)
            return
        }
        val now = System.currentTimeMillis()
        val item = ClipItem(
            id = UUID.randomUUID().toString(),
            title = "",
            content = text,
            type = ItemType.CLIP,
            detectedUrls = UrlDetector.extractUrls(text),
            createdAt = now,
            updatedAt = now
        )
        db.upsertItem(item)
        prefs.setLastCapturedClipboardHash(hash)
        reloadItems()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
        val sharedStream = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        val attachedImages = mutableListOf<NoteImage>()
        if (sharedStream != null) {
            ImageHelper.importImage(this, sharedStream)?.let { attachedImages.add(it) }
        }
        if (sharedText.isNotBlank() || attachedImages.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val item = ClipItem(
                id = UUID.randomUUID().toString(),
                title = intent.getStringExtra(Intent.EXTRA_SUBJECT) ?: "",
                content = sharedText,
                type = if (attachedImages.isNotEmpty()) ItemType.NOTE else ItemType.CLIP,
                detectedUrls = UrlDetector.extractUrls(sharedText),
                images = attachedImages,
                createdAt = now,
                updatedAt = now
            )
            pendingIncomingEditor = EditorTarget(item = item, defaultType = item.type)
        }
    }
}
