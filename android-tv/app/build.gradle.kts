plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Dia chi may chu chay server.ts (da deploy). Co the doi khi build:
//   gradle assembleDebug -PwebUrl=https://ten-mien-cua-ban.com
// hoac dat bien moi truong VPMED_WEB_URL (workflow GitHub Actions dung cach nay).
val webUrl: String = (project.findProperty("webUrl") as String?)
    ?: System.getenv("VPMED_WEB_URL")?.takeIf { it.isNotBlank() }
    ?: "https://ais-pre-43fviie2cwcbjezgorczvj-541005643676.asia-east1.run.app"

android {
    namespace = "vn.vpmed.tivi"
    compileSdk = 34

    defaultConfig {
        applicationId = "vn.vpmed.tivi"
        minSdk = 23
        targetSdk = 34
        versionCode = 2
        versionName = "1.0.1"

        buildConfigField("String", "VPMED_WEB_URL", "\"$webUrl\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}
