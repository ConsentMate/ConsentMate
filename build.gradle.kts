// Keep vulnerable Netty transitives in Android Gradle Plugin / UTP build tooling
// on the patched 4.1 line. These dependencies are build-time only and are not
// packaged into the ConsentMate APK/AAB.
buildscript {
  configurations.classpath {
    resolutionStrategy.force(
      "io.netty:netty-buffer:4.1.136.Final",
      "io.netty:netty-codec:4.1.136.Final",
      "io.netty:netty-codec-http:4.1.136.Final",
      "io.netty:netty-codec-http2:4.1.136.Final",
      "io.netty:netty-codec-socks:4.1.136.Final",
      "io.netty:netty-common:4.1.136.Final",
      "io.netty:netty-handler:4.1.136.Final",
      "io.netty:netty-handler-proxy:4.1.136.Final",
      "io.netty:netty-resolver:4.1.136.Final",
      "io.netty:netty-transport:4.1.136.Final",
      "io.netty:netty-transport-native-unix-common:4.1.136.Final"
    )
  }
}

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}
