# GaGa Wallet implementation status

## Completed in the native foundation

- [x] Created a dedicated native Android development branch.
- [x] Established Kotlin, Jetpack Compose and Material 3 app shell.
- [x] Consolidated top-level navigation into Home, Activity, Wallet, AI and More.
- [x] Replaced initial placeholder navigation with native feature entry points and explicit unconnected/empty states.
- [x] Rebranded the Android shell to GaGa Wallet and retained the supplied dark navy/teal visual direction.
- [x] Set compile SDK and target SDK to Android 16 / API 36.
- [x] Set minimum supported Android API to 24 to meet Firebase Authentication 25.x requirements.
- [x] Disabled cleartext network traffic; enabled Android Auto Backup with explicit inclusion/exclusion rules for the signed-in user's local Room cache while excluding shared preferences and files.
- [x] Added Android debug-build CI and corrected SDK provisioning so the workflow reaches Gradle.
- [x] Audited the supplied website source and documented its feature/data model and functional boundaries.
- [x] Added Firebase Android Authentication, Firestore, Messaging and Analytics SDK dependencies.
- [x] Registered Google Services Gradle plugin 4.6.0 and Firebase BoM 35.2.0.
- [x] Added Firebase client configuration for project `gaga-fintech` and Android application ID `gagawallet.app`.
- [x] Kept Kotlin namespace `app.gagafinance.android` separate from the application ID.
- [x] Disabled automatic Analytics collection until user consent is implemented.
- [x] Added a client-only Firebase boundary for email/password sign-in, account creation, password reset, sign-out and UID-scoped Firestore references.
- [x] Added native sign-in, account creation, password reset and sign-out UI with unconfigured/loading/error states.
- [x] Kept all displayed balances as explicit demo placeholders; no financial transaction actions are enabled.

## Notifications foundation

- [x] Added Firebase Cloud Messaging Android client dependency.
- [x] Registered a non-exported Firebase messaging service for push delivery.
- [x] Added runtime notification permission onboarding for Android 13 and later.
- [ ] Register and rotate FCM tokens through an authenticated, rules-protected backend endpoint.
- [ ] Add trusted server event producers for bill reminders, account/security alerts and user-requested activity notifications.
- [ ] Test foreground, background, terminated-app delivery, notification taps and token refresh on physical devices.

Push delivery is not active until the trusted message sender and token-registration endpoint are configured. The app must not send money-movement notifications based solely on client-generated events.

## Firebase validation still required

- [x] Confirm the Firebase Android registration package name from the supplied client configuration: `gagawallet.app`.
- [x] Add `app/google-services.json` to the development branch.
- [ ] Verify the Google Services plugin selects the matching client for debug and release variants in CI.
- [ ] Confirm Firebase Authentication Email/Password provider is enabled.
- [ ] Confirm Firestore database configuration and approve a tested, strict ruleset for native clients.
- [ ] Restrict the Firebase API key appropriately and verify OAuth configuration.
- [ ] Implement an explicit Analytics consent flow before enabling collection.

## Offline storage and Google account backup

- [x] Added Room database, UID-scoped record cache entity, DAO and repository boundary for offline reads and writes.
- [x] Enabled Android Auto Backup / device transfer for the app database only. Android uses the device backup transport and Google account configured in Android settings; backup availability depends on device/OEM backup settings.
- [ ] Add encrypted backup export/restore with user-controlled recovery before offering independent Google Drive backup.
- [ ] Connect typed Firestore repositories and WorkManager synchronization after strict rules and conflict policy are tested.

The app does not email financial records or back up Firebase authentication tokens. Android Auto Backup is not an app-level guarantee of continuous cloud sync.

## Cross-platform product requirement

- [x] Recorded the product requirement: GaGa Wallet must remain usable on the web and installable on Windows and iOS, in addition to the Android app.
- [ ] Audit and test the existing web manifest, service worker, responsive layouts and offline behavior for Windows browser installation and iOS Add to Home Screen.
- [ ] Keep authentication, Firestore paths, field names, currency/number formatting and authorization semantics consistent across clients.
- [ ] Define shared API/data contracts before adding platform-specific features.
- [ ] Evaluate a native iOS client only after Android core flows and shared backend contracts are stable.

## Remaining implementation

- [ ] Implement typed Firestore models/repositories for transactions, budgets, loans, assets, goals, bills, wallet records and people ledgers.
- [ ] Add application-layer encryption for sensitive local records and safe draft synchronization; Room currently provides structured local persistence, not database encryption.
- [ ] Add strict Firestore schema validation and automated rules tests.
- [ ] Design and deploy a trusted server-authoritative double-entry ledger before any money movement.
- [ ] Implement provider integrations only after verifying licensed partners, API contracts and security requirements.
- [ ] Add biometric re-authentication and secure key handling where appropriate.
- [ ] Add unit, integration, UI, security and physical-device tests.
- [ ] Complete privacy policy, Data safety, financial features declarations and Play Console review.
- [ ] Produce a release-signed Android App Bundle and verify it in Play testing tracks.

## Non-production boundary

The native app is still a development build. All displayed amounts are placeholders. No real-money operation is enabled. Never treat local state as a ledger or display an optimistic transaction as settled before backend confirmation.

No production Firebase rules/data, Hosting deployment, website deployment, main-branch merge or Play Store publication has been changed by this work.
