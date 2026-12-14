package com.kayoi.pixelplayerdesktop.presentation.components.subcomps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.kayoi.pixelplayerdesktop.data.model.Playlist
import com.kayoi.pixelplayerdesktop.data.model.Song
import com.kayoi.pixelplayerdesktop.generated.resources.Res
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_more_vert
import com.kayoi.pixelplayerdesktop.generated.resources.common_song_one
import com.kayoi.pixelplayerdesktop.generated.resources.common_songs_count
import com.kayoi.pixelplayerdesktop.generated.resources.menu_play_playlist
import com.kayoi.pixelplayerdesktop.generated.resources.menu_edit_playlist
import com.kayoi.pixelplayerdesktop.generated.resources.menu_export_m3u
import com.kayoi.pixelplayerdesktop.generated.resources.menu_delete
import com.kayoi.pixelplayerdesktop.generated.resources.menu_more_options
import com.kayoi.pixelplayerdesktop.generated.resources.playlist_pin_quick_access
import com.kayoi.pixelplayerdesktop.generated.resources.playlist_unpin_quick_access
import com.kayoi.pixelplayerdesktop.generated.resources.ic_rounded_push_pin
import com.kayoi.pixelplayerdesktop.presentation.components.PlaylistCover

@Composable
fun PlaylistGridItem(
    playlist: Playlist,
    playlistSongs: List<Song>,
    coverSize: Dp,
    onClick: () -> Unit,
    onPlayClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onExportClick: () -> Unit,
    isPinned: Boolean = false,
    onTogglePin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                PlaylistCover(
                    playlist = playlist,
                    playlistSongs = playlistSongs,
                    size = coverSize,
                )
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(painterResource(Res.drawable.ic_rounded_more_vert), contentDescription = stringResource(Res.string.menu_more_options))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text(stringResource(Res.string.menu_play_playlist)) }, onClick = { menuExpanded = false; onPlayClick() }, enabled = playlistSongs.isNotEmpty())
                        DropdownMenuItem(text = { Text(stringResource(Res.string.menu_edit_playlist)) }, onClick = { menuExpanded = false; onRenameClick() })
                        DropdownMenuItem(text = { Text(stringResource(Res.string.menu_export_m3u)) }, onClick = { menuExpanded = false; onExportClick() })
                        DropdownMenuItem(
                            text = { Text(stringResource(if (isPinned) Res.string.playlist_unpin_quick_access else Res.string.playlist_pin_quick_access)) },
                            leadingIcon = { Icon(painterResource(Res.drawable.ic_rounded_push_pin), contentDescription = null) },
                            onClick = { menuExpanded = false; onTogglePin() }
                        )
                        DropdownMenuItem(text = { Text(stringResource(Res.string.menu_delete)) }, onClick = { menuExpanded = false; onDeleteClick() })
                    }
                }
            }
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (playlist.songIds.size == 1) stringResource(Res.string.common_song_one) else stringResource(Res.string.common_songs_count, playlist.songIds.size),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
