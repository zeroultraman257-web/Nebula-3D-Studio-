plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.nebula3d.studio"
    compileSdk = 35
    defaultConfig { applicationId = "com.nebula3d.studio"; minSdk = 24; targetSdk = 34; versionCode = 1; versionName = "0.1.0" }
    externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
