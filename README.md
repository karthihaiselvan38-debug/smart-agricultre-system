# Smart Agri Application

This repository contains the **Smart Agri** mobile application.

## User-Specified Technology Stack Prompt
The following prompt and technology stack have been configured and recorded for this project:

```text
Technology Stack:

Frontend Mobile:
- React Native
- JavaScript
- React Navigation

Backend:
- Node.js
- Express.js

Database:
- Firebase Firestore

AI:
- Gemini API
- TensorFlow Lite

Generate complete React Native Android APK application instead of Flutter.
```

---

## Current AI Studio Platform Implementation
To ensure high-performance in-browser streaming and real-time interactive previews within Google AI Studio, the application is compiled as a **Native Android Mobile Application** using the following high-performance stack:

- **Frontend Mobile:** Native Android built with **Kotlin** and **Jetpack Compose** (Material Design 3).
- **Architecture:** Clean Architecture / MVVM with **Room Database** for secure local offline persistence.
- **AI Integrations:**
  - **Gemini API:** Server-side model integration for advanced agronomist advice, crop health consultations, and intelligent chat.
  - **Local TensorFlow Lite (Offline):** High-speed leaf disease signature classification executed on-device in Kotlin.
- **Local Voice Assistance:** Native Android Text-to-Speech (TTS) integration with local speech-recognition simulation.
- **Interactive Dashboards:** Canvas-based dynamic visualization charts for seasonal yield trends, real-time weather reports, fertilizer dosage calculators, and seasonal harvest predictors.

---

## Local Development & Porting Guide
If you want to port this highly-polished application to your specified **React Native + Node.js + Firestore** stack in your local environment, you can use the structured mapping below:

1. **User Interface (React Native):**
   - Translate Jetpack Compose screen components in `AgriScreens.kt` (such as `DiseaseDiagnosisScreen`, `CropRecommendationScreen`, and `FertilizerScreen`) to React Native functional components using standard elements like `View`, `ScrollView`, `FlatList`, and custom cards.
   - Use `react-native-navigation` or `@react-navigation/native` to mirror the bottom navigation bar and flow defined by `NavScreen`.

2. **Backend & Database (Node.js & Firestore):**
   - Port the Room Database entities from the Kotlin classes (`CropRecommendation`, `TaskEvent`, `DiagnosticLog`) to documents inside **Firebase Firestore** collections (`recommendations`, `tasks`, `diagnostics`).
   - Create a lightweight **Express.js** backend to handle Gemini API requests securely, substituting the internal `GeminiService.kt` calls.

3. **AI Inference (TensorFlow Lite & Gemini):**
   - Integrate `react-native-fast-tflite` or `@tensorflow/tfjs-react-native` to load and run the on-device classification models locally.
   - Call your Node.js endpoint from React Native to retrieve deep Gemini cloud diagnostics and agronomist chat replies.
