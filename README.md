# FinComp

FinComp is a premium, professional-grade financial management application built with modern Android development practices. It features a minimalist grayscale aesthetic, high-performance Compose animations, and robust state management.

## 🚀 Features

- **Minimalist Grayscale Theme:** A sleek, focused UI using a custom grayscale palette for reduced visual clutter and a professional feel.
- **Pro-Level Walkthrough:** An interactive onboarding experience using Compose's drawing phase (`drawBehind`) and spotlight effects to guide users through key features.
- **Dynamic Insights:** Real-time financial tracking with daily limits, streak calculations, and visual line graphs.
- **Advanced Animations:** Staggered list entries, spring-physics-based screen transitions, and optimized layout phases for 60+ FPS performance.
- **Localization:** Full support for Indian Rupee (₹) with consistent formatting across all screens.
- **Offline-First:** Robust local persistence using Room for transaction data and DataStore for user preferences.

## 🛠 Tech Stack

- **UI:** Jetpack Compose (Modern Declarative UI)
- **Architecture:** MVVM with Clean Architecture principles
- **Dependency Injection:** Dagger Hilt
- **Database:** Room (SQLite wrapper)
- **Data Persistence:** Jetpack DataStore (Preferences)
- **Navigation:** Navigation Compose with custom enter/exit transitions
- **Asynchronous Work:** Kotlin Coroutines & Flow

## 🏗 Project Structure

- `data/`: Implementation of repositories, local data sources (Room/DataStore), and mappers.
- `domain/`: Business logic, models, and use cases.
- `ui/`: Compose screens, ViewModels, and theme definitions.
  - `home/`: Main dashboard with balance card, streaks, and recent transactions.
  - `insights/`: Financial analysis and visualizations.
  - `transactions/`: Full history with swipe-to-delete functionality.
  - `add_edit/`: Transaction entry and modification.
- `di/`: Hilt modules for dependency injection.

## 🚦 Getting Started

1. Clone the repository.
2. Open the project in **Android Studio Ladybug** (or newer).
3. Sync Gradle and run the `:app` module.
4. The app prepopulates with test data on the first launch to showcase the UI immediately.

## 🎨 Design Philosophy

The app follows a strict **Grayscale Phase** design. By removing color as a primary differentiator (except for subtle status indicators like red/green for income/expense), the UI emphasizes typography, spacing, and hierarchy to provide a premium user experience.
