# Native Firebase Android setup

The native Android client is registered in Firebase project `gaga-fintech` with application ID `gagawallet.app`.

## Android build configuration

- Root `build.gradle.kts` declares `com.google.gms.google-services` version `4.6.0` with `apply false`.
- App module `app/build.gradle.kts` applies `com.google.gms.google-services`.
- Firebase Android BoM is `35.2.0`; Auth, Firestore, Messaging and Analytics use BoM-managed versions.
- The Firebase client file is stored at `app/google-services.json`.
- The app's `applicationId` is `gagawallet.app`. The Kotlin/Android `namespace` remains `app.gagafinance.android`; these values serve different purposes and do not need to match.
- Debug and release variants share the registered application ID so the same Firebase client configuration is selected for both.

## Required Firebase Console checks

1. Confirm the Android app registration in project `gaga-fintech` is `gagawallet.app`.
2. Confirm Email/Password is enabled under Firebase Authentication if that is the intended sign-in method.
3. Confirm the Firestore database and its rules are appropriate for native client access.
4. Configure API-key restrictions and authorized OAuth clients as appropriate for the production application.

## Current code boundary

- Firebase Auth and Firestore Android client SDKs are used; no Admin SDK or privileged server credential is included.
- `FirebaseClient` provides email/password sign-in, account creation, password reset, sign-out, and UID-scoped collection/profile references.
- Collection names are allowlisted to collections present in the supplied website source.
- Firestore Security Rules remain authoritative. A client UID path is not a substitute for validated rules.
- Analytics SDK is included, but automatic Analytics collection is disabled in the manifest until an explicit in-app consent flow and privacy disclosure are implemented.
- No transaction, transfer, payment, card issuance, or spendable-balance mutation is implemented by this client boundary.

## Remaining Firebase security work

Before connecting user data, add and test strict schema validation for every collection, App Check enforcement after validating legitimate clients, indexes, account recovery flows, rate limits, audit controls, and backup/recovery procedures. The supplied website rules provide basic UID ownership but broad document validation; they must not be assumed production-grade.

Financial operations require a separately deployed trusted backend with idempotency, authorization, limits, ledger posting, immutable audit history, reconciliation and reversal workflows. Never implement those privileged operations by trusting Android client writes.

## Credential handling

The previously exposed Admin service-account key has been reported revoked by the project owner. Do not reuse it or upload another private key. The Firebase client configuration file contains app/project identifiers and a client API key, not an Admin private key. Keep API-key restrictions and Firebase Security Rules in place. If server-side credentials are later required, use a managed runtime identity or a protected secret manager and least-privilege access.
