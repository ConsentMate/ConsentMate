// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

// AGP's Unified Test Platform brings Netty 4.1.x into build/test-only
// configurations through grpc-netty. Keep those tooling configurations on
// the patched 4.1 line. This rule does not add Netty to the app runtime and
// intentionally leaves any future Netty 4.2.x dependency untouched.
allprojects {
  configurations.configureEach {
    resolutionStrategy.eachDependency {
      if (requested.group == "io.netty" && requested.version?.startsWith("4.1.") == true) {
        useVersion("4.1.136.Final")
        because("Patch vulnerable Netty 4.1.x transitive dependencies used by Android build/test tooling")
      }
    }
  }
}
