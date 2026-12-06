import javax.inject.Inject

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val validateProductionArt = providers.gradleProperty("orihon.validateProductionArt")
    .map { it.toBooleanStrict() }.orElse(false)
val candidateArtDir = providers.gradleProperty("orihon.candidateArtDir")
val artworkReviewDir = providers.gradleProperty("orihon.artworkReviewDir").orNull?.let { rootProject.file(it) }
val websiteApk = providers.gradleProperty("orihon.websiteApk").map { it.toBooleanStrict() }.orElse(false).get()
val websiteKeystore = rootProject.file(".signing/website.p12")
val websitePassword = rootProject.file(".signing/website.password")
require(!websiteApk || (artworkReviewDir != null && websiteKeystore.isFile && websitePassword.isFile)) {
    "The website APK requires the full artwork review pack and the local website signing key. See docs/WEBSITE_DOWNLOAD.md."
}
val candidateClockFolds = providers.gradleProperty("orihon.candidateClockFolds").orElse("")
require(!validateProductionArt.get() || !candidateArtDir.isPresent) {
    "The candidate clock sweep and production clock sweep require separate runs."
}
require(artworkReviewDir == null || !validateProductionArt.get()) {
    "Artwork review and production validation require separate builds."
}

abstract class StageArtworkReview @Inject constructor(private val files: FileSystemOperations) : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun stage() {
        files.sync {
            from(sourceDirectory)
            include("folds/2028/*/subject_light.webp", "folds/2028/*/backdrop_light.webp", "folds/2028/*/meta.json")
            into(outputDirectory)
        }
    }
}

val prepareArtworkReview = artworkReviewDir?.let { directory ->
    val files = (1..366).flatMap { number ->
        val fold = directory.resolve("folds/2028/${number.toString().padStart(3, '0')}")
        listOf("subject_light.webp", "backdrop_light.webp", "meta.json").map { fold.resolve(it) }
    }
    val missing = files.firstOrNull { !it.isFile || it.length() == 0L }
    require(missing == null) { "Artwork review requires all 366 subjects, paper plates and metadata. Missing: $missing" }
    tasks.register<StageArtworkReview>("prepareArtworkReview") {
        sourceDirectory.set(directory)
        outputDirectory.set(layout.buildDirectory.dir("generated/artworkReviewAssets"))
    }
}
val encryptArt = providers.gradleProperty("orihon.encryptArt").map { it.toBooleanStrict() }.orElse(false)
val artKey = if (encryptArt.get()) providers.environmentVariable("ORIHON_ART_KEY").orNull else null
require(!encryptArt.get() || (artKey != null && artKey.matches(Regex("[0-9a-fA-F]{64}")))) {
    "ORIHON_ART_KEY must contain exactly 64 hexadecimal characters when art encryption is enabled."
}

// Publisher-owned upload key; credentials are supplied only through the environment.
val signingNames = listOf("ORIHON_KEYSTORE", "ORIHON_KEYSTORE_PASSWORD", "ORIHON_KEY_ALIAS", "ORIHON_KEY_PASSWORD")
val signingValues = signingNames.map { providers.environmentVariable(it).orNull }
require(signingValues.all { it.isNullOrBlank() } || signingValues.all { !it.isNullOrBlank() }) {
    "Set all four ORIHON signing environment variables or leave all unset."
}

android {
    namespace = "com.orihon.app"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    buildToolsVersion = "36.0.0"
    assetPacks += listOf(":assetpacks:edition2028")
    defaultConfig {
        applicationId = "com.orihon.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "PAPER_VARIANT", "\"light\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "ART_KEY", "\"${artKey.orEmpty()}\"")
    }
    if (signingValues.all { !it.isNullOrBlank() }) {
        signingConfigs.create("publisher") {
            storeFile = rootProject.file(signingValues[0]!!)
            storePassword = signingValues[1]
            keyAlias = signingValues[2]
            keyPassword = signingValues[3]
        }
    }
    if (websiteApk) {
        signingConfigs.create("website") {
            storeFile = websiteKeystore
            storeType = "PKCS12"
            storePassword = websitePassword.readText().trim()
            keyPassword = storePassword
            keyAlias = "orihon-website"
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = if (artworkReviewDir == null) "-debug" else "-artwork-review"
            buildConfigField("boolean", "ARTWORK_REVIEW", (artworkReviewDir != null).toString())
        }
        release {
            signingConfig = signingConfigs.findByName("publisher")
            buildConfigField("boolean", "ARTWORK_REVIEW", "false")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("website") {
            applicationIdSuffix = ".website"
            isDebuggable = false
            signingConfig = signingConfigs.findByName("website")
            buildConfigField("boolean", "ARTWORK_REVIEW", "true")
        }
    }
    sourceSets {
        if (artworkReviewDir == null) {
            val debugArt = if (validateProductionArt.get()) "content/production" else "content/reference"
            getByName("debug").assets.directories.add(rootProject.file(debugArt).path)
        }
        getByName("main").assets.directories.add(layout.buildDirectory.dir("generated/catalogueAssets").get().asFile.path)
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true; buildConfig = true }
    lint { abortOnError = true; checkReleaseBuilds = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

androidComponents.beforeVariants(androidComponents.selector().withBuildType("website")) {
    it.enable = websiteApk
}
if (prepareArtworkReview != null) {
    androidComponents.onVariants { variant ->
        if (variant.buildType == "debug" || variant.buildType == "website") {
            variant.sources.assets?.addGeneratedSourceDirectory(prepareArtworkReview, StageArtworkReview::outputDirectory)
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    systemProperty("orihon.validateProductionArt", validateProductionArt.get())
    systemProperty("orihon.projectRoot", rootProject.projectDir.absolutePath)
    systemProperty("orihon.candidateClockFolds", candidateClockFolds.get())
    candidateArtDir.orNull?.let { path ->
        val candidateDirectory = rootProject.file(path)
        systemProperty("orihon.candidateArtDir", candidateDirectory.absolutePath)
        inputs.dir(candidateDirectory)
    }
    maxHeapSize = "1024m"
    if (name == "testDebugUnitTest") {
        val scope = when {
            candidateArtDir.isPresent -> "candidate"
            validateProductionArt.get() -> "production"
            else -> "reference"
        }
        outputs.file(rootProject.layout.buildDirectory.file("reports/clock/$scope-clock.json"))
        inputs.files(rootProject.file("core/src/main/kotlin/com/orihon/core/Clock.kt"),
            file("src/main/java/com/orihon/app/platform/WallpaperRenderer.kt"),
            file("src/main/java/com/orihon/app/platform/SubjectArt.kt"),
            file("src/main/java/com/orihon/app/platform/WallpaperScene.kt"),
            file("src/main/res/drawable-nodpi/paper_grain.png"))
    }
}

val prepareCatalogue = tasks.register<Copy>("prepareCatalogue") {
    from(rootProject.file("content/catalogue.json"))
    into(layout.buildDirectory.dir("generated/catalogueAssets"))
}
tasks.named("preBuild").configure { dependsOn(prepareCatalogue) }

// Production packaging cannot accidentally contain the design reference or incomplete calendar.
val verifyReleaseContent = tasks.register<Exec>("verifyReleaseContent") {
    workingDir(rootProject.projectDir)
    commandLine("python3", "tools/content/validate_content.py", "--release", "--from-date",
        providers.gradleProperty("orihon.releaseWindowStart").orElse("2028-01-01").get(),
        "--days", "90", "--report", "build/reports/content-release.json")
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(verifyReleaseContent) }

val verifyReleaseClock = tasks.register<Exec>("verifyReleaseClock") {
    dependsOn(verifyReleaseContent)
    workingDir(rootProject.projectDir)
    commandLine("python3", "tools/platform/verify_clock_report.py")
}
val verifyReleaseLocales = tasks.register<Exec>("verifyReleaseLocales") {
    workingDir(rootProject.projectDir)
    commandLine("python3", "tools/i18n/validate.py", "--release")
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(verifyReleaseClock, verifyReleaseLocales) }

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":core"))
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation(platform("androidx.compose:compose-bom:2026.11.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2026.11.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
}
