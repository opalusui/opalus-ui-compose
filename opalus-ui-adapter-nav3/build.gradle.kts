group = "io.github.opalusui"
version = "0.5.0"
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("signing")
    id("com.vanniktech.maven.publish") version "0.35.0"
}

kotlin {
    // Android
    androidTarget()

    // Desktop (JVM)
    jvm("desktop")

    // iOS
    iosArm64()
    iosSimulatorArm64()

    // Web (JavaScript)
    js {
        browser()
    }

    // Web (WasmJs)
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":opalus-ui-core"))
            api("org.jetbrains.androidx.navigation3:navigation3-ui:1.2.0")
            api("org.jetbrains.androidx.navigationevent:navigationevent-compose:1.1.0")
        }
        commonTest.dependencies { implementation(libs.kotlin.test) }
    }
}

android {
    namespace = "io.github.opalusui.opalus.ui.adapter.nav3"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}

mavenPublishing {
    publishToMavenCentral()

    if (project.hasProperty("signingInMemoryKey") || project.hasProperty("signing.keyId")) {
        signAllPublications()
    }
    coordinates(group.toString(), "opalus-ui-adapter-nav3", version.toString())
    pom {
        name.set("Opalus UI Navigation 3 Adapter")
        description.set("Compose Multiplatform transitions and gestures for Navigation 3")
        url.set("https://github.com/opalusui/opalus-ui-compose")

        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
                distribution = "https://opensource.org/licenses/MIT"
            }
        }

        developers {
            developer {
                id.set("aquamarinez")
                name.set("Aquamarinez")
            }
        }

        scm {
            url.set("https://github.com/opalusui/opalus-ui-compose")
        }
    }
}
