plugins {
    id("atlante.kmp.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":feature:boards:domain"))
        implementation(project(":core:data"))
        implementation(project(":core:domain"))
    }
}
