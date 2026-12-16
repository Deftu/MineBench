import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    id("org.jetbrains.kotlin.jvm")
    `java-library`
    `maven-publish`
}

group = "dev.deftu"
version = "0.1.0"
base.archivesName = "minebench-api"

repositories {
    mavenCentral()
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

kotlin {
    explicitApi()

    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()

    jvmToolchain(25)
    compilerOptions {
        jvmTarget = JvmTarget.JVM_1_8
        freeCompilerArgs.add("-Xjdk-release=1.8")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 8
}

tasks.jar {
    from(file("LICENSE.md")) {
        rename { "LICENSE_minebench-api.md" }
    }
}

val publishingUsername = findProperty("deftu.publishing.username")?.toString() ?: System.getenv("DEFTU_PUBLISHING_USERNAME")
val publishingPassword = findProperty("deftu.publishing.password")?.toString() ?: System.getenv("DEFTU_PUBLISHING_PASSWORD")

publishing {
    publications {
        register<MavenPublication>("api") {
            artifactId = "minebench-api"
            from(components["java"])

            pom {
                name = "MineBench API"
                description = "The public API of MineBench, for mods that add their own benchmark suites."
                url = "https://github.com/Deftu/MineBench"
                licenses {
                    license {
                        name = "MIT"
                        url = "https://opensource.org/licenses/MIT"
                    }
                }
            }
        }
    }

    repositories {
        if (publishingUsername != null && publishingPassword != null) {
            maven {
                name = "Deftu"
                url = uri(if (version.toString().endsWith("-SNAPSHOT")) "https://maven.deftu.dev/snapshots" else "https://maven.deftu.dev/releases")
                credentials {
                    username = publishingUsername
                    password = publishingPassword
                }
            }
        }
    }
}
