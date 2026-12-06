plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.paulfvt.vocabtoeic"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.paulfvt.vocabtoeic"
        minSdk = 26
        targetSdk = 36
        // À augmenter à chaque version publiée : Android refuse une mise à jour dont le versionCode n'est pas plus grand.
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // Signature de la version publique ajoutée en phase 8 ; d'ici là, clé de debug pour tester la release.
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = true
            // Retire aussi les ressources inutilisées de l'APK final.
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Les schémas exportés servent aussi aux tests de migration instrumentés.
    sourceSets {
        getByName("androidTest").assets.directories.add("$projectDir/schemas")
    }

    buildFeatures {
        compose = true
        // Génère BuildConfig.VERSION_NAME, affiché dans « À propos ».
        buildConfig = true
    }
}

room {
    // Schémas exportés et versionnés dans Git : indispensables pour écrire et tester les migrations.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    // MigrationTestHelper : ouvre une base dans un ancien schéma pour tester chaque migration.
    androidTestImplementation(libs.androidx.room.testing)
}
