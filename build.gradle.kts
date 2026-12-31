plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

// Keep heavy build intermediates off iCloud Drive ("Documents - ...") to prevent file-sync conflicts and stalls.
allprojects {
    if (rootDir.absolutePath.contains("Documents - ")) {
        layout.buildDirectory.set(
            file("${System.getProperty("user.home")}/.cache/android-builds/DiaChiConnect/${project.name}")
        )
    }
}
