import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    // Add the Google services Gradle plugin
    alias(libs.plugins.googleServices)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            binaryOption("bundleId", "org.sports_management.ComposeApp")
        }
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        moduleName = "composeApp"
        browser {
            val rootDirPath = project.rootDir.path
            val projectDirPath = project.projectDir.path
            commonWebpackConfig {
                outputFileName = "composeApp.js"
                devServer = (devServer ?: KotlinWebpackConfig.DevServer()).apply {
                    static = (static ?: mutableListOf()).apply {
                        // Serve sources to debug inside browser
                        add(rootDirPath)
                        add(projectDirPath)
                    }
                }
            }
        }
        binaries.executable()
    }
    
    sourceSets {
        
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            // Import the Firebase BoM
            //implementation(project.dependencies.platform(libs.firebase.bom))

            implementation(libs.firebase.analytics)
            implementation(libs.firebase.ui.auth)
            implementation(libs.koin.androidx.compose)
            implementation(libs.kotlinx.coroutines.android)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(project.dependencies.platform(libs.firebase.bom))
            //implementation(libs.firebase.auth)
            implementation(libs.koin.compose.multiplatform)
            implementation(libs.kotlinx.coroutines.core)
            implementation("dev.gitlive:firebase-auth:2.1.0")

//            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.6.4")
        }
        jsMain.dependencies {
            implementation("dev.gitlive:firebase-auth:2.1.0")
        }
//        val iosX64Main by getting
//        val iosArm64Main by getting{
//            dependencies {
//                implementation(libs.kotlinx.coroutines.core)
//                implementation(libs.kotlinx.coroutines.android)
//                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.6.4")
//            }
//        }
//        val iosSimulatorArm64Main by getting
//        val iosMain by creating {
//            dependsOn(commonMain.get())
//            iosX64Main.dependsOn(this)
//            iosArm64Main.dependsOn(this)
//            iosSimulatorArm64Main.dependsOn(this)
//
//            dependencies {
//                implementation(libs.kotlinx.coroutines.core)
//                implementation(libs.kotlinx.coroutines.android)
//                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.6.4")
//            }
//        }
    }
}

android {
    namespace = "org.sports_management"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.sports_management"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.firebase.auth.ktx)
    debugImplementation(compose.uiTooling)
}

