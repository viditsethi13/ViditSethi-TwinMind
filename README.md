# TwinMind Assignment 🧠🎙️

It is a modern Android application designed to capture, transcribe, and summarize your voice notes, turning spoken ideas into organized, actionable text. Built with the latest Android technologies, it provides a seamless and efficient user experience.

## ✨ Features

-   **Voice Recording:** Simple one-tap interface to start, pause, resume, and stop voice recordings.
-   **Real-time Timer:** A visual timer indicates the duration of the ongoing recording.
-   **Automated Transcription:** After a recording is saved, it is automatically transcribed into text using a background service.
-   **AI-Powered Summaries:** Generate concise summaries from your lengthy transcripts, making it easy to get the key points at a glance.
-   **Session History:** All your recordings and their corresponding transcripts are saved locally and are easily accessible.
-   **Robust Background Processing:** Uses `WorkManager` to reliably handle transcription and summarization, even if the app is closed.
-   **Modern UI:** A clean, intuitive user interface built entirely with Jetpack Compose.

## 🛠️ Tech Stack & Architecture

This project is a showcase of modern Android development practices, leveraging a suite of powerful libraries and a robust architecture.

-   **UI:**
    -   [Jetpack Compose](https://developer.android.com/jetpack/compose): The entire UI is built with Google's modern declarative UI toolkit.
    -   [Material 3](https://m3.material.io/): Implements the latest Material Design guidelines for a clean and modern look.
    -   [Compose Navigation](https://developer.android.com/jetpack/compose/navigation): For navigating between screens within the app.

-   **Architecture:**
    -   **MVVM (Model-View-ViewModel):** A clean and scalable architecture pattern.
    -   **Repository Pattern:** To abstract data sources and provide a clean API for the ViewModels.

-   **Asynchronous Programming:**
    -   [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html): For managing background threads and handling asynchronous operations efficiently.
    -   [Kotlin Flow](https://kotlinlang.org/docs/flow.html): Used to handle streams of data from the database, ensuring the UI is always up-to-date.

-   **Dependency Injection:**
    -   [Hilt](https://dagger.dev/hilt/): For managing dependencies and decoupling components throughout the app.

-   **Data Persistence:**
    -   [Room](https://developer.android.com/training/data-storage/room): For robust, local database storage of sessions, transcripts, and summaries.

-   **Background Processing:**
    -   [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager): To manage long-running background tasks like transcription and summarization reliably.

-   **Networking:**
    -   [Retrofit](https://square.github.io/retrofit/): For making API calls to an AI service for summarization.
    -   [Gson](https://github.com/google/gson): For serializing and deserializing JSON data.
    
