# GaGa Wallet — Cross-platform product strategy

## Product commitment

GaGa Wallet is one product with multiple supported clients. The web version must remain usable and maintained. The product must be installable/usable on Windows and iOS as well as Android.

Current delivery priority: **native Android first**. This does not authorize removing, replacing, or abandoning the existing web/PWA source.

## Supported client targets

| Target | Delivery approach | Status |
| --- | --- | --- |
| Web browsers | Existing responsive Firebase web app | Existing source retained; audit and parity work required |
| Windows | Installable Progressive Web App (PWA) from supported desktop browsers | Planned verification; no separate Windows executable promised yet |
| iOS | Responsive web app installable using Add to Home Screen; later evaluate a native iOS client | PWA verification required; native iOS not started |
| Android | Native Kotlin + Jetpack Compose application | Current active development target |

A PWA installed on Windows or iOS remains the web client packaged by the operating system/browser. It is not equivalent to a signed Windows Store or Apple App Store native application. Any later native iOS/Windows app is a separate delivery decision.

## Shared identity and data contract

- Firebase project: `gaga-fintech`.
- Authentication: existing email/password identity; future providers must map to the same Firebase UID.
- User data root: `users/{uid}`.
- Collections: `transactions`, `budgets`, `loans`, `assets`, `goals`, `bills`, `wallet_txns`, `people`, `people_txns`.
- Profile: `users/{uid}/profile/main`.
- Preserve field names and meanings from the audited production web source unless a versioned migration is designed.
- All clients must obey the same server-side Firestore rules. Client-side UID filtering is defense-in-depth, not authorization.
- Avoid platform-specific data models that cannot be represented by the shared contract. Version schema changes and test web/Android compatibility.

## Financial safety invariants

- Room/local browser storage is a cache and offline draft store, never the authoritative ledger.
- Offline operations cannot settle transfers, alter spendable balances, or claim provider confirmation.
- Financial state changes must be validated by a trusted server and idempotent across all clients.
- Never ship Admin credentials, payment secrets, private signing keys or service-account files in any client.
- Keep user records isolated by Firebase UID; clear or quarantine account-specific local state on sign-out/account switch.
- Use a consistent audit trail and conflict policy across clients.

## Cross-platform release gates

1. Keep the original web source and hosting configuration in version control.
2. Test responsive layouts and PWA manifest/service worker on desktop browsers and iOS Safari.
3. Verify Windows installation and launch behavior in supported browsers.
4. Verify iOS Add to Home Screen, safe-area layout, offline shell, authentication redirects and push-notification limitations.
5. Maintain shared schema fixtures and compatibility tests for web and Android.
6. Do not claim native Windows/iOS app availability until separately built, signed and tested.
7. Do not change production Hosting, Firestore rules/data or publish any store build without explicit owner approval.

## Current sequencing

1. Complete Android local persistence, authenticated sync and safe conflict handling.
2. Complete Android feature parity and physical-device validation.
3. Audit and repair web/PWA installation and compatibility without replacing the web app.
4. Validate Windows and iOS PWA installation.
5. Evaluate native iOS after shared backend contracts and Android flows are stable.
