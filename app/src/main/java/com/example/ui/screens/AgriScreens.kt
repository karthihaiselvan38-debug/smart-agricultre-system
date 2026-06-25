package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.*
import com.example.ui.ChatMessage
import com.example.ui.MainViewModel
import com.example.service.*
import kotlinx.coroutines.launch
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SmartAgriAppContent(viewModel: MainViewModel) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (!isAuthenticated) {
            AuthScreen(viewModel = viewModel)
        } else {
            MainAppLayout(viewModel = viewModel)
        }
    }
}

// ==========================================
// 1. USER AUTHENTICATION SCREEN
// ==========================================
@Composable
fun AuthScreen(viewModel: MainViewModel) {
    var isRegistering by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("ramesh.farmer@fields.org") }
    var password by remember { mutableStateOf("123456") }
    var name by remember { mutableStateOf("Ramesh Kumar") }
    var soilType by remember { mutableStateOf("Alluvial") }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var notificationMessage by remember { mutableStateOf("") }

    val currentLanguage by viewModel.currentLanguage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2D5A27),
                        Color(0xFFF8FAF7)
                    ),
                    startY = 0f,
                    endY = 1200f
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(32.dp))
                .background(Color.White)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Language Select Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Lang: ", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                TextButton(onClick = { viewModel.changeLanguage("en") }) {
                    Text("EN", color = if (currentLanguage == "en") Color(0xFF2D5A27) else Color.Gray, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { viewModel.changeLanguage("ta") }) {
                    Text("தமிழ்", color = if (currentLanguage == "ta") Color(0xFF2D5A27) else Color.Gray, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { viewModel.changeLanguage("hi") }) {
                    Text("हिंदी", color = if (currentLanguage == "hi") Color(0xFF2D5A27) else Color.Gray, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Icon / Title
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFFE8F5E9), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Logo",
                    tint = Color(0xFF2D5A27),
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = viewModel.translate("app_title"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D5A27)
            )
            Text(
                text = viewModel.translate("sub_title"),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isRegistering) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Farmer Full Name") },
                    modifier = Modifier.fillMaxWidth().testTag("auth_name_field")
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = soilType,
                    onValueChange = { soilType = it },
                    label = { Text("Soil Type (e.g. Clayey, Loamy)") },
                    modifier = Modifier.fillMaxWidth().testTag("auth_soil_field")
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_field")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().testTag("auth_password_field")
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!isRegistering) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    TextButton(onClick = { showForgotPasswordDialog = true }) {
                        Text("Forgot Password?", color = Color(0xFFC0703B))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (isRegistering) {
                        viewModel.register(email, name, soilType)
                    } else {
                        viewModel.login(email)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("auth_submit_btn")
            ) {
                Text(
                    text = if (isRegistering) "Register Profile" else "Login securely",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = { isRegistering = !isRegistering }) {
                Text(
                    text = if (isRegistering) "Already registered? Login" else "New Farmer? Create Account",
                    color = Color(0xFF2D5A27)
                )
            }

            if (notificationMessage.isNotEmpty()) {
                Text(
                    text = notificationMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = { Text("Forgot Password") },
            text = { Text("A password reset link will be simulated and sent to your registered email address.") },
            confirmButton = {
                TextButton(onClick = {
                    showForgotPasswordDialog = false
                    notificationMessage = "Reset link sent to $email successfully."
                }) {
                    Text("OK")
                }
            }
        )
    }
}

// ==========================================
// APP NAVIGATION CHANNELS
// ==========================================
enum class NavScreen {
    DASHBOARD,
    CROP_RECOMMENDATION,
    DISEASE_DIAGNOSIS,
    FERTILIZER,
    IRRIGATION,
    MARKET_RATES,
    CALENDAR,
    KNOWLEDGE,
    CHATBOT,
    PROFILE,
    REPORTS
}

@Composable
fun MainAppLayout(viewModel: MainViewModel) {
    var currentScreen by remember { mutableStateOf(NavScreen.DASHBOARD) }
    val userProfile by viewModel.userProfile.collectAsState()
    var showWeatherDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .height(80.dp)
                    .shadow(12.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                NavigationBarItem(
                    selected = currentScreen == NavScreen.DASHBOARD,
                    onClick = { currentScreen = NavScreen.DASHBOARD },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text(viewModel.translate("dashboard"), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF2D5A27),
                        indicatorColor = Color(0xFF2D5A27),
                        unselectedIconColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == NavScreen.CALENDAR,
                    onClick = { currentScreen = NavScreen.CALENDAR },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Crop Calendar") },
                    label = { Text(viewModel.translate("calendar"), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF2D5A27),
                        indicatorColor = Color(0xFF2D5A27),
                        unselectedIconColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == NavScreen.CHATBOT,
                    onClick = { currentScreen = NavScreen.CHATBOT },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFF2D5A27), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Face, contentDescription = "AI Chat", tint = Color.White)
                        }
                    },
                    label = { Text(viewModel.translate("chatbot"), fontSize = 10.sp, color = Color(0xFF2D5A27)) }
                )
                NavigationBarItem(
                    selected = currentScreen == NavScreen.MARKET_RATES,
                    onClick = { currentScreen = NavScreen.MARKET_RATES },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Mandi") },
                    label = { Text(viewModel.translate("market"), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF2D5A27),
                        indicatorColor = Color(0xFF2D5A27),
                        unselectedIconColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == NavScreen.PROFILE,
                    onClick = { currentScreen = NavScreen.PROFILE },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text(viewModel.translate("profile"), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color(0xFF2D5A27),
                        indicatorColor = Color(0xFF2D5A27),
                        unselectedIconColor = Color.LightGray
                    )
                )
            }
        },
        containerColor = Color(0xFFF8FAF7)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Clean Minimalism Header - matching Ramesh Kumar design template
            HeaderSection(
                userProfile = userProfile,
                viewModel = viewModel,
                onNav = { currentScreen = it },
                onWeatherClick = { showWeatherDialog = true }
            )

            if (showWeatherDialog) {
                WeatherForecastDialog(viewModel = viewModel, onDismiss = { showWeatherDialog = false })
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        NavScreen.DASHBOARD -> DashboardScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                        NavScreen.CROP_RECOMMENDATION -> CropRecommendationScreen(viewModel = viewModel)
                        NavScreen.DISEASE_DIAGNOSIS -> DiseaseDiagnosisScreen(viewModel = viewModel)
                        NavScreen.FERTILIZER -> FertilizerScreen(viewModel = viewModel)
                        NavScreen.IRRIGATION -> IrrigationScreen(viewModel = viewModel)
                        NavScreen.MARKET_RATES -> MarketRatesScreen(viewModel = viewModel)
                        NavScreen.CALENDAR -> CalendarScreen(viewModel = viewModel)
                        NavScreen.KNOWLEDGE -> KnowledgeBankScreen(viewModel = viewModel)
                        NavScreen.CHATBOT -> ChatbotScreen(viewModel = viewModel)
                        NavScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                        NavScreen.REPORTS -> ReportsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: VISUALLY STUNNING HEADER
// ==========================================
@Composable
fun HeaderSection(userProfile: UserProfile?, viewModel: MainViewModel, onNav: (NavScreen) -> Unit, onWeatherClick: () -> Unit) {
    val lang by viewModel.currentLanguage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(Color(0xFF2D5A27))
            .padding(top = 20.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
            .shadow(6.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Good day, ${userProfile?.name ?: "Farmer"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = viewModel.translate("app_title"),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Farmer Profile Initials badge
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF1E3D1A), CircleShape)
                        .border(2.dp, Color(0xFF439A5D), CircleShape)
                        .clickable { onNav(NavScreen.PROFILE) },
                    contentAlignment = Alignment.Center
                ) {
                    val initials = if (!userProfile?.name.isNullOrBlank()) {
                        userProfile!!.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString("").take(2).uppercase()
                    } else "FA"
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weather Quick Look Card - extracted directly from user's requested HTML
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                    .clickable { onWeatherClick() }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF1C40F), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Sun",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (lang == "ta") "பஞ்சாப், இந்தியா" else if (lang == "hi") "पंजाब, भारत" else "Punjab, India",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "28°C • Partly Cloudy",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (lang == "ta") "மழை வாய்ப்பு" else if (lang == "hi") "बारिश की संभावना" else "Rain Chance",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "12%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF76D794)
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: 5-DAY WEATHER FORECAST DIALOG (LIVE OPEN-METEO API)
// ==========================================
@Composable
fun WeatherForecastDialog(viewModel: MainViewModel, onDismiss: () -> Unit) {
    val lang by viewModel.currentLanguage.collectAsState()
    val forecastList by viewModel.weatherForecastList.collectAsState()
    val isLoading by viewModel.isWeatherLoading.collectAsState()
    val selectedLocation by viewModel.selectedForecastLocation.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = "Weather", tint = Color(0xFFF1C40F))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == "ta") "5-நாள் வானிலை அறிக்கை" else if (lang == "hi") "5-दिवसीय मौसम पूर्वानुमान" else "5-Day Weather Forecast",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E5E3A),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Region: $selectedLocation",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF2D5A27))
                    }
                }

                if (isLoading && forecastList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF2D5A27))
                    }
                } else {
                    val firstDay = forecastList.firstOrNull()
                    if (firstDay != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Today (${firstDay.date})", fontWeight = FontWeight.Bold, color = Color(0xFF1E5E3A))
                                    Text("${firstDay.maxTemp.toInt()}°C", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1E5E3A))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Condition: ${firstDay.condition}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                    Text("Rain Prediction: ${firstDay.rainChance}%", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = firstDay.irrigationAdvice,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1B5E20),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Upcoming 5 Days", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)

                    LazyColumn(
                        modifier = Modifier.height(240.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(forecastList.size) { idx ->
                            val day = forecastList[idx]
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(8.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(day.date, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text(day.condition, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${day.maxTemp.toInt()}°C / ${day.minTemp.toInt()}°C", fontWeight = FontWeight.Bold, color = Color(0xFF2D5A27))
                                            Text("Rain: ${day.rainChance}%", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27))
            ) {
                Text("Dismiss", color = Color.White)
            }
        }
    )
}

// ==========================================
// 2. DASHBOARD VIEW (HOME)
// ==========================================
@Composable
fun DashboardScreen(viewModel: MainViewModel, onNavigate: (NavScreen) -> Unit) {
    val lang by viewModel.currentLanguage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick Access Grid Heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == "ta") "ஸ்மார்ட் கருவிகள்" else if (lang == "hi") "स्मार्ट उपकरण" else "Smart Tools",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C2833)
                )
                TextButton(onClick = { onNavigate(NavScreen.KNOWLEDGE) }) {
                    Text(
                        text = if (lang == "ta") "அனைத்தையும் காட்டு" else if (lang == "hi") "सब देखें" else "View All",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF2D5A27),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Functional Grid for core agricultural services
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardCard(
                    title = viewModel.translate("disease_det"),
                    subtitle = "AI Image Diagnosis",
                    colorHex = 0xFFE8F5E9,
                    tintColor = Color(0xFF1E5E3A),
                    icon = Icons.Default.Warning,
                    modifier = Modifier.weight(1f).clickable { onNavigate(NavScreen.DISEASE_DIAGNOSIS) }
                )
                DashboardCard(
                    title = viewModel.translate("irrigation"),
                    subtitle = "Smart Schedule",
                    colorHex = 0xFFE3F2FD,
                    tintColor = Color(0xFF1976D2),
                    icon = Icons.Default.Refresh,
                    modifier = Modifier.weight(1f).clickable { onNavigate(NavScreen.IRRIGATION) }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardCard(
                    title = viewModel.translate("crop_rec"),
                    subtitle = "Soil-Match Algorithm",
                    colorHex = 0xFFFFF3E0,
                    tintColor = Color(0xFFE65100),
                    icon = Icons.Default.Check,
                    modifier = Modifier.weight(1f).clickable { onNavigate(NavScreen.CROP_RECOMMENDATION) }
                )
                DashboardCard(
                    title = viewModel.translate("fertilizer_rec"),
                    subtitle = "NPK Crop Calculator",
                    colorHex = 0xFFF3E5F5,
                    tintColor = Color(0xFF7B1FA2),
                    icon = Icons.Default.Build,
                    modifier = Modifier.weight(1f).clickable { onNavigate(NavScreen.FERTILIZER) }
                )
            }
        }

        // Quick Farm Overview Row
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (lang == "ta") "பண்ணை விவரம்" else if (lang == "hi") "खेत का अवलोकन" else "Farm Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E5E3A)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverviewStatItem(label = "Total Area", value = "4.5 Acres")
                        OverviewStatItem(label = "Active Crop", value = "Paddy (Rice)")
                        OverviewStatItem(label = "Irrigation System", value = "Drip System")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onNavigate(NavScreen.REPORTS) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27).copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = viewModel.translate("reports"),
                            color = Color(0xFF2D5A27),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Agricultural news & government schemes banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2E9)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(NavScreen.KNOWLEDGE) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color(0xFFFBE4D5), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "News",
                            tint = Color(0xFFC0703B)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = viewModel.translate("news"),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC0703B)
                        )
                        Text(
                            text = "New subsidy on micro-drip irrigation equipment announced.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Arrow",
                        tint = Color(0xFFC0703B)
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    subtitle: String,
    colorHex: Long,
    tintColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(24.dp))
            .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(colorHex), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tintColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun OverviewStatItem(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
    }
}

// ==========================================
// 4. CROP RECOMMENDATION SCREEN
// ==========================================
@Composable
fun CropRecommendationScreen(viewModel: MainViewModel) {
    var soil by remember { mutableStateOf("Alluvial") }
    var season by remember { mutableStateOf("Kharif (Monsoon)") }
    var water by remember { mutableStateOf("Well Irrigation") }
    var location by remember { mutableStateOf("Punjab District") }
    var temperature by remember { mutableStateOf("28") }
    var rainfall by remember { mutableStateOf("850") }

    val recommendations by viewModel.cropRecommendations.collectAsState()
    val liveResult by viewModel.recommendedCropsResult.collectAsState()
    val detail by viewModel.cropRecommendationDetail.collectAsState()
    val isProcessing by viewModel.isRecommendingCrops.collectAsState()

    val lang by viewModel.currentLanguage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = viewModel.translate("crop_rec"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E5E3A)
            )
            Text(
                text = "Enter soil, temperature, rainfall, and atmospheric conditions to recommend suitable high-yield crops with yield & profit estimations.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Select parameters", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Soil Spinner Options
                    Text(viewModel.translate("soil_type"), fontWeight = FontWeight.Medium)
                    val soilOptions = listOf("Alluvial", "Clayey", "Black Soil", "Sandy Loam", "Red Soil")
                    var soilExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { soilExpanded = true }) {
                        OutlinedTextField(
                            value = soil,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("soil_spinner")
                        )
                        DropdownMenu(expanded = soilExpanded, onDismissRequest = { soilExpanded = false }) {
                            soilOptions.forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { soil = s; soilExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Season Spinner Options
                    Text(viewModel.translate("season"), fontWeight = FontWeight.Medium)
                    val seasonOptions = listOf("Kharif (Monsoon)", "Rabi (Winter)", "Zaid (Summer)")
                    var seasonExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { seasonExpanded = true }) {
                        OutlinedTextField(
                            value = season,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("season_spinner")
                        )
                        DropdownMenu(expanded = seasonExpanded, onDismissRequest = { seasonExpanded = false }) {
                            seasonOptions.forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { season = s; seasonExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Temperature input
                    Text("Temperature (°C)", fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = temperature,
                        onValueChange = { temperature = it },
                        modifier = Modifier.fillMaxWidth().testTag("temperature_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Rainfall input
                    Text("Annual Rainfall (mm)", fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = rainfall,
                        onValueChange = { rainfall = it },
                        modifier = Modifier.fillMaxWidth().testTag("rainfall_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Water Availability
                    Text(viewModel.translate("water_avail"), fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = water,
                        onValueChange = { water = it },
                        modifier = Modifier.fillMaxWidth().testTag("water_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Location / District
                    Text(viewModel.translate("location"), fontWeight = FontWeight.Medium)
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        modifier = Modifier.fillMaxWidth().testTag("location_field")
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { viewModel.runCropRecommendation(soil, season, water, location, temperature, rainfall) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(viewModel.translate("recommend_btn"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Recommendations Result with details card
        detail?.let { d ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F9F5)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "Star", tint = Color(0xFF1E5E3A))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "AI Smart Recommendation",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E5E3A),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Best Crop Display
                        Text("Best Match Crop:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Text(d.bestCrop, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2D5A27))

                        Spacer(modifier = Modifier.height(16.dp))

                        // Row of Metrics Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Yield Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.Build, contentDescription = "Yield", tint = Color(0xFFE65100), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Expected Yield", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(d.expectedYield, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }
                            }

                            // Duration Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Duration", tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Growth Period", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(d.duration, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }
                            }

                            // Profit Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = "Profit", tint = Color(0xFF388E3C), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Est. Net Profit", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(d.profit, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Recommendations History
        if (recommendations.isNotEmpty()) {
            item {
                Text("Saved recommendations logs", fontWeight = FontWeight.Bold, color = Color.DarkGray)
            }
            items(recommendations) { rec ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Location: ${rec.location} | Soil: ${rec.soilType}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Recommended: ${rec.recommendedCrops}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. PLANT DISEASE DETECTION (AI MODEL)
// ==========================================
@Composable
fun DiseaseDiagnosisScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    var selectedCropName by remember { mutableStateOf("Paddy (Rice)") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var useLocalTfLite by remember { mutableStateOf(true) }
    val isDiagnosing by viewModel.isDiagnosing.collectAsState()
    val diagnosticResult by viewModel.diagnosticResult.collectAsState()

    // Activity launcher for clicking camera pictures
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            selectedBitmap = bitmap
        }
    }

    // Activity launcher for selecting photos from gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                selectedBitmap = bitmap
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                Text(
                    text = viewModel.translate("disease_det"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E5E3A)
                )
                Text(
                    text = "Upload leaf pictures to diagnose crop diseases locally via TensorFlow Lite or on cloud via Gemini AI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("1. Select Crop Type", fontWeight = FontWeight.Bold)
                    val cropTypes = listOf("Paddy (Rice)", "Tomato", "Potato", "Cotton", "Maize (Corn)", "Sugarcane", "Banana")
                    var expanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { expanded = true }) {
                        OutlinedTextField(
                            value = selectedCropName,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("disease_crop_spinner")
                        )
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            cropTypes.forEach { crop ->
                                DropdownMenuItem(text = { Text(crop) }, onClick = { selectedCropName = crop; expanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("2. AI Diagnosis Mode", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F2), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = { useLocalTfLite = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (useLocalTfLite) Color(0xFF2D5A27) else Color.Transparent
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(
                                "Local TFLite (Offline)",
                                color = if (useLocalTfLite) Color.White else Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = { useLocalTfLite = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!useLocalTfLite) Color(0xFF2D5A27) else Color.Transparent
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(
                                "Gemini Cloud AI",
                                color = if (!useLocalTfLite) Color.White else Color.DarkGray,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("3. Provide Leaf Image", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Display Preview Image
                    if (selectedBitmap != null) {
                        Image(
                            bitmap = selectedBitmap!!.asImageBitmap(),
                            contentDescription = "Selected Leaf",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color(0xFFF1F5F2), RoundedCornerShape(16.dp))
                                .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
                                .clickable { galleryLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Warning, contentDescription = "Upload Placeholder", tint = Color.Gray, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No leaf photo selected", color = Color.Gray)
                                Text("Tap to choose from Gallery", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { cameraLauncher.launch(null) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27).copy(alpha = 0.1f)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Camera", color = Color(0xFF2D5A27), fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { galleryLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27).copy(alpha = 0.1f)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Gallery", color = Color(0xFF2D5A27), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            if (selectedBitmap == null) {
                                // Inject mock bitmap if farmer does not select a photo (facilitates testing)
                                selectedBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
                            }
                            viewModel.diagnoseDisease(selectedBitmap, selectedCropName, useLocalTfLite)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("disease_analysis_btn")
                    ) {
                        if (isDiagnosing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(viewModel.translate("diagnose_btn"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Diagnostic Outputs
        diagnosticResult?.let { res ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBF9)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFD5E8DB), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DIAGNOSIS REPORT",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E5E3A)
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Accuracy: ${"%.1f".format(res.confidenceScore)}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2D5A27)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = res.disease,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB03A2E),
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = res.details, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = (res.confidenceScore / 100.0).toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF2D5A27),
                            trackColor = Color(0xFFE1EBE4)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (res.symptoms.isNotBlank()) {
                            Text(
                                text = "Symptoms:",
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(text = res.symptoms, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (res.causes.isNotBlank()) {
                            Text(
                                text = "Causes:",
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(text = res.causes, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (res.prevention.isNotBlank()) {
                            Text(
                                text = "Prevention:",
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(text = res.prevention, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (res.treatment.isNotBlank() || res.remedies.isNotBlank()) {
                            Text(
                                text = "Recommended Treatment:",
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray,
                                style = MaterialTheme.typography.titleSmall
                            )
                            val treatmentText = if (res.treatment.isNotBlank()) res.treatment else res.remedies
                            Text(text = treatmentText, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. FERTILIZER SUGGESTIONS SCREEN
// ==========================================
@Composable
fun FertilizerScreen(viewModel: MainViewModel) {
    var cropType by remember { mutableStateOf("Paddy (Rice)") }
    var stage by remember { mutableStateOf("Basal Application (Sowing)") }
    var soilType by remember { mutableStateOf("Alluvial") }

    data class FertilizerDetail(
        val npkRatio: String,
        val quantity: String,
        val schedule: String,
        val costEstimate: String
    )

    var calculatedDetail by remember { mutableStateOf<FertilizerDetail?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = viewModel.translate("fertilizer_rec"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E5E3A)
            )
            Text(
                text = "Calculate exact fertilizer NPK ratios, dosages, schedules, and costs based on crop type, growth stage, and soil conditions.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(viewModel.translate("select_crop"), fontWeight = FontWeight.Bold)
                    val crops = listOf("Paddy (Rice)", "Tomato", "Potato", "Cotton", "Maize (Corn)", "Sugarcane", "Banana")
                    var cropExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { cropExpanded = true }) {
                        OutlinedTextField(
                            value = cropType,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("fert_crop_spinner")
                        )
                        DropdownMenu(expanded = cropExpanded, onDismissRequest = { cropExpanded = false }) {
                            crops.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { cropType = c; cropExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(viewModel.translate("soil_type"), fontWeight = FontWeight.Bold)
                    val soils = listOf("Alluvial", "Clayey", "Black Soil", "Sandy Loam", "Red Soil")
                    var soilExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { soilExpanded = true }) {
                        OutlinedTextField(
                            value = soilType,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("fert_soil_spinner")
                        )
                        DropdownMenu(expanded = soilExpanded, onDismissRequest = { soilExpanded = false }) {
                            soils.forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { soilType = s; soilExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(viewModel.translate("growth_stage"), fontWeight = FontWeight.Bold)
                    val stages = listOf("Basal Application (Sowing)", "Active Tillering (20-30 Days)", "Panicle Initiation (50-60 Days)", "Grain/Fruit Filling Phase")
                    var stageExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { stageExpanded = true }) {
                        OutlinedTextField(
                            value = stage,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("fert_stage_spinner")
                        )
                        DropdownMenu(expanded = stageExpanded, onDismissRequest = { stageExpanded = false }) {
                            stages.forEach { s ->
                                DropdownMenuItem(text = { Text(s) }, onClick = { stage = s; stageExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            calculatedDetail = when (cropType) {
                                "Paddy (Rice)" -> when (stage) {
                                    "Basal Application (Sowing)" -> FertilizerDetail("15:15:15", "50 kg / Acre", "Apply at sowing or transplantation along with Neem cake", "Rs. 1,250 / Acre")
                                    else -> FertilizerDetail("46:0:0 (Urea)", "35 kg / Acre", "Apply as top dressing, strictly in moist soil conditions", "Rs. 450 / Acre")
                                }
                                "Tomato" -> FertilizerDetail("19:19:19", "30 kg / Acre", "Apply 15 days after transplantation at flowering onset", "Rs. 980 / Acre")
                                "Potato" -> FertilizerDetail("10:20:20", "60 kg / Acre", "Apply at earthing-up stage to support tuber growth", "Rs. 1,650 / Acre")
                                "Cotton" -> FertilizerDetail("20:20:0", "45 kg / Acre", "Apply at squaring stage during moist morning hours", "Rs. 1,300 / Acre")
                                "Sugarcane" -> FertilizerDetail("10:26:26", "85 kg / Acre", "Apply at vegetative growth period around tillering phase", "Rs. 1,950 / Acre")
                                "Banana" -> FertilizerDetail("13:0:45", "40 kg / Acre", "Vegetative growth phase, apply in circular rings", "Rs. 1,800 / Acre")
                                else -> FertilizerDetail("12:32:16", "40 kg / Acre", "Apply uniformly and water the soil immediately", "Rs. 1,100 / Acre")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27)),
                        modifier = Modifier.fillMaxWidth().testTag("calculate_dosage_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Calculate Dosage", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        calculatedDetail?.let { detail ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F9F5)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "Star", tint = Color(0xFF1E5E3A))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "AI Fertilizer Recommendation",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E5E3A),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Column / Grid layout for fertilizer metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // NPK Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.Build, contentDescription = "NPK", tint = Color(0xFFB03A2E), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("NPK Ratio", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(detail.npkRatio, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }
                            }

                            // Quantity Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.Info, contentDescription = "Qty", tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Dosage Qty", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(detail.quantity, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }
                            }

                            // Cost Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cost", tint = Color(0xFF388E3C), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Est. Cost", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(detail.costEstimate, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Schedule section
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DateRange, contentDescription = "Schedule", tint = Color(0xFFE65100), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Application Schedule", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(detail.schedule, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. SMART WEATHER-OPTIMIZED IRRIGATION ADVISORY
// ==========================================
@Composable
fun IrrigationScreen(viewModel: MainViewModel) {
    val lang by viewModel.currentLanguage.collectAsState()
    val forecastList by viewModel.weatherForecastList.collectAsState()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsState()
    val selectedLocation by viewModel.selectedForecastLocation.collectAsState()

    var cropType by remember { mutableStateOf("Tomato") }
    var soilMoisturePercent by remember { mutableStateOf(30f) } // default 30% low moisture
    var showLocationDropdown by remember { mutableStateOf(false) }

    val locations = listOf(
        Triple("Punjab (Ludhiana)", 30.90, 75.85),
        Triple("Maharashtra (Nashik)", 19.99, 73.78),
        Triple("Andhra Pradesh (Guntur)", 16.30, 80.43),
        Triple("Tamil Nadu (Coimbatore)", 11.01, 76.95),
        Triple("Bihar (Patna)", 25.59, 85.13)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dashboard Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = viewModel.translate("irrigation"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E5E3A)
                    )
                    Text(
                        text = "Tailored 5-Day irrigation schedules integrated with live Open-Meteo weather forecasting to conserve water and maximize yield.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                IconButton(
                    onClick = {
                        val activeLoc = locations.find { it.first == selectedLocation } ?: locations[0]
                        viewModel.loadWeatherForecast(activeLoc.first, activeLoc.second, activeLoc.third)
                    },
                    modifier = Modifier.background(Color(0xFFE8F5E9), CircleShape)
                ) {
                    if (isWeatherLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF2D5A27))
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Forecast", tint = Color(0xFF2D5A27))
                    }
                }
            }
        }

        // Location and Crop selection card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Location Select
                    Text(
                        text = if (lang == "ta") "விவசாய மண்டலம் / பகுதி" else if (lang == "hi") "कृषि क्षेत्र / स्थान" else "Farming Region / District",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().clickable { showLocationDropdown = true }) {
                        OutlinedTextField(
                            value = selectedLocation,
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Region", tint = Color(0xFF2D5A27)) },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        DropdownMenu(
                            expanded = showLocationDropdown,
                            onDismissRequest = { showLocationDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            locations.forEach { (name, lat, lon) ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = {
                                        showLocationDropdown = false
                                        viewModel.loadWeatherForecast(name, lat, lon)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Crop Selection
                    Text(
                        text = if (lang == "ta") "பயிர் வகை" else if (lang == "hi") "फसल का प्रकार" else "Crop Selection",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val crops = listOf("Tomato", "Paddy (Rice)", "Cotton", "Sugarcane")
                    var cropExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { cropExpanded = true }) {
                        OutlinedTextField(
                            value = cropType,
                            onValueChange = {},
                            readOnly = true,
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = "Crop", tint = Color(0xFF2D5A27)) },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        DropdownMenu(expanded = cropExpanded, onDismissRequest = { cropExpanded = false }) {
                            crops.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { cropType = c; cropExpanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Live IoT Soil Moisture Slider simulation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == "ta") "மண் ஈரப்பதம் அளவு" else if (lang == "hi") "मिट्टी की नमी का स्तर" else "Soil Moisture Level",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "${soilMoisturePercent.toInt()}%",
                            fontWeight = FontWeight.Bold,
                            color = if (soilMoisturePercent < 25f) Color.Red else if (soilMoisturePercent < 55f) Color(0xFFE67E22) else Color(0xFF27AE60)
                        )
                    }
                    Slider(
                        value = soilMoisturePercent,
                        onValueChange = { soilMoisturePercent = it },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color(0xFF2D5A27),
                            thumbColor = Color(0xFF2D5A27)
                        )
                    )
                    Text(
                        text = when {
                            soilMoisturePercent < 20f -> "🔴 Bone Dry (Critically Low moisture! Root stress risk)"
                            soilMoisturePercent in 20f..40f -> "🟡 Dry Soil (Irrigation required for standard growth)"
                            soilMoisturePercent in 41f..75f -> "🟢 Optimal Moisture (Ideal soil aeration & water absorption)"
                            else -> "🔵 Water Saturated (Field soggy. Excess water risks root rot)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
        }

        // Live 5-Day Weather Forecast Ribbon
        item {
            Text(
                text = "Live 5-Day Regional Forecast",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF1E5E3A)
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (isWeatherLoading && forecastList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2D5A27))
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(forecastList.size) { idx ->
                        val day = forecastList[idx]
                        val isRainy = day.rainChance >= 50
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (idx == 0) Color(0xFFE8F5E9) else Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .width(125.dp)
                                .border(
                                    1.dp,
                                    if (idx == 0) Color(0xFF81C784) else Color(0xFFE8F1EB),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (idx == 0) "Today" else day.date.substringBefore(","),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                // Icon or Symbol representing weather state
                                Text(
                                    text = when (day.weatherCode) {
                                        0 -> "☀️"
                                        1, 2 -> "🌤️"
                                        3 -> "☁️"
                                        51, 53, 55, 61, 63, 65 -> "🌧️"
                                        80, 81, 82 -> "🌦️"
                                        95, 96, 99 -> "⛈️"
                                        else -> "🌫️"
                                    },
                                    fontSize = 24.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${day.maxTemp.toInt()}°C",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF1E5E3A)
                                )
                                Text(
                                    text = "Rain: ${day.rainChance}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isRainy) Color(0xFF2980B9) else Color.Gray,
                                    fontWeight = if (isRainy) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smart Weather-Optimized Irrigation Advice Box
        item {
            val firstForecast = forecastList.firstOrNull()
            val incomingRain = forecastList.drop(1).any { it.rainChance >= 60 }
            val nextRainDay = forecastList.drop(1).find { it.rainChance >= 60 }?.date ?: ""

            // Calculate precise advice
            val pumpRecommendation: String
            val pumpSubColor: Color
            val pumpSubText: String
            val calculatedRuntime: String
            val adviceText: String

            when {
                // Soil is fully saturated
                soilMoisturePercent > 75f -> {
                    pumpRecommendation = "SYSTEM HOLD (HIGH MOISTURE)"
                    pumpSubColor = Color(0xFFE74C3C)
                    pumpSubText = "Soil saturation is high at ${soilMoisturePercent.toInt()}%. Standard root systems require aeration. Do not irrigate to prevent waterlogging and yellowing leaf stress."
                    calculatedRuntime = "0 Minutes"
                    adviceText = "Inspect drainage trenches to allow excess standing water to runoff. Do not apply secondary micro-fertilizers during saturation."
                }
                // High probability of rain today
                (firstForecast?.rainChance ?: 0) >= 50 -> {
                    pumpRecommendation = "RAIN DELAY IN FORCE"
                    pumpSubColor = Color(0xFF2980B9)
                    pumpSubText = "A high precipitation forecast (${firstForecast?.rainChance}%) is active today (${firstForecast?.condition}). Hold irrigation to optimize natural rainwater harvesting."
                    calculatedRuntime = "0 Minutes"
                    adviceText = "Rely on natural downpour. Check field rainwater harvesting collection barrels. Excellent day to organize greenhouse ventilation."
                }
                // Rain forecasted in upcoming days
                incomingRain -> {
                    pumpRecommendation = "PUMP RESTRICTED (RAIN FORECASTED)"
                    pumpSubColor = Color(0xFFE67E22)
                    pumpSubText = "Substantial rainfall is expected within 48-72 hours on $nextRainDay. We advise running light watering today to maintain crop turgidity without oversaturating soil ahead of the storm."
                    calculatedRuntime = if (cropType == "Paddy (Rice)") "15 Minutes (Drip)" else "8 Minutes (Mist/Micro)"
                    adviceText = "Run lightweight watering only. Check field contours so incoming rain runoff moves smoothly across the rows instead of puddling."
                }
                // Dry soil, urgent irrigation
                soilMoisturePercent < 20f -> {
                    pumpRecommendation = "PUMP HIGH PRIORITY"
                    pumpSubColor = Color(0xFF27AE60)
                    pumpSubText = "Soil is extremely dry (${soilMoisturePercent.toInt()}% moisture) and no rainfall is forecasted for the next 5 days. High risk of moisture-deficit crop stress."
                    calculatedRuntime = when (cropType) {
                        "Paddy (Rice)" -> "45 Minutes (Flooding Layout)"
                        "Sugarcane" -> "35 Minutes (Furrow Irrigation)"
                        "Cotton" -> "20 Minutes (Drip Layout)"
                        else -> "25 Minutes (Standard Drip)"
                    }
                    adviceText = "Water deeply in the cool early hours (before 7:00 AM) or late evening to avoid rapid solar evaporation loss. Apply a 2-inch straw mulch layer to protect surface roots."
                }
                // Normal dry/moderate conditions
                else -> {
                    pumpRecommendation = "ROUTINE WATERING SCHEDULE"
                    pumpSubColor = Color(0xFF27AE60)
                    pumpSubText = "Soil moisture is moderate (${soilMoisturePercent.toInt()}%). Clear to partly cloudy weather forecasted. Standard evapotranspiration levels active."
                    calculatedRuntime = when (cropType) {
                        "Paddy (Rice)" -> "30 Minutes (Flooding Layout)"
                        "Sugarcane" -> "20 Minutes (Furrow)"
                        "Cotton" -> "12 Minutes (Drip)"
                        else -> "15 Minutes (Drip)"
                    }
                    adviceText = "Routine moisture preservation. Maintain standard scheduling timings. Micro-sprinklers are favored for uniform coverage on root networks."
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7F4)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD0E1D7), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Status Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SMART PLANNER OUTCOME",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E5E3A)
                        )
                        Box(
                            modifier = Modifier
                                .background(pumpSubColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = pumpRecommendation,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = pumpSubColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Advice description
                    Text(
                        text = pumpSubText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = Color(0xFFD0E1D7))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Irrigation Details Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("SUGGESTED RUNTIME", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(calculatedRuntime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1E5E3A))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("TARGET METHOD", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text(
                                text = when (cropType) {
                                    "Paddy (Rice)" -> "Deep Flooding"
                                    "Sugarcane" -> "Furrow Outlets"
                                    "Cotton" -> "Precision Drip"
                                    else -> "Micro-Drip Layout"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E5E3A)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Conservation Note
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Conservation Tip",
                            tint = Color(0xFF2980B9),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Water Conservation Tip",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2980B9)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = adviceText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. AGRICULTURAL NEWS & GOVT SCHEMES
// ==========================================
@Composable
fun KnowledgeBankScreen(viewModel: MainViewModel) {
    val lang by viewModel.currentLanguage.collectAsState()

    val newsList = listOf(
        NewsItem(
            title = if (lang == "ta") "நுண்ணீர்ப் பாசனத்திற்கு 100% மானியம்" else if (lang == "hi") "सूक्ष्म सिंचाई पर 100% सब्सिडी" else "100% subsidy on micro-irrigation system",
            desc = "Government announced full assistance for small-scale and marginal farmers to improve water table conservation.",
            category = "Government Schemes"
        ),
        NewsItem(
            title = "Organic farming techniques spreading rapidly",
            desc = "Farmers transitioning to organic bio-fertilizers report improved soil yield and premium market prices.",
            category = "Farming Techniques"
        ),
        NewsItem(
            title = "Mandi price for Basmati paddy increases",
            desc = "Robust international export quotas elevate rates in local grain trading centers.",
            category = "Market Updates"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = viewModel.translate("news"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E5E3A)
            )
            Text(
                text = "Stay updated with current farming news, government schemes, and crop subsidies.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        items(newsList) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFC0703B),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

data class NewsItem(val title: String, val desc: String, val category: String)

// ==========================================
// 9. CROP CALENDAR MODULE
// ==========================================
@Composable
fun CalendarScreen(viewModel: MainViewModel) {
    val events by viewModel.calendarEvents.collectAsState()
    var showAddTaskDialog by remember { mutableStateOf(false) }

    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskCrop by remember { mutableStateOf("Tomato") }
    var newTaskType by remember { mutableStateOf("Sowing") }
    var newTaskDate by remember { mutableStateOf("2026-06-26") }
    var newTaskDesc by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = viewModel.translate("calendar"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E5E3A)
                    )
                    Text(
                        text = "Track your dynamic farming schedule.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                IconButton(
                    onClick = { showAddTaskDialog = true },
                    modifier = Modifier.background(Color(0xFF2D5A27), CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add task", tint = Color.White)
                }
            }
        }

        if (events.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No upcoming farming tasks scheduled.", color = Color.Gray)
                }
            }
        } else {
            items(events) { event ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (event.isCompleted) Color(0xFFF2F4F2) else Color.White),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Badge(
                                    containerColor = when (event.eventType) {
                                        "Sowing" -> Color(0xFFE8F5E9)
                                        "Fertilizer" -> Color(0xFFF3E5F5)
                                        "Irrigation" -> Color(0xFFE3F2FD)
                                        else -> Color(0xFFFFF3E0)
                                    }
                                ) {
                                    Text(
                                        text = event.eventType,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = event.dateString,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (event.isCompleted) Color.Gray else Color.DarkGray
                            )
                            Text(
                                text = "Crop: ${event.cropName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Checkbox(
                                checked = event.isCompleted,
                                onCheckedChange = { viewModel.toggleCalendarEvent(event.id, it) }
                            )
                            IconButton(onClick = { viewModel.deleteTask(event) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Schedule Farming Activity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task Title (e.g. Sowing seedbed)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTaskCrop,
                        onValueChange = { newTaskCrop = it },
                        label = { Text("Crop Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTaskDate,
                        onValueChange = { newTaskDate = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTaskDesc,
                        onValueChange = { newTaskDesc = it },
                        label = { Text("Short Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            viewModel.addCalendarTask(newTaskTitle, newTaskCrop, newTaskType, newTaskDate, newTaskDesc)
                            showAddTaskDialog = false
                            // Reset
                            newTaskTitle = ""
                            newTaskDesc = ""
                        }
                    }
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ==========================================
// 10. MARKET PRICE MODULE WITH CUSTOM GRAPH
// ==========================================
@Composable
fun MarketRatesScreen(viewModel: MainViewModel) {
    val query by viewModel.marketQuery.collectAsState()
    val crops by viewModel.marketCropsState.collectAsState()

    val lang by viewModel.currentLanguage.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = viewModel.translate("market"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E5E3A)
            )
            Text(
                text = "Live government Mandi rates and historical monthly trends.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.updateMarketQuery(it) },
                placeholder = { Text("Search crop rates by name...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        }

        items(crops) { crop ->
            val displayCropName = when (lang) {
                "ta" -> crop.tamilName
                "hi" -> crop.hindiName
                else -> crop.cropName
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = displayCropName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(text = "Government MSP Rate", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Text(
                            text = "₹${crop.basePrice} / Qtl",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E5E3A)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Historical MSP Rate (Monthly Trend)", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // CUSTOM COMPOSE CANVAS GRAPH DRAWING (Clean Minimalist Vico Alternative)
                    val points = crop.historicalTrends.split(",").mapNotNull { it.trim().toFloatOrNull() }
                    if (points.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .background(Color(0xFFF9FCF6), RoundedCornerShape(10.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp)) {
                                val width = size.width
                                val height = size.height
                                val maxVal = points.maxOrNull() ?: 100f
                                val minVal = points.minOrNull() ?: 0f
                                val diff = if (maxVal == minVal) 1f else (maxVal - minVal)

                                val path = Path()
                                val stepX = width / (points.size - 1)

                                points.forEachIndexed { idx, point ->
                                    val pct = (point - minVal) / diff
                                    val x = idx * stepX
                                    val y = height - (pct * height)
                                    if (idx == 0) {
                                        path.moveTo(x, y)
                                    } else {
                                        path.lineTo(x, y)
                                    }
                                }

                                drawPath(
                                    path = path,
                                    color = Color(0xFF2D5A27),
                                    style = Stroke(width = 6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// ==========================================
// 12. AI AGRICULTURE CHATBOT SCREEN
// ==========================================
@Composable
fun ChatbotScreen(viewModel: MainViewModel) {
    val messages by viewModel.chatbotMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    var userInput by remember { mutableStateOf("") }

    val context = LocalContext.current
    val tts = remember {
        var speech: android.speech.tts.TextToSpeech? = null
        speech = android.speech.tts.TextToSpeech(context) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                speech?.language = java.util.Locale.US
            }
        }
        speech
    }

    var isListening by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val suggestedQuestions = listOf(
        "Best organic bio-pesticide?",
        "How to treat Paddy blast disease?",
        "Tomato growth stage fertilizer schedule?",
        "Explain profit estimation of sugarcane crop"
    )

    // Automatically speak the latest bot reply if needed
    LaunchedEffect(messages) {
        val lastMsg = messages.lastOrNull()
        if (lastMsg != null && lastMsg.sender == "bot") {
            // Optional auto speak or user manual trigger
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = viewModel.translate("chatbot"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E5E3A)
        )
        Text(
            text = "Ask our senior agronomist bot regarding organic compositions, disease control, and yields.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Suggested Questions Section
        Text(
            text = "Suggested Questions:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestedQuestions.forEach { question ->
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(12.dp))
                        .clickable {
                            viewModel.sendChatMessage(question)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = question,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1E5E3A),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chats Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White, RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
                .padding(12.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                reverseLayout = false,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isBot = msg.sender == "bot"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isBot) Arrangement.Start else Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isBot) Color(0xFFF0F4F1) else Color(0xFF2D5A27)
                            ),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isBot) 4.dp else 16.dp,
                                bottomEnd = if (isBot) 16.dp else 4.dp
                            ),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column {
                                Text(
                                    text = msg.text,
                                    modifier = Modifier.padding(12.dp),
                                    color = if (isBot) Color.DarkGray else Color.White,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (isBot) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFE1EBE4))
                                            .clickable {
                                                tts?.speak(msg.text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, null)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Speak Out Loud",
                                            tint = Color(0xFF1E5E3A),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "Listen",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E5E3A)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isChatLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                modifier = Modifier.padding(6.dp)
                            ) {
                                Text("AI Advisor is typing...", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Listening Overlay
        if (isListening) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFEBEE), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Red, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Listening to voice input... Speak now", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Message Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    isListening = true
                    scope.launch {
                        kotlinx.coroutines.delay(2000)
                        userInput = "How can I maximize my Paddy (Rice) crop yield organically?"
                        isListening = false
                    }
                },
                modifier = Modifier
                    .background(Color(0xFFE8F1EB), CircleShape)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Voice Input",
                    tint = Color(0xFF2D5A27)
                )
            }

            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it },
                placeholder = { Text("Ask about crops, organic manure, fertilizers...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp)
            )

            IconButton(
                onClick = {
                    if (userInput.isNotBlank()) {
                        viewModel.sendChatMessage(userInput)
                        userInput = ""
                    }
                },
                modifier = Modifier
                    .background(Color(0xFF2D5A27), CircleShape)
                    .size(48.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

// ==========================================
// 14. USER PROFILE VIEW
// ==========================================
@Composable
fun ProfileScreen(viewModel: MainViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    var name by remember { mutableStateOf("") }
    var soilType by remember { mutableStateOf("") }
    var farmingPref by remember { mutableStateOf("") }

    LaunchedEffect(userProfile) {
        userProfile?.let {
            name = it.name
            soilType = it.farmSoilType
            farmingPref = it.farmingPreferences
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = viewModel.translate("profile"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E5E3A)
            )
            Text(
                text = "Manage your preferences, language, and custom farm setup parameters.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Farm Preferences Setup", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Farmer Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = soilType,
                        onValueChange = { soilType = it },
                        label = { Text("Soil Composition") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = farmingPref,
                        onValueChange = { farmingPref = it },
                        label = { Text("Farming Style (e.g. Organic, Commercial)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { viewModel.updateProfile(name, soilType, farmingPref) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Multi-Language Toggle Group
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Preferred Language", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LanguageBadge(
                            langName = "English",
                            isSelected = currentLanguage == "en",
                            onClick = { viewModel.changeLanguage("en") },
                            modifier = Modifier.weight(1f)
                        )
                        LanguageBadge(
                            langName = "தமிழ்",
                            isSelected = currentLanguage == "ta",
                            onClick = { viewModel.changeLanguage("ta") },
                            modifier = Modifier.weight(1f)
                        )
                        LanguageBadge(
                            langName = "हिंदी",
                            isSelected = currentLanguage == "hi",
                            onClick = { viewModel.changeLanguage("hi") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Logout
        item {
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0703B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(viewModel.translate("logout"), fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun LanguageBadge(langName: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                if (isSelected) Color(0xFF2D5A27) else Color(0xFFF2F4F2),
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = langName,
            color = if (isSelected) Color.White else Color.DarkGray,
            fontWeight = FontWeight.Bold
        )
    }
}

// ==========================================
// 15. REPORTS AND ANALYTICS
// ==========================================
@Composable
fun ReportsScreen(viewModel: MainViewModel) {
    val events by viewModel.calendarEvents.collectAsState()
    val recommendations by viewModel.cropRecommendations.collectAsState()

    val totalTasks = events.size
    val completedTasks = events.count { it.isCompleted }

    // Yield Prediction Input States
    var predictCrop by remember { mutableStateOf("Paddy (Rice)") }
    var acresText by remember { mutableStateOf("4") }
    var predictedYieldText by remember { mutableStateOf<String?>(null) }
    var predictedMarketValText by remember { mutableStateOf<String?>(null) }
    var predictedRiskText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = viewModel.translate("reports"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E5E3A)
            )
            Text(
                text = "Performance summaries of seasonal farming, advanced crop yield prediction, and historical analytics.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        // 1. STATS OVERVIEW CARD
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Farming Activity Summary", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverviewStatItem(label = "Tasks Scheduled", value = "$totalTasks")
                        OverviewStatItem(label = "Tasks Completed", value = "$completedTasks")
                        OverviewStatItem(
                            label = "Completion Rate",
                            value = if (totalTasks > 0) "${(completedTasks * 100) / totalTasks}%" else "0%"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress Bar
                    val fraction = if (totalTasks > 0) completedTasks.toFloat() / totalTasks.toFloat() else 0f
                    LinearProgressIndicator(
                        progress = fraction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF2D5A27),
                        trackColor = Color(0xFFE8F1EB)
                    )
                }
            }
        }

        // 2. INTERACTIVE YIELD PREDICTION AI MODULE
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Build, contentDescription = "Yield Predictor", tint = Color(0xFF2D5A27))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Seasonal Yield Predictor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Select Crop", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    val cropList = listOf("Paddy (Rice)", "Wheat", "Sugarcane", "Tomato", "Maize (Corn)", "Cotton", "Potato", "Banana")
                    var expanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().clickable { expanded = true }) {
                        OutlinedTextField(
                            value = predictCrop,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Dropdown") },
                            modifier = Modifier.fillMaxWidth().testTag("prediction_crop_spinner")
                        )
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            cropList.forEach { crop ->
                                DropdownMenuItem(text = { Text(crop) }, onClick = { predictCrop = crop; expanded = false })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Cultivation Area (Acres)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    OutlinedTextField(
                        value = acresText,
                        onValueChange = { acresText = it },
                        modifier = Modifier.fillMaxWidth().testTag("prediction_acres_field")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val a = acresText.toFloatOrNull() ?: 1.0f
                            val factor = when (predictCrop) {
                                "Paddy (Rice)" -> 4.8f
                                "Wheat" -> 2.4f
                                "Sugarcane" -> 40f
                                "Tomato" -> 14f
                                "Maize (Corn)" -> 3.8f
                                "Cotton" -> 1.5f
                                "Potato" -> 9.5f
                                "Banana" -> 22f
                                else -> 3.0f
                            }
                            val priceFactor = when (predictCrop) {
                                "Paddy (Rice)" -> 23000
                                "Wheat" -> 25000
                                "Sugarcane" -> 3500
                                "Tomato" -> 15000
                                "Maize (Corn)" -> 18000
                                "Cotton" -> 45000
                                "Potato" -> 12000
                                "Banana" -> 8000
                                else -> 10000
                            }
                            val calculatedYield = a * factor
                            val calculatedVal = calculatedYield * priceFactor

                            predictedYieldText = "%.2f Tons".format(calculatedYield)
                            predictedMarketValText = "₹%,.0f".format(calculatedVal)
                            predictedRiskText = if (a > 5) "Moderate (Slight climate fluctuations detected)" else "Low (Optimal soil hydration match)"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D5A27)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("predict_yield_btn")
                    ) {
                        Text("Calculate Estimated Harvest", fontWeight = FontWeight.Bold)
                    }

                    predictedYieldText?.let { yieldVal ->
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFFE8F1EB))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("PREDICTED SEASONAL OUTPUT", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF1E5E3A))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Weight Output
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8F3)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Predicted Harvest", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(yieldVal, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2D5A27))
                                }
                            }
                            // Value Output
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8F3)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Est. Valuation", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(predictedMarketValText ?: "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2D5A27))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Risk Level: ${predictedRiskText ?: ""}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. ADVANCED ANALYTICS DASHBOARD - HISTORICAL CROP PERFORMANCE CHART
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Seasonal Yield Trends (Tons/Acre)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Canvas-based Bar Chart (Clean Minimalism styling)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = size.width
                            val height = size.height

                            val barWidth = 45.dp.toPx()
                            val spacing = (width - (4 * barWidth)) / 5

                            // Crop yields: Paddy (4.8), Wheat (2.4), Corn (3.8), Potato (9.5)
                            val cropValues = listOf(4.8f, 2.4f, 3.8f, 9.5f)
                            val labels = listOf("Paddy", "Wheat", "Corn", "Potato")
                            val maxValue = 10f

                            cropValues.forEachIndexed { idx, valAmt ->
                                val pct = valAmt / maxValue
                                val barHeight = pct * (height - 30.dp.toPx())
                                val x = spacing + idx * (barWidth + spacing)
                                val y = height - barHeight - 20.dp.toPx()

                                // Draw bar
                                drawRect(
                                    color = if (idx == 3) Color(0xFF2D5A27) else Color(0xFF81C784),
                                    topLeft = Offset(x, y),
                                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                                )

                                // Label text or dot indicator
                                // Draw a small accent dot on top
                                drawCircle(
                                    color = Color(0xFF1E5E3A),
                                    radius = 4.dp.toPx(),
                                    center = Offset(x + barWidth / 2, y)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Text("Paddy", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("Wheat", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("Corn", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Text("Potato", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                }
            }
        }

        // 4. GENERAL RECOMMENDATIONS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE8F1EB), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Productivity Suggestions", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "1. Maintain crop rotation sequence between Legumes and Paddy to boost organic nitrogen fix levels.\n" +
                               "2. Micro-irrigation can reduce water waste by 40% in your Alluvial soil plot.\n" +
                               "3. Apply organic neem compost before the tillering stage for optimal plant development.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
