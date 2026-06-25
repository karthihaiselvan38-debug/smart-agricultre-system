package com.example.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepository(private val db: AppDatabase) {

    val userProfile: Flow<UserProfile?> = db.userProfileDao().getUserProfile()
    val calendarEvents: Flow<List<CropCalendarEvent>> = db.cropCalendarDao().getAllEvents()
    val cropRecommendations: Flow<List<CropRecommendation>> = db.cropRecommendationDao().getAllRecommendations()
    val diseasePredictions: Flow<List<DiseasePrediction>> = db.diseasePredictionDao().getAllPredictions()
    val marketCrops: Flow<List<MarketCrop>> = db.marketCropDao().getAllCrops()

    suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        db.userProfileDao().insertOrUpdateProfile(profile)
    }

    suspend fun addCalendarEvent(event: CropCalendarEvent) = withContext(Dispatchers.IO) {
        db.cropCalendarDao().insertEvent(event)
    }

    suspend fun updateCalendarEventStatus(id: Int, completed: Boolean) = withContext(Dispatchers.IO) {
        db.cropCalendarDao().updateEventStatus(id, completed)
    }

    suspend fun deleteCalendarEvent(event: CropCalendarEvent) = withContext(Dispatchers.IO) {
        db.cropCalendarDao().deleteEvent(event)
    }

    suspend fun saveCropRecommendation(rec: CropRecommendation) = withContext(Dispatchers.IO) {
        db.cropRecommendationDao().insertRecommendation(rec)
    }

    suspend fun saveDiseasePrediction(pred: DiseasePrediction) = withContext(Dispatchers.IO) {
        db.diseasePredictionDao().insertPrediction(pred)
    }

    fun searchMarketCrops(query: String): Flow<List<MarketCrop>> {
        return db.marketCropDao().searchCrops("%$query%")
    }

    // Call this on Application Startup to ensure default database data exists
    suspend fun prepopulateDatabase() = withContext(Dispatchers.IO) {
        // Prepopulate Market Crop Data
        val existingCrops = db.marketCropDao().getAllCrops().firstOrNull()
        if (existingCrops.isNullOrEmpty()) {
            val list = listOf(
                MarketCrop("Paddy (Rice)", "நெல் (அரிசி)", "धान (चावल)", 2183.0, "1980,2040,2100,2150,2183"),
                MarketCrop("Wheat", "கோதுமை", "गेहूं", 2275.0, "2015,2125,2150,2200,2275"),
                MarketCrop("Sugarcane", "கரும்பு", "गन्ना", 315.0, "285,290,300,310,315"),
                MarketCrop("Cotton", "பருத்தி", "कपास", 6620.0, "6080,6300,6420,6500,6620"),
                MarketCrop("Maize (Corn)", "சோளம்", "मक्का", 2090.0, "1960,1990,2020,2050,2090"),
                MarketCrop("Turmeric", "மஞ்சள்", "हल्दी", 6850.0, "5900,6100,6400,6650,6850"),
                MarketCrop("Tomato", "தக்காளி", "टमाटर", 1500.0, "800,2500,1200,1800,1500"),
                MarketCrop("Potato", "உருளைக்கிழங்கு", "आलू", 1400.0, "1000,1200,1600,1300,1400")
            )
            db.marketCropDao().insertCrops(list)
        }

        // Prepopulate Profile if missing
        val currentProfile = db.userProfileDao().getUserProfile().firstOrNull()
        if (currentProfile == null) {
            db.userProfileDao().insertOrUpdateProfile(
                UserProfile(
                    id = 1,
                    name = "Ramesh Kumar",
                    email = "ramesh.farmer@fields.org",
                    primaryLanguage = "en",
                    farmSoilType = "Alluvial",
                    farmingPreferences = "Organic Farming"
                )
            )
        }

        // Prepopulate baseline Calendar Events if empty
        val currentEvents = db.cropCalendarDao().getAllEvents().firstOrNull()
        if (currentEvents.isNullOrEmpty()) {
            val defaultEvents = listOf(
                CropCalendarEvent(
                    title = "Sow Paddy Nursery",
                    cropName = "Paddy (Rice)",
                    eventType = "Sowing",
                    dateString = "2026-06-25",
                    description = "Prepare seedbed with organic fertilizer and sow selected high-yield seeds.",
                    isCompleted = false
                ),
                CropCalendarEvent(
                    title = "N-P-K Top Dressing",
                    cropName = "Maize (Corn)",
                    eventType = "Fertilizer",
                    dateString = "2026-06-28",
                    description = "Apply recommended dosage of organic nitrogen compost around root zone.",
                    isCompleted = false
                ),
                CropCalendarEvent(
                    title = "First Critical Irrigation",
                    cropName = "Wheat",
                    eventType = "Irrigation",
                    dateString = "2026-06-30",
                    description = "Water-saving drip watering for crown root initiation phase.",
                    isCompleted = false
                )
            )
            for (evt in defaultEvents) {
                db.cropCalendarDao().insertEvent(evt)
            }
        }
    }
}
