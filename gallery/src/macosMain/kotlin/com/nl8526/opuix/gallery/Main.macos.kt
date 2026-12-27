package com.nl8526.opuix.gallery

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AppKit.NSApplication
import platform.AppKit.NSApplicationActivationPolicy
import platform.AppKit.NSApplicationDelegateProtocol
import platform.AppKit.NSEventModifierFlagCommand
import platform.AppKit.NSEventModifierFlagControl
import platform.AppKit.NSEventModifierFlagOption
import platform.AppKit.NSEventModifierFlagShift
import platform.AppKit.NSEventModifierFlags
import platform.AppKit.NSMenu
import platform.AppKit.NSMenuItem
import platform.AppKit.NSWindowDelegateProtocol
import platform.AppKit.windowsMenu
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSNotification
import platform.Foundation.NSSelectorFromString
import platform.darwin.NSObject

// Top-level strong references: NSApplication.delegate and NSWindow.delegate are weak,
// so anonymous delegates would be reclaimed by GC before window close / lifecycle callbacks fire.
private val appDelegate: NSApplicationDelegateProtocol =
    object : NSObject(), NSApplicationDelegateProtocol {
        override fun applicationDidFinishLaunching(notification: NSNotification) {
            NSApplication.sharedApplication().activateIgnoringOtherApps(true)
        }

        override fun applicationShouldTerminateAfterLastWindowClosed(sender: NSApplication): Boolean = true
    }

private val mainWindowDelegate: NSWindowDelegateProtocol =
    object : NSObject(), NSWindowDelegateProtocol {
        override fun windowWillClose(notification: NSNotification) {
            NSApplication.sharedApplication().terminate(null)
        }
    }

@OptIn(ExperimentalForeignApi::class)
private fun menuItem(
    title: String,
    selector: String,
    keyEquivalent: String = "",
    modifiers: NSEventModifierFlags? = null,
    target: Any? = null,
): NSMenuItem = NSMenuItem(
    title = title,
    action = NSSelectorFromString(selector),
    keyEquivalent = keyEquivalent,
).apply {
    if (modifiers != null) {
        keyEquivalentModifierMask = modifiers
    }
    if (target != null) {
        this.target = target
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun buildMainMenu(nsApplication: NSApplication, isChinese: Boolean): NSMenu {
    val appName = "Opuix Gallery"
    val menuBar = NSMenu()

    // App menu
    val appMenuItem = NSMenuItem()
    val appMenu = NSMenu(title = appName).apply {
        addItem(
            menuItem(
                title = if (isChinese) "关于 $appName" else "About $appName",
                selector = "orderFrontStandardAboutPanel:",
                target = nsApplication,
            ),
        )
        addItem(NSMenuItem.separatorItem())
        addItem(
            menuItem(
                title = if (isChinese) "隐藏 $appName" else "Hide $appName",
                selector = "hide:",
                keyEquivalent = "h",
                modifiers = NSEventModifierFlagCommand,
                target = nsApplication,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "隐藏其余" else "Hide Others",
                selector = "hideOtherApplications:",
                keyEquivalent = "h",
                modifiers = NSEventModifierFlagCommand or NSEventModifierFlagOption,
                target = nsApplication,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "显示全部" else "Show All",
                selector = "unhideAllApplications:",
                target = nsApplication,
            ),
        )
        addItem(NSMenuItem.separatorItem())
        addItem(
            menuItem(
                title = if (isChinese) "退出 $appName" else "Quit $appName",
                selector = "terminate:",
                keyEquivalent = "q",
                modifiers = NSEventModifierFlagCommand,
                target = nsApplication,
            ),
        )
    }
    appMenuItem.submenu = appMenu
    menuBar.addItem(appMenuItem)

    // Edit menu
    val editTitle = if (isChinese) "编辑" else "Edit"
    val editMenuItem = NSMenuItem(title = editTitle, action = null, keyEquivalent = "")
    val editMenu = NSMenu(title = editTitle).apply {
        addItem(
            menuItem(
                title = if (isChinese) "撤销" else "Undo",
                selector = "undo:",
                keyEquivalent = "z",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "重做" else "Redo",
                selector = "redo:",
                keyEquivalent = "z",
                modifiers = NSEventModifierFlagCommand or NSEventModifierFlagShift,
            ),
        )
        addItem(NSMenuItem.separatorItem())
        addItem(
            menuItem(
                title = if (isChinese) "剪切" else "Cut",
                selector = "cut:",
                keyEquivalent = "x",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "复制" else "Copy",
                selector = "copy:",
                keyEquivalent = "c",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "粘贴" else "Paste",
                selector = "paste:",
                keyEquivalent = "v",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "全选" else "Select All",
                selector = "selectAll:",
                keyEquivalent = "a",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
    }
    editMenuItem.submenu = editMenu
    menuBar.addItem(editMenuItem)

    // Window menu
    val windowTitle = if (isChinese) "窗口" else "Window"
    val windowMenuItem = NSMenuItem(title = windowTitle, action = null, keyEquivalent = "")
    val windowMenu = NSMenu(title = windowTitle).apply {
        addItem(
            menuItem(
                title = if (isChinese) "关闭" else "Close",
                selector = "performClose:",
                keyEquivalent = "w",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "最小化" else "Minimize",
                selector = "performMiniaturize:",
                keyEquivalent = "m",
                modifiers = NSEventModifierFlagCommand,
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "缩放" else "Zoom",
                selector = "performZoom:",
            ),
        )
        addItem(
            menuItem(
                title = if (isChinese) "进入全屏幕" else "Enter Full Screen",
                selector = "toggleFullScreen:",
                keyEquivalent = "f",
                modifiers = NSEventModifierFlagCommand or NSEventModifierFlagControl,
            ),
        )
    }
    windowMenuItem.submenu = windowMenu
    menuBar.addItem(windowMenuItem)
    nsApplication.windowsMenu = windowMenu

    return menuBar
}

@OptIn(ExperimentalForeignApi::class)
fun main() {
    val nsApplication = NSApplication.sharedApplication()
    nsApplication.setActivationPolicy(NSApplicationActivationPolicy.NSApplicationActivationPolicyRegular)
    nsApplication.delegate = appDelegate
    nsApplication.mainMenu = buildMainMenu(nsApplication, isChinese = isSystemLocaleChinese())
    Window(
        title = "Opuix Gallery",
        size = DpSize(1280.dp, 800.dp),
    ) {
        window.minSize = CGSizeMake(380.0, 520.0)
        window.delegate = mainWindowDelegate
        OpuixGalleryApp()
    }
    nsApplication.run()
}
