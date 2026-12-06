plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // plugin KSP imprescindible para procesar las anotaciones de Room
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.samara.lume"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.lume"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // … las que trae la plantilla, sin tocarlas …
    debugImplementation(libs.androidx.compose.ui.tooling)

    // - Dependencias añadidas a mano para Percha -
    // Room: runtime (la librería), ktx (soporte de corrutinas y Flow) y
    // compiler, que se usa con ksp( .) porque solo trabaja al compilar.
    val roomVersion = "2.8.5"
    implementation("androidx.room:room-runtime:${roomVersion}")
    implementation("androidx.room:room-ktx:${roomVersion}")
    ksp("androidx.room:room-compiler:$roomVersion")

    // ViewModel en Compose: viewModel() para pedir el ViewModel y
    // collectAsStateWithLifecycle() para observar sus datos desde la pantalla
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")

    // Navegación entre pantallas (NavHost, composable, rememberNavController)
    // (sin versión en los iconos: la pone el BOM de Compose)
    implementation("androidx.navigation:navigation-compose:2.10.2")
    // Iconos extra de Material (percha, sol, corazón, nube sin conexión...)
    implementation("androidx.compose.material:material-icons-extended")

    // Coil: dibuja imágenes a partir de una dirección (la foto de la prenda)
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")

    // Retrofit: peticiones HTTP a la API de Open-Meteo.
    // converter-gson: convierte el JSON de la respuesta en objetos Kotlin.
    val retrofitVersion = "2.11.0"
    implementation("com.squareup.retrofit2:retrofit:$retrofitVersion")
    implementation("com.squareup.retrofit2:converter-gson:$retrofitVersion")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}