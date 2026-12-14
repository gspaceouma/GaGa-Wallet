# Native Firebase Android setup

This branch uses the Firebase Android client SDKs for Authentication and Cloud Firestore. The app must never contain a Firebase Admin service-account key, private key, service-account JSON, or privileged server credential.

## Required Firebase Console action

1. Open the `gaga-fintech` Firebase project.
2. Add a new Android app registration for the exact application ID that will be used in Google Play.
3. The current branch uses `app.gagafinance.android` as a provisional application ID. Confirm it against Play Console before creating the registration; changing the ID after publication would create a different app.
4. Download the generated `google-services.json`.
5. Place it at `app/google-services.json` in this repository's development branch. Do not commit any Admin SDK JSON or private key.
6. Enable Email/Password under Firebase Authentication if that is the intended sign-in method.
7. Confirm the Firestore database and rules are appropriate for native client access.

## Current code boundary

- Firebase Auth and Firestore Android client dependencies are declared in `app/build.gradle.kts`.
- `FirebaseClient` provides email/password sign-in, account creation, password reset, sign-out, and user-UID-scoped collection/profile references.
- Collection names are allowlisted to the collections present in the supplied website source.
- Firestore Security Rules remain authoritative. A client UID path is not a substitute for validated rules.
- The app treats Firebase as unconfigured until the native app registration and configuration file are present.
- No transaction, transfer, payment, card issuance, or spendable-balance mutation is implemented by this client boundary.

## Remaining Firebase security work

Before connecting user data, add and test strict schema validation for every collection, App Check enforcement after validating legitimate clients, indexes, account recovery flows, rate limits, audit controls, and backup/recovery procedures. The supplied website rules provide basic UID ownership but broad document validation; they must not be assumed production-grade.

Financial operations require a separately deployed trusted backend with idempotency, authorization, limits, ledger posting, immutable audit history, reconciliation and reversal workflows. Never implement those privileged operations by trusting Android client writes.

## Credential handling

The previously exposed Admin service-account key has been reported revoked by the project owner. Do not reuse it or upload another private key. If server-side credentials are later required, use a managed runtime identity or a protected secret manager and least-privilege access.
