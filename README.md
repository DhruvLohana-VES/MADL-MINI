# StudentHub - MADL Mini Project

**StudentHub** is an Android application designed to serve as a comprehensive companion for students, helping them organize their tasks, notes, and academic life efficiently. This project is built using **Java** and **XML** for the Mobile Application Development Laboratory (MADL) Mini Project.

## 📱 Features

The application currently features a complete UI flow with the following components:

- **👋 Splash Screen**: A welcoming splash screen with a gradient background and logo animation entry.
- **🔐 User Authentication**: 
  - **Login Page**: Secure-looking login interface.
  - **Signup Page**: Registration interface for new users.
  - Seamless navigation between Login and Signup.
- **🏠 Dashboard**: A central hub to access all application utilities.
- **📋 Task Manager**: 
  - Create tasks with titles, descriptions, and due dates.
  - View task lists with filters (All, Pending, Completed).
- **📝 Notes App**:
  - Rich user interface for taking notes.
  - Placeholder support for adding images to notes.

## 🛠️ Tech Stack

- **Language**: Java
- **UI/Layout**: XML (ConstraintLayout, LinearLayout, ScrollView, RecyclerView)
- **Minimum SDK**: Android 24 (Nougat)
- **IDE**: Android Studio

## 🚀 Getting Started

To run this project locally:

1. **Clone the repository**:
   ```bash
   git clone https://github.com/yourusername/StudentHub.git
   ```
2. **Open in Android Studio**:
   - Launch Android Studio.
   - Select "Open an existing Android Studio project".
   - Navigate to the cloned directory `MADL MINI`.
3. **Build and Run**:
   - Wait for Gradle to sync.
   - Connect an Android device or start an Emulator.
   - Click the **Run** (▶️) button.

## 📂 Project Structure

```
app/src/main/
├── java/com/example/myapplication/
│   ├── SplashActivity.java    # App Entry Point
│   ├── LoginActivity.java     # Auth Login
│   ├── SignupActivity.java    # Auth Registration
│   ├── DashboardActivity.java # Main Menu
│   ├── TasksActivity.java     # Task Management
│   └── NotesActivity.java     # Note Taking
├── res/layout/
│   ├── activity_splash.xml
│   ├── activity_login.xml
│   ├── activity_signup.xml
│   ├── activity_dashboard.xml
│   ├── activity_tasks.xml
│   └── activity_notes.xml
└── AndroidManifest.xml        # App Configuration & Navigation
```

## 🔮 Future Enhancements

The current version implements the core UI and navigation flow. Future updates will include:
- **Firebase Integration**: For real-time database storage of tasks and notes, and user authentication.
- **Reminders**: Push notifications for task deadlines.
- **Location Utility**: Campus map handling.
- **Announcements**: Dynamic news feed for student announcements.

## 👥 Contributors

- **Dhruv Lohana**

## 📄 License

This project is for educational purposes as part of the MADL coursework.
