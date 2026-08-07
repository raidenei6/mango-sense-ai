# Implementation Plan: Dynamic Weekly Chart on Dashboard

This plan outlines the steps to make the "This Week" chart on the Dashboard dynamic by calculating daily classification counts from the real data fetched from Firestore.

## Proposed Changes

### [Dashboard Screen](file:///C:/Users/Raiden Ei/AndroidStudioProjects/MangoSenseAI/app/src/main/java/com/example/mangosenseai/ui/screens/DashboardScreen.kt)

#### [MODIFY] `ChartSection`
- Update the component to accept a `List<Int>` representing the counts for Monday through Sunday.
- Update the "total" label to display the sum of these counts.
- Dynamically scale the bars based on the highest count in the week (to ensure they fit and look good).
- Highlight the bar for the **current day** of the week using the primary brand color.

#### [MODIFY] `DashboardScreen`
- Add logic to process the `records: List<MangoRecord>` and extract the counts for each day of the **current week**.
- The logic will:
    1. Determine the start (Monday) and end (Sunday) of the current week.
    2. Filter records within this range.
    3. Count how many records exist for each day (Mon, Tue, Wed, Thu, Fri, Sat, Sun).
- Pass these calculated counts to the `ChartSection`.

## Verification Plan

### Automated Tests
- Build the project to ensure no compilation errors.

### Manual Verification
- **Empty State**: Verify the chart shows all zeros if there are no records for the current week.
- **Dynamic Data**: Save a new classification and verify that the corresponding day's bar in the Dashboard chart increases.
- **Current Day Highlighting**: Verify that today's bar is darker/highlighted compared to other days.
- **Weekly Boundaries**: Verify that records from previous weeks do not appear in the "This Week" chart.
