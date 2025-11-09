# MediBase - Medical Records Management App

## Overview
MediBase is a comprehensive Android application built with Java and XML for managing medical records, appointments, and patient information. It features Firebase authentication, Firestore database integration, QR code generation, and Google Maps integration for finding nearby hospitals.

## Project Structure

### Activities
1. **LoginActivity** - Firebase authentication (email/password signup and login)
2. **MainActivity** - Main app with bottom navigation and fragment management
3. **AddMemberActivity** - Comprehensive form for adding patient members
4. **QRDisplayActivity** - Display generated QR codes with save and share options

### Fragments (Bottom Navigation Tabs)
1. **HomeFragment** - Dashboard showing total members and upcoming appointments
2. **MembersFragment** - List of patient members with view QR option
3. **MapFragment** - Google Maps showing nearby hospitals
4. **AppointmentsFragment** - List of scheduled appointments
5. **QRFragment** - QR code display for all members

### Adapters
- `MembersAdapter` - RecyclerView adapter for member list
- `AppointmentsAdapter` - RecyclerView adapter for appointments
- `QRAdapter` - RecyclerView adapter for QR code list

### Utility Classes
- `FirebaseHelper` - Firebase authentication and Firestore access
- `LocationHelper` - Location services and distance calculation
- `QRCodeHelper` - QR code generation using ZXing library

### Layouts
- Fragment layouts for each tab
- Activity layouts for login, add member, and QR display
- RecyclerView item layouts
- Signup dialog layout

## Key Features

### 1. Authentication
- Email/Password signup and login
- Firebase Authentication integration
- Automatic session management

### 2. Member Management
- Add new patient members with comprehensive form
- Store patient information in Firestore
- View list of all members
- Edit member profiles

### 3. Medical Information Storage
Patient information fields:
- Personal: Name, Age, Sex, Height, Weight
- Guardian: Name, Address, Phone
- Emergency Contact: Name, Address
- Insurance: Carrier, Policy Number
- Medical History: Allergies, Asthma, Convulsions, Diabetes, Additional Info, Special Instructions

### 4. QR Code Management
- Generate unique QR code for each patient
- QR encodes patient's Firestore document ID
- Display QR code image
- Save QR code to gallery
- Share QR code with others

### 5. Appointments
- Store and display appointments in Firestore
- Show date, time, hospital, doctor, and status
- Refresh appointment list

### 6. Maps Integration
- Google Maps displaying current user location
- Search and display nearby hospitals
- Display hospital markers with distances
- Click markers to get directions

## Firebase Structure

```
users/{userId}
  └── members/{memberId}
        - name
        - age
        - sex
        - height
        - weight
        - guardian_name
        - guardian_address
        - guardian_phone
        - emergency_name
        - emergency_address
        - insurance_carrier
        - policy_number
        - allergies
        - asthma
        - convulsions
        - diabetes
        - additional_info
        - special_instructions
        - qr_id (document ID)
  └── appointments/{appointmentId}
        - date
        - time
        - hospital
        - doctor
        - status
```

## Setup Instructions

### 1. Get Firebase Credentials
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or use existing
3. Go to Project Settings → Service Accounts
4. Generate new private key and download as JSON
5. Rename to `google-services.json` and place in `app/` directory

### 2. Get Google Maps API Key
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Enable Maps SDK for Android
3. Create API key for Android
4. Update `AndroidManifest.xml` with your API key:
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="YOUR_GOOGLE_MAPS_API_KEY" />
```

### 3. Build and Run
```bash
./gradlew build
./gradlew installDebug
```

## Dependencies

### Core Android
- androidx.appcompat:appcompat:1.6.1
- com.google.android.material:material:1.11.0
- androidx.constraintlayout:constraintlayout:2.1.4
- androidx.fragment:fragment:1.6.2
- androidx.activity:activity:1.8.1

### Firebase
- com.google.firebase:firebase-auth
- com.google.firebase:firebase-firestore
- com.google.firebase:firebase-storage

### Google Play Services
- com.google.android.gms:play-services-maps:18.2.0
- com.google.android.gms:play-services-location:21.1.0
- com.google.android.gms:play-services-places:17.1.0

### QR Code
- com.journeyapps:zxing-android-embedded:4.3.0
- com.google.zxing:core:3.5.2

### Other
- androidx.recyclerview:recyclerview:1.3.2
- com.github.bumptech.glide:glide:4.16.0
- com.google.code.gson:gson:2.10.1

## Permissions Required

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

## Design
- Material Design 3 compliant
- Primary Color: #1F51BA
- Secondary Color: #03DAC6
- ConstraintLayout and LinearLayout for responsive design
- Consistent color scheme and typography

## Technologies Used
- Java (Android Development)
- XML (Layouts)
- Kotlin DSL (Gradle Build)
- Firebase (Backend)
- Google Maps & Places API
- ZXing Library (QR Code)
- Room Database (Optional, can be integrated)
- RecyclerView (Lists)

## Future Enhancements
1. Offline data synchronization
2. Photo upload for patient profiles
3. Doctor and clinic management
4. Prescription management
5. Health tracking and statistics
6. Voice-based medical notes
7. Telemedicine integration
8. Notification system for appointments

## Author
Medical Records Management App - MediBase

## License
MIT License

## Support
For issues and support, please contact the development team.
