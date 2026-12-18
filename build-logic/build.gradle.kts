plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
    implementation(libs.compose.gradlePlugin)
    implementation(libs.compose.compiler.gradlePlugin)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.kotlin.test)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "atlante.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("composeLibrary") {
            id = "atlante.compose.library"
            implementationClass = "ComposeLibraryConventionPlugin"
        }
        register("androidApplication") {
            id = "atlante.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
    }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(21)
}

tasks.validatePlugins {
    enableStricterValidation = true
    failOnWarning = true
}
