import com.android.build.api.variant.FilterConfiguration
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.detekt)
}

val localProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.canRead()) {
    keystorePropertiesFile.inputStream().use { stream ->
        keystoreProperties.load(stream)
    }
}

android {
    namespace = "app.grapheneos.deskclock"
    compileSdk = 37
    compileSdkMinor = 1

    val isNightly = false
    val baseVersion = "1.1.1"
    val baseCode = 1_01_01_00

    defaultConfig {
        // not official!
        applicationId = "app.grapheneos.deskclock"
        minSdk = 37
        targetSdk = 37
        versionCode = if (isNightly) baseCode + 50 else baseCode
        versionName = if (isNightly) "$baseVersion-nightly" else baseVersion

        ndk {
            if (project.hasProperty("ABI_FILTER")) {
                abiFilters.add(project.property("ABI_FILTER") as String)
            } else {
                abiFilters.addAll(listOf("armeabi-v7a", "arm64-v8a", "x86_64"))
            }
        }
    }

    val storePath = keystoreProperties.getProperty("storeFile")
        ?: System.getenv("KEYSTORE_FILE")
        ?: "android-keystore.jks"
    val storePasswordVal = keystoreProperties.getProperty("storePassword")
        ?: System.getenv("RELEASE_KEYSTORE_PASSWORD")
    val keyAliasVal = keystoreProperties.getProperty("keyAlias")
        ?: System.getenv("RELEASE_KEY_ALIAS")
    val keyPasswordVal = keystoreProperties.getProperty("keyPassword")
        ?: System.getenv("RELEASE_KEY_PASSWORD")

    val keystoreFile = rootProject.file(storePath)

    signingConfigs {
        create("release") {
            storeFile = keystoreFile
            storePassword = storePasswordVal
            keyAlias = keyAliasVal
            keyPassword = keyPasswordVal
            enableV4Signing = true
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            versionNameSuffix = "-debug"
            signingConfig = signingConfigs.getByName("release")
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
            optimization {
                enable = true
            }
        }

        installation {
            enableBaselineProfile = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val versionName = output.versionName.orNull ?: "version"
            val versionCode = output.versionCode.orNull ?: "version"
            val abiName = output.filters.find {
                it.filterType == FilterConfiguration.FilterType.ABI
            }?.identifier ?: "universal"
            val fileName = "DeskClock-$versionName-$versionCode-${abiName}-${variant.name}.apk"
            output.outputFileName.set(fileName)
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

detekt {
    parallel = true
    buildUponDefaultConfig = true
    autoCorrect = true
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(platform(libs.koin.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.bundles.compose)
    implementation(libs.bundles.koin)
    implementation(libs.bundles.material)
    implementation(libs.bundles.navigation)
    implementation(libs.bundles.room)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.test.junit.jupiter)
    testRuntimeOnly(libs.test.junit.platform.launcher)

    ksp(libs.androidx.room.compiler)
    detektPlugins(libs.bundles.detekt)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.bundles.compose.debug)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
