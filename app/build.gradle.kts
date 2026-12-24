import java.io.File
import java.util.concurrent.TimeUnit

plugins {
    id("com.android.application")
}

dependencies {
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("androidx.core:core:1.13.1")
}

// Numero de compilacion siempre dinamico y coordinado con GitHub:
// -PbuildNumber (GitHub Actions pasa github.run_number), entorno del CI,
// tags publicados "build-N" en origin, tags locales o, como ultimo recurso,
// el numero de commits. Nunca un valor fijo escrito en el codigo.
fun maxBuildFromGit(vararg args: String): Int {
    val outFile: File = File.createTempFile("univent-tags", ".txt")
    return try {
        val proc = ProcessBuilder("git", *args)
            .directory(rootProject.projectDir)
            .redirectErrorStream(true)
            .redirectOutput(outFile)
            .start()
        val finished = proc.waitFor(15, TimeUnit.SECONDS)
        if (!finished) {
            proc.destroyForcibly()
            return 0
        }
        outFile.readLines().mapNotNull { line ->
            Regex("build-(\\d+)").find(line)?.groupValues?.get(1)?.toIntOrNull()
        }.maxOrNull() ?: 0
    } catch (e: Exception) {
        0
    } finally {
        outFile.delete()
    }
}

val buildNumber: Int = run {
    val fromProperty = (project.findProperty("buildNumber") as String?)?.toIntOrNull()
    if (fromProperty != null && fromProperty > 0) return@run fromProperty
    val fromEnv = (System.getenv("GITHUB_RUN_NUMBER") ?: System.getenv("BUILD_NUMBER"))?.toIntOrNull()
    if (fromEnv != null && fromEnv > 0) return@run fromEnv
    val fromRemoteTags = maxBuildFromGit("ls-remote", "--tags", "origin", "refs/tags/build-*")
    if (fromRemoteTags > 0) return@run fromRemoteTags
    val fromLocalTags = maxBuildFromGit("tag", "--list", "build-*")
    if (fromLocalTags > 0) return@run fromLocalTags
    try {
        val proc = ProcessBuilder("git", "rev-list", "--count", "HEAD")
            .directory(rootProject.projectDir)
            .redirectErrorStream(true)
            .start()
        val count = proc.inputStream.bufferedReader().use { it.readLine() }?.trim()?.toIntOrNull() ?: 0
        proc.waitFor()
        if (count > 0) count else 0
    } catch (e: Exception) {
        0
    }
}

android {
    namespace = "com.unicorniosoftware.uniinvent"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.unicorniosoftware.uniinvent"
        minSdk = 21
        targetSdk = 30
        versionCode = 106
        versionName = "1.0.6"
        buildConfigField("int", "APP_BUILD", buildNumber.toString())
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            storeFile = file("release.keystore")
            storePassword = "UnicornioSoftware-2026"
            keyAlias = "uniinvent"
            keyPassword = "UnicornioSoftware-2026"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        disable += "ExpiredTargetSdkVersion"
    }

    applicationVariants.all {
        outputs.all {
            (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl).outputFileName =
                if (buildNumber > 0) "UnInvent-${versionName}-build${buildNumber}.apk"
                else "UnInvent-${versionName}.apk"
        }
    }
}
