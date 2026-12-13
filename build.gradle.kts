plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.10.5"
}

val pluginVersion = "1.3.0"

group = "de.bungee.idea.plugins.uifile"
version = pluginVersion
// Configure Java compatibility for JDK 21 (required by IntelliJ Platform 2025.1+)
java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// Optimize Java compilation
tasks.withType<JavaCompile> {
    options.apply {
        encoding = "UTF-8"
        // Enable all compiler optimizations
        compilerArgs.addAll(
            listOf(
                "-Xlint:all",
                "-Xlint:-serial",
                "-parameters"
            )
        )
        // Enable incremental compilation
        isIncremental = true
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}
dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2025.1")
        bundledPlugins(listOf(/* Plugin Dependencies */))
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.opentest4j:opentest4j:1.3.0")
}
// Configure Gradle IntelliJ Platform Plugin
intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        version = pluginVersion
        ideaVersion {
            sinceBuild = "251"
            // No upper bound: JetBrains recommends forward compatibility for 243+ and
            // verifyPlugin checks the recommended IDE versions.
            untilBuild = provider { null }
        }
    }
    pluginVerification {
        ides {
            recommended()
        }
    }
    signing {
        certificateChain =
            System.getenv("CERTIFICATE_CHAIN")
        privateKey = System.getenv("PRIVATE_KEY")
        password = System.getenv("PRIVATE_KEY_PASSWORD")
    }
    publishing {
        token = System.getenv("PUBLISH_TOKEN")
    }
}
