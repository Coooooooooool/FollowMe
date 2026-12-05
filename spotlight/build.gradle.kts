plugins {
    id("com.android.library")
    `maven-publish`
}

android {
    namespace = "com.eric.followme.spotlight"
    compileSdk { version = release(34) }

    defaultConfig { minSdk = 24 }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Keep the published library self-contained instead of relying on the host project's version catalog.
    api("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.13.1")
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = providers.environmentVariable("GROUP").getOrElse("com.eric.followme")
            artifactId = "spotlight"
            version = providers.environmentVariable("VERSION").getOrElse("0.1.0-SNAPSHOT")
            afterEvaluate {
                from(components["release"])
            }
        }
    }
}
