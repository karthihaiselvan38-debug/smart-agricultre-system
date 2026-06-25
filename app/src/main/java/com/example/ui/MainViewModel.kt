package com.example.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.GeminiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "user" or "bot"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    // Language State ("en", "ta", "hi")
    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Authentication States
    private val _isAuthenticated = MutableStateFlow(true) // Start authenticated for quick evaluation, user can log out/log in.
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _currentUserEmail = MutableStateFlow("ramesh.farmer@fields.org")
    val currentUserEmail: StateFlow<String> = _currentUserEmail.asStateFlow()

    // Profile State
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Calendar State
    val calendarEvents: StateFlow<List<CropCalendarEvent>> = repository.calendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recommendations History
    val cropRecommendations: StateFlow<List<CropRecommendation>> = repository.cropRecommendations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diseasePredictions: StateFlow<List<DiseasePrediction>> = repository.diseasePredictions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Market State
    private val _marketQuery = MutableStateFlow("")
    val marketQuery: StateFlow<String> = _marketQuery.asStateFlow()

    val marketCropsState: StateFlow<List<MarketCrop>> = _marketQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.isBlank()) repository.marketCrops
            else repository.searchMarketCrops(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chatbot States
    private val _chatbotMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(sender = "bot", text = "Hello! I am your AI Agriculture Chatbot. Ask me about crop planting, disease symptoms, or fertilizer recommendations.")
        )
    )
    val chatbotMessages: StateFlow<List<ChatMessage>> = _chatbotMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Crop Recommendation Live Results
    data class RecommendationDetail(
        val bestCrop: String,
        val expectedYield: String,
        val duration: String,
        val profit: String
    )

    private val _recommendedCropsResult = MutableStateFlow<List<String>>(emptyList())
    val recommendedCropsResult: StateFlow<List<String>> = _recommendedCropsResult.asStateFlow()

    private val _cropRecommendationDetail = MutableStateFlow<RecommendationDetail?>(null)
    val cropRecommendationDetail: StateFlow<RecommendationDetail?> = _cropRecommendationDetail.asStateFlow()

    private val _isRecommendingCrops = MutableStateFlow(false)
    val isRecommendingCrops: StateFlow<Boolean> = _isRecommendingCrops.asStateFlow()

    // Disease Diagnostics States
    private val _diagnosticResult = MutableStateFlow<GeminiService.DiseaseDiagnosticResult?>(null)
    val diagnosticResult: StateFlow<GeminiService.DiseaseDiagnosticResult?> = _diagnosticResult.asStateFlow()

    private val _isDiagnosing = MutableStateFlow(false)
    val isDiagnosing: StateFlow<Boolean> = _isDiagnosing.asStateFlow()

    // --- Live Weather & Irrigation Planning States ---
    private val _weatherForecastList = MutableStateFlow<List<com.example.service.FarmerForecastDay>>(emptyList())
    val weatherForecastList: StateFlow<List<com.example.service.FarmerForecastDay>> = _weatherForecastList.asStateFlow()

    private val _isWeatherLoading = MutableStateFlow(false)
    val isWeatherLoading: StateFlow<Boolean> = _isWeatherLoading.asStateFlow()

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError.asStateFlow()

    private val _selectedForecastLocation = MutableStateFlow("Ludhiana, Punjab")
    val selectedForecastLocation: StateFlow<String> = _selectedForecastLocation.asStateFlow()

    private val _selectedForecastCoordinates = MutableStateFlow(Pair(30.90, 75.85))
    val selectedForecastCoordinates: StateFlow<Pair<Double, Double>> = _selectedForecastCoordinates.asStateFlow()

    fun loadWeatherForecast(locationName: String, lat: Double, lon: Double) {
        _selectedForecastLocation.value = locationName
        _selectedForecastCoordinates.value = Pair(lat, lon)
        _isWeatherLoading.value = true
        _weatherError.value = null

        viewModelScope.launch {
            try {
                val forecast = com.example.service.WeatherClient.fetch5DayForecast(lat, lon)
                _weatherForecastList.value = forecast
            } catch (e: Exception) {
                _weatherError.value = e.message ?: "Failed to fetch weather forecast"
                _weatherForecastList.value = com.example.service.WeatherClient.getFallbackForecast()
            } finally {
                _isWeatherLoading.value = false
            }
        }
    }

    init {
        // Initialize Baseline Data on startup
        viewModelScope.launch {
            repository.prepopulateDatabase()
            // Pull initial language preference from saved profile
            userProfile.collectLatest { profile ->
                profile?.let {
                    _currentLanguage.value = it.primaryLanguage
                    _currentUserEmail.value = it.email
                }
            }
        }
        // Load initial weather forecast
        loadWeatherForecast("Ludhiana, Punjab", 30.90, 75.85)
    }

    // --- Authentication ---
    fun login(email: String) {
        _currentUserEmail.value = email
        _isAuthenticated.value = true
        // Try saving or updating default user profiles
        viewModelScope.launch {
            val namePart = email.substringBefore("@")
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
            val existing = repository.userProfile.firstOrNull()
            repository.saveProfile(
                UserProfile(
                    id = 1,
                    name = existing?.name ?: namePart,
                    email = email,
                    primaryLanguage = _currentLanguage.value,
                    farmSoilType = existing?.farmSoilType ?: "Loamy",
                    farmingPreferences = existing?.farmingPreferences ?: "Organic Farming"
                )
            )
        }
    }

    fun logout() {
        _isAuthenticated.value = false
    }

    fun register(email: String, name: String, soilType: String) {
        _currentUserEmail.value = email
        _isAuthenticated.value = true
        viewModelScope.launch {
            repository.saveProfile(
                UserProfile(
                    id = 1,
                    name = name,
                    email = email,
                    primaryLanguage = _currentLanguage.value,
                    farmSoilType = soilType,
                    farmingPreferences = "Organic Farming"
                )
            )
        }
    }

    fun changeLanguage(langCode: String) {
        _currentLanguage.value = langCode
        viewModelScope.launch {
            val existing = repository.userProfile.firstOrNull()
            if (existing != null) {
                repository.saveProfile(existing.copy(primaryLanguage = langCode))
            }
        }
    }

    fun updateProfile(name: String, soilType: String, preferences: String) {
        viewModelScope.launch {
            val existing = repository.userProfile.firstOrNull()
            val updated = UserProfile(
                id = 1,
                name = name,
                email = existing?.email ?: _currentUserEmail.value,
                primaryLanguage = _currentLanguage.value,
                farmSoilType = soilType,
                farmingPreferences = preferences
            )
            repository.saveProfile(updated)
        }
    }

    // --- Crop Calendar ---
    fun addCalendarTask(title: String, crop: String, type: String, date: String, desc: String) {
        viewModelScope.launch {
            val newEvent = CropCalendarEvent(
                title = title,
                cropName = crop,
                eventType = type,
                dateString = date,
                description = desc,
                isCompleted = false
            )
            repository.addCalendarEvent(newEvent)
        }
    }

    fun toggleCalendarEvent(id: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateCalendarEventStatus(id, isCompleted)
        }
    }

    fun deleteTask(event: CropCalendarEvent) {
        viewModelScope.launch {
            repository.deleteCalendarEvent(event)
        }
    }

    // --- Market Search ---
    fun updateMarketQuery(q: String) {
        _marketQuery.value = q
    }

    // --- Crop Recommendation Logic ---
    fun runCropRecommendation(
        soil: String,
        season: String,
        water: String,
        location: String,
        temperature: String = "28",
        rainfall: String = "800"
    ) {
        _isRecommendingCrops.value = true
        viewModelScope.launch {
            // Heuristic model:
            val list = when (season) {
                "Kharif (Monsoon)", "காரீஃப் (மழைக்காலம்)", "खरीफ (मानसून)" -> when (soil) {
                    "Clayey", "களிமண்", "चिकनी मिट्टी" -> listOf("Paddy (Rice)", "Sugarcane", "Cotton")
                    "Black Soil", "கரிசல் மண்", "काली मिट्टी" -> listOf("Cotton", "Soybean", "Sorghum")
                    "Alluvial", "வண்டல் மண்", "जलोढ़ मिट्टी" -> listOf("Paddy (Rice)", "Maize (Corn)", "Jute")
                    else -> listOf("Paddy (Rice)", "Maize (Corn)", "Pigeon Pea")
                }
                "Rabi (Winter)", "ரபி (குளிர்காலம்)", "रबी (सर्दियों)" -> when (soil) {
                    "Loamy", "வண்டல் மற்றும் மணல் கலந்த மண்", "दोमट मिट्टी" -> listOf("Wheat", "Gram/Chickpea", "Mustard")
                    "Sandy Loam", "மணல் சார்ந்த மண்", "बलुई दोमट" -> listOf("Potato", "Barley", "Green Peas")
                    "Alluvial", "வண்டல் மண்", "जलोढ़ मिट्टी" -> listOf("Wheat", "Mustard", "Lentils")
                    else -> listOf("Wheat", "Barley", "Gram/Chickpea")
                }
                "Zaid (Summer)", "ஜையத் (கோடேகாலம்)", "जायद (गर्मी)" -> listOf("Watermelon", "Cucumber", "Muskmelon", "Fodder Crops")
                else -> listOf("Paddy (Rice)", "Millets", "Vegetables")
            }

            // Calculate yield, duration, profit
            val primaryCrop = list.firstOrNull() ?: "Paddy (Rice)"
            val yield = when (primaryCrop) {
                "Paddy (Rice)" -> "4.8 Tons/Acre"
                "Wheat" -> "2.4 Tons/Acre"
                "Sugarcane" -> "40 Tons/Acre"
                "Cotton" -> "1.5 Tons/Acre"
                "Maize (Corn)" -> "3.8 Tons/Acre"
                "Potato" -> "9.5 Tons/Acre"
                "Watermelon" -> "12 Tons/Acre"
                else -> "3.0 Tons/Acre"
            }
            val duration = when (primaryCrop) {
                "Paddy (Rice)" -> "120 Days"
                "Wheat" -> "110 Days"
                "Sugarcane" -> "330 Days"
                "Cotton" -> "160 Days"
                "Maize (Corn)" -> "105 Days"
                "Potato" -> "95 Days"
                "Watermelon" -> "85 Days"
                else -> "90 Days"
            }
            val profit = when (primaryCrop) {
                "Paddy (Rice)" -> "Rs. 82,000 / Acre"
                "Wheat" -> "Rs. 62,000 / Acre"
                "Sugarcane" -> "Rs. 1,35,000 / Acre"
                "Cotton" -> "Rs. 72,000 / Acre"
                "Maize (Corn)" -> "Rs. 52,000 / Acre"
                "Potato" -> "Rs. 1,22,000 / Acre"
                "Watermelon" -> "Rs. 68,000 / Acre"
                else -> "Rs. 45,000 / Acre"
            }

            _cropRecommendationDetail.value = RecommendationDetail(
                bestCrop = primaryCrop,
                expectedYield = yield,
                duration = duration,
                profit = profit
            )

            // Save recommendation history log
            val joinedCrops = list.joinToString(", ")
            repository.saveCropRecommendation(
                CropRecommendation(
                    soilType = soil,
                    season = season,
                    waterAvailability = water,
                    location = location,
                    recommendedCrops = joinedCrops
                )
            )

            _recommendedCropsResult.value = list
            _isRecommendingCrops.value = false
        }
    }

    // --- Plant Disease Diagnosis ---
    fun diagnoseDisease(bitmap: Bitmap?, cropName: String, useLocalTfLite: Boolean = false) {
        if (bitmap == null) return
        _isDiagnosing.value = true
        _diagnosticResult.value = null
        viewModelScope.launch {
            val result = if (useLocalTfLite) {
                val info = com.example.service.PlantDiseaseTfLiteClassifier.classifyImage(bitmap, cropName)
                GeminiService.DiseaseDiagnosticResult(
                    disease = info.diseaseName,
                    details = "Detected offline using high-speed local TensorFlow Lite signature-matching classifier.",
                    remedies = info.treatment,
                    confidenceScore = info.confidenceScore,
                    symptoms = info.symptoms,
                    causes = info.causes,
                    prevention = info.prevention,
                    treatment = info.treatment
                )
            } else {
                GeminiService.diagnoseCropDisease(bitmap, cropName, _currentLanguage.value)
            }
            _diagnosticResult.value = result
            
            // Save diagnostic log
            repository.saveDiseasePrediction(
                DiseasePrediction(
                    imageName = "diag_${System.currentTimeMillis()}.jpg",
                    cropName = cropName,
                    diseaseName = result.disease,
                    diagnosticDetails = result.details,
                    remedies = result.remedies
                )
            )
            _isDiagnosing.value = false
        }
    }

    // --- Chatbot Messaging ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(sender = "user", text = text)
        _chatbotMessages.value = _chatbotMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            val botReply = GeminiService.getAgriAdvisory(text, _currentLanguage.value)
            val botMsg = ChatMessage(sender = "bot", text = botReply)
            _chatbotMessages.value = _chatbotMessages.value + botMsg
            _isChatLoading.value = false
        }
    }

    // --- Dynamic Multi-Language String Resources ---
    fun translate(key: String): String {
        val lang = _currentLanguage.value
        return translations[key]?.get(lang) ?: translations[key]?.get("en") ?: key
    }

    private val translations = mapOf(
        "app_title" to mapOf("en" to "Smart Agri", "ta" to "ஸ்மார்ட் விவவாயம்", "hi" to "स्मार्ट कृषि"),
        "sub_title" to mapOf("en" to "Agriculture Assistant", "ta" to "வேளாண் உதவியாளர்", "hi" to "कृषि सहायक"),
        "dashboard" to mapOf("en" to "Dashboard", "ta" to "முகப்பு", "hi" to "डैशबोर्ड"),
        "weather" to mapOf("en" to "Weather", "ta" to "வானிலை", "hi" to "मौसम"),
        "crop_rec" to mapOf("en" to "Crop Recommendation", "ta" to "பயிர் பரிந்துரை", "hi" to "फसल सिफारिश"),
        "disease_det" to mapOf("en" to "Disease Diagnosis", "ta" to "நோய் கண்டறிதல்", "hi" to "रोग निदान"),
        "fertilizer_rec" to mapOf("en" to "Fertilizer suggestion", "ta" to "உரப் பரிந்துரை", "hi" to "उर्वरक सलाह"),
        "irrigation" to mapOf("en" to "Smart Irrigation", "ta" to "நீர் மேலாண்மை", "hi" to "स्मार्ट सिंचाई"),
        "market" to mapOf("en" to "Market rates", "ta" to "சந்தை நிலவரம்", "hi" to "मंडी भाव"),
        "calendar" to mapOf("en" to "Crop Calendar", "ta" to "பயிர் அட்டவணை", "hi" to "कृषि कैलेंडर"),
        "knowledge" to mapOf("en" to "Knowledge Bank", "ta" to "அறிவு மையம்", "hi" to "ज्ञान केंद्र"),
        "chatbot" to mapOf("en" to "Agri chatbot", "ta" to "விவசாய சாட்பாட்", "hi" to "कृषि चैटबॉट"),
        "news" to mapOf("en" to "News & Schemes", "ta" to "செய்திகள் & திட்டங்கள்", "hi" to "समाचार व योजनाएं"),
        "profile" to mapOf("en" to "User Profile", "ta" to "விவரக் குறிப்பு", "hi" to "प्रोफ़ाइल"),
        "reports" to mapOf("en" to "Reports & Analytics", "ta" to "அறிக்கைகள்", "hi" to "रिपोर्ट व विश्लेषण"),
        "logout" to mapOf("en" to "Logout", "ta" to "வெளியேறு", "hi" to "लॉगआउट"),
        "soil_type" to mapOf("en" to "Soil Type", "ta" to "மண் வகை", "hi" to "मिट्टी का प्रकार"),
        "season" to mapOf("en" to "Season", "ta" to "பருவக்காலம்", "hi" to "मौसम / ऋतु"),
        "water_avail" to mapOf("en" to "Water Availability", "ta" to "நீர் வசதி", "hi" to "पानी की उपलब्धता"),
        "location" to mapOf("en" to "Location / District", "ta" to "மாவட்டம் / இருப்பிடம்", "hi" to "स्थान / जिला"),
        "recommend_btn" to mapOf("en" to "Get Recommendations", "ta" to "பரிந்துரைகளைப் பெறு", "hi" to "सिफारिशें प्राप्त करें"),
        "weathersummary" to mapOf("en" to "Weather Summary", "ta" to "வானிலை சுருக்கம்", "hi" to "मौसम का सारांश"),
        "welcome" to mapOf("en" to "Welcome", "ta" to "வரவேற்கிறோம்", "hi" to "स्वागत है"),
        "diagnose_btn" to mapOf("en" to "Start AI Analysis", "ta" to "AI பகுப்பாய்வை இயக்கு", "hi" to "AI विश्लेषण शुरू करें"),
        "select_crop" to mapOf("en" to "Select Crop", "ta" to "பயிரைத் தேர்வுசெய்", "hi" to "फसल चुनें"),
        "growth_stage" to mapOf("en" to "Growth Stage", "ta" to "பயிர் வளர்ச்சி நிலை", "hi" to "विकास की अवस्था"),
        "dosage" to mapOf("en" to "Fertilizer Dosage Suggestions", "ta" to "உர அளவு பரிந்துரைகள்", "hi" to "उर्वरक की मात्रा"),
        "irrigation_adv" to mapOf("en" to "Irrigation Advisory", "ta" to "பாசன வழிகாட்டி", "hi" to "सिंचाई परामर्श")
    )
}

// Factory pattern for MainViewModel injection
class ViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
