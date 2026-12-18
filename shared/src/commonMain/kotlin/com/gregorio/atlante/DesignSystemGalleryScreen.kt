package com.gregorio.atlante

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import atlante.shared.generated.resources.*
import com.gregorio.atlante.core.designsystem.*
import com.gregorio.atlante.core.designsystem.tokens.GraphiteColors
import com.gregorio.atlante.core.designsystem.tokens.GraphiteTypography
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun DesignSystemGalleryRoot(viewModel: DesignSystemGalleryViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GraphiteTheme(isSystemInDarkTheme()) { colors ->
        DesignSystemGalleryScreen(state, viewModel::onAction, viewModel.toastState, colors)
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
internal fun DesignSystemGalleryScreen(
    state: DesignSystemGalleryState,
    onAction: (DesignSystemGalleryAction) -> Unit,
    toastState: GraphiteToastState,
    colors: GraphiteColors,
) {
    Surface(Modifier.fillMaxSize(), color = colors.bgCanvas, contentColor = colors.textPrimary) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val windowSizeClass = WindowSizeClass.calculateFromSize(DpSize(maxWidth, maxHeight))
            Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
                GraphiteAdaptiveContent(
                    windowSizeClass,
                    compact = { GalleryBody(state, onAction, colors, 16.dp) },
                    medium = { GalleryBody(state, onAction, colors, 24.dp) },
                    expanded = { GalleryBody(state, onAction, colors, 32.dp) },
                )
                GraphiteToastHost(toastState, colors, Modifier.align(Alignment.BottomCenter).padding(16.dp))
            }
        }
    }
    GalleryOverlayContent(
        state.overlay, state.warningDialog,
        onDismiss = { onAction(DesignSystemGalleryAction.DismissOverlay) },
        onEndProgress = { onAction(DesignSystemGalleryAction.EndProgress) },
        colors = colors,
    )
}

@Composable
private fun GalleryBody(
    state: DesignSystemGalleryState,
    onAction: (DesignSystemGalleryAction) -> Unit,
    colors: GraphiteColors,
    padding: Dp,
) {
    val closeNotice = stringResource(Res.string.gallery_close_notice)
    val success = stringResource(Res.string.gallery_success_toast)
    val error = stringResource(Res.string.gallery_error_toast)
    val nativeReducedMotion = rememberGraphiteReducedMotion()
    GraphiteDescriptionBody(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(padding), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                stringResource(Res.string.gallery_title),
                style = GraphiteTypography.headingPage,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(Res.string.gallery_development_only), color = colors.textMuted)
            GallerySection(Res.string.gallery_buttons) {
                GalleryCheckbox(Res.string.gallery_loading, state.loading, colors) {
                    onAction(DesignSystemGalleryAction.LoadingChanged(it))
                }
                for ((variant, label) in listOf(
                    GraphiteButtonVariant.Primary to Res.string.gallery_primary,
                    GraphiteButtonVariant.Secondary to Res.string.gallery_secondary,
                    GraphiteButtonVariant.Destructive to Res.string.gallery_destructive,
                    GraphiteButtonVariant.Text to Res.string.gallery_text,
                )) {
                    GraphiteButton(
                        stringResource(label),
                        { onAction(DesignSystemGalleryAction.ShowToast(success, closeNotice, GraphiteToastTone.Success)) },
                        colors,
                        variant = variant,
                        loading = state.loading,
                    )
                }
                GraphiteButton(
                    stringResource(Res.string.gallery_compact), {}, colors,
                    size = GraphiteButtonSize.Compact, variant = GraphiteButtonVariant.Secondary,
                )
                GraphiteButton(stringResource(Res.string.gallery_disabled), {}, colors, enabled = false)
            }
            GallerySection(Res.string.gallery_fields) {
                GalleryCheckbox(Res.string.gallery_save_error, state.saveError, colors) {
                    onAction(DesignSystemGalleryAction.SaveErrorChanged(it))
                }
                val message = if (state.saveError) stringResource(Res.string.gallery_error_message) else null
                GraphiteTextField(
                    state.title, { onAction(DesignSystemGalleryAction.TitleChanged(it)) },
                    stringResource(Res.string.gallery_field_title), colors,
                    multiline = true, isError = state.saveError, message = message,
                )
                GraphiteTextField(
                    state.description, { onAction(DesignSystemGalleryAction.DescriptionChanged(it)) },
                    stringResource(Res.string.gallery_field_description), colors,
                    multiline = true, isError = state.saveError, message = message,
                )
            }
            GallerySection(Res.string.gallery_utilities) {
                GraphiteChip(stringResource(Res.string.gallery_accent), GraphiteChipTone.Accent, colors)
                GraphiteChip(stringResource(Res.string.gallery_success), GraphiteChipTone.Success, colors)
                GraphiteChip(stringResource(Res.string.gallery_warning), GraphiteChipTone.Warning, colors)
                for ((tone, label) in listOf(
                    GraphiteFeedbackTone.Error to Res.string.gallery_error,
                    GraphiteFeedbackTone.Warning to Res.string.gallery_warning,
                    GraphiteFeedbackTone.Success to Res.string.gallery_success,
                )) {
                    GraphiteBanner(stringResource(label), stringResource(Res.string.gallery_message), tone, colors)
                }
                GalleryCheckbox(Res.string.gallery_selected, state.selected, colors) {
                    onAction(DesignSystemGalleryAction.SelectionChanged(it))
                }
                GraphiteNavigationItem(
                    stringResource(Res.string.gallery_board), GraphiteIcon.Board, state.selected,
                    { onAction(DesignSystemGalleryAction.SelectionChanged(!state.selected)) }, colors,
                )
            }
            GallerySection(Res.string.gallery_icons) {
                for ((icon, label) in listOf(
                    GraphiteIcon.Board to Res.string.gallery_board,
                    GraphiteIcon.Eye to Res.string.gallery_eye,
                    GraphiteIcon.Warning to Res.string.gallery_warning,
                    GraphiteIcon.Close to Res.string.gallery_close,
                )) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GraphiteIconButton(
                            icon,
                            { onAction(DesignSystemGalleryAction.ShowToast(success, closeNotice, GraphiteToastTone.Success)) },
                            stringResource(label),
                        )
                        Text(stringResource(label))
                    }
                }
            }
            GallerySection(Res.string.gallery_toasts) {
                GraphiteButton(
                    success,
                    { onAction(DesignSystemGalleryAction.ShowToast(success, closeNotice, GraphiteToastTone.Success)) },
                    colors,
                )
                GraphiteButton(
                    error,
                    { onAction(DesignSystemGalleryAction.ShowToast(error, closeNotice, GraphiteToastTone.Error)) },
                    colors, variant = GraphiteButtonVariant.Secondary,
                )
            }
            GallerySection(Res.string.gallery_skeletons) {
                GalleryCheckbox(Res.string.gallery_static_skeleton, state.staticSkeleton, colors) {
                    onAction(DesignSystemGalleryAction.StaticSkeletonChanged(it))
                }
                for (shape in GraphiteSkeletonShape.entries) {
                    GraphiteSkeleton(shape, colors, reducedMotion = state.staticSkeleton || nativeReducedMotion)
                }
            }
            GallerySection(Res.string.gallery_overlays) {
                GalleryCheckbox(Res.string.gallery_warning_dialog, state.warningDialog, colors) {
                    onAction(DesignSystemGalleryAction.WarningDialogChanged(it))
                }
                for ((overlay, label) in listOf(
                    GalleryOverlay.CenteredDialog to Res.string.gallery_centered_dialog,
                    GalleryOverlay.BottomDialog to Res.string.gallery_bottom_dialog,
                    GalleryOverlay.Progress to Res.string.gallery_progress,
                    GalleryOverlay.SideSheet to Res.string.gallery_side_sheet,
                    GalleryOverlay.BottomSheet to Res.string.gallery_bottom_sheet,
                )) {
                    GraphiteButton(
                        stringResource(label), { onAction(DesignSystemGalleryAction.ShowOverlay(overlay)) }, colors,
                        variant = GraphiteButtonVariant.Secondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryOverlayContent(
    overlay: GalleryOverlay?,
    warning: Boolean,
    onDismiss: () -> Unit,
    onEndProgress: () -> Unit,
    colors: GraphiteColors,
) {
    if (overlay == null) return
    if (overlay == GalleryOverlay.SideSheet || overlay == GalleryOverlay.BottomSheet) {
        GraphiteSheet(
            kicker = stringResource(Res.string.gallery_title),
            title = stringResource(
                if (overlay == GalleryOverlay.SideSheet) Res.string.gallery_side_sheet else Res.string.gallery_bottom_sheet
            ),
            closeContentDescription = stringResource(Res.string.gallery_close_sheet),
            onDismissRequest = onDismiss,
            layout = if (overlay == GalleryOverlay.SideSheet) GraphiteSheetLayout.Side else GraphiteSheetLayout.Bottom,
            colors = colors,
            footer = {
                GraphiteButton(
                    stringResource(Res.string.gallery_close),
                    onDismiss,
                    colors, variant = GraphiteButtonVariant.Secondary,
                )
            },
        ) { Text(stringResource(Res.string.gallery_message)) }
        return
    }
    val progress = overlay == GalleryOverlay.Progress
    GraphiteDialog(
        kicker = stringResource(Res.string.gallery_title),
        title = stringResource(if (progress) Res.string.gallery_progress else Res.string.gallery_overlays),
        closeContentDescription = stringResource(Res.string.gallery_close_dialog),
        onDismissRequest = onDismiss,
        layout = if (overlay == GalleryOverlay.BottomDialog) GraphiteDialogLayout.Bottom else GraphiteDialogLayout.Centered,
        tone = if (warning && !progress) GraphiteDialogTone.Warning else GraphiteDialogTone.Neutral,
        colors = colors,
        progress = progress,
        footer = {
            GraphiteButton(
                stringResource(if (progress) Res.string.gallery_end_progress else Res.string.gallery_close),
                if (progress) onEndProgress else onDismiss,
                colors, variant = GraphiteButtonVariant.Secondary,
            )
        },
    ) { Text(stringResource(Res.string.gallery_message)) }
}

@Composable
private fun GallerySection(title: StringResource, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), style = GraphiteTypography.headingSection, modifier = Modifier.semantics { heading() })
        content()
    }
}

@Composable
private fun GalleryCheckbox(label: StringResource, checked: Boolean, colors: GraphiteColors, onChange: (Boolean) -> Unit) {
    val text = stringResource(label)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GraphiteCheckbox(checked, onChange, text, colors)
        Text(text)
    }
}

@Preview(name = "Gallery light", widthDp = 390, heightDp = 844)
@Composable
private fun GalleryLightPreview() {
    GraphiteTheme(false) { colors ->
        DesignSystemGalleryScreen(DesignSystemGalleryState(), {}, remember { GraphiteToastState() }, colors)
    }
}

@Preview(name = "Gallery dark loading", widthDp = 390, heightDp = 844, uiMode = 0x20)
@Composable
private fun GalleryDarkLoadingPreview() {
    GraphiteTheme(true) { colors ->
        DesignSystemGalleryScreen(
            DesignSystemGalleryState(loading = true, saveError = true), {}, remember { GraphiteToastState() }, colors,
        )
    }
}

@Preview(name = "Gallery large text", widthDp = 1_024, heightDp = 768, fontScale = 2f)
@Composable
private fun GalleryLargeTextPreview() {
    GraphiteTheme(false) { colors ->
        DesignSystemGalleryScreen(
            DesignSystemGalleryState(staticSkeleton = true), {}, remember { GraphiteToastState() }, colors,
        )
    }
}
