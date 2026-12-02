import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

// Versionado centralizado en version.properties (SemVer + versionCode determinístico).
// Fórmula: MAJOR * 1_000_000 + MINOR * 10_000 + PATCH * 100 + build
// (ej. 1.0.0 build 0 -> 1000000; garantiza crecimiento monótono por versión/build).
val versionProps = Properties().apply {
    val versionFile = rootProject.file("version.properties")
    require(versionFile.exists()) { "Falta version.properties en la raíz del proyecto." }
    versionFile.inputStream().use { load(it) }
}
val versionMajor = versionProps.getProperty("VERSION_MAJOR").trim().toInt()
val versionMinor = versionProps.getProperty("VERSION_MINOR").trim().toInt()
val versionPatch = versionProps.getProperty("VERSION_PATCH").trim().toInt()
val versionBuild = versionProps.getProperty("VERSION_BUILD", "0").trim().toInt()
require(versionMajor >= 0 && versionMinor in 0..99 && versionPatch in 0..99 && versionBuild in 0..99) {
    "version.properties fuera de rango para la fórmula determinística de versionCode."
}
val appVersionName = "$versionMajor.$versionMinor.$versionPatch"
val appVersionCode =
    versionMajor * 1_000_000 + versionMinor * 10_000 + versionPatch * 100 + versionBuild

val keystoreProperties = Properties().apply {
    val keystoreFile = rootProject.file("keystore.properties")
    if (keystoreFile.exists()) {
        keystoreFile.inputStream().use { load(it) }
    }
}

fun resolveReleaseSigning(): SigningConfigInputs? {
    fun prop(fileKey: String, envKey: String): String? =
        keystoreProperties.getProperty(fileKey)?.trim()?.takeIf { it.isNotEmpty() }
            ?: providers.environmentVariable(envKey).orNull?.trim()?.takeIf { it.isNotEmpty() }

    val rawStoreFile = prop("storeFile", "KEYSTORE_FILE") ?: return null
    val storePassword = prop("storePassword", "KEYSTORE_STORE_PASSWORD") ?: return null
    val keyAlias = prop("keyAlias", "KEYSTORE_KEY_ALIAS") ?: return null
    val keyPassword = prop("keyPassword", "KEYSTORE_KEY_PASSWORD") ?: return null
    val file = rootProject.file(rawStoreFile).takeIf { it.isFile } ?: File(rawStoreFile).takeIf { it.isFile }
        ?: return null
    return SigningConfigInputs(
        storeFile = file,
        storePassword = storePassword,
        keyAlias = keyAlias,
        keyPassword = keyPassword,
    )
}

data class SigningConfigInputs(
    val storeFile: File,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

val releaseSigningInputs = resolveReleaseSigning()

/**
 * Clave de Google Maps. local.properties no se versiona, así que un `git worktree`
 * nuevo no la tiene y el APK sale con la clave vacía: todos los mapas de la app
 * caen en "No pudimos cargar el mapa". Orden de búsqueda:
 * 1. local.properties de este checkout
 * 2. local.properties del checkout principal (si este es un worktree)
 * 3. -PMAPS_API_KEY o ~/.gradle/gradle.properties
 * 4. variable de entorno MAPS_API_KEY
 */
val mapsApiKey: String = run {
    fun Properties.mapsKey(): String? = getProperty("MAPS_API_KEY")?.trim()?.takeIf { it.isNotEmpty() }
    val mainCheckoutProperties = Properties().apply {
        val dotGit = rootProject.file(".git")
        if (!dotGit.isFile) return@apply
        // .git de un worktree: "gitdir: <checkout principal>/.git/worktrees/<nombre>"
        val gitDir = dotGit.readText().trim().removePrefix("gitdir:").trim()
        val mainRoot = File(gitDir).parentFile?.parentFile?.parentFile ?: return@apply
        val file = File(mainRoot, "local.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }
    localProperties.mapsKey()
        ?: mainCheckoutProperties.mapsKey()
        ?: providers.gradleProperty("MAPS_API_KEY").orNull?.trim()?.takeIf { it.isNotEmpty() }
        ?: providers.environmentVariable("MAPS_API_KEY").orNull?.trim()?.takeIf { it.isNotEmpty() }
        ?: ""
}

val firebaseEnabled: Boolean = run {
    val googleServicesFile = file("google-services.json")
    if (!googleServicesFile.exists()) return@run false
    try {
        val parsed = groovy.json.JsonSlurper().parseText(googleServicesFile.readText())
        val projectInfo = (parsed as? Map<*, *>)?.get("project_info") as? Map<*, *>
        val projectId = projectInfo?.get("project_id")?.toString() ?: ""
        !projectId.contains("stub", ignoreCase = true) && projectId.isNotBlank()
    } catch (_: Exception) {
        false
    }
}

android {
    namespace = "com.cocido.oficios"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.cocido.oficios"
        minSdk = 27
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Read from local.properties (never committed) — see MAPS_API_KEY below.
        manifestPlaceholders["mapsApiKey"] = mapsApiKey

        // Firebase es opcional: false cuando google-services.json es stub o falta.
        buildConfigField("boolean", "FIREBASE_ENABLED", firebaseEnabled.toString())
        buildConfigField("boolean", "REGISTRATION_WIZARD_V2", "true")
    }

    androidResources {
        localeFilters += listOf("es")
    }

    signingConfigs {
        if (releaseSigningInputs != null) {
            create("release") {
                storeFile = releaseSigningInputs.storeFile
                storePassword = releaseSigningInputs.storePassword
                keyAlias = releaseSigningInputs.keyAlias
                keyPassword = releaseSigningInputs.keyPassword
            }
        }
    }

    flavorDimensions += "environment"
    productFlavors {
        create("prod") {
            dimension = "environment"
            isDefault = true
            resValue("string", "app_name", "Oficios")
        }
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", "Oficios DEV")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        // Variante local solo para QA con R8 real firmada con debug key e instalable junto a debug.
        create("releaseQa") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".qa"
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
            isIncludeAndroidResources = true
        }
    }
}

// Un APK sin clave de Maps nunca debe salir: falla el empaquetado (no los tests unitarios).
androidComponents {
    onVariants { variant ->
        val packageTask = "package" + variant.name.replaceFirstChar { it.uppercase() }
        val keyMissing = mapsApiKey.isBlank()
        tasks.matching { it.name == packageTask }.configureEach {
            doFirst {
                if (keyMissing) {
                    throw GradleException(
                        "MAPS_API_KEY vacío: el APK saldría sin mapas. Definilo en local.properties " +
                            "(o en el del checkout principal si usás un worktree), -PMAPS_API_KEY o la variable de entorno MAPS_API_KEY.",
                    )
                }
            }
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":core:data"))
    implementation(project(":core:location"))
    implementation(project(":core:network"))
    implementation(project(":core:datastore"))
    implementation(project(":core:database"))
    implementation(project(":domain"))
    implementation(project(":feature:home"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:onboarding"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    ksp(libs.hilt.compiler)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.androidx.activity.compose)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
