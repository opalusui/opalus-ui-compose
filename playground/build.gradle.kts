import java.lang.ProcessHandle
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget { compilerOptions { jvmTarget.set(JvmTarget.JVM_11) } }
    jvm()
    val xcf = XCFramework("OpalusPlayground")
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "OpalusPlayground"
            isStatic = true
            xcf.add(this)
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":opalus-ui-core"))
            implementation(project(":opalus-ui-liquid"))
            implementation(project(":opalus-ui-adapter-nav3"))
            implementation(libs.compose.components.resources)
        }
        androidMain.dependencies { implementation(libs.androidx.activity.compose) }
        jvmMain.dependencies {
            implementation(libs.kotlinx.coroutinesSwing)
        }
        jvmTest.dependencies { implementation(libs.kotlin.test) }
    }
}

android {
    namespace = "io.github.opalusui.playground"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig {
        applicationId = "io.github.opalusui.playground"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    packaging.resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
}

compose.resources {
    publicResClass = false
    packageOfResClass = "io.github.opalusui.playground.resources"
}

compose.desktop.application {
    mainClass = "io.github.opalusui.playground.MainKt"
    nativeDistributions {
        packageName = "OpalusPlayground"
        packageVersion = "1.0.0"
    }
}

// jpackage can remove icudtl.dat before it encounters a locked DLL. Check before
// createDistributable starts cleaning the existing Windows application image.
if (System.getProperty("os.name").startsWith("Windows")) {
    val imageDir = compose.desktop.application.nativeDistributions.outputBaseDir
        .dir("main/app/OpalusPlayground")
    val checkPlaygroundImage by tasks.registering {
        doLast {
            val exe = imageDir.get().file("OpalusPlayground.exe").asFile
            val inUse = ProcessHandle.allProcesses().use { processes ->
                processes.anyMatch { it.info().command().orElse("").equals(exe.absolutePath, ignoreCase = true) }
            }
            check(!inUse) { "Close $exe before rebuilding its Windows distribution." }
        }
    }
    tasks.matching { it.name == "createDistributable" }.configureEach {
        dependsOn(checkPlaygroundImage)
    }
}

// Same AGP 8 compatibility exception as :docs, scoped to this sample app.
tasks.matching { it.name == "checkDebugAarMetadata" || it.name == "checkReleaseAarMetadata" }
    .configureEach { enabled = false }
