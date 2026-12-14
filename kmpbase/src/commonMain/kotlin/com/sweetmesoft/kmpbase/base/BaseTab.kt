package com.sweetmesoft.kmpbase.base

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.sweetmesoft.kmpbase.objects.IconAction
import com.sweetmesoft.kmpbase.tools.emptyFunction
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check

data class BaseTabOptions(
    val title: String,
    val icon: Painter? = null,
    val showTop: Boolean = false,
    val modifier: Modifier = Modifier,
    var fabAction: () -> Unit = emptyFunction,
    val fabIcon: ImageVector = TablerIcons.Outlined.Check,
    val toolbarColor: Color,
    val onToolbarColor: Color,
    val statusDarkIcons: Boolean,
    val navigationDarkIcons: Boolean,
    var navigationColor: Color,
    val iconActions: List<IconAction> = listOf(),
    val roundedCorners: Boolean = false,
    val cornerRadius: Dp = 32.dp,
    val header: (@Composable () -> Unit)? = null
)

@Composable
fun defaultBaseTabOptions(
    title: String = "",
    icon: Painter? = null,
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
    header: (@Composable () -> Unit)? = null
): BaseTabOptions {
    return BaseTabOptions(
        title = title,
        icon = icon,
        showTop = showTop,
        modifier = modifier,
        fabAction = fabAction,
        fabIcon = fabIcon,
        toolbarColor = toolbarColor,
        onToolbarColor = onToolbarColor,
        statusDarkIcons = statusDarkIcons,
        navigationDarkIcons = navigationDarkIcons,
        navigationColor = navigationColor,
        iconActions = iconActions,
        roundedCorners = roundedCorners,
        cornerRadius = cornerRadius,
        header = header
    )
}

interface BaseTab : Tab {
    val baseOptions: BaseTabOptions
        @Composable get
    override val options: TabOptions
        @Composable get() {
            return TabOptions(
                index = 0u, title = baseOptions.title, icon = baseOptions.icon
            )
        }
    val subTabs: List<BaseTab>
        get() = emptyList()

    @Composable
    override fun Content() {}
}