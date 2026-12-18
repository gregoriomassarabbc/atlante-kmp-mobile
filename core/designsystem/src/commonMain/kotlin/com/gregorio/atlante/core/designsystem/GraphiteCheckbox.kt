package com.gregorio.atlante.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import atlante.core.designsystem.generated.resources.Res
import atlante.core.designsystem.generated.resources.ic_checkmark
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import org.jetbrains.compose.resources.painterResource

@Composable
fun GraphiteCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    colors: GraphiteColors,
    modifier: Modifier = Modifier,
) {
    Surface(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Checkbox
        },
        shape = RoundedCornerShape(3.dp),
        color = if (checked) colors.accentPrimary else colors.bgCanvas,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, if (checked) colors.accentPrimary else colors.borderDefault),
    ) {
        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            if (checked) {
                Icon(
                    painterResource(Res.drawable.ic_checkmark),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = colors.textOnAccent,
                )
            }
        }

    }
}

@Preview(name = "Unchecked")
@Preview(name = "Unchecked - dark", uiMode = 0x20)
@Composable
private fun UncheckedCheckboxPreview() {
    GraphitePreview { colors -> GraphiteCheckbox(false, {}, "Select card", colors) }
}

@Preview(name = "Checked")
@Preview(name = "Checked - dark", uiMode = 0x20)
@Composable
private fun CheckedCheckboxPreview() {
    GraphitePreview { colors -> GraphiteCheckbox(true, {}, "Select card", colors) }
}
