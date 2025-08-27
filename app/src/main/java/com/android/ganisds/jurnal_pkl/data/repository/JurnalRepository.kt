package com.android.ganisds.jurnal_pkl.data.repository

import com.android.ganisds.jurnal_pkl.data.model.JurnalDao
import com.android.ganisds.jurnal_pkl.model.Jurnal
import kotlinx.coroutines.flow.Flow

class JurnalRepository(private val jurnalDao: JurnalDao) {
    fun getAllJurnal(): Flow<List<Jurnal>> = jurnalDao.getAllJurnal()

    fun getJurnalByKategori(kategori: String): Flow<List<Jurnal>> =
        jurnalDao.getJurnalByKategori(kategori)

    fun getImportantJurnal(): Flow<List<Jurnal>> = jurnalDao.getImportantJurnal()

    fun searchJurnal(query: String): Flow<List<Jurnal>> = jurnalDao.searchJurnal(query)

    fun getAllKategori(): Flow<List<String>> = jurnalDao.getAllKategori()

    suspend fun insertJurnal(jurnal: Jurnal) = jurnalDao.insertJurnal(jurnal)

    suspend fun updateJurnal(jurnal: Jurnal) = jurnalDao.updateJurnal(jurnal)

    suspend fun deleteJurnal(jurnal: Jurnal) = jurnalDao.deleteJurnal(jurnal)

    suspend fun getJurnalCountByDate(date: String): Int = jurnalDao.getJurnalCountByDate(date)
}