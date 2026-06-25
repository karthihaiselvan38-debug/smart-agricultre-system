package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)
}

@Dao
interface CropCalendarDao {
    @Query("SELECT * FROM crop_calendar_event ORDER BY dateString ASC")
    fun getAllEvents(): Flow<List<CropCalendarEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CropCalendarEvent)

    @Delete
    suspend fun deleteEvent(event: CropCalendarEvent)

    @Query("UPDATE crop_calendar_event SET isCompleted = :completed WHERE id = :id")
    suspend fun updateEventStatus(id: Int, completed: Boolean)
}

@Dao
interface CropRecommendationDao {
    @Query("SELECT * FROM crop_recommendation ORDER BY timestamp DESC")
    fun getAllRecommendations(): Flow<List<CropRecommendation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendation(rec: CropRecommendation)
}

@Dao
interface DiseasePredictionDao {
    @Query("SELECT * FROM disease_prediction ORDER BY timestamp DESC")
    fun getAllPredictions(): Flow<List<DiseasePrediction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(pred: DiseasePrediction)
}

@Dao
interface MarketCropDao {
    @Query("SELECT * FROM market_crop ORDER BY cropName ASC")
    fun getAllCrops(): Flow<List<MarketCrop>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrops(crops: List<MarketCrop>)

    @Query("SELECT * FROM market_crop WHERE cropName LIKE :query OR tamilName LIKE :query OR hindiName LIKE :query")
    fun searchCrops(query: String): Flow<List<MarketCrop>>
}

@Database(
    entities = [
        UserProfile::class,
        CropCalendarEvent::class,
        CropRecommendation::class,
        DiseasePrediction::class,
        MarketCrop::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun cropCalendarDao(): CropCalendarDao
    abstract fun cropRecommendationDao(): CropRecommendationDao
    abstract fun diseasePredictionDao(): DiseasePredictionDao
    abstract fun marketCropDao(): MarketCropDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_agri_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
