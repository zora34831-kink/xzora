plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
 id("com.google.gms.google-services")
}
android {
 namespace = "com.xzora.app"
 compileSdk = 35
 defaultConfig {
  applicationId = "com.xzora.app"
  minSdk = 23
  targetSdk = 35
  val appVersion = providers.gradleProperty("appVersion").orElse("1.0.0").get()
  val buildNumber = providers.gradleProperty("buildNumber").orElse("0").get().toIntOrNull() ?: 0
  val versionParts = appVersion.split(".")
  val baseVersionCode = (versionParts.getOrNull(0)?.toIntOrNull() ?: 1) * 1000000 +
      (versionParts.getOrNull(1)?.toIntOrNull() ?: 0) * 1000 +
      (versionParts.getOrNull(2)?.toIntOrNull() ?: 0)
  versionCode = baseVersionCode + buildNumber * 1000
  versionName = appVersion.replace("-alpha", " Alpha")
  buildConfigField("long", "BUILD_NUMBER", "${buildNumber}L")
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 buildFeatures { compose = true; buildConfig = true }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
 implementation("com.google.firebase:firebase-auth")
 implementation("com.google.firebase:firebase-database")
 implementation("com.google.firebase:firebase-config")
 implementation("com.google.android.gms:play-services-auth:21.3.0")
}
