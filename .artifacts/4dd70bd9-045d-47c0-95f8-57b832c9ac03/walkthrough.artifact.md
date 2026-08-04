# Walkthrough: Scanner Image Confirmation

I have added a "Retake or Confirm" step to the `ScannerScreen`. This allows users to review the image they captured or uploaded before it is sent to the CNN model for analysis.

## Changes Made

### Scanner Screen Enhancements
- **State Management**: Added a `capturedImageUri` state to track the image currently being reviewed.
- **Gallery Integration**: Updated the Gallery picker to show the selected image in the confirmation overlay instead of navigating immediately.
- **Camera Simulation**: Updated the capture button to trigger the confirmation UI (currently using a placeholder image for the preview).
- **Confirmation Overlay**:
    - Full-screen preview of the captured/uploaded image.
    - **Retake Button**: Clears the current image and returns the user to the live camera/scanner interface.
    - **Confirm Button**: Proceeds to the analysis phase.

## Verification Results

### Build Status
- The project builds successfully with the new confirmation logic.

### UI behavior
1. User clicks the **Camera** or **Upload** button.
2. Instead of navigating to "Analyzing Mango" immediately, a **Review Overlay** appears.
3. If the user clicks **Retake**, the overlay disappears and the camera is active again.
4. If the user clicks **Confirm**, the app proceeds to the processing screen.
