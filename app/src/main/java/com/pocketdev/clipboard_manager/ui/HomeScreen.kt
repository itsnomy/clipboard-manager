package com.pocketdev.clipboard_manager.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.pocketdev.clipboard_manager.model.AppSection
import com.pocketdev.clipboard_manager.model.AppSettings
import com.pocketdev.clipboard_manager.model.AppTheme
import com.pocketdev.clipboard_manager.model.BuiltInFont
import com.pocketdev.clipboard_manager.model.ClipItem
import com.pocketdev.clipboard_manager.model.CustomFontInfo
import com.pocketdev.clipboard_manager.model.ItemType
import com.pocketdev.clipboard_manager.model.NoteImage
import com.pocketdev.clipboard_manager.model.SortOrder
import com.pocketdev.clipboard_manager.model.ThemeMode
import com.pocketdev.clipboard_manager.ui.i18n.LocalAppStrings
import com.pocketdev.clipboard_manager.util.DateTimeHelper
import com.pocketdev.clipboard_manager.util.ImageHelper
import com.pocketdev.clipboard_manager.util.UrlDetector
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScaffoldScreen(
    allItems: List<ClipItem>,
    currentSection: AppSection,
    searchQuery: String,
    settings: AppSettings,
    customFonts: List<CustomFontInfo>,
    unlockedItemIds: Set<String>,
    selectionMode: Boolean,
    selectedIds: Set<String>,
    snackbarHostState: SnackbarHostState,
    onSelectSection: (AppSection) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onCaptureClipboard: () -> Unit,
    onCreateNewNote: () -> Unit,
    onCreateNewClip: () -> Unit,
    onOpenEditor: (ClipItem) -> Unit,
    onCopyItem: (ClipItem) -> Unit,
    onShareItem: (ClipItem) -> Unit,
    onToggleLock: (ClipItem) -> Unit,
    onToggleHide: (ClipItem) -> Unit,
    onTogglePin: (ClipItem) -> Unit,
    onDeleteItem: (ClipItem) -> Unit,
    onRestoreItem: (ClipItem) -> Unit,
    onDeleteForever: (ClipItem) -> Unit,
    onEmptyRecycleBin: () -> Unit,
    onRequestUnlock: (ClipItem) -> Unit,
    onEnterSelectionMode: (String?) -> Unit,
    onToggleSelection: (String) -> Unit,
    onExitSelectionMode: () -> Unit,
    onOpenMergeDialog: () -> Unit,
    onDeleteSelected: () -> Unit,
    onRestoreSelected: () -> Unit,
    onOpenSplitDialog: (ClipItem) -> Unit,
    onExportPdfSelected: () -> Unit,
    onExportPdfItem: (ClipItem) -> Unit,
    // Settings callbacks
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (AppTheme) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onClipFontSizeChange: (Float) -> Unit,
    onFontChange: (BuiltInFont, String?) -> Unit,
    onImportCustomFont: (android.net.Uri) -> Unit,
    onDeleteCustomFont: (String) -> Unit,
    onAutoCaptureChange: (Boolean) -> Unit,
    onOpenPinManager: () -> Unit,
    onExportBackup: (android.net.Uri) -> Unit,
    onRestoreBackupRequest: (android.net.Uri) -> Unit
) {
    val strings = LocalAppStrings.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showSortMenu by remember { mutableStateOf(false) }
    var previewImage by remember { mutableStateOf<NoteImage?>(null) }

    val activeItems = remember(allItems) {
        allItems.filter { !it.isDeleted && !it.isHidden }
    }
    val clipsCount = remember(activeItems) { activeItems.count { it.type == ItemType.CLIP } }
    val notesCount = remember(activeItems) { activeItems.count { it.type == ItemType.NOTE } }
    val linksCount = remember(activeItems) { activeItems.count { it.hasLinks } }
    val hiddenCount = remember(allItems) { allItems.count { !it.isDeleted && it.isHidden } }
    val trashCount = remember(allItems) { allItems.count { it.isDeleted } }

    val displayedItems = remember(allItems, currentSection, searchQuery, settings.sortOrder, unlockedItemIds) {
        val base = when (currentSection) {
            AppSection.ALL -> allItems.filter { !it.isDeleted && !it.isHidden }
            AppSection.CLIPS -> allItems.filter { !it.isDeleted && !it.isHidden && it.type == ItemType.CLIP }
            AppSection.NOTES -> allItems.filter { !it.isDeleted && !it.isHidden && it.type == ItemType.NOTE }
            AppSection.LINKS -> allItems.filter { !it.isDeleted && !it.isHidden && it.hasLinks }
            AppSection.HIDDEN -> allItems.filter { !it.isDeleted && it.isHidden }
            AppSection.RECYCLE_BIN -> allItems.filter { it.isDeleted }
            AppSection.SETTINGS -> emptyList()
        }

        val q = searchQuery.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            base
        } else {
            base.filter { item ->
                val isUnlocked = !item.isLocked || unlockedItemIds.contains(item.id)
                val matchTitle = item.title.lowercase().contains(q)
                val matchFolder = item.folder.lowercase().contains(q)
                val matchBody = isUnlocked && (
                    item.content.lowercase().contains(q) ||
                        item.detectedUrls.any { it.lowercase().contains(q) } ||
                        item.images.any { it.description.lowercase().contains(q) }
                    )
                matchTitle || matchFolder || matchBody
            }
        }

        when (settings.sortOrder) {
            SortOrder.NEWEST_FIRST -> filtered.sortedWith(
                compareByDescending<ClipItem> { it.isPinned }.thenByDescending { it.updatedAt }
            )
            SortOrder.OLDEST_FIRST -> filtered.sortedWith(
                compareByDescending<ClipItem> { it.isPinned }.thenBy { it.createdAt }
            )
            SortOrder.TITLE_ASC -> filtered.sortedWith(
                compareByDescending<ClipItem> { it.isPinned }
                    .thenBy { (it.title.ifBlank { it.content }).lowercase() }
            )
        }
    }

    val sectionTitle = when (currentSection) {
        AppSection.ALL -> strings.sectionAll
        AppSection.CLIPS -> strings.sectionClips
        AppSection.NOTES -> strings.sectionNotes
        AppSection.LINKS -> strings.sectionLinks
        AppSection.HIDDEN -> strings.sectionHidden
        AppSection.RECYCLE_BIN -> strings.sectionRecycleBin
        AppSection.SETTINGS -> strings.sectionSettings
    }

    previewImage?.let { img ->
        ImagePreviewDialog(image = img, onDismiss = { previewImage = null })
    }

    // Back press / back gesture closes the drawer first instead of exiting the app
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Drawer categories grouped with dividers for better visual separation
                val drawerGroups = listOf(
                    listOf(
                        Triple(AppSection.ALL, strings.sectionAll, activeItems.size),
                        Triple(AppSection.CLIPS, strings.sectionClips, clipsCount),
                        Triple(AppSection.NOTES, strings.sectionNotes, notesCount),
                        Triple(AppSection.LINKS, strings.sectionLinks, linksCount)
                    ),
                    listOf(
                        Triple(AppSection.HIDDEN, strings.sectionHidden, hiddenCount)
                    ),
                    listOf(
                        Triple(AppSection.RECYCLE_BIN, strings.sectionRecycleBin, trashCount)
                    ),
                    listOf(
                        Triple(AppSection.SETTINGS, strings.sectionSettings, -1)
                    )
                )

                drawerGroups.forEachIndexed { groupIndex, groupItems ->
                    if (groupIndex > 0) {
                        Divider(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .fillMaxWidth(),
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                    groupItems.forEach { (sec, label, count) ->
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = currentSection == sec,
                            onClick = {
                                onExitSelectionMode()
                                onSelectSection(sec)
                                scope.launch { drawerState.close() }
                            },
                            icon = { SectionIcon(sec) },
                            badge = {
                                if (count > 0) {
                                    Badge { Text(count.toString()) }
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (selectionMode) {
                    TopAppBar(
                        title = { Text("${selectedIds.size} ${strings.selectedCount}") },
                        navigationIcon = {
                            IconButton(onClick = onExitSelectionMode) {
                                Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                            }
                        },
                        actions = {
                            if (currentSection == AppSection.RECYCLE_BIN) {
                                IconButton(onClick = onRestoreSelected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_restore),
                                        contentDescription = strings.restore
                                    )
                                }
                            } else {
                                TextButton(onClick = onOpenMergeDialog) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_merge),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.mergeSelected)
                                }
                                IconButton(onClick = onExportPdfSelected) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_pdf),
                                        contentDescription = strings.pdfExport
                                    )
                                }
                            }
                            IconButton(onClick = onDeleteSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = if (currentSection == AppSection.RECYCLE_BIN) {
                                        strings.deleteForever
                                    } else {
                                        strings.delete
                                    },
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text = sectionTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Filled.Menu, contentDescription = null)
                            }
                        },
                        actions = {
                            if (currentSection != AppSection.SETTINGS && currentSection != AppSection.RECYCLE_BIN) {
                                IconButton(onClick = { onEnterSelectionMode(null) }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_merge),
                                        contentDescription = strings.mergeClips
                                    )
                                }
                            }
                            if (currentSection == AppSection.RECYCLE_BIN && trashCount > 0) {
                                TextButton(onClick = onEmptyRecycleBin) {
                                    Text(
                                        text = strings.emptyRecycleBin,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            if (currentSection != AppSection.SETTINGS) {
                                Box {
                                    IconButton(onClick = { showSortMenu = true }) {
                                        Icon(Icons.Filled.MoreVert, contentDescription = null)
                                    }
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false }
                                    ) {
                                        val sorts = listOf(
                                            SortOrder.NEWEST_FIRST to strings.sortNewest,
                                            SortOrder.OLDEST_FIRST to strings.sortOldest,
                                            SortOrder.TITLE_ASC to strings.sortTitle
                                        )
                                        sorts.forEach { (order, label) ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                trailingIcon = {
                                                    if (settings.sortOrder == order) {
                                                        Icon(Icons.Filled.Check, contentDescription = null)
                                                    }
                                                },
                                                onClick = {
                                                    onSortOrderChange(order)
                                                    showSortMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            },
            floatingActionButton = {
                if (currentSection != AppSection.SETTINGS &&
                    currentSection != AppSection.RECYCLE_BIN &&
                    !selectionMode
                ) {
                    FloatingActionButton(
                        onClick = {
                            if (currentSection == AppSection.CLIPS) onCreateNewClip()
                            else onCreateNewNote()
                        }
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = strings.newNote)
                    }
                }
            }
        ) { padding ->
            if (currentSection == AppSection.SETTINGS) {
                Box(modifier = Modifier.padding(padding)) {
                    SettingsScreen(
                        settings = settings,
                        customFonts = customFonts,
                        onLanguageChange = onLanguageChange,
                        onThemeChange = onThemeChange,
                        onThemeModeChange = onThemeModeChange,
                        onClipFontSizeChange = onClipFontSizeChange,
                        onFontChange = onFontChange,
                        onImportCustomFont = onImportCustomFont,
                        onDeleteCustomFont = onDeleteCustomFont,
                        onAutoCaptureChange = onAutoCaptureChange,
                        onOpenPinManager = onOpenPinManager,
                        onExportBackup = onExportBackup,
                        onRestoreBackupRequest = onRestoreBackupRequest
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = strings.searchPlaceholder,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    // Quick Actions Bar (Save System Clipboard + New Note)
                    if (currentSection != AppSection.RECYCLE_BIN && currentSection != AppSection.HIDDEN) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onCaptureClipboard,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_paste),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.captureClipboard,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onCreateNewNote,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Create,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.newNote,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (displayedItems.isEmpty()) {
                        EmptySectionState(section = currentSection)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(displayedItems, key = { it.id }) { item ->
                                val isUnlocked = !item.isLocked || unlockedItemIds.contains(item.id)
                                val isSelected = selectedIds.contains(item.id)
                                ClipItemCard(
                                    item = item,
                                    isUnlocked = isUnlocked,
                                    selectionMode = selectionMode,
                                    isSelected = isSelected,
                                    inRecycleBin = currentSection == AppSection.RECYCLE_BIN,
                                    clipFontSizeSp = settings.clipFontSizeSp,
                                    language = settings.language,
                                    onCardClick = {
                                        if (selectionMode) {
                                            onToggleSelection(item.id)
                                        } else if (!isUnlocked) {
                                            onRequestUnlock(item)
                                        } else if (currentSection != AppSection.RECYCLE_BIN) {
                                            onOpenEditor(item)
                                        }
                                    },
                                    onCardLongClick = {
                                        if (!selectionMode) {
                                            onEnterSelectionMode(item.id)
                                        }
                                    },
                                    onCopy = { onCopyItem(item) },
                                    onShare = { onShareItem(item) },
                                    onEdit = { onOpenEditor(item) },
                                    onToggleLock = { onToggleLock(item) },
                                    onToggleHide = { onToggleHide(item) },
                                    onTogglePin = { onTogglePin(item) },
                                    onSplit = { onOpenSplitDialog(item) },
                                    onExportPdf = { onExportPdfItem(item) },
                                    onDelete = { onDeleteItem(item) },
                                    onRestore = { onRestoreItem(item) },
                                    onDeleteForever = { onDeleteForever(item) },
                                    onImageClick = { img -> previewImage = img }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionIcon(section: AppSection) {
    when (section) {
        AppSection.ALL -> Icon(Icons.Filled.List, contentDescription = null)
        AppSection.CLIPS -> Icon(painterResource(R.drawable.ic_paste), contentDescription = null)
        AppSection.NOTES -> Icon(Icons.Filled.Create, contentDescription = null)
        AppSection.LINKS -> Icon(painterResource(R.drawable.ic_link), contentDescription = null)
        AppSection.HIDDEN -> Icon(painterResource(R.drawable.ic_visibility_off), contentDescription = null)
        AppSection.RECYCLE_BIN -> Icon(Icons.Filled.Delete, contentDescription = null)
        AppSection.SETTINGS -> Icon(Icons.Filled.Settings, contentDescription = null)
    }
}

@Composable
private fun EmptySectionState(section: AppSection) {
    val strings = LocalAppStrings.current
    val subtitle = when (section) {
        AppSection.LINKS -> strings.noLinksSubtitle
        AppSection.HIDDEN -> strings.noHiddenSubtitle
        AppSection.RECYCLE_BIN -> strings.noTrashSubtitle
        else -> strings.noItemsSubtitle
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = strings.noItemsTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ClipItemCard(
    item: ClipItem,
    isUnlocked: Boolean,
    selectionMode: Boolean,
    isSelected: Boolean,
    inRecycleBin: Boolean,
    clipFontSizeSp: Float,
    language: AppLanguage,
    onCardClick: () -> Unit,
    onCardLongClick: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleHide: () -> Unit,
    onTogglePin: () -> Unit,
    onSplit: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    onImageClick: (NoteImage) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onCardClick,
                onLongClick = onCardLongClick
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Meta Row: Type Badge + Folder + Pin/Lock/Hidden + Timestamp + Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onCardClick() },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (item.type == ItemType.NOTE) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (item.type == ItemType.NOTE) strings.typeNote else strings.typeClip,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.type == ItemType.NOTE) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (item.folder.isNotBlank()) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = item.folder,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                if (item.isPinned) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (item.isLocked) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (item.isHidden) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_visibility_off),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                if (!inRecycleBin && !selectionMode) {
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.MoreVert, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.edit) },
                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (item.isLocked) strings.unlockClip else strings.lockClip) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(
                                            if (item.isLocked) R.drawable.ic_unlock else R.drawable.ic_visibility_off
                                        ),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleLock()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (item.isHidden) strings.unhideClip else strings.hideClip) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(
                                            if (item.isHidden) R.drawable.ic_visibility else R.drawable.ic_visibility_off
                                        ),
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleHide()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (item.isPinned) strings.unpin else strings.pinToTop) },
                                leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onTogglePin()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.splitClip) },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.ic_split), contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onSplit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.pdfExport) },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.ic_pdf), contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onExportPdf()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.delete) },
                                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }

            if (item.title.isNotBlank()) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.lockedContentHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                if (item.content.isNotBlank()) {
                    Text(
                        text = item.content,
                        fontSize = clipFontSizeSp.sp,
                        lineHeight = (clipFontSizeSp * 1.38f).sp,
                        maxLines = 6,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Detected URLs chips
                if (item.detectedUrls.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.detectedUrls.forEach { url ->
                            AssistChip(
                                onClick = { UrlDetector.openUrl(context, url) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_link),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = UrlDetector.extractDomain(url),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }

                // Attached Images preview row
                if (item.images.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item.images.forEach { img ->
                            val bmp = remember(img.fileName) {
                                ImageHelper.loadBitmap(context, img.fileName, 400)?.asImageBitmap()
                            }
                            Column(
                                modifier = Modifier
                                    .width(100.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { onImageClick(img) }
                                    .padding(4.dp)
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = img.description,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }
                                if (img.description.isNotBlank()) {
                                    Text(
                                        text = img.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 3.dp, start = 2.dp, end = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Timestamp + Quick Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val timeText = if (inRecycleBin && item.deletedAt != null) {
                    "${strings.deletedAt}: ${DateTimeHelper.formatDateTime(item.deletedAt, language)}"
                } else {
                    "${strings.savedAt}: ${DateTimeHelper.formatDateTime(item.createdAt, language)}"
                }
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (inRecycleBin && !selectionMode) {
                    TextButton(onClick = onRestore) {
                        Icon(
                            painter = painterResource(R.drawable.ic_restore),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.restore)
                    }
                    TextButton(onClick = onDeleteForever) {
                        Text(
                            text = strings.deleteForever,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                } else if (!selectionMode) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_copy),
                            contentDescription = strings.copy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.share,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
