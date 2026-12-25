package com.vknxworks.callctrl.data.screening

import android.content.Context
import com.vknxworks.callctrl.data.RulesFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * The screening rules, kept in CallCtrl's own files (`screening.json`, [RulesFile]). Read once per process;
 * the screening service reads the same copy.
 */
class ScreeningStore(context: Context, scope: CoroutineScope, onUnreadable: (Boolean) -> Unit) {
    val file = RulesFile(
        File(context.filesDir, "screening.json"), File(context.noBackupFilesDir, "screening.json.copy"),
        ScreeningConfig.serializer(), ScreeningConfig(), onUnreadable = onUnreadable,
    )
    val config: StateFlow<ScreeningConfig> = file.value

    init {
        scope.launch(Dispatchers.IO) { file.ensureLoaded() }
    }

    /** The rules, read from disk the first time (call off the main thread). */
    fun current(): ScreeningConfig = file.current()

    /** Saves a change; false when it isn't saved ([RulesFile.update]). */
    suspend fun update(transform: (ScreeningConfig) -> ScreeningConfig): Boolean = file.update(transform)

    /** "Forgot PIN?" resets CallCtrl's own settings, the screening rules included. */
    suspend fun reset() = file.reset()
}
