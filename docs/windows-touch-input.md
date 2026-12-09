# Windows touch input

PixelPlayer integrates `dev.nihildigit:compose-windows-touch:0.1.0` to forward native Windows Pointer messages to Compose.

## Runtime requirements

- Windows 10 or later, x64 or ARM64.
- JDK 23 (the Windows package bundles its runtime).
- Compose Multiplatform Desktop 1.12.x. The bridge reflects into Compose internals and must be revalidated whenever Compose changes.

## Integration

`WindowsTouchWindowHook` subclasses the top-level AWT frame and current child HWNDs, including Skiko's canvas. It forwards pointer messages to the bridge and passes all other messages to the original window procedure. Child windows are re-enumerated when the frame is shown or resized. Hooks are restored when the Compose window is disposed.

`ProvideTouchViewConfiguration` lowers touch slop to 8 dp. The bridge preserves multi-contact sequences, pen/stylus identity, eraser state, pressure, and historical motion samples.

## Hardware validation

CI compilation and ARM64 packaging are necessary but do not replace physical testing. Finger scrolling, multi-touch, and Surface Pen behavior must be exercised on a Surface Pro X before a release is marked ready.

## Screen and component interaction audit

The native bridge is intentionally installed at the window boundary. It does not replace the gesture logic owned by individual Compose components: each screen continues to use its native scroll, click, slider, and reorder state so that nested scrolling and control-specific gestures remain scoped to the component that owns them.

The current UI paths that must be covered by touch validation are:

| Area | Screens and components | Expected finger interaction |
| --- | --- | --- |
| App shell | `MainAppScaffold`, `AppSidebar`, `AppTopBar` | Scroll the navigation rail; tap destinations, search, back, and panel controls. |
| Home and discovery | `HomeScreen`, `DailyMixScreen`, `RecentlyAddedScreen`, `RecentlyPlayedScreen`, `MostListenedScreen` | Vertical list scrolling, tap-to-open, and tap-to-play without requiring a scrollbar. |
| Library | `SongsTab`, `AlbumsTab`, `ArtistsTab`, `FoldersTab`, `PlaylistsTab` | Scroll lists and grids, select rows/cards, open details, and use sort/filter actions. |
| Detail views | `AlbumDetailScreen`, `ArtistDetailScreen`, `FolderDetailScreen`, `PlaylistDetailScreen` | Scroll long content, play items, and access item actions. |
| Playback | `DesktopLandscapeHeroPlayer`, `MiniPlayerBar`, `MiniPlayerWindowView` | Tap playback controls; drag the seek and volume sliders; avoid accidental window dragging while operating controls. |
| Queue | `QueueSidePanel` | Scroll independently, tap a song, and long-press/drag a row to reorder; scrolling must not reorder. |
| Lyrics | `LyricsView` and lyrics dialogs | Scroll lyrics independently; use sync controls and select text/results without stealing vertical scrolling. |
| Settings | `SettingsScreen` and all `settings/*` detail screens | Scroll category content, operate switches/sliders, select rows, and navigate back. |
| Setup | `SetupScreen` | Scroll the setup flow, select folders, operate inputs, and complete each step. |
| Dialogs | Metadata, playlist, search, timer, update, device, shortcut, and confirmation dialogs | Scroll within the dialog; tap fields and actions; preserve modal boundaries and reliable close/cancel targets. |
| Statistics | `StatsScreen` and statistic cards | Scroll the page and interact with any selectable data without moving the page unintentionally. |

## Gesture ownership and conflict rules

- Native pointer events are forwarded once at the HWND boundary; individual screens must not install competing global touch handlers.
- Compose `LazyColumn`, `LazyVerticalGrid`, and `verticalScroll` own scrolling. Nested scroll containers must keep their existing nested-scroll hierarchy.
- The playback seek slider keeps a 56 dp interaction height; volume and other horizontal sliders retain at least a 48 dp interaction height. They own horizontal drag gestures, and vertical movement must not alter their values.
- Equalizer band sliders expose a 48 dp-wide interaction target while keeping the rendered track and thumb visually narrow.
- The custom fast-scroll thumb keeps its visual width but exposes a minimum 44 dp touch hit area.
- Queue reordering remains a deliberate long-press/drag operation; a normal drag beginning on the list background must scroll instead.
- Dialog content scrolls inside its own viewport and must not scroll the screen behind the modal.
- Existing mouse and keyboard paths remain enabled; touch support is additive.

## Release test matrix

Before calling the touch work complete, verify on a physical Surface Pro X SQ2:

1. Scroll every screen listed above with a finger starting in the content area, not on the scrollbar.
2. Repeat with short flicks and slow drags; confirm no dropped input or stuck scroll.
3. Verify nested list/panel/dialog scrolling and that the parent does not move while the child can scroll.
4. Drag seek, volume, equalizer, and other sliders horizontally; verify vertical movement does not change values.
5. Reorder queue rows with an intentional long press; verify ordinary scrolling never reorders.
6. Verify two-finger input does not trigger duplicate clicks or corrupt a drag.
7. Test Surface Pen hover/contact/pressure and eraser behavior where supported.
8. Repeat core flows with mouse and keyboard to catch regressions.

CI must compile the Windows ARM64 target and pass the deterministic functional suite. A CI pass alone is not evidence of physical touch correctness.
