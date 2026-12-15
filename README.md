# Oyste Patches

[Add to Morphe Manager](https://morphe.software/add-source?github=oyste/morphe-patches) · [Releases](https://github.com/oyste/morphe-patches/releases) · [Report a problem](https://github.com/oyste/morphe-patches/issues)

**Create custom emoji** adds a small, movable **☺+** button inside Slack for Android. It opens [Slack’s emoji customization page](https://slack.com/customize/emoji) inside the app, with Android’s file picker for image uploads. Slack handles sign-in, workspace permissions, naming and saving. This is an independent project.

## Installation

1. In Morphe Manager, open **Sources → + → Remote** and paste the repository URL below. Enable automatic source updates.

   ```text
   https://github.com/oyste/morphe-patches
   ```

2. Select Slack (`com.Slack`) and a clean copy of the app for your device. Use the full package if it comes as split APKs. Select **Create custom emoji**, patch and install.
3. Open Slack and tap **☺+**. Drag it to move it, or hold it to hide it until the Slack process restarts.
4. Sign in on Slack’s web page if prompted. Check the workspace before uploading. If sign-in redirects you elsewhere within Slack, tap **Add emoji** in the toolbar to return.
5. On the page, choose **Add Emoji → Upload Image**, pick an image, give it a name and save. Pinch to zoom if needed. Tap **Close** to return to Slack.

Android generally requires uninstalling the Play Store copy before installing a differently signed build. That removes local data and signs you out. Check that you can sign back in first. Keep your Morphe signing key for future installs. Managed devices and workspaces may disallow modified apps.

## Sign-in and compatibility

- The patch does not extract your Slack token. The web page may require its own sign-in. Keep Android System WebView up to date. If your identity provider requires an external browser, tap **Browser**, enable **Desktop site** and finish there.
- Your workspace must [allow custom emoji](https://slack.com/help/articles/206870177-Add-custom-emoji-and-aliases-to-your-workspace). No extra Android storage or overlay permission is needed.
- The patch uses two private Android components and no Slack-specific method names. It accepts any standard Slack version. That does not guarantee compatibility with every version. The public repo contains no Slack APK.
- Initial testing covered patching and launching Slack 21.01.20.0 on an emulator. A current Slack build and a signed-in workspace upload still need verification.

## Updates

[GitHub Actions](.github/workflows/release.yml) checks [Slack’s Android release notes](https://slack.com/release-notes/android) daily at 06:37 UTC. When Slack publishes a newer version, the workflow builds the bundle, applies it to a generated Android test app with that version, verifies both private components and the extension DEX, and publishes a refreshed signed bundle. The [tracked version](slack-release.txt) is a release-notes marker, not a tested Slack APK version. A failed check stops publication. Breaking changes in Slack or its web UI can still require a code fix.

Morphe Manager can refresh this source automatically. To upgrade the installed app, patch the new original Slack package again with the same source and signing key.

## Development

Use JDK 21, Android SDK command-line tools and the included Gradle wrapper. Set `ANDROID_HOME` to the SDK directory.

```sh
./gradlew :patches:buildAndroid
bash tests/smoke.sh "patches/build/libs/patches-$(awk '/^version =/ {print $3}' gradle.properties).mpp"
```

The Kotlin patch lives in [patches](patches/src/main/kotlin/io/github/oyste). The Android code lives in [extensions](extensions/extension/src/main/java/io/github/oyste/emoji). A `feat:` or `fix:` commit on main triggers a release. The release job uses the repository’s `MORPHE_SIGNING_KEY` secret.

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/oyste/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Slack**](PATCHES.md#slack-comslack) | 1 | — | [`com.Slack`](https://play.google.com/store/apps/details?id=com.Slack) |
<!-- PATCHES_END -->

Based on the [Morphe patch template](https://github.com/MorpheApp/morphe-patches-template). Distributed under [GPLv3](LICENSE) with the upstream [notice](NOTICE).
