# AutoPilot - Tap & Swipe 🤖⚡

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin_1.9-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack_Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material_3-6750A4.svg)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-brightgreen.svg)](LICENSE)

> **AutoPilot - Tap & Swipe** is a modern, privacy-focused Android Robotic Process Automation (RPA) engine & advanced auto clicker. Built with Kotlin and Jetpack Compose, it enables users to record, build, simulate, and schedule complex multi-step touch and gesture automation sequences without root access.

---

## 👨‍💻 Author & Contact

- **Author**: **Pranitham Devarakonda**
- **Support / Inquiries**: [ailoginsetup@gmail.com](mailto:ailoginsetup@gmail.com)

---

## 🌟 Key Features

### 🔀 1. Visual Drag-and-Drop Action Sequence Builder
- **Comprehensive Gesture Arsenal**: Configure Taps, Double Taps, Long Presses, Custom Coordinate Swipes, Automated Text Typing, Target App Launching, Custom Delays, and Android System Buttons (*Home, Back, Recents*).
- **Flexible Reordering & Control**: Rearrange action steps, adjust step notes, loop counts (including infinite loops), and configure post-action delays in milliseconds.

### 🎯 2. Interactive Target Canvas Simulator
- **In-App Testing Studio**: Test and debug your entire action sequence directly on an interactive canvas before applying it to live target applications.
- **Visual Feedback & Controls**: Features real-time visual touch ripples, animated swipe trajectory vectors, step progress indicators, speed toggles (0.5x, 1x, 2x, 5x), and live execution status updates.

### ⏰ 3. Smart Scheduled Task Runner
- **Automated Alarms**: Schedule workflows to run at exact future dates and times using precise system alarms.
- **Recurring Intervals**: Set up repeating automation cycles (e.g., execute daily or every $N$ hours) for effortless background task management.

### 📦 4. Prebuilt RPA Templates Library
- **One-Click Presets**: Choose from curated template workflows:
  - 🎁 *Daily Reward Collector* (App launch $\rightarrow$ Delay $\rightarrow$ Tap claim button $\rightarrow$ Close)
  - 📜 *Social Feed Auto-Scroller* (Timed custom swipes and pauses)
  - 📝 *Form Auto-Filler & Submit* (Field focus $\rightarrow$ Text injection $\rightarrow$ Button submit)
  - 🧪 *App Stress Tester* (High-frequency rapid gesture loops)

### 📤 5. JSON Workflow Import & Export
- **Full Portability**: Export any workflow to a compact JSON string to share with friends, backup locally, or import shared JSON configurations in seconds.

### 📊 6. Execution Logs & Analytics
- **Historical Reporting**: Track past automation runs, duration, total completed steps, and execution statuses (Success, Cancelled, Scheduled Trigger).

---

## 🚀 Why AutoPilot? (Differentiators)

Most standard auto clickers available on mobile app stores offer basic single-target overlay buttons or simple fixed click loops. **AutoPilot - Tap & Swipe** reimagines mobile automation into a complete **Robotic Process Automation (RPA)** toolchain:

| Feature | Standard Auto Clickers | AutoPilot - Tap & Swipe |
| :--- | :---: | :---: |
| **Complex Multi-Step Logic** | ❌ Basic Taps Only | ✅ Tap, Double-Tap, Long Press, Swipe, Text Input, App Launch, System Keys |
| **In-App Visual Simulator** | ❌ None (Test on live screen only) | ✅ Built-in Interactive Target Canvas with animated gesture vectors |
| **Scheduled Alarms & Recurrence** | ❌ Manual activation required | ✅ Integrated AlarmManager task runner with customizable repeat intervals |
| **Workflow Portability** | ❌ Locked inside local app | ✅ Instant JSON Import & Export |
| **Design & User Experience** | ⚠️ Cluttered legacy XML UI | ✅ Material 3 "Clean Minimalism" theme built with Jetpack Compose |
| **Data Safety & Privacy** | ❓ Unknown background trackers | ✅ 100% Offline & Zero Data Transmission |

---

## 🏗️ Architecture & Tech Stack

- **Language**: 100% Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Local Database**: Room DB with KSP annotation processor (`WorkflowEntity`, `ActionEntity`, `ScheduledTaskEntity`, `ExecutionLogEntity`)
- **Architecture**: MVVM (Model-View-ViewModel) with Kotlin `StateFlow` and Coroutines
- **Navigation**: Jetpack Navigation Compose with type-safe screens
- **System Services**: Android `AccessibilityService` (`GestureDescription` API) & `AlarmManager`

---

## 🛠️ Permissions & How It Works

AutoPilot utilizes two standard Android system permissions:

1. **Accessibility Service (`AccessibilityService`)**:
   Required to programmatically dispatch user-defined touch, tap, and swipe gestures across applications on physical devices.
2. **Display Over Other Apps (`SYSTEM_ALERT_WINDOW`)**:
   Used to render floating control overlays over target applications during active automation runs.

*Note: All gesture configurations and action workflows are processed completely locally on your device.*

---

## 📱 Download APK

> **Latest Version (v1.0):**  
> **[⬇️ Download AutoPilot TapSwipe APK](https://drive.google.com/file/d/1x0_Q8siCjowHX3kZpIBYS6QWFIA6bbip/view?usp=sharing)**

---

## 🤝 Contributing & Contact

Contributions, bug reports, and feature requests are welcome!

- **Developer**: Pranitham Devarakonda
- **Email**: [ailoginsetup@gmail.com](mailto:ailoginsetup@gmail.com)

---

*Designed & Created with ❤️ by Pranitham Devarakonda*
