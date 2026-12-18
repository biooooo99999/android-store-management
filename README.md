# Android Store Management App

Android mobile application for managing products, clients, employees, shopping cart, and purchase orders, built with **Kotlin** and **Jetpack Compose**.

## Features
- **Product Management**: Browse, add, and delete products via REST API.
- **Client & Employee Management**: Full listing, creation, and deletion of clients and employees.
- **Shopping Cart & Checkout**: Shared `CartViewModel` with real-time badge counter, checkout workflow, and purchase detail confirmation screen.
- **Modern UI & Navigation**: Material 3 design with bottom navigation bar (`Navigation Compose`).

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose, Material 3, Navigation Compose
- **Architecture**: MVVM (`ViewModel`, `StateFlow`)
- **Networking**: Retrofit 2, Gson, OkHttp

## Setup
1. Open the project in Android Studio.
2. Configure the REST API base URL in `app/src/main/java/com/example/classproject/data/RetrofitClient.kt`.
3. Build and run on an Android emulator or device (min SDK 24).
