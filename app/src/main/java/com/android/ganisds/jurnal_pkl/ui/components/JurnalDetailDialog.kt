package com.android.ganisds.jurnal_pkl.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.unit.dp
import com.android.ganisds.jurnal_pkl.model.Jurnal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JurnalDetailDialog(
    jurnal: Jurnal,
    onDismiss: () -> Unit,
    onUpdate: (Jurnal) -> Unit
) {
    var kegiatan by remember { mutableStateOf(jurnal.kegiatan) }
    var catatan by remember { mutableStateOf(jurnal.catatan) }
    var lokasi by remember { mutableStateOf(jurnal.lokasi) }
    var foto by remember { mutableStateOf(jurnal.foto) } // Ini baris yang hilang
    var kategori by remember { mutableStateOf(jurnal.kategori) }
    var tingkatKesulitan by remember { mutableStateOf(jurnal.tingkatKesulitan) }
    var isImportant by remember { mutableStateOf(jurnal.isImportant) }
    var jamMulai by remember { mutableStateOf(jurnal.jamMulai) }
    var jamSelesai by remember { mutableStateOf(jurnal.jamSelesai) }

    val kategoriList = listOf("Umum", "Meeting", "Project", "Training", "Dokumentasi", "Review", "Penelitian", "Presentasi")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Detail Jurnal") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.heightIn(max = 600.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = kegiatan,
                        onValueChange = { kegiatan = it },
                        label = { Text("Kegiatan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan Tambahan") },
                        modifier = Modifier.fillMaxWidth()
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
                    OutlinedTextField(
                        value = foto,
                        onValueChange = { foto = it },
                        label = { Text("URL Foto") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.Image, contentDescription = null)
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
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jamSelesai,
                            onValueChange = { jamSelesai = it },
                            label = { Text("Jam Selesai") },
                            modifier = Modifier.weight(1f)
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
                    val updatedJurnal = jurnal.copy(
                        kegiatan = kegiatan,
                        catatan = catatan,
                        lokasi = lokasi,
                        foto = foto,
                        kategori = kategori,
                        tingkatKesulitan = tingkatKesulitan,
                        isImportant = isImportant,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai
                    )
                    onUpdate(updatedJurnal)
                },
                enabled = kegiatan.isNotBlank()
            ) {
                Text("Simpan Perubahan")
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