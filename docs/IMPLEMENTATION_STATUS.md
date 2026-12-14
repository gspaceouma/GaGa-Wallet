# GaGa Wallet implementation status

## Completed in the native foundation

- [x] Created a dedicated native Android development branch.
- [x] Established Kotlin, Jetpack Compose and Material 3 app shell.
- [x] Consolidated top-level navigation into Home, Activity, Wallet, AI and More.
- [x] Replaced the initial placeholder navigation with native feature entry points and explicit unconnected/empty states.
- [x] Rebranded the Android shell to GaGa Wallet and retained the supplied dark navy/teal visual direction.
- [x] Set compile SDK and target SDK to Android 16 / API 36.
- [x] Disabled cleartext network traffic and Android backup by default.
- [x] Added Android debug-build CI and corrected SDK provisioning so the workflow reaches Gradle.
- [x] Audited the supplied website source and documented its feature/data model and functional boundaries.
- [x] Added Firebase Android Authentication and Firestore client SDK dependencies.
- [x] Added a client-only Firebase boundary for email/password sign-in, account creation, password reset, sign-out and UID-scoped Firestore references.
- [x] Added native sign-in, account creation, password reset and sign-out UI with unconfigured/loading/error states.
- [x] Documented native Firebase registration and credential handling requirements.
- [x] Kept all displayed balances as explicit demo placeholders; no financial transaction actions are enabled.

## Notifications foundation\n\n- [x] Added Firebase Cloud Messaging Android client dependency.\n- [x] Registered a non-exported Firebase messaging service for push delivery.\n- [ ] Add runtime notification permission onboarding for Android 13 and later.\n- [ ] Register and rotate FCM tokens through an authenticated, rules-protected backend endpoint.\n- [ ] Add trusted server event producers for bill reminders, account/security alerts and user-requested activity notifications.\n- [ ] Test foreground, background, terminated-app delivery, notification taps and token refresh on physical devices.\n\nPush delivery is not active until the Firebase Android app configuration and trusted message sender are configured. The app must not send money movement notifications based solely on client-generated events.\n\n## Waiting for owner-provided setup

- [ ] Confirm the final Google Play application ID. The current `app.gagafinance.android` value is provisional.
- [ ] Register that exact Android application ID in Firebase project `gaga-fintech` and add its `google-services.json` to the app module.
- [ ] Confirm Firebase Authentication email/password provider is enabled.
- [ ] Confirm Firestore database configuration and approve a tested, strict ruleset for native clients.

## Remaining implementation

- [ ] Add native sign-in, sign-up, password reset and persistent session UI with loading/error states.
- [ ] Implement typed Firestore models/repositories for transactions, budgets, loans, assets, goals, bills, wallet records and people ledgers.
- [ ] Implement encrypted local persistence, offline read cache and safe draft synchronization.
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
