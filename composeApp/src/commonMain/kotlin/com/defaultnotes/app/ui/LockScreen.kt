package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.model.hashPin
import com.defaultnotes.app.model.isValidPinFormat
import com.defaultnotes.app.model.makePinSalt
import com.defaultnotes.app.model.verifyPin

/**
 * Full-screen numeric PIN pad used for unlocking the app.
 * Displays masked dots and auto-verifies when 4–8 digits are submitted.
 */
@Composable
fun PinUnlockScreen(
    expectedHash: String,
    salt: String,
    onUnlocked: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        if (verifyPin(pin, expectedHash, salt)) {
            error = null
            pin = ""
            onUnlocked()
        } else {
            error = strings.pinWrongMsg
            pin = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            AppText(text = strings.unlockTitle, style = styles.title2, color = palette.onSurface)
            Spacer(Modifier.height(8.dp))
            AppText(text = strings.unlockHint, style = styles.body2, color = palette.onSurfaceVariant)
            Spacer(Modifier.height(28.dp))
            // PIN dots
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(8) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index < pin.length) 18.dp else 14.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    index < pin.length -> palette.primary
                                    index < maxOf(4, pin.length) -> palette.outline.copy(alpha = 0.5f)
                                    else -> palette.outline.copy(alpha = 0.2f)
                                },
                            ),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            AppText(
                text = error ?: " ",
                style = styles.footnote1,
                color = if (error != null) palette.error else palette.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    row.forEach { label ->
                        Box(
                            modifier = Modifier
                                .padding(6.dp)
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(if (label.isEmpty()) androidx.compose.ui.graphics.Color.Transparent else palette.surfaceVariant.copy(alpha = 0.45f))
                                .clickable(enabled = label.isNotEmpty()) {
                                    when (label) {
                                        "⌫" -> { if (pin.isNotEmpty()) { pin = pin.dropLast(1); error = null } }
                                        else -> if (pin.length < 8) {
                                            pin += label
                                            error = null
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (label.isNotEmpty()) {
                                AppText(text = label, style = styles.title3, color = palette.onSurface, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            AppButton(
                onClick = { submit() },
                enabled = pin.length >= 4,
                primary = true,
                modifier = Modifier.fillMaxWidth(0.6f),
            ) {
                AppText(strings.unlockBtn)
            }
        }
    }
}

/**
 * Dialog for setting a new PIN, confirming an existing PIN to disable, or changing PIN.
 * mode: "set" (new pin twice), "change" (old pin + new pin + confirm), "disable" (old pin).
 * onResult returns Triple(newHash, newSalt, isCleared) or null when cancelled/failed;
 * caller saves via onSettingsChange.
 */
@Composable
fun PinManageDialog(
    show: Boolean,
    mode: String, // "set" | "change" | "disable"
    currentHash: String,
    currentSalt: String,
    onDismiss: () -> Unit,
    onApply: (hash: String, salt: String) -> Unit,
    onMessage: (String) -> Unit,
) {
    if (!show) return
    val strings = appStrings()
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val needsOld = mode != "set"
    val needsNew = mode != "disable"

    AppDialog(
        show = show,
        title = strings.pinLockTitle,
        summary = strings.pinLockDisabledSummary,
        onDismissRequest = onDismiss,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (needsOld) {
                AppTextField(
                    value = oldPin,
                    onValueChange = { oldPin = it.filter { ch -> ch.isDigit() }.take(8); localError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.pinOldLabel,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                Spacer(Modifier.height(8.dp))
            }
            if (needsNew) {
                AppTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter { ch -> ch.isDigit() }.take(8); localError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.pinInputLabel,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
                Spacer(Modifier.height(8.dp))
                AppTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it.filter { ch -> ch.isDigit() }.take(8); localError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = strings.pinConfirmLabel,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
            }
            localError?.let {
                Spacer(Modifier.height(8.dp))
                AppText(text = it, style = appTextStyles().footnote1, color = appColors().error)
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AppTextButton(text = strings.cancel, onClick = onDismiss, modifier = Modifier.weight(1f))
                AppButton(
                    onClick = {
                        if (needsOld && !verifyPin(oldPin, currentHash, currentSalt)) {
                            localError = strings.pinWrongMsg
                            return@AppButton
                        }
                        if (!needsNew) {
                            onApply("", "")
                            onMessage(strings.pinDisabledMsg)
                            onDismiss()
                            return@AppButton
                        }
                        if (!isValidPinFormat(newPin) || newPin != confirmPin) {
                            localError = strings.pinMismatchMsg
                            return@AppButton
                        }
                        val seed = com.defaultnotes.app.data.currentTimeMillis()
                        val salt = makePinSalt(seed)
                        onApply(hashPin(newPin, salt), salt)
                        onMessage(if (mode == "change") strings.pinChangedMsg else strings.pinEnabledMsg)
                        onDismiss()
                    },
                    primary = true,
                    modifier = Modifier.weight(1f),
                ) {
                    AppText(strings.confirm)
                }
            }
        }
    }
}
