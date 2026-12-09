package com.kayoi.pixelplayerdesktop.platform.mediasession

import kotlinx.coroutines.CoroutineScope
import com.kayoi.pixelplayerdesktop.platform.mediasession.windows.WindowsMediaKeySessionController

object MediaSessionFactory {
    fun create(
        commands: MediaSessionCommands,
        coroutineScope: CoroutineScope
    ): MediaSessionController {
        val os = System.getProperty("os.name", "").lowercase()
        return if (os.contains("win")) {
            AsyncMediaSessionController(coroutineScope) {
                WindowsMediaKeySessionController(commands, coroutineScope)
            }
        } else {
            NoOpMediaSessionController
        }
    }
}
