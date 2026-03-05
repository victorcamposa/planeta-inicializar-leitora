plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "br.com.billingpay.openreader"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "br.com.billingpay.openreader"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(files("libs/vlibinterface-1.4.9.jar"))
    compileOnly(files("libs/vlib-2.4.1.jar"))
    compileOnly(files("libs/mlib-3.6.3.jar"))
    implementation(files("libs/cbd_1_0_4_0.jar"))

    // Arquivos AAR
    implementation(files("libs/mlib_release_1_2_0_1.aar"))
    implementation(files("libs/rlib_release_3_0_0_0.aar"))

    // Na rlib 3.0.0.0 passamos usar esse driver open source (MIT),
    // se usar a rlib anterior não é necessário esse import
    implementation("com.github.mik3y:usb-serial-for-android:3.8.1")

    implementation(files("libs/vlibservice_release_1_9_1_3.aar"))

    implementation("net.java.dev.jna:jna:5.18.1@aar")
}