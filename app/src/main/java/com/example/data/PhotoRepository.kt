package com.example.data

import kotlinx.coroutines.flow.Flow

class PhotoRepository(private val photoDao: PhotoDao) {
    val allPhotosFlow: Flow<List<Photo>> = photoDao.getAllPhotosFlow()
    val favoritePhotosFlow: Flow<List<Photo>> = photoDao.getFavoritePhotosFlow()
    val allLocationsFlow: Flow<List<String>> = photoDao.getAllLocationsFlow()

    suspend fun insertPhoto(photo: Photo): Long {
        return photoDao.insertPhoto(photo)
    }

    suspend fun updatePhoto(photo: Photo) {
        photoDao.updatePhoto(photo)
    }

    suspend fun deletePhoto(photo: Photo) {
        photoDao.deletePhoto(photo)
    }

    suspend fun deletePresetPhotos() {
        photoDao.deletePresetPhotos()
    }

    suspend fun deleteAllPhotos() {
        photoDao.deleteAllPhotos()
    }
}
