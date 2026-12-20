import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "org.cortex.terminal"
    compileSdk = 35

    ndkVersion = "26.1.10909125"

    defaultConfig {
        applicationId = "com.ubuntu.lts"
        minSdk = 24
        // Target Android 15 (API 35) so Android / Play Protect installs cleanly without legacy
        // privacy warnings. Writable rootfs binaries (app_data_file) execute via libcortex-exec.so
        // in nativeLibraryDir (apk_data_file), which holds execute_no_trans under targetSdk >= 29.
        targetSdk = 35
        // Ubuntu LTS is a new app identity (com.ubuntu.lts), so its version starts at 1.0.x.
        // Increase versionCode for every release: Android only installs a newer code.
        versionCode = 3
        versionName = "1.0.2"
        // UbuntuOnDeviceTest (app/src/androidTest), on Firebase Test Lab
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        externalNativeBuild {
            cmake {
                arguments("-DANDROID_STL=none")
                cFlags("-std=c11", "-Wall", "-O3")
            }
        }
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    splits {
        abi {
            isEnable = true
            reset()
            // One release APK, for 64-bit ARM (which is also the only architecture OpenCode has).
            include("arm64-v8a")
            isUniversalApk = false
        }
    }

    androidResources {
        // zst: the bootstrap archive, read by the native extractor as it is
        noCompress += listOf("gz", "tgz", "gpg", "zst")
    }

    // Release signing: this app is self-distributed, so the keystore and its passwords live in
    // signing/ (they are committed on purpose). The environment can still override them in CI.
    val keystorePropertiesFile = rootProject.file("signing/keystore.properties")
    fun keystoreValue(name: String): String? {
        if (!keystorePropertiesFile.exists()) return null
        return keystorePropertiesFile.readLines()
            .firstOrNull { it.startsWith("$name=") }
            ?.substringAfter('=')
            ?.takeIf { it.isNotBlank() }
    }
    fun signingValue(envName: String, propertyName: String): String? =
        System.getenv(envName)?.takeIf { it.isNotBlank() } ?: keystoreValue(propertyName)

    val releaseStorePath = signingValue("RELEASE_STORE_FILE", "storeFile")
    val releaseStorePassword = signingValue("RELEASE_STORE_PASSWORD", "storePassword")
    val releaseKeyAlias = signingValue("RELEASE_KEY_ALIAS", "keyAlias")
    val releaseKeyPassword = signingValue("RELEASE_KEY_PASSWORD", "keyPassword")
    val resolvedCustomKeystore = releaseStorePath?.let { path ->
        rootProject.file(path).takeIf { it.exists() } ?: file(path).takeIf { it.exists() }
    }
    val hasReleaseSigning = resolvedCustomKeystore != null &&
        !releaseStorePassword.isNullOrEmpty() &&
        !releaseKeyAlias.isNullOrEmpty() &&
        !releaseKeyPassword.isNullOrEmpty()

    val isReleaseTaskRequested = gradle.startParameter.taskNames.any { taskName ->
        taskName.contains("Release", ignoreCase = true) &&
            (taskName.contains("assemble", ignoreCase = true) ||
                taskName.contains("bundle", ignoreCase = true) ||
                taskName.contains("package", ignoreCase = true))
    }
    if (isReleaseTaskRequested && !hasReleaseSigning) {
        throw GradleException(
            "Release build requires the release signing environment variables (RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD)."
        )
    }

    signingConfigs {
        create("release") {
            if (hasReleaseSigning) {
                storeFile = resolvedCustomKeystore
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                storeType = "PKCS12"
            } else {
                initWith(getByName("debug"))
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
            // Robolectric tests (BootstrapManagerFlowTest) read the app's assets
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                // Avoid Maven Central 429 rate-limiting on CI runners when Robolectric downloads android-all jars
                it.systemProperty(
                    "robolectric.dependency.repo.url",
                    System.getProperty("robolectric.dependency.repo.url")
                        ?: "https://maven-central.storage-download.googleapis.com/maven2"
                )
                // The assertion's message in CI's log, not only in the HTML report
                it.testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            }
        }
    }

    lint {
        checkReleaseBuilds = true
        abortOnError = true
        disable.addAll(listOf("ExpiredTargetSdkVersion"))
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.junit)
}
