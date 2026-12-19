/*
 * G-Flow — Baseline Profile.
 * Instala la variante "benchmark" de la app en el teléfono, recorre los caminos típicos y genera
 * el perfil que Android usa para compilar de antemano ese código (arranque y scroll más fluidos).
 *
 * Uso (teléfono conectado y desbloqueado):
 *   ./gradlew :baselineprofile:connectedBenchmarkAndroidTest
 * y luego copiar el perfil generado a androidApp/src/main/baseline-prof.txt (ver scripts/perfil.sh).
 */
plugins {
    alias(libs.plugins.android.test)
}

android {
    namespace = "com.geol.gflow.baselineprofile"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 28
        targetSdk = 37
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    targetProjectPath = ":androidApp"
    experimentalProperties["android.experimental.self-instrumenting"] = true
}

androidComponents {
    beforeVariants(selector().all()) { it.enable = it.buildType == "benchmark" }
}

dependencies {
    implementation("androidx.test.ext:junit:1.3.0")
    implementation("androidx.test.uiautomator:uiautomator:2.3.0")
    implementation("androidx.benchmark:benchmark-macro-junit4:1.4.1")
}
