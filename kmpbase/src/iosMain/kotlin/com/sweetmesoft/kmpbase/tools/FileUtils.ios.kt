package com.sweetmesoft.kmpbase.tools

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.data
import platform.Foundation.dataWithBytes
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController

private fun findTopViewController(): UIViewController? {
    val scenes = UIApplication.sharedApplication.connectedScenes
    val activeWindow = scenes
        .filterIsInstance<UIWindowScene>()
        .flatMap { scene -> scene.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }
        ?: UIApplication.sharedApplication.keyWindow

    var controller = activeWindow?.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}

@OptIn(ExperimentalForeignApi::class)
actual fun shareFile(bytes: ByteArray, fileName: String) {
    val data: NSData = if (bytes.isEmpty()) {
        NSData.data()
    } else {
        bytes.usePinned { pinned ->
            NSData.dataWithBytes(pinned.addressOf(0), bytes.size.toULong())
        }
    }

    val tempDir = NSTemporaryDirectory()
    val filePath = tempDir + fileName
    val fileUrl = NSURL.fileURLWithPath(filePath)

    val success = data.writeToURL(fileUrl, true)
    if (!success) {
        throw IllegalStateException("Failed to write file to $filePath")
    }

    val presenter = findTopViewController()
        ?: throw IllegalStateException("Unable to present share sheet: no active root UIViewController found.")

    val activityViewController =
        UIActivityViewController(activityItems = listOf(fileUrl), applicationActivities = null)

    // Configure popoverPresentationController BEFORE presentViewController to prevent iPad UIKit crash
    activityViewController.popoverPresentationController?.let { popover ->
        popover.sourceView = presenter.view
        val centerRect = presenter.view.bounds.useContents {
            CGRectMake(size.width / 2.0, size.height / 2.0, 0.0, 0.0)
        }
        popover.sourceRect = centerRect
        popover.permittedArrowDirections = 0u
    }

    presenter.presentViewController(
        activityViewController,
        animated = true,
        completion = null
    )
}
