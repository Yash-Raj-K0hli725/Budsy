package com.cranoxz.budsy.widget

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.cranoxz.budsy.widget.domain.WidgetModel
import kotlinx.coroutines.launch

class TranscriptionActivity : ComponentActivity() {
    private val viewmodel: WidgetModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                ContextCompat.getColor(this, android.R.color.transparent),
                ContextCompat.getColor(this, android.R.color.transparent),
                { resource -> false })
        )
        val canUseMic = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            @OptIn(ExperimentalMaterial3Api::class)
            MaterialTheme {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val transcript by viewmodel.transcript.collectAsStateWithLifecycle()
                val speechStatus by viewmodel.speechStatus.collectAsStateWithLifecycle()
                val isListening by viewmodel.isListening.collectAsStateWithLifecycle()
                val scope = LocalLifecycleOwner.current.lifecycleScope
                val permissionLauncher =
                    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                        if (granted) viewmodel.startListening()
                        else viewmodel.changeStatus("Microphone permission is required.")
                    }
                LaunchedEffect(Unit) {
                    if (canUseMic) viewmodel.startListening()
                    else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
                TranscriptionBottomSheet(
                    state = sheetState,
                    transcript = transcript,
                    status = speechStatus,
                    isListening = isListening,
                    onStartListening = viewmodel::startListening,
                    onStopListening = {
                        viewmodel.stopListening()
                        scope.launch {
                            sheetState.hide()
                        }
                    },
                    onDismissFinished = ::finishWithoutAnimation
                )
            }
        }
    }

    private fun finishWithoutAnimation() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
            return
        }
        overridePendingTransition(0, 0)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TranscriptionBottomSheet(
    state: SheetState,
    transcript: String,
    status: String,
    isListening: Boolean,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onDismissFinished: () -> Unit
) {

    ModalBottomSheet(
        onDismissRequest = onDismissFinished,
        sheetState = state,
        dragHandle = { BottomSheetDefaults.DragHandle() }) {

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = status,
                style = MaterialTheme.typography.headlineSmall,
                color = if (isListening) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = transcript.ifBlank { "Speak now..." },
                color = if (transcript.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface
            )
        }

    }
}