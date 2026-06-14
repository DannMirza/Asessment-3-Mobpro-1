package com.danishmaulamirza0026.daftarbelanja.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja


@Database(entities = [ItemBelanja::class], version = 5, exportSchema = false)
abstract class ItemBelanjaDb : RoomDatabase() {

    abstract val dao: ItemBelanjaDao

    companion object {
        @Volatile
        private var INSTANCE: ItemBelanjaDb? = null

        fun getInstance(context: Context): ItemBelanjaDb {
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        ItemBelanjaDb::class.java,
                        "belanja.db"
                    )
                    .fallbackToDestructiveMigration()
                    .build()
                    INSTANCE = instance
                }
                return instance
            }
        }

        fun getIntance(context: Context) {}
    }
}
