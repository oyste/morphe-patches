# Oyste Patches

[Add to Morphe Manager](https://morphe.software/add-source?github=oyste/morphe-patches) · [Releases](https://github.com/oyste/morphe-patches/releases) · [Report a problem](https://github.com/oyste/morphe-patches/issues)

**Create custom emoji** adds a small, movable **☺+** button inside Slack for Android. It opens [Slack’s emoji customization page](https://slack.com/customize/emoji) inside the app, with Android’s file picker for image uploads. Slack handles sign-in, workspace permissions, naming and saving. This is an independent project.

**Install alongside Slack** gives the patched app its own launcher name (**Slack Emoji**) and Android package (`com.Slack.patched`). Both patches are enabled by default. You can keep using your original Slack with its existing sign-in and notifications.

## Installation

1. In Morphe Manager, open **Sources → + → Remote** and paste the repository URL below. Enable automatic source updates.

   ```text
   https://github.com/oyste/morphe-patches
   ```

2. If you already use this source, tap **Update** on **Oyste Patches** and check that it shows version **1.1.0** or later and at least two patches. Start again with the original Slack package (`com.Slack`). Use the full package if it comes as split APKs.
3. Select **Create custom emoji** and **Install alongside Slack**. Leave other cloning patches off. Patch and install **Slack Emoji**. If Morphe asks you to uninstall the original Slack, cancel and check the source version and selected patches.
4. Open **Slack Emoji** and tap **☺+**. Drag it to move it, or hold it to hide it until the Slack process restarts.
5. Sign in on Slack’s web page if prompted. Check the workspace before uploading. If sign-in redirects you elsewhere within Slack, tap **Add emoji** in the toolbar to return.
6. On the page, choose **Add Emoji → Upload Image**, pick an image, give it a name and save. Pinch to zoom if needed. Tap **Close** to return to Slack.

The two apps have separate data and sessions. Login links may open in the original Slack, and push notifications or file sharing may behave differently in the copy. Managed devices and workspaces may disallow modified apps.

If you already installed an earlier patched version in place of the original Slack, disable **Install alongside Slack** to keep using that package and its data with the same Morphe signing key. Android will reject an in-place update of a Play Store installation signed with a different key.

## Sign-in and compatibility

- The patch does not extract your Slack token. The web page may require its own sign-in. Keep Android System WebView up to date. If your identity provider requires an external browser, tap **Browser**, enable **Desktop site** and finish there.
- Your workspace must [allow custom emoji](https://slack.com/help/articles/206870177-Add-custom-emoji-and-aliases-to-your-workspace). No extra Android storage or overlay permission is needed.
- The patch uses two private Android components and no Slack-specific method names. It accepts any standard Slack version. That does not guarantee compatibility with every version. The public repo contains no Slack APK.
- Both the original and patched copies of Slack 21.01.20.0 installed and launched together on an Android 14 emulator. A current Slack build and a signed-in workspace upload still need verification.

## Updates

[GitHub Actions](.github/workflows/release.yml) checks [Slack’s Android release notes](https://slack.com/release-notes/android) daily at 06:37 UTC. When Slack publishes a newer version, the workflow builds the bundle, applies it to a generated Android test app with that version, checks the separate app ID, launcher label, providers, permissions and extension DEX, tests patching with renaming disabled, and publishes a refreshed signed bundle. The [tracked version](slack-release.txt) is a release-notes marker, not a tested Slack APK version. A failed check stops publication. Breaking changes in Slack or its web UI can still require a code fix.

Morphe Manager can refresh this source automatically. To upgrade the installed app, patch the new original Slack package again with the same source and signing key.

## Development

Use JDK 21, Android SDK command-line tools and the included Gradle wrapper. Set `ANDROID_HOME` to the SDK directory.

```sh
./gradlew :patches:buildAndroid
bash tests/smoke.sh "patches/build/libs/patches-$(awk '/^version =/ {print $3}' gradle.properties).mpp"
```

The Kotlin patch lives in [patches](patches/src/main/kotlin/io/github/oyste). The Android code lives in [extensions](extensions/extension/src/main/java/io/github/oyste/emoji). A `feat:` or `fix:` commit on main triggers a release. The release job uses the repository’s `MORPHE_SIGNING_KEY` secret.

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/oyste/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Slack**](PATCHES.md#slack-comslack) | 2 | — | [`com.Slack`](https://play.google.com/store/apps/details?id=com.Slack) |
<!-- PATCHES_END -->

Based on the [Morphe patch template](https://github.com/MorpheApp/morphe-patches-template). Distributed under [GPLv3](LICENSE) with the upstream [notice](NOTICE).
