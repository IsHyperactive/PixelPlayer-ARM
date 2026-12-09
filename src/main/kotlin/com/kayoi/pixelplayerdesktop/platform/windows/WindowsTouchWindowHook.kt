package com.kayoi.pixelplayerdesktop.platform.windows

import com.sun.jna.CallbackReference
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.User32
import com.sun.jna.platform.win32.WinDef.HWND
import com.sun.jna.platform.win32.WinDef.LRESULT
import com.sun.jna.platform.win32.WinUser
import dev.nihildigit.windowstouch.WindowsTouchInput
import java.awt.Window
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import javax.swing.SwingUtilities

/** Bridges native WM_POINTER input from the frame and Skiko child windows into Compose. */
internal class WindowsTouchWindowHook private constructor(
    private val window: Window,
    private val touchInput: WindowsTouchInput,
) : AutoCloseable {
    private data class Subclass(
        val hwnd: HWND,
        val previousProcedure: Pointer,
        val callback: WinUser.WindowProc,
    )

    private val subclasses = linkedMapOf<Long, Subclass>()
    private var closed = false

    private val componentListener = object : ComponentAdapter() {
        override fun componentShown(event: ComponentEvent?) = scheduleRefresh()
        override fun componentResized(event: ComponentEvent?) = scheduleRefresh()
    }

    fun install() {
        check(SwingUtilities.isEventDispatchThread())
        if (closed || !window.isDisplayable) return
        window.addComponentListener(componentListener)
        refreshChildWindows()
    }

    private fun scheduleRefresh() {
        if (!closed) SwingUtilities.invokeLater(::refreshChildWindows)
    }

    private fun refreshChildWindows() {
        check(SwingUtilities.isEventDispatchThread())
        if (closed || !window.isDisplayable) return
        val nativeHandle = Native.getComponentPointer(window) ?: return
        val root = HWND(nativeHandle)
        subclass(root)
        User32.INSTANCE.EnumChildWindows(root, WinUser.WNDENUMPROC { child, _ ->
            subclass(child)
            true
        }, null)
    }

    private fun subclass(hwnd: HWND) {
        val key = Pointer.nativeValue(hwnd.pointer)
        if (key == 0L || subclasses.containsKey(key)) return

        val previous = User32.INSTANCE.GetWindowLongPtr(hwnd, WinUser.GWL_WNDPROC).toPointer()
        if (previous == null || Pointer.nativeValue(previous) == 0L) return

        val callback = WinUser.WindowProc { target, message, wParam, lParam ->
            try {
                if (touchInput.handleMessage(message, wParam.toLong())) LRESULT(0)
                else User32.INSTANCE.CallWindowProc(previous, target, message, wParam, lParam)
            } catch (error: Throwable) {
                System.err.println("PixelPlayer: touch hook passed a message after an error: ${error.message}")
                User32.INSTANCE.CallWindowProc(previous, target, message, wParam, lParam)
            }
        }
        val callbackPointer = CallbackReference.getFunctionPointer(callback)
        val replaced = User32.INSTANCE.SetWindowLongPtr(hwnd, WinUser.GWL_WNDPROC, callbackPointer)
        if (replaced != null && Pointer.nativeValue(replaced) != 0L) {
            subclasses[key] = Subclass(hwnd, replaced, callback)
        }
    }

    override fun close() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(::close)
            return
        }
        if (closed) return
        closed = true
        window.removeComponentListener(componentListener)
        subclasses.values.toList().asReversed().forEach { subclass ->
            runCatching {
                User32.INSTANCE.SetWindowLongPtr(
                    subclass.hwnd,
                    WinUser.GWL_WNDPROC,
                    subclass.previousProcedure
                )
            }.onFailure {
                System.err.println("PixelPlayer: could not restore a window procedure: ${it.message}")
            }
        }
        subclasses.clear()
        touchInput.close()
    }

    companion object {
        fun attach(window: Window): WindowsTouchWindowHook? {
            if (!System.getProperty("os.name", "").startsWith("Windows", ignoreCase = true)) return null
            val input = WindowsTouchInput.create(window) { message, error ->
                System.err.println("PixelPlayer touch: $message: ${error.message}")
            } ?: return null
            return WindowsTouchWindowHook(window, input).also { hook ->
                if (SwingUtilities.isEventDispatchThread()) hook.install()
                else SwingUtilities.invokeLater(hook::install)
            }
        }
    }
}
