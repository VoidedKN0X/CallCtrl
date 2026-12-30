package com.vknxworks.callctrl.ui.dialer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.vknxworks.callctrl.ui.components.textLines
import com.vknxworks.callctrl.ui.theme.EggKind
import com.vknxworks.callctrl.ui.theme.rememberEgg

import android.media.AudioManager
import android.media.ToneGenerator
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.callctrl.R
import com.vknxworks.callctrl.container
import com.vknxworks.callctrl.data.CallAccount
import com.vknxworks.callctrl.data.Person
import com.vknxworks.callctrl.data.Phone
import com.vknxworks.callctrl.ui.common.ContactAvatar
import com.vknxworks.callctrl.ui.components.CtrlWordmark
import com.vknxworks.callctrl.ui.components.ProfileButton
import com.vknxworks.callctrl.ui.components.bottomClearance
import com.vknxworks.callctrl.ui.theme.CtrlColors
import com.vknxworks.callctrl.ui.theme.CtrlShapes
import com.vknxworks.callctrl.ui.theme.CtrlType
import com.vknxworks.callctrl.ui.theme.Gutter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What the contacts say about the digits typed so far: up to three suggestions, and whose number it is. */
private class KeypadLookup(val number: String, val matches: List<Person>, val known: Person?)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeypadScreen() {
    val context = LocalContext.current
    val c = context.container
    val view = LocalView.current
    val settings by c.settings.settings.collectAsStateWithLifecycle()
    val people by c.contacts.people.collectAsStateWithLifecycle()
    val calls by c.history.calls.collectAsStateWithLifecycle()
    val pending by c.dialNumber.collectAsStateWithLifecycle()
    var number by rememberSaveable { mutableStateOf("") }
    // Easter egg: the secret code *#*#2255#*#* (2255 spells CALL) typed on the keypad.
    val egg = rememberEgg()
    val hello = stringResource(R.string.egg_call_code)
    LaunchedEffect(number) { if (number == "*#*#2255#*#*") egg.fire(hello, EggKind.Confetti) }
    var sims by remember { mutableStateOf<List<CallAccount>?>(null) }

    LaunchedEffect(pending) {
        pending?.let { number = it; c.dialNumber.value = null }
    }

    // Key tones follow both CallCtrl's switch and Android's own "Dial pad tones" setting.
    val tones = remember(settings.keypadTones) {
        val system = runCatching { Settings.System.getInt(context.contentResolver, Settings.System.DTMF_TONE_WHEN_DIALING, 1) == 1 }.getOrDefault(true)
        if (settings.keypadTones && system) runCatching { ToneGenerator(AudioManager.STREAM_DTMF, 70) }.getOrNull() else null
    }
    DisposableEffect(tones) { onDispose { tones?.release() } }

    fun tone(ch: Char) {
        val t = tones ?: return
        val id = when (ch) {
            in '0'..'9' -> ToneGenerator.TONE_DTMF_0 + (ch - '0')
            '*' -> ToneGenerator.TONE_DTMF_S
            '#' -> ToneGenerator.TONE_DTMF_P
            else -> return
        }
        runCatching { t.startTone(id, 120) }
    }

    fun call(n: String) {
        startCall(context, n) { sims = it }
    }

    // Worked out off the main thread, so a key press never waits for a walk through every contact. Until the
    // answer for the newest digit is in (a moment later), the one for the digits before it stays on screen.
    val lookup by produceState(KeypadLookup("", emptyList(), null), number, people) {
        val typed = number
        val all = people
        value = if (typed.isEmpty()) KeypadLookup("", emptyList(), null) else withContext(Dispatchers.Default) {
            KeypadLookup(
                typed,
                all.asSequence().filter { it.matchesDigits(typed) }.take(3).toList(),
                all.firstOrNull { p -> p.phones.any { Phone.same(it.number, typed) } },
            )
        }
    }
    val matches = if (number.isEmpty()) emptyList() else lookup.matches
    // Whose number this is (the name under the number): only ever the answer for exactly these digits.
    val known = if (number.isNotEmpty() && lookup.number == number) lookup.known else null
    // "Add to contacts" goes by the latest answer, so the row doesn't blink off and on with every digit.
    val unknownNumber = number.isNotEmpty() && lookup.known == null

    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding()) {
        val compact = maxHeight < 640.dp
        // On its side a phone is too low for all of it under each other: the last row of keys and the call button were off the screen.
        val beside = maxHeight < 480.dp && maxWidth > maxHeight
        val asks = number.isNotBlank() && unknownNumber && number.count { it.isDigit() } >= 3
        // Beside the keys and with large text there is no room for two buttons in one row: under each other, and they scroll with the matches.
        val stacked = beside && LocalDensity.current.fontScale >= 1.3f

        val top: @Composable ColumnScope.() -> Unit = {
            // Wordmark and profile picture (no big title: the keypad needs the room).
            Row(Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                CtrlWordmark("Call", Modifier.weight(1f))
                ProfileButton()
            }

            // Suggestions: contacts whose name (on the keypad letters) or number matches.
            Column(
                Modifier.fillMaxWidth().weight(1f).clipToBounds().verticalScroll(rememberScrollState(), reverseScrolling = stacked).padding(horizontal = Gutter, vertical = 8.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                matches.forEach { p -> Suggestion(p, number) { n -> number = n; call(n) } }
                if (asks && stacked) {
                    SmallAction(Icons.Outlined.PersonAdd, stringResource(R.string.add_to_contacts), Modifier.fillMaxWidth()) { addToContacts(context, number) }
                    Spacer(Modifier.height(8.dp))
                    SmallAction(Icons.Outlined.ChatBubbleOutline, stringResource(R.string.message), Modifier.fillMaxWidth()) { sendMessage(context, number) }
                }
            }
            // Below the matches, not among them: they took the room first, and these two were squeezed flat.
            if (asks && !stacked) {
                Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction(Icons.Outlined.PersonAdd, stringResource(R.string.add_to_contacts), Modifier.weight(1f)) { addToContacts(context, number) }
                    SmallAction(Icons.Outlined.ChatBubbleOutline, stringResource(R.string.message), Modifier.weight(1f)) { sendMessage(context, number) }
                }
            }

            // The number
            Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(44.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (number.isEmpty()) "" else Phone.format(context, number).ifBlank { number },
                        style = CtrlType.Readout.copy(fontSize = if (number.length > 14) 26.sp else 34.sp),
                        color = CtrlColors.Text,
                        maxLines = textLines(1),
                        overflow = TextOverflow.StartEllipsis,
                        textAlign = TextAlign.Center,
                    )
                    known?.let { Text(it.name, style = CtrlType.Data, color = CtrlColors.AccentText, maxLines = textLines(1), overflow = TextOverflow.Ellipsis) }
                }
                if (number.isNotEmpty()) {
                    Box(
                        Modifier.size(44.dp).clip(CtrlShapes.Control)
                            .combinedClickable(
                                onClickLabel = stringResource(R.string.backspace),
                                role = Role.Button,
                                onLongClick = { view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); number = "" },
                                onClick = { number = number.dropLast(1) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.AutoMirrored.Outlined.Backspace, stringResource(R.string.backspace), Modifier.size(24.dp), tint = CtrlColors.Muted) }
                } else Spacer(Modifier.size(44.dp))
            }
        }

        val keys: @Composable () -> Unit = {
            DialPad(
                onKey = { ch -> if (number.length < 64) number += ch; tone(ch) },
                onLongKey = { ch ->
                    when (ch) {
                        // Long-press 0: "+" for international numbers.
                        '0' -> number = number.dropLast(1) + "+"
                        // Long-press 1 with nothing typed: voicemail.
                        '1' -> if (number.length <= 1) {
                            number = ""
                            if (!Phone.callVoicemail(context)) android.widget.Toast.makeText(context, context.getString(R.string.voicemail_failed), android.widget.Toast.LENGTH_SHORT).show()
                        }
                        // Long-press 2 to 9 with nothing else typed: speed dial.
                        in '2'..'9' -> if (number.length <= 1) {
                            val entry = settings.speedDial.firstOrNull { it.key == ch - '0' }
                            number = ""
                            if (entry != null) {
                                call(entry.number)
                            } else {
                                android.widget.Toast.makeText(context, context.getString(R.string.speed_dial_unset, ch.toString()), android.widget.Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier.widthIn(max = 440.dp).padding(horizontal = Gutter, vertical = 8.dp),
                keyHeight = if (compact) 54.dp else 64.dp,
                haptics = settings.keypadHaptics,
            )
        }

        val callButton: @Composable () -> Unit = {
            // Call: with nothing typed, the first tap brings back the last number you called.
            val label = stringResource(R.string.action_call)
            Box(
                Modifier.padding(top = 6.dp).size(width = 132.dp, height = if (compact) 58.dp else 66.dp).clip(CtrlShapes.Hero).background(CtrlColors.Accent)
                    .clickable(role = Role.Button, onClickLabel = label) {
                        if (number.isBlank()) {
                            calls.firstOrNull { it.type == android.provider.CallLog.Calls.OUTGOING_TYPE && it.number.isNotBlank() }?.let { number = it.number }
                        } else call(number)
                    },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Call, label, Modifier.size(30.dp), tint = CtrlColors.OnAccent) }
        }

        if (beside) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxHeight().bottomClearance(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    top()
                    callButton()
                }
                // As high as the window: with a very low one the keys scroll.
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).bottomClearance(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) { keys() }
            }
        } else {
            Column(Modifier.fillMaxSize().bottomClearance(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                top()
                keys()
                callButton()
            }
        }
    }

    sims?.let { list ->
        SimSheet(list, onDismiss = { sims = null }) { a ->
            sims = null
            if (!Phone.call(context, number, a.handle)) android.widget.Toast.makeText(context, context.getString(R.string.call_failed), android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
private fun Suggestion(p: Person, typed: String, onCall: (String) -> Unit) {
    val context = LocalContext.current
    val digits = typed.filter { it.isDigit() }
    val phone = p.phones.firstOrNull { it.number.filter { c -> c.isDigit() }.contains(digits) } ?: p.phones.firstOrNull { it.primary } ?: p.phones.first()
    Row(
        Modifier.fillMaxWidth().clip(CtrlShapes.Card).clickable { onCall(phone.number) }.padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContactAvatar(p.name, p.photoUri, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.name, style = MaterialTheme.typography.bodyLarge, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
            Text(Phone.format(context, phone.number), style = CtrlType.Data, color = CtrlColors.Muted, maxLines = textLines(1), overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Outlined.Call, null, Modifier.size(20.dp), tint = CtrlColors.AccentText)
    }
}

@Composable
private fun SmallAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.heightIn(min = 44.dp).clip(CtrlShapes.Control).background(CtrlColors.Surface).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, Modifier.size(18.dp), tint = CtrlColors.AccentText)
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = CtrlColors.Text, maxLines = textLines(2), overflow = TextOverflow.Ellipsis)
    }
}
