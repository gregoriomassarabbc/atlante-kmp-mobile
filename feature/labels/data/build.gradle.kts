plugins {
    id("atlante.kmp.library")
}

kotlin {
    sourceSets.commonMain.dependencies {
        implementation(project(":feature:labels:domain"))
        implementation(project(":core:data"))
        implementation(project(":core:domain"))
    }
}
