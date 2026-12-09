import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.niuma_clock"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.niuma_clock"
        minSdk = 24
        targetSdk = 35

        // Version code schema:
        // "1.2.3"          -> 1020300
        versionCode = 1010000
        versionName = "1.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    applicationVariants.all {
        outputs.all {
            if (this is com.android.build.gradle.internal.api.BaseVariantOutputImpl) {
                outputFileName =
                    "${name}_niumaClock_v${versionName}_${versionCode}_${releaseTime()}.apk"
            }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes.add("META-INF/androidx.emoji2_emoji2.version")
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    // 导航栏
    implementation(libs.androidx.material)
    implementation(libs.androidx.navigation.compose)
    // Android 12+ SplashScreen API 设置冷启动页面
    implementation(libs.androidx.core.splashscreen)
    // mmkv
    implementation(libs.mmkv.static)
    // wheelPicker
    implementation(libs.wheelpickercompose)
    // 网络请求与 JSON 解析
    implementation(libs.okhttp)
    implementation(libs.gson)
    // 协程
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

fun releaseTime(): String {
    return SimpleDateFormat("yyyyMMdd").apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())
}
