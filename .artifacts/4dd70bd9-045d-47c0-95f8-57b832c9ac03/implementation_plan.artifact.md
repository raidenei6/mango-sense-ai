# Implementation Plan: Add Zoom Control to Scanner

This plan details the addition of zoom controls to the `ScannerScreen`, allowing users to adjust the camera zoom level with a default of 1x.

## User Review Required

> [!IMPORTANT]
> - **Zoom Options**: I will provide discrete zoom buttons (e.g., 1x, 2x) above the capture button for a professional camera feel.
> - **Default Value**: The camera will default to 1x zoom when opened.

## Proposed Changes

### [Scanner Screen](file:///C:/Users/Raiden Ei/AndroidStudioProjects/MangoSenseAI/app/src/main/java/com/example/mangosenseai/ui/screens/ScannerScreen.kt)

#### [MODIFY] `ScannerScreen`
- Add `var zoomRatio by remember { mutableStateOf(1f) }` to track the current zoom level.
- Add `var camera: Camera? by remember { mutableStateOf(null) }` to keep a reference to the bound camera instance.
- Update the camera binding `LaunchedEffect` to:
    - Store the `Camera` instance returned by `bindToLifecycle`.
    - Apply the current `zoomRatio` immediately after binding.
- Add a new `LaunchedEffect(zoomRatio)` to update the camera's zoom whenever the state changes.
- Implement a `ZoomSelector` UI component:
    - Positioned horizontally above the bottom control bar.
    - Features clickable labels/buttons for common zoom levels (e.g., "1x", "2x").
    - Highlight the currently selected zoom level.

#### [NEW] `ZoomSelector` Component
- A styled row of buttons that allows switching between `1f` (1x) and `2f` (2x) zoom.

## Verification Plan

### Automated Tests
- Build the project to ensure no compilation errors.

### Manual Verification
- **Default Zoom**: Open the scanner and verify it starts at 1x.
- **Toggle Zoom**: Click the "2x" button. Verify the camera preview zooms in.
- **Reset Zoom**: Click the "1x" button. Verify it returns to the standard view.
- **Persistence**: Ensure zoom is correctly applied even after toggling the flash or flipping the camera.
