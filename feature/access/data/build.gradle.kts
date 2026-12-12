plugins {
    id("atlante.kmp.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":feature:access:domain"))
        implementation(project(":core:data"))
        implementation(project(":core:domain"))
    }
}
