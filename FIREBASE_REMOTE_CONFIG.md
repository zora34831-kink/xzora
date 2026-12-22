# XZORA Remote Update Configuration

Both Android modules use Firebase Remote Config from the existing XZORA Firebase project.

## Parameters

| Key | Type | Purpose |
| --- | --- | --- |
| xzora_announcement_enabled | Boolean | Show or hide the announcement card in both apps |
| xzora_announcement_title | String | Shared announcement title |
| xzora_announcement_message | String | Shared fallback announcement |
| xzora_control_message | String | Optional message shown only in XZORA Control |
| xzora_kids_message | String | Optional message shown only in XZORA Kids |
| xzora_revision | Number | Increase this when publishing a new content/configuration revision |

## Publishing a content/configuration update

1. Open Firebase Console for project xzora-a493e.
2. Open Remote Config.
3. Add or edit the parameters above.
4. Set xzora_announcement_enabled to true to show the announcement, or false to hide it.
5. Publish the changes.

The apps fetch Remote Config on launch. The configured minimum fetch interval is 60 seconds. The app does not need a new APK for these supported text/configuration values.

## APK code updates

A code or native feature change still requires a new APK. GitHub Actions assigns a monotonically increasing build number and Android versionCode, even if VERSION / versionName stays the same. The in-app updater compares the release build number, not only the version name.

Remote Config does not download or execute code, does not replace an APK, and cannot safely add arbitrary new screens or native features by itself. Those require a reviewed APK build.
