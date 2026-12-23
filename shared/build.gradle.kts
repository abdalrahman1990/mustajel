import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
  jvm {
    compilerOptions {
      jvmTarget.set(JvmTarget.JVM_11)
    }
  }

  // iOS targets exported as MostajelShared.framework when built on macOS / Xcode
  listOf(
    iosArm64(),
    iosSimulatorArm64(),
  ).forEach { iosTarget ->
    iosTarget.binaries.framework {
      baseName = "MostajelShared"
      isStatic = true
    }
  }

  sourceSets {
    commonMain.dependencies {
      // Pure Kotlin stdlib only in this initial KMP foundation layer
    }
    commonTest.dependencies {
      implementation(kotlin("test"))
    }
    jvmTest.dependencies {
      implementation(libs.junit)
    }
  }
}
