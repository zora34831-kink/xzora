# XZORA Family Connection

## What the apps do

- XZORA Kids signs in with Google, shows the signed-in account, and only registers after the device owner checks consent and taps **Izinkan koneksi perangkat**.
- XZORA Control signs in with the same Google account and listens to that account's device list in Realtime Database.
- The Kids registration publishes the Android device ID, model, manufacturer, battery percentage, consent state, and online/last-seen status.
- The owner can sign out and remove the app. This implementation does not hide the Kids app or bypass Android permissions.

## One-time Firebase Console setup

Project: `xzora-a493e`

1. Open Firebase Console → Authentication → Sign-in method.
2. Enable **Google** and save.
3. In Project settings → Your apps, add the SHA-1 certificate fingerprint for the certificate used to sign the installed APK. The Google OAuth Android client must match the exact package name (`com.xzora.app` and `com.xzora.kids`) and SHA-1.
4. Open Realtime Database → Rules.
5. Publish the contents of `database.rules.json` in this repository. These rules let an authenticated Google account read/write only its own `families/{uid}` branch.
6. Rebuild and install both APKs after the OAuth fingerprints have been registered.

## Pairing steps

1. Sign in to XZORA Kids with the family Google account.
2. Confirm the account shown on screen.
3. Check the consent box and tap **Izinkan koneksi perangkat**.
4. Sign in to XZORA Control with that same Google account.
5. The registered device should appear in the live device list. Tap its row to select it.

## Notes

- Both apps must use the same Firebase project and same Google account. Different Google accounts have different Firebase UIDs and therefore separate device lists.
- If Google login reports `DEVELOPER_ERROR` or error 10, the OAuth Android package/SHA-1 configuration is incomplete or mismatched.
- If registration reports `Permission denied`, publish the Realtime Database rules above and verify Google sign-in is enabled.
- Remote Config parameters documented in `FIREBASE_REMOTE_CONFIG.md` are separate from family device registration.
