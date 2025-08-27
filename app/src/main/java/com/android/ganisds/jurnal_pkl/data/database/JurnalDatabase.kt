package com.android.ganisds.jurnal_pkl.data.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.android.ganisds.jurnal_pkl.data.model.JurnalDao
import com.android.ganisds.jurnal_pkl.model.Jurnal
import java.util.Date

@Database(
    entities = [Jurnal::class],
    version = 1,
    // version = 2,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
@TypeConverters(Converters::class)
abstract class JurnalDatabase: RoomDatabase() {
    abstract fun jurnalDao(): JurnalDao

    companion object {
        @Volatile
        private var INSTANCE: JurnalDatabase? = null

        fun getDatabase(context: Context): JurnalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JurnalDatabase::class.java,
                    "jurnal_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}