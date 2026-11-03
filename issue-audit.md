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

<!-- Issue 3 -->
## 3. Date replecation issue

**Issue:** When clicking on a calendar day, the same activity page appears regardless of which day is selected.

**Steps to Reproduce:**
1. Open the calendar page.
2. Tap on any day of the month.
3. Observe that the same activity page appears.

**Likely Cause:** All calendar days currently navigate to the same default activity page instead of displaying day-specific information.

**Planned Fix:** Implement functionality to display an individual activity page corresponding to the selected calendar day.


<!-- Enchancment 1 -->
## 1. Color and theme enhancment

**Planned Fix:** Change overall color theme of the app to match Gonzaga University colors. We are going for a look similar to the canvas app. The dark would maintian the same blue, white, and red look just with darker colors. We also plan on changing the button icons to have a cleaner look that is more on theme in both the action bar and on the main activity page. 
