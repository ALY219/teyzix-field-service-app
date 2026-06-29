
# 🔧 Field Service Management Mobile App

![React Native](https://img.shields.io/badge/React_Native-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)
![Expo](https://img.shields.io/badge/Expo-1B1F23?style=for-the-badge&logo=expo&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-007ACC?style=for-the-badge&logo=typescript&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)

A production-ready mobile application engineered for field technicians to efficiently manage assigned service requests, track job progress, and submit detailed service reports remotely. 

This project was developed as part of the **TEYZIX CORE Internship Program (Task ID: MAD-2)**.

---

## 🚀 Key Features

*   **Secure Authentication:** Role-based access and secure session persistence using Firebase Authentication.
*   **Job Management Dashboard:** Real-time overview of pending, accepted, and completed service requests.
*   **Offline-First Architecture:** Built-in offline data persistence via Firestore, allowing technicians to view jobs and log data without an active internet connection. Data syncs automatically once reconnected.
*   **Digital Service Reports:** Comprehensive form modules to log issue details, actions performed, and completion notes.
*   **Image Evidence Upload:** Seamless integration with device camera/gallery to attach photographic evidence to service reports (Firebase Storage).
*   **Premium UI/UX:** Responsive, highly legible B2B dark-mode interface designed for field visibility.

---

## 🛠️ Tech Stack

*   **Frontend:** React Native (TypeScript) & Expo
*   **State Management:** Zustand
*   **Backend & Database:** Firebase (Firestore)
*   **Authentication:** Firebase Auth
*   **Asset Storage:** Firebase Storage
*   **Navigation:** React Navigation (Bottom Tabs & Native Stack)

---

## ⚙️ Installation & Setup

### Prerequisites
*   Node.js installed on your machine.
*   Expo CLI installed globally (`npm install -g expo-cli`).
*   Expo Go app installed on your physical iOS/Android device (or an active emulator).

### Step-by-step Guide

1. Clone the repository:
   ```bash
   git clone [https://github.com/YOUR_GITHUB_USERNAME/teyzix-field-service-app.git](https://github.com/YOUR_GITHUB_USERNAME/teyzix-field-service-app.git)
   cd teyzix-field-service-app

```

2. Install dependencies:
```bash
npm install

```


3. **Configure Environment:**
* Create a `.env` file in the root directory.
* Add your Firebase configuration keys:
```env
EXPO_PUBLIC_FIREBASE_API_KEY=your_api_key
EXPO_PUBLIC_FIREBASE_AUTH_DOMAIN=your_auth_domain
EXPO_PUBLIC_FIREBASE_PROJECT_ID=your_project_id
EXPO_PUBLIC_FIREBASE_STORAGE_BUCKET=your_storage_bucket
EXPO_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=your_messaging_sender_id
EXPO_PUBLIC_FIREBASE_APP_ID=your_app_id

```




4. **Start the application:**
```bash
npx expo start

```


*Scan the generated QR code with the Expo Go app on your physical device, or press `a` to run on an Android emulator.*

---

## 📝 Evaluation Note

This repository contains the complete source code required for the **MAD-2** evaluation. An accompanying `.apk` file and demonstration video are included in the final submission package.

```

*(Note: Don't forget to change `YOUR_GITHUB_USERNAME` in the clone link before you commit it!)*

```
