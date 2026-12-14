# GaGa Wallet for Android

Native Android foundation for a unified GaGa Wallet application, built with Kotlin and Jetpack Compose.

## Current status

This branch establishes the Android app shell and Play-target baseline. It is **not yet a production financial application**. Dashboard values are sample placeholders; no deposits, withdrawals, transfers, card issuance, or bill payments are enabled.

## Android build

- Android Gradle Plugin 8.10.1
- Kotlin 2.1.20 with Compose compiler plugin
- JDK 17
- Compile SDK 36 / target SDK 36
- Minimum SDK 23

Open the project in a compatible Android Studio installation and sync Gradle. CI builds a debug APK. A release-signed AAB is intentionally gated until the package ID, Play App Signing configuration, and release credentials are confirmed.

## Product architecture

The target product is one unified wallet with a consistent navigation and account model:

- Home and consolidated balance
- Wallet accounts and supported currencies
- Activity, transactions and receipts
- Transfers and payments through approved providers
- Budgets, savings and financial goals
- Bills and lending
- Markets, portfolio and reports
- AI-assisted insights
- Virtual cards through a licensed issuer
- Profile, privacy and security

## Financial safety requirements

The Android client must never be the source of truth for money. A trusted backend must authorize each operation and maintain a server-side, auditable double-entry ledger. Transaction APIs must enforce authentication, authorization, idempotency, limits, replay protection, reconciliation and reversal handling. Secrets and privileged service credentials must never be embedded in the APK.

Offline mode may show cached information and queue non-authoritative drafts; it must not confirm transfers or alter spendable balances.

## Configuration

No service-account credentials, private keys, payment secrets, or production user data belong in this repository. Integrations are added only after the backend and provider contracts are inspected and verified.
