package com.vknxworks.callctrl.ui.components

import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.vknxworks.callctrl.R
import com.vknxworks.callctrl.data.crypto.ProtectedFile
import com.vknxworks.callctrl.ui.theme.CtrlColors
import com.vknxworks.callctrl.ui.theme.CtrlShapes

/**
 * A password dialog's own window: never in screenshots, screen recordings or casts (whatever "Hide in
 * screenshots" says), and no other app's floating window over it.
 */
@Composable
private fun SecretDialogWindow() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.parent as? DialogWindowProvider)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        window?.shield(true)
        onDispose { window?.shield(false) }
    }
}

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: String, last: Boolean, onDone: () -> Unit = {}) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(128)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = if (last) ImeAction.Done else ImeAction.Next),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = CtrlShapes.Field,
        colors = ctrlFieldColors(),
    )
}

/**
 * Asks for a new password, typed twice, for a file that leaves the app. [plainLabel] adds a way out to an
 * unprotected file (the caller warns before writing one).
 */
@Composable
fun NewPasswordDialog(
    title: String,
    body: String,
    confirm: String,
    onDismiss: () -> Unit,
    plainLabel: String? = null,
    onPlain: () -> Unit = {},
    onPassword: (CharArray) -> Unit,
) {
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var tried by remember { mutableStateOf(false) }
    val problem = ProtectedFile.passwordProblem(first, second)
    fun submit() {
        tried = true
        if (problem == null) onPassword(first.toCharArray())
    }
    CtrlAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SecretDialogWindow()
                Text(body, style = MaterialTheme.typography.bodyMedium)
                PasswordField(first, { first = it }, stringResource(R.string.protect_password), last = false)
                PasswordField(second, { second = it }, stringResource(R.string.protect_password_repeat), last = true, onDone = ::submit)
                if (tried && problem != null) {
                    Text(
                        stringResource(if (problem == ProtectedFile.PasswordProblem.TOO_SHORT) R.string.protect_password_short else R.string.protect_password_mismatch),
                        color = CtrlColors.Error, style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (plainLabel != null) {
                    TextButton(onClick = onPlain) { Text(plainLabel, color = CtrlColors.Muted) }
                }
            }
        },
        confirmButton = { TextButton(onClick = ::submit) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
    )
}

/** Asks for the password of a protected file. [error] shows under the field (wrong password); [busy] while it is tried. */
@Composable
fun EnterPasswordDialog(
    title: String,
    body: String,
    confirm: String,
    error: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onPassword: (CharArray) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    fun submit() {
        if (!busy && text.isNotEmpty()) onPassword(text.toCharArray())
    }
    CtrlAlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SecretDialogWindow()
                Text(body, style = MaterialTheme.typography.bodyMedium)
                PasswordField(text, { text = it }, stringResource(R.string.protect_password), last = true, onDone = ::submit)
                if (busy) Text(stringResource(R.string.protect_working), style = MaterialTheme.typography.bodySmall)
                else if (error != null) Text(error, color = CtrlColors.Error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(onClick = ::submit, enabled = !busy && text.isNotEmpty()) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.cancel), color = CtrlColors.Text) } },
    )
}
