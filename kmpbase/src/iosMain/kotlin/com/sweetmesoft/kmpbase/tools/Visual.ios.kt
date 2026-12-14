package com.sweetmesoft.kmpbase.tools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSInteger
import platform.UIKit.UIApplication
import platform.UIKit.UIColor
import platform.UIKit.UINavigationBar
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.UIView
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.setStatusBarStyle
import platform.UIKit.statusBarManager

private const val STATUS_BAR_OVERLAY_TAG: NSInteger = 0x534D53_01L

private fun findActiveKeyWindow(): UIWindow? {
    val scenes = UIApplication.sharedApplication.connectedScenes
    return scenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }
        ?: UIApplication.sharedApplication.keyWindow
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun SetStatusBarColor(color: Color, darkIcons: Boolean) {
    SideEffect {
        val window = findActiveKeyWindow()
        val statusBarFrame = window?.windowScene?.statusBarManager?.statusBarFrame
        if (window != null && statusBarFrame != null) {
            val existingOverlay = window.viewWithTag(STATUS_BAR_OVERLAY_TAG)
            val statusBarView = if (existingOverlay != null) {
                existingOverlay.setFrame(statusBarFrame)
                existingOverlay
            } else {
                UIView(frame = statusBarFrame).apply {
                    tag = STATUS_BAR_OVERLAY_TAG
                    userInteractionEnabled = false
                    window.addSubview(this)
                }
            }
            statusBarView.backgroundColor = color.toUIColor()
        }

        val style = if (darkIcons) {
            UIStatusBarStyleDarkContent
        } else {
            UIStatusBarStyleLightContent
        }
        UIApplication.sharedApplication.setStatusBarStyle(style)
    }

    DisposableEffect(Unit) {
        onDispose {
            findActiveKeyWindow()?.viewWithTag(STATUS_BAR_OVERLAY_TAG)?.removeFromSuperview()
        }
    }
}

@Composable
actual fun SetNavigationBarColor(
    color: Color, darkIcons: Boolean
) {
    SideEffect {
        UINavigationBar.appearance().barTintColor = color.toUIColor()
    }
}

@Composable
internal actual fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
}

fun Color.toUIColor(): UIColor {
    return UIColor(
        red = this.red.toDouble(),
        green = this.green.toDouble(),
        blue = this.blue.toDouble(),
        alpha = this.alpha.toDouble()
    )
}
