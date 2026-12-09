# Windows touch input

PixelPlayer integrates `dev.nihildigit:compose-windows-touch:0.1.0` to forward native Windows Pointer messages to Compose.

## Runtime requirements

- Windows 10 or later, x64 or ARM64.
- JDK 25 (the Windows package bundles its runtime).
- Compose Multiplatform Desktop 1.12.x. The bridge reflects into Compose internals and must be revalidated whenever Compose changes.

## Integration

`WindowsTouchWindowHook` subclasses the top-level AWT frame and current child HWNDs, including Skiko's canvas. It forwards pointer messages to the bridge and passes all other messages to the original window procedure. Child windows are re-enumerated when the frame is shown or resized. Hooks are restored when the Compose window is disposed.

`ProvideTouchViewConfiguration` lowers touch slop to 8 dp. The bridge preserves multi-contact sequences, pen/stylus identity, eraser state, pressure, and historical motion samples.

## Hardware validation

CI compilation and ARM64 packaging are necessary but do not replace physical testing. Finger scrolling, multi-touch, and Surface Pen behavior must be exercised on a Surface Pro X before a release is marked ready.
