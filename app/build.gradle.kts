plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.ooredoo_robot_app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ooredoo_robot_app"
        minSdk = 33
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        resourceConfigurations += listOf("en", "ar")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Csjbot SDK native libraries are built for arm64-v8a only.
        ndk { abiFilters += listOf("arm64-v8a","armeabi-v7a") }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") { // For Development Environment
            dimension = "environment"
            versionNameSuffix = "-dev"
        }
        create("uat") { // For Client Environment
            dimension = "environment"
            versionNameSuffix = "-uat"
        }
        create("qa") { // For Client Environment
            dimension = "environment"
            versionNameSuffix = "-qa"
        }
    }

    // qa and uat read the robot's position from the SDK, dev has its own in src/dev
    sourceSets {
        getByName("qa") { java.srcDir("src/sdk/java") }
        getByName("uat") { java.srcDir("src/sdk/java") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    tasks.withType<JavaCompile>().configureEach {
        options.compilerArgs.add("-Xlint:deprecation")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    splits {
        abi {
            isEnable = true
            reset()
            include(/*"armeabi-v7a",*/ "arm64-v8a"/*, "x86_64"*/)
            isUniversalApk = true
        }
    }

    // Required by the Csjbot SDK (see 01-integration-guide, section 6).
    packaging {
        jniLibs {
            // Speech and face recognition native libraries need legacy packaging.
            useLegacyPackaging = true
            // Avoid duplicate-file collisions across the SDK AARs.
            pickFirsts += listOf(
                "lib/arm64-v8a/libc++_shared.so",
                "lib/arm64-v8a/libonnxruntime.so"
            )
        }
        resources {
            // Fixes: 2 files found with path 'META-INF/DEPENDENCIES' (httpclient and httpcore).
            excludes += setOf(
                "META-INF/DEPENDENCIES", "META-INF/LICENSE", "META-INF/LICENSE.txt",
                "META-INF/NOTICE", "META-INF/NOTICE.txt", "META-INF/INDEX.LIST",
                "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA"
            )
        }
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.8.0") //FIXME by writing inside libs folder.

    // Modules
    implementation(project(":domain"))
    implementation(project(":data"))

    // 1. Version Management (BOM)
    implementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(platform(libs.androidx.compose.bom))

    // 2. The Bundles (Replacing individual Compose and Layout lines)
    implementation(libs.bundles.compose.core)     // ui, graphics, preview, material3, activity
    implementation(libs.bundles.compose.extended) // constraintlayout, navigation

    // 3. Individual KTX & Runtime (Kept separate as per best practice)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.runtime.android)

    // 4. Testing Bundle (Unit and UI tests)
    testImplementation(libs.bundles.testing)
    androidTestImplementation(libs.bundles.testing)

    // 5. Debug Tooling (Keep isolated from implementation bundle)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // 6. Hilt (Keep isolated from implementation bundle)
    implementation(libs.bundles.hilt)
    ksp(libs.hilt.compiler)

    // 7. GoBot R2 SDK
    implementation(libs.bundles.csjbot)

//    implementation(project(":newSceneSDK"))


    // Qr Code
    implementation(libs.zxing.core)


//    implementation(project(":domain"))
//    implementation(project(":data"))
//    implementation(libs.androidx.core.ktx)
//    implementation(libs.androidx.lifecycle.runtime.ktx)
//    implementation(libs.androidx.activity.compose)
//    implementation(platform(libs.androidx.compose.bom))
//    implementation(libs.androidx.ui)
//    implementation(libs.androidx.ui.graphics)
//    implementation(libs.androidx.ui.tooling.preview)
//    implementation(libs.androidx.material3)
//    implementation(libs.androidx.navigation.runtime.android)
//    implementation(libs.androidx.constraintlayout.compose)
//    testImplementation(libs.junit)
//    implementation(libs.androidx.navigation.compose)
//    androidTestImplementation(libs.androidx.junit)
//    androidTestImplementation(libs.androidx.espresso.core)
//    androidTestImplementation(platform(libs.androidx.compose.bom))
//    androidTestImplementation(libs.androidx.ui.test.junit4)
//    debugImplementation(libs.androidx.ui.tooling)
//    debugImplementation(libs.androidx.ui.test.manifest)
}