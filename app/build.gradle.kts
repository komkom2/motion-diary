plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)

    id("com.google.gms.google-services")
}

val appName = "MotionDiary"

android {
    namespace = "com.kom2.motiondiary"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.kom2.motiondiary"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField(
            "String",
            "MONTHLY_REFLECTION_BASE_URL",
            "\"https://generatemonthlyreflection-iocg5bis3q-an.a.run.app\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            resValue("string", "app_name", "【dev】$appName")
        }

        create("staging") {
            initWith(getByName("debug"))
            matchingFallbacks += listOf("debug")

            resValue("string", "app_name", "【stag】$appName")
        }

        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            resValue("string", "app_name", appName)
        }

//        release {
//            isMinifyEnabled = false
//            proguardFiles(
//                getDefaultProguardFile("proguard-android-optimize.txt"),
//                "proguard-rules.pro"
//            )
//        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
/**
 * アプリで使用しているライブラリ依存関係の定義
 *
 * build.gradle (Module: app) の dependencies ブロック
 * 各ライブラリを追加してアプリで利用できるようにしている
 */
dependencies {

    // Kotlin向けAndroid基本拡張ライブラリ（便利な拡張関数など）
    implementation(libs.androidx.core.ktx)

    // Lifecycle（アプリのライフサイクル管理）
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // ComposeをActivityで使用するためのライブラリ
    implementation(libs.androidx.activity.compose)

    // ComposeのBOM（バージョンをまとめて管理する仕組み）
    implementation(platform(libs.androidx.compose.bom))

    // Compose UI基本ライブラリ
    implementation(libs.androidx.compose.ui)

    // Composeのグラフィック機能
    implementation(libs.androidx.compose.ui.graphics)

    // Composeのプレビュー機能（Android Studioプレビュー用）
    implementation(libs.androidx.compose.ui.tooling.preview)

    // Material3デザインコンポーネント
    implementation(libs.androidx.compose.material3)

    // Material Icons（拡張アイコンセット）
    implementation(libs.androidx.compose.material.icons.extended)

    // Room データベース本体
    implementation(libs.androidx.room.runtime)

    // RoomのKotlin拡張（Coroutine / Flow対応）
    implementation(libs.androidx.room.ktx)

    // Material3 UIコンポーネント
    implementation(libs.androidx.material3)

    // Composeの基本レイアウト・UIコンポーネント
    implementation(libs.androidx.compose.foundation)

    // Roomのコード生成（KSP使用）
    ksp(libs.androidx.room.compiler)

    // DataStore（設定データの保存）
    implementation(libs.androidx.datastore.preferences)

    // Compose Navigation（画面遷移管理）
    implementation(libs.androidx.navigation.compose)

    // ComposeでViewModelを扱うためのライブラリ
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // Retrofit HTTPクライアント
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.gson)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // ---------- テスト関連 ----------

    // 単体テスト（JUnit）
    testImplementation(libs.junit)

    // Androidテスト用JUnit
    androidTestImplementation(libs.androidx.junit)

    // UIテスト（Espresso）
    androidTestImplementation(libs.androidx.espresso.core)

    // Composeテスト用BOM
    androidTestImplementation(platform(libs.androidx.compose.bom))

    // Compose UIテスト
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // ---------- デバッグ用 ----------

    // Composeツール（レイアウト確認など）
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Composeテスト用マニフェスト
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}