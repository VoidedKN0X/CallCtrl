package com.vknxworks.callctrl.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.callctrl.R
import com.vknxworks.callctrl.container
import com.vknxworks.callctrl.data.RulesFile
import com.vknxworks.callctrl.ui.components.CtrlAlertDialog
import com.vknxworks.callctrl.ui.theme.CtrlColors
import kotlinx.coroutines.launch

/** Over a page whose choices can't be read: says so, tries again, and starts with new ones only when asked to. */
@Composable
fun UnreadableRules(file: RulesFile<*>, @StringRes title: Int, @StringRes body: Int, @StringRes start: Int, @StringRes startBody: Int) {
    val unreadable by file.unreadable.collectAsStateWithLifecycle()
    if (!unreadable) return
    val context = LocalContext.current
    val scope = context.container.appScope
    var asking by remember { mutableStateOf(false) }
    fun say(text: Int) = android.widget.Toast.makeText(context, text, android.widget.Toast.LENGTH_LONG).show()
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, color = CtrlColors.Text)
        Text(stringResource(body), style = MaterialTheme.typography.bodyMedium, color = CtrlColors.Muted)
        Row {
            TextButton(onClick = { scope.launch { file.retry(); if (file.unreadable.value) say(R.string.rules_still) } }) { Text(stringResource(R.string.try_again)) }
            TextButton(onClick = { asking = true }) { Text(stringResource(start), color = CtrlColors.Muted) }
        }
    }
    if (asking) CtrlAlertDialog(
        onDismissRequest = { asking = false },
        title = { Text(stringResource(start)) },
        text = { Text(stringResource(startBody)) },
        confirmButton = { TextButton(onClick = { asking = false; scope.launch { if (!file.startNew()) say(R.string.rules_not_saved) } }) { Text(stringResource(start)) } },
        dismissButton = { TextButton(onClick = { asking = false }) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
    )
}
