plugins { id("com.android.application") version "8.13.2" }
android {
 namespace = "com.orbastudios.taskbook"
 compileSdk = 36
 defaultConfig { applicationId = "com.orbastudios.taskbook"; minSdk = 26; targetSdk = 36; versionCode = 1; versionName = "1.0.0" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
