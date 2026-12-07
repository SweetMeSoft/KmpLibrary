package com.sweetmesoft.kmpbase.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.sweetmesoft.kmpbase.controls.alerts.PopupHandler
import com.sweetmesoft.kmpbase.tools.BackHandler
import kmplibrary.kmpbase.generated.resources.Loading
import kmplibrary.kmpbase.generated.resources.Res
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoadingView() {
    val isLoading = PopupHandler.isLoading
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    if (isLoading) {
        BackHandler(enabled = true) { }
    }

    AnimatedVisibility(
        visible = isLoading, enter = fadeIn(), exit = fadeOut()
    ) {
        val focusRequester = remember { FocusRequester() }

        LaunchedEffect(isLoading) {
            if (isLoading) {
                focusManager.clearFocus(force = true)
                focusRequester.requestFocus()
                keyboardController?.hide()
            } else {
                focusManager.clearFocus(force = true)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
                .onPreviewKeyEvent { it.key != Key.Back }
                .onKeyEvent { it.key != Key.Back }
                .focusRequester(focusRequester)
                .focusable()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = if (PopupHandler.accentColor == Color.Unspecified) MaterialTheme.colorScheme.primary else PopupHandler.accentColor
                )
                Text(text = stringResource(Res.string.Loading) + "...", color = Color.White)
            }
        }
    }
}