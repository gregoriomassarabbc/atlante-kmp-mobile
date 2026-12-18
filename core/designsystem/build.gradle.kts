plugins {
    id("atlante.compose.library")
}

kotlin {
    android {
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(libs.compose.material3.windowSizeClass)
        }
        commonTest.dependencies {
            implementation(libs.compose.ui.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

val generatedTokens = tasks.register<GenerateDesignTokensTask>("generateDesignTokens") {
    group = "design tokens"
    description = "Validate the pinned source snapshot and generate Kotlin tokens into the build directory."
    tokenFile.set(layout.projectDirectory.file("tokens/tokens.json"))
    schemaFile.set(layout.projectDirectory.file("tokens/schema/design-tokens.schema.json"))
    provenanceFile.set(layout.projectDirectory.file("tokens/source.properties"))
    outputFile.set(layout.buildDirectory.file("designTokens/GraphiteTokens.kt"))
}

val committedTokens = layout.projectDirectory.file(
    "src/commonMain/kotlin/com/gregorio/atlante/core/designsystem/tokens/GraphiteTokens.kt"
)

tasks.register<Copy>("updateDesignTokens") {
    group = "design tokens"
    description = "Replace checked-in Kotlin tokens after reviewing a pinned source update."
    from(generatedTokens.flatMap { it.outputFile })
    into(committedTokens.asFile.parentFile)
}

val checkTokens = tasks.register<CheckDesignTokensTask>("checkDesignTokens") {
    group = "verification"
    description = "Fail if checked-in Kotlin tokens differ from the validated snapshot."
    generatedFile.set(generatedTokens.flatMap { it.outputFile })
    committedFile.set(committedTokens)
}

tasks.named("check") {
    dependsOn(checkTokens)
}

tasks.withType<Test>().configureEach {
    filter {
        excludeTestsMatching("*UiTest")
        isFailOnNoMatchingTests = false
    }
}
