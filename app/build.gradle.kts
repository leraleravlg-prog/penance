plugins {
    id("com.android.application")
    kotlin("android")
}

val spritesDir = layout.buildDirectory.dir("gen/sprites")

val gatherSprites = tasks.register<Copy>("gatherSprites") {
    from(rootDir) {
        include("*.png", "*.webp", "*.jpg", "*.jpeg")
    }
    into(spritesDir)
}

tasks.configureEach {
    if (name == "mergeDebugAssets" || name == "mergeReleaseAssets") {
        dependsOn(gatherSprites)
    }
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

    sourceSets["main"].assets.srcDir(spritesDir.get().asFile)

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
}
