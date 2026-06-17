package com.danishmaulamirza0026.daftarbelanja.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja


import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [ItemBelanja::class], version = 6, exportSchema = false)
abstract class ItemBelanjaDb : RoomDatabase() {

    abstract val dao: ItemBelanjaDao

    companion object {
        @Volatile
        private var INSTANCE: ItemBelanjaDb? = null

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE item_belanja ADD COLUMN is_synced INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): ItemBelanjaDb {
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        ItemBelanjaDb::class.java,
                        "belanja.db"
                    )
                    .addMigrations(MIGRATION_5_6)
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}
