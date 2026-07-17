package com.example.ui

import android.app.Application
import android.content.ContentUris
import android.location.Geocoder
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GalleryDatabase
import com.example.data.Photo
import com.example.data.PhotoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PhotoRepository

    init {
        val database = GalleryDatabase.getDatabase(application)
        repository = PhotoRepository(database.photoDao())
        
        // Clear preset photos on start and scan device photos
        viewModelScope.launch {
            try {
                repository.deletePresetPhotos()
            } catch (e: Exception) {
                // Handle gracefully
            }
        }
    }

    val allPhotos: StateFlow<List<Photo>> = repository.allPhotosFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoritePhotos: StateFlow<List<Photo>> = repository.favoritePhotosFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allLocations: StateFlow<List<String>> = repository.allLocationsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addPhoto(title: String, uri: String, dateMs: Long, locationName: String, category: String) {
        viewModelScope.launch {
            val formattedLocation = locationName.trim().ifEmpty { "Unknown Location" }
            val formattedTitle = title.trim().ifEmpty { "Untitled Moment" }
            repository.insertPhoto(
                Photo(
                    uri = uri,
                    title = formattedTitle,
                    dateMs = dateMs,
                    locationName = formattedLocation,
                    category = category
                )
            )
        }
    }

    fun toggleFavorite(photo: Photo) {
        viewModelScope.launch {
            repository.updatePhoto(photo.copy(isFavorite = !photo.isFavorite))
        }
    }

    fun deletePhoto(photo: Photo) {
        viewModelScope.launch {
            repository.deletePhoto(photo)
        }
    }

    fun clearAllPhotos() {
        viewModelScope.launch {
            repository.deleteAllPhotos()
        }
    }

    fun scanDevicePhotos() {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val photoList = mutableListOf<Photo>()
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.DATE_TAKEN,
                MediaStore.Images.Media.LATITUDE,
                MediaStore.Images.Media.LONGITUDE
            )
            val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} DESC"
            
            try {
                val cursor = context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    null,
                    null,
                    sortOrder
                )
                
                cursor?.use { c ->
                    val idColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    val nameColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                    val dateTakenColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                    
                    val latColumn = c.getColumnIndex(MediaStore.Images.Media.LATITUDE)
                    val lonColumn = c.getColumnIndex(MediaStore.Images.Media.LONGITUDE)
                    
                    var count = 0
                    while (c.moveToNext() && count < 50) {
                        val id = c.getLong(idColumn)
                        val name = c.getString(nameColumn) ?: "Device Photo $id"
                        val dateTaken = c.getLong(dateTakenColumn)
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            id
                        ).toString()
                        
                        var lat = 0.0
                        var lon = 0.0
                        if (latColumn != -1 && lonColumn != -1) {
                            lat = c.getDouble(latColumn)
                            lon = c.getDouble(lonColumn)
                        }
                        
                        var locationName = "Local Collection"
                        if (lat != 0.0 || lon != 0.0) {
                            try {
                                val geocoder = Geocoder(context, Locale.getDefault())
                                @Suppress("DEPRECATION")
                                val addresses = geocoder.getFromLocation(lat, lon, 1)
                                if (!addresses.isNullOrEmpty()) {
                                    val address = addresses[0]
                                    val city = address.locality ?: address.subAdminArea ?: address.adminArea
                                    val country = address.countryName
                                    locationName = if (city != null && country != null) "$city, $country" else city ?: country ?: "GPS: $lat, $lon"
                                } else {
                                    locationName = "GPS: $lat, $lon"
                                }
                            } catch (e: Exception) {
                                locationName = "GPS: $lat, $lon"
                            }
                        }
                        
                        photoList.add(
                            Photo(
                                uri = contentUri,
                                title = name.substringBeforeLast("."),
                                dateMs = if (dateTaken > 0) dateTaken else System.currentTimeMillis(),
                                locationName = locationName,
                                category = "Device",
                                isFavorite = false
                            )
                        )
                        count++
                    }
                }
                
                // Save newly scanned device photos to SQLite Room
                val current = repository.allPhotosFlow.first()
                photoList.forEach { photo ->
                    if (current.none { it.uri == photo.uri }) {
                        repository.insertPhoto(photo)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun seedDefaultPhotos() {
        val now = System.currentTimeMillis()
        val presets = listOf(
            Photo(
                uri = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?auto=format&fit=crop&w=800&q=80",
                title = "Cyberpunk Tokyo Alley",
                dateMs = now - 86400000L * 3L, // 3 days ago
                locationName = "Tokyo, Japan",
                category = "Travel",
                isFavorite = true
            ),
            Photo(
                uri = "https://images.unsplash.com/photo-1502602898657-3e91760cbb34?auto=format&fit=crop&w=800&q=80",
                title = "Paris Afternoon Cafe",
                dateMs = now - 86400000L * 10L, // 10 days ago
                locationName = "Paris, France",
                category = "Travel",
                isFavorite = false
            ),
            Photo(
                uri = "https://images.unsplash.com/photo-1496442226666-8d4d0e62e6e9?auto=format&fit=crop&w=800&q=80",
                title = "Times Square Neon Vibes",
                dateMs = now, // Today
                locationName = "New York, USA",
                category = "City",
                isFavorite = true
            ),
            Photo(
                uri = "https://images.unsplash.com/photo-1552832230-c0197dd311b5?auto=format&fit=crop&w=800&q=80",
                title = "Historic Colosseum Tour",
                dateMs = now - 86400000L * 12L, // 12 days ago
                locationName = "Rome, Italy",
                category = "History",
                isFavorite = false
            )
        )
        presets.forEach { repository.insertPhoto(it) }
    }
}
