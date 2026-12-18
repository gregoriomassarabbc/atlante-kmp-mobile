import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.security.MessageDigest
import java.util.Properties

@DisableCachingByDefault(because = "Small, deterministic local token transformation")
abstract class GenerateDesignTokensTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val tokenFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val schemaFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val provenanceFile: RegularFileProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val provenance = Properties().apply {
            provenanceFile.get().asFile.inputStream().use(::load)
        }
        require(provenance.getProperty("revision")?.matches(Regex("[a-f0-9]{40}")) == true) {
            "Token provenance must identify a full Git revision"
        }
        listOf("tokens" to tokenFile, "schema" to schemaFile).forEach { (name, property) ->
            val hash = MessageDigest.getInstance("SHA-256")
                .digest(property.get().asFile.readBytes()).joinToString("") { "%02x".format(it) }
            require(hash == provenance.getProperty("$name.sha256")) {
                "$name differs from the reviewed snapshot; import and review a new source revision"
            }
        }
        val generated = DesignTokenGenerator.generate(
            tokenFile.get().asFile.readText(),
            schemaFile.get().asFile.readText()
        )
        outputFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText(generated)
        }
    }
}
