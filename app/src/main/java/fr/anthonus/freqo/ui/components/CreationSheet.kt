package fr.anthonus.freqo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.anthonus.freqo.data.model.Space
import fr.anthonus.freqo.data.model.Task
import fr.anthonus.freqo.ui.viewmodel.CreationType
import fr.anthonus.freqo.ui.viewmodel.CreationUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreationSheet(
    uiState: CreationUiState,
    onTaskChange: (Task) -> Unit,
    onSpaceChange: (Space) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    // No half-open state: the sheet takes the height of its content
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    // Animate the sheet down before removing it
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            sheetState.hide()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        // Scrolls when the content no longer fits, e.g. when the keyboard is open
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            when (uiState.type) {
                CreationType.TASK -> TaskForm(
                    task = uiState.taskDraft,
                    ruleErrors = uiState.ruleErrors,
                    onTaskChange = onTaskChange,
                    onSave = onSave
                )
                CreationType.SPACE -> SpaceForm(
                    space = uiState.spaceDraft,
                    onSpaceChange = onSpaceChange,
                    onSave = onSave
                )
                null -> {}
            }

            uiState.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }
        }
    }
}