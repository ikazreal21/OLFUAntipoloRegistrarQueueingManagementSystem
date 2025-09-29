plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.olfuantipoloregistrarqueueingmanagementsystem"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.olfuantipoloregistrarqueueingmanagementsystem"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Fragment KTX
    implementation("androidx.fragment:fragment-ktx:1.6.1")

    // --- Networking ---
    // Retrofit for API calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")

    // Gson converter for JSON
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp (used under the hood by Retrofit)
    implementation("com.squareup.okhttp3:okhttp:4.9.3")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.3")

    // (Optional) Keep Volley only if you still use it in other parts
    implementation("com.android.volley:volley:1.2.1")

    // --- Testing ---
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}

