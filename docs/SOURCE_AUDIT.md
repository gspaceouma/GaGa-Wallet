# GaGa Wallet — Source Audit

Audit basis: user-supplied `gaga-wallet-site-prod.zip`, inspected 2026-12-15.
This document records what the supplied source actually implements. It is not a security certification or a claim that the application is production-ready.

## 1. Source structure

- Static web/PWA frontend in `public/`.
- Shared application logic in `public/js/app.js`.
- Feature renderers in `public/js/pages/`.
- Styling in `public/css/style.css`.
- Firebase Hosting configuration in `firebase.json`.
- Firestore rules in `firestore.rules`.
- Service worker and web app manifest in `public/sw.js` and `public/manifest.webmanifest`.
- The source includes a Google Search Console verification HTML file.

The supplied archive does not contain an Android project or native Kotlin source.

## 2. Existing user-facing feature map

| Feature | Source implementation |
| --- | --- |
| Dashboard | Aggregated personal finance summaries, income/expense and category charts |
| Transactions | Manual income/expense records, filters, search and CSV export |
| Budget tracker | Monthly budget and per-category limits |
| Loans | Lent/borrowed records and repayment status |
| Savings goals | Targets and manually updated saved amounts |
| Mobile banking | bKash, Nagad and Rocket balance/transaction records |
| Bills | Due dates, recurring flag, reminders and mark-paid action |
| People ledger | Contacts, lent/borrowed/paid/returned records and CSV import/export |
| Summary | Aggregate people-ledger report and CSV export |
| Markets | Manually entered stock/crypto/forex/commodity holdings and values |
| AI advisor | Local rule-based text responses derived from the user's stored totals |
| Settings | Profile, currency, appearance, budget and preferences |
| Instructions | In-app usage guide |

## 3. Firebase architecture found in source

- Firebase project ID: `gaga-fintech`.
- Web client uses Firebase JavaScript SDK 10.14.1 compat libraries.
- Authentication uses Firebase email/password.
- Persistence uses Cloud Firestore browser persistence.
- The shared collection helper addresses `users/{uid}/{collection}`.
- Collections read by the app: `transactions`, `budgets`, `loans`, `assets`, `goals`, `bills`, `wallet_txns`, `people`, and `people_txns`.
- Profile document: `users/{uid}/profile/main`.
- The source initializes Firebase Analytics where available.
- Firestore rules restrict each user to their own UID subtree and allow only the named collections.

The supplied rules enforce basic per-user ownership, but their write validation is broad: allowed documents may contain up to 30 keys without detailed field/type/range validation. The rules do not implement a server-authoritative financial ledger, payment authorization, provider verification, transaction limits, idempotency, reconciliation or immutable audit history.

## 4. Important functional boundaries

The supplied code records personal finance information. It does not demonstrate:
- Real transfers or payments to/from banks or mobile financial services.
- Live provider balance retrieval for bKash, Nagad or Rocket.
- Issued or tokenized virtual/physical cards.
- Executable lending or repayment settlement.
- Live market quotes or brokerage execution.
- A remote generative-AI service; the AI advisor is rule-based client-side logic.
- A server-authoritative double-entry ledger.

The native app must preserve the existing tracking features while clearly separating tracked/manual values from verified provider balances and settled transactions. Offline edits may be queued as drafts, but must not be shown as completed money movement or alter spendable balances before server authorization.

## 5. Native implementation direction

- Rebuild the product as one native Kotlin/Jetpack Compose Android app.
- Use a single navigation structure for Dashboard, Activity, Wallet, AI and More, with feature destinations grouped coherently.
- Reproduce the existing dark/light appearance, teal accent, Bengali currency formatting and responsive information hierarchy.
- Implement Firebase Authentication and Firestore through native Android SDKs only after confirming project configuration and rules.
- Keep Firebase Admin credentials and all privileged secrets off-device and out of the repository.
- Introduce validated repository/data layers and explicit loading, empty, offline, error and retry states.
- Keep all money movement disabled until a trusted backend and licensed/provider integrations are designed, tested and approved.

## 6. Security and release blockers

1. A Firebase Admin service-account JSON was uploaded alongside the source. Its private key must be treated as exposed and revoked/deleted in Google Cloud IAM immediately. Do not add it to Git, the APK, Firebase Hosting, or CI artifacts. The app does not need Admin SDK credentials.
2. Confirm the Android application ID against the actual Google Play Console entry before release. The current native starter's application ID is provisional.
3. Review and tighten Firestore rules with schema validation and tests before connecting the native app.
4. Confirm Firebase Authentication providers, authorized domains, App Check posture, Firestore database region, indexes and backup/recovery.
5. Design a server-authoritative ledger and provider integration contracts before enabling payments, transfers, cards or lending.
6. Complete automated tests, emulator/device tests, accessibility, privacy/data safety review, signed AAB verification and Play testing before any production release.

## 7. Source archive limitations

The archive provides the web frontend, client Firebase configuration, Hosting configuration and Firestore rules. It does not include a backend service implementation, payment-provider credentials/contracts, a financial ledger service, Android signing material or proof of live provider integrations.
