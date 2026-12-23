plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "dev.veil.penance"
    compileSdk = 34

    defaultConfig {
        applicationId = "dev.veil.penance"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
    }
    tasks.configureEach {
    if (name == "mergeDebugAssets") {
        mustRunAfter(
            "mergeDebugResources",
            "generateDebugResValues",
            "checkDebugAarMetadata",
            "javaPreCompileDebug",
            "createDebugCompatibleScreenManifests"
        )
    }
    if (name == "mergeReleaseAssets") {
        mustRunAfter(
            "mergeReleaseResources",
            "generateReleaseResValues",
            "checkReleaseAarMetadata",
            "javaPreCompileRelease",
            "createReleaseCompatibleScreenManifests"
        )
    }
    }

    sourceSets["main"].assets.srcDir("$rootDir")
    sourceSets["main"].assets.include("*.png", "*.webp", "*.jpg", "*.jpeg")
    sourceSets["main"].assets.exclude(
        "app/**",
        "build/**",
        ".gradle/**",
        ".git/**",
        ".github/**",
        "gradle/**"
    )

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}       targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}
