import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

val ciVersionCode: Int = providers.gradleProperty("versionCode")
    .orElse(providers.environmentVariable("GITHUB_RUN_NUMBER"))
    .map { it.toIntOrNull()?.coerceAtLeast(1) ?: 1 }
    .getOrElse(1)

val ciVersionName: String = providers.gradleProperty("versionName")
    .orElse("1.0.$ciVersionCode")
    .get()

abstract class GenerateBuildConfigTask : DefaultTask() {
    @get:Input
    abstract val versionCode: Property<Int>

    @get:Input
    abstract val versionName: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val dir = outputDir.get().asFile.resolve("com/arsene/stockcaisse")
        dir.mkdirs()
        val safeVersion = versionName.get().replace("\"", "\\\"")
        val file = dir.resolve("BuildConfig.kt")
        file.writeText(
            """
            package com.arsene.stockcaisse

            object BuildConfig {
                const val VERSION_CODE: Int = ${versionCode.get()}
                const val VERSION_NAME: String = "$safeVersion"
                const val APP_NAME: String = "Stock & Caisse Pro"
                const val SCHEMA_VERSION: Int = 1
            }
            """.trimIndent() + "\n",
            Charsets.UTF_8
        )
    }
}

val generateBuildConfig = tasks.register<GenerateBuildConfigTask>("generateBuildConfig") {
    versionCode.set(ciVersionCode)
    versionName.set(ciVersionName)
    outputDir.set(layout.buildDirectory.dir("generated/buildconfig/kotlin"))
}

kotlin {
    androidTarget {
        @Suppress("OPT_IN_USAGE")
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    jvm("desktop") {
        @Suppress("OPT_IN_USAGE")
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        val desktopMain by getting
        val desktopTest by getting

        commonMain {
            kotlin.srcDir(generateBuildConfig.map { it.outputDir })
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
            }
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
        }

        val androidUnitTest by getting {
            dependencies {
                implementation(libs.kotlin.test.junit)
                implementation(libs.junit)
            }
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.sqlite.jdbc)
        }

        desktopTest.dependencies {
            implementation(libs.kotlin.test.junit)
            implementation(libs.junit)
        }
    }
}

tasks.matching {
    it.name != "generateBuildConfig" && (
        it.name.contains("compile", ignoreCase = true) ||
        it.name.contains("lint", ignoreCase = true)
    )
}.configureEach {
    dependsOn(generateBuildConfig)
}

android {
    namespace = "com.arsene.stockcaisse"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.arsene.stockcaisse"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = ciVersionCode
        versionName = ciVersionName
    }

    signingConfigs {
        getByName("debug") {
            val keystoreFile = rootProject.file("debug.keystore")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
        create("release") {
            val keystoreFile = rootProject.file("debug.keystore")
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
        }
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        disable += listOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
}

compose.desktop {
    application {
        mainClass = "com.arsene.stockcaisse.MainKt"

        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "StockCaissePro"
            packageVersion = ciVersionName
            description = "Gestion de Stock & Caisse Pro - Edition Lubumbashi"
            vendor = "Arsene KAPEND A KALEND"
            copyright = "© 2026 Arsene KAPEND A KALEND"

            modules(
                "java.sql",
                "java.naming",
                "java.desktop",
                "java.logging",
                "jdk.unsupported"
            )

            windows {
                menuGroup = "StockCaissePro"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "8a4ee217-af8f-4bdb-a078-973708108b3e"
                val icoFile = file("src/desktopMain/resources/app_icon.ico")
                if (icoFile.exists()) {
                    iconFile.set(icoFile)
                }
            }
        }
    }
}
