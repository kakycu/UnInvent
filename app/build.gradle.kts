import java.io.File
import java.util.concurrent.TimeUnit

plugins {
    id("com.android.application")
}

dependencies {
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("androidx.core:core:1.13.1")
}

// Version y numeracion controladas desde gradle.properties.
val appVersionName: String = (project.findProperty("appVersionName") as String?)?.trim()
    ?.takeIf { it.isNotEmpty() } ?: "1.0.5"
val appBaseBuild: Int = (project.findProperty("appBaseBuild") as String?)?.toIntOrNull()
    ?.takeIf { it > 0 } ?: 5
val appVersionCodeBase: Int = (project.findProperty("appVersionCodeBase") as String?)?.toIntOrNull()
    ?.takeIf { it > 0 } ?: 10000

// Numero de compilacion dinamico y coordinado con GitHub:
// -PbuildNumber (lo pasa GitHub Actions o un build manual), el mayor tag
// "build-N" en origin (siempre desde appBaseBuild), tags locales o, como
// ultimo recurso, appBaseBuild. Cada build nuevo suma uno sobre el anterior.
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
    if (fromProperty != null && fromProperty >= appBaseBuild) return@run fromProperty
    val fromRemoteTags = maxBuildFromGit("ls-remote", "--tags", "origin", "refs/tags/build-*")
    if (fromRemoteTags >= appBaseBuild) return@run fromRemoteTags + 1
    val fromLocalTags = maxBuildFromGit("tag", "--list", "build-*")
    if (fromLocalTags >= appBaseBuild) return@run fromLocalTags + 1
    appBaseBuild
}

android {
    namespace = "com.unicorniosoftware.uniinvent"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.unicorniosoftware.uniinvent"
        minSdk = 21
        targetSdk = 30
        versionCode = appVersionCodeBase + buildNumber
        versionName = appVersionName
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
        val variantName = name
        outputs.all {
            val suffix = if (variantName == "debug") "-debug" else ""
            (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl).outputFileName =
                "UnInvent-${versionName}-build${buildNumber}${suffix}.apk"
        }
    }
}
