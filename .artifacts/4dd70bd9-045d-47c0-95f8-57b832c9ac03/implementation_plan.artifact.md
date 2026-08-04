# Implementation Plan: Scanner Image Confirmation

This plan details the addition of a confirmation step in the `ScannerScreen` before proceeding to image analysis.

## Proposed Changes

### [Scanner Screen](file:///C:/Users/Raiden Ei/AndroidStudioProjects/MangoSenseAI/app/src/main/java/com/example/mangosenseai/ui/screens/ScannerScreen.kt)

#### [MODIFY] `ScannerScreen`
- Add state to track the captured or uploaded image URI: `var capturedImageUri by remember { mutableStateOf<Uri?>(null) }`.
- Update `galleryLauncher` to set `capturedImageUri` instead of calling `onCapture()` immediately.
- Update the camera capture button click listener to set a mock URI (since actual image capture to a file isn't fully implemented yet) or just trigger the confirmation state. *Note: Since we are currently using a mock transition, I will simulate the capture by setting a flag or a dummy URI to show the confirmation UI.*
- Implement a conditional overlay that displays when an image is "captured".
- The overlay will include:
    - The captured image preview.
    - A "Retake" button to clear the state and return to the camera.
    - A "Confirm" button to proceed by calling the `onCapture()` callback.

## Verification Plan

### Automated Tests
- Build the project to ensure no compilation errors.

### Manual Verification
- Open the Scanner screen.
- Click the capture button. Verify that a confirmation UI appears instead of navigating immediately.
- Click "Retake". Verify the UI returns to the live camera preview.
- Click the capture button again, then "Confirm". Verify it navigates to the Processing screen.
- Repeat the process using the "Upload" (Gallery) button.
