# Zagshot - Issue Audit

<!-- Issue 1 -->

## 1. Toolbar Darkmode Issue

**Issue:**  The tool bar button is not visible when dark mode is activated.

**Steps to Reproduce:**
1. Open the Settings page.
2. Enable dark mode.
3. Navigate through the application and look at the toolbar.

**Likely Cause:** The toolbar styling is not fully integrated with the application's dark mode theme.

**Planned Fix:** Update the toolbar colors, text, and icons to properly match both light and dark themes.

<!-- Issue 2 -->
## 2. Camera Button Implementation Issue

**Issue:**  The tool bar button is not visible when dark mode is activated.

**Steps to Reproduce:**
1. Click camera button.
2. Observe that nothing happens.

**Likely Cause:** We have yet to create an implementation for the button so right now its just a visual object. 

**Planned Fix:** Add a on click listner that starts a new activity leading the user to a camera.
