import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinJsCompile
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootExtension
import org.jetbrains.kotlin.gradle.targets.js.nodejs.NodeJsRootPlugin

plugins {
    kotlin("multiplatform") version "2.5.0"
    id("io.github.sgrishchenko.karakum") version "1.0.0-alpha.137"
}

val generatedDir = project.layout.projectDirectory.dir("../src/jsMain/generated")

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
    }
}

tasks {
    withType<KotlinJsCompile>().configureEach {
        compilerOptions {
            target = "es2020"
        }
    }

    register<Delete>("cleanGenerated") {
        description = "Clean generated files"
        group = "karakum"
        delete(generatedDir.asFile.listFiles())
    }
}

plugins.withType<NodeJsRootPlugin> {
    the<NodeJsRootExtension>().versions.mocha.version = "npm:empty-npm-package@1.0.0"
}
