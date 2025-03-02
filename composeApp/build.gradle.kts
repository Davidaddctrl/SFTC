import com.google.devtools.ksp.gradle.KspExtension
import org.gradle.kotlin.dsl.support.kotlinCompilerOptions
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig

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
            implementation(libs.compose.charts)
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.logback.classic)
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
            versionCode = 9
            versionName = "0.2.0"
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
//    debugImplementation(compose.uiTooling)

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
        nativeDistributions {
            targetFormats(TargetFormat.Exe)
            packageName = "Simple Finance - Take Control"
            packageVersion = "0.1.0"
            windows {
                iconFile = File("D:\\IdeaProjects\\BankAppCompose\\composeApp\\src\\commonMain\\composeResources\\drawable\\ic_launcher_foreground.ico")
                menu = true
                menuGroup = "Simple Finance - Take Control"
                shortcut = true
            }
        }
    }
    room {
        schemaDirectory("$projectDir/schemas")
    }
}
