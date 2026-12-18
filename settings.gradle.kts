rootProject.name = "Atlante"

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")
include(":core:domain", ":core:data", ":core:presentation", ":core:designsystem")
listOf("access", "workspace", "boards", "cards", "labels", "transfers").forEach { feature ->
    listOf("domain", "data", "presentation").forEach { layer ->
        include(":feature:$feature:$layer")
    }
}
