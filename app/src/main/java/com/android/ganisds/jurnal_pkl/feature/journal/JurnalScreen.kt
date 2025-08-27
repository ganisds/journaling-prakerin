package com.android.ganisds.jurnal_pkl.feature.journal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android.ganisds.jurnal_pkl.data.database.JurnalDatabase
import com.android.ganisds.jurnal_pkl.data.repository.JurnalRepository
import com.android.ganisds.jurnal_pkl.model.Jurnal
import com.android.ganisds.jurnal_pkl.ui.components.EnhancedAddJurnalDialog
import com.android.ganisds.jurnal_pkl.ui.components.JurnalDetailDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(database: JurnalDatabase) {
    val repository = remember { JurnalRepository(database.jurnalDao()) }
    val viewModel: JurnalViewModel = viewModel(
        factory = JurnalViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedJurnal by remember { mutableStateOf<Jurnal?>(null) }

    Scaffold(
        topBar = {
            JurnalTopBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = viewModel::updateSearchQuery,
                showImportantOnly = uiState.showImportantOnly,
                onToggleImportant = viewModel::toggleImportantFilter,
                onClearSearch = { viewModel.updateSearchQuery("") }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah Jurnal") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.kategoriList) { kategori ->
                    FilterChip(
                        selected = kategori == uiState.selectedKategori,
                        onClick = { viewModel.selectKategori(kategori) },
                        label = { Text(kategori) }
                    )
                }
            }

            WeeklyStatsCard(viewModel = viewModel)

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.jurnalList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada jurnal yang ditemukan.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                EnhancedJurnalList(
                    jurnalList = uiState.jurnalList,
                    onJurnalClick = { selectedJurnal = it },
                    onJurnalDelete = viewModel::deleteJurnal,
                    onToggleImportant = { jurnal ->
                        viewModel.updateJurnal(jurnal.copy(isImportant = !jurnal.isImportant))
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        EnhancedAddJurnalDialog(
            onDismiss = { showAddDialog = false },
            onAddJurnal = { jurnal ->
                viewModel.insertJurnal(jurnal)
                showAddDialog = false
            },
            selectedMood = uiState.selectedMood,
            onMoodChange = viewModel::updateSelectedMood
        )
    }

    selectedJurnal?.let { jurnal ->
        JurnalDetailDialog(
            jurnal = jurnal,
            onDismiss = { selectedJurnal = null },
            onUpdate = { updatedJurnal ->
                viewModel.updateJurnal(updatedJurnal)
                selectedJurnal = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JurnalTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    showImportantOnly: Boolean,
    onToggleImportant: () -> Unit,
    onClearSearch: () -> Unit
) {
    var isSearchActive by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            if (isSearchActive) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Cari jurnal...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = onClearSearch) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Bersihkan pencarian"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { isSearchActive = false })
                )
            } else {
                Text("Jurnal PKL")
            }
        },
        actions = {
            IconButton(onClick = { isSearchActive = !isSearchActive }) {
                Icon(
                    if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (isSearchActive) "Tutup pencarian" else "Cari"
                )
            }
            IconButton(onClick = onToggleImportant) {
                Icon(
                    if (showImportantOnly) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = "Filter penting",
                    tint = if (showImportantOnly) Color.Yellow else LocalContentColor.current
                )
            }
        }
    )
}

@Composable
fun WeeklyStatsCard(viewModel: JurnalViewModel) {
    val weeklyStats by viewModel.getWeeklyStats().collectAsState(initial = emptyMap())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Aktivitas Minggu Ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(weeklyStats.entries.toList()) { (date, count) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = SimpleDateFormat("EE", Locale("id", "ID")).format(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(date) ?: Date()),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Card(
                            modifier = Modifier
                                .size(40.dp)
                                .padding(2.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = count.toString(),
                                    color = if (count > 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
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
fun EnhancedJurnalList(
    jurnalList: List<Jurnal>,
    onJurnalClick: (Jurnal) -> Unit,
    onJurnalDelete: (Jurnal) -> Unit,
    onToggleImportant: (Jurnal) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(jurnalList, key = { it.id }) { jurnal ->
            EnhancedJurnalCard(
                jurnal = jurnal,
                onClick = { onJurnalClick(jurnal) },
                onDelete = { onJurnalDelete(jurnal) },
                onToggleImportant = { onToggleImportant(jurnal) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedJurnalCard(
    jurnal: Jurnal,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleImportant: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = jurnal.mood,
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = jurnal.tanggal,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (jurnal.jamMulai.isNotBlank() && jurnal.jamSelesai.isNotBlank()) {
                        Text(
                            text = "${jurnal.jamMulai} - ${jurnal.jamSelesai}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = jurnal.kategori,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Column {
                    IconButton(onClick = onToggleImportant) {
                        Icon(
                            if (jurnal.isImportant) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Toggle Important",
                            tint = if (jurnal.isImportant) Color.Yellow else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = jurnal.kegiatan,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2
            )

            if (jurnal.catatan.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = jurnal.catatan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )
            }

            if (jurnal.lokasi.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = jurnal.lokasi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (jurnal.tingkatKesulitan > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kesulitan: ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    repeat(jurnal.tingkatKesulitan) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFFFF9500)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Apakah Anda yakin ingin menghapus jurnal ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}