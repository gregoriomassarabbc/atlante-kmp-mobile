package com.gregorio.atlante

import com.gregorio.atlante.core.designsystem.GraphiteToastState
import com.gregorio.atlante.core.designsystem.GraphiteToastTone
import com.gregorio.atlante.core.presentation.StateViewModel

internal enum class GalleryOverlay { CenteredDialog, BottomDialog, Progress, SideSheet, BottomSheet }

internal data class DesignSystemGalleryState(
    val title: String = "",
    val description: String = "",
    val loading: Boolean = false,
    val saveError: Boolean = false,
    val selected: Boolean = false,
    val staticSkeleton: Boolean = false,
    val warningDialog: Boolean = false,
    val overlay: GalleryOverlay? = null,
)

internal sealed interface DesignSystemGalleryAction {
    data class TitleChanged(val value: String) : DesignSystemGalleryAction
    data class DescriptionChanged(val value: String) : DesignSystemGalleryAction
    data class LoadingChanged(val value: Boolean) : DesignSystemGalleryAction
    data class SaveErrorChanged(val value: Boolean) : DesignSystemGalleryAction
    data class SelectionChanged(val value: Boolean) : DesignSystemGalleryAction
    data class StaticSkeletonChanged(val value: Boolean) : DesignSystemGalleryAction
    data class WarningDialogChanged(val value: Boolean) : DesignSystemGalleryAction
    data class ShowOverlay(val overlay: GalleryOverlay) : DesignSystemGalleryAction
    data class ShowToast(val message: String, val closeLabel: String, val tone: GraphiteToastTone) : DesignSystemGalleryAction
    data object DismissOverlay : DesignSystemGalleryAction
    data object EndProgress : DesignSystemGalleryAction
}

internal class DesignSystemGalleryViewModel :
    StateViewModel<DesignSystemGalleryState, DesignSystemGalleryAction>(DesignSystemGalleryState()) {
    val toastState = GraphiteToastState()

    override fun onAction(action: DesignSystemGalleryAction) {
        when (action) {
            is DesignSystemGalleryAction.TitleChanged -> updateState { it.copy(title = action.value) }
            is DesignSystemGalleryAction.DescriptionChanged -> updateState { it.copy(description = action.value) }
            is DesignSystemGalleryAction.LoadingChanged -> updateState { it.copy(loading = action.value) }
            is DesignSystemGalleryAction.SaveErrorChanged -> updateState { it.copy(saveError = action.value) }
            is DesignSystemGalleryAction.SelectionChanged -> updateState { it.copy(selected = action.value) }
            is DesignSystemGalleryAction.StaticSkeletonChanged -> updateState { it.copy(staticSkeleton = action.value) }
            is DesignSystemGalleryAction.WarningDialogChanged -> updateState { it.copy(warningDialog = action.value) }
            is DesignSystemGalleryAction.ShowOverlay -> updateState { it.copy(overlay = action.overlay) }
            is DesignSystemGalleryAction.ShowToast -> toastState.show(action.message, action.closeLabel, action.tone)
            DesignSystemGalleryAction.DismissOverlay -> updateState {
                if (it.overlay == GalleryOverlay.Progress) it else it.copy(overlay = null)
            }
            DesignSystemGalleryAction.EndProgress -> updateState {
                if (it.overlay == GalleryOverlay.Progress) it.copy(overlay = null) else it
            }
        }
    }
}
