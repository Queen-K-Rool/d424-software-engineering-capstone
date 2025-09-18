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
    buildFeatures {
        viewBinding = true
        namespace = "com.example.vacationapp"
    }


    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
//Added to appease Kotlin syntax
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
// Room components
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

