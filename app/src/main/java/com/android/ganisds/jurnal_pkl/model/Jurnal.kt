package com.android.ganisds.jurnal_pkl.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jurnal_table")
data class Jurnal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val tanggal: String,
    val kegiatan: String,
    val foto: String = "",
    val lokasi: String = "",
    val jamMulai: String = "",
    val jamSelesai: String = "",
    val kategori: String = "Umum",
    val tingkatKesulitan: Int = 1,
    val catatan: String = "",
    val mood: String = "😐",
    val isImportant: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)