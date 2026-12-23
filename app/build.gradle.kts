plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
    id("com.google.protobuf")
}

android {
    namespace = "com.android.launcher3"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.voltage.launcher3"
        minSdk = 30
        targetSdk = 36
        versionCode = 17000
        versionName = "17.0-standalone"

        buildConfigField("boolean", "IS_STUDIO_BUILD", "false")
        buildConfigField("boolean", "USE_QUICKSPACE_VIEW", "true")
        buildConfigField("boolean", "IS_DEBUG_DEVICE", "false")
        buildConfigField("boolean", "WIDGETS_ENABLED", "true")
        buildConfigField("boolean", "NOTIFICATION_DOTS_ENABLED", "true")
    }

    buildFeatures {
        buildConfig = true
        compose = true
        aidl = true
    }

    signingConfigs {
        getByName("debug") {
            // Standard debug signing for easy universal installation
        }
        create("release") {
            // Falls back to debug keystore if no release keystore env vars are provided
            val ksPath = System.getenv("KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank() && file(ksPath).exists()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            } else {
                initWith(getByName("debug"))
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
        }
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "../proguard.flags",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = false
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-Xjvm-default=all",
            "-opt-in=kotlin.RequiresOptIn",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
        )
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("src/main/AndroidManifest.xml")

            java.setSrcDirs(
                listOf(
                    "../src",
                    "../src_no_quickstep",
                    "../src_plugins",
                    "../shared/src",
                    "../dagger/src",
                    "../modules/concurrent/src",
                    "../modules/widgetpicker/src",
                    "../modules/appfunctions/src",
                    "../standalone/sysui-libs/iconloaderlib/src",
                    "../standalone/sysui-libs/animationlib/src",
                    "../standalone/sysui-libs/msdllib/src",
                    "../standalone/generated-flags",
                    "../standalone/compat-src",
                )
            )

            res.setSrcDirs(
                listOf(
                    "../standalone/compat-res",
                    "../standalone/sysui-libs/iconloaderlib/res",
                    "../standalone/sysui-libs/animationlib/res",
                    "../modules/widgetpicker/res",
                    "../res",
                )
            )

            // Protobuf sources (use quickstep/protos_overrides matching Launcher3ResLib)
            java.srcDir("${layout.buildDirectory.get()}/generated/source/proto/main/java")
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
            )
        }
    }
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.5"
    }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("java") {
                    option("lite")
                }
            }
        }
    }
}

dependencies {
    implementation(fileTree(mapOf("dir" to "../libs", "include" to listOf("*.jar"))))

    // Protobuf Lite
    implementation("com.google.protobuf:protobuf-javalite:3.25.5")

    // Core AndroidX
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("androidx.core:core:1.15.0")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-animation:1.0.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity:1.10.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.fragment:fragment:1.8.6")
    implementation("androidx.fragment:fragment-ktx:1.8.6")
    implementation("androidx.preference:preference:1.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.3.0")
    implementation("androidx.dynamicanimation:dynamicanimation:1.1.0")
    implementation("androidx.slice:slice-view:1.0.0")
    implementation("androidx.slice:slice-core:1.0.0")
    implementation("androidx.window:window:1.3.0")
    implementation("androidx.lifecycle:lifecycle-common-java8:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")

    // Material Design
    implementation("com.google.android.material:material:1.12.0")

    // Coroutines & Guava
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.google.guava:guava:33.3.1-android")
    implementation("com.google.code.findbugs:jsr305:3.0.2")

    // Compose (with Material3 Expressive support, compatible with compileSdk 36 / AGP 8.9)
    val composeBom = platform("androidx.compose:compose-bom:2025.09.00")
    implementation(composeBom)
    implementation("androidx.compose.runtime:runtime")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.foundation:foundation-layout")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3:1.4.0-alpha14")
    implementation("androidx.graphics:graphics-shapes:1.1.0")
    implementation("androidx.navigation:navigation-compose:2.8.9")

    // Dagger 2
    implementation("com.google.dagger:dagger:2.56.2")
    implementation("javax.inject:javax.inject:1")
    kapt("com.google.dagger:dagger-compiler:2.56.2")
}

kapt {
    correctErrorTypes = true
    useBuildCache = true
}
