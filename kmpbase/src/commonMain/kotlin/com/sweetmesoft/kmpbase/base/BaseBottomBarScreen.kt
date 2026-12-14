package com.sweetmesoft.kmpbase.base

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.TabDisposable
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.sweetmesoft.kmpbase.base.BaseBottomBarScreen.Companion.currentTab
import com.sweetmesoft.kmpbase.controls.LoadingView
import com.sweetmesoft.kmpbase.controls.alerts.AlertConfirm
import com.sweetmesoft.kmpbase.controls.alerts.AlertList
import com.sweetmesoft.kmpbase.controls.alerts.AlertProgress
import com.sweetmesoft.kmpbase.controls.alerts.AlertPrompt
import com.sweetmesoft.kmpbase.controls.alerts.AlertView
import com.sweetmesoft.kmpbase.theme.disabledColor
import com.sweetmesoft.kmpbase.theme.disabledColorText
import com.sweetmesoft.kmpbase.tools.SetNavigationBarColor
import com.sweetmesoft.kmpbase.tools.SetStatusBarColor

class BaseBottomBarScreen {
    companion object {
        var currentTab: MutableState<Int> = mutableStateOf(0)
    }
}

@Composable
fun BaseBottomBarScreen(
    modifier: Modifier = Modifier,
    navigationBarItemColors: NavigationBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        indicatorColor = MaterialTheme.colorScheme.primary,
        disabledIconColor = disabledColor,
        disabledTextColor = disabledColorText
    ),
    navigationBarColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    tabs: List<BaseTab>
) {
    if (tabs.isEmpty()) {
        return
    }

    val initialIndex = currentTab.value.coerceIn(tabs.indices)
    if (currentTab.value != initialIndex) {
        currentTab.value = initialIndex
    }

    SetNavigationBarColor(navigationBarColor, true)
    TabNavigator(
        tabs[initialIndex],
        tabDisposable = {
            TabDisposable(
                it,
                tabs,
            )
        }
    ) {
        ScreenContent(
            modifier, navigationBarItemColors, navigationBarColor, tabs
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScreenContent(
    modifier: Modifier,
    navigationBarItemColors: NavigationBarItemColors,
    navigationBarColor: Color,
    tabs: List<BaseTab>
) {
    val tabNavigator = LocalTabNavigator.current
    val safeIndex = currentTab.value.coerceIn(tabs.indices)
    val tab = tabs[safeIndex]

    LaunchedEffect(safeIndex, tabs) {
        if (currentTab.value != safeIndex) {
            currentTab.value = safeIndex
        }
        if (tabNavigator.current != tab) {
            tabNavigator.current = tab
        }
    }

    SetStatusBarColor(tab.baseOptions.toolbarColor, tab.baseOptions.statusDarkIcons)
    SetNavigationBarColor(tab.baseOptions.navigationColor, tab.baseOptions.navigationDarkIcons)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (tab.baseOptions.showTop) {
                CustomToolbar(
                    tab.baseOptions.title,
                    tab.baseOptions.iconActions,
                    tab.baseOptions.toolbarColor,
                    tab.baseOptions.onToolbarColor
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = navigationBarColor
            ) {
                tabs.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = safeIndex == index,
                        label = { Text(item.options.title) },
                        icon = {
                            val iconPainter = item.options.icon
                            if (iconPainter != null) {
                                Icon(
                                    painter = iconPainter,
                                    contentDescription = item.options.title,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.size(24.dp))
                            }
                        },
                        onClick = {
                            currentTab.value = index
                            tabNavigator.current = item
                        },
                        colors = navigationBarItemColors
                    )
                }
            }
        },
    ) {
        BaseScreenContainer(
            modifier = Modifier.padding(it),
            toolbarColor = tab.baseOptions.toolbarColor,
            onToolbarColor = tab.baseOptions.onToolbarColor,
            roundedCorners = tab.baseOptions.roundedCorners,
            cornerRadius = tab.baseOptions.cornerRadius,
            header = tab.baseOptions.header
        ) {
            CurrentTab()
        }

        AlertView()
        AlertConfirm()
        AlertList()
        AlertPrompt()
        AlertProgress()
    }

    LoadingView()
}
