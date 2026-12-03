# Firebase Cloud Messaging (FCM) Setup Notes

1. Create a Firebase project in Firebase Console and register Android application ID `com.casaoro.studio`.
2. Download `google-services.json` and place it at `android/app/google-services.json` (gitignored; never commit).
3. For backend push notifications (`Phase 10`), generate a Firebase Admin SDK service account JSON key, store it outside git, and set `FCM_CREDENTIALS_PATH` in `backend/.env`.
4. When `FCM_CREDENTIALS_PATH` is blank in local development, `NotificationService` logs push dispatches safely without failing booking transactions.
