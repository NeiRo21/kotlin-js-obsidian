import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinJsCompile

group = "io.github.neiro21"
version = "0.1.0"

plugins {
    kotlin("multiplatform") version "2.4.21"
    id("io.github.sgrishchenko.karakum") version "1.0.0-alpha.133"
    id("io.github.turansky.seskar") version "4.70.0"
}

val generatedDir = project.layout.projectDirectory.dir("src/jsMain/generated")

karakum {
    library {
        name = "obsidian"
        version = "1.13.1"
    }
    output = generatedDir
}

kotlin {
    js {
        browser()

        compilerOptions {
            allWarningsAsErrors.set(true)
        }

        withSourcesJar()
    }
}

dependencies {
    jsMainImplementation(kotlinWrappers.js)
    jsMainImplementation(kotlinWrappers.web)
    jsMainImplementation(kotlinWrappers.browser)
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
kotlin.sourceSets.getByName("jsMain").generatedKotlin.srcDir(generatedDir)

tasks {
    withType<KotlinJsCompile>().configureEach {
        compilerOptions {
            target = "es2015"
        }
    }

    register<Delete>("cleanGenerated") {
        description = "Clean generated files"
        group = "karakum"
        delete(generatedDir.asFile.listFiles())
    }
}
