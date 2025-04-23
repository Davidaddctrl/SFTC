import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("com.google.devtools.ksp")
    id("androidx.room")
    kotlin("plugin.serialization") version "2.1.10"
}


kotlin {
    androidTarget {
        room.schemaDirectory("$projectDir/schemas")
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
        configurations {
            create("cleanedAnnotations")
            implementation {
                exclude(group = "org.jetbrains", module = "annotations")
            }
        }
    }

    jvm("desktop") {
        room.schemaDirectory("$projectDir/schemas")
    }
    applyDefaultHierarchyTemplate()

    sourceSets {
        val commonMain by getting
        val desktopMain by getting
        val javaFxVersion = "21.0.4"
        val platform = org.gradle.internal.os.OperatingSystem.current()
        val javafxPlatform = when {
            platform.isWindows -> "win"
            platform.isMacOsX -> "mac"
            platform.isLinux -> "linux"
            else -> throw GradleException("Unsupported OS: $platform")
        }

        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)
            implementation(compose.material3)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.kotlinx.datetime)
            implementation(libs.androidx.room.compiler)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.cio)
            implementation(libs.ktor.server.content.negotiation)
            api(libs.androidx.room.runtime)
            implementation(libs.ktor.client.cio)
            implementation(libs.ktor.server.cors)
            implementation(libs.slf4j.android)
            implementation(libs.coil3.coil.compose)
            implementation(libs.androidx.material3.window.size.klass)
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.logback.classic)
            implementation("org.openjfx:javafx-controls:$javaFxVersion:$javafxPlatform")
            implementation("org.openjfx:javafx-swing:$javaFxVersion:$javafxPlatform")
            implementation("org.openjfx:javafx-web:$javaFxVersion:$javafxPlatform")
            implementation("org.openjfx:javafx-base:$javaFxVersion:$javafxPlatform")
            implementation("org.openjfx:javafx-graphics:$javaFxVersion:$javafxPlatform")
            implementation("org.openjfx:javafx-media:$javaFxVersion:$javafxPlatform")
            //implementation(libs.coil.svg)
        }

        desktopMain.resources.srcDirs("composeApp/src/desktopMain/resources")
    }
}

android {
    namespace = "com.davidlukash.bankapp"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        defaultConfig {
            applicationId = "com.davidlukash.bankapp"
            sourceCompatibility = JavaVersion.VERSION_1_8
            targetCompatibility = JavaVersion.VERSION_1_8
            minSdk = libs.versions.android.minSdk.get().toInt()
            targetSdk = libs.versions.android.targetSdk.get().toInt()
            versionCode = 12
            versionName = "0.3.0"
            room.schemaDirectory("$projectDir/schemas")
        }
        packaging {
            resources {
                excludes += "/META-INF/{AL2.0,LGPL2.1}"
                excludes += "META-INF/INDEX.LIST"
            }
        }
        buildTypes {
            getByName("release") {
                isMinifyEnabled = false
                isShrinkResources = false
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro"
                )
            }
        }
        buildFeatures {
            compose = true
        }
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    debugImplementation(libs.androidx.ui.tooling)
    //    implementation(libs.androidx.ui.android)
//    implementation(libs.androidx.room.runtime)

    ksp(libs.androidx.room.compiler.v270alpha01)
}

//compose.resources {
//    publicResClass = true
//    packageOfResClass = "com.davidlukash.bankapp"
//    generateResClass = auto
//}

compose.desktop {
    application {
        mainClass = "com.davidlukash.bankapp.MainKt"
        jvmArgs += listOf(
            "-Xms512m",  // Set initial heap size to 512 MB
            "-Xmx4g"     // Set maximum heap size to 2 GB
        )
        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "Simple Finance - Take Control"
            packageVersion = "0.3.0"
            windows {
                perUserInstall = true
                iconFile =
                    File("D:\\IdeaProjects\\BankAppCompose\\composeApp\\src\\commonMain\\composeResources\\drawable\\ic_launcher_foreground.ico")
                menu = true
                menuGroup = "Simple Finance - Take Control"
                shortcut = true
                upgradeUuid = "0e4c9931-8755-4208-8c99-3187556208d2"
            }
        }
    }
    room {
        schemaDirectory("$projectDir/schemas")
    }
}
