import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class ComposeLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("atlante.kmp.library")
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<KotlinMultiplatformExtension> {
            extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
                androidResources.enable = true
            }
            sourceSets.commonMain.dependencies {
                listOf(
                    "compose-runtime", "compose-foundation", "compose-material3",
                    "compose-ui", "compose-components-resources", "compose-uiToolingPreview",
                    "androidx-lifecycle-viewmodelCompose", "androidx-lifecycle-runtimeCompose"
                ).forEach { implementation(libs.findLibrary(it).get()) }
            }
            sourceSets.getByName("androidMain").dependencies {
                implementation(libs.findLibrary("compose-uiToolingPreview").get())
                implementation(libs.findLibrary("compose-uiTooling").get())
            }
        }
        dependencies {
            add("androidRuntimeClasspath", libs.findLibrary("compose-uiTooling").get())
        }
    }
}
