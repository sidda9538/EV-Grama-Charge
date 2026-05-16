# EV-Grama Charge (Android / Kotlin)

Community EV charging MVP where hosts list sockets and users reserve 1-hour slots.

## Module-wise setup (follow in order)

### 1) Android Studio setup
1. Install **Android Studio** (latest stable).
2. Open this folder as a project.
3. Let Gradle sync finish.

If Gradle says **"SDK location not found"**, create `local.properties` (gitignored) like:
- `sdk.dir=C\\:\\Users\\YOUR_NAME\\AppData\\Local\\Android\\Sdk`

Tip: Start from `local.properties.example`.

**Requirements**
- Android Studio (recent stable)
- Android SDK (compileSdk 34)
- Google Play services installed (SDK Manager)

### 2) Gradle dependencies
Already configured in `app/build.gradle.kts` (Firebase BoM, Maps, Location, Lottie, RecyclerView, Material).

### 3) Firebase setup
1. Create a Firebase project.
2. Add an Android app:
   - Package: `com.evgrama.charge`
3. Download `google-services.json` and place it at:
   - `app/google-services.json`
4. In Firebase Console enable:
   - Authentication → **Email/Password**
   - Firestore Database → **Create database** (test mode for MVP)

### 4) Google Maps SDK setup
1. Create a Google Cloud project (or reuse Firebase’s linked project).
2. Enable **Maps SDK for Android**.
3. Create an API key.
4. Put the key into `local.properties`:
   - `MAPS_API_KEY=YOUR_KEY_HERE`

### 5) Run
1. Connect a device/emulator with Google Play services.
2. Run the `app` configuration.

## Firestore structure (collections)
This app uses collections that mirror the requested structure:

- `users/{uid}`: `name`, `email`, `role`
- `charging_points/{pointId}`: `hostId`, `hostName`, `latitude`, `longitude`, `socketType`, `pricePerHour`, `available`
- `bookings/{bookingId}`: `userId`, `pointId`, `hostId`, `bookingTime`, `slotStartTime`, `slotEndTime`

## Notes
- Maps key is loaded from `local.properties` via `BuildConfig.MAPS_API_KEY`.
- Lottie animation is included at `app/src/main/res/raw/ev_charging.json`.
