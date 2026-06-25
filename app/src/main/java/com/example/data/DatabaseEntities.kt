package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single profile record
    val name: String,
    val email: String,
    val primaryLanguage: String = "en", // "en", "ta", "hi"
    val farmSoilType: String = "Clayey",
    val farmingPreferences: String = "Organic"
)

@Entity(tableName = "crop_calendar_event")
data class CropCalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val cropName: String,
    val eventType: String, // "Sowing", "Fertilizer", "Irrigation", "Harvest"
    val dateString: String, // YYYY-MM-DD
    val description: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "crop_recommendation")
data class CropRecommendation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val soilType: String,
    val season: String,
    val waterAvailability: String,
    val location: String,
    val recommendedCrops: String, // Comma separated list of recommendations
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "disease_prediction")
data class DiseasePrediction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageName: String,
    val cropName: String,
    val diseaseName: String,
    val diagnosticDetails: String,
    val remedies: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "market_crop")
data class MarketCrop(
    @PrimaryKey val cropName: String,
    val tamilName: String,
    val hindiName: String,
    val basePrice: Double, // Rs per Quintal
    val historicalTrends: String // "10,12,11.5,14,13" for charting
)
