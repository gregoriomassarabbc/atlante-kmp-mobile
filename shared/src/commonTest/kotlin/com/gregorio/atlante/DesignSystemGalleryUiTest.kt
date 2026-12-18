package com.gregorio.atlante

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import atlante.shared.generated.resources.Res
import atlante.shared.generated.resources.gallery_close_notice
import atlante.shared.generated.resources.gallery_close
import atlante.shared.generated.resources.gallery_board
import atlante.shared.generated.resources.gallery_eye
import atlante.shared.generated.resources.gallery_end_progress
import atlante.shared.generated.resources.gallery_field_title
import atlante.shared.generated.resources.gallery_loading
import atlante.shared.generated.resources.gallery_primary
import atlante.shared.generated.resources.gallery_progress
import atlante.shared.generated.resources.gallery_success_toast
import atlante.shared.generated.resources.gallery_static_skeleton
import atlante.shared.generated.resources.gallery_warning
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DesignSystemGalleryUiTest {
    @Test
    fun gallery_loading_blocks_buttons_and_toasts_are_explicitly_closeable() = runComposeUiTest {
        val viewModel = DesignSystemGalleryViewModel()
        val loading = runBlocking { getString(Res.string.gallery_loading) }
        val primary = runBlocking { getString(Res.string.gallery_primary) }
        val success = runBlocking { getString(Res.string.gallery_success_toast) }
        val close = runBlocking { getString(Res.string.gallery_close_notice) }
        lateinit var inputMode: InputModeManager
        setContent {
            inputMode = LocalInputModeManager.current
            DesignSystemGalleryRoot(viewModel = viewModel)
        }
        onNodeWithContentDescription(loading).performScrollTo().performClick()
        onNodeWithContentDescription(primary).assertIsNotEnabled()
        onNodeWithContentDescription(loading).performClick()
        onNodeWithText(primary).assertIsEnabled()
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        onNodeWithText(primary).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        onNodeWithText(primary).assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        onNodeWithContentDescription(close).assertExists().performClick()
        onNodeWithText(success).performScrollTo().performClick()
        onNodeWithContentDescription(close).assertExists().performClick()
        onNodeWithContentDescription(close).assertDoesNotExist()
    }

    @Test
    fun gallery_preserves_raw_edits_and_grows_at_double_text_scale() = runComposeUiTest {
        val viewModel = DesignSystemGalleryViewModel()
        val title = runBlocking { getString(Res.string.gallery_field_title) }
        val entered = "  e\u0301 line\n".repeat(8)
        setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                DesignSystemGalleryRoot(viewModel = viewModel)
            }
        }
        val field = onNodeWithContentDescription(title).performScrollTo()
        val initialHeight = field.fetchSemanticsNode().size.height
        field.performTextReplacement(entered)
        field.assertTextEquals(entered)
        assertTrue(field.fetchSemanticsNode().size.height > initialHeight)
        runOnIdle { assertEquals(entered, viewModel.state.value.title) }
    }

    @Test
    fun gallery_progress_only_ends_when_the_caller_completes_it() = runComposeUiTest {
        val viewModel = DesignSystemGalleryViewModel()
        val progress = runBlocking { getString(Res.string.gallery_progress) }
        val end = runBlocking { getString(Res.string.gallery_end_progress) }
        setContent { DesignSystemGalleryRoot(viewModel = viewModel) }
        onNodeWithText(progress).performScrollTo().performClick()
        onNode(isDialog()).performKeyInput { pressKey(Key.Escape) }
        onNodeWithText(end).assertExists().performClick()
        onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun gallery_icon_controls_use_localized_names_and_static_motion_is_selectable() = runComposeUiTest {
        val viewModel = DesignSystemGalleryViewModel()
        val labels = runBlocking {
            listOf(
                Res.string.gallery_board, Res.string.gallery_eye,
                Res.string.gallery_warning, Res.string.gallery_close,
            ).map { getString(it) }
        }
        val close = runBlocking { getString(Res.string.gallery_close_notice) }
        val static = runBlocking { getString(Res.string.gallery_static_skeleton) }
        setContent { DesignSystemGalleryRoot(viewModel = viewModel) }
        for (label in labels) {
            onNodeWithContentDescription(label).performScrollTo().assertHasClickAction().performClick()
            onNodeWithContentDescription(close).assertExists().performClick()
        }
        onNodeWithContentDescription(static).performScrollTo().performClick()
        onNodeWithContentDescription(static).assertIsOn()
    }
}
