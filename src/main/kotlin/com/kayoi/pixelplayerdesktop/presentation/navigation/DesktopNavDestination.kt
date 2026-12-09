package com.kayoi.pixelplayerdesktop.presentation.navigation

import com.kayoi.pixelplayerdesktop.generated.resources.ic_artist
import org.jetbrains.compose.resources.DrawableResource
import com.kayoi.pixelplayerdesktop.generated.resources.Res
import com.kayoi.pixelplayerdesktop.generated.resources.ic_automirrored_rounded_playlist_play
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_album
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_favorite
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_folder
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_home
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_music_note
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_settings
import com.kayoi.pixelplayerdesktop.generated.resources.nav_home
import com.kayoi.pixelplayerdesktop.generated.resources.nav_songs
import com.kayoi.pixelplayerdesktop.generated.resources.nav_albums
import com.kayoi.pixelplayerdesktop.generated.resources.nav_artists
import com.kayoi.pixelplayerdesktop.generated.resources.nav_playlists
import com.kayoi.pixelplayerdesktop.generated.resources.nav_folders
import com.kayoi.pixelplayerdesktop.generated.resources.nav_liked
import com.kayoi.pixelplayerdesktop.generated.resources.nav_settings
import com.kayoi.pixelplayerdesktop.generated.resources.nav_menu
import com.kayoi.pixelplayerdesktop.generated.resources.nav_library
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
enum class NavSection(val label: String) {
    MENU("Menu"),
    LIBRARY("Library"),
    SYSTEM("System")
}

enum class DesktopNavDestination(
    val title: String,
    val icon: DrawableResource,
    val section: NavSection
) {
    HOME("Home", Res.drawable.ic_rounded_home, NavSection.MENU),

    SONGS("Songs", Res.drawable.ic_rounded_music_note, NavSection.LIBRARY),
    ALBUMS("Albums", Res.drawable.ic_rounded_album, NavSection.LIBRARY),
    ARTISTS("Artists", Res.drawable.ic_artist, NavSection.LIBRARY),
    PLAYLISTS("Playlists", Res.drawable.ic_automirrored_rounded_playlist_play, NavSection.LIBRARY),
    FOLDERS("Folders", Res.drawable.ic_rounded_folder, NavSection.LIBRARY),
    LIKED("Liked", Res.drawable.ic_rounded_favorite, NavSection.LIBRARY),

    SETTINGS("Settings", Res.drawable.ic_rounded_settings, NavSection.SYSTEM)
}


@Composable
fun DesktopNavDestination.localizedTitle(): String = stringResource(
    when (this) {
        DesktopNavDestination.HOME -> Res.string.nav_home
        DesktopNavDestination.SONGS -> Res.string.nav_songs
        DesktopNavDestination.ALBUMS -> Res.string.nav_albums
        DesktopNavDestination.ARTISTS -> Res.string.nav_artists
        DesktopNavDestination.PLAYLISTS -> Res.string.nav_playlists
        DesktopNavDestination.FOLDERS -> Res.string.nav_folders
        DesktopNavDestination.LIKED -> Res.string.nav_liked
        DesktopNavDestination.SETTINGS -> Res.string.nav_settings
    }
)

@Composable
fun NavSection.localizedLabel(): String = stringResource(
    when (this) {
        NavSection.MENU -> Res.string.nav_menu
        NavSection.LIBRARY -> Res.string.nav_library
        NavSection.SYSTEM -> Res.string.nav_settings
    }
)
