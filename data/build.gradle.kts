import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")

    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val apimSubscriptionKey =
    localProperties.getProperty("APIM_SUBSCRIPTION_KEY", "")

android {
    namespace = "com.ooredoo_robot_app.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 31

        buildConfigField(
            "String",
            "APIM_SUBSCRIPTION_KEY",
            "\"$apimSubscriptionKey\""
        )
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    flavorDimensions += "environment"
    productFlavors {
        create("dev") { // For Development Environment
            dimension = "environment"
            //For Build Config Base Url
            buildConfigField("String", "OOREDOO_DEV_URL", "\"http://192.168.1.14:8765/api/\"")//FIXME with correct URL
            buildConfigField("String", "OOREDOO_WEB_SOCKET_URL", "\"ws://192.168.1.14:8080\"")
//            buildConfigField("String", "OOREDOO_WEB_SOCKET_URL", "\"ws://127.0.0.1:8765/realtime\"")
        }
        create("uat") { // For Client Environment
            dimension = "environment"
            //For Build Config Base Url
            buildConfigField("String", "OOREDOO_DEV_URL", "\"https://ai-hub-apim-non-prod.ooredoo.qa/robot-backend-api-dev/api/\"")//FIXME with correct URL
            buildConfigField("String", "OOREDOO_WEB_SOCKET_URL", "\"wss://ai-hub-apim-non-prod.ooredoo.qa/robot-realtime-dev\"")
        }

        create("qa") { // For Development Environment
            dimension = "environment"
            //For Build Config Base Url
//            buildConfigField("String", "OOREDOO_DEV_URL", "\"https://appfe-robot-backend-dev-aca4huhvahcmgffy.swedencentral-01.azurewebsites.net/api/\"")//FIXME with correct URL
//            buildConfigField("String", "OOREDOO_WEB_SOCKET_URL", "\"wss://apim-ai-hub-non-prod.azure-api.net/robot-realtime-dev\"")
            buildConfigField("String", "OOREDOO_DEV_URL", "\"https://ai-hub-apim-non-prod.ooredoo.qa/robot-backend-api-dev/api/\"")//FIXME with correct URL
            buildConfigField("String", "OOREDOO_WEB_SOCKET_URL", "\"wss://ai-hub-apim-non-prod.ooredoo.qa/robot-realtime-dev\"")
//            buildConfigField("String", "OOREDOO_WEB_SOCKET_URL", "\"wss://appfe-robot-aiagent-dev-anfna7cbbhhhbqaz.swedencentral-01.azurewebsites.net/realtime\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(project(":domain"))

    // Network Bundle (Retrofit + Gson + Logging Interceptor)
    implementation(libs.bundles.network)

    // Room database
    api(libs.androidx.room.runtime)
    api(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Preferences DataStore
    api(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)

    // 7. GoBot R2 SDK
    implementation(libs.bundles.csjbot)
}
