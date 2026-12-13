plugins {
    id("com.android.application")
    // Reads app/google-services.json (see README.md)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.liftlogic.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.liftlogic.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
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

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Screens
    implementation("androidx.appcompat:appcompat:1.7.1")

    // Firebase: login, database and AI. The BoM sets their versions.
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-ai")
    implementation("com.google.firebase:firebase-appcheck-debug")

    // Only for AiCoach: the Java version of Firebase AI needs these two
    implementation("com.google.guava:guava:31.0.1-android")
    implementation("org.reactivestreams:reactive-streams:1.0.4")

    // Tests of the logic, they run on the computer
    testImplementation("junit:junit:4.13.2")
}
