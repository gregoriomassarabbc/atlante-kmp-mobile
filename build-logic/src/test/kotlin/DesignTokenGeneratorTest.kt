import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesignTokenGeneratorTest {
    private val schema = """
        {
          "type": "object",
          "additionalProperties": false,
          "required": ["schemaVersion", "primitives", "semantic"],
          "properties": {
            "schemaVersion": {"const": "1.0.0"},
            "primitives": {"type": "object"},
            "semantic": {"type": "object"}
          }
        }
    """.trimIndent()

    private val tokens = """
        {
          "schemaVersion": "1.0.0",
          "primitives": {
            "colors": {"light/ink": {"type": "color", "value": "#242A35"}, "dark/ink": {"type": "color", "value": "#E2E7EF"}},
            "spacing": {"spacing/xs": {"type": "dimension", "value": 4}},
            "radius": {},
            "typography": {}
          },
          "semantic": {
            "colors": {
              "color/text/primary": {
                "light": {"ref": "primitives.colors.light/ink"},
                "dark": {"ref": "primitives.colors.dark/ink"}
              }
            },
            "typography": {}
          }
        }
    """.trimIndent()

    @Test
    fun `resolves both modes and emits only semantic typography`() {
        val generated = DesignTokenGenerator.generate(tokens, schema)
        assertTrue(generated.contains("textPrimary = Color(0xFF242A35)"))
        assertTrue(generated.contains("textPrimary = Color(0xFFE2E7EF)"))
        assertTrue(generated.contains("spacingXs = 4.dp"))
        assertFalse(generated.contains("display", ignoreCase = true))
    }

    @Test
    fun `object key order cannot change generated output`() {
        val reordered = Json.parseToJsonElement(tokens).jsonObject
            .entries.reversed().joinToString(",", "{", "}") { (key, value) -> "\"$key\":$value" }
        assertEquals(
            DesignTokenGenerator.generate(tokens, schema),
            DesignTokenGenerator.generate(reordered, schema)
        )
    }

    @Test
    fun `incomplete display primitive does not create a semantic role`() {
        val source = tokens.replaceFirst(
            "\"typography\": {}",
            """"typography": {"size": {"size/display": {"type": "dimension", "value": 48}}}"""
        )
        assertFalse(DesignTokenGenerator.generate(source, schema).contains("display", ignoreCase = true))
    }

    @Test
    fun `unknown references fail instead of substituting a value`() {
        assertFailsWith<IllegalArgumentException> {
            DesignTokenGenerator.generate(tokens.replace("primitives.colors.dark/ink", "primitives.colors.missing"), schema)
        }
    }

    @Test
    fun `dotted primitive IDs remain whole when aliases resolve`() {
        val dotted = tokens.replace("light/ink", "light.ink")
        val generated = DesignTokenGenerator.generate(dotted, schema)
        assertTrue(generated.contains("textPrimary = Color(0xFF242A35)"))
    }

    @Test
    fun `wrong primitive category cannot masquerade as a color`() {
        val wrongCategory = tokens
            .replace("\"value\": 4", "\"value\": \"#242A35\"")
            .replace("primitives.colors.light/ink", "primitives.spacing.spacing/xs")
        assertFailsWith<IllegalArgumentException> { DesignTokenGenerator.generate(wrongCategory, schema) }
    }

    @Test
    fun `integral decimal font weights emit valid Kotlin integers`() {
        val typographyTokens = tokens.replaceFirst(
            "\"typography\": {}",
            """
                "typography": {
                  "family": {"family/default": {"type": "fontFamily", "value": "Inter"}},
                  "size": {"size/body": {"type": "dimension", "value": 14}},
                  "weight": {"weight/medium": {"type": "fontWeight", "value": 500.0}},
                  "lineHeight": {"line/body": {"type": "dimension", "value": 21}},
                  "letterSpacing": {"tracking/body": {"type": "dimension", "value": 0}}
                }
            """.trimIndent()
        ).replaceFirst(
            "\"typography\": {}",
            """
                "typography": {"body/default": {
                  "fontFamily": {"ref": "primitives.typography.family.family/default"},
                  "fontSize": {"ref": "primitives.typography.size.size/body"},
                  "fontWeight": {"ref": "primitives.typography.weight.weight/medium"},
                  "lineHeight": {"ref": "primitives.typography.lineHeight.line/body"},
                  "letterSpacing": {"ref": "primitives.typography.letterSpacing.tracking/body"}
                }}
            """.trimIndent()
        )
        val generated = DesignTokenGenerator.generate(typographyTokens, schema)
        assertTrue(generated.contains("fontWeight = FontWeight(500),"))
        assertTrue(generated.contains("fontFamily = FontFamily.Default,"))
        assertFailsWith<IllegalArgumentException> {
            DesignTokenGenerator.generate(
                typographyTokens.replace("primitives.typography.size.size/body", "primitives.typography.weight.weight/medium"),
                schema
            )
        }
    }

    @Test
    fun `unsupported version and unexpected document fields fail`() {
        listOf(
            tokens.replace("1.0.0", "2.0.0"),
            tokens.replace("\"schemaVersion\":", "\"unexpected\": true, \"schemaVersion\":"),
            tokens.replace("\"schemaVersion\": \"1.0.0\",", ""),
            "{not json"
        ).forEach { invalid ->
            assertFailsWith<IllegalArgumentException>(invalid) {
                DesignTokenGenerator.generate(invalid, schema)
            }
        }
    }

    @Test
    fun `schema validates nested references patterns and numeric bounds`() {
        val valueSchema = """
            {
              "type":"object", "additionalProperties":false,
              "patternProperties":{"^[a-z]+$":{"${'$'}ref":"#/${'$'}defs/value"}},
              "${'$'}defs":{"value":{"allOf":[{"type":"number"},{"minimum":0}]}}
            }
        """.trimIndent()
        DesignTokenGenerator.validate("""{"radius":8}""", valueSchema)
        listOf("""{"radius":-1}""", """{"radius":"8"}""", """{"Invalid":8}""").forEach {
            assertFailsWith<IllegalArgumentException> { DesignTokenGenerator.validate(it, valueSchema) }
        }
    }

    @Test
    fun `schema validates exclusive provenance alternatives`() {
        val provenanceSchema = """
            {"oneOf":[
              {"required":["variable"],"not":{"anyOf":[{"required":["style"]}]}},
              {"required":["style"],"not":{"anyOf":[{"required":["variable"]}]}}
            ]}
        """.trimIndent()
        DesignTokenGenerator.validate("""{"variable":"id"}""", provenanceSchema)
        listOf("{}", """{"variable":"id","style":"id"}""").forEach {
            assertFailsWith<IllegalArgumentException> { DesignTokenGenerator.validate(it, provenanceSchema) }
        }
    }
}
