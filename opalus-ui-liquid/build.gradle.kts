group = "io.github.opalusui"
version = "0.3.10"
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
            api(libs.kyant.backdrop)
            api(libs.kyant.shapes)
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.material3)
            api(libs.compose.ui)
            api(libs.compose.components.resources)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        val desktopMain by getting {
            kotlin.srcDir("src/skikoMain/kotlin")
            kotlin.srcDir("src/nonMobileMain/kotlin")
        }
        val iosArm64Main by getting {
            kotlin.srcDir("src/skikoMain/kotlin")
            kotlin.srcDir("src/iosMain/kotlin")
        }
        val iosSimulatorArm64Main by getting {
            kotlin.srcDir("src/skikoMain/kotlin")
            kotlin.srcDir("src/iosMain/kotlin")
        }
        val jsMain by getting {
            kotlin.srcDir("src/skikoMain/kotlin")
            kotlin.srcDir("src/nonMobileMain/kotlin")
        }
        val wasmJsMain by getting {
            kotlin.srcDir("src/skikoMain/kotlin")
            kotlin.srcDir("src/nonMobileMain/kotlin")
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "io.github.opalusui.opalus.ui.liquid.resources"
}

android {
    namespace = "io.github.opalusui.opalus.ui.liquid"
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
    coordinates(group.toString(), "opalus-ui-liquid", version.toString())
    pom {
        name.set("Opalus UI Liquid")
        description.set("iOS 27 Fluid Glass LiquidTabBar for Compose Multiplatform")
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
