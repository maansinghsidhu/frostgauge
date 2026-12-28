package com.northfield.frostgauge.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.ConcurrentHashMap

@Database(
    entities = [ServiceTicketEntity::class, RackAssetEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class FrostGaugeDatabase : RoomDatabase() {
    abstract fun serviceTicketDao(): ServiceTicketDao

    abstract fun rackAssetDao(): RackAssetDao

    companion object {
        private val instances = ConcurrentHashMap<String, FrostGaugeDatabase>()

        fun getInstance(context: Context): FrostGaugeDatabase {
            val appCtx = context.applicationContext
            val key = appCtx.getDatabasePath("frostgauge.db").canonicalPath
            return instances[key] ?: synchronized(this) {
                instances[key] ?: Room.databaseBuilder(
                    appCtx,
                    FrostGaugeDatabase::class.java,
                    "frostgauge.db",
                ).build().also { instances[key] = it }
            }
        }
    }
}
