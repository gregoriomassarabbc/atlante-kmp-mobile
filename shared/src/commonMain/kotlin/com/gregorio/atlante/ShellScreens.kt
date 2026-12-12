package com.gregorio.atlante

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import atlante.shared.generated.resources.Res
import atlante.shared.generated.resources.back
import atlante.shared.generated.resources.navigation_check
import atlante.shared.generated.resources.open_navigation_check
import atlante.shared.generated.resources.scaffolding_title
import com.gregorio.atlante.core.presentation.StateViewModel
import com.gregorio.atlante.core.presentation.UiText
import org.koin.compose.viewmodel.koinViewModel

internal data class ShellState(val heading: UiText, val actionLabel: UiText)

internal class ScaffoldingViewModel : StateViewModel<ShellState, Nothing>(
    ShellState(
        UiText.Resource(Res.string.scaffolding_title),
        UiText.Resource(Res.string.open_navigation_check)
    )
) {
    override fun onAction(action: Nothing) = Unit
}

internal class NavigationCheckViewModel : StateViewModel<ShellState, Nothing>(
    ShellState(
        UiText.Resource(Res.string.navigation_check),
        UiText.Resource(Res.string.back)
    )
) {
    override fun onAction(action: Nothing) = Unit
}

@Composable
internal fun ScaffoldingRoot(
    onOpenNavigationCheck: () -> Unit,
    viewModel: ScaffoldingViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScaffoldingScreen(state, onOpenNavigationCheck)
}

@Composable
internal fun ScaffoldingScreen(state: ShellState, onOpenNavigationCheck: () -> Unit) {
    ShellContent(state.heading, state.actionLabel, onOpenNavigationCheck)
}

@Composable
internal fun NavigationCheckRoot(
    onBack: () -> Unit,
    viewModel: NavigationCheckViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    NavigationCheckScreen(state, onBack)
}

@Composable
internal fun NavigationCheckScreen(state: ShellState, onBack: () -> Unit) {
    ShellContent(state.heading, state.actionLabel, onBack)
}

@Composable
private fun ShellContent(
    heading: UiText,
    actionLabel: UiText,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeContentPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = heading.asString(),
                modifier = Modifier.fillMaxWidth().semantics { heading() },
                style = MaterialTheme.typography.headlineMedium
            )
            Button(
                onClick = onActionClick,
                modifier = Modifier.fillMaxWidth().sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(actionLabel.asString())
            }
        }
    }
}

@Preview(name = "Scaffolding - fixed light", widthDp = 320, heightDp = 640)
@Composable
private fun ScaffoldingScreenPreview() {
    TemporaryShellTheme {
        ScaffoldingScreen(
            ShellState(
                UiText.Resource(Res.string.scaffolding_title),
                UiText.Resource(Res.string.open_navigation_check)
            ),
            onOpenNavigationCheck = {}
        )
    }
}

@Preview(name = "Navigation check - fixed light", widthDp = 840, heightDp = 640)
@Composable
private fun NavigationCheckScreenPreview() {
    TemporaryShellTheme {
        NavigationCheckScreen(
            ShellState(
                UiText.Resource(Res.string.navigation_check),
                UiText.Resource(Res.string.back)
            ),
            onBack = {}
        )
    }
}
