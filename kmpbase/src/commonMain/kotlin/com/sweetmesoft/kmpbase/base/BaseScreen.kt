package com.sweetmesoft.kmpbase.base

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sweetmesoft.kmpbase.controls.LoadingView
import com.sweetmesoft.kmpbase.controls.alerts.AlertConfirm
import com.sweetmesoft.kmpbase.controls.alerts.AlertList
import com.sweetmesoft.kmpbase.controls.alerts.AlertProgress
import com.sweetmesoft.kmpbase.controls.alerts.AlertPrompt
import com.sweetmesoft.kmpbase.controls.alerts.AlertView
import com.sweetmesoft.kmpbase.objects.IconAction
import com.sweetmesoft.kmpbase.tools.SetNavigationBarColor
import com.sweetmesoft.kmpbase.tools.SetStatusBarColor
import com.sweetmesoft.kmpbase.tools.emptyFunction
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check

@Composable
fun BaseScreen(
    title: String = "",
    showTop: Boolean = false,
    modifier: Modifier = Modifier,
    fabAction: () -> Unit = emptyFunction,
    fabIcon: ImageVector = TablerIcons.Outlined.Check,
    toolbarColor: Color = MaterialTheme.colorScheme.surface,
    onToolbarColor: Color = MaterialTheme.colorScheme.onSurface,
    statusDarkIcons: Boolean = !isSystemInDarkTheme(),
    navigationDarkIcons: Boolean = !isSystemInDarkTheme(),
    navigationColor: Color = Color.Transparent,
    iconActions: List<IconAction> = listOf(),
    roundedCorners: Boolean = false,
    cornerRadius: Dp = 32.dp,
    header: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    ScreenContent(
        modifier,
        title,
        showTop,
        fabAction,
        fabIcon,
        toolbarColor,
        onToolbarColor,
        statusDarkIcons,
        navigationDarkIcons,
        navigationColor,
        iconActions,
        roundedCorners,
        cornerRadius,
        header
    ) {
        content(it)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenContent(
    modifier: Modifier,
    title: String,
    showTop: Boolean,
    fabAction: () -> Unit,
    fabIcon: ImageVector,
    toolbarColor: Color,
    onToolbarColor: Color,
    statusDarkIcons: Boolean,
    navigationDarkIcons: Boolean,
    navigationColor: Color,
    iconActions: List<IconAction> = listOf(),
    roundedCorners: Boolean = false,
    cornerRadius: Dp = 32.dp,
    header: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    SetStatusBarColor(toolbarColor, statusDarkIcons)
    SetNavigationBarColor(navigationColor, navigationDarkIcons)
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier.fillMaxSize().background(toolbarColor),
        topBar = {
            if (title.isNotEmpty() || showTop) {
                CustomToolbar(title, iconActions, toolbarColor, onToolbarColor)
            }
        },
        floatingActionButton = {
            if (fabAction != emptyFunction) {
                Box(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                    FloatingActionButton(onClick = fabAction) {
                        Icon(
                            imageVector = fabIcon,
                            contentDescription = "fabIcon",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }) {
        BaseScreenContainer(
            modifier = Modifier.padding(it),
            toolbarColor = toolbarColor,
            onToolbarColor = onToolbarColor,
            roundedCorners = roundedCorners,
            cornerRadius = cornerRadius,
            header = header
        ) {
            content(it)
        }

        AlertView()
        AlertConfirm()
        AlertList()
        AlertPrompt()
        AlertProgress()
    }

    LoadingView()
}

@Composable
internal fun BaseScreenContainer(
    modifier: Modifier = Modifier,
    toolbarColor: Color,
    onToolbarColor: Color,
    roundedCorners: Boolean,
    cornerRadius: Dp,
    header: (@Composable () -> Unit)?,
    content: @Composable () -> Unit
) {
    if (roundedCorners || header != null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(toolbarColor)
        ) {
            if (header != null) {
                CompositionLocalProvider(LocalContentColor provides onToolbarColor) {
                    header()
                }
            }

            val shape = if (roundedCorners) {
                RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
            } else {
                RectangleShape
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = shape,
                color = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize()
        ) {
            content()
        }
    }
}