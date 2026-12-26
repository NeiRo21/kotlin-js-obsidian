import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinJsCompile

plugins {
    kotlin("multiplatform") version "2.5.0"
    id("io.github.turansky.seskar") version "4.70.0"
}

val generatedDir = project.layout.projectDirectory.dir("src/jsMain/generated")

kotlin {
    js {
        browser()

        compilerOptions {
            allWarningsAsErrors.set(true)
        }

        withSourcesJar()
    }

    sourceSets {
        jsMain {
            @OptIn(ExperimentalKotlinGradlePluginApi::class)
            generatedKotlin.srcDir(generatedDir)

            dependencies {
                implementation(kotlinWrappers.js)
                implementation(kotlinWrappers.web)
                implementation(kotlinWrappers.browser)
            }
        }
    }
}

tasks {
    withType<KotlinJsCompile>().configureEach {
        compilerOptions {
            target = "es2020"
        }
    }
}

