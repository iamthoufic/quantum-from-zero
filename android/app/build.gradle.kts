import java.util.Properties

plugins {
    // AGP 9 compiles Kotlin itself (built-in Kotlin); no separate Kotlin plugin is needed.
    id("com.android.application")
}

// Release signing comes from android/keystore.properties (git-ignored). See README.md.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.iamthoufic.quantumfromzero"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.iamthoufic.quantumfromzero"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // The page is ~2 MB of HTML with embedded images: keep it uncompressed-friendly
    // and never strip it.
    androidResources {
        noCompress += listOf("woff2")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.webkit:webkit:1.18.0")
}

/**
 * Copies the website's single-file build (dist/quantum-from-zero.html, made by
 * `python build.py` in the repo root) into the app as assets/web/index.html, pointing
 * its KaTeX and Google Fonts tags at the copies vendored in src/main/assets/web/vendor.
 * The website itself is not changed.
 */
abstract class BundleWebPage : DefaultTask() {
    @get:InputFile @get:PathSensitive(PathSensitivity.NONE)
    abstract val page: RegularFileProperty

    @get:InputFile @get:PathSensitive(PathSensitivity.NONE)
    abstract val vendorSources: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun bundle() {
        val src = page.get().asFile
        var html = src.readText()
        val (katexCss, katexJs, fontsCss) = vendorSources.get().asFile.readLines().filter { it.isNotBlank() }

        fun swap(old: String, new: String) {
            val n = html.split(old).size - 1
            if (n != 1) throw GradleException(
                "Expected '$old' once in ${src.name}, found $n. If the website changed its KaTeX version " +
                    "or fonts, run: python android/tools/vendor_web_deps.py"
            )
            html = html.replace(old, new)
        }
        swap(katexCss, "vendor/katex/katex.min.css")
        swap(katexJs, "vendor/katex/katex.min.js")
        swap(fontsCss, "vendor/fonts/fonts.css")
        // Preconnect hints to the font CDN are pointless offline.
        html = html.replace(Regex("""<link rel="preconnect" href="https://fonts\.(googleapis|gstatic)\.com"[^>]*>\s*"""), "")

        for (host in listOf("cdn.jsdelivr.net", "fonts.googleapis.com", "fonts.gstatic.com")) {
            if (html.contains(host)) throw GradleException("$host is still referenced by the bundled page")
        }
        val out = outputDir.get().asFile.resolve("web/index.html")
        out.parentFile.mkdirs()
        out.writeText(html)
        logger.lifecycle("Bundled ${src.name} -> assets/web/index.html (${out.length() / 1024} KB)")
    }
}

val bundleWebPage = tasks.register<BundleWebPage>("bundleWebPage") {
    page.set(rootProject.layout.projectDirectory.file("../dist/quantum-from-zero.html"))
    vendorSources.set(layout.projectDirectory.file("src/main/assets/web/vendor/SOURCES.txt"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(bundleWebPage, BundleWebPage::outputDir)
    }
}
