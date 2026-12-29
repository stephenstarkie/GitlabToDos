import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.changelog.Changelog
import org.jetbrains.changelog.markdownToHTML
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile
import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("org.jetbrains.kotlin.jvm") version "2.4.10"
    id("org.jetbrains.intellij.platform") version "2.18.1"
    id("org.jetbrains.changelog") version "2.4.0"
}

repositories {
    mavenCentral()

    intellijPlatform {
        defaultRepositories()
    }
}

val localRider = providers.gradleProperty("localRider").orNull
val riderVersion = providers.gradleProperty("riderVersion").get()
val verifyRider = providers.gradleProperty("verifyRider").orNull

dependencies {
    testImplementation("junit:junit:4.13.2")

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        if (localRider == null) {
            rider(riderVersion) { useInstaller = false }
        } else {
            local(localRider)
        }
        bundledPlugin("com.intellij.modules.jcef")
    }
}

// Configure IntelliJ Platform Gradle Plugin - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-extension.html
intellijPlatform {
    // Rider 2026.3 opens an interactive IDE during traverseUI, blocking unattended builds.
    buildSearchableOptions = false

    pluginConfiguration {
        ideaVersion {
            // JCEF is provided by the platform in 2026.1 and by an optional bundled plugin in 2026.2.
            sinceBuild = "261"
        }

        // Extract the <!-- Plugin description --> section from README.md and provide for the plugin's manifest
        description = providers.fileContents(layout.projectDirectory.file("README.md")).asText.map {
            val start = "<!-- Plugin description -->"
            val end = "<!-- Plugin description end -->"

            with(it.lines()) {
                if (!containsAll(listOf(start, end))) {
                    throw GradleException("Plugin description section not found in README.md:\n$start ... $end")
                }
                subList(indexOf(start) + 1, indexOf(end)).joinToString("\n").let(::markdownToHTML)
            }
        }

        val changelog = project.changelog // local variable for configuration cache compatibility
        // Get the latest available change notes from the changelog file
        changeNotes = version.map { pluginVersion ->
            with(changelog) {
                renderItem(
                    (getOrNull(pluginVersion) ?: getUnreleased())
                        .withHeader(false)
                        .withEmptySections(false),
                    Changelog.OutputType.HTML,
                )
            }
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }

    pluginVerification {
        ides {
            if (verifyRider == null && localRider != null) {
                local(localRider)
            } else {
                create(IntelliJPlatformType.Rider, verifyRider ?: riderVersion) { useInstaller = false }
            }
        }
    }
}

// Configure Gradle Changelog Plugin - read more: https://github.com/JetBrains/gradle-changelog-plugin
changelog {
    groups.empty()
    repositoryUrl = providers.gradleProperty("pluginRepositoryUrl")
    versionPrefix = ""
}

val releaseVersion = version.toString()

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(21)
    }

    withType<KotlinJvmCompile>().configureEach {
        compilerOptions.jvmDefault.set(org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode.NO_COMPATIBILITY)
        // Override the Rider 2026.3 toolchain convention: Rider 2026.1 runs on Java 21.
        compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
    }

    jar {
        from(listOf("LICENSE", "NOTICE")) { into("META-INF") }
    }

    // The verifier CLI takes a certificate file. Passing the PEM text as an
    // additional argument causes marketplace-zip-signer to reject the command.
    val writeSigningCertificate by registering {
        val pem = providers.environmentVariable("CERTIFICATE_CHAIN")
        val target = layout.buildDirectory.file("signing/certificate-chain.pem")
        inputs.property("certificate", pem)
        outputs.file(target)
        doLast { target.get().asFile.writeText(pem.get().trim() + "\n") }
    }

    verifyPluginSignature {
        dependsOn(writeSigningCertificate)
        certificateChain.unsetConvention()
        certificateChainFile.set(layout.buildDirectory.file("signing/certificate-chain.pem"))
        dependsOn(signPlugin)
    }

    publishPlugin {
        dependsOn(verifyPluginSignature)
        doFirst {
            check(releaseVersion != "0.1.0") { "The first Marketplace upload is manual." }
        }
    }
}
