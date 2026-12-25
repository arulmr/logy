# Cloud Sync setup

1. Create a Firebase project in the [Firebase console](https://console.firebase.google.com/) and keep it on the Spark plan.
2. Under **Authentication → Sign-in method**, enable **Email/Password**. Under **Authentication → Users**, add your own account and copy its **User UID**. Logy signs into this account on each device.
3. Under **Firestore Database**, create the default **Cloud Firestore Standard** database in **Production mode**. In its **Rules** tab, paste [firestore.rules](firestore.rules), replace `REPLACE_WITH_YOUR_FIREBASE_AUTH_UID` with your actual UID, and publish. No collections need to be created manually.
4. In **Project settings**, register an Android app with package name `app.logy` and download `google-services.json`. Place it at `app/google-services.json` in the Logy checkout. The build extracts the Firebase client settings from this file. Keep it local. No service-account key is needed.
5. Build the APK with `gradlew.bat assembleRelease` on Windows (or `./gradlew assembleRelease` on macOS/Linux). Install the same configured APK on each device. To update an existing installation in place, sign it with the same Android key as that installation.
6. On your main device, open **Settings → Cloud Sync**, sign in, and wait for **Synced**. Then sign in on the other devices. The first sync merges independently created records. A second phone with its own copy of older CSV data may contribute duplicate events or logs if those records have different sync IDs.

Logy saves edits to Room immediately. While the app is open and signed in, it syncs after changes and checks for remote updates about once a minute. **Sync now** requests an immediate check. Signing out stops syncing and leaves device data in Room. A device that has synced stays linked to the same Firebase account.

Sync includes categories, events, logs, and deletions. App settings and the local app PIN remain device-specific. Changes to separate records merge independently. If both devices change the same record before syncing, the version already in Firestore takes precedence. CSV restore replaces local data and can propagate the replacement when sync runs. CSV exports include stable sync IDs, and Logy can still import older backup formats.

See [Firebase Android setup](https://firebase.google.com/docs/android/setup), [Email/Password authentication](https://firebase.google.com/docs/auth/android/password-auth), and [Firestore free quotas](https://firebase.google.com/docs/firestore/pricing).
