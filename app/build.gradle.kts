plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "br.agente.voz"
    compileSdk = 35

    defaultConfig {
        applicationId = "br.agente.voz"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "0.1-etapa1"
    }

    // Chave fixa (vem de segredo do GitHub) para o APK novo instalar por cima do antigo.
    val chave = System.getenv("CHAVE_APK")
    signingConfigs {
        if (chave != null) {
            create("fixa") {
                storeFile = file(chave)
                storePassword = System.getenv("CHAVE_SENHA")
                keyAlias = "agente"
                keyPassword = System.getenv("CHAVE_SENHA")
                storeType = "pkcs12"
            }
        }
    }
    buildTypes {
        debug {
            if (chave != null) signingConfig = signingConfigs.getByName("fixa")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.security.crypto)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    testImplementation(libs.junit)
}
