plugins {
    alias(libs.plugins.android.application)

}

android {
    namespace = "com.example.vacationapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.vacationapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        create("release") {

            storeType = "PKCS12"

            val storeFilePath = project.findProperty("RELEASE_STORE_FILE") as String
            val storePass = project.findProperty("RELEASE_STORE_PASSWORD") as String
            val keyAlias = project.findProperty("RELEASE_KEY_ALIAS") as String
            val keyPass = project.findProperty("RELEASE_KEY_PASSWORD") as String

            storeFile = file(storeFilePath)
            storePassword = storePass
            this.keyAlias = keyAlias
            keyPassword = keyPass


            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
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
// added for kotlin syntax
val roomVersion: String by project
dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)
    implementation(libs.androidx.junit)
    testImplementation(libs.junit)
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
// room components
    //implementation("androidx.room:room-runtime:$rootProject.roomVersion")
    //annotationProcessor("androidx.room:room-compiler:$rootProject.roomVersion")
    //androidTestImplementation("androidx.room:room-testing:$rootProject.roomVersion")
    // Trying this variant as Room is still giving errors
    implementation("androidx.room:room-runtime:${roomVersion}")
    annotationProcessor("androidx.room:room-compiler:${roomVersion}")
    androidTestImplementation("androidx.room:room-testing:${roomVersion}")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.12.0")
    implementation("junit:junit:4.13.2")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")

    testImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
}

