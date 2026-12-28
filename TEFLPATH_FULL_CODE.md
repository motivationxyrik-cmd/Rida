# TEFLPath — Full Source Code Bundle

This file bundles the project source and configuration files in one place for easy review or pasting into GitHub.

> **Note:** Copy `app/google-services.json`, `app/src/main/res/values/firebase_applet_config.xml`, `app/src/main/res/drawable/*`, `app/src/main/res/mipmap-*/*`, `app/src/main/res/font/*`, and `app/src/main/assets/*` separately from the project explorer or ZIP export. Keystores (`debug.keystore*`) and `.env` are excluded.

## Included Files

- `build.gradle.kts`
- `settings.gradle.kts`
- `gradle/libs.versions.toml`
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/colors.xml`
- `app/src/main/res/values/themes.xml`
- `app/src/main/res/layout/widget_teflpath.xml`
- `app/src/main/res/xml/file_paths.xml`
- `app/src/main/res/xml/teflpath_widget_info.xml`
- `app/src/main/java/com/example/MainActivity.kt`
- `app/src/main/java/com/example/core/AppCheckInit.kt`
- `app/src/main/java/com/example/core/BundledCvSeeder.kt`
- `app/src/main/java/com/example/core/DocumentVaultHelper.kt`
- `app/src/main/java/com/example/core/HomeScreenShortcutHelper.kt`
- `app/src/main/java/com/example/core/JobNotificationHelper.kt`
- `app/src/main/java/com/example/core/OfflineExportHelper.kt`
- `app/src/main/java/com/example/data/AiApplicationAssistant.kt`
- `app/src/main/java/com/example/data/JobFeedService.kt`
- `app/src/main/java/com/example/data/JobMatchWorker.kt`
- `app/src/main/java/com/example/data/LocalRepository.kt`
- `app/src/main/java/com/example/data/Models.kt`
- `app/src/main/java/com/example/data/OpportunityDirectory.kt`
- `app/src/main/java/com/example/data/PrefsStore.kt`
- `app/src/main/java/com/example/data/local/Entities.kt`
- `app/src/main/java/com/example/data/local/TeflDao.kt`
- `app/src/main/java/com/example/data/local/TeflDatabase.kt`
- `app/src/main/java/com/example/ui/AppNavigation.kt`
- `app/src/main/java/com/example/ui/MainViewModel.kt`
- `app/src/main/java/com/example/ui/components/CvMatchCard.kt`
- `app/src/main/java/com/example/ui/components/DirectorySection.kt`
- `app/src/main/java/com/example/ui/components/PrivacyInfoDialog.kt`
- `app/src/main/java/com/example/ui/components/SharedComponents.kt`
- `app/src/main/java/com/example/ui/components/TeflSitesSyncSheet.kt`
- `app/src/main/java/com/example/ui/screens/AssistantScreen.kt`
- `app/src/main/java/com/example/ui/screens/DashboardScreen.kt`
- `app/src/main/java/com/example/ui/screens/DirectDashboardScreen.kt`
- `app/src/main/java/com/example/ui/screens/JobsScreen.kt`
- `app/src/main/java/com/example/ui/screens/ProfileScreen.kt`
- `app/src/main/java/com/example/ui/theme/Color.kt`
- `app/src/main/java/com/example/ui/theme/Theme.kt`
- `app/src/main/java/com/example/ui/theme/Type.kt`
- `app/src/main/java/com/example/widget/TeflPathWidgetProvider.kt`

---

## `build.gradle.kts`

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

```

---

## `settings.gradle.kts`

```kotlin
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "TEFLPath"

include(":app")

```

---

## `gradle/libs.versions.toml`

```toml
[versions]
agp = "9.1.1"
coreKtx = "1.18.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.8.7"
lifecycleViewmodelCompose = "2.8.7"
lifecycleRuntimeCompose = "2.8.7"
activityCompose = "1.10.1"
kotlin = "2.4.21"
composeBom = "2026.06.01"
googleDevtoolsKsp = "2.3.14"
navigationCompose = "2.8.9"
roomRuntime = "2.7.0"
roomKtx = "2.7.0"
roomCompiler = "2.7.0"
kotlinxCoroutinesTest = "1.10.2"
core = "1.6.1"
runner = "1.6.2"
coilCompose = "2.7.0"
retrofit = "2.12.0"
converterMoshi = "2.12.0"
kotlinxCoroutinesAndroid = "1.10.2"
kotlinxCoroutinesCore = "1.10.2"
accompanistPermissions = "0.37.3"
playServicesLocation = "21.3.0"
cameraCamera2 = "1.5.0"
cameraLifecycle = "1.5.0"
cameraView = "1.5.0"
cameraCore = "1.5.0"
loggingInterceptor = "4.10.0"
okhttp = "4.10.0"
moshiKotlin = "1.15.2"
moshiKotlinCodegen = "1.15.2"
datastorePreferences = "1.1.7"
robolectric = "4.16.1"
firebaseBom = "35.1.0"
secretsGradlePlugin = "2.0.1"
googleServices = "4.5.0"
credentials = "1.5.0"
googleid = "1.1.1"
workRuntimeKtx = "2.10.0"


[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "roomRuntime" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "roomKtx" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "roomCompiler" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutinesTest" }
androidx-core = { group = "androidx.test", name = "core", version.ref = "core" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "runner" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coilCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "converterMoshi" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutinesCore" }
accompanist-permissions = { group = "com.google.accompanist", name = "accompanist-permissions", version.ref = "accompanistPermissions" }
play-services-location = { group = "com.google.android.gms", name = "play-services-location", version.ref = "playServicesLocation" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "cameraCamera2" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "cameraLifecycle" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "cameraView" }
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "cameraCore" }
logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "loggingInterceptor" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version.ref = "moshiKotlin" }
moshi-kotlin-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version.ref = "moshiKotlinCodegen" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastorePreferences" }
robolectric = { group = "org.robolectric", name = "robolectric", version.ref = "robolectric" }
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-ai = { group = "com.google.firebase", name = "firebase-ai" }
firebase-appcheck-recaptcha = { group = "com.google.firebase", name = "firebase-appcheck-recaptcha" }
firebase-appcheck-debug = { group = "com.google.firebase", name = "firebase-appcheck-debug" }
firebase-firestore = { group = "com.google.firebase", name = "firebase-firestore" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
androidx-credentials = { group = "androidx.credentials", name = "credentials", version.ref = "credentials" }
androidx-credentials-play-services = { group = "androidx.credentials", name = "credentials-play-services-auth", version.ref = "credentials" }
googleid = { group = "com.google.android.libraries.identity.googleid", name = "googleid", version.ref = "googleid" }
androidx-work-runtime-ktx = { group = "androidx.work", name = "work-runtime-ktx", version.ref = "workRuntimeKtx" }


[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-devtools-ksp = { id = "com.google.devtools.ksp", version.ref = "googleDevtoolsKsp" }
secrets = { id = "com.google.android.libraries.mapsplatform.secrets-gradle-plugin", version.ref = "secretsGradlePlugin" }
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }

```

---

## `app/build.gradle.kts`

```kotlin
plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.aistudio.teflpath.kzvqmr"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  implementation(libs.retrofit)
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.ai)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.firebase.appcheck.debug)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

```

---

## `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.MyApplication">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.MyApplication">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.fileprovider"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/file_paths" />
        </provider>

        <receiver
            android:name=".widget.TeflPathWidgetProvider"
            android:exported="false"
            android:label="@string/app_name">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/teflpath_widget_info" />
        </receiver>
    </application>

</manifest>

```

---

## `app/src/main/res/values/strings.xml`

```xml
<resources>
    <string name="app_name">TEFLPath</string>
    <string name="notification_channel_name">TEFL Job Matches</string>
    <string name="notification_channel_desc">Alerts when new TEFL teaching jobs match your certifications and preferences.</string>
    <string name="nav_home">Dashboard</string>
    <string name="nav_jobs">Jobs</string>
    <string name="nav_dashboard">Tracker</string>
    <string name="nav_assistant">Assistant</string>
    <string name="nav_profile">Vault</string>
    <string name="fetch_jobs_now">Fetch Matches</string>
    <string name="enable_alerts">Enable Match Alerts</string>
    <string name="upload_document">Upload Document</string>
    <string name="upload_cv">Upload CV</string>
    <string name="privacy_notice_label">Privacy &amp; Data Notice</string>
    <string name="privacy_dialog_title">Privacy &amp; Free App Info</string>
    <string name="privacy_dialog_close">Close</string>
    <string name="clear_data_label">Clear All Local Data</string>
    <string name="clear_data_confirm_title">Clear all local data?</string>
    <string name="clear_data_confirm_body">This permanently removes your profile, certification records, job matches, application tracker, and on-device vault files from this device. This cannot be undone.</string>
    <string name="clear_data_confirm_button">Clear Permanently</string>
    <string name="cancel">Cancel</string>
    <string name="add_to_home_screen">Add App to Home Screen</string>
    <string name="add_to_home_short">Add to Home</string>
    <string name="widget_description">Track matched TEFL jobs, applications, and AI Job Manager status right on your home screen.</string>
    <string name="export_report">Save Report</string>
    <string name="pin_widget">Add Widget</string>
    <string name="download_app_apk">Download App (APK)</string>
</resources>

```

---

## `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="purple_200">#FFBB86FC</color>
    <color name="purple_500">#FF6200EE</color>
    <color name="purple_700">#FF3700B3</color>
    <color name="teal_200">#FF03DAC5</color>
    <color name="teal_700">#FF018786</color>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>
</resources>

```

---

## `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="Theme.MyApplication" parent="android:Theme.DeviceDefault.NoActionBar" />
</resources>

```

---

## `app/src/main/res/layout/widget_teflpath.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/widget_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@drawable/widget_bg_teflpath"
    android:orientation="vertical"
    android:padding="14dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <TextView
            android:id="@+id/widget_title"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="@string/app_name"
            android:textColor="#FFFFFFFF"
            android:textSize="16sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/widget_ai_badge"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:background="@drawable/widget_pill_terracotta"
            android:paddingLeft="8dp"
            android:paddingTop="3dp"
            android:paddingRight="8dp"
            android:paddingBottom="3dp"
            android:text="AI ON"
            android:textColor="#FFFFFFFF"
            android:textSize="11sp"
            android:textStyle="bold" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_marginTop="8dp"
        android:layout_marginBottom="8dp"
        android:layout_weight="1"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/widget_jobs_count"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0"
                android:textColor="#FFFFFFFF"
                android:textSize="22sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Matched Jobs"
                android:textColor="#CCFFFFFF"
                android:textSize="11sp" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/widget_apps_count"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0"
                android:textColor="#FFFFFFFF"
                android:textSize="22sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Applications"
                android:textColor="#CCFFFFFF"
                android:textSize="11sp" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/widget_new_count"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="0"
                android:textColor="#FFF7B293"
                android:textSize="22sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="New Alerts"
                android:textColor="#CCFFFFFF"
                android:textSize="11sp" />
        </LinearLayout>
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <TextView
            android:id="@+id/widget_btn_jobs"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginEnd="6dp"
            android:layout_weight="1"
            android:background="@drawable/widget_pill_teal_light"
            android:gravity="center"
            android:paddingTop="6dp"
            android:paddingBottom="6dp"
            android:text="Jobs"
            android:textColor="#FFFFFFFF"
            android:textSize="12sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/widget_btn_tracker"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginEnd="6dp"
            android:layout_weight="1"
            android:background="@drawable/widget_pill_teal_light"
            android:gravity="center"
            android:paddingTop="6dp"
            android:paddingBottom="6dp"
            android:text="Tracker"
            android:textColor="#FFFFFFFF"
            android:textSize="12sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/widget_btn_ai"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:background="@drawable/widget_pill_terracotta"
            android:gravity="center"
            android:paddingTop="6dp"
            android:paddingBottom="6dp"
            android:text="AI Manager"
            android:textColor="#FFFFFFFF"
            android:textSize="12sp"
            android:textStyle="bold" />
    </LinearLayout>

</LinearLayout>

```

---

## `app/src/main/res/xml/file_paths.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <files-path name="vault_docs" path="vault/" />
</paths>

```

---

## `app/src/main/res/xml/teflpath_widget_info.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:description="@string/widget_description"
    android:initialLayout="@layout/widget_teflpath"
    android:minWidth="250dp"
    android:minHeight="110dp"
    android:resizeMode="horizontal|vertical"
    android:targetCellWidth="4"
    android:targetCellHeight="2"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen" />

```

---

## `app/src/main/java/com/example/MainActivity.kt`

```kotlin
package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.core.JobNotificationHelper
import com.example.core.configureAppCheck
import com.example.ui.AppNavigation
import com.example.ui.theme.TEFLPathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI, ViewModels, or AI calls.
        configureAppCheck(this, intent)

        // Ensure notification channel exists for new TEFL job match alerts
        JobNotificationHelper.ensureChannel(this)

        // Edge-to-edge UI
        enableEdgeToEdge()
        val initialTab = when (intent?.getStringExtra("open_tab")) {
            "jobs" -> 1
            "tracker" -> 2
            "assistant" -> 3
            "vault" -> 4
            else -> 0
        }

        setContent {
            TEFLPathTheme {
                AppNavigation(initialTab = initialTab)
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/core/AppCheckInit.kt`

```kotlin
package com.example.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Synchronous commit() is required so DebugAppCheckProviderFactory reads the secret immediately.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

```

---

## `app/src/main/java/com/example/core/BundledCvSeeder.kt`

```kotlin
package com.example.core

import android.content.Context
import android.util.Log
import com.example.data.CertCategory
import com.example.data.Certification
import com.example.data.LocalRepository
import com.example.data.TeflLevel
import com.example.data.UserProfile
import java.io.File
import java.io.FileOutputStream

object BundledCvSeeder {
    private const val TAG = "BundledCvSeeder"
    private const val OWNER_EMAIL = "motivationxyrik@gmail.com"
    const val OWNER_DISPLAY_NAME = "Rida Qureshi"
    private const val ASSET_PATH = "cv/CV_Rida_Qureshi.pdf"
    private const val TARGET_FILE_NAME = "CV_Rida_Qureshi.pdf"
    const val DISPLAY_FILE_NAME = "CV - Rida Qureshi.pdf"

    val RIDA_CV_SUMMARY: String = """
        Rida Qureshi — English Educator (HSSC & IGCSE)
        Location: Abbottabad 22010, Pakistan | Email: motivationxyrik@gmail.com | Phone: +92 343 1123794

        Summary:
        Dedicated and versatile Educator with a strong background in both national and international curricula. Expertise in HSSC and IGCSE instruction, specializing in student-centered learning, English proficiency, and differentiated instruction to drive academic excellence.

        Professional Experience:
        - HSSC Teacher, Roots Millennium Pine Campus: Delivered comprehensive lectures for HSSC students focusing on board examination standards and academic mastery; developed specialized lesson plans; conducted regular assessments with detailed feedback.
        - IGCSE Teacher, Roots Millennium Pine Campus: Taught Cambridge-aligned IGCSE curriculum emphasizing critical thinking, analysis, multisensory learning, phonetic reinforcement, and debate-style interaction.
        - Teacher / Lecturer, Abbottabad (Dec 2017 – Dec 2019): Revised course content for student-centered discussions; increased ESL reading levels using online word games and tailored instruction; used Zoom and Jamboard for virtual learning.

        Core Skills:
        Curricula: HSSC, IGCSE, Elementary & Adult Education.
        Specialties: ESL, Differentiated Instruction, Lesson Planning.
        Administration: Student Records Management, Coordinator, Stage Secretary.
        Tools: MS Word, Excel, PowerPoint, Google Docs, Zoom, Jamboard.

        Education:
        - Govt. Postgraduate College No.1, Abbottabad
        - Govt. Girls' Comprehensive H.S School, Abbottabad
        - Matric (Science), Pakistan Navy Model School, Islamabad

        Key Certifications (2026):
        TEFL (Teacher Record); British Council (Including Learners' Languages, Classroom Research, English Teaching: Building Understanding Through Dialogue, Teaching English Training Course, Focus on Professional Development, Digital Competences for Teaching English); Cambridge (Integrating Learning and Assessment); Vrije Universiteit Amsterdam (English Pronunciation in a Global World); Univ. of Groningen (Critical Language Awareness in Action); McGraw Hill & Univ. of Nottingham (Classroom Oracy in Action); Univ. of Padova & Univ. of Georgia (Innovative Teaching: Engaging Adult Learners); Saylor.org (Professional Writing, General Knowledge for Teachers - Language Skills, Leadership and Teams); HP LIFE, Forage, Coursera, Microsoft, EY, Open University, 1 Million Prompters.

        Honors: Experience Certificate (2019-12), Certificates of Merit (2015, 2018, 2019), Certificate of Participation (2016), Faculty Representative for student-led Mock Trial club.
    """.trimIndent()

    private data class SeedCert(
        val title: String,
        val issuer: String,
        val category: CertCategory,
        val hours: Long = 0L,
        val issueDate: String = "2026"
    )

    private val SEED_CERTS = listOf(
        SeedCert("TEFL Certificate", "Teacher Record", CertCategory.TEFL, hours = 120L, issueDate = "2026"),
        SeedCert("Including Learners' Languages", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("English Pronunciation in a Global World", "Vrije Universiteit Amsterdam (FutureLearn)", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Integrating Learning and Assessment", "Cambridge", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Teaching English Training Course", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Digital Competences for Teaching English", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Classroom Research", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("English Teaching: Building Understanding Through Dialogue", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Focus on Professional Development", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Classroom Oracy in Action", "McGraw Hill & Univ. of Nottingham", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Critical Language Awareness in Action", "University of Groningen (FutureLearn)", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Innovative Teaching: Engaging Adult Learners", "Univ. of Padova & Univ. of Georgia", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("General Knowledge for Teachers - Language Skills", "Saylor.org University", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Professional Writing: Evaluating Sources & References", "Saylor.org University", CertCategory.OTHER, issueDate = "2026")
    )

    suspend fun ensureBundledCvImported(
        context: Context,
        repository: LocalRepository,
        currentProfile: UserProfile,
        existingCerts: List<Certification>
    ): Boolean {
        val vaultFile = copyAssetToVault(context) ?: return false
        val fileSize = vaultFile.length().coerceAtLeast(1L)
        var changed = false

        val needsProfileUpdate = currentProfile.cvFileName.isBlank() ||
            currentProfile.cvSummaryText.isBlank()
        if (needsProfileUpdate) {
            val updated = currentProfile.copy(
                fullName = currentProfile.fullName.ifBlank { OWNER_DISPLAY_NAME },
                email = currentProfile.email.ifBlank { OWNER_EMAIL },
                currentLocation = currentProfile.currentLocation.ifBlank { "Abbottabad, Pakistan" },
                passportCountry = currentProfile.passportCountry.ifBlank { "Pakistan" },
                teflLevel = if (currentProfile.teflLevel == TeflLevel.NONE.name) TeflLevel.TEFL_120.name else currentProfile.teflLevel,
                yearsExperience = if (currentProfile.yearsExperience < 2L) 2L else currentProfile.yearsExperience,
                cvFileName = currentProfile.cvFileName.ifBlank { DISPLAY_FILE_NAME },
                cvSummaryText = currentProfile.cvSummaryText.ifBlank { RIDA_CV_SUMMARY }
            )
            repository.upsertProfile(updated)
            changed = true
        }

        val existingTitles = existingCerts.map { it.title.trim().lowercase() }.toSet()

        val hasCvDoc = existingCerts.any {
            it.category == CertCategory.CV.name &&
                (it.documentFileName.equals(DISPLAY_FILE_NAME, ignoreCase = true) ||
                    it.localDocumentPath == vaultFile.absolutePath)
        }
        if (!hasCvDoc) {
            repository.saveCertification(
                Certification(
                    title = "CV / Resume — Rida Qureshi",
                    issuer = "English Educator (HSSC & IGCSE)",
                    category = CertCategory.CV.name,
                    hoursCompleted = 0L,
                    issueDate = "2026",
                    documentFileName = DISPLAY_FILE_NAME,
                    documentMimeType = "application/pdf",
                    documentSizeBytes = fileSize,
                    localDocumentPath = vaultFile.absolutePath,
                    notes = "Stored locally and linked with the on-device Smart Assistant.",
                    verified = true
                )
            )
            changed = true
        }

        for (seed in SEED_CERTS) {
            if (seed.title.lowercase() !in existingTitles) {
                repository.saveCertification(
                    Certification(
                        title = seed.title,
                        issuer = seed.issuer,
                        category = seed.category.name,
                        hoursCompleted = seed.hours,
                        issueDate = seed.issueDate,
                        notes = "Imported from Rida Qureshi CV (2026).",
                        verified = true
                    )
                )
                changed = true
            }
        }
        return changed
    }

    private fun copyAssetToVault(context: Context): File? = runCatching {
        val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }
        val target = File(vaultDir, TARGET_FILE_NAME)
        if (!target.exists() || target.length() == 0L) {
            context.assets.open(ASSET_PATH).use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            }
        }
        target
    }.onFailure { err ->
        Log.e(TAG, "Failed copying bundled CV asset", err)
    }.getOrNull()
}

```

---

## `app/src/main/java/com/example/core/DocumentVaultHelper.kt`

```kotlin
package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

data class ImportedDocument(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val localPath: String,
    val extractedText: String?
)

object DocumentVaultHelper {
    private const val MAX_FILE_BYTES = 15L * 1024L * 1024L // 15 MB safe limit

    fun importFromUri(context: Context, uri: Uri): Result<ImportedDocument> = runCatching {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: "application/octet-stream"
        var displayName = "document_${System.currentTimeMillis()}"
        var sizeBytes = 0L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        displayName = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }

        val sanitized = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
        val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }
        val targetFile = File(vaultDir, "${UUID.randomUUID().toString().take(8)}_$sanitized")

        var copiedBytes = 0L
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                val buffer = ByteArray(8192)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    copiedBytes += read
                    if (copiedBytes > MAX_FILE_BYTES) {
                        targetFile.delete()
                        error("File exceeds the 15 MB upload limit.")
                    }
                    output.write(buffer, 0, read)
                }
            }
        } ?: error("Unable to open the selected document.")

        val finalSize = if (sizeBytes > 0L) sizeBytes else copiedBytes
        val extractedText = extractReadableText(targetFile, mimeType, displayName)

        ImportedDocument(
            displayName = displayName.take(180),
            mimeType = mimeType.take(120),
            sizeBytes = finalSize,
            localPath = targetFile.absolutePath,
            extractedText = extractedText
        )
    }

    fun deleteFileSafely(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val vaultDir = File(context.filesDir, "vault").canonicalFile
            val target = File(path).canonicalFile
            if (target.path.startsWith(vaultDir.path) && target.exists()) {
                target.delete()
            }
        }
    }

    fun clearVault(context: Context) {
        runCatching {
            val vaultDir = File(context.filesDir, "vault")
            if (vaultDir.exists()) {
                vaultDir.deleteRecursively()
            }
        }
    }

    fun openVaultDocument(
        context: Context,
        localPath: String,
        mimeType: String = "application/pdf"
    ): Result<Unit> = runCatching {
        if (localPath.isBlank()) error("No document file is attached.")
        val vaultDir = File(context.filesDir, "vault").canonicalFile
        val target = File(localPath).canonicalFile
        if (!target.path.startsWith(vaultDir.path) || !target.exists()) {
            error("The attached document file could not be found on this device.")
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            target
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "application/pdf" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open document"))
    }

    private fun extractReadableText(file: File, mimeType: String, fileName: String): String? {
        val lowerName = fileName.lowercase(Locale.US)
        val isPlainText = mimeType.startsWith("text/") ||
            lowerName.endsWith(".txt") ||
            lowerName.endsWith(".md") ||
            lowerName.endsWith(".csv") ||
            lowerName.endsWith(".rtf")
        return if (isPlainText) {
            runCatching {
                file.readText(Charsets.UTF_8)
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(7500)
            }.getOrNull()?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }

    fun isMultimodalCvSupported(mimeType: String, fileName: String): Boolean {
        val lowerName = fileName.lowercase(Locale.US)
        val lowerMime = mimeType.lowercase(Locale.US)
        return lowerMime == "application/pdf" ||
            lowerName.endsWith(".pdf") ||
            lowerMime.startsWith("image/") ||
            lowerName.endsWith(".png") ||
            lowerName.endsWith(".jpg") ||
            lowerName.endsWith(".jpeg") ||
            lowerName.endsWith(".webp")
    }

    fun normalizeMimeForAi(mimeType: String, fileName: String): String {
        val lowerName = fileName.lowercase(Locale.US)
        return when {
            lowerName.endsWith(".pdf") -> "application/pdf"
            lowerName.endsWith(".png") -> "image/png"
            lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") -> "image/jpeg"
            lowerName.endsWith(".webp") -> "image/webp"
            lowerName.endsWith(".txt") -> "text/plain"
            mimeType.isNotBlank() && mimeType != "application/octet-stream" -> mimeType
            else -> "application/pdf"
        }
    }

    fun readBytesForAi(context: Context, localPath: String, maxBytes: Long = 18L * 1024L * 1024L): ByteArray? =
        runCatching {
            val vaultDir = File(context.filesDir, "vault").canonicalFile
            val target = File(localPath).canonicalFile
            if (!target.path.startsWith(vaultDir.path) || !target.exists()) return null
            if (target.length() <= 0L || target.length() > maxBytes) return null
            target.readBytes()
        }.getOrNull()

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "No file attached"
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }
}

```

---

## `app/src/main/java/com/example/core/HomeScreenShortcutHelper.kt`

```kotlin
package com.example.core

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.R

object HomeScreenShortcutHelper {

    fun isPinSupported(context: Context): Boolean =
        ShortcutManagerCompat.isRequestPinShortcutSupported(context)

    fun pinToHomeScreen(
        context: Context,
        shortcutId: String = "teflpath_home",
        label: String = "TEFLPath",
        openTab: String = "jobs"
    ): Result<String> = runCatching {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            error("Your device launcher does not support pinned shortcuts.")
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", openTab)
        }

        val shortcut = ShortcutInfoCompat.Builder(context, shortcutId)
            .setShortLabel(label)
            .setLongLabel("Open $label")
            .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher_round))
            .setIntent(launchIntent)
            .build()

        val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        if (!requested) {
            error("Could not request home screen shortcut on this launcher.")
        }
        "Follow the launcher prompt to place $label on your home screen."
    }
}

```

---

## `app/src/main/java/com/example/core/JobNotificationHelper.kt`

```kotlin
package com.example.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object JobNotificationHelper {
    const val CHANNEL_ID = "tefl_job_matches"
    private const val NOTIFICATION_ID_BASE = 4100

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendNewMatchNotification(
        context: Context,
        newMatchCount: Int,
        topJobTitle: String,
        topCompany: String,
        matchScore: Int,
        aiVerdictLabel: String? = null
    ) {
        if (newMatchCount <= 0 || !hasNotificationPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "jobs")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (newMatchCount == 1) {
            "New $matchScore% TEFL Match"
        } else {
            "$newMatchCount New TEFL Matches Found"
        }
        val verdictSuffix = if (!aiVerdictLabel.isNullOrBlank()) " • AI: $aiVerdictLabel" else ""
        val body = if (newMatchCount == 1) {
            "$topJobTitle at $topCompany$verdictSuffix"
        } else {
            "Top pick: $topJobTitle at $topCompany ($matchScore%$verdictSuffix)"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_BASE + 1, notification)
        } catch (_: SecurityException) {
            // Ignored if permission was revoked between check and post
        }
    }
}

```

---

## `app/src/main/java/com/example/core/OfflineExportHelper.kt`

```kotlin
package com.example.core

import android.content.Context
import android.net.Uri
import com.example.data.ApplicationStatus
import com.example.data.Certification
import com.example.data.JobApplication
import com.example.data.MatchedJob
import com.example.data.TeflLevel
import com.example.data.UserProfile
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfflineExportHelper {

    fun buildTrackerReport(
        profile: UserProfile,
        certifications: List<Certification>,
        applications: List<JobApplication>,
        matchedJobs: List<MatchedJob>
    ): String {
        val now = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US).format(Date())
        return buildString {
            appendLine("======================================")
            appendLine("TEFLPath Offline Backup & Job Report")
            appendLine("Exported: $now")
            appendLine("======================================")
            appendLine()
            appendLine("EDUCATOR PROFILE")
            appendLine("Name: ${profile.fullName.ifBlank { "TEFL Educator" }}")
            if (profile.email.isNotBlank()) appendLine("Email: ${profile.email}")
            if (profile.currentLocation.isNotBlank()) appendLine("Location: ${profile.currentLocation}")
            appendLine("TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}")
            appendLine("Experience: ${profile.yearsExperience} yrs")
            appendLine("AI Job Manager: ${if (profile.aiJobManagerEnabled) "ON" else "OFF"}")
            if (profile.cvFileName.isNotBlank()) appendLine("Attached CV: ${profile.cvFileName}")
            if (profile.cvSummaryText.isNotBlank()) {
                appendLine()
                appendLine("CV HIGHLIGHTS")
                appendLine(profile.cvSummaryText)
            }
            appendLine()
            appendLine("CERTIFICATIONS & VAULT (${certifications.size})")
            if (certifications.isEmpty()) {
                appendLine("- None saved yet.")
            } else {
                for (cert in certifications) {
                    val details = listOfNotNull(
                        cert.issuer.takeIf { it.isNotBlank() },
                        cert.issueDate.takeIf { it.isNotBlank() },
                        cert.documentFileName.takeIf { it.isNotBlank() }
                    ).joinToString(" | ")
                    appendLine("- ${cert.title}${if (details.isNotBlank()) " ($details)" else ""}")
                }
            }
            appendLine()
            appendLine("APPLICATIONS (${applications.size})")
            if (applications.isEmpty()) {
                appendLine("- None tracked yet.")
            } else {
                for (app in applications) {
                    appendLine("- [${ApplicationStatus.fromRaw(app.status).label}] ${app.jobTitle} at ${app.schoolName} (${app.matchScore}%)")
                    if (app.appliedDateLabel.isNotBlank()) appendLine("  Applied: ${app.appliedDateLabel}")
                    if (app.applyUrl.isNotBlank()) appendLine("  Link: ${app.applyUrl}")
                    if (app.notes.isNotBlank()) appendLine("  Notes: ${app.notes}")
                }
            }
            appendLine()
            appendLine("MATCHED JOBS (${matchedJobs.size})")
            if (matchedJobs.isEmpty()) {
                appendLine("- No cached matches yet.")
            } else {
                for (job in matchedJobs.take(50)) {
                    val verdict = if (job.aiReviewed && job.aiVerdict.isNotBlank()) " • AI: ${job.aiVerdict}" else ""
                    appendLine("- ${job.title} — ${job.company} (${job.matchScore}%$verdict)")
                    if (job.location.isNotBlank()) appendLine("  Location: ${job.location} ${job.salaryText}")
                    if (job.applyUrl.isNotBlank()) appendLine("  Apply: ${job.applyUrl}")
                }
            }
        }
    }

    fun writeTextToUri(context: Context, destinationUri: Uri, content: String): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: error("Could not save file to the selected location.")
    }

    fun copyVaultFileToUri(context: Context, localPath: String, destinationUri: Uri): Result<Unit> = runCatching {
        if (localPath.isBlank()) error("No CV file is currently attached.")
        val vaultDir = File(context.filesDir, "vault").canonicalFile
        val source = File(localPath).canonicalFile
        if (!source.path.startsWith(vaultDir.path) || !source.exists()) {
            error("The attached file could not be found on this device.")
        }
        FileInputStream(source).use { input ->
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                input.copyTo(out)
                out.flush()
            } ?: error("Could not save PDF to the selected location.")
        }
    }
}

```

---

## `app/src/main/java/com/example/data/AiApplicationAssistant.kt`

```kotlin
package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

/**
 * Gemini-powered personal job-match & CV analysis assistant via Firebase AI Logic.
 * Uses App Check attestation with zero client-side API keys.
 */
class AiApplicationAssistant {

    private companion object {
        const val TAG = "AiAppAssistant"
        const val PRIMARY_MODEL = "gemini-4-hydrogen"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val cvAnalysisSchema = Schema.obj(
        properties = mapOf(
            "fullName" to Schema.string(description = "Candidate full name from CV, or empty string if absent"),
            "headline" to Schema.string(description = "Short professional headline or target role"),
            "currentLocation" to Schema.string(description = "Candidate city and country, or empty string if absent"),
            "summaryText" to Schema.string(description = "Structured concise CV summary covering experience, education, core strengths, tools, and certifications (max 1800 chars)"),
            "yearsExperience" to Schema.integer(description = "Estimated total years of relevant professional/teaching experience (0-40)"),
            "hasDegree" to Schema.boolean(description = "True if the candidate holds a bachelor's degree or higher"),
            "teflLevel" to Schema.enumeration(
                values = listOf("NONE", "TEFL_120", "TEFL_150", "LEVEL_5_168", "TESOL", "CELTA", "DELTA"),
                description = "Highest TEFL/TESOL/CELTA/DELTA certification found, or NONE"
            ),
            "skills" to Schema.array(
                items = Schema.string(),
                description = "Up to 10 concrete skills, curricula, tools, or domains from the CV"
            ),
            "certifications" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Certificate or qualification name"),
                        "issuer" to Schema.string(description = "Issuing organization or university"),
                        "category" to Schema.enumeration(
                            values = listOf("TEFL", "TESOL", "CELTA", "DEGREE", "TEACHING_LICENSE", "OTHER"),
                            description = "Best matching credential category"
                        )
                    )
                ),
                description = "Up to 10 key certifications or degrees listed on the CV"
            ),
            "preferredRegions" to Schema.array(
                items = Schema.string(),
                description = "Suggested target countries/regions inferred from CV or language profile (e.g., Remote, UK, UAE, China, South Korea, Pakistan)"
            ),
            "searchKeywords" to Schema.array(
                items = Schema.string(),
                description = "Up to 6 sharp job-search phrases aligned with the candidate's CV"
            )
        )
    )

    private val packetSchema = Schema.obj(
        properties = mapOf(
            "readinessScore" to Schema.integer(description = "Honest 0-99 readiness score comparing the CV against the job requirements"),
            "fitSummary" to Schema.string(description = "2-3 sentence honest assessment of why the candidate matches or should prepare before applying"),
            "matchedStrengths" to Schema.array(
                items = Schema.string(),
                description = "3-5 specific strengths from the candidate CV/certs that match this role"
            ),
            "missingGaps" to Schema.array(
                items = Schema.string(),
                description = "1-3 practical gaps or checklist items to verify before applying"
            ),
            "tailoredPitch" to Schema.string(description = "Punchy 2-3 sentence outreach pitch ready to paste in a portal or email"),
            "coverLetter" to Schema.string(description = "Complete, human-sounding, tailored cover letter (3-4 short paragraphs) referencing actual CV credentials and the target organization")
        )
    )

    private val quickReviewSchema = Schema.obj(
        properties = mapOf(
            "reviews" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "externalKey" to Schema.string(description = "Exact externalKey of the evaluated job"),
                        "matchScore" to Schema.integer(description = "Accurate CV-based match score from 15 to 99"),
                        "priorityRank" to Schema.integer(description = "Application priority ranking from 15 to 100"),
                        "verdict" to Schema.enumeration(
                            values = listOf("STRONG_FIT", "GOOD_FIT", "STRETCH", "SKIP"),
                            description = "Overall recommendation verdict"
                        ),
                        "summary" to Schema.string(description = "One concise sentence (max 160 chars) citing specific CV skill/credential alignment or gap")
                    )
                ),
                description = "Review result for each submitted job"
            )
        )
    )

    private fun jsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private fun chatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            maxOutputTokens = 2048
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val cvPrimaryModel by lazy {
        jsonModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = cvAnalysisSchema,
            maxTokens = 4096,
            systemPrompt = "You are an expert CV/resume parser and career analyst. Extract factual details strictly from the provided CV document or text. Never invent degrees, employers, or certifications not present in the CV."
        )
    }

    private val cvFallbackModel by lazy {
        jsonModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = cvAnalysisSchema,
            maxTokens = 4096,
            systemPrompt = "You are an expert CV/resume parser and career analyst. Extract factual details strictly from the provided CV document or text. Never invent degrees, employers, or certifications not present in the CV."
        )
    }

    private val packetPrimaryModel by lazy {
        jsonModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = packetSchema,
            maxTokens = 4096,
            systemPrompt = "You are a senior career strategist and personal job application assistant. Write crisp, authentic, non-generic application materials grounded strictly in the candidate's CV and certifications."
        )
    }

    private val packetFallbackModel by lazy {
        jsonModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = packetSchema,
            maxTokens = 4096,
            systemPrompt = "You are a senior career strategist and personal job application assistant. Write crisp, authentic, non-generic application materials grounded strictly in the candidate's CV and certifications."
        )
    }

    private val reviewPrimaryModel by lazy {
        jsonModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = quickReviewSchema,
            maxTokens = 8192,
            systemPrompt = "You are a sharp personal job-match assistant. Score each job honestly against the candidate's real CV, certifications, years of experience, and location/work-mode preferences."
        )
    }

    private val reviewFallbackModel by lazy {
        jsonModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = quickReviewSchema,
            maxTokens = 8192,
            systemPrompt = "You are a sharp personal job-match assistant. Score each job honestly against the candidate's real CV, certifications, years of experience, and location/work-mode preferences."
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        input: Content
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(input).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        buffer.toString()
    }

    /**
     * Parses an uploaded CV (PDF, JPEG/PNG/WEBP image, or plain text) via multimodal Gemini
     * and returns structured profile, skills, certifications, and search keywords for accurate matching.
     */
    suspend fun analyzeUploadedCv(
        fileName: String,
        mimeType: String,
        fileBytes: ByteArray?,
        extractedText: String?
    ): Result<CvAnalysisResult> {
        return try {
            val promptContent = content {
                text(
                    "Analyze this uploaded CV file ($fileName) and extract structured candidate details " +
                        "for accurate job matching. Be strictly factual. If a field is absent, return an empty string, 0, or false."
                )
                if (fileBytes != null && fileBytes.isNotEmpty() && !extractedText.isNullOrBlank()) {
                    text("Extracted plain text:\n${extractedText.take(12000)}")
                } else if (fileBytes != null && fileBytes.isNotEmpty()) {
                    inlineData(fileBytes, mimeType)
                } else if (!extractedText.isNullOrBlank()) {
                    text("CV text:\n${extractedText.take(12000)}")
                } else {
                    throw IllegalArgumentException("This file format cannot be read directly. Upload a PDF, image (JPG/PNG), or TXT CV.")
                }
            }

            val rawJson = streamJson(cvPrimaryModel, cvFallbackModel, promptContent)
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty CV analysis."))
            }

            val obj = JSONObject(rawJson)
            val skills = obj.optJSONArray("skills").toStringList().take(10)
            val regions = obj.optJSONArray("preferredRegions").toStringList().take(8)
            val keywords = obj.optJSONArray("searchKeywords").toStringList().take(6)

            val certsArr = obj.optJSONArray("certifications") ?: JSONArray()
            val certs = buildList {
                for (i in 0 until certsArr.length()) {
                    val item = certsArr.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    if (title.isBlank()) continue
                    val issuer = item.optString("issuer").trim().ifBlank { "CV Extracted" }
                    val cat = CertCategory.fromRaw(item.optString("category").trim())
                    add(ExtractedCertItem(title = title.take(120), issuer = issuer.take(100), category = cat))
                }
            }.take(10)

            val result = CvAnalysisResult(
                fullName = obj.optString("fullName").trim().take(100),
                headline = obj.optString("headline").trim().take(140),
                currentLocation = obj.optString("currentLocation").trim().take(120),
                summaryText = obj.optString("summaryText").trim().take(2400),
                yearsExperience = obj.optLong("yearsExperience", 0L).coerceIn(0L, 45L),
                hasDegree = obj.optBoolean("hasDegree", false),
                teflLevel = TeflLevel.fromRaw(obj.optString("teflLevel").trim()),
                skills = skills,
                certifications = certs,
                preferredRegions = regions,
                searchKeywords = keywords
            )
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "CV analysis timed out", e)
            Result.failure(Exception("CV analysis timed out. Please try again with a smaller file or better connection."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "CV analysis failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Could not analyze CV."))
        }
    }

    suspend fun generateApplicationPacket(
        profile: UserProfile,
        certifications: List<Certification>,
        jobTitle: String,
        schoolName: String,
        location: String,
        workMode: String,
        jobDescription: String,
        category: OpportunityCategory = OpportunityCategory.TEACHING
    ): Result<AiApplicationPacket> {
        return try {
            val certsSummary = certifications
                .filter { it.category != CertCategory.CV.name }
                .take(12)
                .joinToString("\n") { "- ${it.title} (${it.issuer}${if (it.hoursCompleted > 0L) ", ${it.hoursCompleted}h" else ""})" }
                .ifBlank { "None listed yet" }

            val prompt = content {
                text(
                    """
                    Create a tailored job application packet for this candidate and opportunity.

                    CANDIDATE PROFILE:
                    Name: ${profile.fullName}
                    Location: ${profile.currentLocation}
                    Passport: ${profile.passportCountry}
                    Highest TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}
                    University Degree: ${if (profile.hasDegree) "Yes" else "No / Not specified"}
                    Years Experience: ${profile.yearsExperience}
                    Preferred Work Mode: ${WorkMode.fromRaw(profile.preferredMode).label}
                    Preferred Regions: ${profile.preferredRegions.joinToString(", ")}

                    UPLOADED CV SUMMARY (${profile.cvFileName.ifBlank { "Profile notes" }}):
                    ${profile.cvSummaryText.ifBlank { "No CV uploaded yet." }.take(2800)}

                    CREDENTIALS & CERTIFICATIONS:
                    $certsSummary

                    TARGET OPPORTUNITY:
                    Category: ${category.label}
                    Role: $jobTitle
                    Organization: $schoolName
                    Location: $location ($workMode)
                    Description / Requirements:
                    ${jobDescription.ifBlank { "No detailed description provided." }.take(2600)}
                    """.trimIndent()
                )
            }

            val rawJson = streamJson(packetPrimaryModel, packetFallbackModel, prompt)
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty application packet."))
            }

            val json = JSONObject(rawJson)
            val packet = AiApplicationPacket(
                coverLetter = json.optString("coverLetter").trim(),
                tailoredPitch = json.optString("tailoredPitch").trim(),
                fitSummary = json.optString("fitSummary").trim(),
                readinessScore = json.optInt("readinessScore", 70).coerceIn(10, 99),
                matchedStrengths = json.optJSONArray("matchedStrengths").toStringList().take(5)
                    .ifEmpty { listOf("Review CV alignment before submitting") },
                missingGaps = json.optJSONArray("missingGaps").toStringList().take(4)
            )
            Result.success(packet)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Application packet generation timed out", e)
            Result.failure(Exception("Draft generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Application packet generation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Failed to generate tailored application."))
        }
    }

    suspend fun quickReviewNewJobs(
        profile: UserProfile,
        certifications: List<Certification>,
        jobs: List<MatchedJob>
    ): Result<List<JobQuickReview>> {
        if (jobs.isEmpty()) return Result.success(emptyList())
        return try {
            val batch = jobs.take(12)
            val certsList = certifications
                .filter { it.category != CertCategory.CV.name }
                .take(12)
                .joinToString(", ") { it.title }
                .ifBlank { "None listed" }

            val jobsText = batch.mapIndexed { idx, job ->
                """
                [${idx + 1}] externalKey: ${job.externalKey}
                Title: ${job.title}
                Company: ${job.company}
                Location: ${job.location} (${WorkMode.fromRaw(job.workMode).label})
                Category: ${OpportunityCategory.fromRaw(job.category).label}
                Required Cert: ${job.requiredCert}
                Excerpt: ${job.description.take(360)}
                """.trimIndent()
            }.joinToString("\n\n")

            val prompt = content {
                text(
                    """
                    Evaluate each job below strictly against this candidate's CV and profile.
                    Assign an accurate CV-based matchScore (15-99), priorityRank (15-100), verdict, and a concise 1-sentence reason.

                    CANDIDATE:
                    Name: ${profile.fullName}
                    Location: ${profile.currentLocation} | Passport: ${profile.passportCountry}
                    TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}
                    Degree: ${if (profile.hasDegree) "Yes" else "No"} | Experience: ${profile.yearsExperience} yrs
                    Preferred Mode: ${WorkMode.fromRaw(profile.preferredMode).label}
                    Preferred Regions: ${profile.preferredRegions.joinToString(", ")}
                    Credentials: $certsList
                    CV Summary:
                    ${profile.cvSummaryText.ifBlank { "No CV summary provided yet." }.take(2200)}

                    JOBS TO EVALUATE:
                    $jobsText
                    """.trimIndent()
                )
            }

            val rawJson = streamJson(reviewPrimaryModel, reviewFallbackModel, prompt)
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned empty job reviews."))
            }

            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("reviews") ?: JSONArray()
            val allowedKeys = batch.map { it.externalKey }.toSet()
            val reviews = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val key = item.optString("externalKey").trim()
                    if (key !in allowedKeys) continue
                    val score = item.optInt("matchScore", 60).coerceIn(15, 99)
                    val priority = item.optInt("priorityRank", score).coerceIn(15, 100)
                    val verdict = AiVerdict.fromRaw(item.optString("verdict").trim()) ?: when {
                        score >= 78 -> AiVerdict.STRONG_FIT
                        score >= 60 -> AiVerdict.GOOD_FIT
                        score >= 42 -> AiVerdict.STRETCH
                        else -> AiVerdict.SKIP
                    }
                    val summary = item.optString("summary").trim().take(260)
                    add(
                        JobQuickReview(
                            externalKey = key,
                            verdict = verdict,
                            priorityRank = priority,
                            summary = summary.ifBlank { "CV alignment evaluated at $score%." },
                            refinedMatchScore = score
                        )
                    )
                }
            }
            Result.success(reviews)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Job review timed out", e)
            Result.failure(Exception("AI job matching timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Job review failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI job review failed."))
        }
    }

    suspend fun streamCoachReply(
        profile: UserProfile,
        certifications: List<Certification>,
        topJobs: List<MatchedJob> = emptyList(),
        history: List<ChatMessage>,
        userPrompt: String,
        onDelta: (String) -> Unit
    ): Result<String> {
        return try {
            val certsSummary = certifications
                .filter { it.category != CertCategory.CV.name }
                .take(12)
                .joinToString(", ") { it.title }
                .ifBlank { "None uploaded yet" }

            val jobsContext = topJobs.take(6).joinToString("\n") { job ->
                "- ${job.title} at ${job.company} (${job.location}, ${job.matchScore}% match, ${AiVerdict.fromRaw(job.aiVerdict)?.label ?: "Unreviewed"})"
            }.ifBlank { "No fetched jobs yet — suggest tapping Fetch Matches." }

            val systemPrompt = """
                You are TEFLPath's personal job-match assistant, powered by Gemini.
                Be concise, practical, encouraging, and strictly grounded in the user's real CV and current job matches.
                If they haven't uploaded a CV yet, kindly remind them they can tap Upload CV for sharper matches.

                CANDIDATE SNAPSHOT:
                Name: ${profile.fullName}
                Location: ${profile.currentLocation} | Passport: ${profile.passportCountry}
                Work Mode: ${WorkMode.fromRaw(profile.preferredMode).label} | Regions: ${profile.preferredRegions.joinToString(", ")}
                TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label} | Degree: ${if (profile.hasDegree) "Yes" else "No"} | Experience: ${profile.yearsExperience} yrs
                CV File: ${profile.cvFileName.ifBlank { "Not uploaded" }}
                Certifications: $certsSummary
                CV Highlights:
                ${profile.cvSummaryText.ifBlank { "No CV summary yet." }.take(2200)}

                TOP CURRENT JOB MATCHES:
                $jobsContext
            """.trimIndent()

            val primary = chatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
            val fallback = chatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)

            val chatHistory = history
                .filter { it.text.isNotBlank() && !it.isStreaming }
                .takeLast(12)
                .map { msg ->
                    content(if (msg.isUser) "user" else "model") { text(msg.text) }
                }

            val fullReply = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onDelta(accumulated.toString())
                    }
                }
                accumulated.toString()
            }

            if (fullReply.isBlank()) {
                Result.failure(IllegalStateException("Assistant returned an empty response."))
            } else {
                Result.success(fullReply)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Coach chat timed out", e)
            Result.failure(Exception("Assistant response timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Coach chat failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Assistant request failed."))
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val value = optString(i).trim()
                if (value.isNotBlank()) add(value)
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/data/JobFeedService.kt`

```kotlin
package com.example.data

import android.text.Html
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class FetchJobsResult(
    val jobs: List<MatchedJob>,
    val sourcesQueried: Int,
    val sourcesSucceeded: Int,
    val errorSummary: String? = null
)

object JobFeedService {
    private const val TAG = "JobFeedService"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val explicitEnglishCertRegex = Regex(
        "\\b(esl|efl|esol|eap|tefl|tesol|celta|delta|ielts|toefl|toeic|cambridge english|igcse english|english language|english literature|business english|spoken english|academic english|english teacher|english tutor|english instructor|english educator|english lecturer|english coach|english trainer)\\b"
    )

    private val teachingRoleRegex = Regex(
        "\\b(teacher|tutor|instructor|educator|lecturer|trainer|professor|faculty|coach|teaching|mentor)\\b"
    )

    private val englishSubjectRegex = Regex(
        "\\b(english|esl|efl|esol|eap|tefl|tesol|celta|ielts|toefl|toeic|igcse|phonics|literacy|ela|grammar|pronunciation|vocabulary|reading|writing|composition|literature|linguistics|oracy)\\b"
    )

    private val englishTeachingDescRegex = Regex(
        "\\b(teach(ing)? english|english (language|teacher|tutor|instructor|lessons?|classes?|courses?|learners?|students?|proficiency|conversation|literature|grammar|writing|reading|speaking|curriculum|speaker)|esl|efl|esol|eap|tefl|tesol|celta|ielts|toefl|cambridge english|igcse english|english as a second language|english as a foreign language)\\b"
    )

    private val callCenterTitleRegex = Regex(
        "\\b(call cent(er|re)|contact cent(er|re)|customer (support|service|care|success|experience|representative|specialist|agent|associate)|bpo|csr|client (support|service|care)|help ?desk|technical support|chat support|voice support|tele-?support|inbound|outbound|support agent|support specialist|service desk|telemarketing|telesales)\\b"
    )

    private val callCenterDescRegex = Regex(
        "\\b(call cent(er|re)|contact cent(er|re)|inbound calls|outbound calls|customer support|customer service|ticket(s|ing)|live chat|bpo|crm|zendesk|freshdesk|intercom|phone support)\\b"
    )

    private val hrTitleRegex = Regex(
        "\\b(hr|human resources|recruiter|recruiting|recruitment|talent acquisition|people operations|people ops|people & culture|hrbp|hr generalist|hr coordinator|hr assistant|hr manager|hr specialist|onboarding|staffing|employee relations|payroll|compensation & benefits|learning & development|l&d|training coordinator)\\b"
    )

    private val hrDescRegex = Regex(
        "\\b(human resources|talent acquisition|recruitment|onboarding|employee relations|applicant tracking|ats|hiring pipeline|hris|payroll|interview scheduling|people operations)\\b"
    )

    private val nonEnglishLanguageTitleRegex = Regex(
        "\\b(spanish|french|german|deutsch|englischlehrer|mandarin|chinese|cantonese|japanese|korean|arabic|urdu|hindi|punjabi|portuguese|italian|russian|dutch|polish|turkish|hebrew|vietnamese|thai|greek|latin|swedish|norwegian|finnish|danish|catalan|farsi|persian|ukrainian|czech|hungarian|romanian|indonesian|malay|tagalog|filipino)\\b"
    )

    private val unrelatedRoleTitleRegex = Regex(
        "\\b(math|maths|mathematics|algebra|calculus|geometry|physics|chemistry|biology|stem|coding|programming|python|java|javascript|typescript|react|node|devops|backend|frontend|fullstack|software|developer|engineer|data analyst|data scientist|accounting|accountant|finance|financial|bookkeeper|fitness|yoga|pilates|zumba|gym|personal trainer|music|piano|guitar|violin|drums|vocal|dance|ballet|art|drawing|painting|chess|sports|nursing|nurse|medical|doctor|dentist|pharmacist|seo|ux|ui|designer|driver|driving|chef|cook|barista|cleaner|housekeeper|security guard|warehouse)\\b"
    )

    private val nonEnglishPostingMarkers = listOf(
        "(m/w/d)", "(w/m/d)", "(d/m/w)", "(f/m/x)", "(m/f/d)",
        "wir suchen", "deine aufgaben", "das bringst du mit", "unser angebot",
        "vollzeit", "teilzeit", "lehrer", "lehrerin", "deutschland", "über uns", "für unsere",
        "nous recherchons", "votre profil", "temps plein", "enseignant", "professeur",
        "estamos buscando", "requisitos", "tiempo completo", "docente", "profesor"
    )

    val priorityCountryKeywords: List<Pair<String, Regex>> = listOf(
        "China" to Regex("\\b(china|beijing|shanghai|shenzhen|guangzhou|chengdu|hangzhou|nanjing|wuhan|xi'?an|suzhou|tianjin|chongqing)\\b"),
        "UAE" to Regex("\\b(uae|united arab emirates|dubai|abu dhabi|sharjah|ajman|al ain|ras al khaimah)\\b"),
        "South Korea" to Regex("\\b(south korea|korea|seoul|busan|incheon|daegu|daejeon|gwangju|epik|hagwon|gangnam)\\b"),
        "Pakistan" to Regex("\\b(pakistan|islamabad|lahore|karachi|abbottabad|rawalpindi|peshawar|faisalabad|multan|quetta)\\b"),
        "UK" to Regex("\\b(uk|u\\.k\\.|united kingdom|england|london|manchester|birmingham|edinburgh|glasgow|bristol|leeds|liverpool|oxford|cambridge|scotland|wales|britain|british)\\b")
    )

    fun detectTargetCountry(title: String, location: String, description: String = ""): String? {
        val header = "$title $location".lowercase()
        priorityCountryKeywords.firstOrNull { (_, regex) -> regex.containsMatchIn(header) }?.let {
            return it.first
        }
        val body = description.lowercase().take(1800)
        return priorityCountryKeywords.firstOrNull { (_, regex) -> regex.containsMatchIn(body) }?.first
    }

    suspend fun fetchMatchedJobs(
        profile: UserProfile,
        certifications: List<Certification>,
        extraKeywords: List<String> = emptyList()
    ): FetchJobsResult = withContext(Dispatchers.IO) {
        val cvKeywords = extraKeywords
            .map { it.trim() }
            .filter { it.length in 3..40 }
            .distinctBy { it.lowercase() }
            .take(3)

        val baseEndpoints: List<Pair<String, () -> List<RawJob>>> = listOf(
            // Teaching / TEFL / ESL / Higher Education
            "RemotiveEnglish" to { fetchFromRemotive("english teacher") },
            "RemotiveESL" to { fetchFromRemotive("ESL") },
            "RemotiveTEFL" to { fetchFromRemotive("TEFL") },
            "RemotiveChina" to { fetchFromRemotive("english china") },
            "RemotiveUAE" to { fetchFromRemotive("english dubai") },
            "RemotiveKorea" to { fetchFromRemotive("english korea") },
            "RemotivePakistan" to { fetchFromRemotive("english pakistan") },
            "RemotiveUK" to { fetchFromRemotive("english uk") },
            "JobicyTeacher" to { fetchFromJobicy("teacher") },
            "JobicyEdu" to { fetchFromJobicy("education") },
            // Call Center / Customer Support / BPO
            "RemotiveSupport" to { fetchFromRemotive("customer support") },
            "RemotiveCallCenter" to { fetchFromRemotive("call center") },
            "JobicySupport" to { fetchFromJobicy("customer-support") },
            // HR / Human Resources / Recruitment
            "RemotiveHR" to { fetchFromRemotive("human resources") },
            "RemotiveRecruiter" to { fetchFromRemotive("recruiter") },
            "JobicyHR" to { fetchFromJobicy("hr") },
            // International / Europe / UK English roles
            "Arbeitnow" to { fetchFromArbeitnow() }
        )

        val cvEndpoints = cvKeywords.map { kw ->
            "RemotiveCV_$kw" to { fetchFromRemotive(kw) }
        }
        val endpoints = baseEndpoints + cvEndpoints

        val results = coroutineScope {
            endpoints.map { (name, fetcher) ->
                async(Dispatchers.IO) {
                    try {
                        Triple(name, fetcher(), null as String?)
                    } catch (e: Exception) {
                        Log.w(TAG, "Source $name failed: ${e.message}")
                        Triple(name, emptyList(), "$name: ${e.localizedMessage ?: "unreachable"}")
                    }
                }
            }.awaitAll()
        }

        val rawJobs = mutableListOf<RawJob>()
        val errors = mutableListOf<String>()
        var succeeded = 0
        for ((_, batch, err) in results) {
            if (err == null) {
                succeeded++
                rawJobs.addAll(batch)
            } else {
                errors.add(err)
            }
        }

        val unique = rawJobs
            .distinctBy { it.externalKey }
            .filter { isEnglishBasedJob(it.title, it.description) }
        val scored = unique
            .map { scoreJob(it, profile, certifications, cvKeywords) }
            .filter { it.matchScore >= 35L }
            .sortedWith(
                compareByDescending<MatchedJob> { detectTargetCountry(it.title, it.location, it.description) != null }
                    .thenByDescending { it.matchScore }
            )
            .take(65)

        FetchJobsResult(
            jobs = scored,
            sourcesQueried = endpoints.size,
            sourcesSucceeded = succeeded,
            errorSummary = if (succeeded == 0) errors.joinToString("; ") else null
        )
    }

    fun rescoreExistingJobs(
        jobs: List<MatchedJob>,
        profile: UserProfile,
        certifications: List<Certification>,
        cvSkills: List<String> = emptyList()
    ): List<MatchedJob> {
        val cvTokens = (cvSkills + profile.cvSummaryText.split(Regex("[^A-Za-z0-9+]+")))
            .map { it.trim().lowercase() }
            .filter { it.length >= 4 && it !in stopWords }
            .distinct()
            .take(35)
        return jobs.map { job ->
            val raw = RawJob(
                externalKey = job.externalKey,
                title = job.title,
                company = job.company,
                location = job.location,
                workMode = WorkMode.fromRaw(job.workMode),
                salaryText = job.salaryText,
                description = job.description,
                applyUrl = job.applyUrl,
                source = job.source,
                publishedLabel = job.publishedLabel
            )
            val rescored = scoreJob(raw, profile, certifications, cvTokens)
            job.copy(
                matchScore = rescored.matchScore,
                matchReasons = rescored.matchReasons,
                aiReviewed = false,
                aiVerdict = "",
                aiReviewSummary = "",
                aiPriorityRank = 0L,
                updatedAtMs = System.currentTimeMillis()
            )
        }
    }

    private val stopWords = setOf(
        "with", "from", "that", "this", "have", "were", "will", "your", "their", "about",
        "into", "across", "using", "strong", "dedicated", "experience", "teacher", "teaching",
        "work", "role", "skills", "years", "summary", "profile", "education", "core"
    )

    private data class RawJob(
        val externalKey: String,
        val title: String,
        val company: String,
        val location: String,
        val workMode: WorkMode,
        val salaryText: String,
        val description: String,
        val applyUrl: String,
        val source: String,
        val publishedLabel: String
    )

    private fun httpGet(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "TEFLPath-Android/1.0")
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    private fun stripHtml(raw: String): String {
        val decoded = Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
        return decoded.replace(Regex("\\s+"), " ").trim().take(3600)
    }

    private fun fetchFromRemotive(query: String): List<RawJob> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val body = httpGet("https://remotive.com/api/remote-jobs?search=$encoded&limit=20")
        val root = JSONObject(body)
        val arr = root.optJSONArray("jobs") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { obj.optString("url") }
            val title = obj.optString("title").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("description"))
            if (!isEnglishBasedJob(title, desc)) continue
            list.add(
                RawJob(
                    externalKey = "remotive_$id",
                    title = title,
                    company = obj.optString("company_name").ifBlank { "Education Employer" },
                    location = obj.optString("candidate_required_location").ifBlank { "Remote Worldwide" },
                    workMode = WorkMode.REMOTE,
                    salaryText = obj.optString("salary").trim(),
                    description = desc,
                    applyUrl = obj.optString("url").trim(),
                    source = "Remotive",
                    publishedLabel = obj.optString("publication_date").take(10)
                )
            )
        }
        return list
    }

    private fun fetchFromJobicy(tag: String): List<RawJob> {
        val encodedTag = java.net.URLEncoder.encode(tag, "UTF-8")
        val body = httpGet("https://jobicy.com/api/v2/remote-jobs?count=40&tag=$encodedTag")
        val root = JSONObject(body)
        val arr = root.optJSONArray("jobs") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { obj.optString("url") }
            val title = obj.optString("jobTitle").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("jobDescription").ifBlank { obj.optString("jobExcerpt") })
            if (!isEnglishBasedJob(title, desc)) continue
            val minSal = obj.optString("annualSalaryMin")
            val maxSal = obj.optString("annualSalaryMax")
            val currency = obj.optString("salaryCurrency")
            val salary = if (minSal.isNotBlank() && maxSal.isNotBlank()) {
                "$currency $minSal–$maxSal"
            } else ""
            list.add(
                RawJob(
                    externalKey = "jobicy_$id",
                    title = title,
                    company = obj.optString("companyName").ifBlank { "Global Academy" },
                    location = obj.optString("jobGeo").ifBlank { "Remote" },
                    workMode = WorkMode.REMOTE,
                    salaryText = salary,
                    description = desc,
                    applyUrl = obj.optString("url").trim(),
                    source = "Jobicy",
                    publishedLabel = obj.optString("pubDate").take(10)
                )
            )
        }
        return list
    }

    private fun fetchFromArbeitnow(): List<RawJob> {
        val body = httpGet("https://www.arbeitnow.com/api/job-board-api")
        val root = JSONObject(body)
        val arr = root.optJSONArray("data") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val slug = obj.optString("slug").ifBlank { obj.optString("url") }
            val title = obj.optString("title").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("description"))
            if (!isEnglishBasedJob(title, desc)) continue
            val isRemote = obj.optBoolean("remote", false)
            list.add(
                RawJob(
                    externalKey = "arbeitnow_$slug",
                    title = title,
                    company = obj.optString("company_name").ifBlank { "School / Institute" },
                    location = obj.optString("location").ifBlank { if (isRemote) "Remote" else "International" },
                    workMode = if (isRemote) WorkMode.REMOTE else WorkMode.ABROAD,
                    salaryText = "",
                    description = desc,
                    applyUrl = obj.optString("url").trim(),
                    source = "Arbeitnow",
                    publishedLabel = "Recent"
                )
            )
        }
        return list
    }

    /**
     * Classifies an English-language posting into Teaching, Call Center, or HR.
     * Returns null when the posting is not written in English or is unrelated.
     */
    fun classifyJobCategory(title: String, desc: String): OpportunityCategory? {
        val combined = "$title $desc"
        val letters = combined.filter { it.isLetter() }
        if (letters.isNotEmpty()) {
            val nonLatinLetters = letters.count { it.code > 0x024F }
            if (nonLatinLetters.toFloat() / letters.length > 0.12f) return null
        }

        val titleLower = title.lowercase()
        val descLower = desc.lowercase().take(2000)
        val combinedLower = "$titleLower $descLower"

        if (listOf("(m/w/d)", "(w/m/d)", "(d/m/w)", "(f/m/x)", "(m/f/d)").any { it in titleLower }) {
            return null
        }
        if (nonEnglishPostingMarkers.count { it in combinedLower } >= 2) {
            return null
        }

        val hasExplicitEnglishInTitle = explicitEnglishCertRegex.containsMatchIn(titleLower)
        val hasEnglishSubjectInTitle = englishSubjectRegex.containsMatchIn(titleLower)
        val hasTeachingRoleInTitle = teachingRoleRegex.containsMatchIn(titleLower)

        if (nonEnglishLanguageTitleRegex.containsMatchIn(titleLower) && !hasExplicitEnglishInTitle) {
            return null
        }

        // 1. Teaching / TEFL / ESL / English / Higher Ed
        if (hasExplicitEnglishInTitle && (hasTeachingRoleInTitle || Regex("\\b(esl|efl|esol|eap|tefl|tesol|celta|ielts|toefl|toeic)\\b").containsMatchIn(titleLower))) {
            return OpportunityCategory.TEACHING
        }
        if (hasEnglishSubjectInTitle && hasTeachingRoleInTitle) {
            return OpportunityCategory.TEACHING
        }
        if (hasTeachingRoleInTitle && !unrelatedRoleTitleRegex.containsMatchIn(titleLower) && englishTeachingDescRegex.containsMatchIn(descLower)) {
            return OpportunityCategory.TEACHING
        }

        // 2. HR / Human Resources / Recruitment
        if (hrTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.HR
        }
        if (hrDescRegex.containsMatchIn(descLower) && Regex("\\b(coordinator|assistant|specialist|manager|advisor|officer|associate|generalist|partner|executive)\\b").containsMatchIn(titleLower) && !unrelatedRoleTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.HR
        }

        // 3. Call Center / Customer Support / BPO
        if (callCenterTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.CALL_CENTER
        }
        if (callCenterDescRegex.containsMatchIn(descLower) && Regex("\\b(agent|representative|associate|specialist|executive|advisor|support)\\b").containsMatchIn(titleLower) && !unrelatedRoleTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.CALL_CENTER
        }

        return null
    }

    fun isEnglishBasedJob(title: String, desc: String): Boolean =
        classifyJobCategory(title, desc) != null

    private fun scoreJob(
        raw: RawJob,
        profile: UserProfile,
        certifications: List<Certification>,
        cvKeywords: List<String> = emptyList()
    ): MatchedJob {
        val category = classifyJobCategory(raw.title, raw.description) ?: OpportunityCategory.TEACHING
        val haystack = "${raw.title} ${raw.description} ${raw.location}".lowercase()
        val userLevel = TeflLevel.fromRaw(profile.teflLevel)
        val reasons = mutableListOf<String>()
        var score = 40

        val requiredCert = when (category) {
            OpportunityCategory.TEACHING -> when {
                "delta" in haystack -> "DELTA"
                "celta" in haystack -> "CELTA"
                "level 5" in haystack || "168" in haystack -> "Level 5 TEFL"
                "tesol" in haystack -> "TESOL"
                "tefl" in haystack -> "120h TEFL"
                else -> "TEFL / ESL"
            }
            OpportunityCategory.CALL_CENTER -> "Fluent English"
            OpportunityCategory.HR -> "HR / Admin Skills"
            OpportunityCategory.SCHOLARSHIP -> "Degree + SOP"
        }

        when (category) {
            OpportunityCategory.TEACHING -> {
                if (userLevel != TeflLevel.NONE) {
                    score += 20
                    reasons.add("Matches ${userLevel.shortLabel}")
                }
                if ("tefl" in haystack || "esl" in haystack || "efl" in haystack || "tesol" in haystack) {
                    score += 12
                    reasons.add("Direct TEFL/ESL role")
                } else {
                    score += 8
                    reasons.add("English teaching focus")
                }
            }
            OpportunityCategory.CALL_CENTER -> {
                score += 16
                reasons.add("English Call Center / Support")
                if (profile.yearsExperience >= 1) {
                    score += 8
                    reasons.add("Strong communication background")
                }
            }
            OpportunityCategory.HR -> {
                score += 16
                reasons.add("English HR / Recruitment")
                if (profile.hasDegree) {
                    score += 10
                    reasons.add("Degree matches HR role")
                }
            }
            OpportunityCategory.SCHOLARSHIP -> {
                score += 20
                reasons.add("MS Abroad Scholarship")
            }
        }

        val keywordHits = cvKeywords
            .map { it.trim() }
            .filter { it.length >= 3 && it.lowercase() in haystack }
            .distinctBy { it.lowercase() }
        if (keywordHits.isNotEmpty()) {
            score += (keywordHits.size * 5).coerceAtMost(15)
            reasons.add(0, "CV match: ${keywordHits.take(2).joinToString(", ")}")
        }

        if (profile.preferredMode == WorkMode.ALL.name || profile.preferredMode == raw.workMode.name) {
            score += 8
            reasons.add("Matches ${raw.workMode.label} preference")
        }

        val targetCountry = detectTargetCountry(raw.title, raw.location, raw.description)
        if (targetCountry != null) {
            score += 14
            reasons.add("Priority: $targetCountry")
        } else {
            val regionHit = profile.preferredRegions.firstOrNull { region ->
                val r = region.lowercase()
                r in haystack || (r == "remote" && raw.workMode == WorkMode.REMOTE)
            }
            if (regionHit != null) {
                score += 8
                reasons.add("Region: $regionHit")
            }
        }

        if (certifications.any { it.verified }) {
            score += 4
            reasons.add("Credentials ready in Vault")
        }

        return MatchedJob(
            externalKey = raw.externalKey.take(200),
            title = raw.title.take(180),
            company = raw.company.take(140),
            location = raw.location.take(140),
            workMode = raw.workMode.name,
            salaryText = raw.salaryText.take(100),
            description = raw.description.take(4000),
            applyUrl = raw.applyUrl.take(500),
            source = raw.source.take(80),
            requiredCert = requiredCert.take(80),
            matchScore = score.coerceIn(0, 99).toLong(),
            matchReasons = reasons.take(5),
            publishedLabel = raw.publishedLabel.take(60),
            category = category.name
        )
    }
}

```

---

## `app/src/main/java/com/example/data/JobMatchWorker.kt`

```kotlin
package com.example.data

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.core.JobNotificationHelper
import com.example.widget.TeflPathWidgetProvider
import java.util.concurrent.TimeUnit

class JobMatchWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefsStore = PrefsStore(applicationContext)
        val prefs = prefsStore.getSnapshot()
        if (!prefs.alertsEnabled && !prefs.aiJobManagerEnabled) {
            return Result.success()
        }

        val repo = LocalRepository(applicationContext)
        val profile = repo.getProfileOnce().getOrNull() ?: UserProfile()
        val certs = repo.getCertificationsOnce().getOrDefault(emptyList())

        repo.pruneNonEnglishJobs { JobFeedService.isEnglishBasedJob(it.title, it.description) }

        val fetchResult = JobFeedService.fetchMatchedJobs(profile, certs)
        if (fetchResult.jobs.isEmpty()) {
            return if (fetchResult.sourcesSucceeded == 0) Result.retry() else Result.success()
        }

        val newlyAdded = repo.upsertFetchedJobs(fetchResult.jobs).getOrElse {
            Log.w(TAG, "Failed saving background matches: ${it.message}")
            return Result.retry()
        }

        var reviewedCount = 0
        var topVerdictLabel: String? = null
        if (profile.aiJobManagerEnabled && profile.autoReviewEnabled && newlyAdded.isNotEmpty()) {
            val ai = AiApplicationAssistant()
            ai.quickReviewNewJobs(profile, certs, newlyAdded)
                .onSuccess { reviews ->
                    reviewedCount = reviews.size
                    repo.applyAiReviews(reviews)
                    topVerdictLabel = reviews.maxByOrNull { it.priorityRank }?.verdict?.label
                }
                .onFailure { err ->
                    Log.w(TAG, "Background quick-review skipped: ${err.message}")
                }
        }

        // Daily Auto-Prep Assistant: prepare tailored drafts into Tracker (status = DRAFTING, never fake APPLIED).
        var draftedCount = 0
        if (profile.dailyAutoPrepEnabled) {
            val ai = AiApplicationAssistant()
            val allJobsNow = repo.getMatchedJobsOnce().getOrDefault(emptyList())
            val existingKeys = repo.getApplicationsOnce().getOrDefault(emptyList())
                .map { it.externalJobKey }
                .filter { it.isNotBlank() }
                .toMutableSet()

            val jobCandidates = allJobsNow
                .filter { !it.applied && it.matchScore >= profile.minMatchScore && it.externalKey !in existingKeys }
                .sortedByDescending { it.matchScore }
                .take(4)

            for (job in jobCandidates) {
                val category = OpportunityCategory.fromRaw(job.category)
                ai.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = job.title,
                    schoolName = job.company,
                    location = job.location,
                    workMode = WorkMode.fromRaw(job.workMode).label,
                    jobDescription = job.description,
                    category = category
                ).onSuccess { packet ->
                    repo.saveApplication(
                        JobApplication(
                            externalJobKey = job.externalKey,
                            jobTitle = job.title,
                            schoolName = job.company,
                            location = job.location,
                            workMode = job.workMode,
                            salaryText = job.salaryText,
                            applyUrl = job.applyUrl,
                            source = "Daily Auto-Prep",
                            requiredCert = job.requiredCert,
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared draft (${category.label}). Open portal link to submit, then tap Mark Applied.",
                            category = category.name
                        )
                    )
                    existingKeys.add(job.externalKey)
                    draftedCount++
                }
            }

            // Also auto-prepare 1 priority MS abroad scholarship per online cycle if not yet queued.
            val nextScholarship = OpportunityDirectory.allLinks
                .filter { it.category == OpportunityCategory.SCHOLARSHIP && "dir_${it.id}" !in existingKeys }
                .sortedByDescending { it.isPriorityCountry }
                .firstOrNull()

            if (nextScholarship != null) {
                val extKey = "dir_${nextScholarship.id}"
                ai.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = nextScholarship.title,
                    schoolName = nextScholarship.organization,
                    location = nextScholarship.region,
                    workMode = "Abroad",
                    jobDescription = nextScholarship.notes,
                    category = OpportunityCategory.SCHOLARSHIP
                ).onSuccess { packet ->
                    repo.saveApplication(
                        JobApplication(
                            externalJobKey = extKey,
                            jobTitle = nextScholarship.title,
                            schoolName = nextScholarship.organization,
                            location = nextScholarship.region,
                            workMode = WorkMode.ABROAD.name,
                            applyUrl = nextScholarship.url,
                            source = "24/7 Online Auto-Prep",
                            requiredCert = "Degree + SOP",
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared MS Scholarship SOP draft. Open official portal to submit, then tap Mark Applied.",
                            category = OpportunityCategory.SCHOLARSHIP.name
                        )
                    )
                    draftedCount++
                }
            }
            Log.i(TAG, "Daily Auto-Prep prepared $draftedCount new drafts")
        }

        prefsStore.recordFetch(System.currentTimeMillis(), reviewedCount + draftedCount)

        val allJobs = repo.getMatchedJobsOnce().getOrDefault(emptyList())
        val unseenCount = allJobs.count { !it.seen }
        TeflPathWidgetProvider.updateSnapshot(
            context = applicationContext,
            matchedCount = allJobs.size,
            unseenCount = unseenCount,
            appsCount = (repo.countAllLocalItems().getOrDefault(0) - allJobs.size - certs.size - 1).coerceAtLeast(0),
            aiManagerOn = profile.aiJobManagerEnabled
        )

        if (profile.alertsEnabled) {
            val qualifying = newlyAdded.filter { it.matchScore >= profile.minMatchScore }
            val top = qualifying.maxByOrNull { it.matchScore }
            if (top != null) {
                JobNotificationHelper.sendNewMatchNotification(
                    context = applicationContext,
                    newMatchCount = qualifying.size,
                    topJobTitle = top.title,
                    topCompany = top.company,
                    matchScore = top.matchScore.toInt(),
                    aiVerdictLabel = if (draftedCount > 0) "$draftedCount Ready to Submit" else topVerdictLabel
                )
            }
        }

        return Result.success()
    }

    companion object {
        private const val TAG = "JobMatchWorker"
    }
}

object JobMatchScheduler {
    private const val PERIODIC_WORK_NAME = "teflpath_periodic_job_match"
    private const val CATCHUP_WORK_NAME = "teflpath_online_catchup_match"

    fun schedulePeriodic(
        context: Context,
        intervalHours: Long,
        enabled: Boolean,
        online24x7FastMode: Boolean = false
    ) {
        val intervalMinutes = if (online24x7FastMode) 15L else (intervalHours.coerceIn(1L, 24L) * 60L)
        schedule24x7Online(context, intervalMinutes, enabled)
    }

    fun schedule24x7Online(context: Context, intervalMinutes: Long, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            return
        }
        val clampedMinutes = intervalMinutes.coerceIn(15L, 24L * 60L)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<JobMatchWorker>(clampedMinutes, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun triggerIfStaleOnline(
        context: Context,
        lastFetchEpochMs: Long,
        minAgeMs: Long = 15L * 60L * 1000L
    ) {
        val now = System.currentTimeMillis()
        if (lastFetchEpochMs > 0L && now - lastFetchEpochMs < minAgeMs) return
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<JobMatchWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            CATCHUP_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun triggerOneTimeNow(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<JobMatchWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}

```

---

## `app/src/main/java/com/example/data/LocalRepository.kt`

```kotlin
package com.example.data

import android.content.Context
import com.example.data.local.CertificationEntity
import com.example.data.local.JobApplicationEntity
import com.example.data.local.MatchedJobEntity
import com.example.data.local.TeflDao
import com.example.data.local.TeflDatabase
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

class LocalRepository(private val dao: TeflDao) {

    constructor(context: Context) : this(TeflDatabase.getInstance(context).teflDao())

    private fun safeDocId(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
        return "j_" + digest.joinToString("") { "%02x".format(it) }.take(28)
    }

    // --- USER PROFILE ---
    fun observeProfile(): Flow<UserProfile?> =
        dao.observeProfile().map { it?.toDomain() }

    suspend fun getProfileOnce(): Result<UserProfile?> = runCatching {
        dao.getProfileOnce()?.toDomain()
    }

    suspend fun upsertProfile(profile: UserProfile): Result<Unit> = runCatching {
        val normalized = profile.copy(
            fullName = profile.fullName.trim().ifBlank { "TEFL Educator" }.take(100),
            preferredRegions = profile.preferredRegions.map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Remote") },
            yearsExperience = profile.yearsExperience.coerceIn(0L, 60L),
            autoFetchHours = profile.autoFetchHours.coerceIn(1L, 168L),
            minMatchScore = profile.minMatchScore.coerceIn(0L, 100L)
        )
        dao.upsertProfile(UserProfileEntity.fromDomain(normalized))
    }

    // --- CERTIFICATIONS & DOCUMENT VAULT ---
    fun observeCertifications(): Flow<List<Certification>> =
        dao.observeCertifications().map { list -> list.map { it.toDomain() } }

    suspend fun getCertificationsOnce(): Result<List<Certification>> = runCatching {
        dao.getCertificationsOnce().map { it.toDomain() }
    }

    suspend fun saveCertification(cert: Certification): Result<Unit> = runCatching {
        val id = cert.id.ifBlank { UUID.randomUUID().toString() }
        dao.upsertCertification(CertificationEntity.fromDomain(cert, id))
    }

    suspend fun deleteCertification(certId: String): Result<Unit> = runCatching {
        dao.deleteCertificationById(certId)
    }

    // --- APPLICATIONS ---
    fun observeApplications(): Flow<List<JobApplication>> =
        dao.observeApplications().map { list -> list.map { it.toDomain() } }

    suspend fun getApplicationsOnce(): Result<List<JobApplication>> = runCatching {
        dao.getApplicationsOnce().map { it.toDomain() }
    }

    suspend fun saveApplication(app: JobApplication): Result<String> = runCatching {
        val id = app.id.ifBlank { UUID.randomUUID().toString() }
        dao.upsertApplication(JobApplicationEntity.fromDomain(app, id))
        id
    }

    suspend fun updateApplicationStatus(
        appId: String,
        status: ApplicationStatus,
        appliedDateLabel: String? = null
    ): Result<Unit> = runCatching {
        dao.updateApplicationStatus(
            id = appId,
            status = status.name,
            appliedDateLabel = appliedDateLabel?.takeIf { it.isNotBlank() },
            updatedAtMs = System.currentTimeMillis()
        )
    }

    suspend fun deleteApplication(appId: String): Result<Unit> = runCatching {
        dao.deleteApplicationById(appId)
    }

    // --- MATCHED JOBS ---
    fun observeMatchedJobs(): Flow<List<MatchedJob>> =
        dao.observeMatchedJobs().map { list ->
            list.map { it.toDomain() }
                .sortedWith(
                    compareByDescending<MatchedJob> { if (it.aiReviewed) it.aiPriorityRank else it.matchScore }
                        .thenByDescending { it.updatedAtMs }
                )
        }

    suspend fun getMatchedJobsOnce(): Result<List<MatchedJob>> = runCatching {
        dao.getMatchedJobsOnce().map { it.toDomain() }
    }

    suspend fun upsertFetchedJobs(fetched: List<MatchedJob>): Result<List<MatchedJob>> = runCatching {
        val existingByKey = dao.getMatchedJobsOnce().associateBy { it.externalKey }
        val newlyCreated = mutableListOf<MatchedJob>()

        for (job in fetched) {
            val docId = safeDocId(job.externalKey)
            val existing = existingByKey[job.externalKey]
            if (existing != null) {
                val updated = existing.copy(
                    title = job.title.take(180),
                    company = job.company.take(140),
                    location = job.location.take(140),
                    workMode = job.workMode,
                    salaryText = job.salaryText.take(100),
                    description = job.description.take(4000),
                    applyUrl = job.applyUrl.take(500),
                    source = job.source.take(80),
                    requiredCert = job.requiredCert.take(80),
                    matchScore = job.matchScore.coerceIn(0L, 100L),
                    matchReasonsCsv = job.matchReasons.joinToString("|||"),
                    publishedLabel = job.publishedLabel.take(60),
                    category = job.category,
                    updatedAtMs = System.currentTimeMillis()
                )
                dao.upsertMatchedJob(updated)
            } else {
                val entity = MatchedJobEntity.fromDomain(job, docId)
                dao.upsertMatchedJob(entity)
                newlyCreated.add(entity.toDomain())
            }
        }
        newlyCreated
    }

    suspend fun applyAiReviews(reviews: List<JobQuickReview>): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        for (review in reviews) {
            dao.applyAiReview(
                externalKey = review.externalKey,
                verdict = review.verdict.name,
                summary = review.summary.trim().take(600),
                priorityRank = review.priorityRank.coerceIn(0, 100).toLong(),
                refinedMatchScore = review.refinedMatchScore?.coerceIn(0, 99)?.toLong(),
                updatedAtMs = now
            )
        }
    }

    suspend fun updateJobScores(jobs: List<MatchedJob>): Result<Unit> = runCatching {
        for (job in jobs) {
            if (job.id.isNotBlank()) {
                dao.upsertMatchedJob(MatchedJobEntity.fromDomain(job, job.id))
            }
        }
    }

    suspend fun markJobSeen(jobId: String): Result<Unit> = runCatching {
        dao.markJobSeen(jobId, System.currentTimeMillis())
    }

    suspend fun markJobApplied(jobId: String): Result<Unit> = runCatching {
        dao.markJobApplied(jobId, System.currentTimeMillis())
    }

    suspend fun countAllLocalItems(): Result<Int> = runCatching {
        val profileCount = if (dao.getProfileOnce() != null) 1 else 0
        profileCount +
            dao.getCertificationsOnce().size +
            dao.getApplicationsOnce().size +
            dao.getMatchedJobsOnce().size
    }

    suspend fun pruneNonEnglishJobs(isEnglishJob: (MatchedJob) -> Boolean): Result<Int> = runCatching {
        val all = dao.getMatchedJobsOnce()
        var removed = 0
        for (entity in all) {
            val domain = entity.toDomain()
            if (!domain.applied && !isEnglishJob(domain)) {
                dao.deleteMatchedJobById(entity.id)
                removed++
            }
        }
        removed
    }

    suspend fun clearAllLocalData(): Result<Unit> = runCatching {
        dao.clearCertifications()
        dao.clearApplications()
        dao.clearMatchedJobs()
        dao.clearProfiles()
    }
}

```

---

## `app/src/main/java/com/example/data/Models.kt`

```kotlin
package com.example.data

enum class TeflLevel(val label: String, val shortLabel: String, val rank: Int) {
    NONE("No TEFL Yet", "None", 0),
    TEFL_120("120-Hour TEFL", "120h TEFL", 1),
    TEFL_150("150-Hour TEFL", "150h TEFL", 2),
    LEVEL_5_168("Level 5 TEFL (168h)", "Level 5", 3),
    TESOL("TESOL Certified", "TESOL", 3),
    CELTA("Cambridge CELTA", "CELTA", 4),
    DELTA("Cambridge DELTA", "DELTA", 5);

    companion object {
        fun fromRaw(raw: String?): TeflLevel =
            entries.firstOrNull { it.name == raw } ?: TEFL_120
    }
}

enum class WorkMode(val label: String) {
    ALL("All"),
    REMOTE("Remote"),
    ABROAD("Abroad"),
    HYBRID("Hybrid");

    companion object {
        fun fromRaw(raw: String?): WorkMode =
            entries.firstOrNull { it.name == raw } ?: REMOTE
    }
}

enum class CertCategory(val label: String) {
    TEFL("TEFL"),
    TESOL("TESOL"),
    CELTA("CELTA"),
    DEGREE("Degree"),
    TEACHING_LICENSE("License"),
    BACKGROUND_CHECK("Background Check"),
    PASSPORT("Passport"),
    CV("CV / Resume"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): CertCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ApplicationStatus(val label: String, val stepOrder: Int) {
    SAVED("Saved", 0),
    DRAFTING("Drafting", 1),
    APPLIED("Applied", 2),
    INTERVIEW("Interview", 3),
    OFFER("Offer", 4),
    REJECTED("Rejected", 5),
    WITHDRAWN("Withdrawn", 6);

    companion object {
        fun fromRaw(raw: String?): ApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: SAVED
    }
}

enum class AiVerdict(val label: String) {
    STRONG_FIT("Strong Fit"),
    GOOD_FIT("Good Fit"),
    STRETCH("Stretch"),
    SKIP("Skip");

    companion object {
        fun fromRaw(raw: String?): AiVerdict? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class OpportunityCategory(val label: String) {
    TEACHING("Teaching"),
    CALL_CENTER("Call Center"),
    HR("HR"),
    SCHOLARSHIP("MS Scholarship");

    companion object {
        fun fromRaw(raw: String?): OpportunityCategory =
            entries.firstOrNull { it.name == raw } ?: TEACHING
    }
}

data class UserProfile(
    val id: String = "local_user",
    val userId: String = "local_user",
    val fullName: String = "Rida Qureshi",
    val email: String = "motivationxyrik@gmail.com",
    val currentLocation: String = "Abbottabad, Pakistan",
    val passportCountry: String = "Pakistan",
    val preferredRegions: List<String> = listOf("China", "UAE", "South Korea", "Pakistan", "UK", "Remote"),
    val preferredMode: String = WorkMode.ALL.name,
    val teflLevel: String = TeflLevel.TEFL_120.name,
    val hasDegree: Boolean = true,
    val yearsExperience: Long = 2L,
    val cvSummaryText: String = "",
    val cvFileName: String = "",
    val alertsEnabled: Boolean = true,
    val aiJobManagerEnabled: Boolean = true,
    val autoReviewEnabled: Boolean = true,
    val dailyAutoPrepEnabled: Boolean = true,
    val autoFetchHours: Long = 24L,
    val minMatchScore: Long = 55L,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class Certification(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val issuer: String = "",
    val category: String = CertCategory.TEFL.name,
    val credentialId: String = "",
    val hoursCompleted: Long = 120L,
    val issueDate: String = "",
    val expiryDate: String = "",
    val documentFileName: String = "",
    val documentMimeType: String = "",
    val documentSizeBytes: Long = 0L,
    val localDocumentPath: String = "",
    val notes: String = "",
    val verified: Boolean = false,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class JobApplication(
    val id: String = "",
    val userId: String = "local_user",
    val externalJobKey: String = "",
    val jobTitle: String = "",
    val schoolName: String = "",
    val location: String = "",
    val workMode: String = WorkMode.REMOTE.name,
    val salaryText: String = "",
    val applyUrl: String = "",
    val source: String = "",
    val requiredCert: String = "",
    val matchScore: Long = 0L,
    val status: String = ApplicationStatus.SAVED.name,
    val coverLetter: String = "",
    val tailoredPitch: String = "",
    val notes: String = "",
    val appliedDateLabel: String = "",
    val category: String = OpportunityCategory.TEACHING.name,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class MatchedJob(
    val id: String = "",
    val userId: String = "local_user",
    val externalKey: String = "",
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val workMode: String = WorkMode.REMOTE.name,
    val salaryText: String = "",
    val description: String = "",
    val applyUrl: String = "",
    val source: String = "",
    val requiredCert: String = "",
    val matchScore: Long = 0L,
    val matchReasons: List<String> = emptyList(),
    val seen: Boolean = false,
    val applied: Boolean = false,
    val aiReviewed: Boolean = false,
    val aiVerdict: String = "",
    val aiReviewSummary: String = "",
    val aiPriorityRank: Long = 0L,
    val publishedLabel: String = "",
    val category: String = OpportunityCategory.TEACHING.name,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class AiApplicationPacket(
    val coverLetter: String,
    val tailoredPitch: String,
    val fitSummary: String,
    val readinessScore: Int,
    val matchedStrengths: List<String>,
    val missingGaps: List<String>
)

data class JobQuickReview(
    val externalKey: String,
    val verdict: AiVerdict,
    val priorityRank: Int,
    val summary: String,
    val refinedMatchScore: Int? = null
)

data class ExtractedCertItem(
    val title: String,
    val issuer: String,
    val category: CertCategory
)

data class CvAnalysisResult(
    val fullName: String,
    val headline: String,
    val currentLocation: String,
    val summaryText: String,
    val yearsExperience: Long,
    val hasDegree: Boolean,
    val teflLevel: TeflLevel,
    val skills: List<String>,
    val certifications: List<ExtractedCertItem>,
    val preferredRegions: List<String>,
    val searchKeywords: List<String>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

```

---

## `app/src/main/java/com/example/data/OpportunityDirectory.kt`

```kotlin
package com.example.data

data class DirectoryLink(
    val id: String,
    val title: String,
    val organization: String,
    val region: String,
    val category: OpportunityCategory,
    val url: String,
    val notes: String = "",
    val isPriorityCountry: Boolean = false
)

data class TeflSiteAccount(
    val id: String,
    val name: String,
    val url: String,
    val modeLabel: String,
    val authHint: String,
    val region: String,
    val notes: String,
    val isFeatured: Boolean = false
)

/**
 * Curated directory of 120+ official, evergreen HTTPS links covering:
 * - MS / Master's Scholarships abroad worldwide
 * - Teaching, TEFL, ESL & Higher Education job boards + LinkedIn searches
 * - Call Center / Customer Support / BPO job boards + LinkedIn searches
 * - Human Resources (HR) & Recruitment job boards + LinkedIn searches
 */
object OpportunityDirectory {

    val allLinks: List<DirectoryLink> by lazy {
        scholarships + teachingBoards + callCenterBoards + hrBoards
    }

    val totalCount: Int get() = allLinks.size

    val teflGoogleReadySites: List<TeflSiteAccount> = listOf(
        TeflSiteAccount("site_teacher_record", "Teacher Record", "https://www.teacherrecord.com/", "Online & In-Person", "Google / Email Sign-In", "China / Asia / Global", "Free 120h TEFL cert, verified teacher profile, and online + abroad ESL jobs.", isFeatured = true),
        TeflSiteAccount("site_teach_away", "Teach Away", "https://www.teachaway.com/teach-abroad", "Online & In-Person", "Email / Portal Login", "UAE / China / Korea / Global", "Vetted international schools, Gulf placements & structured online roles."),
        TeflSiteAccount("site_tefl_com", "TEFL.com", "https://www.tefl.com/job-seeker/", "Online & In-Person", "Email / Portal Login", "UK / Asia / Global", "Long-running TEFL/TESOL job board operating since 1997."),
        TeflSiteAccount("site_esl_cafe", "Dave's ESL Cafe", "https://www.eslcafe.com/jobs/international", "In-Person & Online", "Direct Employer Apply", "China / Korea / Global", "Iconic international ESL board with direct school & hagwon listings."),
        TeflSiteAccount("site_preply", "Preply", "https://preply.com/en/teach", "Online", "Google Sign-In", "Global Remote", "Set your own hourly rate teaching English online; supports Google login."),
        TeflSiteAccount("site_italki", "Italki", "https://www.italki.com/en/teach", "Online", "Google Sign-In", "Global Remote", "Flexible freelance English teaching marketplace; supports Google login."),
        TeflSiteAccount("site_cambly", "Cambly", "https://www.cambly.com/en/tutors", "Online", "Google / Email Sign-In", "Global Remote", "Conversational English tutoring with open flexible schedules."),
        TeflSiteAccount("site_nativecamp", "NativeCamp", "https://nativecamp.net/", "Online", "Email / Portal Login", "Japan / Global Remote", "24/7 flexible online English lesson platform accepting global tutors."),
        TeflSiteAccount("site_engoo", "Engoo", "https://engoo.com/teachers", "Online", "Email / Portal Login", "Asia / Global Remote", "Structured 25-minute online ESL lessons with ready-made materials."),
        TeflSiteAccount("site_novakid", "Novakid", "https://www.novakidschool.com/", "Online", "Portal Application", "Europe / Global Remote", "Interactive online English classes for young learners."),
        TeflSiteAccount("site_serious_teachers", "SeriousTeachers", "https://www.seriousteachers.com/", "Online & In-Person", "Email / Portal Login", "Asia / Middle East / Global", "Direct ESL school vacancies for certified teachers worldwide."),
        TeflSiteAccount("site_eslbase", "ESLbase", "https://www.eslbase.com/jobs/", "In-Person & Online", "Direct Employer Apply", "Asia / Europe / Gulf", "Curated TEFL job board with school reviews and salary info."),
        TeflSiteAccount("site_tefl_org", "TEFL.org Jobs Centre", "https://www.tefl.org/", "Online & In-Person", "Email / Portal Login", "UK / Asia / Remote", "Accredited TEFL provider with global online & abroad job listings."),
        TeflSiteAccount("site_tes", "TES Jobs", "https://www.tes.com/jobs/", "In-Person & Online", "Email / Portal Login", "UK / UAE / Global", "British curriculum, IGCSE, and international school teaching jobs."),
        TeflSiteAccount("site_british_council", "British Council Careers", "https://careers.britishcouncil.org/", "In-Person & Online", "Portal Login", "Pakistan / UK / Global", "Official teaching & academic center roles across 100+ countries."),
        TeflSiteAccount("site_epik", "EPIK Korea", "https://www.epik.go.kr/", "In-Person", "Direct Portal Apply", "South Korea", "Official South Korea public school English teaching program."),
        TeflSiteAccount("site_echinacities", "eChinaCities Jobs", "https://jobs.echinacities.com/", "In-Person", "Email / Portal Login", "China", "English teaching & international school roles across China."),
        TeflSiteAccount("site_gooverseas", "GoOverseas Teach Abroad", "https://www.gooverseas.com/teach-abroad", "In-Person & Online", "Email / Google Sign-In", "Global", "Reviewed TEFL programs and verified school employers worldwide.")
    )

    private val scholarships: List<DirectoryLink> = listOf(
        // --- Global & Pakistan ---
        DirectoryLink("sch_01", "Fulbright Master's Program (USEFP Pakistan)", "USEFP / U.S. Dept. of State", "USA", OpportunityCategory.SCHOLARSHIP, "https://www.usefp.org/scholarships/fulbright-degree.cfm", "Fully funded MS/PhD for Pakistani citizens."),
        DirectoryLink("sch_02", "Fulbright Foreign Student Program", "U.S. Dept. of State", "USA", OpportunityCategory.SCHOLARSHIP, "https://foreign.fulbrightonline.org/", "Global fully funded graduate exchange."),
        DirectoryLink("sch_03", "HEC Overseas & Foreign Scholarships", "Higher Education Commission", "Pakistan / Global", OpportunityCategory.SCHOLARSHIP, "https://scholarship.hec.gov.pk/", "Official Pakistan HEC MS/PhD scholarship portal.", isPriorityCountry = true),
        DirectoryLink("sch_04", "HEC Scholarships Overview", "Higher Education Commission", "Pakistan / Global", OpportunityCategory.SCHOLARSHIP, "https://www.hec.gov.pk/english/scholarshipsgrants/Pages/default.aspx", "Current HEC national & international calls.", isPriorityCountry = true),
        DirectoryLink("sch_05", "Aga Khan Foundation ISP", "Aga Khan Foundation", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.akdn.org/our-agencies/aga-khan-foundation/international-scholarship-programme", "Need-based Master's funding worldwide."),
        DirectoryLink("sch_06", "Joint Japan / World Bank Graduate Scholarship", "World Bank", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.worldbank.org/en/programs/scholarships", "Fully funded MS for development fields."),
        DirectoryLink("sch_07", "ADB-Japan Scholarship Program", "Asian Development Bank", "Asia / Pacific", OpportunityCategory.SCHOLARSHIP, "https://www.adb.org/work-with-us/careers/japan-scholarship-program", "Master's across 29 partner universities."),
        DirectoryLink("sch_08", "Rotary Peace Fellowships", "Rotary International", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.rotary.org/en/our-programs/peace-fellowships", "Fully funded Master's in peace & development."),
        DirectoryLink("sch_09", "OPEC Fund Scholarship Award", "OFID", "Global", OpportunityCategory.SCHOLARSHIP, "https://opecfund.org/what-we-offer/special-initiatives/scholarship-award", "Master's funding at any accredited university."),
        DirectoryLink("sch_10", "AAUW International Fellowships", "AAUW", "USA", OpportunityCategory.SCHOLARSHIP, "https://www.aauw.org/resources/programs/fellowships-grants/current-opportunities/international/", "Master's fellowships for women worldwide."),
        DirectoryLink("sch_11", "Islamic Development Bank Scholarships", "IsDB", "Global", OpportunityCategory.SCHOLARSHIP, "https://www.isdb.org/scholarships", "Fully funded MS in member countries."),

        // --- United Kingdom ---
        DirectoryLink("sch_12", "Chevening Scholarships", "UK FCDO", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.chevening.org/scholarships/", "Fully funded 1-year Master's in the UK.", isPriorityCountry = true),
        DirectoryLink("sch_13", "Commonwealth Master's Scholarships", "CSC UK", "UK", OpportunityCategory.SCHOLARSHIP, "https://cscuk.fcdo.gov.uk/scholarships/commonwealth-masters-scholarships/", "Full tuition, airfare & living stipend in UK.", isPriorityCountry = true),
        DirectoryLink("sch_14", "Gates Cambridge Scholarship", "University of Cambridge", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.gatescambridge.org/", "Full cost of postgraduate study at Cambridge.", isPriorityCountry = true),
        DirectoryLink("sch_15", "Clarendon Fund Scholarships", "University of Oxford", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.ox.ac.uk/clarendon", "Merit-based full MS funding at Oxford.", isPriorityCountry = true),
        DirectoryLink("sch_16", "Rhodes Scholarships", "Rhodes Trust", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.rhodeshouse.ox.ac.uk/scholarships/the-rhodes-scholarship/", "Full Oxford Master's including Pakistan constituency.", isPriorityCountry = true),
        DirectoryLink("sch_17", "GREAT Scholarships", "British Council", "UK", OpportunityCategory.SCHOLARSHIP, "https://study-uk.britishcouncil.org/scholarships-funding/great-scholarships", "£10,000+ tuition awards for UK Master's.", isPriorityCountry = true),
        DirectoryLink("sch_18", "Edinburgh Global Scholarships", "University of Edinburgh", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.ed.ac.uk/student-funding/postgraduate/international", "Postgraduate international scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_19", "Manchester Global Futures Scholarship", "University of Manchester", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.manchester.ac.uk/study/masters/fees-and-funding/international-funding/", "Merit awards for international MS students.", isPriorityCountry = true),
        DirectoryLink("sch_20", "Imperial College Scholarships", "Imperial College London", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.imperial.ac.uk/study/fees-and-funding/scholarships/", "Postgraduate scholarships search portal.", isPriorityCountry = true),
        DirectoryLink("sch_21", "UCL Graduate Scholarships", "University College London", "UK", OpportunityCategory.SCHOLARSHIP, "https://www.ucl.ac.uk/scholarships/", "Master's funding directory at UCL.", isPriorityCountry = true),

        // --- China ---
        DirectoryLink("sch_22", "Chinese Government Scholarship (CSC)", "CampusChina / CSC", "China", OpportunityCategory.SCHOLARSHIP, "https://www.campuschina.org/", "Official portal for fully funded MS in China.", isPriorityCountry = true),
        DirectoryLink("sch_23", "CSC Scholarship Information Portal", "China Scholarship Council", "China", OpportunityCategory.SCHOLARSHIP, "https://www.csc.edu.cn/", "Official CSC announcements & programs.", isPriorityCountry = true),
        DirectoryLink("sch_24", "Schwarzman Scholars", "Tsinghua University", "China", OpportunityCategory.SCHOLARSHIP, "https://www.schwarzmanscholars.org/", "Fully funded 1-year Master's in Beijing.", isPriorityCountry = true),
        DirectoryLink("sch_25", "Yenching Academy Fellowship", "Peking University", "China", OpportunityCategory.SCHOLARSHIP, "https://yenchingacademy.pku.edu.cn/", "Full Master's in China Studies at PKU.", isPriorityCountry = true),
        DirectoryLink("sch_26", "Tsinghua University Scholarships", "Tsinghua University", "China", OpportunityCategory.SCHOLARSHIP, "https://gradadmission.tsinghua.edu.cn/f/zsxx/index", "Graduate admission & scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_27", "Peking University International Funding", "Peking University", "China", OpportunityCategory.SCHOLARSHIP, "https://www.isd.pku.edu.cn/", "PKU international Master's scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_28", "ANSO Scholarship for Young Talents", "ANSO / CAS / USTC", "China", OpportunityCategory.SCHOLARSHIP, "http://www.anso.org.cn/programmes/talent/scholarship/", "Fully funded MS & PhD in China.", isPriorityCountry = true),
        DirectoryLink("sch_29", "Fudan University Graduate Scholarships", "Fudan University", "China", OpportunityCategory.SCHOLARSHIP, "https://iso.fudan.edu.cn/isoenglish/", "Shanghai international graduate funding.", isPriorityCountry = true),
        DirectoryLink("sch_30", "SJTU International Graduate Scholarships", "Shanghai Jiao Tong Univ.", "China", OpportunityCategory.SCHOLARSHIP, "https://isc.sjtu.edu.cn/", "CSC & university Master's funding.", isPriorityCountry = true),

        // --- South Korea ---
        DirectoryLink("sch_31", "Global Korea Scholarship (GKS / KGSP)", "NIIED Korea", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://www.studyinkorea.go.kr/", "Fully funded MS in South Korea incl. Korean language year.", isPriorityCountry = true),
        DirectoryLink("sch_32", "KAIST International Graduate Scholarship", "KAIST", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://admission.kaist.ac.kr/intl-graduate/", "Full tuition + monthly stipend for MS.", isPriorityCountry = true),
        DirectoryLink("sch_33", "Seoul National University (SNU) Scholarships", "SNU", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://en.snu.ac.kr/admission/graduate/scholarships", "Global Scholarship & tuition waivers.", isPriorityCountry = true),
        DirectoryLink("sch_34", "POSTECH Graduate Scholarships", "POSTECH", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://adm-g.postech.ac.kr/eng/", "Fully funded science/eng MS in Korea.", isPriorityCountry = true),
        DirectoryLink("sch_35", "Korea University Graduate Funding", "Korea University", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://graduate2.korea.ac.kr/", "International graduate scholarships.", isPriorityCountry = true),
        DirectoryLink("sch_36", "Yonsei University Graduate Scholarships", "Yonsei University", "South Korea", OpportunityCategory.SCHOLARSHIP, "https://graduate.yonsei.ac.kr/graduate_en/", "Full & partial Master's awards in Seoul.", isPriorityCountry = true),

        // --- UAE & Gulf ---
        DirectoryLink("sch_37", "Khalifa University Graduate Scholarships", "Khalifa University", "UAE", OpportunityCategory.SCHOLARSHIP, "https://www.ku.ac.ae/scholarships-graduate", "Full tuition, housing & stipend in Abu Dhabi.", isPriorityCountry = true),
        DirectoryLink("sch_38", "MBZUAI Full Graduate Scholarship", "MBZUAI", "UAE", OpportunityCategory.SCHOLARSHIP, "https://mbzuai.ac.ae/study/admissions/", "Full MS funding in Abu Dhabi (AI/CS).", isPriorityCountry = true),
        DirectoryLink("sch_39", "UAE University Graduate Funding", "UAEU", "UAE", OpportunityCategory.SCHOLARSHIP, "https://www.uaeu.ac.ae/en/cgs/", "Master's fellowships & research stipends.", isPriorityCountry = true),
        DirectoryLink("sch_40", "American University of Sharjah Funding", "AUS", "UAE", OpportunityCategory.SCHOLARSHIP, "https://www.aus.edu/admissions/masters-degrees/graduate-assistantships-and-scholarships", "Graduate assistantships & tuition waivers.", isPriorityCountry = true),
        DirectoryLink("sch_41", "KAUST Fellowship", "KAUST", "Saudi Arabia", OpportunityCategory.SCHOLARSHIP, "https://admissions.kaust.edu.sa/", "Fully funded MS with housing & relocation."),
        DirectoryLink("sch_42", "KFUPM Graduate Scholarships", "KFUPM", "Saudi Arabia", OpportunityCategory.SCHOLARSHIP, "https://cgis.kfupm.edu.sa/", "Full MS tuition + stipend + housing."),
        DirectoryLink("sch_43", "HBKU Graduate Scholarships", "Hamad Bin Khalifa Univ.", "Qatar", OpportunityCategory.SCHOLARSHIP, "https://www.hbku.edu.qa/en/admissions", "Full funding across Master's colleges."),
        DirectoryLink("sch_44", "Qatar University Graduate Funding", "Qatar University", "Qatar", OpportunityCategory.SCHOLARSHIP, "https://www.qu.edu.qa/students/admission/scholarships", "Competitive graduate assistantships."),
        DirectoryLink("sch_45", "Study in Saudi Scholarship Portal", "Saudi MOE", "Saudi Arabia", OpportunityCategory.SCHOLARSHIP, "https://studyinsaudi.moe.gov.sa/", "Unified portal for Saudi university MS funding."),

        // --- Europe ---
        DirectoryLink("sch_46", "Erasmus Mundus Joint Masters Catalogue", "European Union EACEA", "Europe", OpportunityCategory.SCHOLARSHIP, "https://www.eacea.ec.europa.eu/scholarships/erasmus-mundus-catalogue_en", "Fully funded MS across 2–3 European countries."),
        DirectoryLink("sch_47", "DAAD Scholarships Database", "DAAD Germany", "Germany", OpportunityCategory.SCHOLARSHIP, "https://www2.daad.de/deutschland/stipendium/datenbank/en/21148-scholarship-database/", "Official searchable German MS scholarships."),
        DirectoryLink("sch_48", "Stipendium Hungaricum", "Tempus Public Foundation", "Hungary", OpportunityCategory.SCHOLARSHIP, "https://stipendiumhungaricum.hu/", "Fully funded MS (open to Pakistan via HEC)."),
        DirectoryLink("sch_49", "Stipendium Hungaricum Application Portal", "Tempus Public Foundation", "Hungary", OpportunityCategory.SCHOLARSHIP, "https://apply.stipendiumhungaricum.hu/", "Direct online application system."),
        DirectoryLink("sch_50", "Türkiye Bursları Scholarships", "YTB Turkey", "Turkey", OpportunityCategory.SCHOLARSHIP, "https://www.turkiyeburslari.gov.tr/", "Fully funded MS + Turkish language course."),
        DirectoryLink("sch_51", "Türkiye Bursları Application System", "YTB Turkey", "Turkey", OpportunityCategory.SCHOLARSHIP, "https://tbbs.turkiyeburslari.gov.tr/", "Direct online application portal."),
        DirectoryLink("sch_52", "Eiffel Excellence Scholarship", "Campus France", "France", OpportunityCategory.SCHOLARSHIP, "https://www.campusfrance.org/en/eiffel-scholarship-program-of-excellence", "Monthly allowance & perks for Master's in France."),
        DirectoryLink("sch_53", "Swiss Government Excellence Scholarships", "SERI / FCS", "Switzerland", OpportunityCategory.SCHOLARSHIP, "https://www.sbfi.admin.ch/sbfi/en/home/education/scholarships-and-grants/swiss-government-excellence-scholarships.html", "Research/Master's funding in Switzerland."),
        DirectoryLink("sch_54", "ETH Zurich Excellence Scholarship (ESOP)", "ETH Zurich", "Switzerland", OpportunityCategory.SCHOLARSHIP, "https://ethz.ch/students/en/studies/financial/scholarships/excellencescholarship.html", "Full tuition + living expenses for MS."),
        DirectoryLink("sch_55", "EPFL Master's Excellence Fellowships", "EPFL", "Switzerland", OpportunityCategory.SCHOLARSHIP, "https://www.epfl.ch/education/master/scholarships/", "Merit fellowships for MS students."),
        DirectoryLink("sch_56", "NL Scholarship (formerly Holland)", "Nuffic / Study in NL", "Netherlands", OpportunityCategory.SCHOLARSHIP, "https://www.studyinnl.org/finances/nl-scholarship", "€5,000+ award for non-EEA Master's students."),
        DirectoryLink("sch_57", "Swedish Institute Scholarships (SISGP)", "Swedish Institute", "Sweden", OpportunityCategory.SCHOLARSHIP, "https://si.se/en/apply/scholarships/swedish-institute-scholarships-for-global-professionals/", "Full tuition + SEK living stipend in Sweden."),
        DirectoryLink("sch_58", "VLIR-UOS Master's Scholarships", "VLIR-UOS", "Belgium", OpportunityCategory.SCHOLARSHIP, "https://www.vliruos.be/en/scholarships/6", "Fully funded English-taught MS in Flanders."),
        DirectoryLink("sch_59", "GOI-IES Scholarship", "Higher Education Authority", "Ireland", OpportunityCategory.SCHOLARSHIP, "https://hea.ie/policy/internationalisation/goi-ies/", "Full tuition fee waiver + €10,000 stipend."),
        DirectoryLink("sch_60", "Italian Government MAECI Grants", "Study in Italy", "Italy", OpportunityCategory.SCHOLARSHIP, "https://studyinitaly.esteri.it/", "Official MAECI Master's scholarships in Italy."),
        DirectoryLink("sch_61", "Study in Finland Scholarships", "Studyinfo.fi", "Finland", OpportunityCategory.SCHOLARSHIP, "https://www.studyinfinland.fi/scholarships", "Finnish university MS tuition waivers."),
        DirectoryLink("sch_62", "KU Leuven Master Mind Scholarship", "KU Leuven", "Belgium", OpportunityCategory.SCHOLARSHIP, "https://www.kuleuven.be/scholarships/", "Scholarship database for international MS."),
        DirectoryLink("sch_63", "Austrian Ernst Mach Grant", "OeAD Austria", "Austria", OpportunityCategory.SCHOLARSHIP, "https://grants.at/en/", "Searchable Austrian scholarship database."),
        DirectoryLink("sch_64", "Poland Banach NAWA Scholarship", "NAWA Poland", "Poland", OpportunityCategory.SCHOLARSHIP, "https://nawa.gov.pl/en/students/foreign-students", "Full MS tuition + monthly stipend in Poland."),
        DirectoryLink("sch_65", "Czech Government Scholarships", "MŠMT Czechia", "Czech Republic", OpportunityCategory.SCHOLARSHIP, "https://msmt.gov.cz/eu-and-international-affairs/government-scholarships-developing-countries", "Fully funded MS for developing countries."),

        // --- Japan, Australia, NZ, Canada & Asia ---
        DirectoryLink("sch_66", "MEXT Japanese Government Scholarship", "Study in Japan", "Japan", OpportunityCategory.SCHOLARSHIP, "https://www.studyinjapan.go.jp/en/planning/scholarship/", "Full tuition, airfare & monthly stipend."),
        DirectoryLink("sch_67", "Australia Awards Scholarships", "Australian DFAT", "Australia", OpportunityCategory.SCHOLARSHIP, "https://www.dfat.gov.au/people-to-people/australia-awards", "Fully funded MS in Australia."),
        DirectoryLink("sch_68", "Australia Awards Global Portal", "Australia Awards", "Australia", OpportunityCategory.SCHOLARSHIP, "https://australiaawards.com.au/", "Country-specific eligibility & opening dates."),
        DirectoryLink("sch_69", "Manaaki New Zealand Scholarships", "NZ MFAT", "New Zealand", OpportunityCategory.SCHOLARSHIP, "https://www.nzscholarships.govt.nz/", "Fully funded Master's in New Zealand."),
        DirectoryLink("sch_70", "SINGA Graduate Award", "A*STAR Singapore", "Singapore", OpportunityCategory.SCHOLARSHIP, "https://www.a-star.edu.sg/Scholarships/for-graduate-studies/singapore-international-graduate-award-singa", "Full research funding in Singapore."),
        DirectoryLink("sch_71", "TaiwanICDF International Scholarships", "TaiwanICDF", "Taiwan", OpportunityCategory.SCHOLARSHIP, "https://www.icdf.org.tw/wSite/np?ctNode=31561&mp=2", "Fully funded English-taught MS in Taiwan."),
        DirectoryLink("sch_72", "Hong Kong University Graduate Funding", "HKU", "Hong Kong", OpportunityCategory.SCHOLARSHIP, "https://gradsch.hku.hk/", "HKU postgraduate scholarships & fellowships."),
        DirectoryLink("sch_73", "University of Toronto International Awards", "U of T", "Canada", OpportunityCategory.SCHOLARSHIP, "https://www.sgs.utoronto.ca/awards-funding/", "Graduate scholarships & fellowships."),
        DirectoryLink("sch_74", "UBC Graduate Funding & Awards", "UBC", "Canada", OpportunityCategory.SCHOLARSHIP, "https://www.grad.ubc.ca/scholarships-awards-funding", "Searchable Master's scholarships in Canada."),
        DirectoryLink("sch_75", "Malaysia International Scholarship (MIS)", "MOHE Malaysia", "Malaysia", OpportunityCategory.SCHOLARSHIP, "https://biasiswa.mohe.gov.my/INTER/", "Official Malaysian government MS award.")
    )

    private val teachingBoards: List<DirectoryLink> = listOf(
        DirectoryLink("tch_01", "LinkedIn: English / TEFL Jobs (China)", "LinkedIn Jobs", "China", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20TEFL&location=China", "Open live LinkedIn English teaching jobs in China.", isPriorityCountry = true),
        DirectoryLink("tch_02", "LinkedIn: English / TEFL Jobs (UAE)", "LinkedIn Jobs", "UAE", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher&location=United%20Arab%20Emirates", "Open live LinkedIn English teaching jobs in UAE.", isPriorityCountry = true),
        DirectoryLink("tch_03", "LinkedIn: English / TEFL Jobs (South Korea)", "LinkedIn Jobs", "South Korea", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20ESL&location=South%20Korea", "Open live LinkedIn English teaching jobs in Korea.", isPriorityCountry = true),
        DirectoryLink("tch_04", "LinkedIn: English / IGCSE Jobs (Pakistan)", "LinkedIn Jobs", "Pakistan", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20IGCSE&location=Pakistan", "Open live LinkedIn English teacher roles in Pakistan.", isPriorityCountry = true),
        DirectoryLink("tch_05", "LinkedIn: English / ESOL Jobs (UK)", "LinkedIn Jobs", "UK", OpportunityCategory.TEACHING, "https://www.linkedin.com/jobs/search/?keywords=English%20Teacher%20ESOL&location=United%20Kingdom", "Open live LinkedIn English & ESOL jobs in the UK.", isPriorityCountry = true),
        DirectoryLink("tch_06", "Dave's ESL Cafe — International Jobs", "ESL Cafe", "Global", OpportunityCategory.TEACHING, "https://www.eslcafe.com/jobs/international", "Long-running TEFL/ESL board (China, Korea, Gulf)."),
        DirectoryLink("tch_07", "Dave's ESL Cafe — Korea Job Board", "ESL Cafe", "South Korea", OpportunityCategory.TEACHING, "https://www.eslcafe.com/jobs/korea", "Direct hagwon & university ESL roles in Korea.", isPriorityCountry = true),
        DirectoryLink("tch_08", "Dave's ESL Cafe — China Job Board", "ESL Cafe", "China", OpportunityCategory.TEACHING, "https://www.eslcafe.com/jobs/china", "Direct school & university English jobs in China.", isPriorityCountry = true),
        DirectoryLink("tch_09", "TEFL.com Job Search", "TEFL.com", "Global", OpportunityCategory.TEACHING, "https://www.tefl.com/job-seeker/", "Verified international TEFL/CELTA postings."),
        DirectoryLink("tch_10", "Teach Away Global Jobs", "Teach Away", "UAE / Asia / Global", OpportunityCategory.TEACHING, "https://www.teachaway.com/teach-abroad", "Licensed, ESL & Gulf international school jobs.", isPriorityCountry = true),
        DirectoryLink("tch_11", "SeriousTeachers ESL Board", "SeriousTeachers", "Global", OpportunityCategory.TEACHING, "https://www.seriousteachers.com/", "Direct ESL school listings worldwide."),
        DirectoryLink("tch_12", "ESLbase Job Board", "ESLbase", "Global", OpportunityCategory.TEACHING, "https://www.eslbase.com/jobs/", "Curated TEFL jobs across Asia, Europe & Gulf."),
        DirectoryLink("tch_13", "EPIK (English Program in Korea)", "NIIED Korea", "South Korea", OpportunityCategory.TEACHING, "https://www.epik.go.kr/", "Official South Korea public school English program.", isPriorityCountry = true),
        DirectoryLink("tch_14", "Korvia Consulting (Korea)", "Korvia", "South Korea", OpportunityCategory.TEACHING, "https://www.korvia.com/", "Public & private English teaching placements.", isPriorityCountry = true),
        DirectoryLink("tch_15", "Reach To Teach Recruiting", "Reach To Teach", "China / Asia", OpportunityCategory.TEACHING, "https://www.reachtoteachrecruiting.com/", "ESL placements in China, Korea, Taiwan & more.", isPriorityCountry = true),
        DirectoryLink("tch_16", "eChinaCities Teaching Jobs", "eChinaCities", "China", OpportunityCategory.TEACHING, "https://jobs.echinacities.com/", "English teaching & international school roles in China.", isPriorityCountry = true),
        DirectoryLink("tch_17", "TES International Teaching Jobs", "TES", "UK / UAE / Global", OpportunityCategory.TEACHING, "https://www.tes.com/jobs/", "IGCSE, A-Level & British curriculum school jobs.", isPriorityCountry = true),
        DirectoryLink("tch_18", "Times Higher Education UniJobs", "THE", "UK / Global", OpportunityCategory.TEACHING, "https://www.timeshighereducation.com/unijobs/", "University & Higher Education faculty jobs.", isPriorityCountry = true),
        DirectoryLink("tch_19", "Jobs.ac.uk (UK Higher Ed)", "Jobs.ac.uk", "UK", OpportunityCategory.TEACHING, "https://www.jobs.ac.uk/", "UK university lecturing, EAP & research roles.", isPriorityCountry = true),
        DirectoryLink("tch_20", "HigherEdJobs Global", "HigherEdJobs", "Global", OpportunityCategory.TEACHING, "https://www.higheredjobs.com/", "University faculty, English & student affairs."),
        DirectoryLink("tch_21", "British Council Careers", "British Council", "Global / Pakistan / UK", OpportunityCategory.TEACHING, "https://careers.britishcouncil.org/", "Official British Council teaching & center roles.", isPriorityCountry = true),
        DirectoryLink("tch_22", "GoAbroad Teach English Directory", "GoAbroad", "Global", OpportunityCategory.TEACHING, "https://www.goabroad.com/teach-abroad", "Verified programs & schools hiring abroad."),
        DirectoryLink("tch_23", "GoOverseas Teach Abroad", "GoOverseas", "Global", OpportunityCategory.TEACHING, "https://www.gooverseas.com/teach-abroad", "Reviewed TEFL programs & school employers."),
        DirectoryLink("tch_24", "Teacher Record — TEFL Jobs & Cert", "Teacher Record", "China / Asia / Global", OpportunityCategory.TEACHING, "https://www.teacherrecord.com/", "Free 120h TEFL, verified profile & online/in-person ESL jobs.", isPriorityCountry = true),
        DirectoryLink("tch_25", "Preply Online English Tutoring", "Preply", "Remote", OpportunityCategory.TEACHING, "https://preply.com/en/teach", "Teach English online at your own rate (Google Sign-In supported)."),
        DirectoryLink("tch_26", "Italki Online Teaching", "Italki", "Remote", OpportunityCategory.TEACHING, "https://www.italki.com/en/teach", "Freelance online English marketplace (Google Sign-In supported)."),
        DirectoryLink("tch_27", "Cambly Online Tutoring", "Cambly", "Remote", OpportunityCategory.TEACHING, "https://www.cambly.com/en/tutors", "Flexible conversational English tutoring online."),
        DirectoryLink("tch_28", "NativeCamp Online ESL", "NativeCamp", "Remote", OpportunityCategory.TEACHING, "https://nativecamp.net/", "24/7 flexible online English tutoring platform."),
        DirectoryLink("tch_29", "Engoo Online English Tutors", "Engoo", "Remote", OpportunityCategory.TEACHING, "https://engoo.com/teachers", "25-minute online ESL lessons with provided curriculum."),
        DirectoryLink("tch_30", "Novakid Online English", "Novakid", "Remote", OpportunityCategory.TEACHING, "https://www.novakidschool.com/", "Online English teaching for young learners."),
        DirectoryLink("tch_31", "TEFL.org Jobs Centre", "TEFL.org", "UK / Global / Remote", OpportunityCategory.TEACHING, "https://www.tefl.org/", "Online & in-person TEFL positions from accredited job board.", isPriorityCountry = true)
    )

    private val callCenterBoards: List<DirectoryLink> = listOf(
        DirectoryLink("cc_01", "LinkedIn: Call Center / CSR (Pakistan)", "LinkedIn Jobs", "Pakistan", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=Call%20Center%20Customer%20Support&location=Pakistan", "Live English CSR & BPO jobs in Pakistan.", isPriorityCountry = true),
        DirectoryLink("cc_02", "LinkedIn: Call Center / Support (UAE)", "LinkedIn Jobs", "UAE", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=Call%20Center%20Customer%20Service&location=United%20Arab%20Emirates", "Live call center & client service jobs in Dubai/UAE.", isPriorityCountry = true),
        DirectoryLink("cc_03", "LinkedIn: Customer Support (UK)", "LinkedIn Jobs", "UK", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=Customer%20Support%20Call%20Center&location=United%20Kingdom", "Live customer support jobs across the UK.", isPriorityCountry = true),
        DirectoryLink("cc_04", "LinkedIn: Remote English Support", "LinkedIn Jobs", "Remote", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=English%20Customer%20Support&f_WT=2", "Worldwide remote English support jobs."),
        DirectoryLink("cc_05", "LinkedIn: English Support (China)", "LinkedIn Jobs", "China", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=English%20Customer%20Support&location=China", "Multilingual & English support roles in China.", isPriorityCountry = true),
        DirectoryLink("cc_06", "LinkedIn: English Support (South Korea)", "LinkedIn Jobs", "South Korea", OpportunityCategory.CALL_CENTER, "https://www.linkedin.com/jobs/search/?keywords=English%20Customer%20Support&location=South%20Korea", "English customer service roles in Korea.", isPriorityCountry = true),
        DirectoryLink("cc_07", "Rozee.pk Call Center & BPO Jobs", "Rozee.pk", "Pakistan", OpportunityCategory.CALL_CENTER, "https://www.rozee.pk/job/jsearch/q/call%20center", "Leading Pakistani job portal for BPO & CSR.", isPriorityCountry = true),
        DirectoryLink("cc_08", "Bayt.com Customer Service Jobs (UAE)", "Bayt", "UAE / Gulf", OpportunityCategory.CALL_CENTER, "https://www.bayt.com/en/uae/jobs/customer-service-jobs/", "Call center & support listings in UAE.", isPriorityCountry = true),
        DirectoryLink("cc_09", "GulfTalent Customer Service (UAE)", "GulfTalent", "UAE / Gulf", OpportunityCategory.CALL_CENTER, "https://www.gulftalent.com/uae/jobs/customer-service", "Client service jobs in Dubai & Abu Dhabi.", isPriorityCountry = true),
        DirectoryLink("cc_10", "Naukrigulf Call Center Jobs", "Naukrigulf", "UAE / Gulf", OpportunityCategory.CALL_CENTER, "https://www.naukrigulf.com/call-center-jobs-in-uae", "Dedicated Gulf BPO & call center board.", isPriorityCountry = true),
        DirectoryLink("cc_11", "Reed.co.uk Customer Service Jobs", "Reed", "UK", OpportunityCategory.CALL_CENTER, "https://www.reed.co.uk/jobs/customer-service-jobs", "Verified UK call center & contact center jobs.", isPriorityCountry = true),
        DirectoryLink("cc_12", "Totaljobs Call Center (UK)", "Totaljobs", "UK", OpportunityCategory.CALL_CENTER, "https://www.totaljobs.com/jobs/call-centre", "UK customer care & inbound agent jobs.", isPriorityCountry = true),
        DirectoryLink("cc_13", "Remotive Remote Customer Support", "Remotive", "Remote", OpportunityCategory.CALL_CENTER, "https://remotive.com/remote-jobs/customer-support", "Curated remote English support roles."),
        DirectoryLink("cc_14", "We Work Remotely Support", "We Work Remotely", "Remote", OpportunityCategory.CALL_CENTER, "https://weworkremotely.com/categories/remote-customer-support-jobs", "Top remote customer support job board."),
        DirectoryLink("cc_15", "Indeed Customer Support Search", "Indeed", "Global", OpportunityCategory.CALL_CENTER, "https://www.indeed.com/q-remote-english-customer-support-jobs.html", "Broad remote English support listings.")
    )

    private val hrBoards: List<DirectoryLink> = listOf(
        DirectoryLink("hr_01", "LinkedIn: HR & Recruiter Jobs (Pakistan)", "LinkedIn Jobs", "Pakistan", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20Recruiter&location=Pakistan", "Live HR, recruitment & coordinator roles in Pakistan.", isPriorityCountry = true),
        DirectoryLink("hr_02", "LinkedIn: HR & Talent Jobs (UAE)", "LinkedIn Jobs", "UAE", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources&location=United%20Arab%20Emirates", "Live HR & people ops jobs in Dubai/Abu Dhabi.", isPriorityCountry = true),
        DirectoryLink("hr_03", "LinkedIn: HR Jobs (UK)", "LinkedIn Jobs", "UK", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources&location=United%20Kingdom", "Live HR advisor, generalist & L&D jobs in UK.", isPriorityCountry = true),
        DirectoryLink("hr_04", "LinkedIn: HR Jobs (China)", "LinkedIn Jobs", "China", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20English&location=China", "English-speaking HR & talent roles in China.", isPriorityCountry = true),
        DirectoryLink("hr_05", "LinkedIn: HR Jobs (South Korea)", "LinkedIn Jobs", "South Korea", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20English&location=South%20Korea", "English-speaking HR & recruiter roles in Korea.", isPriorityCountry = true),
        DirectoryLink("hr_06", "LinkedIn: Remote HR & People Ops", "LinkedIn Jobs", "Remote", OpportunityCategory.HR, "https://www.linkedin.com/jobs/search/?keywords=Human%20Resources%20Recruiter&f_WT=2", "Worldwide remote HR & recruitment jobs."),
        DirectoryLink("hr_07", "Rozee.pk HR & Admin Jobs", "Rozee.pk", "Pakistan", OpportunityCategory.HR, "https://www.rozee.pk/job/jsearch/q/human%20resources", "Leading Pakistan HR & recruitment portal.", isPriorityCountry = true),
        DirectoryLink("hr_08", "Bayt.com HR Jobs (UAE)", "Bayt", "UAE / Gulf", OpportunityCategory.HR, "https://www.bayt.com/en/uae/jobs/human-resources-jobs/", "Human resources & admin jobs across UAE.", isPriorityCountry = true),
        DirectoryLink("hr_09", "GulfTalent HR & Recruitment (UAE)", "GulfTalent", "UAE / Gulf", OpportunityCategory.HR, "https://www.gulftalent.com/uae/jobs/human-resources", "HR roles at Gulf employers.", isPriorityCountry = true),
        DirectoryLink("hr_10", "PeopleManagement Jobs (CIPD UK)", "CIPD", "UK", OpportunityCategory.HR, "https://jobs.peoplemanagement.co.uk/", "Official UK HR & L&D job board.", isPriorityCountry = true),
        DirectoryLink("hr_11", "Reed.co.uk HR & Recruitment Jobs", "Reed", "UK", OpportunityCategory.HR, "https://www.reed.co.uk/jobs/human-resources-jobs", "Verified UK HR generalist & assistant jobs.", isPriorityCountry = true),
        DirectoryLink("hr_12", "SHRM HR Jobs Board", "SHRM", "Global", OpportunityCategory.HR, "https://jobs.shrm.org/", "Global Human Resources career network."),
        DirectoryLink("hr_13", "Remotive Remote HR Jobs", "Remotive", "Remote", OpportunityCategory.HR, "https://remotive.com/remote-jobs/hr", "Curated remote HR & people operations."),
        DirectoryLink("hr_14", "Jobicy Remote HR Listings", "Jobicy", "Remote", OpportunityCategory.HR, "https://jobicy.com/jobs-hr", "Remote recruiting, onboarding & HR roles."),
        DirectoryLink("hr_15", "Indeed HR & Talent Search", "Indeed", "Global", OpportunityCategory.HR, "https://www.indeed.com/q-remote-human-resources-jobs.html", "Global remote HR & recruiter listings.")
    )
}

```

---

## `app/src/main/java/com/example/data/PrefsStore.kt`

```kotlin
package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.teflPrefs: DataStore<Preferences> by preferencesDataStore(name = "teflpath_prefs")

data class AutomationPrefs(
    val aiJobManagerEnabled: Boolean = true,
    val autoReviewEnabled: Boolean = true,
    val alertsEnabled: Boolean = true,
    val autoFetchHours: Long = 6L,
    val lastFetchEpochMs: Long = 0L,
    val lastReviewCount: Int = 0,
    val lastOfflineSyncEpochMs: Long = 0L,
    val offlineItemCount: Int = 0,
    val bundledCvSeeded: Boolean = false,
    val connectedTeflSites: Set<String> = emptySet(),
    val online24x7FastMode: Boolean = true
)

class PrefsStore(private val context: Context) {
    private val keyAiManager = booleanPreferencesKey("ai_job_manager_enabled")
    private val keyAutoReview = booleanPreferencesKey("auto_review_enabled")
    private val keyAlerts = booleanPreferencesKey("alerts_enabled")
    private val keyInterval = longPreferencesKey("auto_fetch_hours")
    private val keyLastFetch = longPreferencesKey("last_fetch_epoch_ms")
    private val keyLastReviewCount = longPreferencesKey("last_review_count")
    private val keyLastOfflineSync = longPreferencesKey("last_offline_sync_epoch_ms")
    private val keyOfflineItemCount = longPreferencesKey("offline_item_count")
    private val keyBundledCvSeeded = booleanPreferencesKey("bundled_cv_seeded")
    private val keyConnectedTeflSites = stringSetPreferencesKey("connected_tefl_sites")
    private val keyOnline24x7FastMode = booleanPreferencesKey("online_24x7_fast_mode")

    val prefsFlow: Flow<AutomationPrefs> = context.teflPrefs.data.map { p ->
        AutomationPrefs(
            aiJobManagerEnabled = p[keyAiManager] ?: true,
            autoReviewEnabled = p[keyAutoReview] ?: true,
            alertsEnabled = p[keyAlerts] ?: true,
            autoFetchHours = (p[keyInterval] ?: 6L).coerceIn(1L, 168L),
            lastFetchEpochMs = p[keyLastFetch] ?: 0L,
            lastReviewCount = (p[keyLastReviewCount] ?: 0L).toInt(),
            lastOfflineSyncEpochMs = p[keyLastOfflineSync] ?: 0L,
            offlineItemCount = (p[keyOfflineItemCount] ?: 0L).toInt(),
            bundledCvSeeded = p[keyBundledCvSeeded] ?: false,
            connectedTeflSites = p[keyConnectedTeflSites] ?: emptySet(),
            online24x7FastMode = p[keyOnline24x7FastMode] ?: true
        )
    }

    suspend fun getSnapshot(): AutomationPrefs = prefsFlow.first()

    suspend fun syncFromProfile(profile: UserProfile) {
        context.teflPrefs.edit { p ->
            p[keyAiManager] = profile.aiJobManagerEnabled
            p[keyAutoReview] = profile.autoReviewEnabled
            p[keyAlerts] = profile.alertsEnabled
            p[keyInterval] = profile.autoFetchHours.coerceIn(1L, 168L)
        }
    }

    suspend fun recordFetch(epochMs: Long, reviewedCount: Int) {
        context.teflPrefs.edit { p ->
            p[keyLastFetch] = epochMs
            p[keyLastReviewCount] = reviewedCount.toLong()
        }
    }

    suspend fun recordOfflineSync(epochMs: Long, itemCount: Int) {
        context.teflPrefs.edit { p ->
            p[keyLastOfflineSync] = epochMs
            p[keyOfflineItemCount] = itemCount.toLong()
        }
    }

    suspend fun setBundledCvSeeded(seeded: Boolean) {
        context.teflPrefs.edit { p ->
            p[keyBundledCvSeeded] = seeded
        }
    }

    suspend fun toggleConnectedTeflSite(siteId: String): Boolean {
        var isNowConnected = false
        context.teflPrefs.edit { p ->
            val current = (p[keyConnectedTeflSites] ?: emptySet()).toMutableSet()
            if (siteId in current) {
                current.remove(siteId)
                isNowConnected = false
            } else {
                current.add(siteId)
                isNowConnected = true
            }
            p[keyConnectedTeflSites] = current
        }
        return isNowConnected
    }

    suspend fun setOnline24x7FastMode(enabled: Boolean) {
        context.teflPrefs.edit { p ->
            p[keyOnline24x7FastMode] = enabled
        }
    }

    suspend fun clearAll(keepCvDismissed: Boolean = true) {
        context.teflPrefs.edit { p ->
            p.clear()
            if (keepCvDismissed) {
                p[keyBundledCvSeeded] = true
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/data/local/Entities.kt`

```kotlin
package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.Certification
import com.example.data.JobApplication
import com.example.data.MatchedJob
import com.example.data.UserProfile

private const val LIST_SEP = "|||"

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_user",
    val fullName: String,
    val email: String,
    val currentLocation: String,
    val passportCountry: String,
    val preferredRegionsCsv: String,
    val preferredMode: String,
    val teflLevel: String,
    val hasDegree: Boolean,
    val yearsExperience: Long,
    val cvSummaryText: String,
    val cvFileName: String,
    val alertsEnabled: Boolean,
    val aiJobManagerEnabled: Boolean,
    val autoReviewEnabled: Boolean,
    val dailyAutoPrepEnabled: Boolean = true,
    val autoFetchHours: Long,
    val minMatchScore: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = UserProfile(
        id = id,
        userId = id,
        fullName = fullName,
        email = email,
        currentLocation = currentLocation,
        passportCountry = passportCountry,
        preferredRegions = preferredRegionsCsv.split(LIST_SEP).filter { it.isNotBlank() },
        preferredMode = preferredMode,
        teflLevel = teflLevel,
        hasDegree = hasDegree,
        yearsExperience = yearsExperience,
        cvSummaryText = cvSummaryText,
        cvFileName = cvFileName,
        alertsEnabled = alertsEnabled,
        aiJobManagerEnabled = aiJobManagerEnabled,
        autoReviewEnabled = autoReviewEnabled,
        dailyAutoPrepEnabled = dailyAutoPrepEnabled,
        autoFetchHours = autoFetchHours,
        minMatchScore = minMatchScore,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(p: UserProfile) = UserProfileEntity(
            id = "local_user",
            fullName = p.fullName,
            email = p.email,
            currentLocation = p.currentLocation,
            passportCountry = p.passportCountry,
            preferredRegionsCsv = p.preferredRegions.joinToString(LIST_SEP),
            preferredMode = p.preferredMode,
            teflLevel = p.teflLevel,
            hasDegree = p.hasDegree,
            yearsExperience = p.yearsExperience,
            cvSummaryText = p.cvSummaryText,
            cvFileName = p.cvFileName,
            alertsEnabled = p.alertsEnabled,
            aiJobManagerEnabled = p.aiJobManagerEnabled,
            autoReviewEnabled = p.autoReviewEnabled,
            dailyAutoPrepEnabled = p.dailyAutoPrepEnabled,
            autoFetchHours = p.autoFetchHours,
            minMatchScore = p.minMatchScore,
            createdAtMs = if (p.createdAtMs > 0L) p.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "certifications")
data class CertificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val issuer: String,
    val category: String,
    val credentialId: String,
    val hoursCompleted: Long,
    val issueDate: String,
    val expiryDate: String,
    val documentFileName: String,
    val documentMimeType: String,
    val documentSizeBytes: Long,
    val localDocumentPath: String,
    val notes: String,
    val verified: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = Certification(
        id = id,
        userId = "local_user",
        title = title,
        issuer = issuer,
        category = category,
        credentialId = credentialId,
        hoursCompleted = hoursCompleted,
        issueDate = issueDate,
        expiryDate = expiryDate,
        documentFileName = documentFileName,
        documentMimeType = documentMimeType,
        documentSizeBytes = documentSizeBytes,
        localDocumentPath = localDocumentPath,
        notes = notes,
        verified = verified,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(c: Certification, assignedId: String) = CertificationEntity(
            id = assignedId,
            title = c.title,
            issuer = c.issuer,
            category = c.category,
            credentialId = c.credentialId,
            hoursCompleted = c.hoursCompleted,
            issueDate = c.issueDate,
            expiryDate = c.expiryDate,
            documentFileName = c.documentFileName,
            documentMimeType = c.documentMimeType,
            documentSizeBytes = c.documentSizeBytes,
            localDocumentPath = c.localDocumentPath,
            notes = c.notes,
            verified = c.verified,
            createdAtMs = if (c.createdAtMs > 0L) c.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "applications")
data class JobApplicationEntity(
    @PrimaryKey val id: String,
    val externalJobKey: String,
    val jobTitle: String,
    val schoolName: String,
    val location: String,
    val workMode: String,
    val salaryText: String,
    val applyUrl: String,
    val source: String,
    val requiredCert: String,
    val matchScore: Long,
    val status: String,
    val coverLetter: String,
    val tailoredPitch: String,
    val notes: String,
    val appliedDateLabel: String,
    val category: String = "TEACHING",
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = JobApplication(
        id = id,
        userId = "local_user",
        externalJobKey = externalJobKey,
        jobTitle = jobTitle,
        schoolName = schoolName,
        location = location,
        workMode = workMode,
        salaryText = salaryText,
        applyUrl = applyUrl,
        source = source,
        requiredCert = requiredCert,
        matchScore = matchScore,
        status = status,
        coverLetter = coverLetter,
        tailoredPitch = tailoredPitch,
        notes = notes,
        appliedDateLabel = appliedDateLabel,
        category = category,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(a: JobApplication, assignedId: String) = JobApplicationEntity(
            id = assignedId,
            externalJobKey = a.externalJobKey,
            jobTitle = a.jobTitle,
            schoolName = a.schoolName,
            location = a.location,
            workMode = a.workMode,
            salaryText = a.salaryText,
            applyUrl = a.applyUrl,
            source = a.source,
            requiredCert = a.requiredCert,
            matchScore = a.matchScore,
            status = a.status,
            coverLetter = a.coverLetter,
            tailoredPitch = a.tailoredPitch,
            notes = a.notes,
            appliedDateLabel = a.appliedDateLabel,
            category = a.category,
            createdAtMs = if (a.createdAtMs > 0L) a.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "matched_jobs")
data class MatchedJobEntity(
    @PrimaryKey val id: String,
    val externalKey: String,
    val title: String,
    val company: String,
    val location: String,
    val workMode: String,
    val salaryText: String,
    val description: String,
    val applyUrl: String,
    val source: String,
    val requiredCert: String,
    val matchScore: Long,
    val matchReasonsCsv: String,
    val seen: Boolean,
    val applied: Boolean,
    val aiReviewed: Boolean,
    val aiVerdict: String,
    val aiReviewSummary: String,
    val aiPriorityRank: Long,
    val publishedLabel: String,
    val category: String = "TEACHING",
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = MatchedJob(
        id = id,
        userId = "local_user",
        externalKey = externalKey,
        title = title,
        company = company,
        location = location,
        workMode = workMode,
        salaryText = salaryText,
        description = description,
        applyUrl = applyUrl,
        source = source,
        requiredCert = requiredCert,
        matchScore = matchScore,
        matchReasons = matchReasonsCsv.split(LIST_SEP).filter { it.isNotBlank() },
        seen = seen,
        applied = applied,
        aiReviewed = aiReviewed,
        aiVerdict = aiVerdict,
        aiReviewSummary = aiReviewSummary,
        aiPriorityRank = aiPriorityRank,
        publishedLabel = publishedLabel,
        category = category,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(j: MatchedJob, assignedId: String) = MatchedJobEntity(
            id = assignedId,
            externalKey = j.externalKey,
            title = j.title,
            company = j.company,
            location = j.location,
            workMode = j.workMode,
            salaryText = j.salaryText,
            description = j.description,
            applyUrl = j.applyUrl,
            source = j.source,
            requiredCert = j.requiredCert,
            matchScore = j.matchScore,
            matchReasonsCsv = j.matchReasons.joinToString(LIST_SEP),
            seen = j.seen,
            applied = j.applied,
            aiReviewed = j.aiReviewed,
            aiVerdict = j.aiVerdict,
            aiReviewSummary = j.aiReviewSummary,
            aiPriorityRank = j.aiPriorityRank,
            publishedLabel = j.publishedLabel,
            category = j.category,
            createdAtMs = if (j.createdAtMs > 0L) j.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

```

---

## `app/src/main/java/com/example/data/local/TeflDao.kt`

```kotlin
package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TeflDao {
    // --- Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfiles()

    // --- Certifications ---
    @Query("SELECT * FROM certifications ORDER BY createdAtMs DESC")
    fun observeCertifications(): Flow<List<CertificationEntity>>

    @Query("SELECT * FROM certifications ORDER BY createdAtMs DESC")
    suspend fun getCertificationsOnce(): List<CertificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertification(cert: CertificationEntity)

    @Query("DELETE FROM certifications WHERE id = :id")
    suspend fun deleteCertificationById(id: String)

    @Query("DELETE FROM certifications")
    suspend fun clearCertifications()

    // --- Applications ---
    @Query("SELECT * FROM applications ORDER BY updatedAtMs DESC, createdAtMs DESC")
    fun observeApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM applications ORDER BY updatedAtMs DESC, createdAtMs DESC")
    suspend fun getApplicationsOnce(): List<JobApplicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApplication(app: JobApplicationEntity)

    @Query("UPDATE applications SET status = :status, appliedDateLabel = COALESCE(:appliedDateLabel, appliedDateLabel), updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun updateApplicationStatus(id: String, status: String, appliedDateLabel: String?, updatedAtMs: Long)

    @Query("DELETE FROM applications WHERE id = :id")
    suspend fun deleteApplicationById(id: String)

    @Query("DELETE FROM applications")
    suspend fun clearApplications()

    // --- Matched Jobs ---
    @Query("SELECT * FROM matched_jobs")
    fun observeMatchedJobs(): Flow<List<MatchedJobEntity>>

    @Query("SELECT * FROM matched_jobs")
    suspend fun getMatchedJobsOnce(): List<MatchedJobEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatchedJob(job: MatchedJobEntity)

    @Query("UPDATE matched_jobs SET seen = 1, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun markJobSeen(id: String, updatedAtMs: Long)

    @Query("UPDATE matched_jobs SET seen = 1, applied = 1, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun markJobApplied(id: String, updatedAtMs: Long)

    @Query("UPDATE matched_jobs SET aiReviewed = 1, aiVerdict = :verdict, aiReviewSummary = :summary, aiPriorityRank = :priorityRank, matchScore = COALESCE(:refinedMatchScore, matchScore), updatedAtMs = :updatedAtMs WHERE externalKey = :externalKey")
    suspend fun applyAiReview(externalKey: String, verdict: String, summary: String, priorityRank: Long, refinedMatchScore: Long?, updatedAtMs: Long)

    @Query("DELETE FROM matched_jobs WHERE id = :id")
    suspend fun deleteMatchedJobById(id: String)

    @Query("DELETE FROM matched_jobs")
    suspend fun clearMatchedJobs()
}

```

---

## `app/src/main/java/com/example/data/local/TeflDatabase.kt`

```kotlin
package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        CertificationEntity::class,
        JobApplicationEntity::class,
        MatchedJobEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class TeflDatabase : RoomDatabase() {
    abstract fun teflDao(): TeflDao

    companion object {
        @Volatile
        private var INSTANCE: TeflDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN dailyAutoPrepEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE applications ADD COLUMN category TEXT NOT NULL DEFAULT 'TEACHING'")
                db.execSQL("ALTER TABLE matched_jobs ADD COLUMN category TEXT NOT NULL DEFAULT 'TEACHING'")
            }
        }

        fun getInstance(context: Context): TeflDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeflDatabase::class.java,
                    "teflpath_local.db"
                ).addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

```

---

## `app/src/main/java/com/example/ui/AppNavigation.kt`

```kotlin
package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.OfflineExportHelper
import com.example.data.AiApplicationAssistant
import com.example.data.ApplicationStatus
import com.example.data.JobMatchScheduler
import com.example.data.LocalRepository
import com.example.data.PrefsStore
import com.example.data.UserProfile
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectDashboardScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.EmeraldAccent
import com.example.widget.TeflPathWidgetProvider
import kotlinx.coroutines.launch

private const val DIRECT_APK_RELEASE_URL = "https://github.com/motivationxyrik-cmd/Rida/releases/latest"

private data class NavDestination(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NavDestinations = listOf(
    NavDestination(0, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(1, R.string.nav_jobs, Icons.Rounded.Public, Icons.Outlined.Public, "nav_jobs"),
    NavDestination(2, R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavDestination(3, R.string.nav_assistant, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_assistant"),
    NavDestination(4, R.string.nav_profile, Icons.Rounded.FolderShared, Icons.Outlined.FolderShared, "nav_profile")
)

@Composable
fun AppNavigation(initialTab: Int = 0) {
    MainAppShell(initialTab = initialTab)
}

@Composable
private fun MainAppShell(initialTab: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vm: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                MainViewModel(
                    repository = LocalRepository(app),
                    prefsStore = PrefsStore(app),
                    aiAssistant = AiApplicationAssistant()
                )
            }
        }
    )

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val certsState by vm.certificationsState.collectAsStateWithLifecycle()
    val appsState by vm.applicationsState.collectAsStateWithLifecycle()
    val jobsState by vm.matchedJobsState.collectAsStateWithLifecycle()
    val fetchStatus by vm.fetchStatus.collectAsStateWithLifecycle()
    val cvUploadState by vm.cvUploadState.collectAsStateWithLifecycle()
    val assistantState by vm.assistantState.collectAsStateWithLifecycle()
    val isClearingData by vm.isClearingData.collectAsStateWithLifecycle()
    val isDownloadingOffline by vm.isDownloadingOffline.collectAsStateWithLifecycle()
    val prefs by vm.automationPrefs.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialTab) {
        if (initialTab in 0..4) vm.selectTab(initialTab)
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeSnackbar()
        }
    }

    val activeProfile = (profileState as? StreamUiState.Success)?.data ?: UserProfile()

    LaunchedEffect(
        activeProfile.alertsEnabled,
        activeProfile.aiJobManagerEnabled,
        activeProfile.autoFetchHours,
        prefs.online24x7FastMode
    ) {
        val enabled = prefs.online24x7FastMode || activeProfile.alertsEnabled || activeProfile.aiJobManagerEnabled
        JobMatchScheduler.schedulePeriodic(
            context = context.applicationContext,
            intervalHours = activeProfile.autoFetchHours,
            enabled = enabled,
            online24x7FastMode = prefs.online24x7FastMode
        )
        if (enabled && prefs.online24x7FastMode) {
            JobMatchScheduler.triggerIfStaleOnline(
                context = context.applicationContext,
                lastFetchEpochMs = prefs.lastFetchEpochMs
            )
        }
    }

    LaunchedEffect(profileState is StreamUiState.Success, certsState is StreamUiState.Success) {
        if (profileState is StreamUiState.Success && certsState is StreamUiState.Success) {
            vm.syncBundledCvIfNeeded(context)
        }
    }

    val matchedJobsList = (jobsState as? StreamUiState.Success)?.data.orEmpty()
    val unseenCount = matchedJobsList.count { !it.seen }
    val appsList = (appsState as? StreamUiState.Success)?.data.orEmpty()
    val certsList = (certsState as? StreamUiState.Success)?.data.orEmpty()

    LaunchedEffect(matchedJobsList.size, unseenCount, appsList.size, activeProfile.aiJobManagerEnabled) {
        TeflPathWidgetProvider.updateSnapshot(
            context = context.applicationContext,
            matchedCount = matchedJobsList.size,
            unseenCount = unseenCount,
            appsCount = appsList.size,
            aiManagerOn = activeProfile.aiJobManagerEnabled
        )
    }

    // Direct Dashboard shell: left NavigationRail on wide screens, top command bar on narrower screens.
    // No cramped mobile bottom navigation bar.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = "TP",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    ) {
                        NavDestinations.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.index) },
                                icon = { NavIcon(dest, selected, unseenCount) },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    // Compact Command Header + Top Tabs when NavigationRail isn't shown
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "TP",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "TEFLPath Dashboard",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(DIRECT_APK_RELEASE_URL))
                                            )
                                        }.onFailure {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Open $DIRECT_APK_RELEASE_URL to download free APK.")
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("topbar_free_apk_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Download free APK",
                                        tint = EmeraldAccent
                                    )
                                }
                            }
                            if (!useRail) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp)
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NavDestinations.forEach { dest ->
                                        val selected = selectedTab == dest.index
                                        FilterChip(
                                            selected = selected,
                                            onClick = { vm.selectTab(dest.index) },
                                            label = { Text(stringResource(dest.labelRes)) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> DirectDashboardScreen(
                            profile = activeProfile,
                            matchedJobs = matchedJobsList,
                            applications = appsList,
                            fetchStatus = fetchStatus,
                            cvUploadState = cvUploadState,
                            lastFetchEpochMs = prefs.lastFetchEpochMs,
                            online24x7FastMode = prefs.online24x7FastMode,
                            connectedTeflSites = prefs.connectedTeflSites,
                            onToggleOnline24x7 = { enabled -> vm.toggleOnline24x7FastMode(context, enabled) },
                            onFetchNow = { vm.fetchJobsNow(context, notifyIfNew = true) },
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onRematchWithCv = { vm.rematchJobsWithCv() },
                            onRunDailyAutoPrep = { vm.runDailyAutoPrepNow(context) },
                            onOpenJobsTab = { vm.selectTab(1) },
                            onOpenTrackerTab = { vm.selectTab(2) },
                            onOpenAssistantTab = { vm.selectTab(3) },
                            onAiApplyJob = { job -> vm.launchAiApplyForJob(job) },
                            onMarkApplied = { app -> vm.updateApplicationStatus(app, ApplicationStatus.APPLIED) },
                            onToggleConnectedSite = { site -> vm.toggleConnectedTeflSite(site.id, site.name) },
                            onSaveTeflSite = { site -> vm.saveTeflSiteToTracker(site) },
                            onDraftTeflSite = { site -> vm.draftForTeflSite(site) },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        1 -> JobsScreen(
                            profile = activeProfile,
                            jobsState = jobsState,
                            fetchStatus = fetchStatus,
                            cvUploadState = cvUploadState,
                            lastFetchEpochMs = prefs.lastFetchEpochMs,
                            onFetchNow = { vm.fetchJobsNow(context, notifyIfNew = true) },
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onRematchWithCv = { vm.rematchJobsWithCv() },
                            onReviewPending = { vm.reviewPendingJobsNow() },
                            onToggleAiManager = { enabled -> vm.toggleAiJobManager(context, enabled) },
                            onToggleAutoReview = { enabled -> vm.toggleAutoReview(context, enabled) },
                            onSaveJob = { job -> vm.quickSaveJob(job) },
                            onAiApply = { job -> vm.launchAiApplyForJob(job) },
                            onMarkSeen = { job -> vm.markJobSeen(job) },
                            onSaveDirectoryLink = { link -> vm.saveDirectoryLink(link) },
                            onDraftDirectoryLink = { link -> vm.launchAiApplyForDirectoryLink(link) },
                            connectedTeflSites = prefs.connectedTeflSites,
                            onToggleConnectedSite = { site -> vm.toggleConnectedTeflSite(site.id, site.name) },
                            onSaveTeflSite = { site -> vm.saveTeflSiteToTracker(site) },
                            onDraftTeflSite = { site -> vm.draftForTeflSite(site) },
                            online24x7FastMode = prefs.online24x7FastMode,
                            onToggleOnline24x7 = { enabled -> vm.toggleOnline24x7FastMode(context, enabled) },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        2 -> DashboardScreen(
                            applicationsState = appsState,
                            isDownloadingOffline = isDownloadingOffline,
                            lastOfflineSyncEpochMs = prefs.lastOfflineSyncEpochMs,
                            offlineItemCount = prefs.offlineItemCount,
                            onDownloadOffline = { vm.downloadForOfflineUse(context) },
                            onExportReportToUri = { uri ->
                                val report = OfflineExportHelper.buildTrackerReport(
                                    profile = activeProfile,
                                    certifications = certsList,
                                    applications = appsList,
                                    matchedJobs = matchedJobsList
                                )
                                OfflineExportHelper.writeTextToUri(context, uri, report)
                                    .onSuccess { scope.launch { snackbarHostState.showSnackbar("Report downloaded to your device.") } }
                                    .onFailure { err ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(err.localizedMessage ?: "Could not save report.")
                                        }
                                    }
                            },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                            onUpdateStatus = { app, st -> vm.updateApplicationStatus(app, st) },
                            onUpdateDetails = { app -> vm.updateApplicationDetails(app) },
                            onAddManual = { t, s, l, m, sal, url -> vm.addManualApplication(t, s, l, m, sal, url) },
                            onDelete = { id -> vm.deleteApplication(id) }
                        )
                        3 -> AssistantScreen(
                            profile = activeProfile,
                            matchedJobs = matchedJobsList,
                            state = assistantState,
                            cvUploadState = cvUploadState,
                            isReviewingJobs = fetchStatus.isReviewing,
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onRematchWithCv = { vm.rematchJobsWithCv() },
                            onToggleAiManager = { enabled -> vm.toggleAiJobManager(context, enabled) },
                            onToggleDailyAutoPrep = { enabled -> vm.toggleDailyAutoPrep(context, enabled) },
                            onRunDailyAutoPrep = { vm.runDailyAutoPrepNow(context) },
                            onGeneratePacket = { target -> vm.generatePacketFor(target) },
                            onSavePacket = { applied -> vm.savePacketAsApplication(applied) },
                            onClearPacket = { vm.clearActivePacket() },
                            onSendChat = { msg -> vm.sendCoachMessage(msg) },
                            onGoToVault = { vm.selectTab(4) }
                        )
                        4 -> ProfileScreen(
                            profile = activeProfile,
                            certificationsState = certsState,
                            cvUploadState = cvUploadState,
                            onSaveProfile = { updated -> vm.saveProfile(context, updated) },
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onSaveCertification = { cert, uri -> vm.saveCertification(cert, context, uri) },
                            onToggleVerified = { cert -> vm.toggleCertificationVerified(cert) },
                            onDeleteCertification = { cert -> vm.deleteCertification(context, cert) },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                            connectedTeflSites = prefs.connectedTeflSites,
                            onToggleConnectedSite = { site -> vm.toggleConnectedTeflSite(site.id, site.name) },
                            onSaveTeflSite = { site -> vm.saveTeflSiteToTracker(site) },
                            onDraftTeflSite = { site -> vm.draftForTeflSite(site) },
                            online24x7FastMode = prefs.online24x7FastMode,
                            onToggleOnline24x7 = { enabled -> vm.toggleOnline24x7FastMode(context, enabled) },
                            isClearingData = isClearingData,
                            onClearAllData = { vm.clearAllLocalData(context) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIcon(
    dest: NavDestination,
    selected: Boolean,
    unseenCount: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.index == 1 && unseenCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(if (unseenCount > 9) "9+" else unseenCount.toString()) }
            }
        ) {
            Icon(iconVector, contentDescription = stringResource(dest.labelRes))
        }
    } else {
        Icon(iconVector, contentDescription = stringResource(dest.labelRes))
    }
}

```

---

## `app/src/main/java/com/example/ui/MainViewModel.kt`

```kotlin
package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.BundledCvSeeder
import com.example.core.DocumentVaultHelper
import com.example.core.JobNotificationHelper
import com.example.data.AiApplicationAssistant
import com.example.data.AiApplicationPacket
import com.example.data.ApplicationStatus
import com.example.data.AutomationPrefs
import com.example.data.CertCategory
import com.example.data.Certification
import com.example.data.ChatMessage
import com.example.data.DirectoryLink
import com.example.data.JobApplication
import com.example.data.JobFeedService
import com.example.data.JobMatchScheduler
import com.example.data.LocalRepository
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.OpportunityDirectory
import com.example.data.PrefsStore
import com.example.data.TeflLevel
import com.example.data.UserProfile
import com.example.data.WorkMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface StreamUiState<out T> {
    data object Loading : StreamUiState<Nothing>
    data class Success<T>(val data: T) : StreamUiState<T>
    data class Error(val message: String) : StreamUiState<Nothing>
}

data class PacketTarget(
    val externalJobKey: String = "",
    val matchedJobId: String = "",
    val jobTitle: String,
    val schoolName: String,
    val location: String,
    val workMode: WorkMode,
    val salaryText: String = "",
    val applyUrl: String = "",
    val source: String = "Manual",
    val requiredCert: String = "TEFL 120h",
    val matchScore: Int = 75,
    val description: String = "",
    val category: OpportunityCategory = OpportunityCategory.TEACHING
)

data class AssistantUiState(
    val isGeneratingPacket: Boolean = false,
    val activeTarget: PacketTarget? = null,
    val activePacket: AiApplicationPacket? = null,
    val packetError: String? = null,
    val isStreamingChat: Boolean = false,
    val chatError: String? = null,
    val chatMessages: List<ChatMessage> = emptyList()
)

data class FetchStatusState(
    val isFetching: Boolean = false,
    val isReviewing: Boolean = false,
    val lastMessage: String? = null,
    val errorMessage: String? = null
)

data class CvUploadState(
    val isAnalyzing: Boolean = false,
    val headline: String = "",
    val extractedSkills: List<String> = emptyList(),
    val searchKeywords: List<String> = emptyList(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class MainViewModel(
    private val repository: LocalRepository,
    private val prefsStore: PrefsStore,
    private val aiAssistant: AiApplicationAssistant
) : ViewModel() {

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _fetchStatus = MutableStateFlow(FetchStatusState())
    val fetchStatus: StateFlow<FetchStatusState> = _fetchStatus.asStateFlow()

    private val _cvUploadState = MutableStateFlow(CvUploadState())
    val cvUploadState: StateFlow<CvUploadState> = _cvUploadState.asStateFlow()

    private val _assistantState = MutableStateFlow(AssistantUiState())
    val assistantState: StateFlow<AssistantUiState> = _assistantState.asStateFlow()

    private val _isClearingData = MutableStateFlow(false)
    val isClearingData: StateFlow<Boolean> = _isClearingData.asStateFlow()

    private val _isDownloadingOffline = MutableStateFlow(false)
    val isDownloadingOffline: StateFlow<Boolean> = _isDownloadingOffline.asStateFlow()

    private var bundledCvSyncAttempted = false

    init {
        viewModelScope.launch {
            repository.pruneNonEnglishJobs { JobFeedService.isEnglishBasedJob(it.title, it.description) }
        }
    }

    val automationPrefs: StateFlow<AutomationPrefs> = prefsStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AutomationPrefs())

    val profileState: StateFlow<StreamUiState<UserProfile>> = repository.observeProfile()
        .map<UserProfile?, StreamUiState<UserProfile>> { fetched ->
            val resolved = fetched ?: UserProfile()
            if (fetched == null) {
                viewModelScope.launch {
                    repository.upsertProfile(resolved)
                }
            } else {
                viewModelScope.launch { prefsStore.syncFromProfile(resolved) }
            }
            StreamUiState.Success(resolved)
        }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Profile stream error", error)
            emit(StreamUiState.Error(error.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val certificationsState: StateFlow<StreamUiState<List<Certification>>> =
        repository.observeCertifications()
            .map<List<Certification>, StreamUiState<List<Certification>>> { StreamUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Cert stream error", error)
                emit(StreamUiState.Error(error.message ?: "Failed to load certifications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val applicationsState: StateFlow<StreamUiState<List<JobApplication>>> =
        repository.observeApplications()
            .map<List<JobApplication>, StreamUiState<List<JobApplication>>> { StreamUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Applications stream error", error)
                emit(StreamUiState.Error(error.message ?: "Failed to load applications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val matchedJobsState: StateFlow<StreamUiState<List<MatchedJob>>> =
        repository.observeMatchedJobs()
            .map<List<MatchedJob>, StreamUiState<List<MatchedJob>>> { StreamUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Matched jobs stream error", error)
                emit(StreamUiState.Error(error.message ?: "Failed to load matched jobs"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    private fun currentProfile(): UserProfile =
        (profileState.value as? StreamUiState.Success)?.data ?: UserProfile()

    private fun currentCerts(): List<Certification> =
        (certificationsState.value as? StreamUiState.Success)?.data.orEmpty()

    private fun currentJobs(): List<MatchedJob> =
        (matchedJobsState.value as? StreamUiState.Success)?.data.orEmpty()

    fun selectTab(index: Int) {
        _selectedTab.value = index.coerceIn(0, 4)
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private fun toast(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- JOB FETCHING & AUTOMATED AI REVIEW ---
    fun fetchJobsNow(context: Context, notifyIfNew: Boolean = true) {
        if (_fetchStatus.value.isFetching) return
        viewModelScope.launch {
            val profile = currentProfile()
            val certs = currentCerts()
            _fetchStatus.value = FetchStatusState(isFetching = true, lastMessage = "Scanning English teaching boards...")

            repository.pruneNonEnglishJobs { JobFeedService.isEnglishBasedJob(it.title, it.description) }

            val fetchResult = JobFeedService.fetchMatchedJobs(
                profile = profile,
                certifications = certs,
                extraKeywords = _cvUploadState.value.searchKeywords
            )
            if (fetchResult.sourcesSucceeded == 0) {
                _fetchStatus.value = FetchStatusState(
                    isFetching = false,
                    errorMessage = fetchResult.errorSummary ?: "Unable to reach job boards right now."
                )
                return@launch
            }

            val newlyAdded = repository.upsertFetchedJobs(fetchResult.jobs)
                .getOrElse { err ->
                    _fetchStatus.value = FetchStatusState(
                        isFetching = false,
                        errorMessage = err.localizedMessage ?: "Failed to save matches."
                    )
                    return@launch
                }

            var reviewedCount = 0
            var topVerdict: String? = null
            val reviewCandidates = newlyAdded.ifEmpty {
                currentJobs().filter { !it.aiReviewed }.take(6)
            }

            if (profile.aiJobManagerEnabled && profile.autoReviewEnabled && reviewCandidates.isNotEmpty()) {
                _fetchStatus.value = FetchStatusState(
                    isFetching = false,
                    isReviewing = true,
                    lastMessage = "Reviewing ${reviewCandidates.size} new opportunities..."
                )
                aiAssistant.quickReviewNewJobs(profile, certs, reviewCandidates)
                    .onSuccess { reviews ->
                        reviewedCount = reviews.size
                        repository.applyAiReviews(reviews)
                        topVerdict = reviews.maxByOrNull { it.priorityRank }?.verdict?.label
                    }
                    .onFailure { err ->
                        Log.w(TAG, "Auto-review failed: ${err.message}")
                        _fetchStatus.value = FetchStatusState(
                            errorMessage = "Matches updated, but review failed: ${err.localizedMessage ?: "error"}"
                        )
                        prefsStore.recordFetch(System.currentTimeMillis(), 0)
                        return@launch
                    }
            }

            prefsStore.recordFetch(System.currentTimeMillis(), reviewedCount)

            val qualifyingNew = newlyAdded.filter { it.matchScore >= profile.minMatchScore }
            if (notifyIfNew && profile.alertsEnabled && qualifyingNew.isNotEmpty()) {
                val top = qualifyingNew.maxByOrNull { it.matchScore }!!
                JobNotificationHelper.sendNewMatchNotification(
                    context = context.applicationContext,
                    newMatchCount = qualifyingNew.size,
                    topJobTitle = top.title,
                    topCompany = top.company,
                    matchScore = top.matchScore.toInt(),
                    aiVerdictLabel = topVerdict
                )
            }

            val summary = buildString {
                append("${fetchResult.jobs.size} matched")
                if (newlyAdded.isNotEmpty()) append(" • ${newlyAdded.size} new")
                if (reviewedCount > 0) append(" • $reviewedCount AI-reviewed")
                if (!profile.aiJobManagerEnabled) append(" • AI Manager paused")
            }
            _fetchStatus.value = FetchStatusState(lastMessage = summary)
            toast(summary)
        }
    }

    fun reviewPendingJobsNow() {
        val profile = currentProfile()
        if (!profile.aiJobManagerEnabled) {
            toast("Turn on AI Job Manager to run automated reviews.")
            return
        }
        val pending = currentJobs().filter { !it.aiReviewed }.take(10)
        if (pending.isEmpty()) {
            toast("All current job matches are already AI-reviewed.")
            return
        }
        viewModelScope.launch {
            _fetchStatus.value = FetchStatusState(
                isReviewing = true,
                lastMessage = "AI Manager reviewing ${pending.size} jobs..."
            )
            aiAssistant.quickReviewNewJobs(profile, currentCerts(), pending)
                .onSuccess { reviews ->
                    repository.applyAiReviews(reviews)
                    prefsStore.recordFetch(System.currentTimeMillis(), reviews.size)
                    val msg = "Reviewed ${reviews.size} job opportunities with Gemini."
                    _fetchStatus.value = FetchStatusState(lastMessage = msg)
                    toast(msg)
                }
                .onFailure { err ->
                    _fetchStatus.value = FetchStatusState(
                        errorMessage = err.localizedMessage ?: "AI job review failed."
                    )
                }
        }
    }

    fun rematchJobsWithCv() {
        val jobs = currentJobs()
        if (jobs.isEmpty()) {
            toast("Fetch live jobs first, then run CV matching.")
            return
        }
        viewModelScope.launch {
            val profile = currentProfile()
            val certs = currentCerts()
            val targetBatch = jobs.sortedByDescending { it.matchScore }.take(12)
            _fetchStatus.value = FetchStatusState(
                isReviewing = true,
                lastMessage = "Scoring ${targetBatch.size} jobs against your CV with Gemini..."
            )
            aiAssistant.quickReviewNewJobs(profile, certs, targetBatch)
                .onSuccess { reviews ->
                    repository.applyAiReviews(reviews)
                    prefsStore.recordFetch(System.currentTimeMillis(), reviews.size)
                    val msg = "CV match updated for ${reviews.size} roles."
                    _fetchStatus.value = FetchStatusState(lastMessage = msg)
                    toast(msg)
                }
                .onFailure { err ->
                    _fetchStatus.value = FetchStatusState(
                        errorMessage = err.localizedMessage ?: "Could not re-score jobs with Gemini."
                    )
                }
        }
    }

    // --- PROFILE & AUTOMATION CONTROLS ---
    fun toggleAiJobManager(context: Context, enabled: Boolean) {
        val updated = currentProfile().copy(
            aiJobManagerEnabled = enabled,
            autoReviewEnabled = if (enabled) true else currentProfile().autoReviewEnabled
        )
        saveProfile(context, updated, if (enabled) "AI Job Manager turned ON" else "AI Job Manager paused")
    }

    fun toggleAutoReview(context: Context, enabled: Boolean) {
        val updated = currentProfile().copy(autoReviewEnabled = enabled)
        saveProfile(context, updated, if (enabled) "Auto-review enabled for new jobs" else "Auto-review paused")
    }

    fun toggleDailyAutoPrep(context: Context, enabled: Boolean) {
        val updated = currentProfile().copy(dailyAutoPrepEnabled = enabled)
        saveProfile(
            context,
            updated,
            if (enabled) "Daily Auto-Prep Assistant turned ON" else "Daily Auto-Prep Assistant paused"
        )
    }

    fun toggleOnline24x7FastMode(context: Context, enabled: Boolean) {
        val profile = currentProfile()
        viewModelScope.launch {
            prefsStore.setOnline24x7FastMode(enabled)
            JobMatchScheduler.schedulePeriodic(
                context = context.applicationContext,
                intervalHours = profile.autoFetchHours,
                enabled = enabled || profile.alertsEnabled || profile.aiJobManagerEnabled,
                online24x7FastMode = enabled
            )
            if (enabled) {
                JobMatchScheduler.triggerIfStaleOnline(context.applicationContext, 0L, minAgeMs = 0L)
            }
            toast(
                if (enabled) "24/7 online auto-search ON (checks every ~15 min when connected)"
                else "Switched to scheduled interval (${profile.autoFetchHours}h)"
            )
        }
    }

    fun runDailyAutoPrepNow(context: Context) {
        viewModelScope.launch {
            val profile = currentProfile()
            val certs = currentCerts()
            val existingKeys = repository.getApplicationsOnce().getOrDefault(emptyList())
                .map { it.externalJobKey }
                .filter { it.isNotBlank() }
                .toMutableSet()

            var drafted = 0
            // 1. Draft up to 3 top live jobs not yet in Tracker
            val jobCandidates = currentJobs()
                .filter { !it.applied && it.externalKey !in existingKeys }
                .sortedByDescending { it.matchScore }
                .take(3)

            for (job in jobCandidates) {
                val category = OpportunityCategory.fromRaw(job.category)
                aiAssistant.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = job.title,
                    schoolName = job.company,
                    location = job.location,
                    workMode = WorkMode.fromRaw(job.workMode).label,
                    jobDescription = job.description,
                    category = category
                ).onSuccess { packet ->
                    repository.saveApplication(
                        JobApplication(
                            externalJobKey = job.externalKey,
                            jobTitle = job.title,
                            schoolName = job.company,
                            location = job.location,
                            workMode = job.workMode,
                            salaryText = job.salaryText,
                            applyUrl = job.applyUrl,
                            source = "Daily Auto-Prep",
                            requiredCert = job.requiredCert,
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared draft (${category.label}). Open portal link to submit, then tap Mark Applied.",
                            category = category.name
                        )
                    )
                    existingKeys.add(job.externalKey)
                    drafted++
                }
            }

            // 2. Draft up to 2 priority MS abroad scholarships not yet in Tracker
            val scholarshipCandidates = OpportunityDirectory.allLinks
                .filter { it.category == OpportunityCategory.SCHOLARSHIP && "dir_${it.id}" !in existingKeys }
                .sortedByDescending { it.isPriorityCountry }
                .take(2)

            for (link in scholarshipCandidates) {
                val extKey = "dir_${link.id}"
                aiAssistant.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = link.title,
                    schoolName = link.organization,
                    location = link.region,
                    workMode = "Abroad",
                    jobDescription = link.notes,
                    category = OpportunityCategory.SCHOLARSHIP
                ).onSuccess { packet ->
                    repository.saveApplication(
                        JobApplication(
                            externalJobKey = extKey,
                            jobTitle = link.title,
                            schoolName = link.organization,
                            location = link.region,
                            workMode = WorkMode.ABROAD.name,
                            applyUrl = link.url,
                            source = "Daily Auto-Prep",
                            requiredCert = "Degree + SOP",
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared MS Scholarship draft. Open official portal to submit, then tap Mark Applied.",
                            category = OpportunityCategory.SCHOLARSHIP.name
                        )
                    )
                    existingKeys.add(extKey)
                    drafted++
                }
            }

            prefsStore.recordFetch(System.currentTimeMillis(), drafted)
            toast(
                if (drafted > 0) "Daily Auto-Prep drafted $drafted items into Tracker (Ready to Submit)."
                else "All top jobs & scholarships already have drafts in Tracker."
            )
            if (drafted > 0) _selectedTab.value = 2
        }
    }

    fun saveDirectoryLink(link: DirectoryLink) {
        viewModelScope.launch {
            val app = JobApplication(
                externalJobKey = "dir_${link.id}",
                jobTitle = link.title,
                schoolName = link.organization,
                location = link.region,
                workMode = if (link.region.contains("Remote", true)) WorkMode.REMOTE.name else WorkMode.ABROAD.name,
                applyUrl = link.url,
                source = "${OpportunityDirectory.totalCount} Links Directory",
                requiredCert = if (link.category == OpportunityCategory.SCHOLARSHIP) "Degree + SOP" else link.category.label,
                matchScore = if (link.isPriorityCountry) 88L else 76L,
                status = ApplicationStatus.SAVED.name,
                notes = link.notes,
                category = link.category.name
            )
            repository.saveApplication(app)
                .onSuccess { toast("Saved to Tracker") }
                .onFailure { toast("Save failed: ${it.localizedMessage}") }
        }
    }

    fun launchAiApplyForDirectoryLink(link: DirectoryLink) {
        val target = PacketTarget(
            externalJobKey = "dir_${link.id}",
            jobTitle = link.title,
            schoolName = link.organization,
            location = link.region,
            workMode = if (link.region.contains("Remote", true)) WorkMode.REMOTE else WorkMode.ABROAD,
            applyUrl = link.url,
            source = "128+ Directory",
            requiredCert = if (link.category == OpportunityCategory.SCHOLARSHIP) "Degree + SOP" else link.category.label,
            matchScore = if (link.isPriorityCountry) 88 else 76,
            description = link.notes,
            category = link.category
        )
        _selectedTab.value = 3
        generatePacketFor(target)
    }

    fun toggleConnectedTeflSite(siteId: String, siteName: String) {
        viewModelScope.launch {
            val connected = prefsStore.toggleConnectedTeflSite(siteId)
            toast(
                if (connected) "Marked $siteName as connected"
                else "Removed $siteName from connected checklist"
            )
        }
    }

    fun saveTeflSiteToTracker(site: com.example.data.TeflSiteAccount) {
        viewModelScope.launch {
            val app = JobApplication(
                externalJobKey = "tefl_${site.id}",
                jobTitle = "${site.name} (${site.modeLabel})",
                schoolName = site.name,
                location = site.region,
                workMode = if (site.modeLabel.equals("Online", ignoreCase = true)) WorkMode.REMOTE.name else WorkMode.ABROAD.name,
                applyUrl = site.url,
                source = "TEFL/TESL Hub",
                requiredCert = "TEFL / TESOL",
                matchScore = if (site.isFeatured) 92L else 82L,
                status = ApplicationStatus.SAVED.name,
                notes = "${site.authHint} • ${site.notes}",
                category = OpportunityCategory.TEACHING.name
            )
            repository.saveApplication(app)
                .onSuccess { toast("Saved ${site.name} to Tracker") }
                .onFailure { toast("Save failed: ${it.localizedMessage}") }
        }
    }

    fun draftForTeflSite(site: com.example.data.TeflSiteAccount) {
        val target = PacketTarget(
            externalJobKey = "tefl_${site.id}",
            jobTitle = "English Teacher — ${site.name} (${site.modeLabel})",
            schoolName = site.name,
            location = site.region,
            workMode = if (site.modeLabel.equals("Online", ignoreCase = true)) WorkMode.REMOTE else WorkMode.ABROAD,
            applyUrl = site.url,
            source = "TEFL/TESL Hub",
            requiredCert = "TEFL / TESOL",
            matchScore = if (site.isFeatured) 92 else 82,
            description = "${site.authHint}. ${site.notes}",
            category = OpportunityCategory.TEACHING
        )
        _selectedTab.value = 3
        generatePacketFor(target)
    }

    fun saveProfile(context: Context, profile: UserProfile, successMessage: String = "Profile saved") {
        viewModelScope.launch {
            repository.upsertProfile(profile)
                .onSuccess {
                    prefsStore.syncFromProfile(profile)
                    val fastMode = prefsStore.getSnapshot().online24x7FastMode
                    JobMatchScheduler.schedulePeriodic(
                        context = context.applicationContext,
                        intervalHours = profile.autoFetchHours,
                        enabled = fastMode || profile.alertsEnabled || profile.aiJobManagerEnabled,
                        online24x7FastMode = fastMode
                    )
                    toast(successMessage)
                }
                .onFailure { err ->
                    toast("Save failed: ${err.localizedMessage ?: "try again"}")
                }
        }
    }

    // --- CERTIFICATIONS & DOCUMENT VAULT ---
    fun syncBundledCvIfNeeded(context: Context) {
        if (bundledCvSyncAttempted) return
        val profSuccess = profileState.value as? StreamUiState.Success ?: return
        val certsSuccess = certificationsState.value as? StreamUiState.Success ?: return
        bundledCvSyncAttempted = true
        val appContext = context.applicationContext
        viewModelScope.launch {
            val prefs = prefsStore.getSnapshot()
            if (prefs.bundledCvSeeded) return@launch
            val imported = withContext(Dispatchers.IO) {
                BundledCvSeeder.ensureBundledCvImported(
                    context = appContext,
                    repository = repository,
                    currentProfile = profSuccess.data,
                    existingCerts = certsSuccess.data
                )
            }
            prefsStore.setBundledCvSeeded(true)
            if (imported) {
                toast("CV & teaching certifications loaded into local Vault.")
            }
        }
    }

    fun downloadForOfflineUse(context: Context) {
        if (_isDownloadingOffline.value) return
        val appContext = context.applicationContext
        _isDownloadingOffline.value = true
        viewModelScope.launch {
            val cvReady = withContext(Dispatchers.IO) {
                BundledCvSeeder.ensureBundledCvImported(
                    context = appContext,
                    repository = repository,
                    currentProfile = currentProfile(),
                    existingCerts = currentCerts()
                )
            }
            if (cvReady) prefsStore.setBundledCvSeeded(true)
            val cacheResult = repository.countAllLocalItems()
            cacheResult.onSuccess { count ->
                prefsStore.recordOfflineSync(System.currentTimeMillis(), count)
                toast("Offline copy verified • $count items stored on-device")
            }.onFailure { err ->
                toast("Offline check failed: ${err.localizedMessage ?: "please retry"}")
            }
            _isDownloadingOffline.value = false
        }
    }

    fun uploadCvDocument(context: Context, uri: Uri) {
        if (_cvUploadState.value.isAnalyzing) return
        val appContext = context.applicationContext
        viewModelScope.launch {
            _cvUploadState.value = CvUploadState(
                isAnalyzing = true,
                statusMessage = "Saving CV to private vault..."
            )

            val imported = withContext(Dispatchers.IO) {
                DocumentVaultHelper.importFromUri(appContext, uri)
            }.getOrElse { err ->
                _cvUploadState.value = CvUploadState(
                    errorMessage = "CV upload failed: ${err.localizedMessage ?: "could not open file"}"
                )
                toast("CV upload failed: ${err.localizedMessage}")
                return@launch
            }

            val profile = currentProfile()
            val canAnalyzeWithGemini = imported.extractedText != null ||
                DocumentVaultHelper.isMultimodalCvSupported(imported.mimeType, imported.displayName)

            val fileBytes = if (canAnalyzeWithGemini && imported.extractedText == null) {
                withContext(Dispatchers.IO) {
                    DocumentVaultHelper.readBytesForAi(appContext, imported.localPath)
                }
            } else null

            val normalizedMime = DocumentVaultHelper.normalizeMimeForAi(imported.mimeType, imported.displayName)

            if (canAnalyzeWithGemini && (fileBytes != null || !imported.extractedText.isNullOrBlank())) {
                _cvUploadState.value = CvUploadState(
                    isAnalyzing = true,
                    statusMessage = "Analyzing ${imported.displayName} with Gemini..."
                )

                aiAssistant.analyzeUploadedCv(
                    fileName = imported.displayName,
                    mimeType = normalizedMime,
                    fileBytes = fileBytes,
                    extractedText = imported.extractedText
                ).onSuccess { analysis ->
                    val mergedProfile = profile.copy(
                        fullName = analysis.fullName.ifBlank { profile.fullName },
                        currentLocation = analysis.currentLocation.ifBlank { profile.currentLocation },
                        cvFileName = imported.displayName,
                        cvSummaryText = analysis.summaryText.ifBlank { imported.extractedText.orEmpty().ifBlank { profile.cvSummaryText } },
                        yearsExperience = if (analysis.yearsExperience > 0L) analysis.yearsExperience else profile.yearsExperience,
                        hasDegree = analysis.hasDegree || profile.hasDegree,
                        teflLevel = if (analysis.teflLevel != TeflLevel.NONE) analysis.teflLevel.name else profile.teflLevel,
                        preferredRegions = analysis.preferredRegions.ifEmpty { profile.preferredRegions }
                    )
                    repository.upsertProfile(mergedProfile)

                    // Save CV record in Vault
                    repository.saveCertification(
                        Certification(
                            title = "CV / Resume",
                            issuer = analysis.headline.ifBlank { "AI-Analyzed CV" },
                            category = CertCategory.CV.name,
                            hoursCompleted = 0L,
                            documentFileName = imported.displayName,
                            documentMimeType = imported.mimeType,
                            documentSizeBytes = imported.sizeBytes,
                            localDocumentPath = imported.localPath,
                            notes = "Analyzed by Gemini • ${analysis.skills.size} skills extracted for accurate job matching.",
                            verified = true
                        )
                    )

                    // Persist newly extracted certifications (avoiding duplicates)
                    val existingTitles = currentCerts().map { it.title.trim().lowercase() }.toSet()
                    var addedCerts = 0
                    for (extracted in analysis.certifications) {
                        if (extracted.title.lowercase() !in existingTitles) {
                            repository.saveCertification(
                                Certification(
                                    title = extracted.title,
                                    issuer = extracted.issuer,
                                    category = extracted.category.name,
                                    hoursCompleted = 0L,
                                    notes = "Extracted from ${imported.displayName}.",
                                    verified = true
                                )
                            )
                            addedCerts++
                        }
                    }

                    // Immediately re-score existing matched jobs using extracted CV skills
                    val existingJobs = repository.getMatchedJobsOnce().getOrDefault(emptyList())
                    val allCerts = repository.getCertificationsOnce().getOrDefault(currentCerts())
                    if (existingJobs.isNotEmpty()) {
                        val rescored = JobFeedService.rescoreExistingJobs(
                            jobs = existingJobs,
                            profile = mergedProfile,
                            certifications = allCerts,
                            cvSkills = analysis.skills + analysis.searchKeywords
                        )
                        repository.updateJobScores(rescored)
                    }

                    _cvUploadState.value = CvUploadState(
                        isAnalyzing = false,
                        headline = analysis.headline,
                        extractedSkills = analysis.skills,
                        searchKeywords = analysis.searchKeywords,
                        statusMessage = "CV analyzed • ${analysis.skills.size} skills" +
                            (if (addedCerts > 0) " • $addedCerts certs added" else "")
                    )
                    toast("CV analyzed! ${analysis.skills.size} skills extracted for sharper matches.")

                    // Automatically kick off AI match review on top jobs when available
                    if (existingJobs.isNotEmpty() && mergedProfile.aiJobManagerEnabled) {
                        rematchJobsWithCv()
                    }
                }.onFailure { err ->
                    // Still save the file & fallback extracted text transparently so user work is preserved.
                    val fallbackProfile = profile.copy(
                        cvFileName = imported.displayName,
                        cvSummaryText = imported.extractedText ?: profile.cvSummaryText
                    )
                    repository.upsertProfile(fallbackProfile)
                    repository.saveCertification(
                        Certification(
                            title = "CV / Resume",
                            issuer = "Uploaded Document",
                            category = CertCategory.CV.name,
                            hoursCompleted = 0L,
                            documentFileName = imported.displayName,
                            documentMimeType = imported.mimeType,
                            documentSizeBytes = imported.sizeBytes,
                            localDocumentPath = imported.localPath,
                            notes = "Saved to Vault. AI parsing error: ${err.localizedMessage ?: "retry later"}",
                            verified = true
                        )
                    )
                    _cvUploadState.value = CvUploadState(
                        isAnalyzing = false,
                        errorMessage = err.localizedMessage ?: "Gemini could not analyze the CV. Saved to Vault."
                    )
                    toast("CV saved, but AI analysis failed: ${err.localizedMessage}")
                }
            } else {
                val updatedProfile = profile.copy(
                    cvFileName = imported.displayName,
                    cvSummaryText = imported.extractedText ?: profile.cvSummaryText
                )
                repository.upsertProfile(updatedProfile)
                repository.saveCertification(
                    Certification(
                        title = "CV / Resume",
                        issuer = "Uploaded Document",
                        category = CertCategory.CV.name,
                        hoursCompleted = 0L,
                        documentFileName = imported.displayName,
                        documentMimeType = imported.mimeType,
                        documentSizeBytes = imported.sizeBytes,
                        localDocumentPath = imported.localPath,
                        notes = "File saved to Vault. Upload PDF, JPG/PNG, or TXT for automatic Gemini CV parsing, or paste highlights in Vault.",
                        verified = true
                    )
                )
                _cvUploadState.value = CvUploadState(
                    isAnalyzing = false,
                    statusMessage = "Saved ${imported.displayName}. For automatic AI parsing, upload PDF, image, or TXT."
                )
                toast("CV saved (${imported.displayName}). Use PDF, JPG/PNG, or TXT for AI parsing.")
            }
        }
    }

    fun dismissCvMessage() {
        _cvUploadState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun saveCertification(
        cert: Certification,
        context: Context? = null,
        attachedUri: Uri? = null
    ) {
        viewModelScope.launch {
            var finalCert = cert
            if (context != null && attachedUri != null) {
                val imported = withContext(Dispatchers.IO) {
                    DocumentVaultHelper.importFromUri(context, attachedUri)
                }.getOrElse { err ->
                    toast("Document attach failed: ${err.localizedMessage}")
                    return@launch
                }
                finalCert = cert.copy(
                    documentFileName = imported.displayName,
                    documentMimeType = imported.mimeType,
                    documentSizeBytes = imported.sizeBytes,
                    localDocumentPath = imported.localPath
                )
            }
            repository.saveCertification(finalCert)
                .onSuccess {
                    // Auto-upgrade profile TEFL level when user adds a verified TEFL/CELTA/TESOL
                    if (finalCert.category in listOf(CertCategory.TEFL.name, CertCategory.CELTA.name, CertCategory.TESOL.name)) {
                        val inferredLevel = when {
                            finalCert.category == CertCategory.CELTA.name -> TeflLevel.CELTA
                            finalCert.category == CertCategory.TESOL.name -> TeflLevel.TESOL
                            finalCert.hoursCompleted >= 168L -> TeflLevel.LEVEL_5_168
                            finalCert.hoursCompleted >= 150L -> TeflLevel.TEFL_150
                            else -> TeflLevel.TEFL_120
                        }
                        val prof = currentProfile()
                        if (inferredLevel.rank > TeflLevel.fromRaw(prof.teflLevel).rank) {
                            repository.upsertProfile(prof.copy(teflLevel = inferredLevel.name))
                        }
                    }
                    toast("Certificate saved to vault")
                }
                .onFailure { err ->
                    toast("Save failed: ${err.localizedMessage}")
                }
        }
    }

    fun toggleCertificationVerified(cert: Certification) {
        saveCertification(cert.copy(verified = !cert.verified))
    }

    fun deleteCertification(context: Context, cert: Certification) {
        viewModelScope.launch {
            repository.deleteCertification(cert.id)
                .onSuccess {
                    if (cert.localDocumentPath.isNotBlank()) {
                        withContext(Dispatchers.IO) {
                            DocumentVaultHelper.deleteFileSafely(context.applicationContext, cert.localDocumentPath)
                        }
                    }
                    toast("Document removed")
                }
                .onFailure { toast("Remove failed: ${it.localizedMessage}") }
        }
    }

    fun clearAllLocalData(context: Context) {
        if (_isClearingData.value) return
        val appContext = context.applicationContext
        _isClearingData.value = true
        viewModelScope.launch {
            JobMatchScheduler.schedulePeriodic(appContext, 6L, false)
            val dataResult = repository.clearAllLocalData()
            if (dataResult.isFailure) {
                _isClearingData.value = false
                toast("Could not clear local data: ${dataResult.exceptionOrNull()?.localizedMessage ?: "please try again"}")
                return@launch
            }
            withContext(Dispatchers.IO) {
                DocumentVaultHelper.clearVault(appContext)
            }
            prefsStore.clearAll(keepCvDismissed = true)
            repository.upsertProfile(UserProfile(fullName = "TEFL Educator", email = ""))
            _assistantState.value = AssistantUiState()
            _isClearingData.value = false
            toast("All local data cleared.")
        }
    }

    // --- APPLICATIONS & TRACKING ---
    fun quickSaveJob(job: MatchedJob) {
        viewModelScope.launch {
            repository.markJobSeen(job.id)
            val app = JobApplication(
                externalJobKey = job.externalKey,
                jobTitle = job.title,
                schoolName = job.company,
                location = job.location,
                workMode = job.workMode,
                salaryText = job.salaryText,
                applyUrl = job.applyUrl,
                source = job.source,
                requiredCert = job.requiredCert,
                matchScore = job.matchScore,
                status = ApplicationStatus.SAVED.name,
                notes = if (job.aiReviewSummary.isNotBlank()) "Review Note: ${job.aiReviewSummary}" else "",
                category = job.category
            )
            repository.saveApplication(app)
                .onSuccess { toast("Saved to Tracker") }
                .onFailure { toast("Save failed: ${it.localizedMessage}") }
        }
    }

    fun addManualApplication(
        title: String,
        school: String,
        location: String,
        mode: WorkMode,
        salary: String,
        applyUrl: String
    ) {
        viewModelScope.launch {
            val app = JobApplication(
                jobTitle = title,
                schoolName = school,
                location = location.ifBlank { mode.label },
                workMode = mode.name,
                salaryText = salary,
                applyUrl = applyUrl,
                source = "Direct Entry",
                requiredCert = TeflLevel.fromRaw(currentProfile().teflLevel).shortLabel,
                matchScore = 80L,
                status = ApplicationStatus.SAVED.name
            )
            repository.saveApplication(app)
                .onSuccess { toast("Application added to Tracker") }
                .onFailure { toast("Failed to add: ${it.localizedMessage}") }
        }
    }

    fun updateApplicationStatus(app: JobApplication, newStatus: ApplicationStatus) {
        val dateLabel = if (newStatus == ApplicationStatus.APPLIED && app.appliedDateLabel.isBlank()) {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        } else null
        viewModelScope.launch {
            repository.updateApplicationStatus(app.id, newStatus, dateLabel)
                .onSuccess { toast("Moved to ${newStatus.label}") }
                .onFailure { toast("Update failed: ${it.localizedMessage}") }
        }
    }

    fun updateApplicationDetails(app: JobApplication) {
        viewModelScope.launch {
            repository.saveApplication(app)
                .onSuccess { toast("Application updated") }
                .onFailure { toast("Update failed: ${it.localizedMessage}") }
        }
    }

    fun deleteApplication(appId: String) {
        viewModelScope.launch {
            repository.deleteApplication(appId)
                .onSuccess { toast("Application deleted") }
                .onFailure { toast("Delete failed: ${it.localizedMessage}") }
        }
    }

    fun markJobSeen(job: MatchedJob) {
        if (job.seen) return
        viewModelScope.launch { repository.markJobSeen(job.id) }
    }

    // --- AI APPLICATION ASSISTANT ---
    fun launchAiApplyForJob(job: MatchedJob) {
        markJobSeen(job)
        val target = PacketTarget(
            externalJobKey = job.externalKey,
            matchedJobId = job.id,
            jobTitle = job.title,
            schoolName = job.company,
            location = job.location,
            workMode = WorkMode.fromRaw(job.workMode),
            salaryText = job.salaryText,
            applyUrl = job.applyUrl,
            source = job.source,
            requiredCert = job.requiredCert,
            matchScore = job.matchScore.toInt(),
            description = job.description,
            category = OpportunityCategory.fromRaw(job.category)
        )
        _selectedTab.value = 3
        generatePacketFor(target)
    }

    fun generatePacketFor(target: PacketTarget) {
        viewModelScope.launch {
            _assistantState.update {
                it.copy(
                    isGeneratingPacket = true,
                    activeTarget = target,
                    activePacket = null,
                    packetError = null
                )
            }
            aiAssistant.generateApplicationPacket(
                profile = currentProfile(),
                certifications = currentCerts(),
                jobTitle = target.jobTitle,
                schoolName = target.schoolName,
                location = target.location,
                workMode = target.workMode.label,
                jobDescription = target.description,
                category = target.category
            ).onSuccess { packet ->
                _assistantState.update {
                    it.copy(isGeneratingPacket = false, activePacket = packet)
                }
            }.onFailure { err ->
                _assistantState.update {
                    it.copy(
                        isGeneratingPacket = false,
                        packetError = err.localizedMessage ?: "Failed to generate application packet."
                    )
                }
            }
        }
    }

    fun savePacketAsApplication(markAsApplied: Boolean) {
        val target = _assistantState.value.activeTarget ?: return
        val packet = _assistantState.value.activePacket ?: return
        val status = if (markAsApplied) ApplicationStatus.APPLIED else ApplicationStatus.DRAFTING
        val dateLabel = if (markAsApplied) {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        } else ""

        viewModelScope.launch {
            val app = JobApplication(
                externalJobKey = target.externalJobKey,
                jobTitle = target.jobTitle,
                schoolName = target.schoolName,
                location = target.location,
                workMode = target.workMode.name,
                salaryText = target.salaryText,
                applyUrl = target.applyUrl,
                source = target.source,
                requiredCert = target.requiredCert,
                matchScore = packet.readinessScore.toLong(),
                status = status.name,
                coverLetter = packet.coverLetter,
                tailoredPitch = packet.tailoredPitch,
                notes = packet.fitSummary,
                appliedDateLabel = dateLabel,
                category = target.category.name
            )
            repository.saveApplication(app)
                .onSuccess {
                    if (markAsApplied && target.matchedJobId.isNotBlank()) {
                        repository.markJobApplied(target.matchedJobId)
                    }
                    toast(if (markAsApplied) "Marked as Applied & saved to Tracker!" else "Draft saved to Tracker!")
                    _selectedTab.value = 2
                }
                .onFailure { err ->
                    toast("Failed saving application: ${err.localizedMessage}")
                }
        }
    }

    fun sendCoachMessage(rawText: String) {
        val prompt = rawText.trim()
        if (prompt.isBlank() || _assistantState.value.isStreamingChat) return

        val historySnapshot = _assistantState.value.chatMessages
        val userMsg = ChatMessage(UUID.randomUUID().toString(), isUser = true, text = prompt)
        val modelId = UUID.randomUUID().toString()
        val placeholder = ChatMessage(modelId, isUser = false, text = "", isStreaming = true)

        _assistantState.update {
            it.copy(
                isStreamingChat = true,
                chatError = null,
                chatMessages = it.chatMessages + userMsg + placeholder
            )
        }

        viewModelScope.launch {
            aiAssistant.streamCoachReply(
                profile = currentProfile(),
                certifications = currentCerts(),
                topJobs = currentJobs().take(6),
                history = historySnapshot,
                userPrompt = prompt,
                onDelta = { partial ->
                    _assistantState.update { state ->
                        state.copy(
                            chatMessages = state.chatMessages.map { msg ->
                                if (msg.id == modelId) msg.copy(text = partial, isStreaming = true) else msg
                            }
                        )
                    }
                }
            ).onSuccess { full ->
                _assistantState.update { state ->
                    state.copy(
                        isStreamingChat = false,
                        chatMessages = state.chatMessages.map { msg ->
                            if (msg.id == modelId) msg.copy(text = full, isStreaming = false) else msg
                        }
                    )
                }
            }.onFailure { err ->
                _assistantState.update { state ->
                    state.copy(
                        isStreamingChat = false,
                        chatError = err.localizedMessage ?: "Assistant request failed.",
                        chatMessages = state.chatMessages.filterNot { it.id == modelId && it.text.isBlank() }
                    )
                }
            }
        }
    }

    fun clearActivePacket() {
        _assistantState.update { it.copy(activeTarget = null, activePacket = null, packetError = null) }
    }
}

```

---

## `app/src/main/java/com/example/ui/components/CvMatchCard.kt`

```kotlin
package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.ui.CvUploadState

val SUPPORTED_CV_MIME_TYPES = arrayOf(
    "application/pdf",
    "image/jpeg",
    "image/png",
    "image/webp",
    "text/plain",
    "text/csv",
    "text/markdown"
)

@Composable
fun CvMatchCard(
    profile: UserProfile,
    cvState: CvUploadState,
    hasJobs: Boolean,
    isReviewingJobs: Boolean,
    onUploadCv: (Uri) -> Unit,
    onRematchWithCv: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val cvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onUploadCv(uri)
    }

    val hasCv = profile.cvFileName.isNotBlank() || profile.cvSummaryText.isNotBlank()

    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (hasCv) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
        } else {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
        },
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("cv_match_card")
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasCv) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                ) {
                    if (cvState.isAnalyzing) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (hasCv) Icons.Rounded.Description else Icons.Rounded.FileUpload,
                            contentDescription = "CV match engine",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            cvState.isAnalyzing -> "Analyzing your CV..."
                            hasCv -> "CV Active: ${profile.cvFileName.ifBlank { "Summary Added" }}"
                            else -> "Upload CV for Accurate Matches"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            cvState.isAnalyzing -> cvState.statusMessage ?: "Extracting skills & credentials with Gemini..."
                            cvState.headline.isNotBlank() -> cvState.headline
                            hasCv -> "Gemini scores jobs & drafts letters from your CV (${profile.cvSummaryText.length} chars)"
                            else -> "PDF, image (JPG/PNG), or TXT — Gemini extracts skills automatically."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (cvState.extractedSkills.isNotEmpty() && !compact) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cvState.extractedSkills.take(7).forEach { skill ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (cvState.errorMessage != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = cvState.errorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else if (!cvState.isAnalyzing && cvState.statusMessage != null && !compact) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = cvState.statusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { cvPicker.launch(SUPPORTED_CV_MIME_TYPES) },
                    enabled = !cvState.isAnalyzing,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("card_upload_cv_button")
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (hasCv) "Replace CV" else "Upload CV",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (hasCv && hasJobs) {
                    OutlinedButton(
                        onClick = onRematchWithCv,
                        enabled = !cvState.isAnalyzing && !isReviewingJobs,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_rematch_cv_button")
                    ) {
                        if (isReviewingJobs) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isReviewingJobs) "Scoring..." else "Re-Match",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/components/DirectorySection.kt`

```kotlin
package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DirectoryLink
import com.example.data.OpportunityCategory

enum class DirectoryFilter(val label: String) {
    ALL("All"),
    SCHOLARSHIP("MS Scholarships"),
    TEACHING("Teaching"),
    CALL_CENTER("Call Center"),
    HR("HR"),
    TARGET_COUNTRIES("Top 5 Countries")
}

fun LazyListScope.directorySectionItems(
    allLinks: List<DirectoryLink>,
    filteredLinks: List<DirectoryLink>,
    activeFilter: DirectoryFilter,
    query: String,
    onFilterChange: (DirectoryFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onSaveLink: (DirectoryLink) -> Unit,
    onDraftLink: (DirectoryLink) -> Unit,
    onShowMessage: (String) -> Unit
) {
    item(key = "directory_search_header") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${allLinks.size} official HTTPS portals for MS abroad scholarships, Teaching/TEFL, Call Center, and HR — including LinkedIn searches for China, UAE, South Korea, Pakistan & UK.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search scholarships, country, LinkedIn, HR...") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = "Search directory")
                },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("directory_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DirectoryFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        DirectoryFilter.ALL -> allLinks.size
                        DirectoryFilter.SCHOLARSHIP -> allLinks.count { it.category == OpportunityCategory.SCHOLARSHIP }
                        DirectoryFilter.TEACHING -> allLinks.count { it.category == OpportunityCategory.TEACHING }
                        DirectoryFilter.CALL_CENTER -> allLinks.count { it.category == OpportunityCategory.CALL_CENTER }
                        DirectoryFilter.HR -> allLinks.count { it.category == OpportunityCategory.HR }
                        DirectoryFilter.TARGET_COUNTRIES -> allLinks.count { it.isPriorityCountry }
                    }
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text("${filter.label} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("directory_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Text(
                text = "Showing ${filteredLinks.size} of ${allLinks.size} official links",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (filteredLinks.isEmpty()) {
        item(key = "directory_empty") {
            EmptyStatePanel(
                icon = Icons.Rounded.Search,
                title = "No matching links",
                subtitle = "Try clearing your search term or switching to All categories.",
                actionLabel = "Reset Filter",
                onAction = {
                    onQueryChange("")
                    onFilterChange(DirectoryFilter.ALL)
                }
            )
        }
    } else {
        items(filteredLinks, key = { "dir_card_${it.id}" }) { link ->
            DirectoryLinkCard(
                link = link,
                onSave = { onSaveLink(link) },
                onDraft = { onDraftLink(link) },
                onShowMessage = onShowMessage
            )
        }
    }
}

@Composable
fun DirectoryLinkCard(
    link: DirectoryLink,
    onSave: () -> Unit,
    onDraft: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("directory_link_card_${link.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryPill(category = link.category)
                    if (link.isPriorityCountry) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFE1F3E8)
                        ) {
                            Text(
                                text = "Top 5",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF1F633F),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Text(
                    text = link.region,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = link.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = link.organization,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (link.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = link.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                        }.onFailure {
                            onShowMessage("Could not open browser for ${link.title}.")
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directory_open_${link.id}")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onSave,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directory_save_${link.id}")
                ) {
                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onDraft,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("directory_draft_${link.id}")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (link.category == OpportunityCategory.SCHOLARSHIP) "SOP" else "Draft",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/components/PrivacyInfoDialog.kt`

```kotlin
package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun PrivacyInfoDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(stringResource(R.string.privacy_dialog_title))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrivacySection(
                    heading = "Free & Ad-Free",
                    body = "TEFLPath is free with no sign-in required, no advertisements, and no hidden fees."
                )
                PrivacySection(
                    heading = "On-Device Local Storage",
                    body = "Your profile, certifications, saved job matches, and application tracker are stored locally on your device using a private Room database."
                )
                PrivacySection(
                    heading = "On-Device Document Vault",
                    body = "Uploaded files such as PDF certificates, degree scans, and CVs stay inside app-private storage on your device and are excluded from cloud backups."
                )
                PrivacySection(
                    heading = "Gemini AI Job Assistant",
                    body = "When you upload a CV for parsing, score job matches, draft cover letters, or chat with your personal assistant, relevant text or CV content is processed securely via Firebase AI Logic (Gemini) protected by App Check."
                )
                PrivacySection(
                    heading = "Clear Your Data Anytime",
                    body = "You can permanently wipe your local database, saved files, and preferences from Vault → Privacy & Local Data."
                )
                PrivacySection(
                    heading = "Permissions Used",
                    body = "Internet (fetching live job listings and Gemini AI requests) and optional Notifications (new match alerts). Uploads and exports use Android's zero-permission system file picker."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.privacy_dialog_close))
            }
        }
    )
}

@Composable
private fun PrivacySection(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

```

---

## `app/src/main/java/com/example/ui/components/SharedComponents.kt`

```kotlin
package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AiVerdict
import com.example.data.ApplicationStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberGoldSoft
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.StatusApplied
import com.example.ui.theme.StatusDrafting
import com.example.ui.theme.StatusInterview
import com.example.ui.theme.StatusOffer
import com.example.ui.theme.StatusRejected
import com.example.ui.theme.StatusSaved
import com.example.ui.theme.Terracotta
import com.example.ui.theme.TerracottaSoft

@Composable
fun MatchScoreRing(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp
) {
    val clamped = score.coerceIn(0, 100)
    val arcColor = when {
        clamped >= 80 -> StatusOffer
        clamped >= 60 -> DeepTeal
        clamped >= 45 -> AmberGold
        else -> Terracotta
    }
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4.5.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * (clamped / 100f),
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "$clamped%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun statusColor(status: ApplicationStatus): Color = when (status) {
    ApplicationStatus.SAVED -> StatusSaved
    ApplicationStatus.DRAFTING -> StatusDrafting
    ApplicationStatus.APPLIED -> StatusApplied
    ApplicationStatus.INTERVIEW -> StatusInterview
    ApplicationStatus.OFFER -> StatusOffer
    ApplicationStatus.REJECTED -> StatusRejected
    ApplicationStatus.WITHDRAWN -> StatusSaved
}

@Composable
fun StatusPill(
    status: ApplicationStatus,
    modifier: Modifier = Modifier
) {
    val tint = statusColor(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = tint.copy(alpha = 0.14f)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AiVerdictBadge(
    verdict: AiVerdict,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (verdict) {
        AiVerdict.STRONG_FIT -> Color(0xFFE1F3E8) to Color(0xFF1F633F)
        AiVerdict.GOOD_FIT -> Color(0xFFE3EEEA) to DeepTeal
        AiVerdict.STRETCH -> AmberGoldSoft to Color(0xFF755008)
        AiVerdict.SKIP -> TerracottaSoft to Color(0xFF8C391D)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "AI: ${verdict.label}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(28.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(onClick = onAction, shape = MaterialTheme.shapes.medium) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun CategoryPill(
    category: com.example.data.OpportunityCategory,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (category) {
        com.example.data.OpportunityCategory.TEACHING -> Color(0xFFE3EEEA) to DeepTeal
        com.example.data.OpportunityCategory.CALL_CENTER -> Color(0xFFE7EFFA) to Color(0xFF1F4E8C)
        com.example.data.OpportunityCategory.HR -> Color(0xFFF3E9F7) to Color(0xFF6A2C7D)
        com.example.data.OpportunityCategory.SCHOLARSHIP -> AmberGoldSoft to Color(0xFF755008)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

```

---

## `app/src/main/java/com/example/ui/components/TeflSitesSyncSheet.kt`

```kotlin
package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OpportunityDirectory
import com.example.data.TeflSiteAccount

private enum class SiteModeFilter(val label: String) {
    ALL("All"),
    GOOGLE("Google Sign-In"),
    ONLINE("Online"),
    IN_PERSON("In-Person")
}

private fun copyEmailToClipboard(context: Context, email: String, onMessage: (String) -> Unit) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Google Email", email))
    onMessage("Copied $email — ready to paste or use with Google Sign-In.")
}

@Composable
fun TeflSitesSyncCard(
    userEmail: String,
    connectedIds: Set<String>,
    onOpenHub: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sites = OpportunityDirectory.teflGoogleReadySites
    val connectedCount = connectedIds.count { id -> sites.any { it.id == id } }
    val displayEmail = userEmail.ifBlank { "motivationxyrik@gmail.com" }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("tefl_sites_sync_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Teacher Record & TEFL/TESL Hub",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$connectedCount of ${sites.size} authentic sites marked connected • Online & In-Person",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your Google account email",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = displayEmail,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { copyEmailToClipboard(context, displayEmail, onShowMessage) },
                        modifier = Modifier.testTag("copy_google_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy Google email",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.teacherrecord.com/"))
                            )
                        }.onFailure {
                            onShowMessage("Could not open teacherrecord.com")
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_teacher_record_button")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Teacher Record", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onOpenHub,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("open_tefl_hub_button")
                ) {
                    Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("All ${sites.size} Sites", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeflSitesSyncSheet(
    userEmail: String,
    connectedIds: Set<String>,
    onToggleConnected: (TeflSiteAccount) -> Unit,
    onSaveSite: (TeflSiteAccount) -> Unit,
    onDraftSite: (TeflSiteAccount) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val allSites = remember { OpportunityDirectory.teflGoogleReadySites }
    var filter by remember { mutableStateOf(SiteModeFilter.ALL) }
    val displayEmail = userEmail.ifBlank { "motivationxyrik@gmail.com" }

    val filteredSites = remember(allSites, filter) {
        when (filter) {
            SiteModeFilter.ALL -> allSites
            SiteModeFilter.GOOGLE -> allSites.filter { it.authHint.contains("Google", ignoreCase = true) }
            SiteModeFilter.ONLINE -> allSites.filter { it.modeLabel.contains("Online", ignoreCase = true) }
            SiteModeFilter.IN_PERSON -> allSites.filter { it.modeLabel.contains("In-Person", ignoreCase = true) }
        }
    }
    val connectedCount = connectedIds.count { id -> allSites.any { it.id == id } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Teacher Record & TEFL/TESL Sites",
                style = MaterialTheme.typography.headlineSmall
            )
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Each website runs its own Google Sign-In directly in your browser—no passwords or Google Console permissions are needed here. Tap Open & Sign In, then mark it connected to track your setup ($connectedCount/${allSites.size}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // One-tap Copy Email bar
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = displayEmail,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    OutlinedButton(
                        onClick = { copyEmailToClipboard(context, displayEmail, onShowMessage) },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.testTag("sheet_copy_email_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy Email")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SiteModeFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSites, key = { it.id }) { site ->
                    val isConnected = site.id in connectedIds
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = if (site.isFeatured) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tefl_site_card_${site.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = site.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (site.isFeatured) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = "Featured",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleConnected(site) },
                                    modifier = Modifier.testTag("toggle_connected_${site.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isConnected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (isConnected) "Marked connected" else "Mark connected",
                                        tint = if (isConnected) Color(0xFF1F633F) else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                            Text(
                                text = "${site.modeLabel} • ${site.authHint} • ${site.region}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = site.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site.url)))
                                        }.onFailure {
                                            onShowMessage("Could not open ${site.name}.")
                                        }
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.weight(1.25f)
                                ) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Open & Sign In", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = { onSaveSite(site) },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.weight(0.85f)
                                ) {
                                    Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Save", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onDraftSite(site)
                                        onDismiss()
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.weight(0.85f)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Draft", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/screens/AssistantScreen.kt`

```kotlin
package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChatMessage
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.UserProfile
import com.example.data.WorkMode
import android.net.Uri
import com.example.ui.AssistantUiState
import com.example.ui.CvUploadState
import com.example.ui.PacketTarget
import com.example.ui.components.CvMatchCard
import com.example.ui.components.MatchScoreRing

@Composable
fun AssistantScreen(
    profile: UserProfile,
    matchedJobs: List<MatchedJob>,
    state: AssistantUiState,
    cvUploadState: CvUploadState = CvUploadState(),
    isReviewingJobs: Boolean = false,
    onUploadCv: (Uri) -> Unit = {},
    onRematchWithCv: () -> Unit = {},
    onToggleAiManager: (Boolean) -> Unit,
    onToggleDailyAutoPrep: (Boolean) -> Unit = {},
    onRunDailyAutoPrep: () -> Unit = {},
    onGeneratePacket: (PacketTarget) -> Unit,
    onSavePacket: (markAsApplied: Boolean) -> Unit,
    onClearPacket: () -> Unit,
    onSendChat: (String) -> Unit,
    onGoToVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember(state.activeTarget) {
        mutableIntStateOf(0)
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_assistant_banner_1798187507020)
    } else null

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AsyncImage(
                    model = R.drawable.img_assistant_banner_1798187507020,
                    contentDescription = "AI application assistant workspace illustration",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.2f)
                        .clip(MaterialTheme.shapes.extraLarge)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gemini Job Assistant",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = if (profile.aiJobManagerEnabled) "AI CV analysis & auto-review active" else "Auto-review paused",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.aiJobManagerEnabled,
                        onCheckedChange = onToggleAiManager,
                        modifier = Modifier.testTag("assistant_ai_manager_switch")
                    )
                }
            }

            // Daily Auto-Prep Assistant card (honest automation boundary)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = if (profile.dailyAutoPrepEnabled) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (profile.dailyAutoPrepEnabled) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Daily Auto-Prep Assistant",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (profile.dailyAutoPrepEnabled) {
                                            "Runs daily • Queues ready-to-submit drafts in Tracker"
                                        } else {
                                            "Paused • Tap below to prepare drafts manually"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = profile.dailyAutoPrepEnabled,
                                onCheckedChange = onToggleDailyAutoPrep,
                                modifier = Modifier.testTag("daily_auto_prep_switch")
                            )
                        }
                        Text(
                            text = "LinkedIn, TEFL boards & scholarship portals require your login and permission to submit—so the app prepares tailored drafts daily in Tracker as Drafting (Ready to Submit). Open each official link, submit, then tap Mark Applied to keep a true record.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onRunDailyAutoPrep,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("run_daily_auto_prep_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Run Daily Auto-Prep Now")
                        }
                    }
                }
            }

            // CV context card with direct upload & AI re-match
            item {
                CvMatchCard(
                    profile = profile,
                    cvState = cvUploadState,
                    hasJobs = matchedJobs.isNotEmpty(),
                    isReviewingJobs = isReviewingJobs,
                    onUploadCv = onUploadCv,
                    onRematchWithCv = onRematchWithCv
                )
            }

            // Mode segmented control
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = modeIndex == 0,
                        onClick = { modeIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2)
                    ) { Text("Auto-Apply Packet") }
                    SegmentedButton(
                        selected = modeIndex == 1,
                        onClick = { modeIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2)
                    ) { Text("Career Coach") }
                }
            }

            if (modeIndex == 0) {
                item {
                    AutoApplyPacketSection(
                        matchedJobs = matchedJobs,
                        state = state,
                        onGeneratePacket = onGeneratePacket,
                        onSavePacket = onSavePacket,
                        onClearPacket = onClearPacket
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Tailor my CV for China, UAE & UK",
                            "Prep Teaching, Call Center & HR pitches",
                            "Draft an MS abroad scholarship SOP"
                        ).forEach { prompt ->
                            FilterChip(
                                selected = false,
                                onClick = { onSendChat(prompt) },
                                label = { Text(prompt) }
                            )
                        }
                    }
                }

                if (state.chatMessages.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("Personal Career Coach", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Powered by Gemini — grounded in your uploaded CV, credentials, and live job matches. Ask about fit, CV gaps, interviews, cover letters, or MS scholarship SOPs.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.chatMessages, key = { it.id }) { msg ->
                        ChatBubble(message = msg)
                    }
                }

                if (state.chatError != null) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.chatError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (modeIndex == 1) {
            ChatComposerBar(
                isStreaming = state.isStreamingChat,
                onSend = onSendChat
            )
        }
    }
}

@Composable
private fun AutoApplyPacketSection(
    matchedJobs: List<MatchedJob>,
    state: AssistantUiState,
    onGeneratePacket: (PacketTarget) -> Unit,
    onSavePacket: (Boolean) -> Unit,
    onClearPacket: () -> Unit
) {
    var customTitle by remember { mutableStateOf("") }
    var customSchool by remember { mutableStateOf("") }
    var customLocation by remember { mutableStateOf("Remote") }
    var customDesc by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (matchedJobs.isNotEmpty() && state.activePacket == null) {
            Text("Quick-draft from your matches", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matchedJobs.take(6).forEach { job ->
                    FilterChip(
                        selected = state.activeTarget?.externalJobKey == job.externalKey,
                        onClick = {
                            onGeneratePacket(
                                PacketTarget(
                                    externalJobKey = job.externalKey,
                                    matchedJobId = job.id,
                                    jobTitle = job.title,
                                    schoolName = job.company,
                                    location = job.location,
                                    workMode = WorkMode.fromRaw(job.workMode),
                                    salaryText = job.salaryText,
                                    applyUrl = job.applyUrl,
                                    source = job.source,
                                    requiredCert = job.requiredCert,
                                    matchScore = job.matchScore.toInt(),
                                    description = job.description,
                                    category = OpportunityCategory.fromRaw(job.category)
                                )
                            )
                        },
                        label = { Text(job.title.take(26)) }
                    )
                }
            }
        }

        if (state.isGeneratingPacket) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Tailoring application packet...", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Cross-checking your CV & TEFL certs against the role.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (state.packetError != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.packetError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        val packet = state.activePacket
        val target = state.activeTarget
        if (packet != null && target != null) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MatchScoreRing(score = packet.readinessScore, size = 56.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(target.jobTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${target.schoolName} • Readiness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(packet.fitSummary, style = MaterialTheme.typography.bodyMedium)

                    if (packet.matchedStrengths.isNotEmpty()) {
                        Text("Strengths matched", style = MaterialTheme.typography.titleSmall, color = Color(0xFF1F633F))
                        packet.matchedStrengths.forEach { s ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF1F633F),
                                    modifier = Modifier.padding(top = 2.dp).size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(s, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (packet.missingGaps.isNotEmpty()) {
                        Text("Double-check before sending", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.tertiary)
                        packet.missingGaps.forEach { g ->
                            Text("• $g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Quick Intro Pitch", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(packet.tailoredPitch, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Tailored Cover Letter", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(packet.coverLetter, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSavePacket(false) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Save Draft") }
                        Button(
                            onClick = { onSavePacket(true) },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("mark_applied_button")
                        ) { Text("Mark Applied") }
                    }
                    OutlinedButton(onClick = onClearPacket, modifier = Modifier.fillMaxWidth()) {
                        Text("Draft Another Job")
                    }
                }
            }
        } else {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Or tailor for any job posting", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Job Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customSchool,
                        onValueChange = { customSchool = it },
                        label = { Text("School / Company *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customLocation,
                        onValueChange = { customLocation = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customDesc,
                        onValueChange = { customDesc = it },
                        label = { Text("Paste key job requirements") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onGeneratePacket(
                                PacketTarget(
                                    jobTitle = customTitle.trim(),
                                    schoolName = customSchool.trim(),
                                    location = customLocation.trim().ifBlank { "Remote" },
                                    workMode = if ("remote" in customLocation.lowercase()) WorkMode.REMOTE else WorkMode.ABROAD,
                                    description = customDesc.trim()
                                )
                            )
                        },
                        enabled = customTitle.isNotBlank() && customSchool.isNotBlank() && !state.isGeneratingPacket,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_packet_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Tailored Application")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            color = if (message.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            tonalElevation = if (message.isUser) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = message.text.ifBlank { "Thinking..." },
                style = MaterialTheme.typography.bodyMedium,
                color = if (message.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun ChatComposerBar(
    isStreaming: Boolean,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Ask your job assistant anything...") },
                maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val toSend = draft
                    draft = ""
                    onSend(toSend)
                },
                enabled = draft.isNotBlank() && !isStreaming,
                modifier = Modifier.testTag("send_chat_button")
            ) {
                if (isStreaming) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/screens/DashboardScreen.kt`

```kotlin
package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.HomeScreenShortcutHelper
import com.example.data.ApplicationStatus
import com.example.data.JobApplication
import com.example.data.OpportunityCategory
import com.example.data.WorkMode
import com.example.ui.StreamUiState
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MatchScoreRing
import com.example.ui.components.StatusPill
import com.example.ui.components.statusColor
import com.example.widget.TeflPathWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    applicationsState: StreamUiState<List<JobApplication>>,
    isDownloadingOffline: Boolean = false,
    lastOfflineSyncEpochMs: Long = 0L,
    offlineItemCount: Int = 0,
    onDownloadOffline: () -> Unit = {},
    onExportReportToUri: (Uri) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onUpdateStatus: (JobApplication, ApplicationStatus) -> Unit,
    onUpdateDetails: (JobApplication) -> Unit,
    onAddManual: (title: String, school: String, location: String, mode: WorkMode, salary: String, url: String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reportSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) onExportReportToUri(uri)
    }
    var selectedFilter by remember { mutableStateOf<ApplicationStatus?>(null) }
    var editingApp by remember { mutableStateOf<JobApplication?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    val apps = (applicationsState as? StreamUiState.Success)?.data.orEmpty()
    val filtered by remember(apps, selectedFilter) {
        derivedStateOf {
            if (selectedFilter == null) apps
            else apps.filter { ApplicationStatus.fromRaw(it.status) == selectedFilter }
        }
    }

    val activeCount = remember(apps) {
        apps.count {
            ApplicationStatus.fromRaw(it.status) in listOf(
                ApplicationStatus.SAVED, ApplicationStatus.DRAFTING, ApplicationStatus.APPLIED, ApplicationStatus.INTERVIEW
            )
        }
    }
    val interviewCount = remember(apps) {
        apps.count { ApplicationStatus.fromRaw(it.status) == ApplicationStatus.INTERVIEW }
    }
    val offerCount = remember(apps) {
        apps.count { ApplicationStatus.fromRaw(it.status) == ApplicationStatus.OFFER }
    }
    val avgMatch = remember(apps) {
        if (apps.isEmpty()) 0 else (apps.sumOf { it.matchScore } / apps.size).toInt()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("add_application_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add job application")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Application Tracker",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Monitor drafts, submissions, interviews, and offers in one place.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Pipeline donut + KPI summary card
            item {
                PipelineSummaryCard(
                    apps = apps,
                    activeCount = activeCount,
                    interviewCount = interviewCount,
                    offerCount = offerCount,
                    avgMatch = avgMatch
                )
            }

            // Download for Offline Usage & Home Screen card
            item {
                OfflineDownloadCard(
                    isDownloading = isDownloadingOffline,
                    lastSyncEpochMs = lastOfflineSyncEpochMs,
                    itemCount = offlineItemCount,
                    onDownloadOffline = onDownloadOffline,
                    onExportReport = {
                        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                        reportSaver.launch("TEFLPath_Report_$stamp.txt")
                    },
                    onPinHomeScreen = {
                        HomeScreenShortcutHelper.pinToHomeScreen(
                            context = context,
                            shortcutId = "teflpath_home",
                            label = "TEFLPath",
                            openTab = "tracker"
                        ).onSuccess(onShowMessage)
                            .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable on this launcher.") }
                    },
                    onPinWidget = {
                        TeflPathWidgetProvider.requestPinWidget(context)
                            .onSuccess(onShowMessage)
                            .onFailure { onShowMessage(it.localizedMessage ?: "Add widget via Home Screen → Widgets → TEFLPath.") }
                    },
                    onDownloadApp = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/motivationxyrik-cmd/Rida/releases/latest"))
                            )
                        }.onFailure {
                            onShowMessage("Open github.com/motivationxyrik-cmd/Rida/releases/latest to download the APK.")
                        }
                    }
                )
            }

            // Status filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All (${apps.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    ApplicationStatus.entries.forEach { st ->
                        val count = apps.count { ApplicationStatus.fromRaw(it.status) == st }
                        if (count > 0 || st in listOf(ApplicationStatus.APPLIED, ApplicationStatus.INTERVIEW, ApplicationStatus.OFFER)) {
                            FilterChip(
                                selected = selectedFilter == st,
                                onClick = { selectedFilter = st },
                                label = { Text("${st.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            when (applicationsState) {
                is StreamUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is StreamUiState.Error -> {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.AssignmentTurnedIn,
                            title = "Tracker unavailable",
                            subtitle = applicationsState.message
                        )
                    }
                }
                is StreamUiState.Success -> {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.AssignmentTurnedIn,
                                title = if (apps.isEmpty()) "No applications yet" else "No entries in this stage",
                                subtitle = "Save a matched TEFL job, draft one with the AI assistant, or tap + to log a direct application.",
                                actionLabel = "Add Application",
                                onAction = { showAddSheet = true }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { app ->
                            ApplicationCard(
                                app = app,
                                onTap = { editingApp = app },
                                onAdvance = { next -> onUpdateStatus(app, next) },
                                onOpenUrl = {
                                    if (app.applyUrl.isNotBlank()) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.applyUrl)))
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    editingApp?.let { app ->
        ApplicationDetailSheet(
            app = app,
            onDismiss = { editingApp = null },
            onSave = { updated ->
                onUpdateDetails(updated)
                editingApp = null
            },
            onDelete = {
                onDelete(app.id)
                editingApp = null
            }
        )
    }

    if (showAddSheet) {
        AddManualApplicationSheet(
            onDismiss = { showAddSheet = false },
            onCreate = { title, school, location, mode, salary, url ->
                onAddManual(title, school, location, mode, salary, url)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun PipelineSummaryCard(
    apps: List<JobApplication>,
    activeCount: Int,
    interviewCount: Int,
    offerCount: Int,
    avgMatch: Int
) {
    val segments = ApplicationStatus.entries.map { status ->
        status to apps.count { ApplicationStatus.fromRaw(it.status) == status }
    }.filter { it.second > 0 }
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val total = apps.size.coerceAtLeast(1)

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val segColors = segments.map { statusColor(it.first) to it.second }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Butt)
                        if (segColors.isEmpty()) {
                            drawArc(trackColor, 0f, 360f, false, style = stroke)
                        } else {
                            var start = -90f
                            for ((color, count) in segColors) {
                                val sweep = (count.toFloat() / total.toFloat()) * 360f
                                drawArc(color, start, sweep, false, style = stroke)
                                start += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${apps.size}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Active", activeCount.toString(), Modifier.weight(1f))
                        KpiTile("Interviews", interviewCount.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Offers", offerCount.toString(), Modifier.weight(1f))
                        KpiTile("Avg Match", "$avgMatch%", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OfflineDownloadCard(
    isDownloading: Boolean,
    lastSyncEpochMs: Long,
    itemCount: Int,
    onDownloadOffline: () -> Unit,
    onExportReport: () -> Unit,
    onPinHomeScreen: () -> Unit,
    onPinWidget: () -> Unit,
    onDownloadApp: () -> Unit
) {
    val isReady = lastSyncEpochMs > 0L
    val syncLabel = if (isReady) {
        val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        "Ready offline • $itemCount items saved (${fmt.format(Date(lastSyncEpochMs))})"
    } else {
        "Save data offline, download a report file, or pin the live widget to your home screen."
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (isReady) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isReady) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Icon(
                        imageVector = if (isReady) Icons.Rounded.CloudDone else Icons.Rounded.DownloadForOffline,
                        contentDescription = null,
                        tint = if (isReady) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isReady) "Offline Mode & Downloads" else "Download & Home Screen",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = syncLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDownloadOffline,
                    enabled = !isDownloading,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("download_offline_button")
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Saving...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.DownloadForOffline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isReady) "Update Offline" else "Save Offline", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onExportReport,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Save Report", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPinHomeScreen,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_add_to_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("App Shortcut", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onPinWidget,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_pin_widget_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add Widget", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            OutlinedButton(
                onClick = onDownloadApp,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_download_apk_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Download App (APK)")
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    app: JobApplication,
    onTap: () -> Unit,
    onAdvance: (ApplicationStatus) -> Unit,
    onOpenUrl: () -> Unit
) {
    val status = ApplicationStatus.fromRaw(app.status)
    val nextStatus = when (status) {
        ApplicationStatus.SAVED -> ApplicationStatus.DRAFTING
        ApplicationStatus.DRAFTING -> ApplicationStatus.APPLIED
        ApplicationStatus.APPLIED -> ApplicationStatus.INTERVIEW
        ApplicationStatus.INTERVIEW -> ApplicationStatus.OFFER
        else -> null
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap)
            .testTag("application_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                MatchScoreRing(score = app.matchScore.toInt(), size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.jobTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.schoolName} • ${app.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(status = status)
                        CategoryPill(category = OpportunityCategory.fromRaw(app.category))
                        if (app.appliedDateLabel.isNotBlank()) {
                            Text(
                                text = app.appliedDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (app.applyUrl.isNotBlank()) {
                    IconButton(onClick = onOpenUrl) {
                        Icon(
                            Icons.Rounded.OpenInNew,
                            contentDescription = "Open posting URL",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            if (nextStatus != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (app.coverLetter.isNotBlank()) "Tailored draft attached" else "Tap to add notes or draft",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (app.applyUrl.isNotBlank() && status in listOf(ApplicationStatus.SAVED, ApplicationStatus.DRAFTING)) {
                            TextButton(
                                onClick = onOpenUrl,
                                modifier = Modifier.testTag("open_submit_button")
                            ) {
                                Text("Open & Submit")
                            }
                        }
                        TextButton(onClick = { onAdvance(nextStatus) }) {
                            Text(
                                if (status == ApplicationStatus.DRAFTING) "Mark Applied"
                                else "Move to ${nextStatus.label}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApplicationDetailSheet(
    app: JobApplication,
    onDismiss: () -> Unit,
    onSave: (JobApplication) -> Unit,
    onDelete: () -> Unit
) {
    var status by remember { mutableStateOf(ApplicationStatus.fromRaw(app.status)) }
    var notes by remember { mutableStateOf(app.notes) }
    var coverLetter by remember { mutableStateOf(app.coverLetter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.jobTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${app.schoolName} • ${app.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete application",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text("Status", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ApplicationStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Interview Prep") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = coverLetter,
                onValueChange = { coverLetter = it },
                label = { Text("Cover Letter / Tailored Draft") },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(
                            app.copy(
                                status = status.name,
                                notes = notes.trim(),
                                coverLetter = coverLetter.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddManualApplicationSheet(
    onDismiss: () -> Unit,
    onCreate: (title: String, school: String, location: String, mode: WorkMode, salary: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var school by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(WorkMode.REMOTE) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Log Application", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Role title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = school,
                onValueChange = { school = it },
                label = { Text("School / employer *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("City / Country / Remote") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(WorkMode.REMOTE, WorkMode.ABROAD, WorkMode.HYBRID).forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.label) }
                    )
                }
            }
            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                label = { Text("Salary (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Job link (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (title.isNotBlank() && school.isNotBlank()) {
                        onCreate(title, school, location, mode, salary, url)
                    }
                },
                enabled = title.isNotBlank() && school.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Tracker")
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/screens/DirectDashboardScreen.kt`

```kotlin
package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ApplicationStatus
import com.example.data.JobApplication
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.OpportunityDirectory
import com.example.data.TeflSiteAccount
import com.example.data.UserProfile
import com.example.ui.CvUploadState
import com.example.ui.FetchStatusState
import com.example.ui.components.CategoryPill
import com.example.ui.components.CvMatchCard
import com.example.ui.components.MatchScoreRing
import com.example.ui.components.StatusPill
import com.example.ui.components.TeflSitesSyncSheet
import com.example.ui.components.statusColor
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.VioletHighlight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DIRECT_APK_RELEASE_URL = "https://github.com/motivationxyrik-cmd/Rida/releases/latest"

@Composable
fun DirectDashboardScreen(
    profile: UserProfile,
    matchedJobs: List<MatchedJob>,
    applications: List<JobApplication>,
    fetchStatus: FetchStatusState,
    cvUploadState: CvUploadState = CvUploadState(),
    lastFetchEpochMs: Long,
    online24x7FastMode: Boolean,
    connectedTeflSites: Set<String>,
    onToggleOnline24x7: (Boolean) -> Unit,
    onFetchNow: () -> Unit,
    onUploadCv: (Uri) -> Unit = {},
    onRematchWithCv: () -> Unit = {},
    onRunDailyAutoPrep: () -> Unit,
    onOpenJobsTab: () -> Unit,
    onOpenTrackerTab: () -> Unit,
    onOpenAssistantTab: () -> Unit,
    onAiApplyJob: (MatchedJob) -> Unit,
    onMarkApplied: (JobApplication) -> Unit,
    onToggleConnectedSite: (TeflSiteAccount) -> Unit,
    onSaveTeflSite: (TeflSiteAccount) -> Unit,
    onDraftTeflSite: (TeflSiteAccount) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showTeflSheet by remember { mutableStateOf(false) }

    val unseenCount = remember(matchedJobs) { matchedJobs.count { !it.seen } }
    val draftingCount = remember(applications) {
        applications.count { ApplicationStatus.fromRaw(it.status) == ApplicationStatus.DRAFTING }
    }
    val appliedTotal = remember(applications) {
        applications.count {
            ApplicationStatus.fromRaw(it.status) in listOf(
                ApplicationStatus.APPLIED,
                ApplicationStatus.INTERVIEW,
                ApplicationStatus.OFFER
            )
        }
    }
    val topJobs = remember(matchedJobs) {
        matchedJobs.sortedByDescending { it.matchScore }.take(4)
    }
    val readyQueue = remember(applications) {
        applications.filter {
            ApplicationStatus.fromRaw(it.status) in listOf(ApplicationStatus.DRAFTING, ApplicationStatus.SAVED)
        }.take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Command Banner
        item(key = "dash_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        Brush.linearGradient(
                            listOf(RoyalIndigoDark, RoyalIndigo, VioletHighlight)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (online24x7FastMode) "24/7 ONLINE AUTO-SEARCH ACTIVE" else "SCHEDULED SEARCH MODE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (lastFetchEpochMs > 0L) {
                                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(lastFetchEpochMs))
                            } else "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Text(
                        text = "Career & MS Command Dashboard",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${profile.fullName} • English Teaching, Call Center, HR & MS Abroad • China, UAE, South Korea, Pakistan & UK",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onFetchNow,
                            enabled = !fetchStatus.isFetching,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("dashboard_scan_now_button")
                        ) {
                            if (fetchStatus.isFetching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Scanning...")
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Scan Live Jobs")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAssistantTab,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Assistant")
                        }
                    }
                }
            }
        }

        // Prominent CV Upload & Gemini Match Engine card
        item(key = "dash_cv_match_card") {
            CvMatchCard(
                profile = profile,
                cvState = cvUploadState,
                hasJobs = matchedJobs.isNotEmpty(),
                isReviewingJobs = fetchStatus.isReviewing,
                onUploadCv = onUploadCv,
                onRematchWithCv = onRematchWithCv
            )
        }

        // Prominent Free Direct APK Download Banner — No Google Play Store account required
        item(key = "dash_direct_apk") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("direct_apk_download_banner")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldAccent
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Free direct APK download",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free Direct APK Download",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Install directly on your Android phone — 100% free, no Google Play Store account required.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(DIRECT_APK_RELEASE_URL))
                                    )
                                }.onFailure {
                                    onShowMessage("Open $DIRECT_APK_RELEASE_URL in your phone browser.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("direct_download_free_apk_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download Free APK", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("TEFLPath APK URL", DIRECT_APK_RELEASE_URL))
                                onShowMessage("Direct APK link copied — open in any browser to install free.")
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_apk_link_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy Link", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Adaptive KPI Metrics Grid (4-across on wide screens, 2x2 on narrow screens)
        item(key = "dash_kpi_grid") {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 680.dp
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashKpiCard("Live Matches", "${matchedJobs.size}", "$unseenCount new", MaterialTheme.colorScheme.primary, Icons.Rounded.Public, Modifier.weight(1f), onOpenJobsTab)
                        DashKpiCard("Ready Drafts", "$draftingCount", "In Tracker", VioletHighlight, Icons.Rounded.AutoAwesome, Modifier.weight(1f), onOpenTrackerTab)
                        DashKpiCard("Applied", "$appliedTotal", "${applications.size} total", EmeraldAccent, Icons.Rounded.AssignmentTurnedIn, Modifier.weight(1f), onOpenTrackerTab)
                        DashKpiCard("Official Links", "${OpportunityDirectory.totalCount}", "${connectedTeflSites.size}/${OpportunityDirectory.teflGoogleReadySites.size} sites", RoyalIndigo, Icons.Rounded.Link, Modifier.weight(1f), onOpenJobsTab)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashKpiCard("Live Matches", "${matchedJobs.size}", "$unseenCount new", MaterialTheme.colorScheme.primary, Icons.Rounded.Public, Modifier.weight(1f), onOpenJobsTab)
                            DashKpiCard("Ready Drafts", "$draftingCount", "In Tracker", VioletHighlight, Icons.Rounded.AutoAwesome, Modifier.weight(1f), onOpenTrackerTab)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashKpiCard("Applied", "$appliedTotal", "${applications.size} total", EmeraldAccent, Icons.Rounded.AssignmentTurnedIn, Modifier.weight(1f), onOpenTrackerTab)
                            DashKpiCard("Official Links", "${OpportunityDirectory.totalCount}", "${connectedTeflSites.size}/${OpportunityDirectory.teflGoogleReadySites.size} sites", RoyalIndigo, Icons.Rounded.Link, Modifier.weight(1f), onOpenJobsTab)
                        }
                    }
                }
            }
        }

        // Quick Command Controls & 24/7 Switch
        item(key = "dash_quick_commands") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Quick Command Center",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (online24x7FastMode) "24/7 online background search ON (~15 min)" else "Scheduled every ${profile.autoFetchHours}h",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = online24x7FastMode,
                            onCheckedChange = onToggleOnline24x7,
                            modifier = Modifier.testTag("dash_24x7_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRunDailyAutoPrep,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_run_autoprep_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Auto-Prep", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { showTeflSheet = true },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_open_teacher_record_button")
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Teacher Record", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Pipeline Progress Bars
        item(key = "dash_pipeline") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Application Pipeline", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onOpenTrackerTab) { Text("Full Tracker") }
                    }
                    val total = applications.size.coerceAtLeast(1)
                    listOf(
                        ApplicationStatus.SAVED,
                        ApplicationStatus.DRAFTING,
                        ApplicationStatus.APPLIED,
                        ApplicationStatus.INTERVIEW,
                        ApplicationStatus.OFFER
                    ).forEach { st ->
                        val count = applications.count { ApplicationStatus.fromRaw(it.status) == st }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(72.dp)
                            )
                            LinearProgressIndicator(
                                progress = { count.toFloat() / total.toFloat() },
                                color = statusColor(st),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Responsive 2-column split: Top Matches | Ready-to-Submit Queue
        item(key = "dash_split_panels") {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 680.dp
                if (twoColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        TopMatchesPanel(
                            jobs = topJobs,
                            onViewAll = onOpenJobsTab,
                            onAiApply = onAiApplyJob,
                            modifier = Modifier.weight(1f)
                        )
                        ReadyQueuePanel(
                            apps = readyQueue,
                            onViewAll = onOpenTrackerTab,
                            onMarkApplied = onMarkApplied,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ReadyQueuePanel(
                            apps = readyQueue,
                            onViewAll = onOpenTrackerTab,
                            onMarkApplied = onMarkApplied
                        )
                        TopMatchesPanel(
                            jobs = topJobs,
                            onViewAll = onOpenJobsTab,
                            onAiApply = onAiApplyJob
                        )
                    }
                }
            }
        }
    }

    if (showTeflSheet) {
        TeflSitesSyncSheet(
            userEmail = profile.email,
            connectedIds = connectedTeflSites,
            onToggleConnected = onToggleConnectedSite,
            onSaveSite = onSaveTeflSite,
            onDraftSite = onDraftTeflSite,
            onShowMessage = onShowMessage,
            onDismiss = { showTeflSheet = false }
        )
    }
}

@Composable
private fun DashKpiCard(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun TopMatchesPanel(
    jobs: List<MatchedJob>,
    onViewAll: () -> Unit,
    onAiApply: (MatchedJob) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Matched Roles", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onViewAll) { Text("View All") }
            }
            if (jobs.isEmpty()) {
                Text(
                    text = "Tap Scan Live Jobs above to pull English Teaching, Call Center, and HR openings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                jobs.forEach { job ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MatchScoreRing(score = job.matchScore.toInt(), size = 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${job.company} • ${job.location}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                CategoryPill(category = OpportunityCategory.fromRaw(job.category))
                            }
                            TextButton(onClick = { onAiApply(job) }) { Text("Draft") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadyQueuePanel(
    apps: List<JobApplication>,
    onViewAll: () -> Unit,
    onMarkApplied: (JobApplication) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ready-to-Submit Queue", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onViewAll) { Text("Tracker") }
            }
            if (apps.isEmpty()) {
                Text(
                    text = "Tap Auto-Prep above to draft tailored applications & MS scholarship SOPs right into your queue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                apps.forEach { app ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = app.jobTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(status = ApplicationStatus.fromRaw(app.status))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryPill(category = OpportunityCategory.fromRaw(app.category))
                                Spacer(Modifier.weight(1f))
                                if (app.applyUrl.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.applyUrl)))
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open")
                                    }
                                }
                                TextButton(onClick = { onMarkApplied(app) }) {
                                    Text("Applied")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/screens/JobsScreen.kt`

```kotlin
package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.HomeScreenShortcutHelper
import com.example.core.JobNotificationHelper
import com.example.data.AiVerdict
import com.example.data.DirectoryLink
import com.example.data.JobFeedService
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.OpportunityDirectory
import com.example.data.TeflLevel
import com.example.data.TeflSiteAccount
import com.example.data.UserProfile
import com.example.data.WorkMode
import com.example.ui.CvUploadState
import com.example.ui.FetchStatusState
import com.example.ui.StreamUiState
import com.example.ui.components.AiVerdictBadge
import com.example.ui.components.CategoryPill
import com.example.ui.components.CvMatchCard
import com.example.ui.components.DirectoryFilter
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MatchScoreRing
import com.example.ui.components.TeflSitesSyncCard
import com.example.ui.components.TeflSitesSyncSheet
import com.example.ui.components.directorySectionItems
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class JobFilter(val label: String) {
    ALL("All"),
    TEACHING("Teaching"),
    CALL_CENTER("Call Center"),
    HR("HR"),
    TARGET_COUNTRIES("Top 5 Countries"),
    STRONG_FIT("Strong Fit"),
    NEW("New"),
    REMOTE("Remote"),
    ABROAD("Abroad")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    profile: UserProfile,
    jobsState: StreamUiState<List<MatchedJob>>,
    fetchStatus: FetchStatusState,
    cvUploadState: CvUploadState = CvUploadState(),
    lastFetchEpochMs: Long,
    onFetchNow: () -> Unit,
    onUploadCv: (Uri) -> Unit = {},
    onRematchWithCv: () -> Unit = {},
    onReviewPending: () -> Unit,
    onToggleAiManager: (Boolean) -> Unit,
    onToggleAutoReview: (Boolean) -> Unit,
    onSaveJob: (MatchedJob) -> Unit,
    onAiApply: (MatchedJob) -> Unit,
    onMarkSeen: (MatchedJob) -> Unit,
    onSaveDirectoryLink: (DirectoryLink) -> Unit = {},
    onDraftDirectoryLink: (DirectoryLink) -> Unit = {},
    connectedTeflSites: Set<String> = emptySet(),
    onToggleConnectedSite: (TeflSiteAccount) -> Unit = {},
    onSaveTeflSite: (TeflSiteAccount) -> Unit = {},
    onDraftTeflSite: (TeflSiteAccount) -> Unit = {},
    online24x7FastMode: Boolean = true,
    onToggleOnline24x7: (Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var viewModeIndex by remember { mutableIntStateOf(0) }
    var activeFilter by remember { mutableStateOf(JobFilter.ALL) }
    var directoryFilter by remember { mutableStateOf(DirectoryFilter.ALL) }
    var directoryQuery by remember { mutableStateOf("") }
    var showTeflSitesSheet by remember { mutableStateOf(false) }
    var inspectedJob by remember { mutableStateOf<MatchedJob?>(null) }
    var hasNotifPermission by remember {
        mutableStateOf(JobNotificationHelper.hasNotificationPermission(context))
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val allJobs = (jobsState as? StreamUiState.Success)?.data.orEmpty()
    val reviewedCount = remember(allJobs) { allJobs.count { it.aiReviewed } }
    val pendingReviewCount = remember(allJobs) { allJobs.count { !it.aiReviewed } }
    val unseenCount = remember(allJobs) { allJobs.count { !it.seen } }

    val allDirectoryLinks = remember { OpportunityDirectory.allLinks }
    val filteredDirectoryLinks by remember(allDirectoryLinks, directoryFilter, directoryQuery) {
        derivedStateOf {
            val q = directoryQuery.trim().lowercase(Locale.US)
            allDirectoryLinks.filter { link ->
                val matchesCat = when (directoryFilter) {
                    DirectoryFilter.ALL -> true
                    DirectoryFilter.SCHOLARSHIP -> link.category == OpportunityCategory.SCHOLARSHIP
                    DirectoryFilter.TEACHING -> link.category == OpportunityCategory.TEACHING
                    DirectoryFilter.CALL_CENTER -> link.category == OpportunityCategory.CALL_CENTER
                    DirectoryFilter.HR -> link.category == OpportunityCategory.HR
                    DirectoryFilter.TARGET_COUNTRIES -> link.isPriorityCountry
                }
                val matchesQuery = q.isEmpty() ||
                    link.title.lowercase(Locale.US).contains(q) ||
                    link.organization.lowercase(Locale.US).contains(q) ||
                    link.region.lowercase(Locale.US).contains(q) ||
                    link.notes.lowercase(Locale.US).contains(q) ||
                    link.category.label.lowercase(Locale.US).contains(q)
                matchesCat && matchesQuery
            }
        }
    }

    val filteredJobs by remember(allJobs, activeFilter) {
        derivedStateOf {
            when (activeFilter) {
                JobFilter.ALL -> allJobs
                JobFilter.TEACHING -> allJobs.filter {
                    OpportunityCategory.fromRaw(it.category) == OpportunityCategory.TEACHING
                }
                JobFilter.CALL_CENTER -> allJobs.filter {
                    OpportunityCategory.fromRaw(it.category) == OpportunityCategory.CALL_CENTER
                }
                JobFilter.HR -> allJobs.filter {
                    OpportunityCategory.fromRaw(it.category) == OpportunityCategory.HR
                }
                JobFilter.TARGET_COUNTRIES -> allJobs.filter {
                    JobFeedService.detectTargetCountry(it.title, it.location, it.description) != null
                }
                JobFilter.STRONG_FIT -> allJobs.filter {
                    AiVerdict.fromRaw(it.aiVerdict) == AiVerdict.STRONG_FIT || it.matchScore >= 80L
                }
                JobFilter.NEW -> allJobs.filter { !it.seen }
                JobFilter.REMOTE -> allJobs.filter { it.workMode == WorkMode.REMOTE.name }
                JobFilter.ABROAD -> allJobs.filter { it.workMode != WorkMode.REMOTE.name }
            }
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jobs_header_1798187506629)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Editorial header banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
            ) {
                AsyncImage(
                    model = R.drawable.img_jobs_header_1798187506629,
                    contentDescription = "TEFL global job horizon banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE01E2775),
                                    Color(0xB33B4CCA),
                                    Color(0x667C3AED)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${TeflLevel.fromRaw(profile.teflLevel).shortLabel} • $unseenCount New Matches",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Matched Jobs & MS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    val updatedLabel = if (lastFetchEpochMs > 0L) {
                        val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                        "Teaching, Call Center, HR & MS • ${fmt.format(Date(lastFetchEpochMs))}"
                    } else {
                        "English Teaching, Call Center, HR & MS • China, UAE, Korea, PK, UK"
                    }
                    Text(
                        text = updatedLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onFetchNow,
                            enabled = !fetchStatus.isFetching && !fetchStatus.isReviewing,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0E9F6E),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("fetch_jobs_button")
                        ) {
                            if (fetchStatus.isFetching || fetchStatus.isReviewing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (fetchStatus.isReviewing) "Reviewing..." else "Scanning...")
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.fetch_jobs_now))
                            }
                        }
                        Button(
                            onClick = {
                                HomeScreenShortcutHelper.pinToHomeScreen(
                                    context = context,
                                    shortcutId = "teflpath_home",
                                    label = "TEFLPath",
                                    openTab = "jobs"
                                ).onSuccess(onShowMessage)
                                    .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable on this launcher.") }
                            },
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("jobs_add_to_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddToHomeScreen,
                                contentDescription = stringResource(R.string.add_to_home_screen),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.add_to_home_short),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Prominent CV Upload / Re-match bar right inside Jobs feed
        item(key = "jobs_cv_match_card") {
            CvMatchCard(
                profile = profile,
                cvState = cvUploadState,
                hasJobs = allJobs.isNotEmpty(),
                isReviewingJobs = fetchStatus.isReviewing,
                onUploadCv = onUploadCv,
                onRematchWithCv = onRematchWithCv,
                compact = true
            )
        }

        // Switcher between Live Matches and 128 Official Directory Links
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = viewModeIndex == 0,
                    onClick = { viewModeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("jobs_tab_live")
                ) {
                    Text("Live Matches (${allJobs.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = viewModeIndex == 1,
                    onClick = { viewModeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("jobs_tab_directory")
                ) {
                    Text("${OpportunityDirectory.totalCount} Links", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Featured Teacher Record & Authentic TEFL/TESL Sites Hub
        item(key = "jobs_tefl_sites_hub") {
            TeflSitesSyncCard(
                userEmail = profile.email,
                connectedIds = connectedTeflSites,
                onOpenHub = { showTeflSitesSheet = true },
                onShowMessage = onShowMessage
            )
        }

        if (viewModeIndex == 1) {
            directorySectionItems(
                allLinks = allDirectoryLinks,
                filteredLinks = filteredDirectoryLinks,
                activeFilter = directoryFilter,
                query = directoryQuery,
                onFilterChange = { directoryFilter = it },
                onQueryChange = { directoryQuery = it },
                onSaveLink = onSaveDirectoryLink,
                onDraftLink = onDraftDirectoryLink,
                onShowMessage = onShowMessage
            )
        } else {
        // AI Job Manager Automation Control Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (profile.aiJobManagerEnabled) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (profile.aiJobManagerEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "AI Job Manager",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (profile.aiJobManagerEnabled) {
                                        "Active • $reviewedCount reviewed, $pendingReviewCount pending"
                                    } else {
                                        "Paused • Manual job review only"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = profile.aiJobManagerEnabled,
                            onCheckedChange = onToggleAiManager,
                            modifier = Modifier.testTag("ai_job_manager_switch")
                        )
                    }

                    AnimatedVisibility(visible = profile.aiJobManagerEnabled) {
                        Column {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Auto-review newly published jobs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = profile.autoReviewEnabled,
                                        onCheckedChange = onToggleAutoReview,
                                        modifier = Modifier.testTag("auto_review_switch")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "24/7 Online Auto-Search (~15 min)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (online24x7FastMode) {
                                            "Active • Auto-scans & prepares drafts whenever online"
                                        } else {
                                            "Using ${profile.autoFetchHours}h background schedule"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = online24x7FastMode,
                                    onCheckedChange = onToggleOnline24x7,
                                    modifier = Modifier.testTag("online_24x7_switch")
                                )
                            }
                            if (pendingReviewCount > 0) {
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onReviewPending,
                                    enabled = !fetchStatus.isReviewing && !fetchStatus.isFetching,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("review_pending_jobs_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Quick-Review $pendingReviewCount Unreviewed Jobs")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fetch status or error feedback
        if (fetchStatus.errorMessage != null || fetchStatus.lastMessage != null) {
            item {
                val isError = fetchStatus.errorMessage != null
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = fetchStatus.errorMessage ?: fetchStatus.lastMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Notification permission prompt on Android 13+
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Get alerts for new TEFL matches",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Allow notifications when high-fit jobs arrive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(
                            onClick = {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            modifier = Modifier.testTag("enable_notifications_button")
                        ) {
                            Text("Allow")
                        }
                    }
                }
            }
        }

        // Filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JobFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("job_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Feed states
        when (jobsState) {
            is StreamUiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is StreamUiState.Error -> {
                item {
                    EmptyStatePanel(
                        icon = Icons.Rounded.WorkOutline,
                        title = "Couldn't load matches",
                        subtitle = jobsState.message,
                        actionLabel = "Retry Sync",
                        onAction = onFetchNow
                    )
                }
            }
            is StreamUiState.Success -> {
                if (filteredJobs.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Public,
                            title = if (allJobs.isEmpty()) "Ready to scan TEFL boards" else "No jobs match this filter",
                            subtitle = if (allJobs.isEmpty()) {
                                "Tap Fetch Matches to pull live remote & international English teaching roles scored against your ${TeflLevel.fromRaw(profile.teflLevel).shortLabel}."
                            } else {
                                "Try switching filters or fetching fresh listings."
                            },
                            actionLabel = stringResource(R.string.fetch_jobs_now),
                            onAction = onFetchNow
                        )
                    }
                } else {
                    items(filteredJobs, key = { it.id.ifBlank { it.externalKey } }) { job ->
                        JobMatchCard(
                            job = job,
                            onTap = {
                                onMarkSeen(job)
                                inspectedJob = job
                            },
                            onSave = { onSaveJob(job) },
                            onAiApply = { onAiApply(job) },
                            onOpenExternal = {
                                if (job.applyUrl.isNotBlank()) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.applyUrl)))
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        }
    }

    if (showTeflSitesSheet) {
        TeflSitesSyncSheet(
            userEmail = profile.email,
            connectedIds = connectedTeflSites,
            onToggleConnected = onToggleConnectedSite,
            onSaveSite = onSaveTeflSite,
            onDraftSite = onDraftTeflSite,
            onShowMessage = onShowMessage,
            onDismiss = { showTeflSitesSheet = false }
        )
    }

    inspectedJob?.let { job ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedJob = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MatchScoreRing(score = job.matchScore.toInt(), size = 56.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(job.title, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${job.company} • ${job.location}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        CategoryPill(category = OpportunityCategory.fromRaw(job.category))
                    }
                }
                Spacer(Modifier.height(12.dp))
                val verdict = AiVerdict.fromRaw(job.aiVerdict)
                if (job.aiReviewed && verdict != null) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            AiVerdictBadge(verdict = verdict)
                            if (job.aiReviewSummary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = job.aiReviewSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Text(
                    text = job.description.ifBlank { "No full description provided by the job board." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSaveJob(job)
                            inspectedJob = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Job")
                    }
                    Button(
                        onClick = {
                            onAiApply(job)
                            inspectedJob = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Apply")
                    }
                }
            }
        }
    }
}

@Composable
private fun JobMatchCard(
    job: MatchedJob,
    onTap: () -> Unit,
    onSave: () -> Unit,
    onAiApply: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val verdict = AiVerdict.fromRaw(job.aiVerdict)
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (!job.seen) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap)
            .testTag("matched_job_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                MatchScoreRing(score = job.matchScore.toInt())
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!job.seen) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${job.company} • ${job.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryPill(category = OpportunityCategory.fromRaw(job.category))
                        Text(
                            text = listOfNotNull(
                                WorkMode.fromRaw(job.workMode).label,
                                job.salaryText.takeIf { it.isNotBlank() },
                                job.source.takeIf { it.isNotBlank() }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (job.applyUrl.isNotBlank()) {
                    IconButton(onClick = onOpenExternal) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = "Open job posting",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (job.aiReviewed && verdict != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiVerdictBadge(verdict = verdict)
                            if (job.aiPriorityRank > 0L) {
                                Text(
                                    text = "Priority ${job.aiPriorityRank}/100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (job.aiReviewSummary.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = job.aiReviewSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else if (job.matchReasons.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    job.matchReasons.take(3).forEach { reason ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (job.applied) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE1F3E8),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF1F633F),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Applied",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF1F633F)
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onSave,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save")
                    }
                    Button(
                        onClick = onAiApply,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("ai_apply_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Apply")
                    }
                }
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/screens/ProfileScreen.kt`

```kotlin
package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.DocumentVaultHelper
import com.example.core.HomeScreenShortcutHelper
import com.example.core.OfflineExportHelper
import com.example.data.CertCategory
import com.example.data.Certification
import com.example.data.TeflLevel
import com.example.data.TeflSiteAccount
import com.example.data.UserProfile
import com.example.data.WorkMode
import com.example.ui.CvUploadState
import com.example.ui.StreamUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PrivacyInfoDialog
import com.example.ui.components.SUPPORTED_CV_MIME_TYPES
import com.example.ui.components.TeflSitesSyncCard
import com.example.ui.components.TeflSitesSyncSheet
import com.example.widget.TeflPathWidgetProvider
import kotlin.math.roundToLong

private val RegionOptions = listOf("China", "UAE", "South Korea", "Pakistan", "UK", "Remote", "East Asia", "Southeast Asia", "Europe", "Middle East", "Latin America")
private val IntervalOptions = listOf(1L, 6L, 12L, 24L)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    certificationsState: StreamUiState<List<Certification>>,
    cvUploadState: CvUploadState = CvUploadState(),
    onSaveProfile: (UserProfile) -> Unit,
    onUploadCv: (Uri) -> Unit,
    onSaveCertification: (Certification, Uri?) -> Unit,
    onToggleVerified: (Certification) -> Unit,
    onDeleteCertification: (Certification) -> Unit,
    onShowMessage: (String) -> Unit = {},
    connectedTeflSites: Set<String> = emptySet(),
    onToggleConnectedSite: (TeflSiteAccount) -> Unit = {},
    onSaveTeflSite: (TeflSiteAccount) -> Unit = {},
    onDraftTeflSite: (TeflSiteAccount) -> Unit = {},
    online24x7FastMode: Boolean = true,
    onToggleOnline24x7: (Boolean) -> Unit = {},
    isClearingData: Boolean = false,
    onClearAllData: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddCertSheet by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showTeflSitesSheet by remember { mutableStateOf(false) }

    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var location by remember(profile.currentLocation) { mutableStateOf(profile.currentLocation) }
    var passport by remember(profile.passportCountry) { mutableStateOf(profile.passportCountry) }
    var cvSummary by remember(profile.cvSummaryText) { mutableStateOf(profile.cvSummaryText) }
    var teflLevel by remember(profile.teflLevel) { mutableStateOf(TeflLevel.fromRaw(profile.teflLevel)) }
    var preferredMode by remember(profile.preferredMode) { mutableStateOf(WorkMode.fromRaw(profile.preferredMode)) }
    var selectedRegions by remember(profile.preferredRegions) { mutableStateOf(profile.preferredRegions.toSet()) }
    var hasDegree by remember(profile.hasDegree) { mutableStateOf(profile.hasDegree) }
    var yearsExp by remember(profile.yearsExperience) { mutableLongStateOf(profile.yearsExperience) }
    var alertsEnabled by remember(profile.alertsEnabled) { mutableStateOf(profile.alertsEnabled) }
    var aiManagerEnabled by remember(profile.aiJobManagerEnabled) { mutableStateOf(profile.aiJobManagerEnabled) }
    var autoReviewEnabled by remember(profile.autoReviewEnabled) { mutableStateOf(profile.autoReviewEnabled) }
    var dailyAutoPrep by remember(profile.dailyAutoPrepEnabled) { mutableStateOf(profile.dailyAutoPrepEnabled) }
    var fetchHours by remember(profile.autoFetchHours) { mutableLongStateOf(profile.autoFetchHours) }
    var minScore by remember(profile.minMatchScore) { mutableLongStateOf(profile.minMatchScore) }

    val cvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onUploadCv(uri)
    }

    val certs = (certificationsState as? StreamUiState.Success)?.data.orEmpty()
    val latestCvCert = remember(certs) {
        certs.firstOrNull { it.category == CertCategory.CV.name && it.localDocumentPath.isNotBlank() }
    }
    val cvDownloader = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val path = latestCvCert?.localDocumentPath.orEmpty()
        if (destUri != null && path.isNotBlank()) {
            OfflineExportHelper.copyVaultFileToUri(context, path, destUri)
                .onSuccess { onShowMessage("CV PDF downloaded to your device.") }
                .onFailure { onShowMessage(it.localizedMessage ?: "Could not save CV PDF.") }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account header card
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (profile.fullName.firstOrNull() ?: 'T').uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName.ifBlank { "TEFL Educator" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${TeflLevel.fromRaw(profile.teflLevel).label} • ${certs.size} docs • Local Vault",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Teacher Record & TEFL/TESL Sites Hub
        item(key = "profile_tefl_sites_hub") {
            TeflSitesSyncCard(
                userEmail = profile.email,
                connectedIds = connectedTeflSites,
                onOpenHub = { showTeflSitesSheet = true },
                onShowMessage = onShowMessage
            )
        }

        // Automation & AI Job Manager controls
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Automation & Alerts", style = MaterialTheme.typography.titleMedium)

                    ToggleRow(
                        title = "AI Job Manager",
                        subtitle = "Automatically review & prioritize newly published matches",
                        checked = aiManagerEnabled,
                        onCheckedChange = { aiManagerEnabled = it }
                    )
                    ToggleRow(
                        title = "Auto-Review New Posts",
                        subtitle = "Run fast AI fit checks right after each job fetch",
                        checked = autoReviewEnabled && aiManagerEnabled,
                        enabled = aiManagerEnabled,
                        onCheckedChange = { autoReviewEnabled = it }
                    )
                    ToggleRow(
                        title = "Daily Auto-Prep Assistant",
                        subtitle = "Prepare ready-to-submit drafts for top jobs & MS scholarships daily",
                        checked = dailyAutoPrep,
                        onCheckedChange = { dailyAutoPrep = it }
                    )
                    ToggleRow(
                        title = "24/7 Online Auto-Search (~15 min)",
                        subtitle = "Runs continuously in the background whenever connected to internet (OS minimum interval)",
                        checked = online24x7FastMode,
                        onCheckedChange = onToggleOnline24x7
                    )
                    ToggleRow(
                        title = "Push Match Alerts",
                        subtitle = "Notify when jobs exceed your minimum match score",
                        checked = alertsEnabled,
                        onCheckedChange = { alertsEnabled = it }
                    )

                    Text("Auto-fetch interval", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IntervalOptions.forEach { hrs ->
                            FilterChip(
                                selected = fetchHours == hrs,
                                onClick = { fetchHours = hrs },
                                label = { Text("${hrs}h") }
                            )
                        }
                    }

                    Text(
                        "Minimum alert match score: ${minScore}%",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = minScore.toFloat(),
                        onValueChange = { minScore = it.roundToLong() },
                        valueRange = 35f..90f
                    )
                }
            }
        }

        // CV Upload & Summary for AI assistant
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CV / Resume for Gemini Matching", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = when {
                                    cvUploadState.isAnalyzing -> cvUploadState.statusMessage ?: "Analyzing with Gemini..."
                                    profile.cvFileName.isNotBlank() -> profile.cvFileName
                                    else -> "Upload PDF, JPG/PNG, or TXT CV"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { cvPicker.launch(SUPPORTED_CV_MIME_TYPES) },
                            enabled = !cvUploadState.isAnalyzing,
                            modifier = Modifier.testTag("upload_cv_button")
                        ) {
                            if (cvUploadState.isAnalyzing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (cvUploadState.isAnalyzing) "Analyzing" else stringResource(R.string.upload_cv))
                        }
                    }
                    if (cvUploadState.errorMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cvUploadState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else if (!cvUploadState.isAnalyzing && cvUploadState.statusMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cvUploadState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (latestCvCert != null) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = latestCvCert.documentFileName.ifBlank { profile.cvFileName },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Attached • ${DocumentVaultHelper.formatSize(latestCvCert.documentSizeBytes)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val fileName = latestCvCert.documentFileName.ifBlank { "CV_Rida_Qureshi.pdf" }
                                            cvDownloader.launch(fileName)
                                        },
                                        modifier = Modifier.testTag("download_cv_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FileDownload,
                                            contentDescription = "Download CV PDF",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            DocumentVaultHelper.openVaultDocument(
                                                context = context,
                                                localPath = latestCvCert.localDocumentPath,
                                                mimeType = latestCvCert.documentMimeType.ifBlank { "application/pdf" }
                                            ).onFailure { err ->
                                                onShowMessage(err.localizedMessage ?: "No PDF viewer available.")
                                            }
                                        },
                                        modifier = Modifier.testTag("view_cv_button")
                                    ) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open")
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = cvSummary,
                        onValueChange = { cvSummary = it },
                        label = { Text("CV highlights used for AI cover letters & reviews") },
                        placeholder = { Text("e.g., BA English, 168h Level 5 TEFL, 2 yrs teaching teens online...") },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Educator profile & TEFL credentials preferences
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("TEFL Profile & Preferences", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Current Location") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = passport,
                            onValueChange = { passport = it },
                            label = { Text("Passport") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Highest TEFL Certification", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeflLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = teflLevel == lvl,
                                onClick = { teflLevel = lvl },
                                label = { Text(lvl.shortLabel) }
                            )
                        }
                    }

                    Text("Work Mode Preference", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WorkMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferredMode == mode,
                                onClick = { preferredMode = mode },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    Text("Preferred Regions", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RegionOptions.forEach { region ->
                            val selected = region in selectedRegions
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedRegions = if (selected) selectedRegions - region else selectedRegions + region
                                },
                                label = { Text(region) }
                            )
                        }
                    }

                    ToggleRow(
                        title = "Bachelor's Degree or Higher",
                        subtitle = "Boosts match score for visa-sponsored school roles",
                        checked = hasDegree,
                        onCheckedChange = { hasDegree = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Years Teaching Experience", style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { yearsExp = (yearsExp - 1L).coerceAtLeast(0L) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease years")
                            }
                            Text(
                                text = "$yearsExp yrs",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = { yearsExp = (yearsExp + 1L).coerceAtMost(60L) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase years")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                profile.copy(
                                    fullName = fullName.trim().ifBlank { "TEFL Educator" },
                                    currentLocation = location.trim(),
                                    passportCountry = passport.trim(),
                                    cvSummaryText = cvSummary.trim(),
                                    teflLevel = teflLevel.name,
                                    preferredMode = preferredMode.name,
                                    preferredRegions = selectedRegions.toList().ifEmpty { listOf("Remote") },
                                    hasDegree = hasDegree,
                                    yearsExperience = yearsExp,
                                    alertsEnabled = alertsEnabled,
                                    aiJobManagerEnabled = aiManagerEnabled,
                                    autoReviewEnabled = autoReviewEnabled,
                                    dailyAutoPrepEnabled = dailyAutoPrep,
                                    autoFetchHours = fetchHours,
                                    minMatchScore = minScore
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button")
                    ) {
                        Text("Save Profile & Automation")
                    }
                }
            }
        }

        // Add to Home Screen & Quick Shortcuts
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddToHomeScreen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Home Screen Shortcut", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Pin TEFLPath directly to your home screen for one-tap access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = {
                            HomeScreenShortcutHelper.pinToHomeScreen(
                                context = context,
                                shortcutId = "teflpath_home",
                                label = "TEFLPath",
                                openTab = "jobs"
                            ).onSuccess(onShowMessage)
                                .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable on this launcher.") }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_to_home_screen_button")
                    ) {
                        Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add App to Home Screen")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                HomeScreenShortcutHelper.pinToHomeScreen(
                                    context = context,
                                    shortcutId = "teflpath_jobs",
                                    label = "TEFL Jobs",
                                    openTab = "jobs"
                                ).onSuccess(onShowMessage)
                                    .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable.") }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Jobs Shortcut")
                        }
                        OutlinedButton(
                            onClick = {
                                HomeScreenShortcutHelper.pinToHomeScreen(
                                    context = context,
                                    shortcutId = "teflpath_ai",
                                    label = "AI Manager",
                                    openTab = "assistant"
                                ).onSuccess(onShowMessage)
                                    .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable.") }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("AI Shortcut")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            TeflPathWidgetProvider.requestPinWidget(context)
                                .onSuccess(onShowMessage)
                                .onFailure { onShowMessage(it.localizedMessage ?: "Add widget via Home Screen → Widgets → TEFLPath.") }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_pin_widget_button")
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pin Live Home Screen Widget")
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/motivationxyrik-cmd/Rida/releases/latest")
                                    )
                                )
                            }.onFailure {
                                onShowMessage("Open github.com/motivationxyrik-cmd/Rida/releases/latest to download the APK.")
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_download_apk_button")
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.download_app_apk))
                    }
                }
            }
        }

        // Certification & Document Vault Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Certifications & Vault", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Certificates, degrees, background checks & passport docs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddCertSheet = true },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.testTag("add_certificate_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Upload")
                }
            }
        }

        if (certs.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.School,
                    title = "Your credential vault is empty",
                    subtitle = "Upload your TEFL certificate, university degree, or passport scan to keep applications fast and organized.",
                    actionLabel = stringResource(R.string.upload_document),
                    onAction = { showAddCertSheet = true }
                )
            }
        } else {
            items(certs, key = { it.id }) { cert ->
                CertificationCard(
                    cert = cert,
                    onToggleVerified = { onToggleVerified(cert) },
                    onDelete = { onDeleteCertification(cert) }
                )
            }
        }

        // Privacy, Free App Info & Local Data Reset (Play policy compliance)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Privacy & Local Data", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "TEFLPath is 100% free, ad-free, and requires no sign-in. All data stays on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_info_button")
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.privacy_dialog_title))
                    }
                    OutlinedButton(
                        onClick = { showClearDataDialog = true },
                        enabled = !isClearingData,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clear_data_button")
                    ) {
                        if (isClearingData) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Clearing data...")
                        } else {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.clear_data_label))
                        }
                    }
                }
            }
        }
    }

    if (showAddCertSheet) {
        AddCertificationSheet(
            onDismiss = { showAddCertSheet = false },
            onSave = { cert, uri ->
                onSaveCertification(cert, uri)
                showAddCertSheet = false
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyInfoDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showTeflSitesSheet) {
        TeflSitesSyncSheet(
            userEmail = profile.email,
            connectedIds = connectedTeflSites,
            onToggleConnected = onToggleConnectedSite,
            onSaveSite = onSaveTeflSite,
            onDraftSite = onDraftTeflSite,
            onShowMessage = onShowMessage,
            onDismiss = { showTeflSitesSheet = false }
        )
    }

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(stringResource(R.string.clear_data_confirm_title)) },
            text = { Text(stringResource(R.string.clear_data_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDataDialog = false
                        onClearAllData()
                    },
                    modifier = Modifier.testTag("confirm_clear_data_button")
                ) {
                    Text(
                        text = stringResource(R.string.clear_data_confirm_button),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun CertificationCard(
    cert: Certification,
    onToggleVerified: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = if (cert.category == CertCategory.CV.name) Icons.Rounded.Description else Icons.Rounded.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cert.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = listOfNotNull(
                        CertCategory.fromRaw(cert.category).label,
                        cert.issuer.takeIf { it.isNotBlank() },
                        cert.hoursCompleted.takeIf { it > 0L }?.let { "${it}h" }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (cert.documentFileName.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AttachFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${cert.documentFileName} (${DocumentVaultHelper.formatSize(cert.documentSizeBytes)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            IconButton(onClick = onToggleVerified) {
                Icon(
                    imageVector = if (cert.verified) Icons.Rounded.Verified else Icons.Rounded.CheckCircle,
                    contentDescription = if (cert.verified) "Verified certificate" else "Mark verified",
                    tint = if (cert.verified) Color(0xFF1F633F) else MaterialTheme.colorScheme.outline
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete document",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCertificationSheet(
    onDismiss: () -> Unit,
    onSave: (Certification, Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var issuer by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CertCategory.TEFL) }
    var credentialId by remember { mutableStateOf("") }
    var hoursText by remember { mutableStateOf("120") }
    var issueDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }

    val docLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) attachedUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Upload Certificate or Document", style = MaterialTheme.typography.headlineSmall)

            OutlinedButton(
                onClick = {
                    docLauncher.launch(
                        arrayOf(
                            "application/pdf",
                            "image/*",
                            "text/plain",
                            "application/msword",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (attachedUri != null) "Document selected (tap to change)" else "Attach PDF, Image, or DOCX")
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CertCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Certificate / Document Title *") },
                placeholder = { Text("e.g., Level 5 TEFL Diploma") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = issuer,
                onValueChange = { issuer = it },
                label = { Text("Issuer / University") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Hours") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    label = { Text("Issue Date (YYYY-MM)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
            }
            OutlinedTextField(
                value = credentialId,
                onValueChange = { credentialId = it },
                label = { Text("Credential / License ID (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val cert = Certification(
                        title = title.trim(),
                        issuer = issuer.trim(),
                        category = category.name,
                        credentialId = credentialId.trim(),
                        hoursCompleted = hoursText.toLongOrNull()?.coerceIn(0L, 5000L) ?: 0L,
                        issueDate = issueDate.trim(),
                        notes = notes.trim(),
                        verified = attachedUri != null
                    )
                    onSave(cert, attachedUri)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_certificate_button")
            ) {
                Text("Save to Vault")
            }
        }
    }
}

```

---

## `app/src/main/java/com/example/ui/theme/Color.kt`

```kotlin
package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary brand — Electric Royal Indigo (Command Dashboard theme)
val RoyalIndigo = Color(0xFF3B4CCA)
val RoyalIndigoLight = Color(0xFF6373E6)
val RoyalIndigoDark = Color(0xFF1E2775)
val IndigoTint = Color(0xFFE6E9FA)
val IndigoContainerDark = Color(0xFF232C66)

// Accent — Electric Emerald (Direct Download & Active Success)
val EmeraldAccent = Color(0xFF0E9F6E)
val EmeraldSoft = Color(0xFFDEF7EC)
val EmeraldDark = Color(0xFF065F46)

// Tertiary — Sunset Violet (Scholarships & 24/7 Auto Mode)
val VioletHighlight = Color(0xFF7C3AED)
val VioletSoft = Color(0xFFEDE9FE)

// Kept aliases so existing shared components inherit the new theme seamlessly
val DeepTeal = RoyalIndigo
val DeepTealLight = RoyalIndigoLight
val DeepTealDark = RoyalIndigoDark
val SageTint = IndigoTint
val SageContainerDark = IndigoContainerDark

val Terracotta = EmeraldAccent
val TerracottaSoft = EmeraldSoft
val TerracottaDark = EmeraldDark

val AmberGold = VioletHighlight
val AmberGoldSoft = VioletSoft

// Neutrals — Cool Slate Canvas (Crisp Dashboard Look)
val IvoryCanvas = Color(0xFFF3F5FA)
val IvorySurface = Color(0xFFFFFFFF)
val IvoryVariant = Color(0xFFE8ECF5)
val OutlineWarm = Color(0xFFCED5E5)
val SlateInk = Color(0xFF14182B)
val MutedSlate = Color(0xFF56607A)

// Dark Neutrals — Midnight Obsidian Dashboard
val NightCanvas = Color(0xFF0B0E1A)
val NightSurface = Color(0xFF13182B)
val NightVariant = Color(0xFF1C233D)
val NightOutline = Color(0xFF2E385C)
val NightInk = Color(0xFFEEF1FA)
val NightMuted = Color(0xFF9EA8C7)

// Status Semantics
val StatusSaved = Color(0xFF64748B)
val StatusDrafting = Color(0xFF7C3AED)
val StatusApplied = Color(0xFF2563EB)
val StatusInterview = Color(0xFFD97706)
val StatusOffer = Color(0xFF0E9F6E)
val StatusRejected = Color(0xFFDC2626)
val ErrorCrimson = Color(0xFFDC2626)

```

---

## `app/src/main/java/com/example/ui/theme/Theme.kt`

```kotlin
package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = IndigoTint,
    onPrimaryContainer = RoyalIndigoDark,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = EmeraldDark,
    tertiary = VioletHighlight,
    onTertiary = Color.White,
    tertiaryContainer = VioletSoft,
    onTertiaryContainer = Color(0xFF4C1D95),
    background = IvoryCanvas,
    onBackground = SlateInk,
    surface = IvorySurface,
    onSurface = SlateInk,
    surfaceVariant = IvoryVariant,
    onSurfaceVariant = MutedSlate,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE1E6F2),
    error = ErrorCrimson,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF9AA6FF),
    onPrimary = RoyalIndigoDark,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = Color(0xFFE0E4FF),
    secondary = Color(0xFF5ED6A5),
    onSecondary = Color(0xFF043826),
    secondaryContainer = Color(0xFF0C523B),
    onSecondaryContainer = EmeraldSoft,
    tertiary = Color(0xFFC4B5FD),
    onTertiary = Color(0xFF2E1065),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = VioletSoft,
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightVariant,
    onSurfaceVariant = NightMuted,
    outline = NightOutline,
    outlineVariant = Color(0xFF232B4A),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF550C0C)
)

// Crisper, structured command dashboard shapes
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun TEFLPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

```

---

## `app/src/main/java/com/example/ui/theme/Type.kt`

```kotlin
package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val FrauncesFontFamily = FontFamily(
    Font(R.font.fraunces, FontWeight.Normal),
    Font(R.font.fraunces, FontWeight.Medium),
    Font(R.font.fraunces, FontWeight.SemiBold),
    Font(R.font.fraunces, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.25).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

```

---

## `app/src/main/java/com/example/widget/TeflPathWidgetProvider.kt`

```kotlin
package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class TeflPathWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context))
        }
    }

    companion object {
        private const val PREFS_NAME = "teflpath_widget_state"
        private const val KEY_MATCHED = "matched_count"
        private const val KEY_UNSEEN = "unseen_count"
        private const val KEY_APPS = "apps_count"
        private const val KEY_AI_ON = "ai_on"

        fun updateSnapshot(
            context: Context,
            matchedCount: Int,
            unseenCount: Int,
            appsCount: Int,
            aiManagerOn: Boolean
        ) {
            val appContext = context.applicationContext
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_MATCHED, matchedCount)
                .putInt(KEY_UNSEEN, unseenCount)
                .putInt(KEY_APPS, appsCount)
                .putBoolean(KEY_AI_ON, aiManagerOn)
                .apply()

            refreshAll(appContext)
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, TeflPathWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                val views = buildRemoteViews(context)
                for (id in ids) {
                    manager.updateAppWidget(id, views)
                }
            }
        }

        fun requestPinWidget(context: Context): Result<String> = runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                error("Add the TEFLPath widget from your home screen's Widgets menu.")
            }
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) {
                error("Your launcher does not support pinning widgets directly. Long-press your home screen → Widgets → TEFLPath.")
            }
            val component = ComponentName(context, TeflPathWidgetProvider::class.java)
            val accepted = manager.requestPinAppWidget(component, null, null)
            if (!accepted) {
                error("Could not pin widget. Long-press your home screen → Widgets → TEFLPath.")
            }
            "Follow the launcher prompt to place the TEFLPath widget on your home screen."
        }

        private fun buildRemoteViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val matched = prefs.getInt(KEY_MATCHED, 0)
            val unseen = prefs.getInt(KEY_UNSEEN, 0)
            val apps = prefs.getInt(KEY_APPS, 0)
            val aiOn = prefs.getBoolean(KEY_AI_ON, true)

            return RemoteViews(context.packageName, R.layout.widget_teflpath).apply {
                setTextViewText(R.id.widget_jobs_count, matched.toString())
                setTextViewText(R.id.widget_new_count, unseen.toString())
                setTextViewText(R.id.widget_apps_count, apps.toString())
                setTextViewText(R.id.widget_ai_badge, if (aiOn) "AI ON" else "AI OFF")

                setOnClickPendingIntent(R.id.widget_root, createTabIntent(context, "jobs", 100))
                setOnClickPendingIntent(R.id.widget_btn_jobs, createTabIntent(context, "jobs", 101))
                setOnClickPendingIntent(R.id.widget_btn_tracker, createTabIntent(context, "tracker", 102))
                setOnClickPendingIntent(R.id.widget_btn_ai, createTabIntent(context, "assistant", 103))
            }
        }

        private fun createTabIntent(context: Context, tab: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_tab", tab)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}

```
