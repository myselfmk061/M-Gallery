package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    @Query("SELECT * FROM photos ORDER BY dateMs DESC")
    fun getAllPhotosFlow(): Flow<List<Photo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: Photo): Long

    @Update
    suspend fun updatePhoto(photo: Photo)

    @Delete
    suspend fun deletePhoto(photo: Photo)

    @Query("DELETE FROM photos WHERE uri LIKE 'http%'")
    suspend fun deletePresetPhotos()

    @Query("DELETE FROM photos")
    suspend fun deleteAllPhotos()

    @Query("SELECT * FROM photos WHERE isFavorite = 1 ORDER BY dateMs DESC")
    fun getFavoritePhotosFlow(): Flow<List<Photo>>

    @Query("SELECT DISTINCT locationName FROM photos WHERE locationName != ''")
    fun getAllLocationsFlow(): Flow<List<String>>
}
