import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    `maven-publish`
}

group = "com.github.styropyr0"
version = "1.1.0"

abstract class GenerateAgslSources : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val shaders = sourceDir.get().asFile
            .listFiles { file -> file.extension == "agsl" }
            .orEmpty()
            .sortedBy { it.name }
        val packageDir = outputDir.get().asFile.resolve("com/styropyr0/prismal/internal")
        outputDir.get().asFile.deleteRecursively()
        packageDir.mkdirs()
        val quote = "\"\"\""
        val source = buildString {
            appendLine("package com.styropyr0.prismal.internal")
            appendLine()
            appendLine("internal object PrismalAgslSources {")
            appendLine("    val files: Map<String, String> = mapOf(")
            shaders.forEach { shader ->
                val body = shader.readText()
                    .replace("\r\n", "\n")
                    .replace("$", "\${'$'}")
                appendLine("        \"${shader.name}\" to $quote$body$quote,")
            }
            appendLine("    )")
            appendLine("}")
        }
        packageDir.resolve("PrismalAgslSources.kt").writeText(source)
    }
}

val generateAgslSources by tasks.registering(GenerateAgslSources::class) {
    sourceDir.set(layout.projectDirectory.dir("src/commonMain/agsl"))
    outputDir.set(layout.buildDirectory.dir("generated/agsl/commonMain/kotlin"))
}

kotlin {
    android {
        namespace = "com.styropyr0.prismal"
        compileSdk = 37
        minSdk = 25

        optimization {
            consumerKeepRules.publish = true
            consumerKeepRules.files.add(project.file("consumer-rules.pro"))
        }
    }

    jvm("desktop")

    iosArm64()
    iosSimulatorArm64()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    js {
        browser()
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("skiko") {
                withJvm()
                withIos()
                withWasmJs()
                withJs()
            }
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
        optIn.add("kotlin.time.ExperimentalTime")
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateAgslSources)
            dependencies {
                api(libs.compose.runtime)
                api(libs.compose.foundation)
                api(libs.compose.ui)
                api(libs.compose.ui.graphics)
                implementation(libs.compose.ui.util)
                implementation(libs.androidx.annotation)
            }
        }
        val desktopTest by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlin.test)
            }
        }
    }
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        pom {
            name.set("Prismal")
            description.set("Compose Multiplatform liquid glass library with runtime shader refraction and legacy fallbacks.")
            url.set("https://github.com/styropyr0/PrismalAGSL")

            licenses {
                license {
                    name.set("MIT License")
                    url.set("https://opensource.org/licenses/MIT")
                }
            }

            scm {
                connection.set("scm:git:git://github.com/styropyr0/PrismalAGSL.git")
                developerConnection.set("scm:git:ssh://github.com/styropyr0/PrismalAGSL.git")
                url.set("https://github.com/styropyr0/PrismalAGSL")
            }
        }
    }
}
