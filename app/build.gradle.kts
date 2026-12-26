plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
}

// AI Studio may supply the repository-root debug.keystore. GitHub's hosted
// CodeQL autobuild runners do not have that local file, so create a disposable
// debug-only key under build/ when it is absent. Never generate or substitute
// a production upload key here.
val repositoryDebugKeystore = file("${rootDir}/debug.keystore")
val generatedDebugKeystore = layout.buildDirectory
  .file("generated/debug-signing/debug.keystore")
  .get()
  .asFile
val debugKeystoreForBuild = if (repositoryDebugKeystore.isFile) {
  repositoryDebugKeystore
} else {
  if (!generatedDebugKeystore.isFile) {
    generatedDebugKeystore.parentFile.mkdirs()
    val keytoolName = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) {
      "keytool.exe"
    } else {
      "keytool"
    }
    val keytool = File(System.getProperty("java.home"), "bin/$keytoolName")
    check(keytool.isFile) {
      "JDK keytool was not found at ${keytool.absolutePath}; cannot create disposable debug signing key"
    }
    val process = ProcessBuilder(
      keytool.absolutePath,
      "-genkeypair",
      "-keystore", generatedDebugKeystore.absolutePath,
      "-storepass", "android",
      "-alias", "androiddebugkey",
      "-keypass", "android",
      "-dname", "CN=Android Debug,O=Android,C=US",
      "-keyalg", "RSA",
      "-keysize", "2048",
      "-validity", "10000",
      "-noprompt"
    ).redirectErrorStream(true).start()
    val keytoolOutput = process.inputStream.bufferedReader().use { it.readText() }
    val exitCode = process.waitFor()
    check(exitCode == 0 && generatedDebugKeystore.isFile) {
      "Unable to create disposable debug signing key (exit=$exitCode): $keytoolOutput"
    }
  }
  generatedDebugKeystore
}

android {
  namespace = "com.example"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.consentmate.app"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      // Production signing uses the dedicated GitHub Actions secrets. The legacy
      // environment names remain as a fallback for disposable CI validation only.
      val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
        ?: System.getenv("KEYSTORE_PATH")
        ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
        ?: System.getenv("STORE_PASSWORD")
      keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: "upload"
      keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        ?: System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = debugKeystoreForBuild
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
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

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in in the future if needed.
// Guava 28.1-android arrives only through the Compose UI test dependency
// chain. Force a patched JRE release for test/build configurations; no Guava
// implementation is added to the production runtime by this constraint.
configurations.configureEach {
  resolutionStrategy.force("com.google.guava:guava:33.4.8-jre")
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.camera.camera2)
  implementation(libs.androidx.camera.core)
  implementation(libs.androidx.camera.lifecycle)
  implementation(libs.androidx.camera.view)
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
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.mlkit.face.detection)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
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
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}


tasks.withType<Test>().configureEach {
  // Robolectric downloads large instrumented Android SDK jars at test runtime.
  // Maven Central can rate-limit these downloads (HTTP 429); use Google's
  // read-only Maven Central mirror for the runtime artifacts instead.
  systemProperty(
    "robolectric.dependency.repo.url",
    "https://maven-central.storage-download.googleapis.com/maven2"
  )
  testLogging {
    events("failed")
    exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    showExceptions = true
    showCauses = true
    showStackTraces = true
  }
}
