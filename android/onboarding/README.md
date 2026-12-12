# First-launch notification choice

Internal build work for Nova Orbit. The Android 13+ app shows a centered explanation on first launch when notifications have not already been configured. Enable opens the native Android permission dialog; Keep off or dismissing the explanation leaves the terminal usable. Settings can manage notifications later. English and Tamil starter strings are included. Shell commands and their output are unchanged.

The 0.41 internal APK compiled and its signature was verified. Clean-install Android testing of the dialog, both choices, and Tamil Settings is still pending. This directory contains source evidence, not an APK download.

## Activity hooks

Create a single OrbitUi helper for the activity, call `root.post(()->orbitUi.showNotificationIntro(this::changeNotificationPermission))` after the terminal view is attached, and dismiss any pending intro during onDestroy. The existing permission handler must request Android's native POST_NOTIFICATIONS permission only after the user's explicit choice. The preferences page reads language-specific labels and can set system/en/ta.
