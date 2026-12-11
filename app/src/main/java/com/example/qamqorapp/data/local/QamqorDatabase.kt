package com.example.qamqorapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.qamqorapp.data.local.dao.PetFactDao
import com.example.qamqorapp.data.local.dao.PostDao
import com.example.qamqorapp.data.local.dao.ProfileDao
import com.example.qamqorapp.data.local.entity.PetFactEntity
import com.example.qamqorapp.data.local.entity.PostEntity
import com.example.qamqorapp.data.local.entity.ProfileEntity

@Database(
    entities = [PostEntity::class, ProfileEntity::class, PetFactEntity::class],
    version = 4,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class QamqorDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    abstract fun profileDao(): ProfileDao
    abstract fun petFactDao(): PetFactDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE posts ADD COLUMN isSeed INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE posts ADD COLUMN cloudId TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS pet_facts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        text TEXT NOT NULL,
                        emoji TEXT NOT NULL,
                        language TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE posts ADD COLUMN photoUri TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
