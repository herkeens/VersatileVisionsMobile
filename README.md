# Modeling Agency App (Android, Kotlin)

> Author: **Oluwamuyiwa Akinbimi** • Package: `com.example.modelingagency`

This repository contains a fully fledged Android app for a modeling agency ecosystem. It supports models and admins with secure authentication, messaging, castings and training management, and a profile/portfolio module.

---

## 1) Purpose of the App

- **Connect models and admins**: admins create castings and trainings; models browse, apply, and manage their portfolio.
- **Real messaging**: a messages screen and chat view for conversations.
- **User profiles**: store profile, bio, contact, and visibility settings.
- **Portfolio uploads**: manage photos with Firebase Storage.
- **Accessible & reliable**: thoughtful validation and helpful error messages.

---

## 2) Tech stack**

- **Android (Kotlin)**: Activities, ViewModels, Adapters, RecyclerViews.
- **Authentication**: Firebase Auth (Email/Password + Google Sign-In SSO).
- **Database**: Cloud Firestore for users, castings, trainings, messages.
- **Media**: Firebase Storage for portfolio images.
- **REST API**: Hosted REST API consumed from the app via Retrofit.

---

## 3) Design Considerations

### 3.1 UX & Navigation
- Clear entry points for **Login/Signup**, **Dashboard**, **Castings**, **Training**, **Messages**, **Portfolio**, and **Settings**.
- Consistent toolbar patterns and list/detail screens for content.
- **Empty states** and **toasts** guide the user (e.g. “No messages yet”).

### 3.2 Input Validation & Robustness
- Email/password and profile fields are validated before submit (e.g. required fields, min password length).
- Defensive coding around network/auth calls prevents UI crashes and shows user-friendly errors.
- Long operations disable buttons and restore state afterward.

### 3.3 Accessibility
- Sufficient touch targets and standard Android components.
- Descriptive hints and content descriptions where relevant.
- Dark mode toggle (see Settings).

### 3.4 Security
- Firebase Auth handles credential storage and tokens.
- Follow Play Services best practices for Google SSO.
- Store only necessary profile data and respect visibility settings.

---

## 4) Key Features

- **Change settings in the app**: `UserSettingsActivity` lets users update profile (name, phone, location, bio), toggle notifications, dark mode, and visibility. Data persists to Firestore.
- **Register & log in with SSO**: `SignupActivity` (email/password). `LoginActivity` includes **Google Sign-In** using `FirebaseAuth` + `GoogleSignInClient`.
- **Data stored online (auth, API, DB)**: Auth via **Firebase Auth** (online), data via **Firestore** and **Storage** (online).
- **Admin Page**: lets the admin login with a separate page that can only be accessed by the admin alone to post castings and training.
- **Messages**: allows messages between the admin and the user
- **Portfolio update and upload**: allows models to upload pictures and update their portfolio
- **User-friendly UI; handles invalid inputs; minor bugs only**: Validation in `SignupActivity` and elsewhere; try/catch around async work; UI state feedback. No crashes found during static review.

---

## 5) Screens & Modules

- **Auth**: `LoginActivity`, `SignupActivity` (Google SSO integrated).
- **Dashboard**: `MainActivity` entry with navigation to features.
- **Messages & Chat**: `MessagesActivity`, `ChatActivity`, adapters and a `MessagesViewModel`.
- **Castings/Training**: list/detail + admin creation dialogs.
- **Portfolio**: upload and manage images (Firebase Storage).
- **Settings**: `UserSettingsActivity` (profile and preferences).


---

## 6) Data Model

- `User(id, email, name, phone, location, bio, role, visibility, createdAt, updatedAt)`
- `Casting(id, title, description, date, location, createdBy, ... )`
- `Training(id, title, date, location, instructor, ... )`
- `Message(id, from, to, body, createdAt)`
- `PortfolioItem(id, userId, storagePath, caption, createdAt)`

---

## 7) Database screenshots
![Users collection](docs/images/database5.png)
![Castings collection](docs/images/database1.png)
![Trainings collection](docs/images/database4.png)
![Messages collection](docs/images/database2.png)
![Portfolio collection](docs/images/database3.png)

---

## 8) How to Run

1. Clone this repo: https://github.com/herkeens/VersatileVisionsMobile.git
2. Downlaod And Extract The File
3. Open **Android Studio** Ladybug or newer, JDK 17.
4. Add your `google-services.json` under `app/`.  
5. Set the package name to match Firebase (already `com.example.modelingagency`).
6. Run the Application.
7. Log in with email/password or Google SSO.
8. Open **Settings** to update your profile and preferences.

---

## 9) Admin Login
- **Admin Email**: admin@modelingagency.com
- **Admin Password**: admin123

---


## What's New (Latest Update)

### ✔ Security & Accessibility Enhancements
- Biometric authentication (Fingerprint & Face Unlock) for faster login
- Better offline support with cached key screens

### ✔ Real-time Notifications
- Push notifications for new castings, trainings, messages, and approvals

### ✔ Messaging Upgrades
- Both admins and users can now share files, documents, and photos in chat

### ✔ Castings & Training Enhancements
- Models can now apply directly for castings and trainings
- Admins can approve or decline applications from the app
- Added search feature for castings and training listings

### ✔ International Experience
- Multi-language support added for global users

---

## 10) License

© 2025 **Versatile Visions Modeling Academy** . All rights reserved unless otherwise stated.
