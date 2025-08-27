package com.android.ganisds.jurnal_pkl.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.ganisds.jurnal_pkl.model.Jurnal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedAddJurnalDialog(
    onDismiss: () -> Unit,
    onAddJurnal: (Jurnal) -> Unit,
    selectedMood: String,
    onMoodChange: (String) -> Unit
) {
    var kegiatan by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var lokasi by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("Umum") }
    var tingkatKesulitan by remember { mutableStateOf(1) }
    var isImportant by remember { mutableStateOf(false) }
    var jamMulai by remember { mutableStateOf("") }
    var jamSelesai by remember { mutableStateOf("") }

    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val tanggal by remember { mutableStateOf(formatter.format(Date())) }

    val kategoriList = listOf("Umum", "Meeting", "Project", "Training", "Dokumentasi", "Review", "Penelitian", "Presentasi")
    val moodList = listOf("😢", "😞", "😐", "😊", "😄", "🤩")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Jurnal Baru") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.heightIn(max = 600.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = kegiatan,
                        onValueChange = { kegiatan = it },
                        label = { Text("Kegiatan Hari Ini *") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }

                item {
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan Tambahan") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }

                item {
                    OutlinedTextField(
                        value = lokasi,
                        onValueChange = { lokasi = it },
                        label = { Text("Lokasi") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.LocationOn, contentDescription = null)
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = jamMulai,
                            onValueChange = { jamMulai = it },
                            label = { Text("Jam Mulai") },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("08:00") }
                        )
                        OutlinedTextField(
                            value = jamSelesai,
                            onValueChange = { jamSelesai = it },
                            label = { Text("Jam Selesai") },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("17:00") }
                        )
                    }
                }

                item {
                    Column {
                        Text(
                            text = "Kategori",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(kategoriList) { item ->
                                FilterChip(
                                    selected = item == kategori,
                                    onClick = { kategori = item },
                                    label = { Text(item) }
                                )
                            }
                        }
                    }
                }

                item {
                    Column {
                        Text(
                            text = "Mood Hari Ini",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(moodList) { mood ->
                                Surface(
                                    shape = CircleShape,
                                    color = if (mood == selectedMood) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (mood == selectedMood) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clickable { onMoodChange(mood) }
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mood,
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column {
                        Text(
                            text = "Tingkat Kesulitan: $tingkatKesulitan",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Slider(
                            value = tingkatKesulitan.toFloat(),
                            onValueChange = { tingkatKesulitan = it.toInt() },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mudah", style = MaterialTheme.typography.bodySmall)
                            Text("Sulit", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Penting?",
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = isImportant,
                            onCheckedChange = { isImportant = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newJurnal = Jurnal(
                        tanggal = tanggal,
                        kegiatan = kegiatan,
                        catatan = catatan,
                        lokasi = lokasi,
                        kategori = kategori,
                        mood = selectedMood,
                        tingkatKesulitan = tingkatKesulitan,
                        isImportant = isImportant,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai
                    )
                    onAddJurnal(newJurnal)
                },
                enabled = kegiatan.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Batal")
            }
        }
    )
}