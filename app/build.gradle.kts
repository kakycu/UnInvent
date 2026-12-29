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

// Numero de compilacion unico, con el mismo calculo que usa GitHub Actions:
// si el commit actual ya tiene un tag remoto "build-N" (publicado por GitHub),
// usa N; si no, el mayor tag "build-N" publicado en origin + 1 (nunca por
// debajo de appBaseBuild). No se admiten saltos manuales con -PbuildNumber:
// si se pasa, debe coincidir con el calculo; si no, la build falla. Si no hay
// tags remotos, usa los tags locales y, como ultimo recurso, appBaseBuild.
// Si no se puede consultar origin, la build falla en vez de usar un numero desfasado.
fun gitLines(vararg args: String): List<String>? {
    val outFile: File = File.createTempFile("univent-tags", ".txt")
    return try {
        val proc = ProcessBuilder("git", *args)
            .directory(rootProject.projectDir)
            .redirectErrorStream(true)
            .redirectOutput(outFile)
            .start()
        val finished = proc.waitFor(30, TimeUnit.SECONDS)
        if (!finished) {
            proc.destroyForcibly()
            return null
        }
        if (proc.exitValue() != 0) return null
        outFile.readLines()
    } catch (e: Exception) {
        null
    } finally {
        outFile.delete()
    }
}

val buildNumber: Int = run {
    val remoteLines = gitLines("ls-remote", "--tags", "origin", "refs/tags/build-*")
        ?: throw GradleException(
            "No se pudo consultar el ultimo tag build-* en origin. El numero de build " +
                "se calcula solo como ultimo tag remoto build-* + 1; revisa la conexion."
        )
    // SHA del commit -> numero de build (incluye tags anotados "^{}")
    val remoteTags = remoteLines.mapNotNull { line ->
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size != 2) return@mapNotNull null
        val n = Regex("^refs/tags/build-(\\d+)(\\^\\{\\})?$").find(parts[1])
            ?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
        parts[0] to n
    }
    val headSha = gitLines("rev-parse", "HEAD")?.firstOrNull()?.trim()
    val headTag = remoteTags.filter { it.first == headSha }.maxOfOrNull { it.second }
    val fromRemoteTags = remoteTags.maxOfOrNull { it.second } ?: 0
    val (calculated, reason) = when {
        headTag != null && headTag >= appBaseBuild ->
            headTag to "el commit actual tiene el tag remoto build-$headTag"
        fromRemoteTags >= appBaseBuild ->
            (fromRemoteTags + 1) to "ultimo tag remoto build-$fromRemoteTags + 1"
        else -> {
            val localLines = gitLines("tag", "--list", "build-*") ?: emptyList()
            val fromLocalTags = localLines.mapNotNull { line ->
                Regex("build-(\\d+)").find(line)?.groupValues?.get(1)?.toIntOrNull()
            }.maxOrNull() ?: 0
            if (fromLocalTags >= appBaseBuild) {
                (fromLocalTags + 1) to "ultimo tag local build-$fromLocalTags + 1"
            } else {
                appBaseBuild to "appBaseBuild (no hay tags build-*)"
            }
        }
    }
    val manual = project.findProperty("buildNumber") as String?
    if (manual != null && manual.toIntOrNull() != calculated) {
        throw GradleException(
            "-PbuildNumber=$manual no es valido: el numero de build se calcula solo " +
                "($reason = $calculated)."
        )
    }
    calculated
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
