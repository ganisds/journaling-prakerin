package com.android.ganisds.jurnal_pkl.data.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.android.ganisds.jurnal_pkl.model.Jurnal
import kotlinx.coroutines.flow.Flow

@Dao
interface JurnalDao {
    @Insert
    suspend fun insertJurnal(jurnal: Jurnal)

    @Update
    suspend fun updateJurnal(jurnal: Jurnal)

    @Delete
    suspend fun deleteJurnal(jurnal: Jurnal)

    @Query("SELECT * FROM jurnal_table ORDER BY tanggal DESC, createdAt DESC")
    fun getAllJurnal(): Flow<List<Jurnal>>

    @Query("SELECT * FROM jurnal_table WHERE kategori = :kategori ORDER BY tanggal DESC")
    fun getJurnalByKategori(kategori: String): Flow<List<Jurnal>>

    @Query("SELECT * FROM jurnal_table WHERE isImportant = 1 ORDER BY tanggal DESC")
    fun getImportantJurnal(): Flow<List<Jurnal>>

    @Query("SELECT * FROM jurnal_table WHERE tanggal BETWEEN :startDate AND :endDate ORDER BY tanggal DESC")
    fun getJurnalByDateRange(startDate: String, endDate: String): Flow<List<Jurnal>>

    @Query("SELECT DISTINCT kategori FROM jurnal_table ORDER BY kategori ASC")
    fun getAllKategori(): Flow<List<String>>

    @Query("SELECT * FROM jurnal_table WHERE kegiatan LIKE '%' || :searchQuery || '%' OR catatan LIKE '%' || :searchQuery || '%' ORDER BY tanggal DESC")
    fun searchJurnal(searchQuery: String): Flow<List<Jurnal>>

    @Query("SELECT COUNT(*) FROM jurnal_table WHERE tanggal = :date")
    suspend fun getJurnalCountByDate(date: String): Int
}