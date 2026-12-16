import de.undercouch.gradle.tasks.download.Download
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.detekt.plugin) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.undercouch.download.plugin) apply false
}

allprojects {
    apply(plugin = "dev.detekt")
    apply(plugin = "de.undercouch.download")


    // The config version is part of the cached file name, so bumping it re-downloads instead of
    // reusing a config cached for an older detekt.
    val detektConfigVersion = "v3"
    val detektConfigFile = "$projectDir/build/config/detektConfig-$detektConfigVersion.yml"

    tasks.register<Download>("downloadDetektConfig") {
        onlyIf { !file(detektConfigFile).exists() }
        src("https://mobile-cdn.churchofjesuschrist.org/android/build/detekt/$detektConfigVersion/detektConfig-latest.yml")
        dest(detektConfigFile)
    }

    extensions.configure<DetektExtension>("detekt") {
        allRules = true
        buildUponDefaultConfig = true
        config.setFrom(files(detektConfigFile))
    }

    tasks.withType<Detekt>().configureEach {
        exclude("**/ui/icons**")
        dependsOn("downloadDetektConfig")

        reports {
            html.required.set(true)
        }
    }
}
