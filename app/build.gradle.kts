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
// siempre el mayor tag "build-N" publicado en origin + 1 (nunca por debajo
// de appBaseBuild). No se admiten saltos manuales con -PbuildNumber: si se
// pasa, debe coincidir con el calculo; si no, la build falla. Si no hay tags
// remotos, usa los tags locales y, como ultimo recurso, appBaseBuild.
// Si no se puede consultar origin, la build falla en vez de usar un numero desfasado.
fun maxBuildFromGit(vararg args: String): Int {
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
            return -1
        }
        if (proc.exitValue() != 0) return -1
        outFile.readLines().mapNotNull { line ->
            Regex("build-(\\d+)").find(line)?.groupValues?.get(1)?.toIntOrNull()
        }.maxOrNull() ?: 0
    } catch (e: Exception) {
        -1
    } finally {
        outFile.delete()
    }
}

val buildNumber: Int = run {
    val fromRemoteTags = maxBuildFromGit("ls-remote", "--tags", "origin", "refs/tags/build-*")
    if (fromRemoteTags < 0) {
        throw GradleException(
            "No se pudo consultar el ultimo tag build-* en origin. El numero de build " +
                "se calcula solo como ultimo tag remoto build-* + 1; revisa la conexion."
        )
    }
    val calculated = when {
        fromRemoteTags >= appBaseBuild -> fromRemoteTags + 1
        else -> {
            val fromLocalTags = maxBuildFromGit("tag", "--list", "build-*")
            if (fromLocalTags >= appBaseBuild) fromLocalTags + 1 else appBaseBuild
        }
    }
    val manual = project.findProperty("buildNumber") as String?
    if (manual != null && manual.toIntOrNull() != calculated) {
        throw GradleException(
            "-PbuildNumber=$manual no es valido: el numero de build se calcula solo " +
                "(ultimo tag remoto build-* + 1 = $calculated)."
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
