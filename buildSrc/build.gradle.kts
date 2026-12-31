plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("telegramBuildPlugin") {
            id = "org.telegram.build-plugin"
            implementationClass = "org.telegram.plugin.TelegramBuildPlugin"
        }
        register("telegramBuildAppPlugin") {
            id = "org.telegram.build-app-plugin"
            implementationClass = "org.telegram.plugin.TelegramBuildAppPlugin"
        }
    }
}

repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation(gradleApi())
    implementation("com.android.tools.build:gradle:9.5.2")
    implementation("com.android.tools:sdk-common:32.5.2")
    // buildSrc's runtime classpath is a parent of the main buildscript, so keep
    // the Kotlin Gradle plugin aligned with the root build (otherwise AGP's
    // transitive KGP 2.2.10 shadows it and built-in Kotlin cannot read 2.4 metadata).
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    implementation("com.google.code.gson:gson:2.15.0")
}
