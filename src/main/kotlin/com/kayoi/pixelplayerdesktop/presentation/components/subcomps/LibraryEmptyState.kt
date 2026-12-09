package com.kayoi.pixelplayerdesktop.presentation.components.subcomps
import com.kayoi.pixelplayerdesktop.generated.resources.empty_search_songs
import com.kayoi.pixelplayerdesktop.generated.resources.empty_search_liked
import com.kayoi.pixelplayerdesktop.generated.resources.empty_search_albums
import com.kayoi.pixelplayerdesktop.generated.resources.empty_search_artists
import com.kayoi.pixelplayerdesktop.generated.resources.empty_search_subtitle
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_songs
import com.kayoi.pixelplayerdesktop.generated.resources.empty_add_music
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_liked
import com.kayoi.pixelplayerdesktop.generated.resources.empty_favorite_hint
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_albums
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_artists
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_cloud_songs
import com.kayoi.pixelplayerdesktop.generated.resources.empty_connect_cloud
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_cloud_liked
import com.kayoi.pixelplayerdesktop.generated.resources.empty_cloud_liked_hint
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_cloud_albums
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_cloud_artists
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_local_songs
import com.kayoi.pixelplayerdesktop.generated.resources.empty_add_local
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_local_liked
import com.kayoi.pixelplayerdesktop.generated.resources.empty_local_liked_hint
import com.kayoi.pixelplayerdesktop.generated.resources.empty_no_local_albums

import org.jetbrains.compose.resources.stringResource

import com.kayoi.pixelplayerdesktop.generated.resources.ic_artist
import com.kayoi.pixelplayerdesktop.generated.resources.Res
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_album
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_cloud
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_cloud_off
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_computer
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_favorite
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_favorite_border
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_music_note
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_search
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_search_off
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kayoi.pixelplayerdesktop.data.model.StorageFilter

enum class LibraryTabKind {
    SONGS,
    LIKED,
    ALBUMS,
    ARTISTS
}

@Composable
fun LibraryEmptyState(
    tabKind: LibraryTabKind,
    searchQuery: String,
    storageFilter: StorageFilter,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val icon: DrawableResource
    val title: String
    val subtitle: String

    if (searchQuery.isNotBlank()) {
        icon = Res.drawable.ic_rounded_search_off
        title = when (tabKind) {
            LibraryTabKind.SONGS -> stringResource(Res.string.empty_search_songs, searchQuery)
            LibraryTabKind.LIKED -> stringResource(Res.string.empty_search_liked, searchQuery)
            LibraryTabKind.ALBUMS -> stringResource(Res.string.empty_search_albums, searchQuery)
            LibraryTabKind.ARTISTS -> stringResource(Res.string.empty_search_artists, searchQuery)
        }
        subtitle = stringResource(Res.string.empty_search_subtitle)
    } else {
        when (storageFilter) {
            StorageFilter.ALL -> {
                when (tabKind) {
                    LibraryTabKind.SONGS -> {
                        icon = Res.drawable.ic_rounded_music_note
                        title = stringResource(Res.string.empty_no_songs)
                        subtitle = stringResource(Res.string.empty_add_music)
                    }
                    LibraryTabKind.LIKED -> {
                        icon = Res.drawable.ic_rounded_favorite_border
                        title = stringResource(Res.string.empty_no_liked)
                        subtitle = stringResource(Res.string.empty_favorite_hint)
                    }
                    LibraryTabKind.ALBUMS -> {
                        icon = Res.drawable.ic_rounded_album
                        title = stringResource(Res.string.empty_no_albums)
                        subtitle = stringResource(Res.string.empty_add_music)
                    }
                    LibraryTabKind.ARTISTS -> {
                        icon = Res.drawable.ic_artist
                        title = stringResource(Res.string.empty_no_artists)
                        subtitle = stringResource(Res.string.empty_add_music)
                    }
                }
            }
            StorageFilter.ONLINE -> {
                icon = Res.drawable.ic_rounded_cloud_off
                when (tabKind) {
                    LibraryTabKind.SONGS -> {
                        title = stringResource(Res.string.empty_no_cloud_songs)
                        subtitle = stringResource(Res.string.empty_connect_cloud)
                    }
                    LibraryTabKind.LIKED -> {
                        title = stringResource(Res.string.empty_no_cloud_liked)
                        subtitle = stringResource(Res.string.empty_cloud_liked_hint)
                    }
                    LibraryTabKind.ALBUMS -> {
                        title = stringResource(Res.string.empty_no_cloud_albums)
                        subtitle = stringResource(Res.string.empty_connect_cloud)
                    }
                    LibraryTabKind.ARTISTS -> {
                        title = stringResource(Res.string.empty_no_cloud_artists)
                        subtitle = stringResource(Res.string.empty_connect_cloud)
                    }
                }
            }
            StorageFilter.OFFLINE -> {
                when (tabKind) {
                    LibraryTabKind.SONGS -> {
                        icon = Res.drawable.ic_rounded_computer
                        title = stringResource(Res.string.empty_no_local_songs)
                        subtitle = stringResource(Res.string.empty_add_local)
                    }
                    LibraryTabKind.LIKED -> {
                        icon = Res.drawable.ic_rounded_favorite_border
                        title = stringResource(Res.string.empty_no_local_liked)
                        subtitle = stringResource(Res.string.empty_local_liked_hint)
                    }
                    LibraryTabKind.ALBUMS -> {
                        icon = Res.drawable.ic_rounded_computer
                        title = stringResource(Res.string.empty_no_local_albums)
                        subtitle = stringResource(Res.string.empty_add_local)
                    }
                    LibraryTabKind.ARTISTS -> {
                        icon = Res.drawable.ic_rounded_computer
                        title = "No local artists"
                        subtitle = stringResource(Res.string.empty_add_local)
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.65f),
                textAlign = TextAlign.Center
            )
        }
    }
}
