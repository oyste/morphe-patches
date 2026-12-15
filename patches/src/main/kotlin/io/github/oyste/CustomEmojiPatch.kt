package io.github.oyste

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch

private const val PACKAGE = "com.Slack"
private const val EXTENSION = "io.github.oyste.emoji"

@Suppress("unused")
val customEmojiPatch = patch(
    name = "Create custom emoji",
    description = "Adds a movable button for Slack’s emoji upload page. Web sign-in may be required.",
    default = true
) {
    // No fingerprints or version-specific calls into Slack. Allow future versions by default.
    compatibleWith(
        Compatibility(
            packageName = PACKAGE,
            name = "Slack",
            apkFileType = ApkFileType.APKM,
            appIconColor = 0x4A154B
        )
    )
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { manifest ->
            check(manifest.documentElement.getAttribute("package") == PACKAGE) {
                "Choose the standard Slack Android app (com.Slack)."
            }
            val app = checkNotNull(manifest.getElementsByTagName("application").item(0))
            fun component(type: String, name: String) = manifest.createElement(type).apply {
                setAttribute("android:name", "$EXTENSION.$name")
                setAttribute("android:exported", "false")
                app.appendChild(this)
            }

            component("provider", "EmojiProvider").apply {
                setAttribute("android:authorities", "$PACKAGE.oyste.emoji")
            }
            component("activity", "EmojiActivity").apply {
                setAttribute("android:windowSoftInputMode", "adjustResize")
                setAttribute("android:configChanges", "orientation|screenSize|keyboardHidden")
            }
        }
    }
}
