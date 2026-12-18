import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Compares a small generated file with its checked-in counterpart")
abstract class CheckDesignTokensTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val generatedFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val committedFile: RegularFileProperty

    @TaskAction
    fun checkFreshness() {
        check(generatedFile.get().asFile.readBytes().contentEquals(committedFile.get().asFile.readBytes())) {
            "Generated design tokens are stale. Run :core:designsystem:updateDesignTokens and review the diff."
        }
    }
}
