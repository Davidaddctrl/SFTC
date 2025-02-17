package com.davidlukash.bankapp.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.davidlukash.bankapp.uuid.Uuid
import kotlinx.coroutines.flow.Flow

@Dao
interface SelectedCategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: SelectedCategory)

    @Delete
    suspend fun delete(category: SelectedCategory)

    @Query("SELECT * FROM selectedCategories WHERE entryUuid = :uuid")
    fun getByEntryUuid(uuid: Uuid): Flow<List<SelectedCategory>>

    @Query("SELECT * FROM selectedCategories WHERE entryUuid = :uuid")
    suspend fun getByEntryUuidAsList(uuid: Uuid): List<SelectedCategory>

    @Query("DELETE FROM selectedCategories WHERE name = :name")
    suspend fun deleteByName(name: String)

    @Query("SELECT * FROM selectedCategories")
    suspend fun getSelectedCategories(): List<SelectedCategory>

    @Query("DELETE FROM selectedCategories")
    suspend fun deleteAll()
}