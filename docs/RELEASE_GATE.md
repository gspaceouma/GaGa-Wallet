# Release gate

This checklist is intentionally strict. A successful Android compile does not establish financial safety or Play readiness.

## Identity and distribution
- [ ] Confirm whether `app.gagafinance.android` is the existing Play Console application ID. Application IDs cannot be changed after publication.
- [ ] Confirm Play App Signing enrollment and upload-key ownership.
- [ ] Confirm final store listing name, icon, screenshots, privacy-policy URL and support contact.

## Source and backend audit
- [ ] Extract and inspect `gaga-wallet-site-prod.zip`.
- [ ] Compare web product flows with the Android navigation and data model.
- [ ] Review Firebase Auth, Firestore/Realtime Database, Storage, Functions, security rules and indexes.
- [ ] Identify all third-party financial providers, their licenses, supported regions, fees and settlement/reversal contracts.

## Financial controls
- [ ] Implement server-side double-entry ledger with immutable journal entries.
- [ ] Enforce server-side authorization, idempotency keys, limits and replay protection.
- [ ] Add provider webhook signature validation, settlement reconciliation and reversal handling.
- [ ] Add audit events, monitoring, fraud/abuse controls and incident procedures.
- [ ] Keep all privileged keys and payment secrets outside the Android client.

## Quality
- [ ] CI debug build passes.
- [ ] Unit, integration, UI and security tests pass.
- [ ] Test supported Android versions and physical devices.
- [ ] Verify TalkBack, large text, localization, low bandwidth and process-death recovery.
- [ ] Verify no sample balance or mock transaction is presented as real financial data.

## Release
- [ ] Verify Data safety, financial features, permissions and privacy disclosures.
- [ ] Build and inspect a release-signed AAB.
- [ ] Test through Play internal/closed testing and resolve all pre-launch report issues.
- [ ] Publish only after explicit release approval.
