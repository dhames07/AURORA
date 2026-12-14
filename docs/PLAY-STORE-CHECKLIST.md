# Google Play release checklist

This is a preparation checklist, not a claim of Play approval or publication.

## Before a release candidate

- [ ] Replace `com.aurora.calculator` with the publisher's permanent application ID.
- [ ] Increment `versionCode`; set the user-facing `versionName`.
- [ ] Confirm `targetSdk = 36` or higher against the current Play Console requirement.
- [ ] Install the declared Android SDK Platform 37 and run a clean Gradle sync.
- [ ] Run all JVM tests: `./gradlew testDebugUnitTest`.
- [ ] Run Room and Compose instrumentation tests on supported API levels: `./gradlew connectedDebugAndroidTest`.
- [ ] Test on a small phone, large phone, tablet and landscape orientation.
- [ ] Test process recreation, database persistence, history restore, theme persistence, TalkBack, font scaling and invalid inputs.
- [ ] Review mathematical formulas and financial outputs independently before representing the app as professional financial software.
- [ ] Complete a real currency provider integration before advertising the currency tool as live.
- [ ] Generate and securely protect an upload keystore; never commit it or its passwords.
- [ ] Build a signed release AAB and verify it in Play Console internal testing.
- [ ] Verify R8/minification, adaptive launcher icon, splash, app label and all localized strings.

## Store listing assets to prepare

- App icon: 512 × 512 PNG, opaque, following current Play icon policy.
- Phone screenshots: capture actual running UI on supported Android devices; avoid mock device frames or claims for unimplemented features.
- Feature graphic: prepare to current Play Console requirements.
- Short and full descriptions: accurately describe offline functions and state that currency rates are not currently active.
- App category: Productivity or Tools, selected based on the final listing taxonomy.
- Contact email and support/privacy URLs: publisher-owned and monitored.

## Privacy and Data Safety

The current project contains no account system, ads, analytics or Internet permission. Reassess the Data Safety form if any third-party SDK, analytics, crash reporting, currency provider, cloud backup or advertising is added. Complete the form based on the exact final release binary and provider data practices, not merely the source defaults.

Provide a privacy policy URL if required by the app's final functionality or Play Console declarations. Explain local history storage and whether the app ever transfers calculation inputs, results or device identifiers. Avoid declaring zero collection after adding an SDK without auditing its behavior.

## Testing tracks and final submission

- [ ] Upload the signed AAB to an internal testing track.
- [ ] Check pre-launch report crashes, ANRs, compatibility and accessibility findings.
- [ ] Verify content rating questionnaire answers.
- [ ] Complete target audience, ads declaration, app access and Data Safety sections accurately.
- [ ] Confirm no placeholder/API-key message is presented as a working feature.
- [ ] Review Play Console warnings and policy declarations before production rollout.
