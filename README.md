# Pixcribe 📸✨

Pixcribe is a modern, production-ready Android application capable of intelligent image processing, applying beautiful filters, and generating context-aware captions powered by AI.

## 🚀 Features

- **Intelligent Caption Generation**: Upload an image to analyze it and automatically generate social-media-ready captions.
- **Image Editing & Filters**: Crop, rotate, and apply custom beautiful color matrix filters (Vintage, Grayscale, Warm, Cool) and tuning parameters (Brightness, Contrast, Saturation).
- **Caption Overlay rendering**: Overlay the generated text over your image, with complete formatting controls (Bold, Italic, alignment, shadow, stroke).
- **Secure Architecture**: Built with modern Android clean architecture standards using MVVM patterns and lifecycle-aware components.
- **Optimized Performance**: All complex Bitmap processing (scaling, rotation, color filters) run on independent background thread executors to guarantee a 60fps locking-free UI.
- **AI Integration ready**: Hook up to local or remote endpoints dynamically using the secure `BuildConfig` network interceptors.

## 🏗 Architecture

This app has been refactored deeply to adhere to **MVVM + Clean Architecture** guidelines to ensure scalability and lack of memory leaks:

```
com.example.pixcribe
├── ui/
│   ├── home/ (HomeActivity, SettingsActivity, SavedImagesActivity)
│   ├── editor/ (ImageEditorActivity)
│   ├── caption/ (CaptionSuggestionActivity, CaptionOverlayActivity)
│   └── common/ (Adapters, CaptionOverlayView)
├── viewmodel/
│   ├── EditorViewModel (ExecutorService for Bitmap matrix changes)
│   └── CaptionViewModel (LiveData binding to Network responses)
├── data/
│   ├── remote/ (Retrofit ApiClient and Service)
│   ├── repository/ (CaptionRepository decoupling logic)
│   └── model/ (ApiResponse, POJOs)
└── utils/ 
```

## 🛠 Tech Stack

- **Platform**: Android Native (Java)
- **Architecture**: MVVM (Model-View-ViewModel) via `androidx.lifecycle`
- **Network**: Retrofit 2 + OkHttp + Gson
- **Image Loading & Cropping**: Glide, uCrop
- **Concurrency**: `ExecutorService` and `AndroidViewModel`
- **Local Storage**: Configured with Room (Database hooks initialized)

## 📸 Screenshots

*(Replace placeholders with actual project screenshots)*

| Home Screen | AI Captions | Image Editor |
|-------------|-------------|--------------|
| <img src="docs/home.jpg" width="200"/> | <img src="docs/captions.jpg" width="200"/> | <img src="docs/editor.jpg" width="200"/> |

## ⚙️ Setup Instructions

1. **Clone the repository**
2. **Open the project in Android Studio (Jellyfish or later)**
3. **Configure your API Endpoint**:
   Ensure you have a backend running for the AI logic (or use standard mock parameters). The `build.gradle.kts` specifies `BASE_URL = "http://10.7.12.132:3000/api/"`. Modify this URL to point to your local backend server environment.
4. **Sync Project with Gradle Files**
5. **Run the App `assembleDebug`**

## 💡 Future Improvements

- Fully migrate logic components to Kotlin and Coroutines for even better asynchronous code management.
- Transition UI layer from XML to Jetpack Compose.
- Enhance local caching and persistence logic through the integrated Room runtime.
- Implement specialized storage utilizing `EncryptedSharedPreferences` for user session tokens.

---
*Built as a production-grade scalable application.*
