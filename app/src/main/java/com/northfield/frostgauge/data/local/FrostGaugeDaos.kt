package com.northfield.frostgauge.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceTicketDao {
    @Query("SELECT * FROM service_tickets ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<ServiceTicketEntity>>

    @Query("SELECT * FROM service_tickets ORDER BY createdAtEpochMs DESC")
    suspend fun getAllOnce(): List<ServiceTicketEntity>

    @Upsert
    suspend fun upsert(ticket: ServiceTicketEntity)

    @Upsert
    suspend fun upsertAll(tickets: List<ServiceTicketEntity>)

    @Query("DELETE FROM service_tickets WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface RackAssetDao {
    @Query("SELECT * FROM rack_assets ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<RackAssetEntity>>

    @Query("SELECT * FROM rack_assets ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<RackAssetEntity>

    @Upsert
    suspend fun upsert(asset: RackAssetEntity)

    @Query("DELETE FROM rack_assets WHERE id = :id")
    suspend fun deleteById(id: String)
}
