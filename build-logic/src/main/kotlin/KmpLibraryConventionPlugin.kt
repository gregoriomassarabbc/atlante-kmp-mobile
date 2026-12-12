import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")

        extensions.configure<KotlinMultiplatformExtension> {
            iosArm64()
            iosSimulatorArm64()
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
                namespace = "com.gregorio.atlante" + project.path.replace(':', '.')
                compileSdk {
                    version = release(libs.findVersion("android-compileSdk").get().requiredVersion.toInt()) {
                        minorApiLevel = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
                    }
                }
                minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
                withHostTest {
                    isIncludeAndroidResources = true
                }
            }
            sourceSets.commonTest.dependencies {
                implementation(libs.findLibrary("kotlin-test").get())
            }
        }
    }
}
