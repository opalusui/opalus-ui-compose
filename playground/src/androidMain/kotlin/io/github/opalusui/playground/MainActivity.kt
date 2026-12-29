package io.github.opalusui.playground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Playground(
                predictiveBackHandler = { enabled, onProgress, onCancel, onCommit ->
                    PredictiveBackHandler(enabled = enabled) { progress ->
                        try {
                            progress.collect { backEvent ->
                                onProgress(backEvent.progress)
                            }
                            onCommit()
                        } catch (_: CancellationException) {
                            onCancel()
                        }
                    }
                }
            )
        }
    }
}
